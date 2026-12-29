package io.github.lounode.ae2cs.common.recipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingBookCategory;

import com.mojang.serialization.MapCodec;

public class ResonatingLinkerClearRecipeSerializer {

    public static final MapCodec<ResonatingLinkerClearRecipe> CODEC = CraftingBookCategory.CODEC
            .fieldOf("category")
            .orElse(CraftingBookCategory.MISC)
            .xmap(ResonatingLinkerClearRecipe::new, ResonatingLinkerClearRecipe::category);

    public static final StreamCodec<RegistryFriendlyByteBuf, ResonatingLinkerClearRecipe> STREAM_CODEC = StreamCodec.of(
            (RegistryFriendlyByteBuf buf, ResonatingLinkerClearRecipe recipe) -> CraftingBookCategory.STREAM_CODEC.encode(buf, recipe.category()),
            buf -> new ResonatingLinkerClearRecipe(CraftingBookCategory.STREAM_CODEC.decode(buf)));
}