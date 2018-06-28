package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import java.util.Map;
import java.util.function.Supplier;

public class C_60660911 extends Schema {
    public C_60660911(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            true,
            DSL.ITEM_STACK,
            () -> DSL.hook(
                DSL.optionalFields(
                    "id",
                    DSL.ITEM_NAME.in(schema),
                    "tag",
                    DSL.optionalFields(
                        "EntityTag",
                        DSL.ENTITY_TREE.in(schema),
                        "BlockEntityTag",
                        DSL.BLOCK_ENTITY.in(schema),
                        "CanDestroy",
                        DSL.list(DSL.BLOCK_NAME.in(schema)),
                        "CanPlaceOn",
                        DSL.list(DSL.BLOCK_NAME.in(schema))
                    )
                ),
                C_69176614.f_80846155,
                HookFunction.IDENTITY
            )
        );
    }
}

