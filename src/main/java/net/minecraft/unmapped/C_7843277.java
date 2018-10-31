package net.minecraft.unmapped;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_7843277 extends C_5142493 {
    @Override
    void push(String string);

    @Override
    void push(Supplier<String> supplier);

    @Override
    void pop();

    @Override
    void swap(String string);

    @Environment(EnvType.CLIENT)
    @Override
    void swap(Supplier<String> supplier);

    C_8440064 m_2227439();
}

