package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public abstract class C_06803903<T> extends Registry<T> {
    public abstract <V extends T> V m_26252208(int i, Identifier identifier, V object);

    public abstract <V extends T> V m_30368144(Identifier identifier, V object);

    public abstract boolean m_59869255();
}

