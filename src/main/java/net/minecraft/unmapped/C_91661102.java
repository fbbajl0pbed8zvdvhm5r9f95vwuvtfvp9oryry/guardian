package net.minecraft.unmapped;

import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public interface C_91661102 extends C_74621486 {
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

    C_63290426 m_58755692();
}

