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
    private final Inventory inventory;

    public FurnaceScreen(PlayerInventory playerInventory, Inventory inventory) {
        super(new FurnaceMenu(playerInventory, inventory));
        this.playerInventory = playerInventory;
        this.inventory = inventory;
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        String string = this.inventory.getDisplayName().getString();
        this.textRenderer.draw(string, this.backgroundWidth / 2 - this.textRenderer.getWidth(string) / 2, 6, 4210752);
        this.textRenderer.draw(this.playerInventory.getDisplayName().getString(), 8, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(MENU_LOCATION);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if (FurnaceBlockEntity.isLit(this.inventory)) {
            int m = this.getFireHeight(13);
            this.drawTexture(k + 56, l + 36 + 12 - m, 176, 12 - m, 14, m + 1);
        }

        int n = this.getArrowWidth(24);
        this.drawTexture(k + 79, l + 34, 176, 14, n + 1, 16);
    }

    private int getArrowWidth(int i) {
        int j = this.inventory.getData(2);
        int k = this.inventory.getData(3);
        return k != 0 && j != 0 ? j * i / k : 0;
    }

    private int getFireHeight(int i) {
        int j = this.inventory.getData(1);
        if (j == 0) {
            j = 200;
        }

        return this.inventory.getData(0) * i / j;
    }
}

