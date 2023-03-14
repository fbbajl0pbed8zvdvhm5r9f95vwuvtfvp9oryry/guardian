package net.minecraft.client.gui.screens.inventory.tooltip;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.item.ItemStack;

@Environment(EnvType.CLIENT)
public class ClientBundleTooltip implements ClientTooltipComponent {
    public static final ResourceLocation TEXTURE_LOCATION = new ResourceLocation("textures/gui/container/bundle.png");
    private static final int MARGIN_Y = 4;
    private static final int BORDER_WIDTH = 1;
    private static final int TEX_SIZE = 128;
    private static final int SLOT_SIZE_X = 18;
    private static final int SLOT_SIZE_Y = 20;
    private final NonNullList<ItemStack> items;
    private final int weight;

    public ClientBundleTooltip(BundleTooltip bundleTooltip) {
        this.items = bundleTooltip.getItems();
        this.weight = bundleTooltip.getWeight();
    }

    @Override
    public int getHeight() {
        return this.gridSizeY() * 20 + 2 + 4;
    }

    @Override
    public int getWidth(Font font) {
        return this.gridSizeX() * 18 + 2;
    }

    @Override
    public void renderImage(Font font, int x, int y, PoseStack poseStack, ItemRenderer itemRenderer) {
        int i = this.gridSizeX();
        int j = this.gridSizeY();
        boolean bl = this.weight >= 64;
        int k = 0;

        for (int l = 0; l < j; l++) {
            for (int m = 0; m < i; m++) {
                int n = x + m * 18 + 1;
                int o = y + l * 20 + 1;
                this.renderSlot(n, o, k++, bl, font, poseStack, itemRenderer);
            }
        }

        this.drawBorder(x, y, i, j, poseStack);
    }

    private void renderSlot(int x, int y, int itemIndex, boolean isBundleFull, Font font, PoseStack poseStack, ItemRenderer itemRenderer) {
        if (itemIndex >= this.items.size()) {
            this.blit(poseStack, x, y, isBundleFull ? ClientBundleTooltip.Texture.BLOCKED_SLOT : ClientBundleTooltip.Texture.SLOT);
        } else {
            ItemStack itemStack = this.items.get(itemIndex);
            this.blit(poseStack, x, y, ClientBundleTooltip.Texture.SLOT);
            itemRenderer.renderAndDecorateItem(poseStack, itemStack, x + 1, y + 1, itemIndex);
            itemRenderer.renderGuiItemDecorations(poseStack, font, itemStack, x + 1, y + 1);
            if (itemIndex == 0) {
                AbstractContainerScreen.renderSlotHighlight(poseStack, x + 1, y + 1, 0);
            }
        }
    }

    private void drawBorder(int x, int y, int slotWidth, int slotHeight, PoseStack poseSrack) {
        this.blit(poseSrack, x, y, ClientBundleTooltip.Texture.BORDER_CORNER_TOP);
        this.blit(poseSrack, x + slotWidth * 18 + 1, y, ClientBundleTooltip.Texture.BORDER_CORNER_TOP);

        for (int i = 0; i < slotWidth; i++) {
            this.blit(poseSrack, x + 1 + i * 18, y, ClientBundleTooltip.Texture.BORDER_HORIZONTAL_TOP);
            this.blit(poseSrack, x + 1 + i * 18, y + slotHeight * 20, ClientBundleTooltip.Texture.BORDER_HORIZONTAL_BOTTOM);
        }

        for (int j = 0; j < slotHeight; j++) {
            this.blit(poseSrack, x, y + j * 20 + 1, ClientBundleTooltip.Texture.BORDER_VERTICAL);
            this.blit(poseSrack, x + slotWidth * 18 + 1, y + j * 20 + 1, ClientBundleTooltip.Texture.BORDER_VERTICAL);
        }

        this.blit(poseSrack, x, y + slotHeight * 20, ClientBundleTooltip.Texture.BORDER_CORNER_BOTTOM);
        this.blit(poseSrack, x + slotWidth * 18 + 1, y + slotHeight * 20, ClientBundleTooltip.Texture.BORDER_CORNER_BOTTOM);
    }

    private void blit(PoseStack poseStack, int x, int y, ClientBundleTooltip.Texture texture) {
        RenderSystem.setShaderTexture(0, TEXTURE_LOCATION);
        GuiComponent.blit(poseStack, x, y, 0, texture.x, texture.y, texture.w, texture.h, 128, 128);
    }

    private int gridSizeX() {
        return Math.max(2, (int)Math.ceil(Math.sqrt(this.items.size() + 1.0)));
    }

    private int gridSizeY() {
        return (int)Math.ceil((this.items.size() + 1.0) / this.gridSizeX());
    }

    @Environment(EnvType.CLIENT)
    enum Texture {
        SLOT(0, 0, 18, 20),
        BLOCKED_SLOT(0, 40, 18, 20),
        BORDER_VERTICAL(0, 18, 1, 20),
        BORDER_HORIZONTAL_TOP(0, 20, 18, 1),
        BORDER_HORIZONTAL_BOTTOM(0, 60, 18, 1),
        BORDER_CORNER_TOP(0, 20, 1, 1),
        BORDER_CORNER_BOTTOM(0, 60, 1, 1);

        public final int x;
        public final int y;
        public final int w;
        public final int h;

        Texture(int x, int y, int w, int h) {
            this.x = x;
            this.y = y;
            this.w = w;
            this.h = h;
        }
    }
}

