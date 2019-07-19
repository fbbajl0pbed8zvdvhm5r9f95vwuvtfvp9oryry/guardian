package net.minecraft;

import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
abstract class class_1050$class_1051 implements AutoCloseable {
    protected boolean field_5228;

    private class_1050$class_1051() {
    }

    int method_4543(long l, long m, int i) {
        try {
            return this.method_4544(m, i);
        } catch (IOException iOException) {
            this.field_5228 = true;
            return 0;
        }
    }

    void method_4547(long l, int i) {
        try {
            this.method_4545(i);
        } catch (IOException iOException) {
            this.field_5228 = true;
        }
    }

    int method_4546(long l) {
        return this.field_5228 ? 1 : 0;
    }

    protected abstract int method_4544(long l, int i) throws IOException;

    protected abstract void method_4545(int i) throws IOException;

    @Override
    public abstract void close() throws IOException;
}

