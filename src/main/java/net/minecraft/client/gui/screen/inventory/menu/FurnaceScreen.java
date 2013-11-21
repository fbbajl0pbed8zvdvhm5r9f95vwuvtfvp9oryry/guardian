package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.resource.Identifier;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/furnace.png");
    private FurnaceBlockEntity furnace;

    public FurnaceScreen(PlayerInventory var1, FurnaceBlockEntity var2) {
        super(new FurnaceMenu(var1, var2));
        this.furnace = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.furnace.hasCustomName() ? this.furnace.getInventoryName() : I18n.translate(this.furnace.getInventoryName());
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(I18n.translate("container.inventory"), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (this.furnace.hasFuel()) {
            int var6 = this.furnace.getLitProgress(13);
            this.drawTexture(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
            var6 = this.furnace.getCookProgress(24);
            this.drawTexture(var4 + 79, var5 + 34, 176, 14, var6 + 1, 16);
        }
    }
}

