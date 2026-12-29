package io.github.lounode.ae2cs.common.block.entity;

import io.github.lounode.ae2cs.api.CustomChannelProviderHost;
import io.github.lounode.ae2cs.api.compat.AECSInjectedControllerBlock;
import io.github.lounode.ae2cs.api.linker.broadcast.*;
import io.github.lounode.ae2cs.api.submenu.CustomReturnableSubMenuHost;
import io.github.lounode.ae2cs.api.util.AECSGridHelper;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.init.AECSDataComponents;

import appeng.api.networking.*;
import appeng.api.networking.pathing.ChannelMode;
import appeng.api.stacks.AEItemKey;
import appeng.api.upgrades.IUpgradeableObject;
import appeng.core.AEConfig;
import appeng.core.definitions.AEBlocks;
import appeng.util.SettingsFrom;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class EnderBroadcasterBlockEntity extends AENetworkedComponentBlockEntity
                                         implements CustomChannelProviderHost, BroadcastSenderHost, BroadcastReceiverHost, IUpgradeableObject,
                                         CustomReturnableSubMenuHost {

    private static final int VIRTUAL_SENDER_NODE_HARD_CAP = 768;

    private static final IGridNodeListener<EnderBroadcasterBlockEntity> VIRTUAL_NODE_LISTENER = new IGridNodeListener<>() {

        @Override
        public void onSaveChanges(EnderBroadcasterBlockEntity owner, IGridNode node) {
            // 虚拟节点不持久化，不需要标脏 BE
        }

        @Override
        public void onGridChanged(EnderBroadcasterBlockEntity owner, IGridNode node) {
            if (owner.connectionType != ConnectionType.AS_SENDER) return;
            owner.markNeedRecountVirtualSenderNodes();
            owner.markBandRuntimeDirty();
        }

        @Override
        public void onStateChanged(EnderBroadcasterBlockEntity owner, IGridNode node, State reason) {
            // 当节点本身的频道分配完成/变化时，自动让频段再统计一次
            if (owner == null) return;
            if (owner.connectionType != ConnectionType.AS_SENDER) return;
            if (owner.bandId == null || owner.bandId.isEmpty()) return;

            if (reason == State.CHANNEL || reason == State.GRID_BOOT || reason == State.POWER) {
                // 标脏，下一tick重新统计
                owner.markNeedRecountVirtualSenderNodes();
            }
        }
    };

    private String bandId = "";
    private ConnectionType connectionType = ConnectionType.NO_CONNECTION;
    private int expectedChannels = DEFAULT_EXPECTED_CHANNELS;
    private int channelDemand;

    // CustomChannelProviderHost 数据（接收端用）
    private int customMaxChannels = 0;
    private boolean enabledCustomChannel = false;

    // 发送端：虚拟节点池按频段实际需求动态创建，每个虚拟节点吃 1 个频道
    private final List<IManagedGridNode> virtualSenderNodes = new ArrayList<>();
    private int senderRequestedChannels = 0;
    private int virtualSenderNodeTarget = 0;
    private int succeedVirtualSenderNodes = 0; // 成功连接并分配得到频道的虚拟节点数
    private boolean needRecountVirtualSenderNodes = true;

    // 用于客户端渲染
    private boolean activeForClient = false;
    private boolean asSenderForClient = false;

    public EnderBroadcasterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        getMainNode().setFlags(GridFlags.DENSE_CAPACITY);
    }

    public String getBandName() {
        return bandId;
    }

    public ConnectionType getConnectionType() {
        return connectionType;
    }

    public boolean isActiveForClient() {
        return activeForClient;
    }

    public boolean isAsSenderForClient() {
        return asSenderForClient;
    }

    @Override
    public void serverTick() {
        super.serverTick();

        // 重新计数succeedVirtualSenderNodes
        if (needRecountVirtualSenderNodes) {
            recountSucceedVirtualSenderNodesNow();
        }

        // 更新客户端渲染信息
        if (level == null || level.isClientSide()) return;
        boolean asSender = this.connectionType == ConnectionType.AS_SENDER;
        boolean asReceiver = this.connectionType == ConnectionType.AS_RECEIVER;
        int nextDemand = asReceiver ? getChannelDemand() : 0;
        if (channelDemand != nextDemand) {
            channelDemand = nextDemand;
            markBandRuntimeDirty();
        }
        boolean active = false;
        if (asSender) {
            active = getCouldSendChannels() > 0;
        } else if (asReceiver && getMainNode().getGrid() != null) {
            active = getMainNode().getGrid().getEnergyService().isNetworkPowered();
        }
        if (active != this.activeForClient) {
            this.activeForClient = active;
            markForClientUpdate();
        }
        if (asSender != this.asSenderForClient) {
            this.asSenderForClient = asSender;
            markForClientUpdate();
        }
    }

    // ---------------- BroadcastSenderHost ----------------

    /**
     * 发送端对外“可用频道数”：
     * 统计虚拟节点中满足频道要求（拿到频道）的数量。
     */
    @Override
    public int getCouldSendChannels() {
        if (level == null || level.isClientSide()) {
            return 0;
        }

        if (connectionType != ConnectionType.AS_SENDER) {
            return 0;
        }

        return succeedVirtualSenderNodes;
    }

    @Override
    public int getMaxSendableChannels() {
        if (level == null || level.isClientSide() || connectionType != ConnectionType.AS_SENDER) {
            return 0;
        }

        int capacityCap = computeSenderCapacityCap();
        if (capacityCap <= 0) return 0;

        IGridNode anchor = getMainNode().getNode();
        if (anchor == null) return 0;

        int used = Math.max(0, anchor.getUsedChannels());
        int slack = Math.max(0, AECSGridHelper.getDistributableChannelsOnControllerPath(anchor));
        return (int) Math.min(capacityCap, (long) used + slack);
    }

    @Override
    public int getRequestedSendChannels() {
        return senderRequestedChannels;
    }

    @Override
    public void setRequestedSendChannels(int channels) {
        int capacityCap = computeSenderCapacityCap();
        int clamped = Math.clamp(channels, 0, capacityCap);
        if (senderRequestedChannels == clamped) return;

        senderRequestedChannels = clamped;
        ensureSenderVirtualNodes();
        recountSucceedVirtualSenderNodesNow();
    }

    @Override
    public int getExpectedChannels() {
        return this.expectedChannels;
    }

    @Override
    public int getChannelDemand() {
        IGridNode node = getMainNode().getNode();
        if (level == null || connectionType != ConnectionType.AS_RECEIVER || node == null) return 0;

        List<IGridNode> entries = new ArrayList<>();
        for (var connection : node.getInWorldConnections().values()) {
            IGridNode neighbor = connection.getOtherSide(node);
            if (neighbor != null) entries.add(neighbor);
        }
        int demand = AECSGridHelper.countChannelDemandingNodes(node, entries);
        if (demand <= 0) return 0;
        if (expectedChannels == UNLIMITED_CHANNELS) return demand;
        return Math.min(demand, Math.max(0, expectedChannels));
    }

    public void changeExpectedChannels(int delta) {
        if (expectedChannels != UNLIMITED_CHANNELS) {
            setExpectedChannels((int) Math.clamp((long) expectedChannels + delta, 0, Integer.MAX_VALUE));
        }
    }

    public void toggleUnlimitedChannels() {
        setExpectedChannels(expectedChannels == UNLIMITED_CHANNELS ? DEFAULT_EXPECTED_CHANNELS : UNLIMITED_CHANNELS);
    }

    public void setExpectedChannels(int channels) {
        int value = Math.max(UNLIMITED_CHANNELS, channels);
        if (value == expectedChannels) return;
        expectedChannels = value;
        markBandRuntimeDirty();
        setChanged();
    }

    // ---------------- CustomChannelProviderHost（接收端用） ----------------

    @Override
    public int getMaxChannels() {
        return Math.max(0, customMaxChannels);
    }

    @Override
    public void setMaxChannels(int maxChannels) {
        this.customMaxChannels = Math.max(0, maxChannels);
    }

    @Override
    public boolean isEnabledCustomChannel() {
        return enabledCustomChannel;
    }

    @Override
    public void setEnabledCustomChannel(boolean enabled) {
        this.enabledCustomChannel = enabled;
    }

    // ---------------- 发送端虚拟节点维护 ----------------

    /**
     * 获取发送端本地理论上限，一般为32 * factor * 相邻控制器面数。
     * 这只作为节点容量上限，不再直接等价于实际占用的虚拟节点数。
     */
    private int computeSenderCapacityCap() {
        ChannelMode mode = AEConfig.instance().getChannelMode();
        if (mode == ChannelMode.INFINITE) {
            return 0;
        }

        int base = Math.max(0, 32 * mode.getCableCapacityFactor());
        if (level == null) {
            return Math.min(base, VIRTUAL_SENDER_NODE_HARD_CAP);
        }

        // 紧贴控制器时按相邻控制器面数扩展，以模拟多面频道功能；
        // 模组控制器通过各自独立的 Mixin 注入 AECSInjectedControllerBlock 参与计数。
        // 共享频道池控制器按整池容量取最大值，不与相邻面累加。
        long desired = 0;
        long sharedPoolCapacity = 0;
        boolean foundControllerFace = false;
        for (Direction direction : Direction.values()) {
            BlockPos neighborPos = worldPosition.relative(direction);
            BlockState state = level.getBlockState(neighborPos);
            Block block = state.getBlock();
            if (block instanceof AECSInjectedControllerBlock compat) {
                if (compat.ae2cs$providesSharedChannelPool()) {
                    int capacity = compat.ae2cs$getSharedChannelPoolCapacity(mode, level, neighborPos,
                            direction.getOpposite());
                    if (capacity < 0) continue;
                    foundControllerFace = true;
                    sharedPoolCapacity = Math.max(sharedPoolCapacity, capacity);
                } else {
                    int contribution = compat.ae2cs$getControllerChannelContribution(mode);
                    if (contribution < 0) continue;
                    foundControllerFace = true;
                    desired += contribution;
                }
            } else if (block == AEBlocks.CONTROLLER.block()) {
                foundControllerFace = true;
                desired += base;
            }
        }

        if (!foundControllerFace) {
            desired = base;
        }
        desired = Math.max(desired, sharedPoolCapacity);
        return (int) Math.min(desired, VIRTUAL_SENDER_NODE_HARD_CAP);
    }

    /**
     * 按当前请求量维护虚拟节点；请求量为 0 时不占用任何频道。
     */
    private void ensureSenderVirtualNodes() {
        if (level == null || level.isClientSide()) {
            return;
        }

        if (connectionType != ConnectionType.AS_SENDER) {
            destroySenderVirtualNodes();
            return;
        }

        int capacityCap = computeSenderCapacityCap();
        if (capacityCap <= 0) {
            destroySenderVirtualNodes();
            setEnabledCustomChannel(false);
            setMaxChannels(0);
            return;
        }

        // 自定义上限只决定节点最多能承载多少频道，真正占用由下面的虚拟节点数量决定
        setEnabledCustomChannel(true);
        setMaxChannels(capacityCap);
        senderRequestedChannels = Math.clamp(senderRequestedChannels, 0, capacityCap);
        int target = senderRequestedChannels;

        // 目标数量没变且节点都 ready：不动
        if (target == virtualSenderNodeTarget && virtualSenderNodes.size() == target) {
            boolean allReady = true;
            for (var managedNode : virtualSenderNodes) {
                if (!managedNode.isReady()) {
                    allReady = false;
                    break;
                }
            }
            if (allReady) {
                return;
            }
        }

        destroySenderVirtualNodes();
        virtualSenderNodeTarget = target;
        if (target <= 0) {
            return;
        }

        // 用本机的主节点作为锚点
        IGridNode anchor = getMainNode().getNode();
        if (anchor == null) {
            // 主节点还没准备好
            return;
        }

        for (int i = 0; i < target; i++) {
            IManagedGridNode virtualManagedNode = GridHelper.createManagedNode(this, VIRTUAL_NODE_LISTENER)
                    .setInWorldNode(false)
                    .setIdlePowerUsage(10.0) // 这里可以消耗掉一些能量，模拟发送频道消耗能量
                    .setVisualRepresentation((AEItemKey) null) // 也许以后可以做一个技术性物品代表这个虚拟节点
                    .setTagName("sender_virtual_" + i)
                    .setFlags(GridFlags.REQUIRE_CHANNEL);

            virtualManagedNode.create(level, worldPosition);

            IGridNode virtualNode = virtualManagedNode.getNode();
            if (virtualNode != null) {
                // 把所有虚拟节点链接到我们的主节点上
                GridHelper.createConnection(anchor, virtualNode);
            }

            virtualSenderNodes.add(virtualManagedNode);
        }
    }

    /**
     * 摧毁所有已建立的虚拟节点
     */
    private void destroySenderVirtualNodes() {
        if (!virtualSenderNodes.isEmpty()) {
            for (var m : virtualSenderNodes) {
                try {
                    m.destroy();
                } catch (Throwable ignored) {}
            }
            virtualSenderNodes.clear();
        }
        virtualSenderNodeTarget = 0;
        markNeedRecountVirtualSenderNodes();
    }

    /**
     * 仅统计成功分配到频段的虚拟节点并更新到字段
     */
    private int countSucceedVirtualSenderNodes() {
        int count = 0;
        for (var managed : virtualSenderNodes) {
            var node = managed.getNode();
            if (node != null && node.isOnline()) // 同时检查能量和频道，模拟电量消耗
            {
                count++;
            }
        }
        return count;
    }

    /**
     * 标记需要重新统计虚拟节点成功分配到频道的数量
     */
    private void markNeedRecountVirtualSenderNodes() {
        this.needRecountVirtualSenderNodes = true;
    }

    private void recountSucceedVirtualSenderNodesNow() {
        this.needRecountVirtualSenderNodes = false;
        int succeed = countSucceedVirtualSenderNodes();
        if (this.succeedVirtualSenderNodes != succeed) {
            this.succeedVirtualSenderNodes = succeed;
            if (this.connectionType == ConnectionType.AS_SENDER) {
                this.markBandRuntimeDirty();
            }
        }
    }

    // ---------------- 连接逻辑（纯数据 declared + 运行时 online/offline） ----------------

    /**
     * 对外接口，使其永久链接到某个频段
     */
    public void connectToBand(String newBandId, boolean asSender) {
        if (level == null || level.isClientSide()) return;

        MinecraftServer server = level.getServer();
        if (server == null) return;

        BroadcastFrequencyBand newBand = FrequencyBandManager.getBand(newBandId);
        if (newBand == null) return;

        GlobalPos globalPos = GlobalPos.of(level.dimension(), worldPosition);

        // 先清空旧频段信号
        if (!bandId.isEmpty()) {
            BroadcastFrequencyBand oldBand = FrequencyBandManager.getBand(bandId);
            if (oldBand != null) {
                if (connectionType == ConnectionType.AS_RECEIVER) {
                    oldBand.onReceiverOffline(server, globalPos);
                } else if (connectionType == ConnectionType.AS_SENDER) {
                    oldBand.onSenderOffline(server, globalPos);
                }

                if (oldBand != newBand) {
                    oldBand.undeclareSender(globalPos);
                    oldBand.undeclareReceiver(globalPos);
                }
            }
        }

        // 根据不同端角色进行链接
        if (asSender) {
            newBand.declareSender(globalPos);
            newBand.undeclareReceiver(globalPos);

            this.connectionType = ConnectionType.AS_SENDER;
            this.senderRequestedChannels = 0;
            ensureSenderVirtualNodes();

            IGridNode node = getMainNode().getNode();
            if (node != null) {
                newBand.onSenderOnline(server, globalPos, node);
            }
        } else {
            newBand.declareReceiver(globalPos);
            newBand.undeclareSender(globalPos);

            destroySenderVirtualNodes();
            this.senderRequestedChannels = 0;
            setEnabledCustomChannel(true);
            setMaxChannels(0);

            this.connectionType = ConnectionType.AS_RECEIVER;

            IGridNode node = getMainNode().getNode();
            if (node != null) {
                newBand.onReceiverOnline(server, globalPos, node, this);
            }
        }

        this.bandId = newBand.getName();
        markForClientUpdate();
        setChanged();
    }

    /**
     * 对外接口，让be永久断开频段链接
     */
    @Override
    public void cleanConnectionPermanent() {
        if (level == null || level.isClientSide()) return;

        // 无论如何先清掉 sender 虚拟节点
        destroySenderVirtualNodes();
        senderRequestedChannels = 0;

        MinecraftServer server = level.getServer();
        if (server == null) return;

        if (bandId.isEmpty() || connectionType == ConnectionType.NO_CONNECTION) {
            setEnabledCustomChannel(false);
            return;
        }

        BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
        GlobalPos globalPos = GlobalPos.of(level.dimension(), worldPosition);

        if (band != null) {
            if (connectionType == ConnectionType.AS_RECEIVER) {
                band.onReceiverOffline(server, globalPos);
            } else if (connectionType == ConnectionType.AS_SENDER) {
                band.onSenderOffline(server, globalPos);
            }

            band.undeclareSender(globalPos);
            band.undeclareReceiver(globalPos);
        }

        bandId = "";
        markForClientUpdate();
        connectionType = ConnectionType.NO_CONNECTION;
        setEnabledCustomChannel(false);
        setChanged();
    }

    /**
     * 将链接的频段标脏，让频段下一个tick重新计算频道分配，
     * 仅当发射端提供的频道/接收端需求的频道量变化时调用。
     */
    private void markBandRuntimeDirty() {
        if (level == null || level.isClientSide()) return;
        if (bandId.isEmpty()) return;

        MinecraftServer server = level.getServer();
        if (server == null) return;

        FrequencyBandManager.markRuntimeDirty(server, bandId);
    }

    /**
     * 区块卸载时，进行运行时下线，并销毁sender虚拟节点释放频道
     */
    @Override
    public void onChunkUnloaded() {
        destroySenderVirtualNodes();
        senderRequestedChannels = 0;

        if (level != null && !level.isClientSide() && !bandId.isEmpty() && connectionType != ConnectionType.NO_CONNECTION) {
            MinecraftServer server = level.getServer();
            if (server != null) {
                BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
                if (band != null) {
                    GlobalPos gp = GlobalPos.of(level.dimension(), worldPosition);
                    if (connectionType == ConnectionType.AS_RECEIVER) {
                        band.onReceiverOffline(server, gp);
                    } else if (connectionType == ConnectionType.AS_SENDER) {
                        band.onSenderOffline(server, gp);
                    }
                }
            }
        }
        super.onChunkUnloaded();
    }

    /**
     * 网络初始化完成，恢复declared并上线
     */
    @Override
    public void onReady() {
        super.onReady();

        if (level == null || level.isClientSide()) return;

        if (bandId.isEmpty() || connectionType == ConnectionType.NO_CONNECTION) {
            setEnabledCustomChannel(false);
            destroySenderVirtualNodes();
            senderRequestedChannels = 0;
            return;
        }

        MinecraftServer server = level.getServer();
        if (server == null) return;

        BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
        if (band == null) {
            setEnabledCustomChannel(false);
            destroySenderVirtualNodes();
            senderRequestedChannels = 0;
            return;
        }

        GlobalPos gp = GlobalPos.of(level.dimension(), worldPosition);
        IGridNode node = getMainNode().getNode();
        if (node == null) return;

        if (connectionType == ConnectionType.AS_RECEIVER) {
            band.declareReceiver(gp);
            band.undeclareSender(gp);

            destroySenderVirtualNodes();
            setEnabledCustomChannel(true);

            band.onReceiverOnline(server, gp, node, this);
        } else if (connectionType == ConnectionType.AS_SENDER) {
            band.declareSender(gp);
            band.undeclareReceiver(gp);

            senderRequestedChannels = 0;
            ensureSenderVirtualNodes();
            band.onSenderOnline(server, gp, node);
        }
    }

    @Override
    public void onMainNodeStateChanged(IGridNodeListener.State reason) {
        super.onMainNodeStateChanged(reason);
        if (level == null || level.isClientSide()) return;
        if (reason == IGridNodeListener.State.CHANNEL || reason == IGridNodeListener.State.GRID_BOOT) {
            // 内部在连接数相同时会阻止重连节点，不会重复造成网络变化
            ensureSenderVirtualNodes();
        }
        if (connectionType == ConnectionType.AS_SENDER) {
            // 控制器身份或供电恢复时，即使虚拟节点数量没变，也必须重试频段绑定。
            markNeedRecountVirtualSenderNodes();
            markBandRuntimeDirty();
        }
    }

    // ---------------- 内存卡 ----------------

    @Override
    public void importSettings(SettingsFrom mode, DataComponentMap input, @Nullable Player player) {
        super.importSettings(mode, input, player);

        if (mode == SettingsFrom.MEMORY_CARD) {
            MemoryCardBandInfo targetLink = input.get(AECSDataComponents.MEMORY_CARD_BAND_INFO.get());
            if (targetLink == null) return;

            BroadcastFrequencyBand band = FrequencyBandManager.getBand(targetLink.bandName());
            if (band == null || !band.isAllowedMemoryCardCopy()) return;

            this.cleanConnectionPermanent();
            this.connectToBand(targetLink.bandName(), targetLink.asSender());

            Integer expectChannelsPacked = input.get(AECSDataComponents.MEMORY_CARD_BROADCASTER_RECEIVER_EXPECT_CHANNELS.get());
            if (expectChannelsPacked != null && !targetLink.asSender()) {
                this.setExpectedChannels(expectChannelsPacked);
            }
        }
    }

    @Override
    public void exportSettings(SettingsFrom mode, DataComponentMap.Builder builder, @Nullable Player player) {
        super.exportSettings(mode, builder, player);

        if (mode == SettingsFrom.MEMORY_CARD) {
            if (bandId == null || bandId.isEmpty()) return;
            BroadcastFrequencyBand band = FrequencyBandManager.getBand(bandId);
            if (band == null || !band.isAllowedMemoryCardCopy()) return;

            boolean asSender = this.connectionType == ConnectionType.AS_SENDER;

            builder.set(AECSDataComponents.MEMORY_CARD_BAND_INFO, new MemoryCardBandInfo(bandId, asSender));
            if (!asSender) {
                builder.set(AECSDataComponents.MEMORY_CARD_BROADCASTER_RECEIVER_EXPECT_CHANNELS, this.expectedChannels);
            }
        }
    }

    // ---------------- NBT ----------------

    @Override
    public void saveAdditional(ValueOutput data) {
        super.saveAdditional(data);
        data.putString("band_id", bandId);
        data.putString("connection_type", connectionType.name());
        data.putBoolean("enabled_custom_channel", enabledCustomChannel);
        data.putInt("custom_max_channels", customMaxChannels);
        data.putInt("expected_channels", expectedChannels);
    }

    @Override
    public void loadTag(ValueInput data) {
        super.loadTag(data);
        bandId = data.getStringOr("band_id", "");

        String t = data.getStringOr("connection_type", "");
        connectionType = t.isEmpty() ? ConnectionType.NO_CONNECTION : ConnectionType.valueOf(t);

        enabledCustomChannel = data.getBooleanOr("enabled_custom_channel", false);
        customMaxChannels = data.getIntOr("custom_max_channels", 0);
        this.expectedChannels = data.getInt("expected_channels").map(v -> Math.max(UNLIMITED_CHANNELS, v)).orElse(DEFAULT_EXPECTED_CHANNELS);
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeUtf(bandId);
        data.writeBoolean(this.activeForClient);
        data.writeBoolean(this.asSenderForClient);
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        super.readFromStream(data);
        this.bandId = data.readUtf();
        this.activeForClient = data.readBoolean();
        this.asSenderForClient = data.readBoolean();
        return true;
    }

    @Override
    public ItemStack getMainMenuIcon() {
        return AECSBlocks.ENDER_BROADCASTER_BLOCK.toStack();
    }

    public enum ConnectionType {
        AS_SENDER,
        AS_RECEIVER,
        NO_CONNECTION
    }
}
