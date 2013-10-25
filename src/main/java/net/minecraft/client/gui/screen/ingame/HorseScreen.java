package net.minecraft.client.gui.screen.ingame;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.screen.HorseScreenHandler;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HorseScreen extends HandledScreen {
    private static final Identifier TEXTURE = new Identifier("textures/gui/container/horse.png");
    private Inventory armorInventory;
    private Inventory chestInventory;
    private HorseBaseEntity entity;
    private float mouseX;
    private float mouseY;

    public HorseScreen(Inventory var1, Inventory var2, HorseBaseEntity var3) {
        super(new HorseScreenHandler(var1, var2, var3));
        this.armorInventory = var1;
        this.chestInventory = var2;
        this.entity = var3;
        this.field_22539 = false;
    }

    @Override
    protected void drawForeground(int var1, int var2) {
        this.field_22540
            .draw(this.chestInventory.hasCustomName() ? this.chestInventory.getInvName() : I18n.translate(this.chestInventory.getInvName()), 8, 6, 4210752);
        this.field_22540
            .draw(
                this.armorInventory.hasCustomName() ? this.armorInventory.getInvName() : I18n.translate(this.armorInventory.getInvName()),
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
        if (this.entity.hasChest()) {
            this.method_21883(var4 + 79, var5 + 17, 0, this.backgroundHeight, 90, 54);
        }

        if (this.entity.drawHoverEffect()) {
            this.method_21883(var4 + 7, var5 + 35, 0, this.backgroundHeight + 54, 18, 18);
        }

        SurvivalInventoryScreen.renderEntity(var4 + 51, var5 + 60, 17, var4 + 51 - this.mouseX, var5 + 75 - 50 - this.mouseY, this.entity);
    }

    @Override
    public void method_21925(int var1, int var2, float var3) {
        this.mouseX = var1;
        this.mouseY = var2;
        super.method_21925(var1, var2, var3);
    }
}

