package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.entity.living.mob.passive.animal.ChestedHorseEntity;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.LlamaEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class HorseScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/horse.png");
    private final Inventory armorInventory;
    private final Inventory chestInventory;
    private final HorseBaseEntity horse;
    private float mouseX;
    private float mouseY;

    public HorseScreen(Inventory inventory, Inventory inventory2, HorseBaseEntity horseBaseEntity) {
        super(new HorseMenu(inventory, inventory2, horseBaseEntity, Minecraft.getInstance().player));
        this.armorInventory = inventory;
        this.chestInventory = inventory2;
        this.horse = horseBaseEntity;
        this.passEvents = false;
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.chestInventory.getDisplayName().getFormattedString(), 8.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.armorInventory.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.horse instanceof ChestedHorseEntity) {
            ChestedHorseEntity chestedHorseEntity = (ChestedHorseEntity)this.horse;
            if (chestedHorseEntity.hasChest()) {
                this.drawTexture(k + 79, l + 17, 0, this.backgroundHeight, chestedHorseEntity.getInventoryColumns() * 18, 54);
            }
        }

        if (this.horse.shouldAmbientStand()) {
            this.drawTexture(k + 7, l + 35 - 18, 18, this.backgroundHeight + 54, 18, 18);
        }

        if (this.horse.hasArmorSlot()) {
            if (this.horse instanceof LlamaEntity) {
                this.drawTexture(k + 7, l + 35, 36, this.backgroundHeight + 54, 18, 18);
            } else {
                this.drawTexture(k + 7, l + 35, 0, this.backgroundHeight + 54, 18, 18);
            }
        }

        SurvivalInventoryScreen.renderEntity(k + 51, l + 60, 17, k + 51 - this.mouseX, l + 75 - 50 - this.mouseY, this.horse);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.mouseX = i;
        this.mouseY = j;
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }
}

