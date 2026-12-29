package io.github.lounode.ae2cs.common.recipe.crystal_aggregator;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.common.crafting.SizedIngredient;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.crafting.SizedFluidIngredient;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;public final class ResonatingAggregatorFactoryRecipeSerializer {

    private static final Codec<ItemStack> ITEM_STACK_CODEC = ItemStackTemplate.CODEC.xmap(
            ItemStackTemplate::create,
            ItemStackTemplate::fromNonEmptyStack);

    public static final MapCodec<ResonatingAggregatorFactoryRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            SizedIngredient.NESTED_CODEC.listOf(1, ResonatingAggregatorFactoryRecipe.MAX_INPUTS)
                    .fieldOf("inputs").forGetter(ResonatingAggregatorFactoryRecipe::required),
            ITEM_STACK_CODEC.fieldOf("result").forGetter(ResonatingAggregatorFactoryRecipe::result),
            SizedFluidIngredient.CODEC.optionalFieldOf("fluid_input").forGetter(recipe -> Optional.ofNullable(recipe.fluidInput())),
            FluidStack.OPTIONAL_CODEC.optionalFieldOf("fluid_output", FluidStack.EMPTY).forGetter(ResonatingAggregatorFactoryRecipe::fluidOutput),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("energy_cost", 200).forGetter(ResonatingAggregatorFactoryRecipe::energyCost)).apply(instance, (inputs, result, fluidInput, fluidOutput, energyCost) -> new ResonatingAggregatorFactoryRecipe(inputs, result, fluidInput.orElse(null), fluidOutput, energyCost)));

    public static final StreamCodec<RegistryFriendlyByteBuf, ResonatingAggregatorFactoryRecipe> STREAM_CODEC = StreamCodec.composite(
            SizedIngredient.STREAM_CODEC.apply(ByteBufCodecs.list(ResonatingAggregatorFactoryRecipe.MAX_INPUTS)),
            ResonatingAggregatorFactoryRecipe::required,
            ItemStack.STREAM_CODEC, ResonatingAggregatorFactoryRecipe::result,
            ByteBufCodecs.optional(SizedFluidIngredient.STREAM_CODEC), recipe -> Optional.ofNullable(recipe.fluidInput()),
            FluidStack.OPTIONAL_STREAM_CODEC, ResonatingAggregatorFactoryRecipe::fluidOutput,
            ByteBufCodecs.VAR_INT, ResonatingAggregatorFactoryRecipe::energyCost,
            (inputs, result, fluidInput, fluidOutput, energyCost) -> new ResonatingAggregatorFactoryRecipe(inputs, result, fluidInput.orElse(null), fluidOutput, energyCost));
}
