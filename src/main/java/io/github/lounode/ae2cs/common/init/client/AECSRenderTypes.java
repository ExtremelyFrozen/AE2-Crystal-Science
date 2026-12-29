package io.github.lounode.ae2cs.common.init.client;

import io.github.lounode.ae2cs.AE2CrystalScience;

import appeng.client.render.AERenderPipelines;

import net.minecraft.client.renderer.rendertype.RenderSetup;
import net.minecraft.client.renderer.rendertype.RenderType;

import com.mojang.blaze3d.pipeline.DepthStencilState;
import com.mojang.blaze3d.platform.CompareOp;

public class AECSRenderTypes {

    private AECSRenderTypes() {}

    // Interior markers must remain visible through the provider's opaque model.
    public static final RenderType MIRROR_MARKER_FACE = RenderType.create(
            "ae2cs_mirror_marker_face",
            RenderSetup.builder(AERenderPipelines.AREA_OVERLAY_FACE.toBuilder()
                    .withLocation(AE2CrystalScience.makeId("pipeline/mirror_marker_face"))
                    .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                    .build())
                    .bufferSize(RenderType.BIG_BUFFER_SIZE)
                    .createRenderSetup());

    public static final RenderType RESONATING_MARK_FACE = RenderType.create(
            "ae2cs_resonating_mark_face",
            RenderSetup.builder(AERenderPipelines.AREA_OVERLAY_FACE.toBuilder()
                    .withLocation(AE2CrystalScience.makeId("pipeline/resonating_mark_face"))
                    .withDepthStencilState(new DepthStencilState(CompareOp.GREATER_THAN, false))
                    .build())
                    .bufferSize(RenderType.BIG_BUFFER_SIZE)
                    .createRenderSetup());

    public static final RenderType RESONATING_MARK_LINE = RenderType.create(
            "ae2cs_resonating_mark_line",
            RenderSetup.builder(AERenderPipelines.AREA_OVERLAY_LINE.toBuilder()
                    .withLocation(AE2CrystalScience.makeId("pipeline/resonating_mark_line"))
                    .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
                    .build())
                    .bufferSize(RenderType.BIG_BUFFER_SIZE)
                    .createRenderSetup());
}