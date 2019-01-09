package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public class C_6412111 extends InventoryMenuScreen<C_5741807> {
    private static final Identifier f_1225281 = new Identifier("textures/gui/container/grindstone.png");

    public C_6412111(C_5741807 c_5741807, PlayerInventory playerInventory, Text text) {
        super(c_5741807, playerInventory, text);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_5314249.getFormattedString(), 8.0F, 6.0F, 4210752);
        this.textRenderer.draw(this.f_0748300.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    public void render(int i, int j, float f) {
        this.renderBackground();
        this.renderMenuBackground(f, i, j);
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_1225281);
        int k = (this.width - this.backgroundWidth) / 2;
        int l = (this.height - this.backgroundHeight) / 2;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        if ((this.menu.getSlot(0).hasItem() || this.menu.getSlot(1).hasItem()) && !this.menu.getSlot(2).hasItem()) {
            this.drawTexture(k + 92, l + 31, this.backgroundWidth, 0, 28, 21);
        }
    }
}

