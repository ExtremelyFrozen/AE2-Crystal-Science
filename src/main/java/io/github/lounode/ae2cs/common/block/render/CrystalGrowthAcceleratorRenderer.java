package io.github.lounode.ae2cs.common.block.render;

import io.github.lounode.ae2cs.common.block.entity.CrystalGrowthChamberBlockEntity;
import io.github.lounode.ae2cs.common.init.AECSBlocks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import com.mojang.blaze3d.vertex.PoseStack;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class CrystalGrowthAcceleratorRenderer implements BlockEntityRenderer<CrystalGrowthChamberBlockEntity, CrystalGrowthAcceleratorRenderer.State> {

    private static final float CENTER_CROP_START = 3.0f / 16.0f;
    private static final float CENTER_CROP_SIZE = 10.0f / 16.0f;
    private static final int[] EMPTY_TINTS = new int[0];

    public CrystalGrowthAcceleratorRenderer(BlockEntityRendererProvider.Context context) {}

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public void extractRenderState(CrystalGrowthChamberBlockEntity be, State state, float partialTick,
                                   Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
        BlockEntityRenderer.super.extractRenderState(be, state, partialTick, cameraPosition, breakProgress);
        state.blockState = null;
        state.light = 0;

        if (be.getLevel() == null || !be.getBlockState().is(AECSBlocks.CRYSTAL_GROWTH_ACCELERATOR_BLOCK.get())) {
            return;
        }

        Block block = be.getAcceleratorDisplayBlock();
        if (block == null) {
            return;
        }

        state.light = LevelRenderer.getLightCoords(be.getLevel(), be.getBlockPos().above());
        state.blockState = block.defaultBlockState();
    }

    @Override
    public void submit(State state, PoseStack poseStack, SubmitNodeCollector submitNodeCollector, CameraRenderState camera) {
        if (state.blockState == null) {
            return;
        }

        var model = Minecraft.getInstance().getModelManager().getBlockStateModelSet().get(state.blockState);
        List<BlockStateModelPart> parts = new ArrayList<>();
        model.collectParts(RandomSource.create(42), parts);

        poseStack.pushPose();
        poseStack.translate(CENTER_CROP_START, 1.001f, CENTER_CROP_START);
        poseStack.scale(CENTER_CROP_SIZE, 0.002f, CENTER_CROP_SIZE);
        submitNodeCollector.submitBlockModel(
                poseStack,
                Sheets.cutoutBlockSheet(),
                parts,
                EMPTY_TINTS,
                state.light,
                OverlayTexture.NO_OVERLAY,
                0);
        poseStack.popPose();
    }

    public static final class State extends BlockEntityRenderState {

        private @Nullable BlockState blockState;
        private int light;
    }
}