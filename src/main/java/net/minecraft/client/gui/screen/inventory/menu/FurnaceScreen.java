package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.locale.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends InventoryMenuScreen {
    private FurnaceBlockEntity furnace;

    public FurnaceScreen(PlayerInventory var1, FurnaceBlockEntity var2) {
        super(new FurnaceMenu(var1, var2));
        this.furnace = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.furnace.hasCustomName() ? this.furnace.getInventoryName() : I18n.translate(this.furnace.getInventoryName());
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/furnace.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.furnace.hasFuel()) {
            int var7 = this.furnace.getLitProgress(12);
            this.drawTexture(var5 + 56, var6 + 36 + 12 - var7, 176, 12 - var7, 14, var7 + 2);
        }

        int var8 = this.furnace.getCookProgress(24);
        this.drawTexture(var5 + 79, var6 + 34, 176, 14, var8 + 1, 16);
    }
}

