package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;

public abstract class C_57468525 extends C_41040413 {
    public C_57468525(String string, Schema schema, boolean bl) {
        super(string, schema, bl);
    }

    @Override
    protected Pair<String, Typed<?>> m_77350499(String string, Typed<?> typed) {
        Pair<String, Dynamic<?>> pair = this.m_24876418(string, typed.getOrCreate(DSL.remainderFinder()));
        return Pair.of(pair.getFirst(), typed.set(DSL.remainderFinder(), pair.getSecond()));
    }

    protected abstract Pair<String, Dynamic<?>> m_24876418(String string, Dynamic<?> dynamic);
}

