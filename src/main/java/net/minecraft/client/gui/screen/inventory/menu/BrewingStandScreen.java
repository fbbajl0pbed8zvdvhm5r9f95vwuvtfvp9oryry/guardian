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
        int m = this.inventory.getData(1);
        int n = (18 * m + 30 - 1) / 30;
        if (n > 0) {
            this.drawTexture(k + 60, l + 44, 176, 29, n, 4);
        }

        int o = this.inventory.getData(0);
        if (o > 0) {
            int p = (int)(28.0F * (1.0F - o / 400.0F));
            if (p > 0) {
                this.drawTexture(k + 97, l + 16, 176, 0, 9, p);
            }

            int q = o / 2 % 7;
            switch (q) {
                case 0:
                    p = 29;
                    break;
                case 1:
                    p = 24;
                    break;
                case 2:
                    p = 20;
                    break;
                case 3:
                    p = 16;
                    break;
                case 4:
                    p = 11;
                    break;
                case 5:
                    p = 6;
                    break;
                case 6:
                    p = 0;
            }

            if (p > 0) {
                this.drawTexture(k + 63, l + 14 + 29 - p, 185, 29 - p, 12, p);
            }
        }
    }
}

