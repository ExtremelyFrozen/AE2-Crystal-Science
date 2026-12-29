package io.github.lounode.ae2cs.common.init;

import io.github.lounode.ae2cs.api.ids.AECSBlockIds;
import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.block.*;
import io.github.lounode.ae2cs.common.item.MirrorPatternProviderBlockItem;
import io.github.lounode.ae2cs.common.item.ResonatingPatternProviderBlockItem;

import appeng.block.AEBaseBlock;
import appeng.block.crafting.PatternProviderBlock;
import appeng.block.misc.InterfaceBlock;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;

public class AECSBlocks {

    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AECSConstants.MODID);

    /**
     * 所有已注册方块
     */
    private static final List<DeferredBlock<? extends Block>> ALL = new ArrayList<>();

    /**
     * 水晶块
     */
    private static final List<DeferredBlock<? extends Block>> CRYSTAL_BLOCKS = new ArrayList<>();

    /**
     * 杂项方块
     */
    private static final List<DeferredBlock<? extends Block>> OTHERS = new ArrayList<>();

    /**
     * 非自身掉落式方块 用于datagen避让
     */
    private static final List<DeferredBlock<? extends Block>> NOT_SELF_DROP = new ArrayList<>();

    private static final List<CrystalFamilyBlocks> CRYSTAL_FAMILIES = new ArrayList<>();

    private static final List<String> FOUR_CRYSTAL_STAGES = List.of(
            AECSBlockIds.SMALL_CRYSTAL_BUD_SUFFIX,
            AECSBlockIds.MEDIUM_CRYSTAL_BUD_SUFFIX,
            AECSBlockIds.LARGE_CRYSTAL_BUD_SUFFIX,
            AECSBlockIds.CRYSTAL_CLUSTER_SUFFIX);

    private static final int[] CRYSTAL_HEIGHTS = { 3, 4, 5, 7, 7 };
    private static final int[] CRYSTAL_OFFSETS = { 4, 3, 3, 3, 3 };
    private static final int[] CRYSTAL_LIGHT_LEVELS = { 1, 2, 4, 5, 5 };

    // -------------------母岩与晶簇-----------------
    public static final CrystalFamilyBlocks NETHER_QUARTZ_CRYSTALS = registerCrystalFamily(
            "nether_quartz", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_NETHER_QUARTZ);
    public static final CrystalFamilyBlocks CHARGED_CERTUS_QUARTZ_CRYSTALS = registerCrystalFamily(
            "charged_certus_quartz", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_CHARGED_CERTUS_QUARTZ);
    public static final CrystalFamilyBlocks ENDER_QUARTZ_CRYSTALS = registerCrystalFamily(
            "ender_quartz", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_ENDER_QUARTZ);
    public static final CrystalFamilyBlocks ENERGIZED_FLUIX_CRYSTALS = registerCrystalFamily(
            "energized_fluix", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_ENERGIZED_FLUIX);
    public static final CrystalFamilyBlocks FLUIX_CRYSTALS = registerCrystalFamily(
            "fluix", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_FLUIX);
    public static final CrystalFamilyBlocks REDSTONE_CRYSTALS = registerCrystalFamily(
            "redstone", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_REDSTONE);
    public static final CrystalFamilyBlocks RESONATING_CRYSTALS = registerCrystalFamily(
            "resonating", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_RESONATING);
    public static final CrystalFamilyBlocks QUANTUM_CRYSTALS = registerCrystalFamily(
            "quantum", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_QUANTUM);
    public static final CrystalFamilyBlocks LINK_CRYSTALS = registerCrystalFamily(
            "link", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_LINK);
    public static final CrystalFamilyBlocks METEOR_CRYSTALS = registerCrystalFamily(
            "meteor", FOUR_CRYSTAL_STAGES, AECSTags.Items.CRYSTAL_DROP_METEOR);

    public static final DeferredBlock<CrystalMotherRockBlock> ENTRO_MOTHER_ROCK = registerOtherBlock(
            AECSBlockIds.crystalMotherRock("entro"),
            () -> new CrystalMotherRockBlock(
                    copy(Blocks.BUDDING_AMETHYST),
                    new CrystalGrowthSequence(List.of(
                            Identifier.fromNamespaceAndPath("extendedae", "entro_cluster_small"),
                            Identifier.fromNamespaceAndPath("extendedae", "entro_cluster_medium"),
                            Identifier.fromNamespaceAndPath("extendedae", "entro_cluster_large"),
                            Identifier.fromNamespaceAndPath("extendedae", "entro_cluster"))),
                    true));

    // -------------------高纯水晶块-----------------
    public static final DeferredBlock<Block> PURE_ENDER_QUARTZ_BLOCK = registerCrystalBlock(AECSBlockIds.ENDER_QUARTZ_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_RESONATING_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.RESONATING_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_METEOR_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.METEOR_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_REDSTONE_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.REDSTONE_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_QUANTUM_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.QUANTUM_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_ROSE_QUARTZ_BLOCK = registerCrystalBlock(AECSBlockIds.ROSE_QUARTZ_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> IRRADIATED_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.IRRADIATED_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_LINK_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.LINK_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> CHARGED_OVERLOAD_CRYSTAL_BLOCK = registerCrystalBlock(AECSBlockIds.CHARGED_OVERLOAD_CRYSTAL_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> PURE_CRYSTAL_GRID_BLOCK = registerCrystalBlock(AECSBlockIds.CRYSTAL_GRID_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));
    public static final DeferredBlock<Block> CHARGED_CERTUS_QUARTZ_BLOCK = registerCrystalBlock(AECSBlockIds.CHARGED_CERTUS_QUARTZ_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));

    /**
     * 硅块
     */
    public static final DeferredBlock<Block> SILICON_BLOCK = registerOtherBlock(AECSBlockIds.SILICON_BLOCK, () -> new Block(copy(Blocks.IRON_BLOCK)));

    /**
     * 赛特斯石英矿石
     */
    public static final DeferredBlock<CertusQuartzOreBlock> CERTUS_QUARTZ_ORE = registerOtherBlock(AECSBlockIds.CERTUS_QUARTZ_ORE,
            () -> new CertusQuartzOreBlock(
                    copy(Blocks.STONE)
                            .strength(3, 5)
                            .requiresCorrectToolForDrops()));

    /**
     * 深层赛特斯石英矿石
     */
    public static final DeferredBlock<CertusQuartzOreBlock> DEEPSLATE_CERTUS_QUARTZ_ORE = registerOtherBlock(AECSBlockIds.DEEPSLATE_CERTUS_QUARTZ_ORE,
            () -> new CertusQuartzOreBlock(
                    copy(Blocks.DEEPSLATE)
                            .strength(4.5f, 7.5f)
                            .requiresCorrectToolForDrops()));

    /**
     * 充能赛特斯石英矿石
     */
    public static final DeferredBlock<ChargedCertusQuartzOreBlock> CHARGED_CERTUS_QUARTZ_ORE = registerOtherBlock(AECSBlockIds.CHARGED_CERTUS_QUARTZ_ORE,
            () -> new ChargedCertusQuartzOreBlock(
                    copy(Blocks.STONE)
                            .strength(3, 5)
                            .requiresCorrectToolForDrops()
                            .lightLevel(value -> 7)));

    /**
     * 深层充能赛特斯石英矿石
     */
    public static final DeferredBlock<ChargedCertusQuartzOreBlock> DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE = registerOtherBlock(AECSBlockIds.DEEPSLATE_CHARGED_CERTUS_QUARTZ_ORE,
            () -> new ChargedCertusQuartzOreBlock(copy(Blocks.DEEPSLATE)
                    .strength(4.5f, 7.5f)
                    .requiresCorrectToolForDrops()
                    .lightLevel(value -> 7)));

    /**
     * 水晶催生仓
     */
    public static final DeferredBlock<CrystalGrowthChamberBlock> CRYSTAL_GROWTH_CHAMBER_BLOCK = registerOtherBlock(AECSBlockIds.CRYSTAL_GROWTH_CHAMBER, () -> new CrystalGrowthChamberBlock(copy(Blocks.IRON_BLOCK)));

    /**
     * 谐振晶体催生工厂（方块、通电外观与自由存取槽位）
     */
    public static final DeferredBlock<ResonatingGrowthFactoryBlock> RESONATING_GROWTH_FACTORY_BLOCK = registerOtherBlock(
            AECSBlockIds.RESONATING_GROWTH_FACTORY,
            () -> new ResonatingGrowthFactoryBlock(metalProps()));

    /**
     * 晶体催育器（暂只注册方块与资源，功能逻辑后续接入）
     */
    public static final DeferredBlock<CrystalGrowthChamberBlock> CRYSTAL_GROWTH_ACCELERATOR_BLOCK = registerOtherBlock(
            AECSBlockIds.CRYSTAL_GROWTH_ACCELERATOR,
            () -> new CrystalGrowthChamberBlock(copy(Blocks.IRON_BLOCK)));

    /**
     * 电路蚀刻器
     */
    public static final DeferredBlock<CircuitEtcherBlock> CIRCUIT_ETCHER_BLOCK = registerOtherBlock(AECSBlockIds.CIRCUIT_ETCHER, () -> new CircuitEtcherBlock(copy(Blocks.IRON_BLOCK)));

    /**
     * 谐振电路蚀刻工厂
     */
    public static final DeferredBlock<CircuitEtcherBlock> RESONATING_CIRCUIT_ETCHER_FACTORY_BLOCK = registerOtherBlock(
            AECSBlockIds.RESONATING_CIRCUIT_ETCHER_FACTORY,
            () -> new CircuitEtcherBlock(copy(Blocks.IRON_BLOCK), AECSMenus.RESONATING_CIRCUIT_ETCHER_FACTORY_MENU));

    /**
     * 石英磨具
     */
    public static final DeferredBlock<QuartzGrindstoneBlock> QUARTZ_GRINDSTONE_BLOCK = registerOtherBlock(AECSBlockIds.QUARTZ_GRINDSTONE, () -> new QuartzGrindstoneBlock(copy(Blocks.STONE)));

    /**
     * 晶能粉碎机
     */
    public static final DeferredBlock<CrystalPulverizerBlock> CRYSTAL_PULVERIZER_BLOCK = registerOtherBlock(AECSBlockIds.CRYSTAL_PULVERIZER, () -> new CrystalPulverizerBlock(copy(Blocks.IRON_BLOCK)));

    /**
     * 谐振粉碎工厂：晶能粉碎机的升级型，三乘三输入输出与并行处理
     */
    public static final DeferredBlock<ResonatingPulverizerFactoryBlock> RESONATING_PULVERIZER_FACTORY_BLOCK = registerOtherBlock(AECSBlockIds.RESONATING_PULVERIZER_FACTORY, () -> new ResonatingPulverizerFactoryBlock(copy(Blocks.IRON_BLOCK)));

    /**
     * 晶能谐振器
     */
    public static final DeferredBlock<CrystalVibrationChamberBlock> CRYSTAL_VIBRATION_CHAMBER_BLOCK = registerOtherBlock(AECSBlockIds.CRYSTAL_VIBRATION_CHAMBER, () -> new CrystalVibrationChamberBlock(metalProps().strength(4.5f)));

    /**
     * 充能共振发电机
     *
     * <p>
     * 属性对齐 AE2 的水晶谐振发电机：玻璃材质类型（无色地图色 + 玻璃音效），
     * 且因为是非满格方块而需要 {@code noOcclusion}（否则相邻方块朝它的面会被错误剔除）。
     * </p>
     */
    public static final DeferredBlock<ChargedResonatingGeneratorBlock> CHARGED_RESONATING_GENERATOR_BLOCK = registerOtherBlock(AECSBlockIds.CHARGED_RESONATING_GENERATOR, () -> new ChargedResonatingGeneratorBlock(glassProps().noOcclusion().forceSolidOn()));

    /**
     * 水晶聚合器
     */
    public static final DeferredBlock<CrystalAggregatorBlock> CRYSTAL_AGGREGATOR_BLOCK = registerOtherBlock(AECSBlockIds.CRYSTAL_AGGREGATOR, () -> new CrystalAggregatorBlock(metalProps()));

    /**
     * 谐振晶能聚合工厂（暂只注册方块、外观与界面，聚合加工逻辑后续接入）
     */
    public static final DeferredBlock<ResonatingAggregatorFactoryBlock> RESONATING_AGGREGATOR_FACTORY_BLOCK = registerOtherBlock(
            AECSBlockIds.RESONATING_AGGREGATOR_FACTORY,
            () -> new ResonatingAggregatorFactoryBlock(metalProps()));

    /**
     * 晶体注能器
     */
    public static final DeferredBlock<CrystalInfuserBlock> CRYSTAL_INFUSER_BLOCK = registerOtherBlock(AECSBlockIds.CRYSTAL_INFUSER, () -> new CrystalInfuserBlock(metalProps()));

    /**
     * 脉冲离心机
     */
    public static final DeferredBlock<PulseCentrifugeBlock> PULSE_CENTRIFUGE_BLOCK = registerOtherBlock(AECSBlockIds.PULSE_CENTRIFUGE, () -> new PulseCentrifugeBlock(metalProps()));

    /**
     * 熵变反应仓
     */
    public static final DeferredBlock<EntropyVariationReactionChamberBlock> ENTROPY_VARIATION_REACTION_CHAMBER_BLOCK = registerOtherBlock(AECSBlockIds.ENTROPY_VARIATION_REACTION_CHAMBER, () -> new EntropyVariationReactionChamberBlock(metalProps()));

    /**
     * 末影广播装置
     */
    public static final DeferredBlock<EnderBroadcasterBlock> ENDER_BROADCASTER_BLOCK = registerOtherBlock(AECSBlockIds.ENDER_BROADCASTER, () -> new EnderBroadcasterBlock(metalProps()));

    /**
     * 末影发信器
     */
    public static final DeferredBlock<EnderEmitterBlock> ENDER_EMITTER_BLOCK = registerOtherBlock(AECSBlockIds.ENDER_EMITTER, () -> new EnderEmitterBlock(metalProps()));

    /**
     * 末影接口
     */
    public static final DeferredBlock<InterfaceBlock> ENDER_INTERFACE_BLOCK = registerOtherBlock(AECSBlockIds.ENDER_INTERFACE, () -> new InterfaceBlock(defaultProps()));

    /**
     * 扩展末影接口
     */
    public static final DeferredBlock<InterfaceBlock> EX_ENDER_INTERFACE_BLOCK = registerOtherBlock(AECSBlockIds.EX_ENDER_INTERFACE, () -> new InterfaceBlock(defaultProps()));

    /**
     * ME集成接口
     */
    public static final DeferredBlock<IntegratedInterfaceBlock> INTEGRATED_INTERFACE_BLOCK = registerOtherBlock(AECSBlockIds.INTEGRATED_INTERFACE, () -> new IntegratedInterfaceBlock(metalProps()));

    /**
     * 扩展ME集成接口
     */
    public static final DeferredBlock<IntegratedInterfaceBlock> EX_INTEGRATED_INTERFACE_BLOCK = registerOtherBlock(AECSBlockIds.EX_INTEGRATED_INTERFACE, () -> new IntegratedInterfaceBlock(metalProps()));

    /**
     * 谐振样板供应器
     */
    public static final DeferredBlock<ResonatingPatternProviderBlock> RESONATING_PATTERN_PROVIDER_BLOCK = registerOtherBlock(
            AECSBlockIds.RESONATING_PATTERN_PROVIDER,
            ResonatingPatternProviderBlock::new,
            block -> new ResonatingPatternProviderBlockItem(block.get(), AECSItems.defaultBuilder()));

    /**
     * 扩展谐振样板供应器
     */
    public static final DeferredBlock<ResonatingPatternProviderBlock> EX_RESONATING_PATTERN_PROVIDER_BLOCK = registerOtherBlock(
            AECSBlockIds.EX_RESONATING_PATTERN_PROVIDER,
            ResonatingPatternProviderBlock::new,
            block -> new ResonatingPatternProviderBlockItem(block.get(), AECSItems.defaultBuilder()));

    /**
     * 初级样板供应器
     */
    public static final DeferredBlock<PatternProviderBlock> SIMPLE_PATTERN_PROVIDER_BLOCK = registerOtherBlock(AECSBlockIds.SIMPLE_PATTERN_PROVIDER, () -> new PatternProviderBlock(defaultProps()));

    /**
     * 镜像样板供应器
     */
    public static final DeferredBlock<MirrorPatternProviderBlock> MIRROR_PATTERN_PROVIDER_BLOCK = registerOtherBlock(
            AECSBlockIds.MIRROR_PATTERN_PROVIDER,
            MirrorPatternProviderBlock::new,
            block -> new MirrorPatternProviderBlockItem(block.get(), AECSItems.defaultBuilder()));

    /**
     * 陨石样板供应器
     */
    public static final DeferredBlock<PatternProviderBlock> METEORITE_PATTERN_PROVIDER_BLOCK = registerOtherBlock(AECSBlockIds.METEORITE_PATTERN_PROVIDER, () -> new PatternProviderBlock(defaultProps()));

    /**
     * 石英震荡钟
     */
    public static final DeferredBlock<QuartzOscillatorClockBlock> QUARTZ_OSCILLATOR_CLOCK_BLOCK = registerOtherBlock(AECSBlockIds.QUARTZ_OSCILLATOR_CLOCK, () -> new QuartzOscillatorClockBlock(metalProps()));

    /**
     * ME量子接口
     */
    public static final DeferredBlock<InterfaceBlock> QUANTUM_INTERFACE_BLOCK = registerOtherBlock(
            AECSBlockIds.QUANTUM_INTERFACE,
            () -> new InterfaceBlock(defaultProps()));

    private static final ThreadLocal<ResourceKey<Block>> CURRENT_BLOCK_ID = new ThreadLocal<>();

    public static BlockBehaviour.Properties withCurrentId(BlockBehaviour.Properties properties) {
        ResourceKey<Block> key = CURRENT_BLOCK_ID.get();
        return key == null ? properties : properties.setId(key);
    }

    public static BlockBehaviour.Properties defaultProps() {
        return withCurrentId(BlockBehaviour.Properties.of());
    }

    public static BlockBehaviour.Properties metalProps() {
        return withCurrentId(AEBaseBlock.metalProps(BlockBehaviour.Properties.of()));
    }

    public static BlockBehaviour.Properties glassProps() {
        return withCurrentId(AEBaseBlock.glassProps(BlockBehaviour.Properties.of()));
    }

    public static BlockBehaviour.Properties copy(BlockBehaviour behaviour) {
        return withCurrentId(BlockBehaviour.Properties.ofFullCopy(behaviour));
    }

    // getter
    public static List<DeferredBlock<? extends Block>> getALL() {
        return Collections.unmodifiableList(ALL);
    }

    public static List<DeferredBlock<? extends Block>> getOthers() {
        return Collections.unmodifiableList(OTHERS);
    }

    public static List<DeferredBlock<? extends Block>> getCrystalBlocks() {
        return CRYSTAL_BLOCKS;
    }

    public static List<DeferredBlock<? extends Block>> getNotSelfDrop() {
        return NOT_SELF_DROP;
    }

    public static List<CrystalFamilyBlocks> getCrystalFamilies() {
        return Collections.unmodifiableList(CRYSTAL_FAMILIES);
    }

    public static List<DeferredBlock<CrystalMotherRockBlock>> getCrystalMotherRocks() {
        List<DeferredBlock<CrystalMotherRockBlock>> motherRocks = new ArrayList<>();
        for (CrystalFamilyBlocks family : CRYSTAL_FAMILIES) {
            motherRocks.add(family.motherRock());
        }
        motherRocks.add(ENTRO_MOTHER_ROCK);
        return Collections.unmodifiableList(motherRocks);
    }

    /**
     * 水晶创造栏内容：每种水晶的母岩、晶芽和晶簇，以及使用外部晶簇的恩特罗母岩。
     */
    public static List<DeferredBlock<? extends Block>> getCrystalGrowthBlocks() {
        List<DeferredBlock<? extends Block>> blocks = new ArrayList<>();
        for (CrystalFamilyBlocks family : CRYSTAL_FAMILIES) {
            blocks.add(family.motherRock());
            blocks.addAll(family.stages());
        }
        blocks.add(ENTRO_MOTHER_ROCK);
        return Collections.unmodifiableList(blocks);
    }

    // 工具方法
    private static <T extends Block> DeferredBlock<T> registerNotSelfDropBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = registerBlock(name, block);
        NOT_SELF_DROP.add(toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerOtherBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = registerBlock(name, block);
        OTHERS.add(toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerOtherBlock(String name, Supplier<T> block,
                                                                         Function<DeferredBlock<T>, Item> itemFactory) {
        DeferredBlock<T> toReturn = registerOnlyBlock(name, block);
        OTHERS.add(toReturn);
        AECSItems.registerWithId(name, () -> itemFactory.apply(toReturn));
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerCrystalBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = registerBlock(name, block);
        CRYSTAL_BLOCKS.add(toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerBlock(String name, Supplier<T> block) {
        DeferredBlock<T> toReturn = registerOnlyBlock(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    private static <T extends Block> DeferredBlock<T> registerOnlyBlock(String name, Supplier<T> block) {
        ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK,
                Identifier.fromNamespaceAndPath(AECSConstants.MODID, name));
        DeferredBlock<T> toReturn = BLOCKS.register(name, () -> {
            CURRENT_BLOCK_ID.set(key);
            try {
                return block.get();
            } finally {
                CURRENT_BLOCK_ID.remove();
            }
        });
        ALL.add(toReturn);
        return toReturn;
    }

    private static <T extends Block> void registerBlockItem(String name, DeferredBlock<T> block) {
        AECSItems.registerWithId(name, () -> new BlockItem(block.get(), AECSItems.defaultBuilder()));
    }

    private static CrystalFamilyBlocks registerCrystalFamily(
                                                             String materialId,
                                                             List<String> stageSuffixes,
                                                             TagKey<Item> budDrop) {
        List<Identifier> stageIds = stageSuffixes.stream()
                .map(suffix -> Identifier.fromNamespaceAndPath(
                        AECSConstants.MODID,
                        AECSBlockIds.crystalGrowthStage(materialId, suffix)))
                .toList();
        CrystalGrowthSequence growthSequence = new CrystalGrowthSequence(stageIds);
        DeferredBlock<CrystalMotherRockBlock> motherRock = registerOtherBlock(
                AECSBlockIds.crystalMotherRock(materialId),
                () -> new CrystalMotherRockBlock(copy(Blocks.BUDDING_AMETHYST), growthSequence, false));

        List<DeferredBlock<? extends Block>> stages = new ArrayList<>();
        for (int index = 0; index < stageSuffixes.size(); index++) {
            int stageIndex = index;
            String stageId = AECSBlockIds.crystalGrowthStage(materialId, stageSuffixes.get(index));
            Block template = switch (stageIndex) {
                case 0 -> Blocks.SMALL_AMETHYST_BUD;
                case 1 -> Blocks.MEDIUM_AMETHYST_BUD;
                case 2 -> Blocks.LARGE_AMETHYST_BUD;
                default -> Blocks.AMETHYST_CLUSTER;
            };
            stages.add(registerNotSelfDropBlock(
                    stageId,
                    () -> new CrystalClusterBlock(
                            CRYSTAL_HEIGHTS[stageIndex],
                            CRYSTAL_OFFSETS[stageIndex],
                            copy(template).lightLevel(ignored -> CRYSTAL_LIGHT_LEVELS[stageIndex]))));
        }

        CrystalFamilyBlocks family = new CrystalFamilyBlocks(materialId, motherRock, stages, budDrop);
        CRYSTAL_FAMILIES.add(family);
        return family;
    }

    // 注册监听
    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
