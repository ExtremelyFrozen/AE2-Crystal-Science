package io.github.lounode.ae2cs.common.recipe.crystal_growth;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class CrystalGrowthRecipeSerializer implements RecipeSerializer<CrystalGrowthRecipe> {

    private static final Codec<ItemStack> RESULT_CODEC = ItemStack.CODEC.validate(stack -> {
        if (stack.isEmpty() || stack.getCount() <= 0) {
            return DataResult.error(() -> "Crystal growth result must be non-empty");
        }
        return DataResult.success(stack);
    });

    private static final Codec<CrystalGrowthRecipe.Stage> STAGE_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.intRange(1, 99).fieldOf("percent").forGetter(CrystalGrowthRecipe.Stage::percent),
            ItemStack.CODEC.fieldOf("item").forGetter(CrystalGrowthRecipe.Stage::item))
            .apply(instance, CrystalGrowthRecipe.Stage::new));

    private static final Codec<List<CrystalGrowthRecipe.Stage>> STAGES_CODEC = STAGE_CODEC.listOf().validate(stages -> {
        int previousPercent = 0;
        for (CrystalGrowthRecipe.Stage stage : stages) {
            if (stage.item().isEmpty() || stage.item().getCount() != 1) {
                return DataResult.error(() -> "Crystal growth stage item must be a single non-empty item");
            }
            if (stage.percent() <= previousPercent) {
                return DataResult.error(() -> "Crystal growth stages must be ordered by strictly increasing percent");
            }
            previousPercent = stage.percent();
        }
        return DataResult.success(stages);
    });

    public static final MapCodec<CrystalGrowthRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Ingredient.CODEC_NONEMPTY.fieldOf("ingredient").forGetter(CrystalGrowthRecipe::ingredient),
            RESULT_CODEC.fieldOf("result").forGetter(CrystalGrowthRecipe::result),
            Codec.intRange(1, Integer.MAX_VALUE).optionalFieldOf("ticks", CrystalGrowthRecipe.DEFAULT_TICKS)
                    .forGetter(CrystalGrowthRecipe::ticks),
            STAGES_CODEC.optionalFieldOf("stages", List.of()).forGetter(CrystalGrowthRecipe::stages),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(CrystalGrowthRecipe::priority))
            .apply(instance, CrystalGrowthRecipe::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CrystalGrowthRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                Ingredient.CONTENTS_STREAM_CODEC.encode(buf, recipe.ingredient());
                ItemStack.STREAM_CODEC.encode(buf, recipe.result());
                buf.writeVarInt(recipe.ticks());
                buf.writeVarInt(recipe.stages().size());
                for (CrystalGrowthRecipe.Stage stage : recipe.stages()) {
                    buf.writeVarInt(stage.percent());
                    ItemStack.STREAM_CODEC.encode(buf, stage.item());
                }
                buf.writeVarInt(recipe.priority());
            },
            buf -> {
                Ingredient ingredient = Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
                ItemStack result = ItemStack.STREAM_CODEC.decode(buf);
                int ticks = buf.readVarInt();
                int stageCount = buf.readVarInt();
                List<CrystalGrowthRecipe.Stage> stages = new java.util.ArrayList<>(stageCount);
                for (int i = 0; i < stageCount; i++) {
                    stages.add(new CrystalGrowthRecipe.Stage(buf.readVarInt(), ItemStack.STREAM_CODEC.decode(buf)));
                }
                int priority = buf.readVarInt();
                return new CrystalGrowthRecipe(ingredient, result, ticks, stages, priority);
            });

    @Override
    public @NotNull MapCodec<CrystalGrowthRecipe> codec() {
        return CODEC;
    }

    @Override
    public @NotNull StreamCodec<RegistryFriendlyByteBuf, CrystalGrowthRecipe> streamCodec() {
        return STREAM_CODEC;
    }
}
