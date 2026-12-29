package io.github.lounode.ae2cs.datagen;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.datagen.builder.recipe.CrystalAggregatorRecipeBuilder;

import appeng.recipes.handlers.ChargerRecipeBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.*;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CookingBookCategory;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.common.Tags;

import java.util.Map;

public abstract class AECSRecipeProvider extends RecipeProvider {

    public AECSRecipeProvider(HolderLookup.Provider registries, RecipeOutput output) {
        super(registries, output);
    }

    // 合成配方工具---------------------------------------------------------------

    /**
     * 1x1 双向互换
     */
    protected void swap1x1(RecipeOutput out, RecipeCategory category, ItemLike a, ItemLike b) {
        swap1x1(out, category, category, a, b);
    }

    /**
     * 允许为两个方向分别指定RecipeCategory
     */
    protected void swap1x1(RecipeOutput out,
                           RecipeCategory aToBCategory,
                           RecipeCategory bToACategory,
                           ItemLike a,
                           ItemLike b) {
        // A -> B
        shapeless(aToBCategory, b, 1)
                .requires(a)
                .unlockedBy(getHasName(a), has(a))
                .save(out, craftingConversionId(b, a));

        // B -> A
        shapeless(bToACategory, a, 1)
                .requires(b)
                .unlockedBy(getHasName(b), has(b))
                .save(out, craftingConversionId(a, b));
    }

    protected void pack2x2(
                           RecipeOutput recipeOutput,
                           RecipeCategory category,
                           ItemLike input,
                           ItemLike output) {
        shaped(category, output)
                .pattern("##")
                .pattern("##")
                .define('#', input)
                .unlockedBy(getHasName(input), has(input))
                .save(recipeOutput, getCrafterPath(input, output, true));
    }

    protected void unpackTo4(
                             RecipeOutput recipeOutput,
                             RecipeCategory category,
                             ItemLike input,
                             ItemLike output) {
        shapeless(category, output, 4)
                .requires(input)
                .unlockedBy(getHasName(input), has(input))
                .save(recipeOutput, getCrafterPath(input, output, false));
    }

    protected void packAndUnpack2x2(
                                    RecipeOutput recipeOutput,
                                    RecipeCategory packCategory,
                                    RecipeCategory unpackCategory,
                                    ItemLike loose,
                                    ItemLike packed) {
        pack2x2(recipeOutput, packCategory, loose, packed);
        unpackTo4(recipeOutput, unpackCategory, packed, loose);
    }

    protected void pack3x3(
                           RecipeOutput recipeOutput,
                           RecipeCategory category,
                           ItemLike input,
                           ItemLike output) {
        shaped(category, output)
                .pattern("###")
                .pattern("###")
                .pattern("###")
                .define('#', input)
                .unlockedBy(getHasName(input), has(input))
                .save(recipeOutput, getCrafterPath(input, output, true));
    }

    protected void unpackTo9(
                             RecipeOutput recipeOutput,
                             RecipeCategory category,
                             ItemLike input,
                             ItemLike output) {
        shapeless(category, output, 9)
                .requires(input)
                .unlockedBy(getHasName(input), has(input))
                .save(recipeOutput, getCrafterPath(input, output, false));
    }

    protected void packAndUnpack3x3(
                                    RecipeOutput recipeOutput,
                                    RecipeCategory packCategory,
                                    RecipeCategory unpackCategory,
                                    ItemLike loose,
                                    ItemLike packed) {
        pack3x3(recipeOutput, packCategory, loose, packed);
        unpackTo9(recipeOutput, unpackCategory, packed, loose);
    }

    // 五类工具辅助方法---------------------------------------------------------------
    // Pickaxe 镐： ###
    // |
    // |
    protected void toolPickaxeFromItem(
                                       RecipeOutput recipeOutput,
                                       RecipeCategory category,
                                       ItemLike result,
                                       ItemLike material) {
        shaped(category, result)
                .pattern("###")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(material), has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    protected void toolPickaxeFromTag(
                                      RecipeOutput recipeOutput,
                                      RecipeCategory category,
                                      ItemLike result,
                                      TagKey<Item> material) {
        String tagId = sanitize(material.location());
        String unlockName = "has_" + tagId;

        shaped(category, result)
                .pattern("###")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(unlockName, has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    // Axe 斧： ##
    // #|
    // |
    protected void toolAxeFromItem(
                                   RecipeOutput recipeOutput,
                                   RecipeCategory category,
                                   ItemLike result,
                                   ItemLike material) {
        shaped(category, result)
                .pattern("## ")
                .pattern("#| ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(material), has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    protected void toolAxeFromTag(
                                  RecipeOutput recipeOutput,
                                  RecipeCategory category,
                                  ItemLike result,
                                  TagKey<Item> material) {
        String tagId = sanitize(material.location());
        String unlockName = "has_" + tagId;

        shaped(category, result)
                .pattern("## ")
                .pattern("#| ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(unlockName, has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    // Sword 剑： #
    // #
    // |
    protected void toolSwordFromItem(
                                     RecipeOutput recipeOutput,
                                     RecipeCategory category,
                                     ItemLike result,
                                     ItemLike material) {
        shaped(category, result)
                .pattern(" # ")
                .pattern(" # ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(material), has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    protected void toolSwordFromTag(
                                    RecipeOutput recipeOutput,
                                    RecipeCategory category,
                                    ItemLike result,
                                    TagKey<Item> material) {
        String tagId = sanitize(material.location());
        String unlockName = "has_" + tagId;

        shaped(category, result)
                .pattern(" # ")
                .pattern(" # ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(unlockName, has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    // Hoe 锄：##
    // |
    // |
    protected void toolHoeFromItem(
                                   RecipeOutput recipeOutput,
                                   RecipeCategory category,
                                   ItemLike result,
                                   ItemLike material) {
        shaped(category, result)
                .pattern("## ")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(material), has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    protected void toolHoeFromTag(
                                  RecipeOutput recipeOutput,
                                  RecipeCategory category,
                                  ItemLike result,
                                  TagKey<Item> material) {
        String tagId = sanitize(material.location());
        String unlockName = "has_" + tagId;

        shaped(category, result)
                .pattern("## ")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(unlockName, has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    // Shovel 铲： #
    // |
    // |
    protected void toolShovelFromItem(
                                      RecipeOutput recipeOutput,
                                      RecipeCategory category,
                                      ItemLike result,
                                      ItemLike material) {
        shaped(category, result)
                .pattern(" # ")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(getHasName(material), has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    protected void toolShovelFromTag(
                                     RecipeOutput recipeOutput,
                                     RecipeCategory category,
                                     ItemLike result,
                                     TagKey<Item> material) {
        String tagId = sanitize(material.location());
        String unlockName = "has_" + tagId;

        shaped(category, result)
                .pattern(" # ")
                .pattern(" | ")
                .pattern(" | ")
                .define('#', material)
                .define('|', Tags.Items.RODS_WOODEN)
                .unlockedBy(unlockName, has(material))
                .save(recipeOutput, getCrafterPath(result, true));
    }

    // 锻造台辅助方法---------------------------------------------------------------
    protected void smithingTransform(
                                     RecipeOutput out,
                                     RecipeCategory category,
                                     ItemLike template,
                                     ItemLike base,
                                     ItemLike addition,
                                     ItemLike result) {
        SmithingTransformRecipeBuilder.smithing(
                Ingredient.of(template),
                Ingredient.of(base),
                Ingredient.of(addition),
                category,
                result.asItem())
                .unlocks(getHasName(base), has(base))
                .save(out, recipeKey(AE2CrystalScience.makeId(
                        "smithing/" + getItemName(result) + "_from_" + getItemName(base) + "_and_" + getItemName(addition))));
    }

    // 熔炉样板辅助工具---------------------------------------------------------------
    protected void smeltFood(RecipeCategory category, ItemLike input, ItemLike result, float experience, int cookingTime, RecipeOutput output) {
        SimpleCookingRecipeBuilder
                .smelting(Ingredient.of(input), category, CookingBookCategory.FOOD, result, experience, cookingTime)
                .unlockedBy(getHasName(input), has(input))
                .save(output, recipeKey(AE2CrystalScience.makeId("smelt/food/" + getItemName(result) + "_from_" + getItemName(input))));
    }

    // 切石样板辅助工具---------------------------------------------------------------
    protected void stonecutterResultFromItem(
                                             RecipeOutput recipeOutput,
                                             RecipeCategory category,
                                             ItemLike result,
                                             ItemLike input,
                                             int resultCount) {
        Ingredient ingredient = Ingredient.of(input);
        String recipeId = "stonecutting/" + getItemName(result) + "_from_" + getItemName(input) + "_stonecutting";

        SingleItemRecipeBuilder.stonecutting(ingredient, category, result, resultCount)
                .unlockedBy(getHasName(input), has(input))
                .save(recipeOutput, recipeKey(AE2CrystalScience.makeId(recipeId)));
    }

    protected void stonecutterResultFromItem(
                                             RecipeOutput recipeOutput,
                                             RecipeCategory category,
                                             ItemLike result,
                                             ItemLike input) {
        stonecutterResultFromItem(recipeOutput, category, result, input, 1);
    }

    protected void stonecutterResultFromTag(
                                            RecipeOutput recipeOutput,
                                            RecipeCategory category,
                                            ItemLike result,
                                            TagKey<Item> input,
                                            int resultCount) {
        Ingredient ingredient = tag(input);

        // minecraft:logs -> "minecraft_logs"
        String tagId = sanitize(input.location());
        String unlockName = "has_" + tagId;
        String recipeId = "stonecutting/" + getItemName(result) + "_from_" + tagId + "_stonecutting";

        SingleItemRecipeBuilder.stonecutting(ingredient, category, result, resultCount)
                .unlockedBy(unlockName, has(input))
                .save(recipeOutput, recipeKey(AE2CrystalScience.makeId(recipeId)));
    }

    protected void stonecutterResultFromTag(
                                            RecipeOutput recipeOutput,
                                            RecipeCategory category,
                                            ItemLike result,
                                            TagKey<Item> input) {
        stonecutterResultFromTag(recipeOutput, category, result, input, 1);
    }

    // AE充能配方-------------------------------------------------------------------
    protected void chargedRecipe(RecipeOutput consumer, ItemLike input, ItemLike output) {
        Identifier id = AE2CrystalScience.makeId("charged/" + getItemName(input) + "_from_" + getItemName(output));
        ChargerRecipeBuilder.charge(consumer, id, input, output);
    }

    protected void chargedRecipe(RecipeOutput consumer, TagKey<Item> input, ItemLike output) {
        String tagId = sanitize(input.location());

        Identifier id = AE2CrystalScience.makeId("charged/" + getItemName(output) + "_from_" + tagId);
        ChargerRecipeBuilder.charge(consumer, id, tag(input), output);
    }

    protected void chargedRecipeWithAggregator(RecipeOutput consumer, ItemLike input, ItemLike output) {
        chargedRecipe(consumer, input, output);
        Identifier id = AE2CrystalScience.makeId("aggregator/" + getItemName(input) + "_from_" + getItemName(output));
        CrystalAggregatorRecipeBuilder.aggregating(new ItemStackTemplate(output.asItem(), 64), 102400)
                .require(input, 64)
                .save(consumer, id);
    }

    protected void chargedRecipeWithAggregator(RecipeOutput consumer, TagKey<Item> input, ItemLike output) {
        chargedRecipe(consumer, input, output);
        String tagId = sanitize(input.location());
        Identifier id = AE2CrystalScience.makeId("aggregator/" + getItemName(output) + "_from_" + tagId);
        CrystalAggregatorRecipeBuilder.aggregating(new ItemStackTemplate(output.asItem(), 64), 102400)
                .require(input, 64)
                .save(consumer, id);
    }

    // id工具------------------------------------------------
    protected static ResourceKey<Recipe<?>> getCrafterPath(ItemLike output, boolean shaped) {
        String prefix = shaped ? "craft/shaped" : "craft/shapeless";
        return recipeKey(AE2CrystalScience.makeId(getPrefixedItemName(prefix, output)));
    }

    protected static ResourceKey<Recipe<?>> getCrafterPath(ItemLike input, ItemLike output, boolean shaped) {
        String prefix = shaped ? "craft/shaped" : "craft/shapeless";
        String path = prefix + "/" + getItemName(output) + "_from_" + getItemName(input);
        return recipeKey(AE2CrystalScience.makeId(path));
    }

    /**
     * 给“互换”配方一个稳定的ID
     */
    private static ResourceKey<Recipe<?>> craftingConversionId(ItemLike result, ItemLike material) {
        return recipeKey(AE2CrystalScience.makeId("craft/shapeless/" + getConversionRecipeName(result, material) + "_swap"));
    }

    protected static ResourceKey<Recipe<?>> recipeKey(Identifier id) {
        return ResourceKey.create(Registries.RECIPE, id);
    }

    protected static Identifier getInscriberPath(ItemLike output) {
        return AE2CrystalScience.makeId(getPrefixedItemName("inscriber", output));
    }

    protected static Identifier getTransformPath(ItemLike output) {
        return AE2CrystalScience.makeId(getPrefixedItemName("transform", output));
    }

    protected static String getPrefixedItemName(String prefix, ItemLike item) {
        return prefix + "/" + getItemName(item);
    }

    protected static String getHasName(ItemLike item) {
        return "has_" + getItemName(item);
    }

    protected static String getItemName(ItemLike item) {
        return BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
    }

    protected static String getConversionRecipeName(ItemLike result, ItemLike material) {
        return getItemName(result) + "_from_" + getItemName(material);
    }

    protected static String sanitize(Identifier id) {
        // namespace:path/xxx -> namespace_path_xxx
        return id.getNamespace() + "_" + id.getPath().replace('/', '_');
    }

    // 其他工具
    public static ItemStackTemplate enchantedItem(HolderLookup.Provider registries, ItemLike item, int count, ResourceKey<Enchantment> enchantKey, int level) {
        return enchantedItem(registries, item, count, Map.of(enchantKey, level));
    }

    public static ItemStackTemplate enchantedItem(HolderLookup.Provider registries, ItemLike item, int count, Map<ResourceKey<Enchantment>, Integer> enchants) {
        ItemStack stack = new ItemStack(item, count);

        var mutable = new ItemEnchantments.Mutable(ItemEnchantments.EMPTY);
        for (var e : enchants.entrySet()) {
            var holder = registries.lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(e.getKey());
            int level = e.getValue() == null ? 1 : e.getValue();
            if (level > 0) mutable.set(holder, level);
        }

        if (stack.is(Items.ENCHANTED_BOOK)) {
            stack.set(DataComponents.STORED_ENCHANTMENTS, mutable.toImmutable());
        } else {
            stack.set(DataComponents.ENCHANTMENTS, mutable.toImmutable());
        }

        return ItemStackTemplate.fromNonEmptyStack(stack);
    }
}
