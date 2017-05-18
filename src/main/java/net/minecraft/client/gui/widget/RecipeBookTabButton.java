package net.minecraft.client.gui.widget;

import javax.annotation.Nonnull;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.platform.Lighting;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.resource.Identifier;

@Environment(EnvType.CLIENT)
public class RecipeBookTabButton extends ToggleButton {
    private final CreativeModeTab tab;
    private float animationTime;

    public RecipeBookTabButton(int i, CreativeModeTab creativeModeTab, Identifier identifier) {
        super(i, 0, 0, 35, 27, false);
        this.tab = creativeModeTab;
        this.setTexture(153, 2, 35, 0, identifier);
    }

    public void startAnimation() {
        this.animationTime = 15.0F;
    }

    @Override
    public void render(@Nonnull Minecraft minecraft, int i, int j, float f) {
        if (this.visible) {
            if (this.animationTime > 0.0F) {
                float g = 1.0F + (float)Math.sin(this.animationTime / 15.0F / 3.0F);
                GlStateManager.pushMatrix();
                GlStateManager.translatef(this.x + 8, this.y + 12, 0.0F);
                GlStateManager.scalef(1.0F, 1.25F / g, 1.0F);
                GlStateManager.translatef(-(this.x + 8), -(this.y + 12), 0.0F);
            }

            this.hovered = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            minecraft.getTextureManager().bind(this.textureLocation);
            GlStateManager.disableDepthTest();
            int k = this.x;
            int l = this.y;
            if (this.on) {
                k += this.width;
            }

            if (this.hovered) {
                l += this.height;
            }

            int m = this.x;
            if (this.on) {
                m -= 2;
            }

            this.drawTexture(m, this.y, k, l, this.width, this.height);
            GlStateManager.enableDepthTest();
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            if (this.tab == CreativeModeTab.TOOLS) {
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 2, this.y + 5);
                minecraft.getItemRenderer().renderGuiItem(CreativeModeTab.COMBAT.getIcon(), this.x + 13, this.y + 5);
            } else if (this.tab == CreativeModeTab.MISC) {
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 3, this.y + 5);
                minecraft.getItemRenderer().renderGuiItem(CreativeModeTab.FOOD.getIcon(), this.x + 14, this.y + 5);
            } else {
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 9, this.y + 5);
            }

            GlStateManager.enableLighting();
            Lighting.turnOff();
            if (this.animationTime > 0.0F) {
                GlStateManager.popMatrix();
                this.animationTime -= f;
            }
        }
    }

    public CreativeModeTab getTab() {
        return this.tab;
    }
}

