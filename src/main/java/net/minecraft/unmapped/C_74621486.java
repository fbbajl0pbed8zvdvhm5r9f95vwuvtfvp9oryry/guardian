package net.minecraft.unmapped;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_74621486 {
    void start();

    void stop();

    void push(String string);

    void push(Supplier<String> supplier);

    void pop();

    void swap(String string);

    @Environment(EnvType.CLIENT)
    void swap(Supplier<String> supplier);
}

