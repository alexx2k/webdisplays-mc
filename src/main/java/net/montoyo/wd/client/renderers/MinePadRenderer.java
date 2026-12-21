/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */

package net.montoyo.wd.client.renderers;

import net.minecraft.core.UUIDUtil;
import de.keksuccino.rinku.RinkuBrowser;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import net.montoyo.wd.WebDisplays;
import net.montoyo.wd.client.ClientProxy;
import net.montoyo.wd.config.ClientConfig;
import net.montoyo.wd.item.ItemMinePad2;

import static com.mojang.math.Axis.*;

public final class MinePadRenderer implements IItemRenderer {
	private static final float PI = (float) Math.PI;
	private final Minecraft mc = Minecraft.getInstance();
	private final Identifier tex = Identifier.fromNamespaceAndPath("webdisplays", "textures/item/model/minepad.png");
	private final ModelMinePad model = new ModelMinePad();
	private final ClientProxy clientProxy = (ClientProxy) WebDisplays.PROXY;
	
	private float sinSqrtSwingProg1;
	private float sinSqrtSwingProg2;
	private float sinSwingProg1;
	private float sinSwingProg2;
	
	public static boolean renderAtSide(float handSideSign) {
		float relSide = handSideSign;
		if (Minecraft.getInstance().player.getMainArm() == HumanoidArm.LEFT) relSide *= -1;
		
		// by default, the player holds the device off to the side
		// if they are crouching, they hold it infront of them
		// however, if they are holding two at once, then it once again should just be held off to the side
		boolean sideHold = Minecraft.getInstance().player.isShiftKeyDown() != ClientConfig.sidePad;
		if (
				(relSide < 0 && Minecraft.getInstance().player.getItemInHand(InteractionHand.MAIN_HAND).getItem() instanceof ItemMinePad2) ||
						(relSide > 0 && Minecraft.getInstance().player.getItemInHand(InteractionHand.OFF_HAND).getItem() instanceof ItemMinePad2)
		) sideHold = true;
		
		return sideHold;
	}
	
	@Override
	public final boolean render(PoseStack stack, ItemStack is, float handSideSign, float swingProgress, float equipProgress, SubmitNodeCollector multiBufferSource, int packedLight, net.minecraft.client.renderer.state.level.PlayerRenderState playerState) {
		//Pre-compute values
		float sqrtSwingProg = (float) Math.sqrt(swingProgress);
		sinSqrtSwingProg1 = (float) Math.sin(sqrtSwingProg * PI);
		sinSqrtSwingProg2 = (float) Math.sin(sqrtSwingProg * PI * 2.0f);
		sinSwingProg1 = (float) Math.sin(swingProgress * PI);
		sinSwingProg2 = (float) Math.sin(swingProgress * swingProgress * PI);
		
		boolean sideHold = renderAtSide(handSideSign);
		
		//Render arm
		stack.pushPose();
		renderArmFirstPerson(stack, multiBufferSource, packedLight, equipProgress, handSideSign, playerState);
		stack.popPose();
//		if (!sideHold && handSideSign == 1 && mc.player.getItemInHand(InteractionHand.OFF_HAND).isEmpty()) {
//			stack.pushPose();
//			renderArmFirstPerson(stack, multiBufferSource, packedLight, 0, -handSideSign);
//			stack.popPose();
//		}
		
		//Prepare minePad transform
		stack.pushPose();
		stack.translate(handSideSign * -0.4f * sinSqrtSwingProg1, 0.2f * sinSqrtSwingProg2, -0.2f * sinSwingProg1);
		stack.translate(handSideSign * 0.56f, -0.52f - equipProgress * 0.6f, -0.72f);
		stack.rotate(YP.rotationDegrees(handSideSign * (45.0f - sinSwingProg2 * 20.0f)));
		stack.rotate(ZP.rotationDegrees(handSideSign * sinSqrtSwingProg1 * -20.0f));
		stack.rotate(XP.rotationDegrees(sinSqrtSwingProg1 * -80.0f));
		stack.rotate(YP.rotationDegrees(handSideSign * -45.0f));
		
		if (sideHold) {
			stack.translate(0.0f, 0.0f, -0.2f);
			stack.rotate(YP.rotationDegrees(20.0f * -handSideSign));
			float total = 0.475f;
			float off = -0.025f; // gotta love magic numbers
			stack.translate(-(total - off) + (off * handSideSign), -0.1f, 0.0f);
			stack.rotate(ZP.rotationDegrees(1.0f));
		} else if (handSideSign >= 0) // right hand
			stack.translate(-1.065f, 0.0f, 0.0f);
		else // left hand
			stack.translate(0.065f, 0.0f, 0.0f);
		
		//Render model
		stack.translate(0.063f, 0.28f, 0.001f);
		model.render(multiBufferSource, stack);
		var tag = is.getOrDefault(net.minecraft.core.component.DataComponents.CUSTOM_DATA, net.minecraft.world.item.component.CustomData.EMPTY).copyTag();
        tag.read("PadID", UUIDUtil.CODEC).map(clientProxy::getPadByID).ifPresent(pad -> {
            if (pad.view instanceof RinkuBrowser browser && browser.isTextureReady()) {
                Identifier texture = browser.getTextureIdentifier();
                if (texture != null)
                    ScreenRenderer.display(multiBufferSource, stack, texture, 0, 0, 0.874f, 0.4395f, 0, 1);
            }
        });
        stack.popPose();
        return true;
    }

    private void renderArmFirstPerson(PoseStack stack, SubmitNodeCollector buffer, int combinedLight, float equipProgress, float handSideSign, net.minecraft.client.renderer.state.level.PlayerRenderState playerState) {
		float tx = -0.3f * sinSqrtSwingProg1;
		float ty = 0.4f * sinSqrtSwingProg2;
		float tz = -0.4f * sinSwingProg1;
		
		stack.translate(handSideSign * (tx + 0.64000005f), ty - 0.6f - equipProgress * 0.6f, tz - 0.71999997f);
		stack.rotate(YP.rotationDegrees(handSideSign * 45.0f));
		stack.rotate(YP.rotationDegrees(handSideSign * sinSqrtSwingProg1 * 70.0f));
		stack.rotate(ZP.rotationDegrees(handSideSign * sinSwingProg2 * -20.0f));
		stack.translate(-handSideSign, 3.6f, 3.5f);
		stack.rotate(ZP.rotationDegrees(handSideSign * 120.0f));
		stack.rotate(XP.rotationDegrees(200.0f));
		stack.rotate(YP.rotationDegrees(handSideSign * -135.0f));
		stack.translate(handSideSign * 5.6f, 0.0f, 0.0f);
		
		var avatar = playerState.avatarRenderState;
        if (avatar == null) return;
        var renderer = mc.getEntityRenderDispatcher().getRenderer(avatar);
        Identifier skin = avatar.skin.body().texturePath();
        if (handSideSign >= 0)
            renderer.submitRightHand(stack, buffer, combinedLight, skin, avatar.showRightSleeve);
        else
            renderer.submitLeftHand(stack, buffer, combinedLight, skin, avatar.showLeftSleeve);
    }
}
