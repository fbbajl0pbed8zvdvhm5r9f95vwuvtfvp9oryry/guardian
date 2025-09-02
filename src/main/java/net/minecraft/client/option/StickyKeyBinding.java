package net.minecraft.client.option;

import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;

@Environment(EnvType.CLIENT)
public class StickyKeyBinding extends KeyBinding {
    private final BooleanSupplier toggleGetter;
    private boolean field_62108;

    public StickyKeyBinding(String id, int code, KeyBinding.class_11900 enum_, BooleanSupplier toggleGetter) {
        this(id, InputUtil.Type.KEYSYM, code, enum_, toggleGetter);
    }

    public StickyKeyBinding(String string, InputUtil.Type type, int i, KeyBinding.class_11900 enum_, BooleanSupplier booleanSupplier) {
        super(string, type, i, enum_);
        this.toggleGetter = booleanSupplier;
    }

    @Override
    protected boolean method_72701() {
        return super.method_72701() && !this.toggleGetter.getAsBoolean();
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
        if (this.toggleGetter.getAsBoolean() && this.isPressed() || this.field_62108) {
            this.field_62108 = true;
        }

        this.untoggle();
    }

    public boolean method_73364() {
        boolean bl = this.toggleGetter.getAsBoolean() && this.boundKey.getCategory() == InputUtil.Type.KEYSYM && this.field_62108;
        this.field_62108 = false;
        return bl;
    }

    protected void untoggle() {
        super.setPressed(false);
    }
}

