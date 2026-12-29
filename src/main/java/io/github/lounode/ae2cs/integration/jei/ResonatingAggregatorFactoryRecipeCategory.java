package io.github.lounode.ae2cs.integration.jei;

import io.github.lounode.ae2cs.AE2CrystalScience;
import io.github.lounode.ae2cs.client.gui.icon.AECSBlitter;
import io.github.lounode.ae2cs.client.gui.widgets.AdvancedProgressBar;
import io.github.lounode.ae2cs.common.init.AECSBlocks;
import io.github.lounode.ae2cs.common.recipe.crystal_aggregator.ResonatingAggregatorFactoryRecipe;

import appeng.menu.interfaces.IProgressProvider;

import net.minecraft.util.Util;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.RecipeHolder;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.ITooltipBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.drawable.IDrawableStatic;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;

import java.util.Arrays;

import net.minecraft.world.item.ItemStack;
public class ResonatingAggregatorFactoryRecipeCategory implements IRecipeCategory<RecipeHolder<ResonatingAggregatorFactoryRecipe>> {

    public static final IRecipeType<RecipeHolder<ResonatingAggregatorFactoryRecipe>> RECIPE_TYPE = IRecipeHolderType.create(AE2CrystalScience.makeId("resonating_aggregator_factory"));

    private static final Rect2i ENERGY_TOOLTIP_AREA = new Rect2i(132, 22, 6, 18);
    private static final int ANIM_DURATION_MS = 3_000;

    private final IDrawableStatic background;
    private final IDrawable icon;
    private final IDrawable fluidCellOverlay;
    private final AdvancedProgressBar energyRateBar;
    private final AdvancedProgressBar workingProgressBar;
    private long animStartMs = -1L;

    public ResonatingAggregatorFactoryRecipeCategory(IJeiHelpers helpers) {
        var gui = helpers.getGuiHelper();
        background = gui.drawableBuilder(
                AE2CrystalScience.makeId("textures/gui/resonating_aggregator_factory_menu.png"),
                7, 19, 162, 62)
                .setTextureSize(256, 256)
                .build();
        icon = gui.createDrawableItemLike(AECSBlocks.RESONATING_AGGREGATOR_FACTORY_BLOCK);
        fluidCellOverlay = gui.drawableBuilder(AECSBlitter.STATES_TEXTURE, 0, 196, 18, 60)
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
        energyRateBar.setX(132);
        energyRateBar.setY(22);
        workingProgressBar = new AdvancedProgressBar(animation,
                AECSBlitter.resonatingAggregatorFactoryProgressBase,
                AECSBlitter.resonatingAggregatorFactoryProgress,
                AdvancedProgressBar.FillMode.LEFT_TO_RIGHT);
        workingProgressBar.setX(86);
        workingProgressBar.setY(16);
    }

    @Override
    public IRecipeType<RecipeHolder<ResonatingAggregatorFactoryRecipe>> getRecipeType() {
        return RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.ae2cs.resonating_aggregator_factory");
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public int getWidth() {
        return background.getWidth();
    }

    @Override
    public int getHeight() {
        return background.getHeight();
    }

    @Override
    public void draw(RecipeHolder<ResonatingAggregatorFactoryRecipe> recipe, IRecipeSlotsView slots, GuiGraphicsExtractor graphics, double mouseX, double mouseY) {
        background.draw(graphics);
        energyRateBar.extractWidgetRenderState(graphics, (int) mouseX, (int) mouseY, 0.0f);
        workingProgressBar.extractWidgetRenderState(graphics, (int) mouseX, (int) mouseY, 0.0f);
    }

    @Override
    public void getTooltip(ITooltipBuilder tooltip, RecipeHolder<ResonatingAggregatorFactoryRecipe> recipe, IRecipeSlotsView slots, double mouseX, double mouseY) {
        if (ENERGY_TOOLTIP_AREA.contains((int) mouseX, (int) mouseY)) {
            tooltip.add(Component.translatable("ae2cs.integration.jei.recipe_category.energy_cost.tooltip", recipe.value().energyCost()));
        }
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<ResonatingAggregatorFactoryRecipe> holder, IFocusGroup focuses) {
        var recipe = holder.value();
        for (int i = 0; i < recipe.required().size(); i++) {
            var sized = recipe.required().get(i);
            builder.addInputSlot(27 + i % 3 * 18, 5 + i / 3 * 18)
                    .addItemStacks(sized.ingredient().getValues().stream()
                            .map(h -> new ItemStack(h.value(), sized.count()))
                            .toList());
        }
        builder.addOutputSlot(113, 5).addItemStack(recipe.result().copy());

        if (recipe.fluidInput() != null) {
            var input = builder.addInputSlot(2, 2).setFluidRenderer(16_000, true, 16, 58)
                    .setOverlay(fluidCellOverlay, -1, -1);
            var fluidInput = recipe.fluidInput();
            for (var fluid : fluidInput.ingredient().fluids()) {
                input.addFluidStack(fluid.value(), fluidInput.amount());
            }
        }
        var fluidOutput = recipe.fluidOutput();
        if (!fluidOutput.isEmpty()) {
            builder.addOutputSlot(144, 2).setFluidRenderer(16_000, true, 16, 58)
                    .setOverlay(fluidCellOverlay, -1, -1)
                    .addFluidStack(fluidOutput.getFluid(), fluidOutput.getAmount());
        }
    }

    private int getAnimMsInCycle() {
        long now = Util.getMillis();
        if (animStartMs < 0L) {
            animStartMs = now;
        }
        long elapsed = now - animStartMs;
        return (int) (elapsed % ANIM_DURATION_MS);
    }
}
