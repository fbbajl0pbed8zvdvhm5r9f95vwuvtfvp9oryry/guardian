package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.BrewingScreenHandler;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class BrewingStandScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/brewing_stand.png");
    private final PlayerInventory inventory;
    private Inventory brewingInventory;

    public BrewingStandScreen(PlayerInventory var1, Inventory var2) {
        super(new BrewingScreenHandler(var1, var2));
        this.inventory = var1;
        this.brewingInventory = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.brewingInventory.getName().asUnformattedString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getStringWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(this.inventory.getName().asUnformattedString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        int var6 = this.brewingInventory.getProperty(0);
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

