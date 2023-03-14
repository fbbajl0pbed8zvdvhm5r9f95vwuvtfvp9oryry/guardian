package net.minecraft.client.gui.screens.inventory;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiComponent;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;

@Environment(EnvType.CLIENT)
public class CyclingSlotBackground {
    private static final int ICON_CHANGE_TICK_RATE = 30;
    private static final int ICON_SIZE = 16;
    private static final int ICON_TRANSITION_TICK_DURATION = 4;
    private final int slotIndex;
    private List<ResourceLocation> icons = List.of();
    private int tick;
    private int iconIndex;

    public CyclingSlotBackground(int slotIndex) {
        this.slotIndex = slotIndex;
    }

    public void tick(List<ResourceLocation> icons) {
        if (!this.icons.equals(icons)) {
            this.icons = icons;
            this.iconIndex = 0;
        }

        if (!this.icons.isEmpty() && ++this.tick % 30 == 0) {
            this.iconIndex = (this.iconIndex + 1) % this.icons.size();
        }
    }

    public void render(AbstractContainerMenu containerMenu, PoseStack poseStack, float partialTick, int x, int y) {
        Slot slot = containerMenu.getSlot(this.slotIndex);
        if (!this.icons.isEmpty() && !slot.hasItem()) {
            boolean bl = this.icons.size() > 1 && this.tick >= 30;
            float f = bl ? this.getIconTransitionTransparency(partialTick) : 1.0F;
            if (f < 1.0F) {
                int i = Math.floorMod(this.iconIndex - 1, this.icons.size());
                this.renderIcon(slot, this.icons.get(i), 1.0F - f, poseStack, x, y);
            }

            this.renderIcon(slot, this.icons.get(this.iconIndex), f, poseStack, x, y);
        }
    }

    private void renderIcon(Slot slot, ResourceLocation icon, float alpha, PoseStack poseStack, int x, int y) {
        TextureAtlasSprite textureAtlasSprite = Minecraft.getInstance().getTextureAtlas(TextureAtlas.LOCATION_BLOCKS).apply(icon);
        RenderSystem.setShaderTexture(0, textureAtlasSprite.atlasLocation());
        GuiComponent.blit(poseStack, x + slot.x, y + slot.y, 0, 16, 16, textureAtlasSprite, 1.0F, 1.0F, 1.0F, alpha);
    }

    private float getIconTransitionTransparency(float partialTick) {
        float f = this.tick % 30 + partialTick;
        return Math.min(f, 4.0F) / 4.0F;
    }
}

