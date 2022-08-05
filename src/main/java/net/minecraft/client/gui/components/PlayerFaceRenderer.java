package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiComponent;

@Environment(EnvType.CLIENT)
public class PlayerFaceRenderer {
    public static final int SKIN_HEAD_U = 8;
    public static final int SKIN_HEAD_V = 8;
    public static final int SKIN_HEAD_WIDTH = 8;
    public static final int SKIN_HEAD_HEIGHT = 8;
    public static final int SKIN_HAT_U = 40;
    public static final int SKIN_HAT_V = 8;
    public static final int SKIN_HAT_WIDTH = 8;
    public static final int SKIN_HAT_HEIGHT = 8;
    public static final int SKIN_TEX_WIDTH = 64;
    public static final int SKIN_TEX_HEIGHT = 64;

    public static void draw(PoseStack poseStack, int x, int y, int size) {
        draw(poseStack, x, y, size, true, false);
    }

    public static void draw(PoseStack poseStack, int x, int y, int size, boolean drawHat, boolean upsideDown) {
        int i = 8 + (upsideDown ? 8 : 0);
        int j = 8 * (upsideDown ? -1 : 1);
        GuiComponent.blit(poseStack, x, y, size, size, 8.0F, i, 8, j, 64, 64);
        if (drawHat) {
            drawHat(poseStack, x, y, size, upsideDown);
        }
    }

    private static void drawHat(PoseStack poseStack, int x, int y, int size, boolean upsideDown) {
        int i = 8 + (upsideDown ? 8 : 0);
        int j = 8 * (upsideDown ? -1 : 1);
        RenderSystem.enableBlend();
        GuiComponent.blit(poseStack, x, y, size, size, 40.0F, i, 8, j, 64, 64);
        RenderSystem.disableBlend();
    }
}

