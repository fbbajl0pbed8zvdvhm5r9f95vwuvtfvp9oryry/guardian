package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class ChestScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/generic_54.png");
    private Inventory playerInventory;
    private Inventory inventory;
    private int rows;

    public ChestScreen(Inventory var1, Inventory var2) {
        super(new ChestScreenHandler(var1, var2, MinecraftClient.getInstance().player));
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
        this.textRenderer.draw(this.inventory.getName().asUnformattedString(), 8, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getName().asUnformattedString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.rows * 18 + 17);
        this.drawTexture(var4, var5 + this.rows * 18 + 17, 0, 126, this.backgroundWidth, 96);
    }
}

