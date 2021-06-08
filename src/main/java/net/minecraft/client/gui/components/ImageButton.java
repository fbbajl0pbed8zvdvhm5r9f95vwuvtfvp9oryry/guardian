package net.minecraft.client.gui.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextComponent;
import net.minecraft.resources.ResourceLocation;

@Environment(EnvType.CLIENT)
public class ImageButton extends Button {
    private final ResourceLocation resourceLocation;
    private final int xTexStart;
    private final int yTexStart;
    private final int yDiffTex;
    private final int textureWidth;
    private final int textureHeight;

    public ImageButton(int i, int j, int k, int l, int m, int n, ResourceLocation resourceLocation, Button.OnPress onPress) {
        this(i, j, k, l, m, n, l, resourceLocation, 256, 256, onPress);
    }

    public ImageButton(int i, int j, int k, int l, int m, int n, int o, ResourceLocation resourceLocation, Button.OnPress onPress) {
        this(i, j, k, l, m, n, o, resourceLocation, 256, 256, onPress);
    }

    public ImageButton(int i, int j, int k, int l, int m, int n, int o, ResourceLocation resourceLocation, int p, int q, Button.OnPress onPress) {
        this(i, j, k, l, m, n, o, resourceLocation, p, q, onPress, TextComponent.EMPTY);
    }

    public ImageButton(
        int i, int j, int k, int l, int m, int n, int o, ResourceLocation resourceLocation, int p, int q, Button.OnPress onPress, Component component
    ) {
        this(i, j, k, l, m, n, o, resourceLocation, p, q, onPress, NO_TOOLTIP, component);
    }

    public ImageButton(
        int i,
        int j,
        int k,
        int l,
        int m,
        int n,
        int o,
        ResourceLocation resourceLocation,
        int p,
        int q,
        Button.OnPress onPress,
        Button.OnTooltip onTooltip,
        Component component
    ) {
        super(i, j, k, l, component, onPress, onTooltip);
        this.textureWidth = p;
        this.textureHeight = q;
        this.xTexStart = m;
        this.yTexStart = n;
        this.yDiffTex = o;
        this.resourceLocation = resourceLocation;
    }

    public void setPosition(int x, int y) {
        this.x = x;
        this.y = y;
    }

    @Override
    public void renderButton(PoseStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, this.resourceLocation);
        int i = this.yTexStart;
        if (this.isHovered()) {
            i += this.yDiffTex;
        }

        RenderSystem.enableDepthTest();
        blit(matrixStack, this.x, this.y, this.xTexStart, i, this.width, this.height, this.textureWidth, this.textureHeight);
        if (this.isHovered()) {
            this.renderToolTip(matrixStack, mouseX, mouseY);
        }
    }
}

