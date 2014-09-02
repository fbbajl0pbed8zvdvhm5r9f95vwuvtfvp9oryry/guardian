package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/furnace.png");
    private final PlayerInventory playerInventory;
    private Inventory furnaceInventory;

    public FurnaceScreen(PlayerInventory var1, Inventory var2) {
        super(new FurnaceScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.furnaceInventory = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.furnaceInventory.getName().asUnformattedString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getStringWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getName().asUnformattedString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (FurnaceBlockEntity.isLit(this.furnaceInventory)) {
            int var6 = this.getFuelProgress(13);
            this.drawTexture(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
        }

        int var7 = this.getCookProgress(24);
        this.drawTexture(var4 + 79, var5 + 34, 176, 14, var7 + 1, 16);
    }

    private int getCookProgress(int var1) {
        int var2 = this.furnaceInventory.getProperty(2);
        int var3 = this.furnaceInventory.getProperty(3);
        return var3 != 0 && var2 != 0 ? var2 * var1 / var3 : 0;
    }

    private int getFuelProgress(int var1) {
        int var2 = this.furnaceInventory.getProperty(1);
        if (var2 == 0) {
            var2 = 200;
        }

        return this.furnaceInventory.getProperty(0) * var1 / var2;
    }
}

