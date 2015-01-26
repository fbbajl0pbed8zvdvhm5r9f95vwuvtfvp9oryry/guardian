package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class BrewingStandScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/brewing_stand.png");
    private final PlayerInventory playerInventory;
    private Inventory inventory;

    public BrewingStandScreen(PlayerInventory playerInventory, Inventory inventory) {
        super(new BrewingStandMenu(playerInventory, inventory));
        this.playerInventory = playerInventory;
        this.inventory = inventory;
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.inventory.getDisplayName().getString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int m = this.inventory.getData(0);
        if (m > 0) {
            int n = (int)(28.0F * (1.0F - m / 400.0F));
            if (n > 0) {
                this.drawTexture(k + 97, l + 16, 176, 0, 9, n);
            }

            int o = m / 2 % 7;
            switch (o) {
                case 0:
                    n = 29;
                    break;
                case 1:
                    n = 24;
                    break;
                case 2:
                    n = 20;
                    break;
                case 3:
                    n = 16;
                    break;
                case 4:
                    n = 11;
                    break;
                case 5:
                    n = 6;
                    break;
                case 6:
                    n = 0;
            }

            if (n > 0) {
                this.drawTexture(k + 65, l + 14 + 29 - n, 185, 29 - n, 12, n);
            }
        }
    }
}

