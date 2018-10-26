package net.minecraft.client.gui.widget;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.system.GlStateManager;

@Environment(EnvType.CLIENT)
public abstract class LockButtonWidget extends ButtonWidget {
    private boolean locked;

    public LockButtonWidget(int i, int j, int k) {
        super(i, j, k, 20, 20, "");
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean bl) {
        this.locked = bl;
    }

    @Override
    public void render(int i, int j, float f) {
        if (this.visible) {
            Minecraft.getInstance().getTextureManager().bind(ButtonWidget.WIDGETS_LOCATION);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            boolean bl = i >= this.x && j >= this.y && i < this.x + this.width && j < this.y + this.height;
            LockButtonWidget.Icon icon;
            if (this.locked) {
                if (!this.active) {
                    icon = LockButtonWidget.Icon.LOCKED_DISABLED;
                } else if (bl) {
                    icon = LockButtonWidget.Icon.LOCKED_HOVER;
                } else {
                    icon = LockButtonWidget.Icon.LOCKED;
                }
            } else if (!this.active) {
                icon = LockButtonWidget.Icon.UNLOCKED_DISABLED;
            } else if (bl) {
                icon = LockButtonWidget.Icon.UNLOCKED_HOVER;
            } else {
                icon = LockButtonWidget.Icon.UNLOCKED;
            }

            this.drawTexture(this.x, this.y, icon.getU(), icon.getV(), this.width, this.height);
        }
    }

    @Environment(EnvType.CLIENT)
    enum Icon {
        LOCKED(0, 146),
        LOCKED_HOVER(0, 166),
        LOCKED_DISABLED(0, 186),
        UNLOCKED(20, 146),
        UNLOCKED_HOVER(20, 166),
        UNLOCKED_DISABLED(20, 186);

        private final int u;
        private final int v;

        Icon(int i, int j) {
            this.u = i;
            this.v = j;
        }

        public int getU() {
            return this.u;
        }

        public int getV() {
            return this.v;
        }
    }
}

