package net.minecraft.client.gui.screen.inventory.menu;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.unmapped.C_20060509;

@Environment(EnvType.CLIENT)
public class ChestScreen extends InventoryMenuScreen<ChestMenu> implements C_20060509<ChestMenu> {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/generic_54.png");
    private final int rows;

    public ChestScreen(ChestMenu chestMenu, PlayerInventory playerInventory, Text text) {
        super(chestMenu, playerInventory, text);
        this.passEvents = false;
        int i = 222;
        int j = 114;
        this.rows = chestMenu.m_28228264();
        this.backgroundHeight = 114 + this.rows * 18;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_89436361.getFormattedString(), 8.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.rows * 18 + 17);
        this.drawTexture(k, l + this.rows * 18 + 17, 0, 126, this.backgroundWidth, 96);
    }
}

