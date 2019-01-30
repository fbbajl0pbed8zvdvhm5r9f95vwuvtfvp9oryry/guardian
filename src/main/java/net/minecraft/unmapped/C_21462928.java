package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_21462928 extends NamespacedSchema {
    public C_21462928(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.register(
            map,
            "minecraft:wandering_trader",
            string -> DSL.optionalFields(
                "Inventory",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "Offers",
                DSL.optionalFields(
                    "Recipes",
                    DSL.list(
                        DSL.optionalFields(
                            "buy",
                            TypeReferences.ITEM_STACK.in(schema),
                            "buyB",
                            TypeReferences.ITEM_STACK.in(schema),
                            "sell",
                            TypeReferences.ITEM_STACK.in(schema)
                        )
                    )
                ),
                C_35606293.m_92805970(schema)
            )
        );
        schema.register(
            map,
            "minecraft:trader_llama",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "SaddleItem",
                TypeReferences.ITEM_STACK.in(schema),
                "DecorItem",
                TypeReferences.ITEM_STACK.in(schema),
                C_35606293.m_92805970(schema)
            )
        );
        return map;
    }
}

