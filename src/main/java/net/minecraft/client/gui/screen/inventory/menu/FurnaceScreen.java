package net.minecraft.client.gui.screen.inventory.menu;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class FurnaceScreen extends InventoryMenuScreen {
    private static final Identifier MENU_LOCATION = new Identifier("textures/gui/container/furnace.png");
    private final PlayerInventory playerInventory;
    private Inventory inventory;

    public FurnaceScreen(PlayerInventory var1, Inventory var2) {
        super(new FurnaceMenu(var1, var2));
        this.playerInventory = var1;
        this.inventory = var2;
    }

    @Override
    protected void renderLabels(int var1, int var2) {
        String var3 = this.inventory.getDisplayName().getString();
        this.textRenderer.draw(var3, this.backgroundWidth / 2 - this.textRenderer.getWidth(var3) / 2, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float var1, int var2, int var3) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int var4 = (this.width - this.backgroundWidth) / 2;
        int var5 = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(var4, var5, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (FurnaceBlockEntity.isLit(this.inventory)) {
            int var6 = this.getFireHeight(13);
            this.drawTexture(var4 + 56, var5 + 36 + 12 - var6, 176, 12 - var6, 14, var6 + 1);
        }

        int var7 = this.getArrowWidth(24);
        this.drawTexture(var4 + 79, var5 + 34, 176, 14, var7 + 1, 16);
    }

    private int getArrowWidth(int var1) {
        int var2 = this.inventory.getData(2);
        int var3 = this.inventory.getData(3);
        return var3 != 0 && var2 != 0 ? var2 * var1 / var3 : 0;
    }

    private int getFireHeight(int var1) {
        int var2 = this.inventory.getData(1);
        if (var2 == 0) {
            var2 = 200;
        }

        return this.inventory.getData(0) * var1 / var2;
    }
}

