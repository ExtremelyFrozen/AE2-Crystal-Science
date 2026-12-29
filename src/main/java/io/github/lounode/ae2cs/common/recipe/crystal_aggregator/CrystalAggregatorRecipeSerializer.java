package io.github.lounode.ae2cs.common.recipe.crystal_aggregator;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;public final class CrystalAggregatorRecipeSerializer {

    private static final Codec<ItemStack> ITEM_STACK_CODEC = ItemStackTemplate.CODEC.xmap(
            ItemStackTemplate::create,
            ItemStackTemplate::fromNonEmptyStack);

    public static final MapCodec<CrystalAggregatorRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_a").forGetter(r -> java.util.Optional.ofNullable(r.inputA())),
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_b").forGetter(r -> java.util.Optional.ofNullable(r.inputB())),
            SizedIngredient.NESTED_CODEC.optionalFieldOf("input_c").forGetter(r -> java.util.Optional.ofNullable(r.inputC())),
            ITEM_STACK_CODEC.fieldOf("result").forGetter(CrystalAggregatorRecipe::result),
            SizedFluidIngredient.CODEC.optionalFieldOf("fluid_input").forGetter(r -> java.util.Optional.ofNullable(r.fluidInput())),
            FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_output").forGetter(r -> r.fluidOutput().isEmpty() ? java.util.Optional.empty() : java.util.Optional.of(r.fluidOutput())),
            Codec.INT.optionalFieldOf("energy_cost", 200).forGetter(CrystalAggregatorRecipe::energyCost)).apply(inst,
                    (a, b, c, result, fluidInput, fluidOutput, energyCost) -> new CrystalAggregatorRecipe(
                            a.orElse(null), b.orElse(null), c.orElse(null), result, fluidInput.orElse(null), fluidOutput.orElse(FluidStack.EMPTY), energyCost)));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrystalAggregatorRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputA()));
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputB()));
                ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.inputC()));
                ItemStack.STREAM_CODEC.encode(buf, recipe.result());
                ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).encode(buf, java.util.Optional.ofNullable(recipe.fluidInput()));
                FluidStack.OPTIONAL_STREAM_CODEC.encode(buf, recipe.fluidOutput());
                ByteBufCodecs.VAR_INT.encode(buf, recipe.energyCost());
            }, buf -> new CrystalAggregatorRecipe(
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    ByteBufCodecs.optional(SizedIngredient.STREAM_CODEC).decode(buf).orElse(null), ItemStack.STREAM_CODEC.decode(buf),
                    ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC).decode(buf).orElse(null),
                    FluidStack.OPTIONAL_STREAM_CODEC.decode(buf), ByteBufCodecs.VAR_INT.decode(buf)));
}
