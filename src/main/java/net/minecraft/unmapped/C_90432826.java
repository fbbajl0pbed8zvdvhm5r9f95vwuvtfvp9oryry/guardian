package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;

public class C_90432826 extends Schema {
    public C_90432826(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        map.remove("EntityHorse");
        schema.register(
            map,
            "Horse",
            () -> DSL.optionalFields(
                "ArmorItem", TypeReferences.ITEM_STACK.in(schema), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        schema.register(
            map,
            "Donkey",
            () -> DSL.optionalFields(
                "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        schema.register(
            map,
            "Mule",
            () -> DSL.optionalFields(
                "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        schema.register(map, "ZombieHorse", () -> DSL.optionalFields("SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)));
        schema.register(map, "SkeletonHorse", () -> DSL.optionalFields("SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)));
        return map;
    }
}

