package io.github.lounode.ae2cs.common.recipe.mother_rock_growth;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.RecipeSerializer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;public final class MotherRockGrowthRecipeSerializer {

    private static final Codec<Identifier> ITEM_REF_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter((Identifier id) -> id))
            .apply(instance, (Identifier id) -> id));

    private static final Codec<MotherRockGrowthRecipe.Decay> DECAY_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("result").forGetter(MotherRockGrowthRecipe.Decay::result),
            Codec.doubleRange(0.0D, 1.0D).fieldOf("chance").forGetter(MotherRockGrowthRecipe.Decay::chance))
            .apply(instance, MotherRockGrowthRecipe.Decay::new));

    private static final Codec<MotherRockGrowthRecipe.Budding> BUDDING_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("block").forGetter(MotherRockGrowthRecipe.Budding::block),
            DECAY_CODEC.optionalFieldOf("decay").forGetter(MotherRockGrowthRecipe.Budding::decayOptional))
            .apply(instance, (block, decay) -> new MotherRockGrowthRecipe.Budding(block, decay.orElse(null))));

    private static final Codec<List<MotherRockGrowthRecipe.Budding>> BUDDING_LIST_CODEC = BUDDING_CODEC.listOf().validate(budding -> {
        if (budding.isEmpty()) {
            return DataResult.error(() -> "Mother rock growth recipe requires at least one budding block");
        }
        Set<Identifier> seen = new HashSet<>();
        for (MotherRockGrowthRecipe.Budding entry : budding) {
            if (!seen.add(entry.block())) {
                return DataResult.error(() -> "Duplicate budding block " + entry.block());
            }
        }
        return DataResult.success(budding);
    });

    private static final Codec<MotherRockGrowthRecipe.Stages> STAGES_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ITEM_REF_CODEC.fieldOf("small").forGetter(MotherRockGrowthRecipe.Stages::small),
            ITEM_REF_CODEC.fieldOf("medium").forGetter(MotherRockGrowthRecipe.Stages::medium),
            ITEM_REF_CODEC.fieldOf("large").forGetter(MotherRockGrowthRecipe.Stages::large),
            ITEM_REF_CODEC.fieldOf("cluster").forGetter(MotherRockGrowthRecipe.Stages::cluster))
            .apply(instance, MotherRockGrowthRecipe.Stages::new));

    private static final Codec<MotherRockGrowthRecipe.Products> PRODUCTS_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ITEM_REF_CODEC.optionalFieldOf("dust").forGetter(MotherRockGrowthRecipe.Products::dustOptional),
            ITEM_REF_CODEC.optionalFieldOf("crystal").forGetter(MotherRockGrowthRecipe.Products::crystalOptional))
            .apply(instance, (dust, crystal) -> new MotherRockGrowthRecipe.Products(dust.orElse(null), crystal.orElse(null))));

    public static final MapCodec<MotherRockGrowthRecipe> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BUDDING_LIST_CODEC.fieldOf("budding").forGetter(MotherRockGrowthRecipe::budding),
            STAGES_CODEC.fieldOf("stages").forGetter(MotherRockGrowthRecipe::stages),
            PRODUCTS_CODEC.optionalFieldOf("products")
                    .forGetter(recipe -> recipe.products().isEmpty() ? Optional.empty() : Optional.of(recipe.products())),
            Codec.INT.optionalFieldOf("priority", 0).forGetter(MotherRockGrowthRecipe::priority))
            .apply(instance, (budding, stages, products, priority) -> new MotherRockGrowthRecipe(
                    budding, stages, products.orElse(MotherRockGrowthRecipe.Products.NONE), priority)));

    public static final StreamCodec<RegistryFriendlyByteBuf, MotherRockGrowthRecipe> STREAM_CODEC = StreamCodec.of(
            (buf, recipe) -> {
                buf.writeVarInt(recipe.budding().size());
                for (MotherRockGrowthRecipe.Budding entry : recipe.budding()) {
                    Identifier.STREAM_CODEC.encode(buf, entry.block());
                    buf.writeBoolean(entry.decay() != null);
                    if (entry.decay() != null) {
                        Identifier.STREAM_CODEC.encode(buf, entry.decay().result());
                        buf.writeDouble(entry.decay().chance());
                    }
                }
                Identifier.STREAM_CODEC.encode(buf, recipe.stages().small());
                Identifier.STREAM_CODEC.encode(buf, recipe.stages().medium());
                Identifier.STREAM_CODEC.encode(buf, recipe.stages().large());
                Identifier.STREAM_CODEC.encode(buf, recipe.stages().cluster());
                buf.writeBoolean(recipe.products().dust() != null);
                if (recipe.products().dust() != null) {
                    Identifier.STREAM_CODEC.encode(buf, recipe.products().dust());
                }
                buf.writeBoolean(recipe.products().crystal() != null);
                if (recipe.products().crystal() != null) {
                    Identifier.STREAM_CODEC.encode(buf, recipe.products().crystal());
                }
                buf.writeVarInt(recipe.priority());
            },
            buf -> {
                int buddingCount = buf.readVarInt();
                List<MotherRockGrowthRecipe.Budding> budding = new ArrayList<>(buddingCount);
                for (int i = 0; i < buddingCount; i++) {
                    Identifier block = Identifier.STREAM_CODEC.decode(buf);
                    MotherRockGrowthRecipe.Decay decay = null;
                    if (buf.readBoolean()) {
                        Identifier result = Identifier.STREAM_CODEC.decode(buf);
                        double chance = buf.readDouble();
                        decay = new MotherRockGrowthRecipe.Decay(result, chance);
                    }
                    budding.add(new MotherRockGrowthRecipe.Budding(block, decay));
                }
                Identifier small = Identifier.STREAM_CODEC.decode(buf);
                Identifier medium = Identifier.STREAM_CODEC.decode(buf);
                Identifier large = Identifier.STREAM_CODEC.decode(buf);
                Identifier cluster = Identifier.STREAM_CODEC.decode(buf);
                MotherRockGrowthRecipe.Stages stages = new MotherRockGrowthRecipe.Stages(small, medium, large, cluster);
                Identifier dust = buf.readBoolean() ? Identifier.STREAM_CODEC.decode(buf) : null;
                Identifier crystal = buf.readBoolean() ? Identifier.STREAM_CODEC.decode(buf) : null;
                MotherRockGrowthRecipe.Products products = new MotherRockGrowthRecipe.Products(dust, crystal);
                int priority = buf.readVarInt();
                return new MotherRockGrowthRecipe(budding, stages, products, priority);
            });
}
