package io.github.lounode.ae2cs.datagen;

import io.github.lounode.ae2cs.api.ids.AECSConstants;
import io.github.lounode.ae2cs.common.init.AECSEnchantments;
import io.github.lounode.ae2cs.datagen.properties.GrowProcess;
import io.github.lounode.ae2cs.datagen.recipes.*;
import io.github.lounode.ae2cs.datagen.recipes.compat.*;
import io.github.lounode.ae2cs.datagen.worldgen.AECSBiomeModifiers;
import io.github.lounode.ae2cs.datagen.worldgen.AECSConfiguredFeatures;
import io.github.lounode.ae2cs.datagen.worldgen.AECSPlacedFeatures;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.component.DataComponentInitializers;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

import java.lang.reflect.Field;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@EventBusSubscriber(modid = AECSConstants.MODID)
public class DataGenerators {

    public static final Logger LOGGER = LogUtils.getLogger();

    @SubscribeEvent
    public static void gatherData(GatherDataEvent.Client event) {
        LOGGER.info("数据生成启动");

        // 数据生成阶段需先按注册时的组件初始化器绑定物品默认组件（堆叠上限、自定义组件等），
        // 否则配方与模型提供器读取物品组件时会得到未绑定/空组件。
        event.addProvider(new DataComponentBindingProvider(event.getLookupProvider()));

        event.createDatapackRegistryObjects(new RegistrySetBuilder()
                .add(Registries.ENCHANTMENT, AECSEnchantments::bootstrap)
                .add(Registries.CONFIGURED_FEATURE, AECSConfiguredFeatures::bootstrap)
                .add(Registries.PLACED_FEATURE, AECSPlacedFeatures::bootstrap)
                .add(NeoForgeRegistries.Keys.BIOME_MODIFIERS, AECSBiomeModifiers::bootstrap),
                Set.of(AECSConstants.MODID));

        // 生成方块战利品表
        event.createProvider((output, lookup) -> new LootTableProvider(
                output,
                Collections.emptySet(),
                List.of(new LootTableProvider.SubProviderEntry(AECSBlockLootTableProvider::new, LootContextParamSets.BLOCK)),
                lookup));

        // 生成物品和方块模型
        event.createProvider(AECSModelProvider::new);
        // 生成 AE 26.1 part item -> part model 绑定
        event.createProvider(AECSPartModelProvider::new);
        // 生成方块、物品、流体标签
        event.createProvider(AECSBlockTagProvider::new);
        event.createProvider(AECSItemTagProvider::new);
        event.createProvider(AECSFluidTagsProvider::new);

        // 生成配方表
        event.createProvider(AECSAggregatorRecipeProvider.Runner::new);
        event.createProvider(AECSInfuserRecipeProvider.Runner::new);
        event.createProvider(AECSCraftRecipeProvider.Runner::new);
        event.createProvider(AECSEtcherRecipeProvider.Runner::new);
        event.createProvider(AECSFurnaceRecipeProvider.Runner::new);
        event.createProvider(AECSMiscRecipeProvider.Runner::new);
        event.createProvider(AECSPulverizerRecipeProvider.Runner::new);
        event.createProvider(AECSPulseCentrifugeRecipeProvider.Runner::new);
        event.createProvider(AECSCrystalGrowthRecipeProvider.Runner::new);
        event.createProvider(AECSMotherRockGrowthRecipeProvider.Runner::new);
        event.createProvider(AECSStonecutterRecipeProvider.Runner::new);
    }

    private record DataComponentBindingProvider(CompletableFuture<HolderLookup.Provider> lookupProvider) implements DataProvider {

        @Override
        @SuppressWarnings({ "unchecked", "rawtypes" })
        public CompletableFuture<?> run(CachedOutput output) {
            return lookupProvider.thenAccept(lookup -> {
                HolderLookup.RegistryLookup<net.minecraft.world.item.Item> itemLookup = lookup.lookupOrThrow(Registries.ITEM);
                try {
                    Field entriesField = DataComponentInitializers.class.getDeclaredField("initializers");
                    entriesField.setAccessible(true);
                    for (Object entry : (List<?>) entriesField.get(BuiltInRegistries.DATA_COMPONENT_INITIALIZERS)) {
                        Field keyField = entry.getClass().getDeclaredField("key");
                        keyField.setAccessible(true);
                        ResourceKey<?> key = (ResourceKey<?>) keyField.get(entry);
                        if (!Registries.ITEM.equals(key.registryKey()) || !AECSConstants.MODID.equals(key.identifier().getNamespace())) {
                            continue;
                        }
                        Field initializerField = entry.getClass().getDeclaredField("initializer");
                        initializerField.setAccessible(true);
                        DataComponentInitializers.Initializer initializer = (DataComponentInitializers.Initializer) initializerField.get(entry);
                        DataComponentMap.Builder builder = DataComponentMap.builder();
                        initializer.run(builder, lookup, (ResourceKey) key);
                        var itemHolder = itemLookup.getOrThrow((ResourceKey) key);
                        if (!itemHolder.areComponentsBound()) {
                            itemHolder.bindComponents(builder.build());
                        }
                    }
                } catch (ReflectiveOperationException e) {
                    throw new RuntimeException(e);
                }
                // 其余模组/原版物品在数据生成阶段仅需可用的默认堆叠上限，避免依赖未加载的标签。
                itemLookup.listElements()
                        .filter(holder -> !holder.areComponentsBound())
                        .forEach(holder -> holder.bindComponents(DataComponents.COMMON_ITEM_COMPONENTS));
            });
        }

        @Override
        public String getName() {
            return "AE2 Crystal Science Data Component Binding";
        }
    }
}