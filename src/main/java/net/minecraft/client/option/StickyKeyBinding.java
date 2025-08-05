package net.minecraft.client.option;

import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.InputUtil;

@Environment(EnvType.CLIENT)
public class StickyKeyBinding extends KeyBinding {
    private final BooleanSupplier toggleGetter;

    public StickyKeyBinding(String id, int code, String category, BooleanSupplier toggleGetter) {
        this(id, InputUtil.Type.KEYSYM, code, category, toggleGetter);
    }

    public StickyKeyBinding(String string, InputUtil.Type type, int i, String string2, BooleanSupplier booleanSupplier) {
        super(string, type, i, string2);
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
        this.untoggle();
    }

    protected void untoggle() {
        super.setPressed(false);
    }
}

