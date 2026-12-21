/*
 * Copyright (C) 2019 BARBOTIN Nicolas
 */

package net.montoyo.wd.client.gui;

import com.mojang.blaze3d.platform.InputConstants;
import de.keksuccino.rinku.RinkuBrowser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.fml.loading.FMLPaths;
import net.montoyo.wd.WebDisplays;
import net.montoyo.wd.client.gui.camera.KeyboardCamera;
import net.montoyo.wd.client.gui.controls.Button;
import net.montoyo.wd.client.gui.controls.Control;
import net.montoyo.wd.client.gui.controls.Label;
import net.montoyo.wd.client.gui.loading.FillControl;
import net.montoyo.wd.controls.builtin.ClickControl;
import net.montoyo.wd.entity.ScreenBlockEntity;
import net.montoyo.wd.entity.ScreenData;
import net.montoyo.wd.net.WDNetworkRegistry;
import net.montoyo.wd.net.server_bound.C2SMessageScreenCtrl;
import net.montoyo.wd.utilities.Log;
import net.montoyo.wd.utilities.data.BlockSide;
import net.montoyo.wd.utilities.math.Vector2i;
import net.montoyo.wd.utilities.serialization.TypeData;
import net.montoyo.wd.utilities.serialization.Util;
import org.cef.misc.CefCursorType;
import org.joml.Vector4f;
// Vivecraft VR support disabled for 1.21.1 port
// import org.vivecraft.client_vr.gameplay.VRPlayer;
// import org.vivecraft.client_vr.gameplay.screenhandlers.KeyboardHandler;

import java.io.*;
import java.util.ArrayList;
import java.util.Map;
import java.util.function.Consumer;

public class GuiKeyboard extends WDScreen {

    private static final String WARNING_FNAME = "wd_keyboard_warning.txt";

    private ScreenBlockEntity tes;
    private BlockSide side;
    private ScreenData data;
    private final ArrayList<TypeData> evStack = new ArrayList<>();
    private BlockPos kbPos;
    private boolean showWarning = true;

    @FillControl
    private Label lblInfo;

    @FillControl
    private Button btnOk;

    public GuiKeyboard() {
        super(Component.nullToEmpty(null));
    }

    public GuiKeyboard(ScreenBlockEntity tes, BlockSide side, BlockPos kbPos) {
        this();
        this.tes = tes;
        this.side = side;
        this.kbPos = kbPos;
    }

    @Override
    protected void addLoadCustomVariables(Map<String, Double> vars) {
        vars.put("showWarning", showWarning ? 1.0 : 0.0);
    }

    // Vivecraft VR support disabled for 1.21.1 port
    private static final boolean vivecraftPresent = false;

    @Override
    public void init() {
        super.init();

        if (minecraft.getSingleplayerServer() != null && !minecraft.getSingleplayerServer().isPublished())
            showWarning = false; //NO NEED
        else
            showWarning = !hasUserReadWarning();

        loadFrom(Identifier.fromNamespaceAndPath("webdisplays", "gui/kb_right.json"));

        if (showWarning) {
            int maxLabelW = 0;
            int totalH = 0;

            for (Control ctrl : controls) {
                if (ctrl != lblInfo && ctrl instanceof Label) {
                    if (ctrl.getWidth() > maxLabelW)
                        maxLabelW = ctrl.getWidth();

                    totalH += ctrl.getHeight();
                    ctrl.setPos((width - ctrl.getWidth()) / 2, 0);
                }
            }

            btnOk.setWidth(maxLabelW);
            btnOk.setPos((width - maxLabelW) / 2, 0);
            totalH += btnOk.getHeight();

            int y = (height - totalH) / 2;
            for (Control ctrl : controls) {
                if (ctrl != lblInfo) {
                    ctrl.setPos(ctrl.getX(), y);
                    y += ctrl.getHeight();
                }
            }
        }

        syncTicks = 5;

        // Vivecraft VR support disabled for 1.21.1 port
        // if (vivecraftPresent)
        //     if (VRPlayer.get() != null)
        //         KeyboardHandler.setOverlayShowing(true);

        KeyboardCamera.focus(tes, side);

        data = tes.getScreen(side);
        if (data == null || !(data.browser instanceof RinkuBrowser browser)) {
            onClose();
            return;
        }
        browser.setFocus(!showWarning);
        browser.setCursor(CefCursorType.fromId(data.mouseType));
        browser.setCursorChangeListener((id) -> {
            data.mouseType = id;
            browser.setCursor(CefCursorType.fromId(id));
        });
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics) {
        // Keep the in-world screen visible while typing.
        if (showWarning) super.extractBackground(graphics);
    }

    @Override
    public void removed() {
        super.removed();
        // Vivecraft VR support disabled for 1.21.1 port
        // if (vivecraftPresent)
        //     if (VRPlayer.get() != null)
        //         KeyboardHandler.setOverlayShowing(false);
        KeyboardCamera.focus(null, null);
        KeyboardCamera.setMouse(0, false);
        KeyboardCamera.setMouse(1, false);
        if (data != null && data.browser instanceof RinkuBrowser mcef) {
            mcef.setFocus(false);
            mcef.setCursor(CefCursorType.POINTER);
            mcef.setCursorChangeListener((cursor) -> data.mouseType = cursor);
        }
    }

    @Override
    public boolean isInputCaptured() {
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (quitOnEscape && keyCode == InputConstants.KEY_ESCAPE) {
            onClose();
            return true;
        }
        if (showWarning) return true;
        addKey(new TypeData(TypeData.Action.PRESS, keyCode, modifiers, 0));
        return true;
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (showWarning) return true;
        addKey(new TypeData(TypeData.Action.TYPE, codePoint, modifiers, 0));
        return true;
    }

    @Override
    public boolean keyReleased(int keyCode, int scanCode, int modifiers) {
        if (showWarning) return true;
        addKey(new TypeData(TypeData.Action.RELEASE, keyCode, modifiers, 0));
        return true;
    }

    void addKey(TypeData data) {
        if (Log.DEBUG_KEYBOARD) {
            Log.debug("[Keyboard] Client addKey: action=%s, keyCode=%d", data.getAction(), data.getKeyCode());
        }
        tes.type(side, "[" + WebDisplays.GSON.toJson(data) + "]", kbPos);

        evStack.add(data);
        if (!evStack.isEmpty() && !syncRequested())
            requestSync();
    }

    @Override
    protected void sync() {
        if(!evStack.isEmpty()) {
            WDNetworkRegistry.sendToServer(C2SMessageScreenCtrl.type(tes, side, WebDisplays.GSON.toJson(evStack), kbPos));
            evStack.clear();
        }
    }

    @GuiSubscribe
    public void onClick(Button.ClickEvent ev) {
        if(showWarning && ev.getSource() == btnOk) {
            writeUserAcknowledge();

            for(Control ctrl: controls) {
                if(ctrl instanceof Label) {
                    Label lbl = (Label) ctrl;
                    lbl.setVisible(!lbl.isVisible());
                }
            }

            btnOk.setDisabled(true);
            btnOk.setVisible(false);
            showWarning = false;
            if (data != null && data.browser != null) data.browser.setFocus(true);
        }
    }

    private boolean hasUserReadWarning() {
        try {
            File f = new File(FMLPaths.GAMEDIR.get().toString(), WARNING_FNAME);

            if(f.exists()) {
                BufferedReader br = new BufferedReader(new FileReader(f));
                String str = br.readLine();
                Util.silentClose(br);

                return str != null && str.trim().equalsIgnoreCase("read");
            }
        } catch(Throwable t) {
            Log.warningEx("Can't know if user has already read the warning", t);
        }

        return false;
    }

    private void writeUserAcknowledge() {
        try {
            File f = new File(FMLPaths.GAMEDIR.get().toString(), WARNING_FNAME);

            BufferedWriter bw = new BufferedWriter(new FileWriter(f));
            bw.write("read\n");
            Util.silentClose(bw);
        } catch(Throwable t) {
            Log.warningEx("Can't write that the user read the warning", t);
        }
    }

    @Override
    public boolean isForBlock(BlockPos bp, BlockSide side) {
        return bp.equals(kbPos) || (bp.equals(tes.getBlockPos()) && side == this.side);
    }

    protected void mouse(double mouseX, double mouseY, Consumer<Vector2i> func) {
        float pct = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);

        double fov = Minecraft.getInstance().options.fov().get();

        mouseX /= width;
        mouseY /= height;

        mouseX -= 0.5;
        mouseY -= 0.5;
        mouseY = -mouseY;

        Entity e = minecraft.getCameraEntity();
        if (e == null) return;
        float[] angle = KeyboardCamera.getAngle(e, pct);
        float tan = (float)Math.tan(Math.toRadians(fov) / 2);
        Vector4f coord = new Vector4f((float)(2 * mouseX * tan * width / height),
                (float)(2 * mouseY * tan), -1, 0);
        coord.rotateX((float)Math.toRadians(-angle[0])).rotateY((float)Math.toRadians(-angle[1] - 180));

        Vec3 vec3 = e.getEyePosition(pct);
        Vec3 vec31 = new Vec3(coord.x, coord.y, coord.z).normalize();

        BlockHitResult result = tes.trace(side, vec3, vec31);
        if (result.getType() != HitResult.Type.MISS) {
            tes.interact(result, func);
        }
    }

    @Override
    public void mouseMoved(double mouseX, double mouseY) {
        if (showWarning) {
            super.mouseMoved(mouseX, mouseY);
            return;
        }
        mouse(mouseX, mouseY, (hit) -> {
            tes.handleMouseEvent(side, ClickControl.ControlType.MOVE, hit, -1);
            WDNetworkRegistry.sendToServer(C2SMessageScreenCtrl.laserMove(tes, side, hit));
        });

        super.mouseMoved(mouseX, mouseY);
    }

    // Screen controls use 1 for the primary click and 0 for the secondary click.
    private static int screenButton(int button) {
        return switch (button) {
            case InputConstants.MOUSE_BUTTON_LEFT -> 1;
            case InputConstants.MOUSE_BUTTON_RIGHT -> 0;
            case InputConstants.MOUSE_BUTTON_MIDDLE -> 2;
            default -> -1;
        };
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int wireButton = screenButton(button);
        if (showWarning || wireButton < 0) return super.mouseClicked(mouseX, mouseY, button);
        mouse(mouseX, mouseY, hit -> {
            tes.handleMouseEvent(side, ClickControl.ControlType.DOWN, hit, wireButton);
            WDNetworkRegistry.sendToServer(C2SMessageScreenCtrl.laserDown(tes, side, hit, wireButton));
        });
        if (wireButton < 2) KeyboardCamera.setMouse(wireButton, true);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        int wireButton = screenButton(button);
        if (showWarning || wireButton < 0) return super.mouseReleased(mouseX, mouseY, button);
        mouse(mouseX, mouseY, hit -> tes.handleMouseEvent(side, ClickControl.ControlType.MOVE, hit, -1));
        tes.handleMouseEvent(side, ClickControl.ControlType.UP, null, wireButton);
        WDNetworkRegistry.sendToServer(C2SMessageScreenCtrl.laserUp(tes, side, wireButton));
        if (wireButton < 2) KeyboardCamera.setMouse(wireButton, false);
        return true;
    }

    @Override
    public void tick() {
        if (showWarning) {
            super.tick();
            return;
        }
        double mouseX = Minecraft.getInstance().mouseHandler.getScaledXPos(Minecraft.getInstance().getWindow()) / Minecraft.getInstance().getWindow().getGuiScaledWidth();
        double mouseY = Minecraft.getInstance().mouseHandler.getScaledYPos(Minecraft.getInstance().getWindow()) / Minecraft.getInstance().getWindow().getGuiScaledHeight();

        mouse(mouseX * width, mouseY * height, (hit) -> {
            tes.handleMouseEvent(side, ClickControl.ControlType.MOVE, hit, -1);
            WDNetworkRegistry.sendToServer(C2SMessageScreenCtrl.laserMove(tes, side, hit));
        });

        super.tick();
    }
}
