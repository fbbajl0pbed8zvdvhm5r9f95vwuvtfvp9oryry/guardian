package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_87149428 extends Schema {
    public C_87149428(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_31227440(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_31227440(schema, map, "PolarBear");
        return map;
    }
}

