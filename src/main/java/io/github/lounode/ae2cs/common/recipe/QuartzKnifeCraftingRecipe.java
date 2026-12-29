package io.github.lounode.ae2cs.common.recipe;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;

import appeng.core.definitions.AEItems;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.PlacementInfo;
import net.minecraft.world.item.crafting.RecipeBookCategory;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;
import net.minecraft.world.level.Level;

import com.mojang.serialization.MapCodec;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;

import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.world.item.ItemStackTemplate;

public class QuartzKnifeCraftingRecipe implements CraftingRecipe {

    public static final MapCodec<QuartzKnifeCraftingRecipe> CODEC = ShapedRecipe.MAP_CODEC.xmap(
            QuartzKnifeCraftingRecipe::new,
            recipe -> recipe.delegate);

    public static final StreamCodec<RegistryFriendlyByteBuf, QuartzKnifeCraftingRecipe> STREAM_CODEC = ShapedRecipe.STREAM_CODEC.map(
            QuartzKnifeCraftingRecipe::new,
            recipe -> recipe.delegate);

    private final ShapedRecipe delegate;

    public QuartzKnifeCraftingRecipe(ShapedRecipePattern pattern, ItemStack result) {
        this(new ShapedRecipe(
                RecipeBuilder.createCraftingCommonInfo(true),
                RecipeBuilder.createCraftingBookInfo(net.minecraft.data.recipes.RecipeCategory.MISC, ""),
                pattern,
                ItemStackTemplate.fromNonEmptyStack(result)));
    }
    public QuartzKnifeCraftingRecipe(ShapedRecipe delegate) {
        this.delegate = delegate;
    }

    @Override
    public @NotNull NonNullList<ItemStack> getRemainingItems(@NotNull CraftingInput input) {
        var remaining = delegate.getRemainingItems(input);
        for (int slot = 0; slot < input.size(); slot++) {
            var stack = input.getItem(slot);
            if (!AEItems.CERTUS_QUARTZ_KNIFE.is(stack)) continue;

            var knife = stack.copyWithCount(1);
            knife.setDamageValue(knife.getDamageValue() + 1);
            remaining.set(slot, knife.getDamageValue() < knife.getMaxDamage() ? knife : ItemStack.EMPTY);
        }
        return remaining;
    }

    @Override
    public @NotNull RecipeSerializer<? extends CraftingRecipe> getSerializer() {
        return AECSRecipeSerializers.QUARTZ_KNIFE_CRAFTING.get();
    }

    @Override
    public boolean matches(@NotNull CraftingInput input, @NotNull Level level) {
        return delegate.matches(input, level);
    }

    @Override
    public @NotNull ItemStack assemble(@NotNull CraftingInput input) {
        return delegate.assemble(input);
    }

    @Override
    public @NotNull CraftingBookCategory category() {
        return delegate.category();
    }

    @Override
    public @NotNull RecipeType<CraftingRecipe> getType() {
        return RecipeType.CRAFTING;
    }

    @Override
    public @NotNull RecipeBookCategory recipeBookCategory() {
        return delegate.recipeBookCategory();
    }

    @Override
    public boolean showNotification() {
        return delegate.showNotification();
    }

    @Override
    public @NotNull String group() {
        return delegate.group();
    }

    @Override
    public @NotNull PlacementInfo placementInfo() {
        return delegate.placementInfo();
    }

    public List<Optional<Ingredient>> getIngredients() {
        return delegate.getIngredients();
    }
}