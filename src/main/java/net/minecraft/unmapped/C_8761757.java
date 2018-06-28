package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_8761757 extends Schema {
    public C_8761757(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_5288082(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_0555610.m_2827522(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_5288082(schema, map, "ZombieVillager");
        m_5288082(schema, map, "Husk");
        return map;
    }
}

