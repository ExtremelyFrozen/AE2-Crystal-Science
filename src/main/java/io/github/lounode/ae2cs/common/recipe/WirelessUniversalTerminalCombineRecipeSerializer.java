package io.github.lounode.ae2cs.common.recipe;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.CraftingBookCategory;

import com.mojang.serialization.MapCodec;

public class WirelessUniversalTerminalCombineRecipeSerializer {

    public static final MapCodec<WirelessUniversalTerminalCombineRecipe> CODEC = CraftingBookCategory.CODEC
            .fieldOf("category")
            .orElse(CraftingBookCategory.MISC)
            .xmap(WirelessUniversalTerminalCombineRecipe::new, WirelessUniversalTerminalCombineRecipe::category);

    public static final StreamCodec<RegistryFriendlyByteBuf, WirelessUniversalTerminalCombineRecipe> STREAM_CODEC = StreamCodec.of(
            (RegistryFriendlyByteBuf buf, WirelessUniversalTerminalCombineRecipe recipe) -> CraftingBookCategory.STREAM_CODEC.encode(buf, recipe.category()),
            buf -> new WirelessUniversalTerminalCombineRecipe(CraftingBookCategory.STREAM_CODEC.decode(buf)));
}