package net.minecraft.client.option;

import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;

@Environment(EnvType.CLIENT)
public class StickyKeyBinding extends KeyBinding {
    private final BooleanSupplier toggleGetter;
    private boolean resetOnScreenClose;

    public StickyKeyBinding(String id, int code, KeyBinding.Category category, BooleanSupplier toggleGetter) {
        this(id, InputUtil.Type.KEYSYM, code, category, toggleGetter);
    }

    public StickyKeyBinding(String id, InputUtil.Type type, int code, KeyBinding.Category category, BooleanSupplier toggleGetter) {
        super(id, type, code, category);
        this.toggleGetter = toggleGetter;
    }

    @Override
    protected boolean shouldSetOnGameFocus() {
        return super.shouldSetOnGameFocus() && !this.toggleGetter.getAsBoolean();
    }

    @Override
    public void setPressed(boolean pressed) {
        if (this.toggleGetter.getAsBoolean()) {
            if (pressed) {
                super.setPressed(!this.isPressed());
            }
        } else {
            super.setPressed(pressed);
        }
    }

    @Override
    protected void reset() {
        if (this.toggleGetter.getAsBoolean() && this.isPressed() || this.resetOnScreenClose) {
            this.resetOnScreenClose = true;
        }

        this.untoggle();
    }

    public boolean shouldRestoreOnScreenClose() {
        boolean bl = this.toggleGetter.getAsBoolean() && this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.resetOnScreenClose;
        this.resetOnScreenClose = false;
        return bl;
    }

    protected void untoggle() {
        super.setPressed(false);
    }
}

