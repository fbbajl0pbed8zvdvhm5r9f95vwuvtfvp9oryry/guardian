package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.ChestScreenHandler;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class ChestScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/generic_54.png");
    private Inventory playerInventory;
    private Inventory inventory;
    private int rows;

    public ChestScreen(Inventory var1, Inventory var2) {
        super(new ChestScreenHandler(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
        this.field_22539 = false;
        short var3 = 222;
        int var4 = var3 - 108;
        this.rows = var2.getInvSize() / 9;
        this.backgroundHeight = var4 + this.rows * 18;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540.draw(this.inventory.hasCustomName() ? this.inventory.getInvName() : I18n.translate(this.inventory.getInvName()), 8, 6, 4210752);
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
        this.method_21883(var4, var5, 0, 0, this.backgroundWidth, this.rows * 18 + 17);
        this.method_21883(var4, var5 + this.rows * 18 + 17, 0, 126, this.backgroundWidth, 96);
    }
}

