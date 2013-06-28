package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.screen.Generic3x3ScreenHandler;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/dispenser.png");
    public DispenserBlockEntity field_5733;

    public DispenserScreen(PlayerInventory var1, DispenserBlockEntity var2) {
        super(new Generic3x3ScreenHandler(var1, var2));
        this.field_5733 = var2;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        String var3 = this.field_5733.hasCustomName() ? this.field_5733.getInvName() : I18n.method_5933(this.field_5733.getInvName());
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getStringWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.method_5933("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.client.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

