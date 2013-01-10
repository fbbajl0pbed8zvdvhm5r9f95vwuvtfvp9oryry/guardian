package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.entity.mob.player.PlayerInventory;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.locale.I18n;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends InventoryMenuScreen {
    public DispenserBlockEntity dispenser;

    public DispenserScreen(PlayerInventory var1, DispenserBlockEntity var2) {
        super(new DispenserMenu(var1, var2));
        this.dispenser = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.dispenser.hasCustomName() ? this.dispenser.getInventoryName() : I18n.translate(this.dispenser.getInventoryName());
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        int var4 = this.minecraft.textureManager.load("/gui/trap.png");
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.textureManager.bind(var4);
        int var5 = (this.width - this.backgroundWidth) / 2;
        int var6 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var5, var6, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

