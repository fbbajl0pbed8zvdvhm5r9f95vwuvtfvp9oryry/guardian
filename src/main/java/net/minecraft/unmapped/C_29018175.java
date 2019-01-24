package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.screen.inventory.menu.InventoryMenuScreen;
import net.minecraft.entity.living.player.PlayerInventory;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Text;
import net.minecraft.world.map.SavedMapData;

@Environment(EnvType.CLIENT)
public class C_29018175 extends InventoryMenuScreen<C_78630328> {
    private static final Identifier f_91842322 = new Identifier("textures/gui/container/cartography_table.png");

    public C_29018175(C_78630328 c_78630328, PlayerInventory playerInventory, Text text) {
        super(c_78630328, playerInventory, text);
    }

    @Override
    public void render(int i, int j, float f) {
        super.render(i, j, f);
        this.renderTooltip(i, j);
    }

    @Override
    protected void renderLabels(int i, int j) {
        this.textRenderer.draw(this.f_38434764.getFormattedString(), 8.0F, 4.0F, 4210752);
        this.textRenderer.draw(this.f_62286912.getDisplayName().getFormattedString(), 8.0F, this.backgroundHeight - 96 + 2, 4210752);
    }

    @Override
    protected void renderMenuBackground(float f, int i, int j) {
        this.renderBackground();
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        this.minecraft.getTextureManager().bind(f_91842322);
        int k = this.x;
        int l = this.y;
        this.drawTexture(k, l, 0, 0, this.backgroundWidth, this.backgroundHeight);
        Item item = this.menu.getSlot(1).getItem().getItem();
        boolean bl = item == Items.EMPTY_MAP;
        boolean bl2 = item == Items.PAPER;
        boolean bl3 = item == Items.GLASS_PANE;
        ItemStack itemStack = this.menu.getSlot(0).getItem();
        boolean bl4 = false;
        SavedMapData savedMapData;
        if (itemStack.getItem() == Items.FILLED_MAP) {
            savedMapData = FilledMapItem.loadMapData(itemStack, this.minecraft.world);
            if (savedMapData != null) {
                if (savedMapData.f_40964241) {
                    bl4 = true;
                    if (bl2 || bl3) {
                        this.drawTexture(k + 35, l + 31, this.backgroundWidth + 50, 132, 28, 21);
                    }
                }

                if (bl2 && savedMapData.scale >= 4) {
                    bl4 = true;
                    this.drawTexture(k + 35, l + 31, this.backgroundWidth + 50, 132, 28, 21);
                }
            }
        } else {
            savedMapData = null;
        }

        this.m_59058946(savedMapData, bl, bl2, bl3, bl4);
    }

    private void m_59058946(@Nullable SavedMapData savedMapData, boolean bl, boolean bl2, boolean bl3, boolean bl4) {
        int i = this.x;
        int j = this.y;
        if (bl2 && !bl4) {
            this.drawTexture(i + 67, j + 13, this.backgroundWidth, 66, 66, 66);
            this.m_65517752(savedMapData, i + 85, j + 31, 0.226F);
        } else if (bl) {
            this.drawTexture(i + 67 + 16, j + 13, this.backgroundWidth, 132, 50, 66);
            this.m_65517752(savedMapData, i + 86, j + 16, 0.34F);
            this.minecraft.getTextureManager().bind(f_91842322);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 1.0F);
            this.drawTexture(i + 67, j + 13 + 16, this.backgroundWidth, 132, 50, 66);
            this.m_65517752(savedMapData, i + 70, j + 32, 0.34F);
            GlStateManager.popMatrix();
        } else if (bl3) {
            this.drawTexture(i + 67, j + 13, this.backgroundWidth, 0, 66, 66);
            this.m_65517752(savedMapData, i + 71, j + 17, 0.45F);
            this.minecraft.getTextureManager().bind(f_91842322);
            GlStateManager.pushMatrix();
            GlStateManager.translate(0.0F, 0.0F, 1.0F);
            this.drawTexture(i + 66, j + 12, 0, this.backgroundHeight, 66, 66);
            GlStateManager.popMatrix();
        } else {
            this.drawTexture(i + 67, j + 13, this.backgroundWidth, 0, 66, 66);
            this.m_65517752(savedMapData, i + 71, j + 17, 0.45F);
        }
    }

    private void m_65517752(@Nullable SavedMapData savedMapData, int i, int j, float f) {
        if (savedMapData != null) {
            GlStateManager.pushMatrix();
            GlStateManager.translate(i, j, 1.0F);
            GlStateManager.scale(f, f, 1.0F);
            this.minecraft.gameRenderer.getMapRenderer().draw(savedMapData, true);
            GlStateManager.popMatrix();
        }
    }
}

