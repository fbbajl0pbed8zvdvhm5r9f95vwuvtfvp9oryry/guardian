package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.fixes.References;

public class V1451_7 extends NamespacedSchema {
    public V1451_7(int versionKey, Schema parent) {
        super(versionKey, parent);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> entityTypes, Map<String, Supplier<TypeTemplate>> blockEntityTypes) {
        super.registerTypes(schema, entityTypes, blockEntityTypes);
        schema.registerType(
            false,
            References.STRUCTURE_FEATURE,
            () -> DSL.optionalFields(
                "Children",
                DSL.list(
                    DSL.optionalFields(
                        "CA",
                        References.BLOCK_STATE.in(schema),
                        "CB",
                        References.BLOCK_STATE.in(schema),
                        "CC",
                        References.BLOCK_STATE.in(schema),
                        "CD",
                        References.BLOCK_STATE.in(schema)
                    )
                )
            )
        );
    }
}

