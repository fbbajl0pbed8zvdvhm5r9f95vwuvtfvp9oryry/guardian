package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.HorseMenu;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HorseScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/horse.png");
    private Inventory armorInventory;
    private Inventory chestInventory;
    private HorseBaseEntity horse;
    private float mouseX;
    private float mouseY;

    public HorseScreen(Inventory var1, Inventory var2, HorseBaseEntity var3) {
        super(new HorseMenu(var1, var2, var3));
        this.armorInventory = var1;
        this.chestInventory = var2;
        this.horse = var3;
        this.passEvents = false;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        this.textRenderer
            .draw(
                this.chestInventory.hasCustomName() ? this.chestInventory.getInventoryName() : I18n.translate(this.chestInventory.getInventoryName()),
                8,
                6,
                4210752
            );
        this.textRenderer
            .draw(
                this.armorInventory.hasCustomName() ? this.armorInventory.getInventoryName() : I18n.translate(this.armorInventory.getInventoryName()),
                8,
                this.backgroundHeight - 96 + 2,
                4210752
            );
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.horse.hasChest()) {
            this.drawTexture(var4 + 79, var5 + 17, 0, this.backgroundHeight, 90, 54);
        }

        if (this.horse.canHaveArmor()) {
            this.drawTexture(var4 + 7, var5 + 35, 0, this.backgroundHeight + 54, 18, 18);
        }

        SurvivalInventoryScreen.renderEntity(var4 + 51, var5 + 60, 17, var4 + 51 - this.mouseX, var5 + 75 - 50 - this.mouseY, this.horse);
    }

    @Override
    public void render(int var1, int var2, float var3) {
        this.mouseX = var1;
        this.mouseY = var2;
        super.render(var1, var2, var3);
    }
}

