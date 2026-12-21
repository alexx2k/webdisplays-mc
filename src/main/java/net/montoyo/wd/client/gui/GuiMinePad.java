/*
 * Copyright (C) 2019 BARBOTIN Nicolas
 */

package net.montoyo.wd.client.gui;

import de.keksuccino.rinku.RinkuBrowser;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.montoyo.wd.WebDisplays;
import net.montoyo.wd.client.ClientProxy;
import net.montoyo.wd.utilities.browser.WDBrowser;
import net.montoyo.wd.utilities.browser.handlers.js.Scripts;
import net.montoyo.wd.utilities.data.BlockSide;
import org.cef.misc.CefCursorType;



public class GuiMinePad extends WDScreen {

	private ClientProxy.PadData pad;
	private double vx;
	private double vy;
	private double vw;
	private double vh;

	public GuiMinePad() {
		super(Component.nullToEmpty(null));
	}

	public GuiMinePad(ClientProxy.PadData pad) {
		this();
		this.pad = pad;
	}

    @Override
    public void init() {
        super.init();
        vw = Math.min(width - 32, (height - 48) * WebDisplays.PAD_RATIO);
        vh = vw / WebDisplays.PAD_RATIO;
        vx = (width - vw) / 2;
        vy = (height - vh) / 2;
        pad.view.setFocus(true);
		((RinkuBrowser) pad.view).setCursor(CefCursorType.fromId(pad.activeCursor));
		((RinkuBrowser) pad.view).setCursorChangeListener((id) -> {
			pad.activeCursor = id;
			((RinkuBrowser) pad.view).setCursor(CefCursorType.fromId(id));
		});
	}

    @Override
    public void render(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float ptt) {
        extractBackground(graphics);
        int left = (int)vx, top = (int)vy, right = (int)(vx + vw), bottom = (int)(vy + vh);
        graphics.fill(left - 4, top - 4, right + 4, bottom + 4, 0xFF555555);
        graphics.fill(left, top, right, bottom, 0xFF000000);
        if (pad.view instanceof RinkuBrowser browser && browser.isTextureReady()) {
            graphics.blit(browser.getTextureIdentifier(), left, top, right, bottom, 0, 1, 0, 1);
        }
        graphics.text(minecraft.font, Component.translatable("webdisplays.gui.minepad.close"),
                left + 4, top - minecraft.font.lineHeight - 5, 0xFFFFFFFF);
    }

    @Override
    public boolean isInputCaptured() {
        return true;
    }

    @Override
    public boolean keyPressed(net.minecraft.client.input.KeyEvent event) {
        if (event.key() == InputConstants.KEY_ESCAPE && minecraft.hasShiftDown()) {
            onClose();
        } else if (pad.view instanceof RinkuBrowser browser) {
            browser.sendKeyPress(event);
        }
        return true;
    }

    @Override
    public boolean keyReleased(net.minecraft.client.input.KeyEvent event) {
        if (pad.view instanceof RinkuBrowser browser) browser.sendKeyRelease(event);
        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (pad.view instanceof RinkuBrowser browser) browser.sendKeyTyped(codePoint, modifiers);
        return true;
    }

	@Override
	public void mouseMoved(double mouseX, double mouseY) {
		super.mouseMoved(mouseX, mouseY);
		mouse(-1, false, (int) mouseX, (int) mouseY, 0);
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		mouse(button, true, (int) mouseX, (int) mouseY, 0);
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		mouse(button, false, (int) mouseX, (int) mouseY, 0);
		return super.mouseReleased(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		double mx = (mouseX - vx) / vw;
		double my = (mouseY - vy) / vh;
		int sx = (int) (mx * WebDisplays.INSTANCE.padResX);
		int sy = (int) (my * WebDisplays.INSTANCE.padResY);
		// TODO: this doesn't work, and I don't understand why?
		((RinkuBrowser) pad.view).sendMouseWheel(sx, sy, scrollY, (minecraft.hasControlDown() && !minecraft.hasAltDown() && !minecraft.hasShiftDown()) ? InputConstants.MOD_CONTROL : 0);

		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	public void capturedMouse(double scaledX, double scaledY, int sx, int sy) {
		double centerX = (int) (0.5 * (double) this.minecraft.getWindow().getGuiScaledWidth());
		double centerY = (int) (0.5 * (double) this.minecraft.getWindow().getGuiScaledHeight());

		if (sx == (int) centerX && sy == (int) centerY) return;

		double mx = (centerX - vx) / vw;
		double my = (centerY - vy) / vh;
		double scaledCentX = (mx * WebDisplays.INSTANCE.padResX);
		double scaledCentY = (my * WebDisplays.INSTANCE.padResY);

		double deltX = scaledX - scaledCentX;
		double deltY = scaledY - scaledCentY;

		String scr = Scripts.MOUSE_EVENT;
		pad.view.executeJavaScript(
				scr
						.replace("%xCoord%", "" + (int) centerX)
						.replace("%yCoord%", "" + (int) centerY)
						.replace("%xDelta%", "" + (deltX))
						.replace("%yDelta%", "" + (deltY)),
				"WebDisplays", 0
		);

		InputConstants.grabMouse(minecraft.getWindow(), centerX, centerY);
	}

	public void mouse(int btn, boolean pressed, int sx, int sy, double scrollAmount) {
		double mx = (sx - vx) / vw;
		double my = (sy - vy) / vh;

		if (pad.view != null && mx >= 0 && mx <= 1 && my >= 0 && my <= 1) {
			//Scale again according to the webview
			int scaledX = (int) (mx * WebDisplays.INSTANCE.padResX);
			int scaledY = (int) (my * WebDisplays.INSTANCE.padResY);

			if (btn == -1) {
				if (locked)
					capturedMouse(mx * WebDisplays.INSTANCE.padResX, my * WebDisplays.INSTANCE.padResY, sx, sy);
				else ((RinkuBrowser) pad.view).sendMouseMove(scaledX, scaledY);
			} else if (pressed)
				((RinkuBrowser) pad.view).sendMousePress(scaledX, scaledY, btn);
			else ((RinkuBrowser) pad.view).sendMouseRelease(scaledX, scaledY, btn);
			pad.view.setFocus(true);
		}
	}

	@Override
	public void tick() {
		if (pad.view == null)
			minecraft.gui.setScreen(null); //In case the user dies with the pad in the hand
		pollElement();
	}

	@Override
	public boolean isForBlock(BlockPos bp, BlockSide side) {
		return false;
	}

	@Override
	public void removed() {
		super.removed();
		if (locked) releasePointer();
		if (pad.view instanceof RinkuBrowser browser) {
			browser.setFocus(false);
			browser.setCursor(CefCursorType.POINTER);
			browser.setCursorChangeListener((cursor) -> {
				pad.activeCursor = cursor;
			});
		}
	}

    private boolean locked;

    private void releasePointer() {
        locked = false;
        InputConstants.releaseMouse(minecraft.getWindow(), width / 2.0, height / 2.0);
    }

    protected void updateCrd(JsonObject obj) {
        boolean requested = obj.getAsJsonPrimitive("exists").getAsBoolean();
        if (locked && !requested) releasePointer();
        locked = requested;
    }

	protected void pollElement() {
		if (pad.view instanceof WDBrowser browser) {
			JsonObject object = browser.pointerLockElement().getObj();
			if (object != null) updateCrd(object);
		}
	}
}
