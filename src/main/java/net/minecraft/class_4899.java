package net.minecraft;

import java.util.concurrent.Callable;
import net.minecraft.block.Block;

final class class_4899 implements Callable {
    class_4899(int var1, Block var2) {
        this.field_5327 = var1;
        this.field_8858 = var2;
    }

    public String call() {
        try {
            return String.format("ID #%d (%s // %s)", this.field_5327, this.field_8858.getTranslationKey(), this.field_8858.getClass().getCanonicalName());
        } catch (Throwable var2) {
            return "ID #" + this.field_5327;
        }
    }
}

