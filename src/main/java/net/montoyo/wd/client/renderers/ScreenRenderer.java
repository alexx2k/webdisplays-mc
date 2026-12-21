/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */
package net.montoyo.wd.client.renderers;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import de.keksuccino.rinku.RinkuBrowser;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.montoyo.wd.block.ScreenThinBlock;
import net.montoyo.wd.config.ClientConfig;
import net.montoyo.wd.entity.ScreenBlockEntity;
import net.montoyo.wd.entity.ScreenData;
import net.montoyo.wd.utilities.data.BlockSide;
import net.montoyo.wd.utilities.data.Rotation;

import java.util.ArrayList;
import java.util.List;

public final class ScreenRenderer implements BlockEntityRenderer<ScreenBlockEntity, ScreenRenderer.State> {
    private record Face(BlockSide side, Rotation rotation, int width, int height, Identifier texture) {}

    public static final class State extends BlockEntityRenderState {
        final List<Face> faces = new ArrayList<>();
        boolean thin;
        float brightness;
    }

    @Override
    public State createRenderState() {
        return new State();
    }

    @Override
    public AABB getRenderBoundingBox(ScreenBlockEntity entity) {
        return entity.getRenderBoundingBox();
    }

    @Override
    public boolean shouldRenderOffScreen() {
        return true;
    }

    @Override
    public int getViewDistance() {
        return (int)Math.ceil(ClientConfig.unloadDistance);
    }

    @Override
    public void extractRenderState(ScreenBlockEntity entity, State state, float partialTicks,
                                   Vec3 camera, ModelFeatureRenderer.CrumblingOverlay breaking) {
        BlockEntityRenderer.super.extractRenderState(entity, state, partialTicks, camera, breaking);
        state.faces.clear();
        state.thin = entity.getBlockState().getBlock() instanceof ScreenThinBlock;
        state.brightness = (float)ClientConfig.screenBrightness;
        // Snapshot browser handles during extraction. Submission can run on a different thread.
        for (int i = 0; i < entity.screenCount(); i++) {
            ScreenData screen = entity.getScreen(i);
            if (screen.browser instanceof RinkuBrowser browser && browser.isTextureReady()) {
                Identifier texture = browser.getTextureIdentifier();
                if (texture != null)
                    state.faces.add(new Face(screen.side, screen.rotation, screen.size.x, screen.size.y, texture));
            }
        }
    }

    @Override
    public void submit(State state, PoseStack poses, SubmitNodeCollector collector, CameraRenderState camera) {
        for (Face face : state.faces) {
            BlockSide side = face.side;
            float dx = (face.width - 1) / 2f, dy = (face.height - 1) / 2f;
            poses.pushPose();
            poses.translate(0.5f + dx * side.right.x + dy * side.up.x,
                            0.5f + dx * side.right.y + dy * side.up.y,
                            0.5f + dx * side.right.z + dy * side.up.z);
            switch (side) {
                case TOP -> poses.rotateDegrees(Axis.XP, -90);
                case BOTTOM -> poses.rotateDegrees(Axis.XP, 90);
                case NORTH -> poses.rotateDegrees(Axis.YP, 180);
                case SOUTH -> {}
                case EAST -> poses.rotateDegrees(Axis.YP, 90);
                case WEST -> poses.rotateDegrees(Axis.YP, -90);
            }
            poses.rotateDegrees(Axis.ZP, face.rotation.angle);
            float halfWidth = (face.rotation.isVertical ? face.height : face.width) * 0.5f - 0.125f;
            float halfHeight = (face.rotation.isVertical ? face.width : face.height) * 0.5f - 0.125f;
            float z = 0.502f - (state.thin ? 15f / 16f : 0);
            display(collector, poses, face.texture, -halfWidth, -halfHeight, halfWidth, halfHeight, z, state.brightness);
            poses.popPose();
        }
    }

    static void display(SubmitNodeCollector collector, PoseStack stack, Identifier texture,
                        float left, float bottom, float right, float top, float z, float brightness) {
        collector.submitCustomGeometry(stack, RenderTypes.entityCutout(texture), (pose, vertices) -> {
            vertex(vertices, pose, left, bottom, z, 0, 1, brightness);
            vertex(vertices, pose, right, bottom, z, 1, 1, brightness);
            vertex(vertices, pose, right, top, z, 1, 0, brightness);
            vertex(vertices, pose, left, top, z, 0, 0, brightness);
        });
    }

    private static void vertex(VertexConsumer vertices, PoseStack.Pose pose, float x, float y, float z,
                               float u, float v, float brightness) {
        vertices.addVertex(pose, x, y, z).setColor(brightness, brightness, brightness, 1f).setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(pose, 0, 0, 1);
    }
}
