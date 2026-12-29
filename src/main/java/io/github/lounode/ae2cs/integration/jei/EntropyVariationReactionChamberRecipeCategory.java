package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;

import appeng.menu.interfaces.IProgressProvider;
import appeng.recipes.entropy.EntropyMode;
import appeng.recipes.entropy.EntropyRecipe;

import net.minecraft.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.world.item.ItemStackTemplate;
public class EntropyVariationReactionChamberRecipeCategory implements IRecipeCategory<RecipeHolder<EntropyRecipe>> {

    private static final int BACKGROUND_HEIGHT = 62;
    private static final int RECIPE_HEIGHT = BACKGROUND_HEIGHT;
    private static final float MODE_TEXT_SCALE = 0.75f;
    private static final int MODE_TEXT_Y = 50;
    private static final Identifier AE2_EMI_TEXTURE = Identifier.fromNamespaceAndPath("ae2", "textures/guis/jei.png");

    public static final IRecipeType<RecipeHolder<EntropyRecipe>> RECIPE_TYPE = IRecipeHolderType.create(
            AE2CrystalScience.makeId("entropy_variation_reaction_chamber"));

    private final IDrawableStatic background;
    private final IDrawable icon;
    private final IDrawable fluidCellOverlay;
    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;

    private static final int ANIM_DURATION_MS = 3_000;
    private long animStartMs = -1L;

    public EntropyVariationReactionChamberRecipeCategory(IJeiHelpers jeiHelper) {
        var guiHelper = jeiHelper.getGuiHelper();
        this.background = guiHelper.drawableBuilder(
                AE2CrystalScience.makeId("textures/gui/entropy_variation_reaction_chamber_menu.png"),
                7, 19, 162, 62)
                .setTextureSize(256, 256)
                .build();
        this.icon = guiHelper.createDrawableItemLike(AECSBlocks.ENTROPY_VARIATION_REACTION_CHAMBER_BLOCK);
        this.fluidCellOverlay = guiHelper.drawableBuilder(AECSBlitter.STATES_TEXTURE, 0, 196, 18, 60)
                .setTextureSize(256, 256)
                .build();

        IProgressProvider animation = new IProgressProvider() {

            @Override
            public int getCurrentProgress() {
                return getAnimMsInCycle();
            }

            @Override
            public int getMaxProgress() {
                return ANIM_DURATION_MS;
            }
        };
        energyRateBar = new AdvancedProgressBar(animation, AECSBlitter.energyBarBase, AECSBlitter.energyBarOverlay,
                AdvancedProgressBar.FillMode.BOTTOM_TO_TOP);
        energyRateBar.setX(128);
        energyRateBar.setY(21);
        workingProgressBar = new AdvancedProgressBar(animation,
                AECSBlitter.entropyVariationProgressBase, AECSBlitter.entropyVariationProgress,
                AdvancedProgressBar.FillMode.LEFT_TO_RIGHT);
        workingProgressBar.setX(65);
        workingProgressBar.setY(22);
    }

    @Override
    public @NotNull IRecipeType<RecipeHolder<EntropyRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return RECIPE_HEIGHT;
    }

    @Override
    public void draw(@NotNull RecipeHolder<EntropyRecipe> recipe, @NotNull IRecipeSlotsView recipeSlotsView,
                     @NotNull GuiGraphicsExtractor guiGraphics, double mouseX, double mouseY) {
        background.draw(guiGraphics);
        energyRateBar.extractWidgetRenderState(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
        workingProgressBar.extractWidgetRenderState(guiGraphics, (int) mouseX, (int) mouseY, 0.0f);
        drawModeText(guiGraphics, recipe.value().getMode());
    }

    @Override
    public @NotNull Component getTitle() {
        return Component.translatable("block.ae2cs.entropy_variation_reaction_chamber");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(@NotNull IRecipeLayoutBuilder builder, @NotNull RecipeHolder<EntropyRecipe> holder,
                          @NotNull IFocusGroup focuses) {
        var recipe = holder.value();
        recipe.getInput().fluid().map(EntropyRecipe.FluidInput::fluid).filter(fluid -> fluid != Fluids.EMPTY)
                .ifPresent(fluid -> addFluidSlot(builder.addInputSlot(2, 2), fluid, getFluidInputAmount(recipe)));
        recipe.getInput().block().ifPresent(block -> builder.addInputSlot(39, 22)
                .addItemStack(block.block().asItem().getDefaultInstance()));

        List<ItemStack> itemOutputs = new ArrayList<>(4);
        recipe.getOutput().block().filter(block -> !block.block().defaultBlockState().isAir())
                .ifPresent(block -> itemOutputs.add(block.block().asItem().getDefaultInstance()));
        recipe.getDrops().stream().limit(4 - itemOutputs.size()).map(ItemStackTemplate::create).forEach(itemOutputs::add);

        recipe.getOutput().fluid().map(EntropyRecipe.FluidOutput::fluid).filter(fluid -> fluid != Fluids.EMPTY)
                .ifPresent(fluid -> addFluidSlot(builder.addOutputSlot(144, 2), fluid, 1000));

        int outputIndex = 0;
        for (int i = 0; i < 4; i++) {
            var slot = builder.addOutputSlot(91 + (i % 2) * 18, 13 + (i / 2) * 18);
            if (outputIndex < itemOutputs.size()) {
                slot.addItemStack(itemOutputs.get(outputIndex++));
            }
        }
    }

    private void addFluidSlot(IRecipeSlotBuilder slot, Fluid fluid, long amount) {
        // JEI indexes source fluids; the machine selects flowing state through its fluid mode.
        Fluid displayFluid = fluid instanceof FlowingFluid flowingFluid ? flowingFluid.getSource() : fluid;
        slot.setFluidRenderer(16_000, true, 16, 58)
                .setOverlay(fluidCellOverlay, -1, -1)
                .addFluidStack(displayFluid, amount);
        if (fluid != displayFluid) {
            slot.addRichTooltipCallback((view, tooltip) -> tooltip.add(Component.translatable("ae2cs.tooltip.fluid_flowing")));
        }
    }

    private int getAnimMsInCycle() {
        long now = Util.getMillis();
        if (animStartMs < 0L) {
            animStartMs = now;
        }
        return (int) ((now - animStartMs) % ANIM_DURATION_MS);
    }

    private static long getFluidInputAmount(EntropyRecipe recipe) {
        boolean isSnowballRecipe = recipe.getInput().fluid()
                .map(input -> input.fluid() == Fluids.FLOWING_WATER)
                .orElse(false) && recipe.getDrops().stream().anyMatch(drop -> drop.is(Items.SNOWBALL));
        return isSnowballRecipe ? 250 : 1000;
    }

    private static Component getModeText(EntropyMode mode) {
        return switch (mode) {
            case HEAT -> Component.translatable("ae2cs.recipe.entropy_variation_reaction_chamber.mode.increase", 1600);
            case COOL -> Component.translatable("ae2cs.recipe.entropy_variation_reaction_chamber.mode.decrease", 1600);
        };
    }

    private void drawModeText(GuiGraphicsExtractor guiGraphics, EntropyMode mode) {
        var font = Minecraft.getInstance().font;
        Component text = getModeText(mode);
        guiGraphics.pose().pushMatrix();
        guiGraphics.pose().scale(MODE_TEXT_SCALE, MODE_TEXT_SCALE);
        int x = (int) (getWidth() / (2.0f * MODE_TEXT_SCALE) - font.width(text) / 2.0f);
        int y = (int) (MODE_TEXT_Y / MODE_TEXT_SCALE);
        int iconU = mode == EntropyMode.HEAT ? 0 : 6;
        guiGraphics.blit(AE2_EMI_TEXTURE, x - 9, y + 1, iconU, 68, 6, 6, 256, 256);
        guiGraphics.text(font, text, x, y, 0x7E7E7E, false);
        guiGraphics.pose().popMatrix();
    }
}
