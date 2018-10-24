package net.minecraft.unmapped;

import net.minecraft.resource.Identifier;
import net.minecraft.util.registry.Registry;

public abstract class C_3564615<T> extends Registry<T> {
    public abstract <V extends T> V m_9695058(int i, Identifier identifier, V object);

    public abstract <V extends T> V m_8185171(Identifier identifier, V object);

    public abstract boolean m_1706147();
}

