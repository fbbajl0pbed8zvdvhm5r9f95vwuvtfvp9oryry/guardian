package net.minecraft.unmapped;

import javax.annotation.Nullable;

public interface Clearable {
    void clear();

    static void clearObject(@Nullable Object object) {
        if (object instanceof Clearable) {
            ((Clearable)object).clear();
        }
    }
}

