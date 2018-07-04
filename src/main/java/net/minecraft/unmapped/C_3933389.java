package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_3933389 extends NamespacedSchema {
    public C_3933389(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_4960614(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_0555610.m_2827522(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_4960614(schema, map, "minecraft:turtle");
        m_4960614(schema, map, "minecraft:cod_mob");
        m_4960614(schema, map, "minecraft:tropical_fish");
        m_4960614(schema, map, "minecraft:salmon_mob");
        m_4960614(schema, map, "minecraft:puffer_fish");
        m_4960614(schema, map, "minecraft:phantom");
        m_4960614(schema, map, "minecraft:dolphin");
        m_4960614(schema, map, "minecraft:drowned");
        schema.register(map, "minecraft:trident", string -> DSL.optionalFields("inBlockState", TypeReferences.BLOCK_STATE.in(schema)));
        return map;
    }
}

