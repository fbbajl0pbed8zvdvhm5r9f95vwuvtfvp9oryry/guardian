package net.minecraft.client.option;

import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;

@Environment(EnvType.CLIENT)
public class StickyKeyBinding extends KeyBinding {
    private final BooleanSupplier toggleGetter;
    private boolean resetOnScreenClose;
    private final boolean field_62926;

    public StickyKeyBinding(String id, int code, KeyBinding.Category category, BooleanSupplier toggleGetter, boolean bl) {
        this(id, InputUtil.Type.KEYSYM, code, category, toggleGetter, bl);
    }

    public StickyKeyBinding(String id, InputUtil.Type type, int code, KeyBinding.Category category, BooleanSupplier toggleGetter, boolean bl) {
        super(id, type, code, category);
        this.toggleGetter = toggleGetter;
        this.field_62926 = bl;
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
        boolean bl = this.field_62926 && this.toggleGetter.getAsBoolean() && this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.resetOnScreenClose;
        this.resetOnScreenClose = false;
        return bl;
    }

    protected void untoggle() {
        super.setPressed(false);
    }
}

