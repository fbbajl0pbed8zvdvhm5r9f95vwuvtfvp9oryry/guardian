package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.util.CommonI18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends HandledScreen {
    public DispenserScreen(PlayerInventory var1, DispenserBlockEntity var2) {
        super(new Generic3x3ScreenHandler(var1, var2));
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.textRenderer.method_4247(CommonI18n.translate("container.dispenser"), 60, 6, 4210752);
        this.textRenderer.method_4247(CommonI18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        int var4 = this.mc.textureManager.getTextureFromPath("/gui/trap.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.mc.textureManager.bindTexture(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

