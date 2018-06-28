package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class C_99180863 extends Schema {
    public C_99180863(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(false, DSL.RECIPE, () -> DSL.constType(DSL.namespacedString()));
        schema.registerType(
            false,
            DSL.PLAYER,
            () -> DSL.optionalFields(
                "RootVehicle",
                DSL.optionalFields("Entity", DSL.ENTITY_TREE.in(schema)),
                "Inventory",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "EnderItems",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                DSL.optionalFields(
                    "ShoulderEntityLeft",
                    DSL.ENTITY_TREE.in(schema),
                    "ShoulderEntityRight",
                    DSL.ENTITY_TREE.in(schema),
                    "recipeBook",
                    DSL.optionalFields("recipes", DSL.list(DSL.RECIPE.in(schema)), "toBeDisplayed", DSL.list(DSL.RECIPE.in(schema)))
                )
            )
        );
        schema.registerType(false, DSL.HOTBAR, () -> DSL.compoundList(DSL.list(DSL.ITEM_STACK.in(schema))));
    }
}

