package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.BrewingStandMenu;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class BrewingStandScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/brewing_stand.png");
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
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int var6 = this.brewingStand.getTimer();
        if (var6 > 0) {
            int var7 = (int)(28.0F * (1.0F - var6 / 400.0F));
            if (var7 > 0) {
                this.drawTexture(var4 + 97, var5 + 16, 176, 0, 9, var7);
            }

            int var8 = var6 / 2 % 7;
            switch (var8) {
                case 0:
                    var7 = 29;
                    break;
                case 1:
                    var7 = 24;
                    break;
                case 2:
                    var7 = 20;
                    break;
                case 3:
                    var7 = 16;
                    break;
                case 4:
                    var7 = 11;
                    break;
                case 5:
                    var7 = 6;
                    break;
                case 6:
                    var7 = 0;
            }

            if (var7 > 0) {
                this.drawTexture(var4 + 65, var5 + 14 + 29 - var7, 185, 29 - var7, 12, var7);
            }
        }
    }
}

