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
    private CreativeModeTab tab;
    private float animationTime;

    public RecipeBookTabButton(int i, int j, int k, CreativeModeTab creativeModeTab, Identifier identifier) {
        super(i, j, k, 33, 27, false);
        this.tab = creativeModeTab;
        this.setTexture(153, 2, 35, 0, identifier);
    }

    public void startAnimation() {
        this.animationTime = 15.0F;
    }

    @Override
    public void render(@Nonnull Minecraft minecraft, int i, int j, float f) {
        if (this.visible) {
            this.m_81580141();
            super.render(minecraft, i, j, f);
            Lighting.turnOnGui();
            GlStateManager.disableLighting();
            GlStateManager.disableDepthTest();
            if (this.tab == CreativeModeTab.TOOLS) {
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 3, this.y + 5);
                GlStateManager.enableLighting();
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(CreativeModeTab.COMBAT.getIcon(), this.x + 14, this.y + 5);
                GlStateManager.enableLighting();
            } else if (this.tab == CreativeModeTab.MISC) {
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 3, this.y + 5);
                GlStateManager.enableLighting();
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(CreativeModeTab.FOOD.getIcon(), this.x + 14, this.y + 5);
                GlStateManager.enableLighting();
            } else {
                GlStateManager.disableLighting();
                minecraft.getItemRenderer().renderGuiItem(this.tab.getIcon(), this.x + 9, this.y + 5);
                GlStateManager.enableLighting();
            }

            GlStateManager.enableDepthTest();
            Lighting.turnOff();
            this.m_28677251(f);
        }
    }

    private void m_28677251(float f) {
        if (this.animationTime > 0.0F) {
            GlStateManager.popMatrix();
            this.animationTime -= f;
        }
    }

    private void m_81580141() {
        if (this.animationTime > 0.0F) {
            float f = 1.0F + (float)Math.sin(this.animationTime / 15.0F / 3.0F);
            GlStateManager.pushMatrix();
            GlStateManager.translatef(this.x + 8, this.y + 12, 0.0F);
            GlStateManager.scalef(1.0F, 1.25F / f, 1.0F);
            GlStateManager.translatef(-(this.x + 8), -(this.y + 12), 0.0F);
        }
    }

    public CreativeModeTab getTab() {
        return this.tab;
    }
}

