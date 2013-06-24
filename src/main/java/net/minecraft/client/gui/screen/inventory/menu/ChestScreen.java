package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.ChestMenu;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChestScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/generic_54.png");
    private Inventory playerInventory;
    private Inventory inventory;
    private int rows;

    public ChestScreen(Inventory var1, Inventory var2) {
        super(new ChestMenu(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
        this.passEvents = false;
        short var3 = 222;
        int var4 = var3 - 108;
        this.rows = var2.getSize() / 9;
        this.backgroundHeight = var4 + this.rows * 18;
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
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.rows * 18 + 17);
        this.drawTexture(var4, var5 + this.rows * 18 + 17, 0, 126, this.backgroundWidth, 96);
    }
}

