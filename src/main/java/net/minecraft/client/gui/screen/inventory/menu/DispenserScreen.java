package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/dispenser.png");
    private final PlayerInventory playerInventory;
    public Inventory inventory;

    public DispenserScreen(PlayerInventory var1, Inventory var2) {
        super(new DispenserMenu(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.inventory.getDisplayName().getString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

