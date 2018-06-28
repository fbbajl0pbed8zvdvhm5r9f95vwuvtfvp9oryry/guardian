package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_27997083 extends NamespacedSchema {
    public C_27997083(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(
            false,
            DSL.CHUNK,
            () -> DSL.fields(
                "Level",
                DSL.optionalFields(
                    "Entities",
                    DSL.list(DSL.ENTITY_TREE.in(schema)),
                    "TileEntities",
                    DSL.list(DSL.BLOCK_ENTITY.in(schema)),
                    "TileTicks",
                    DSL.list(DSL.fields("i", DSL.BLOCK_NAME.in(schema))),
                    "Sections",
                    DSL.list(DSL.optionalFields("Palette", DSL.list(DSL.BLOCK_STATE.in(schema)))),
                    "Structures",
                    DSL.optionalFields("Starts", DSL.compoundList(DSL.STRUCTURE_FEATURE.in(schema)))
                )
            )
        );
        schema.registerType(
            false,
            DSL.STRUCTURE_FEATURE,
            () -> DSL.optionalFields(
                "Children",
                DSL.list(
                    DSL.optionalFields(
                        "CA", DSL.BLOCK_STATE.in(schema), "CB", DSL.BLOCK_STATE.in(schema), "CC", DSL.BLOCK_STATE.in(schema), "CD", DSL.BLOCK_STATE.in(schema)
                    )
                ),
                "biome",
                DSL.BIOME.in(schema)
            )
        );
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        map.put("DUMMY", DSL::remainder);
        return map;
    }
}

