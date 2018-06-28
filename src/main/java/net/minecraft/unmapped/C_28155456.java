package net.minecraft.unmapped;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_28155456 extends Schema {
    public C_28155456(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_70672754(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_70672754(schema, map, "ZombieVillager");
        m_70672754(schema, map, "Husk");
        return map;
    }
}

