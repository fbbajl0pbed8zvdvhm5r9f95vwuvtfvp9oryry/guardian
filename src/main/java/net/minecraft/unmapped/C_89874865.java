package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_89874865 extends NamespacedSchema {
    public C_89874865(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        Supplier<TypeTemplate> supplier = () -> DSL.compoundList(TypeReferences.ITEM_NAME.in(schema), DSL.constType(DSL.intType()));
        schema.registerType(
            false,
            TypeReferences.STATS,
            () -> DSL.optionalFields(
                "stats",
                DSL.optionalFields(
                    "minecraft:mined",
                    DSL.compoundList(TypeReferences.BLOCK_NAME.in(schema), DSL.constType(DSL.intType())),
                    "minecraft:crafted",
                    supplier.get(),
                    "minecraft:used",
                    supplier.get(),
                    "minecraft:broken",
                    supplier.get(),
                    "minecraft:picked_up",
                    supplier.get(),
                    DSL.optionalFields(
                        "minecraft:dropped",
                        supplier.get(),
                        "minecraft:killed",
                        DSL.compoundList(TypeReferences.ENTITY_NAME.in(schema), DSL.constType(DSL.intType())),
                        "minecraft:killed_by",
                        DSL.compoundList(TypeReferences.ENTITY_NAME.in(schema), DSL.constType(DSL.intType())),
                        "minecraft:custom",
                        DSL.compoundList(DSL.constType(DSL.namespacedString()), DSL.constType(DSL.intType()))
                    )
                )
            )
        );
    }
}

