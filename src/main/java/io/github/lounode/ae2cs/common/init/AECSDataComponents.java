package io.github.lounode.ae2cs.common.init;

import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.api.linker.broadcast.MemoryCardBandInfo;
import io.github.lounode.ae2cs.api.networking.SideConfigField;
import io.github.lounode.ae2cs.common.item.ResonatingMemoryCardStorage;
import io.github.lounode.ae2cs.common.me.crafting.EncodedResonatingPattern;
import io.github.lounode.ae2cs.common.me.crafting.ResonatingProviderDefaults;
import io.github.lounode.ae2cs.common.me.logic.MirroredPatternProviderTarget;
import io.github.lounode.ae2cs.common.me.logic.ResonatingPatternProviderReference;

import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.component.ItemContainerContents;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import com.mojang.serialization.Codec;

import java.util.function.UnaryOperator;

public class AECSDataComponents {

    public static final DeferredRegister<DataComponentType<?>> DATA_COMPONENTS = DeferredRegister.create(Registries.DATA_COMPONENT_TYPE, AECSConstants.MODID);

    private static <T> DeferredHolder<DataComponentType<?>, DataComponentType<T>> register(
                                                                                           String name, UnaryOperator<DataComponentType.Builder<T>> builder) {
        return DATA_COMPONENTS.register(name, () -> builder.apply(DataComponentType.builder()).build());
    }

    // 生长进度
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> GROW_PROCESS = register("grow_process", b -> b
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .cacheEncoding());

    // 当前生长配方；阶段物品不匹配初始原料时，依靠该组件继续推进生长
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResourceLocation>> GROW_RECIPE = register("grow_recipe", b -> b
            .persistent(ResourceLocation.CODEC)
            .networkSynchronized(ByteBufCodecs.fromCodecWithRegistries(ResourceLocation.CODEC))
            .cacheEncoding());

    // 频段名称-给内存卡记录用
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MemoryCardBandInfo>> MEMORY_CARD_BAND_INFO = register("band_name", b -> b
            .persistent(MemoryCardBandInfo.CODEC)
            .networkSynchronized(MemoryCardBandInfo.STREAM_CODEC)
            .cacheEncoding());

    // 记录作为接收端时期望的频段数量
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> MEMORY_CARD_BROADCASTER_RECEIVER_EXPECT_CHANNELS = register("meory_card_broadcaster_receiver_expect_channels", b -> b
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .cacheEncoding());

    // 记录发信器信息坐标位置
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<GlobalPos>> ENDER_EMITTER_POS = register("ender_emitter_pos", b -> b
            .persistent(GlobalPos.CODEC)
            .networkSynchronized(GlobalPos.STREAM_CODEC)
            .cacheEncoding());

    /**
     * 用于存储谐振样板信息
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<EncodedResonatingPattern>> ENCODED_RESONATING_PATTERN = register("encoded_resonating_pattern", b -> b
            .persistent(EncodedResonatingPattern.CODEC)
            .networkSynchronized(EncodedResonatingPattern.STREAM_CODEC)
            .cacheEncoding());

    /**
     * 用于记录当前谐振样板的目标资源索引
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> RESONATING_PATTERN_SELECTED_INPUT = register("resonating_pattern_selected_input", b -> b
            .persistent(Codec.INT)
            .networkSynchronized(ByteBufCodecs.VAR_INT)
            .cacheEncoding());

    /**
     * 给内存卡记录当前机器面配置
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<SideConfigField>> SIDE_CONFIG_FOR_MEMORY_CARD = register("side_config_for_memory_card", b -> b
            .persistent(SideConfigField.CODEC)
            .networkSynchronized(SideConfigField.STREAM_CODEC)
            .cacheEncoding());

    /**
     * 谐振样板转换器用->用于存放样板物品
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ItemContainerContents>> RESONATING_CONVERTER_INV = register("resonating_converter_inv", b -> b
            .persistent(ItemContainerContents.CODEC)
            .networkSynchronized(ItemContainerContents.STREAM_CODEC)
            .cacheEncoding());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResonatingProviderDefaults.Defaults>> RESONATING_PROVIDER_DEFAULTS = register("resonating_provider_defaults", b -> b
            .persistent(ResonatingProviderDefaults.Defaults.CODEC)
            .networkSynchronized(ResonatingProviderDefaults.Defaults.STREAM_CODEC)
            .cacheEncoding());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<CompoundTag>> WIRELESS_RESONANT_TERMINAL_DATA = register("wireless_resonant_terminal_data", b -> b
            .persistent(CompoundTag.CODEC)
            .networkSynchronized(ByteBufCodecs.COMPOUND_TAG)
            .cacheEncoding());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<MirroredPatternProviderTarget>> MIRROR_PATTERN_PROVIDER_TARGET = register("mirror_pattern_provider_target", b -> b
            .persistent(MirroredPatternProviderTarget.CODEC)
            .networkSynchronized(MirroredPatternProviderTarget.STREAM_CODEC)
            .cacheEncoding());

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResonatingMemoryCardStorage>> RESONATING_MEMORY_CARD_STORAGE = register("resonating_memory_card_storage", b -> b
            .persistent(ResonatingMemoryCardStorage.CODEC)
            .networkSynchronized(ResonatingMemoryCardStorage.STREAM_CODEC)
            .cacheEncoding());

    /**
     * 谐振绑定器当前编辑的供应器位置与部件面。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResonatingPatternProviderReference>> RESONATING_LINKER_PROVIDER = register("resonating_linker_provider", b -> b
            .persistent(ResonatingPatternProviderReference.CODEC)
            .networkSynchronized(ResonatingPatternProviderReference.STREAM_CODEC)
            .cacheEncoding());

    /**
     * 谐振绑定器的客户端渲染快照；服务端在编辑供应器后刷新该组件。
     */
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<ResonatingProviderDefaults.Defaults>> RESONATING_LINKER_RENDER_DATA = register("resonating_linker_render_data", b -> b
            .persistent(ResonatingProviderDefaults.Defaults.CODEC)
            .networkSynchronized(ResonatingProviderDefaults.Defaults.STREAM_CODEC)
            .cacheEncoding());

    public static void register(IEventBus eventBus) {
        DATA_COMPONENTS.register(eventBus);
    }
}
