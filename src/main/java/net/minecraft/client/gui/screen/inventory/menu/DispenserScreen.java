package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class DispenserScreen extends InventoryMenuScreen<DispenserMenu> {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/dispenser.png");

    public DispenserScreen(DispenserMenu dispenserMenu, PlayerInventory playerInventory, Text text) {
        super(dispenserMenu, playerInventory, text);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.f_38434764.getFormattedString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6.0F, 4210752);
        this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
    }
}

