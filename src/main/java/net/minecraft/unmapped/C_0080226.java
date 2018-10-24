package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_0080226 extends NamespacedSchema {
    public C_0080226(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_6765222(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_0555610.m_2827522(schema));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        m_6765222(schema, map, "minecraft:panda");
        schema.register(
            map, "minecraft:pillager", string -> DSL.optionalFields("Inventory", DSL.list(TypeReferences.ITEM_STACK.in(schema)), C_0555610.m_2827522(schema))
        );
        return map;
    }
}

