package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_13499916 extends Schema {
    public C_13499916(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_24619321(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_24619321(schema, map, "WitherSkeleton");
        m_24619321(schema, map, "Stray");
        return map;
    }
}

