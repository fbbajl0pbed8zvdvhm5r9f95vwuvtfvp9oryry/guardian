package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class BrewingStandScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/brewing_stand.png");
    private static final int[] f_81943797 = new int[]{29, 24, 20, 16, 11, 6, 0};
    private final PlayerInventory playerInventory;
    private final Inventory inventory;

    public BrewingStandScreen(PlayerInventory playerInventory, Inventory inventory) {
        super(new BrewingStandMenu(playerInventory, inventory));
        this.playerInventory = playerInventory;
        this.inventory = inventory;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.inventory.getDisplayName().getFormattedString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6.0F, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int m = this.inventory.getData(1);
        int n = MathHelper.clamp((18 * m + 20 - 1) / 20, 0, 18);
        if (n > 0) {
            this.drawTexture(k + 60, l + 44, 176, 29, n, 4);
        }

        int o = this.inventory.getData(0);
        if (o > 0) {
            int p = (int)(28.0F * (1.0F - o / 400.0F));
            if (p > 0) {
                this.drawTexture(k + 97, l + 16, 176, 0, 9, p);
            }

            p = f_81943797[o / 2 % 7];
            if (p > 0) {
                this.drawTexture(k + 63, l + 14 + 29 - p, 185, 29 - p, 12, p);
            }
        }
    }
}

