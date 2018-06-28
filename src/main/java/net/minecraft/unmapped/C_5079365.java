package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.Typed;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.util.Pair;

public abstract class C_5079365 extends C_1743393 {
    public C_5079365(Schema schema, boolean bl) {
        super(schema, bl);
    }

    @Override
    protected Pair<String, Typed<?>> m_7154868(String string, Typed<?> typed) {
        Dynamic<?> dynamic = typed.getOrCreate(DSL.remainderFinder());
        Pair<String, Dynamic<?>> pair = this.m_1505701(string, dynamic);
        return Pair.of(pair.getFirst(), typed.set(DSL.remainderFinder(), pair.getSecond()));
    }

    protected abstract Pair<String, Dynamic<?>> m_1505701(String string, Dynamic<?> dynamic);
}

