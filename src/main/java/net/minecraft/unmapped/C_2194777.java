package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_2194777 extends NamespacedSchema {
    public C_2194777(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_9089802(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_0555610.m_2827522(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_9089802(schema, map, "minecraft:illager_beast");
        return map;
    }
}

