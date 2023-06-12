package net.minecraft.client.gui.components;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ImageButton extends Button {
    protected final ResourceLocation resourceLocation;
    protected final int xTexStart;
    protected final int yTexStart;
    protected final int yDiffTex;
    protected final int textureWidth;
    protected final int textureHeight;

    public ImageButton(int x, int y, int width, int height, int xTexStart, int yTexStart, ResourceLocation resourceLocation, Button.OnPress onPress) {
        this(x, y, width, height, xTexStart, yTexStart, height, resourceLocation, 256, 256, onPress);
    }

    public ImageButton(
        int x, int y, int width, int height, int xTexStart, int yTexStart, int yDiffTex, ResourceLocation resourceLocation, Button.OnPress onPress
    ) {
        this(x, y, width, height, xTexStart, yTexStart, yDiffTex, resourceLocation, 256, 256, onPress);
    }

    public ImageButton(
        int x,
        int y,
        int width,
        int height,
        int xTexStart,
        int yTexStart,
        int yDiffTex,
        ResourceLocation resourceLocation,
        int textureWidth,
        int textureHeight,
        Button.OnPress onPress
    ) {
        this(x, y, width, height, xTexStart, yTexStart, yDiffTex, resourceLocation, textureWidth, textureHeight, onPress, CommonComponents.EMPTY);
    }

    public ImageButton(
        int x,
        int y,
        int width,
        int height,
        int xTexStart,
        int yTexStart,
        int yDiffTex,
        ResourceLocation resourceLocation,
        int textureWidth,
        int textureHeight,
        Button.OnPress onPress,
        Component message
    ) {
        super(x, y, width, height, message, onPress, DEFAULT_NARRATION);
        this.textureWidth = textureWidth;
        this.textureHeight = textureHeight;
        this.xTexStart = xTexStart;
        this.yTexStart = yTexStart;
        this.yDiffTex = yDiffTex;
        this.resourceLocation = resourceLocation;
    }

    @Override
    public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderTexture(
            guiGraphics,
            this.resourceLocation,
            this.getX(),
            this.getY(),
            this.xTexStart,
            this.yTexStart,
            this.yDiffTex,
            this.width,
            this.height,
            this.textureWidth,
            this.textureHeight
        );
    }
}

