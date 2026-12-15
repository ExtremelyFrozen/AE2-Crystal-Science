package io.github.lounode.ae2cs.common.recipe;

import io.github.lounode.ae2cs.common.init.AECSRecipeSerializers;

import appeng.core.definitions.AEItems;

import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

import com.mojang.serialization.MapCodec;

public class QuartzKnifeCraftingRecipe extends ShapedRecipe {

    public QuartzKnifeCraftingRecipe(ShapedRecipePattern pattern, ItemStack result) {
        super("", CraftingBookCategory.MISC, pattern, result);
    }

    private QuartzKnifeCraftingRecipe(ShapedRecipe recipe) {
        super(recipe.getGroup(), recipe.category(), recipe.pattern, recipe.getResultItem(null), recipe.showNotification());
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        var remaining = super.getRemainingItems(input);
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
    public RecipeSerializer<?> getSerializer() {
        return AECSRecipeSerializers.QUARTZ_KNIFE_CRAFTING.get();
    }

    public static class Serializer implements RecipeSerializer<QuartzKnifeCraftingRecipe> {

        @Override
        public MapCodec<QuartzKnifeCraftingRecipe> codec() {
            return ShapedRecipe.Serializer.CODEC.xmap(QuartzKnifeCraftingRecipe::new, recipe -> recipe);
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, QuartzKnifeCraftingRecipe> streamCodec() {
            return ShapedRecipe.Serializer.STREAM_CODEC.map(QuartzKnifeCraftingRecipe::new, recipe -> recipe);
        }
    }
}
