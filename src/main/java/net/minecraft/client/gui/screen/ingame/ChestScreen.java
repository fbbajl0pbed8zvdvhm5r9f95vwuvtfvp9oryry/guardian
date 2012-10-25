package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChestScreen extends HandledScreen {
    private Inventory playerInventory;
    private Inventory inventory;
    private int rows = 0;

    public ChestScreen(Inventory var1, Inventory var2) {
        super(new ChestScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
        this.passEvents = false;
        short var3 = 222;
        int var4 = var3 - 108;
        this.rows = var2.getInvSize() / 9;
        this.backgroundHeight = var4 + this.rows * 18;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.method_4247(CommonI18n.translate(this.inventory.getInvName()), 8, 6, 4210752);
        this.textRenderer.method_4247(CommonI18n.translate(this.playerInventory.getInvName()), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/container.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.rows * 18 + 17);
        this.drawTexture(var5, var6 + this.rows * 18 + 17, 0, 126, this.backgroundWidth, 96);
    }
}

