package net.minecraft;

import java.io.Closeable;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public interface class_4142 extends Closeable {
    @Override
    default void close() {
    }

    @Nullable
    default class_4135 method_18486(char c) {
        return null;
    }
}

