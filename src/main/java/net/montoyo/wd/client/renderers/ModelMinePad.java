/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */

package net.montoyo.wd.client.renderers;

import com.mojang.blaze3d.vertex.*;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;

public final class ModelMinePad {
	public void render(SubmitNodeCollector buffers, PoseStack stack) {
		// TODO: this needs completing
		// TODO: I'd like this to be able to load a model from a JSON if possible

		double x1 = 0.0;
		double y1 = 0.0;
		double x2 = 27.65 / 32.0 + 0.01;
		double y2 = 14.0 / 32.0 + 0.002;

		buffers.submitCustomGeometry(stack, net.minecraft.client.renderer.rendertype.RenderTypes.debugQuads(), (pose, vb) -> {
            vb.addVertex(pose, 0, 0, -0.002f).setColor(0xFF000000);
            vb.addVertex(pose, (float)x2, 0, -0.002f).setColor(0xFF000000);
            vb.addVertex(pose, (float)x2, (float)y2, -0.002f).setColor(0xFF000000);
            vb.addVertex(pose, 0, (float)y2, -0.002f).setColor(0xFF000000);
        });

        int width = 32;
		int height = 32;

		float padding = 1f / 23;
		float padding1 = 1f / 21;

		float z = -0.001f; // Push bezel back to prevent Z-fighting with browser view

		buffers.submitCustomGeometry(stack, net.minecraft.client.renderer.rendertype.RenderTypes.entityCutout(
                Identifier.parse("webdisplays:textures/item/model/minepad_item.png")), (positionMatrix, consumer) -> {
            consumer.addVertex(positionMatrix, (float) x1, (float) y1 - padding, z).setColor(255, 255, 255, 255).setUv(1f / width, 12f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x2, (float) y1 - padding, z).setColor(255, 255, 255, 255).setUv(19f / width, 12f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x2, (float) y2 + padding, z).setColor(255, 255, 255, 255).setUv(19f / width, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x1, (float) y2 + padding, z).setColor(255, 255, 255, 255).setUv(1f / width, 0).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);

		consumer.addVertex(positionMatrix, (float) x1 - padding1, (float) y1, z).setColor(255, 255, 255, 255).setUv(0f / width, 10f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x2 + padding1, (float) y1, z).setColor(255, 255, 255, 255).setUv(20f / width, 10f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x2 + padding1, (float) y2, z).setColor(255, 255, 255, 255).setUv(20f / width, 1f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
		consumer.addVertex(positionMatrix, (float) x1 - padding1, (float) y2, z).setColor(255, 255, 255, 255).setUv(0f / width, 1f / height).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightCoordsUtil.FULL_BRIGHT).setNormal(0.25f, 0.5f, 1);
        });
    }
}
