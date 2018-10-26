package net.minecraft.client.gui.toast;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.GuiElement;
import net.minecraft.client.renderer.system.GlStateManager;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
public class TutorialToast implements Toast {
    private final TutorialToast.Icon icon;
    private final String title;
    private final String description;
    private Toast.Visibility visibility = Toast.Visibility.SHOW;
    private long animationTime;
    private float lastProgress;
    private float progress;
    private final boolean hasProgress;

    public TutorialToast(TutorialToast.Icon icon, Text text, @Nullable Text text2, boolean bl) {
        this.icon = icon;
        this.title = text.getFormattedString();
        this.description = text2 == null ? null : text2.getFormattedString();
        this.hasProgress = bl;
    }

    @Override
    public Toast.Visibility render(ToastGui toastGui, long l) {
        toastGui.getMinecraft().getTextureManager().bind(TOASTS_LOCATION);
        GlStateManager.m_38257475(1.0F, 1.0F, 1.0F);
        toastGui.drawTexture(0, 0, 0, 96, 160, 32);
        this.icon.draw(toastGui, 6, 6);
        if (this.description == null) {
            toastGui.getMinecraft().textRenderer.draw(this.title, 30.0F, 12.0F, -11534256);
        } else {
            toastGui.getMinecraft().textRenderer.draw(this.title, 30.0F, 7.0F, -11534256);
            toastGui.getMinecraft().textRenderer.draw(this.description, 30.0F, 18.0F, -16777216);
        }

        if (this.hasProgress) {
            GuiElement.fill(3, 28, 157, 29, -1);
            float f = (float)MathHelper.clampedLerp(this.lastProgress, this.progress, (float)(l - this.animationTime) / 100.0F);
            int i;
            if (this.progress >= this.lastProgress) {
                i = -16755456;
            } else {
                i = -11206656;
            }

            GuiElement.fill(3, 28, (int)(3.0F + 154.0F * f), 29, i);
            this.lastProgress = f;
            this.animationTime = l;
        }

        return this.visibility;
    }

    public void hide() {
        this.visibility = Toast.Visibility.HIDE;
    }

    public void setProgress(float f) {
        this.progress = f;
    }

    @Environment(EnvType.CLIENT)
    public enum Icon {
        MOVEMENT_KEYS(0, 0),
        MOUSE(1, 0),
        TREE(2, 0),
        RECIPE_BOOK(0, 1),
        WOODEN_PLANKS(1, 1);

        private final int u;
        private final int v;

        Icon(int i, int j) {
            this.u = i;
            this.v = j;
        }

        public void draw(GuiElement guiElement, int i, int j) {
            GlStateManager.enableBlend();
            guiElement.drawTexture(i, j, 176 + this.u * 20, this.v * 20, 20, 20);
            GlStateManager.enableBlend();
        }
    }
}

