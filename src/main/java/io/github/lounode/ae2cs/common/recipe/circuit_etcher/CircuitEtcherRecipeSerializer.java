package io.github.lounode.ae2cs.common.recipe.circuit_etcher;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.crafting.SizedIngredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;public final class CircuitEtcherRecipeSerializer {

    private static final Codec<ItemStack> ITEM_STACK_CODEC = ItemStackTemplate.CODEC.xmap(
            ItemStackTemplate::create,
            ItemStackTemplate::fromNonEmptyStack);

    public static final MapCodec<CircuitEtcherRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_a").forGetter(r -> java.util.Optional.ofNullable(r.inputA())),
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_b").forGetter(r -> java.util.Optional.ofNullable(r.inputB())),
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_c").forGetter(r -> java.util.Optional.ofNullable(r.inputC())),
            ITEM_STACK_CODEC.fieldOf("result").forGetter(CircuitEtcherRecipe::result),
            Codec.INT.optionalFieldOf("energy_cost", 3200).forGetter(CircuitEtcherRecipe::energyCost)).apply(inst,
                    (a, b, c, result, energyCost) -> new CircuitEtcherRecipe(a.orElse(null), b.orElse(null), c.orElse(null), result, energyCost)));

    public static final StreamCodec<RegistryFriendlyByteBuf, CircuitEtcherRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputA()));
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputB()));
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputC()));
                ItemStack.STREAM_CODEC.encode(buf, recipe.result());
                ByteBufCodecs.VAR_INT.encode(buf, recipe.energyCost());
            }, buf -> new CircuitEtcherRecipe(
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    ItemStack.STREAM_CODEC.decode(buf), ByteBufCodecs.VAR_INT.decode(buf)));
}
