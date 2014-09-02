package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class HopperScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/hopper.png");
    private Inventory playerInventory;
    private Inventory hopperInventory;

    public HopperScreen(PlayerInventory var1, Inventory var2) {
        super(new HopperScreenHandler(var1, var2, MinecraftClient.getInstance().player));
        this.playerInventory = var1;
        this.hopperInventory = var2;
        this.passEvents = false;
        this.backgroundHeight = 133;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.draw(this.hopperInventory.getName().asUnformattedString(), 8, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getName().asUnformattedString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

