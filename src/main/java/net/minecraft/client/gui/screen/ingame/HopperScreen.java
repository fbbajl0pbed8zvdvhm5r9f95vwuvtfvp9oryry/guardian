package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.HopperScreenHandler;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HopperScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/hopper.png");
    private Inventory playerInventory;
    private Inventory hopperInventory;

    public HopperScreen(PlayerInventory var1, Inventory var2) {
        super(new HopperScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.hopperInventory = var2;
        this.field_22539 = false;
        this.backgroundHeight = 133;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540
            .draw(this.hopperInventory.hasCustomName() ? this.hopperInventory.getInvName() : I18n.translate(this.hopperInventory.getInvName()), 8, 6, 4210752);
        this.field_22540
            .draw(
                this.playerInventory.hasCustomName() ? this.playerInventory.getInvName() : I18n.translate(this.playerInventory.getInvName()),
                8,
                this.backgroundHeight - 96 + 2,
                4210752
            );
    }

    @Override
    protected void drawBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.field_22534.getTextureManager().bindTexture(TEXTURE);
        int var4 = (this.field_22535 - this.backgroundWidth) / 2;
        int var5 = (this.field_22536 - this.backgroundHeight) / 2;
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

