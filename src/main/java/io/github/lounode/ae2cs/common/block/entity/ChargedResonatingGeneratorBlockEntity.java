package io.github.lounode.ae2cs.common.block.entity;

import appeng.api.networking.energy.IPassiveEnergyGenerator;
import appeng.api.orientation.BlockOrientation;
import appeng.api.orientation.RelativeSide;
import appeng.api.util.AECableType;
import appeng.blockentity.grid.AENetworkedBlockEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.util.EnumSet;
import java.util.Set;

/**
 * 充能共振发电机的方块实体。
 *
 * <p>
 * 行为对齐 AE2 的水晶谐振发电机：作为 AE 网络的被动发电机持续供电，每张网络只生效一台，
 * 其余会被网络抑制；仅背面可接入网络，线缆类型为 SMART，节点空闲功耗为 0。
 * </p>
 */
public class ChargedResonatingGeneratorBlockEntity extends AENetworkedBlockEntity {

    public static final double GENERATION_RATE = 5000.0;

    private boolean suppressed;

    public ChargedResonatingGeneratorBlockEntity(BlockEntityType<?> blockEntityType, BlockPos pos, BlockState blockState) {
        super(blockEntityType, pos, blockState);
        this.getMainNode().setIdlePowerUsage(0);
        this.getMainNode().addService(IPassiveEnergyGenerator.class, new PassiveGeneratorService());
    }

    @Override
    protected net.minecraft.world.item.Item getItemFromBlockEntity() {
        return getBlockState().getBlock().asItem();
    }

    public boolean isSuppressed() {
        return suppressed;
    }

    @Override
    protected boolean readFromStream(RegistryFriendlyByteBuf data) {
        super.readFromStream(data);
        this.suppressed = data.readBoolean();
        return false;
    }

    @Override
    protected void writeToStream(RegistryFriendlyByteBuf data) {
        super.writeToStream(data);
        data.writeBoolean(this.suppressed);
    }

    @Override
    protected void saveVisualState(ValueOutput data) {
        super.saveVisualState(data);
        data.putBoolean("suppressed", this.suppressed);
    }

    @Override
    protected void loadVisualState(ValueInput data) {
        super.loadVisualState(data);
        this.suppressed = data.getBooleanOr("suppressed", false);
    }

    @Override
    public Set<Direction> getGridConnectableSides(BlockOrientation orientation) {
        return EnumSet.of(orientation.getSide(RelativeSide.BACK));
    }

    @Override
    public AECableType getCableConnectionType(Direction direction) {
        return AECableType.SMART;
    }

    private final class PassiveGeneratorService implements IPassiveEnergyGenerator {

        @Override
        public double getRate() {
            return GENERATION_RATE;
        }

        @Override
        public boolean isSuppressed() {
            return ChargedResonatingGeneratorBlockEntity.this.suppressed;
        }

        @Override
        public void setSuppressed(boolean suppressed) {
            if (ChargedResonatingGeneratorBlockEntity.this.suppressed != suppressed) {
                ChargedResonatingGeneratorBlockEntity.this.suppressed = suppressed;
                ChargedResonatingGeneratorBlockEntity.this.markForUpdate();
            }
        }
    }
}
