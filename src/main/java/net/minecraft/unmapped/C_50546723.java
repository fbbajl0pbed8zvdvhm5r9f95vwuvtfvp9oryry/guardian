package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_50546723 extends NamespacedSchema {
    public C_50546723(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_56748161(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_56748161(schema, map, "minecraft:cat");
        return map;
    }
}

