package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.FurnaceScreenHandler;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends HandledScreen {
    private FurnaceBlockEntity field_1402;

    public FurnaceScreen(PlayerInventory var1, FurnaceBlockEntity var2) {
        super(new FurnaceScreenHandler(var1, var2));
        this.field_1402 = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.method_4247(CommonI18n.translate("container.furnace"), 60, 6, 4210752);
        this.textRenderer.method_4247(CommonI18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/furnace.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.field_1402.isFueled()) {
            int var7 = this.field_1402.method_522(12);
            this.drawTexture(var5 + 56, var6 + 36 + 12 - var7, 176, 12 - var7, 14, var7 + 2);
        }

        int var8 = this.field_1402.method_521(24);
        this.drawTexture(var5 + 79, var6 + 34, 176, 14, var8 + 1, 16);
    }
}

