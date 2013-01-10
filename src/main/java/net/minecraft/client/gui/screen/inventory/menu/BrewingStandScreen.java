package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.locale.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BrewingStandScreen extends InventoryMenuScreen {
    private BrewingStandBlockEntity brewingStand;

    public BrewingStandScreen(PlayerInventory var1, BrewingStandBlockEntity var2) {
        super(new BrewingStandMenu(var1, var2));
        this.brewingStand = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.brewingStand.hasCustomName() ? this.brewingStand.getInventoryName() : I18n.translate(this.brewingStand.getInventoryName());
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/alchemy.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int var7 = this.brewingStand.getTimer();
        if (var7 > 0) {
            int var8 = (int)(28.0F * (1.0F - var7 / 400.0F));
            if (var8 > 0) {
                this.drawTexture(var5 + 97, var6 + 16, 176, 0, 9, var8);
            }

            int var9 = var7 / 2 % 7;
            switch (var9) {
                case 0:
                    var8 = 29;
                    break;
                case 1:
                    var8 = 24;
                    break;
                case 2:
                    var8 = 20;
                    break;
                case 3:
                    var8 = 16;
                    break;
                case 4:
                    var8 = 11;
                    break;
                case 5:
                    var8 = 6;
                    break;
                case 6:
                    var8 = 0;
            }

            if (var8 > 0) {
                this.drawTexture(var5 + 65, var6 + 14 + 29 - var8, 185, 29 - var8, 12, var8);
            }
        }
    }
}

