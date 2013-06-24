package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.HopperMenu;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HopperScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/hopper.png");
    private Inventory playerInventory;
    private Inventory inventory;

    public HopperScreen(PlayerInventory var1, Inventory var2) {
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

