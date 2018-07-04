package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;

public class C_6679075 extends Schema {
    public C_6679075(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            true,
            TypeReferences.ITEM_STACK,
            () -> DSL.hook(
                DSL.optionalFields(
                    "id",
                    TypeReferences.ITEM_NAME.in(schema),
                    "tag",
                    DSL.optionalFields(
                        "EntityTag",
                        TypeReferences.ENTITY_TREE.in(schema),
                        "BlockEntityTag",
                        TypeReferences.BLOCK_ENTITY.in(schema),
                        "CanDestroy",
                        DSL.list(TypeReferences.BLOCK_NAME.in(schema)),
                        "CanPlaceOn",
                        DSL.list(TypeReferences.BLOCK_NAME.in(schema))
                    )
                ),
                C_1585647.f_3205031,
                HookFunction.IDENTITY
            )
        );
    }
}

