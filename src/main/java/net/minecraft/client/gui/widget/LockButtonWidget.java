package net.minecraft.client.gui.widget;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.unmapped.C_0818095;

@Environment(EnvType.CLIENT)
public class LockButtonWidget extends C_0818095 {
    private boolean locked;

    public LockButtonWidget(int i, int j, C_0818095.C_6298894 c_6298894) {
        super(i, j, 20, 20, I18n.translate("narrator.button.difficulty_lock"), c_6298894);
    }

    @Override
    protected String getNarrationMessage() {
        return super.getNarrationMessage()
            + ". "
            + (this.isLocked() ? I18n.translate("narrator.button.difficulty_lock.locked") : I18n.translate("narrator.button.difficulty_lock.unlocked"));
    }

    public boolean isLocked() {
        return this.locked;
    }

    public void setLocked(boolean bl) {
        this.locked = bl;
    }

    @Override
    public void renderButton(int i, int j, float f) {
        Minecraft.getInstance().getTextureManager().bind(C_0818095.WIDGETS_LOCATION);
        GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
        LockButtonWidget.Icon icon;
        if (!this.active) {
            icon = this.locked ? LockButtonWidget.Icon.LOCKED_DISABLED : LockButtonWidget.Icon.UNLOCKED_DISABLED;
        } else if (this.isHovered()) {
            icon = this.locked ? LockButtonWidget.Icon.LOCKED_HOVER : LockButtonWidget.Icon.UNLOCKED_HOVER;
        } else {
            icon = this.locked ? LockButtonWidget.Icon.LOCKED : LockButtonWidget.Icon.UNLOCKED;
        }

        this.blit(this.x, this.y, icon.getU(), icon.getV(), this.width, this.height);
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

