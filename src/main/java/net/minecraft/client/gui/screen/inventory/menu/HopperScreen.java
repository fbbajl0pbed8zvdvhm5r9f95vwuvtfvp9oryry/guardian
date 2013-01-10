package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.locale.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HopperScreen extends InventoryMenuScreen {
    private Inventory playerInventory;
    private Inventory inventory;

    public HopperScreen(PlayerInventory var1, HopperBlockEntity var2) {
        super(new HopperMenu(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
        this.passEvents = false;
        this.backgroundHeight = 133;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer
            .draw(this.inventory.hasCustomName() ? this.inventory.getInventoryName() : I18n.translate(this.inventory.getInventoryName()), 8, 6, 4210752);
        this.textRenderer
            .draw(
                this.playerInventory.hasCustomName() ? this.playerInventory.getInventoryName() : I18n.translate(this.playerInventory.getInventoryName()),
                8,
                this.backgroundHeight - 96 + 2,
                4210752
            );
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/hopper.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

