package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_04470497 extends Schema {
    public C_04470497(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            false,
            DSL.PLAYER,
            () -> DSL.optionalFields(
                "RootVehicle",
                DSL.optionalFields("Entity", DSL.ENTITY_TREE.in(schema)),
                "Inventory",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "EnderItems",
                DSL.list(DSL.ITEM_STACK.in(schema))
            )
        );
        schema.registerType(true, DSL.ENTITY_TREE, () -> DSL.optionalFields("Passengers", DSL.list(DSL.ENTITY_TREE.in(schema)), DSL.ENTITY.in(schema)));
    }
}

