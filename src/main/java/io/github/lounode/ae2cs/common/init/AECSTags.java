package io.github.lounode.ae2cs.common.init;

import io.github.lounode.ae2cs.AE2CrystalScience;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public class AECSTags {

    public static class Blocks {

        public static final TagKey<Block> ORES_CERTUS_QUARTZ = tag("ores/certus_quartz");

        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL = aecsTag("storage_blocks/pure_crystal");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_ENDER_QUARTZ = aecsTag("storage_blocks/pure_crystal/ender_quartz_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_RESONATING_CRYSTAL = aecsTag("storage_blocks/pure_crystal/resonating_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_METEOR_CRYSTAL = aecsTag("storage_blocks/pure_crystal/meteor_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_REDSTONE_CRYSTAL = aecsTag("storage_blocks/pure_crystal/redstone_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_QUANTUM_CRYSTAL = aecsTag("storage_blocks/pure_crystal/quantum_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_ROSE_QUARTZ = aecsTag("storage_blocks/pure_crystal/rose_quartz_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_IRRADIATED_CRYSTAL = aecsTag("storage_blocks/pure_crystal/irradiated_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_LINK_CRYSTAL = aecsTag("storage_blocks/pure_crystal/link_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_CHARGED_OVERLOAD_CRYSTAL = aecsTag("storage_blocks/pure_crystal/charged_overload_crystal_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_GRID = aecsTag("storage_blocks/pure_crystal/crystal_grid_block");
        public static final TagKey<Block> STORAGE_BLOCK_PURE_CRYSTAL_CHARGED_CERTUS_QUARTZ = aecsTag("storage_blocks/pure_crystal/charged_certus_quartz_block");
        public static final TagKey<Block> STORAGE_BLOCK_SILICON = tag("storage_blocks/silicon");

        public static final TagKey<Block> AECS_MACHINE = aecsTag("aecs/machine");
        public static final TagKey<Block> AECS_PART = aecsTag("aecs/part");

        private static TagKey<Block> tag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }

        private static TagKey<Block> aecsTag(String name) {
            return BlockTags.create(AE2CrystalScience.makeId(name));
        }
    }

    public static class Items {

        public static final TagKey<Item> CRYSTAL_SEEDS = aecsTag("crystal_seeds");

        public static final TagKey<Item> PURE_CRYSTAL = aecsTag("pure_crystal");
        public static final TagKey<Item> PURE_CERTUS_QUARTZ_CRYSTAL = aecsTag("pure_crystal/certus_quartz");
        public static final TagKey<Item> PURE_FLUIX_CRYSTAL = aecsTag("pure_crystal/fluix");
        public static final TagKey<Item> PURE_NETHER_QUARTZ_CRYSTAL = aecsTag("pure_crystal/nether_quartz");
        public static final TagKey<Item> PURE_ENDER_QUARTZ = aecsTag("pure_crystal/ender_quartz");
        public static final TagKey<Item> PURE_METEOR_CRYSTAL = aecsTag("pure_crystal/meteor_crystal");
        public static final TagKey<Item> PURE_RESONATING_CRYSTAL = aecsTag("pure_crystal/resonating_crystal");
        public static final TagKey<Item> PURE_ENTRO_CRYSTAL = aecsTag("pure_crystal/entro_crystal");
        public static final TagKey<Item> PURE_REDSTONE_CRYSTAL = aecsTag("pure_crystal/redstone_crystal");
        public static final TagKey<Item> PURE_QUANTUM_CRYSTAL = aecsTag("pure_crystal/quantum_crystal");
        public static final TagKey<Item> PURE_ROSE_QUARTZ = aecsTag("pure_crystal/rose_quartz");
        public static final TagKey<Item> PURE_IRRADIATED_CRYSTAL = aecsTag("pure_crystal/irradiated_crystal");
        public static final TagKey<Item> PURE_EMBER_CRYSTAL = aecsTag("pure_crystal/ember_crystal");
        public static final TagKey<Item> PURE_LINK_CRYSTAL = aecsTag("pure_crystal/link_crystal");
        public static final TagKey<Item> PURE_OVERLOAD_CRYSTAL = aecsTag("pure_crystal/overload_crystal");
        public static final TagKey<Item> PURE_DATA_CRYSTAL = aecsTag("pure_crystal/data_crystal");
        public static final TagKey<Item> PURE_ENERGIZED_FLUIX_CRYSTAL = aecsTag("pure_crystal/energized_fluix_crystal");
        public static final TagKey<Item> PURE_ENERGIZED_CERTUS_QUARTZ_CRYSTAL = aecsTag("pure_crystal/energized_certus_quartz_crystal");
        public static final TagKey<Item> PURE_LATTRA_CRYSTAL = aecsTag("pure_crystal/lattra_crystal");

        public static final TagKey<Item> GEMS_FLUIX = tag("gems/fluix");

        public static final TagKey<Item> DUST_RESONATING = tag("dusts/resonating");
        public static final TagKey<Item> DUST_QUARTZ = tag("dusts/quartz");
        public static final TagKey<Item> DUST_QUANTUM_ALLOY = tag("dusts/quantum_alloy");
        public static final TagKey<Item> DUST_REDSTONE_CRYSTAL = tag("dusts/redstone_crystal");

        public static final TagKey<Item> CRYSTAL_DROP_CERTUS_QUARTZ = aecsTag("crystal_drops/certus_quartz");
        public static final TagKey<Item> CRYSTAL_DROP_NETHER_QUARTZ = aecsTag("crystal_drops/nether_quartz");
        public static final TagKey<Item> CRYSTAL_DROP_CHARGED_CERTUS_QUARTZ = aecsTag("crystal_drops/charged_certus_quartz");
        public static final TagKey<Item> CRYSTAL_DROP_ENDER_QUARTZ = aecsTag("crystal_drops/ender_quartz");
        public static final TagKey<Item> CRYSTAL_DROP_ENERGIZED_FLUIX = aecsTag("crystal_drops/energized_fluix");
        public static final TagKey<Item> CRYSTAL_DROP_FLUIX = aecsTag("crystal_drops/fluix");
        public static final TagKey<Item> CRYSTAL_DROP_REDSTONE = aecsTag("crystal_drops/redstone");
        public static final TagKey<Item> CRYSTAL_DROP_RESONATING = aecsTag("crystal_drops/resonating");
        public static final TagKey<Item> CRYSTAL_DROP_QUANTUM = aecsTag("crystal_drops/quantum");
        public static final TagKey<Item> CRYSTAL_DROP_LINK = aecsTag("crystal_drops/link");
        public static final TagKey<Item> CRYSTAL_DROP_METEOR = aecsTag("crystal_drops/meteor");
        public static final TagKey<Item> CRYSTAL_DROP_ENTRO = aecsTag("crystal_drops/entro");
        public static final TagKey<Item> CRYSTAL_DROP_LATTRA = aecsTag("crystal_drops/lattra");

        public static final TagKey<Item> GEM_RESONATING = tag("gems/resonating");
        public static final TagKey<Item> GEM_SKY_STONE_CRYSTAL = tag("gems/sky_stone_crystal");
        public static final TagKey<Item> GEM_ENDER_QUARTZ = tag("gems/ender_quartz");
        public static final TagKey<Item> GEM_QUANTUM_CRYSTAL = tag("gems/quantum_crystal");
        public static final TagKey<Item> GEM_LINK_CRYSTAL = tag("gems/link_crystal");
        public static final TagKey<Item> GEM_DATA_CRYSTAL = tag("gems/data_crystal");
        public static final TagKey<Item> GEM_LATTRA_CRYSTAL = tag("gems/lattra_crystal");

        public static final TagKey<Item> GEARS = tag("gears");
        public static final TagKey<Item> GEARS_WOOD = tag("gears/wood");

        public static final TagKey<Item> FLOURS = tag("flours");
        public static final TagKey<Item> FLOURS_WHEAT = tag("flours/wheat");

        public static final TagKey<Item> ORES_CERTUS_QUARTZ = tag("ores/certus_quartz");

        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL = aecsTag("storage_blocks/pure_crystal");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_ENDER_QUARTZ = tag("storage_blocks/pure_crystal/ender_quartz_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_RESONATING_CRYSTAL = tag("storage_blocks/pure_crystal/resonating_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_METEOR_CRYSTAL = tag("storage_blocks/pure_crystal/meteor_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_REDSTONE_CRYSTAL = tag("storage_blocks/pure_crystal/redstone_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_QUANTUM_CRYSTAL = tag("storage_blocks/pure_crystal/quantum_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_ROSE_QUARTZ = tag("storage_blocks/pure_crystal/rose_quartz_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_IRRADIATED_CRYSTAL = tag("storage_blocks/pure_crystal/irradiated_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_LINK_CRYSTAL = tag("storage_blocks/pure_crystal/link_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_CHARGED_OVERLOAD_CRYSTAL = tag("storage_blocks/pure_crystal/charged_overload_crystal_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_GRID = tag("storage_blocks/pure_crystal/crystal_grid_block");
        public static final TagKey<Item> STORAGE_BLOCK_PURE_CRYSTAL_CHARGED_CERTUS_QUARTZ = tag("storage_blocks/pure_crystal/charged_certus_quartz_block");
        public static final TagKey<Item> STORAGE_BLOCK_SILICON = tag("storage_blocks/silicon");

        public static final TagKey<Item> AECS_MACHINE = aecsTag("aecs/machine");
        public static final TagKey<Item> AECS_PART = aecsTag("aecs/part");

        public static final TagKey<Item> CIRCUIT_ETCHER_SLOT_1 = aecsTag("slot_1");
        public static final TagKey<Item> CIRCUIT_ETCHER_SLOT_2 = aecsTag("slot_2");
        public static final TagKey<Item> CIRCUIT_ETCHER_SLOT_3 = aecsTag("slot_3");

        // 仅引用获取
        public static final TagKey<Item> STORAGE_BLOCK_CERTUS_QUARTZ = tag("storage_blocks/certus_quartz");
        public static final TagKey<Item> STORAGE_BLOCK_SKY_STEEL = tag("storage_blocks/sky_steel");
        public static final TagKey<Item> DUSTS_URANIUM = tag("dusts/uranium");

        private static TagKey<Item> tag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }

        private static TagKey<Item> aecsTag(String name) {
            return ItemTags.create(AE2CrystalScience.makeId(name));
        }
    }
}
