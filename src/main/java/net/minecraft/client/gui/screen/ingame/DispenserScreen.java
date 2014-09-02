package net.minecraft.client.gui.screen.ingame;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/dispenser.png");
    private final PlayerInventory playerInventory;
    public Inventory inventory;

    public DispenserScreen(PlayerInventory var1, Inventory var2) {
        super(new Generic3x3ScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.inventory.getName().asUnformattedString();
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
    }
}

