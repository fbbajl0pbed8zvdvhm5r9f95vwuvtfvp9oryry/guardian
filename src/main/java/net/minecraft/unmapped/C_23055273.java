package net.minecraft.unmapped;

import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_23055273 extends NamespacedSchema {
    public C_23055273(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.registerSimple(map, "minecraft:egg");
        schema.registerSimple(map, "minecraft:ender_pearl");
        schema.registerSimple(map, "minecraft:fireball");
        schema.register(map, "minecraft:potion", string -> DSL.optionalFields("Potion", DSL.ITEM_STACK.in(schema)));
        schema.registerSimple(map, "minecraft:small_fireball");
        schema.registerSimple(map, "minecraft:snowball");
        schema.registerSimple(map, "minecraft:wither_skull");
        schema.registerSimple(map, "minecraft:xp_bottle");
        schema.register(map, "minecraft:arrow", () -> DSL.optionalFields("inBlockState", DSL.BLOCK_STATE.in(schema)));
        schema.register(map, "minecraft:enderman", () -> DSL.optionalFields("carriedBlockState", DSL.BLOCK_STATE.in(schema), C_35606293.m_92805970(schema)));
        schema.register(
            map, "minecraft:falling_block", () -> DSL.optionalFields("BlockState", DSL.BLOCK_STATE.in(schema), "TileEntityData", DSL.BLOCK_ENTITY.in(schema))
        );
        schema.register(map, "minecraft:spectral_arrow", () -> DSL.optionalFields("inBlockState", DSL.BLOCK_STATE.in(schema)));
        schema.register(
            map, "minecraft:chest_minecart", () -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "DisplayState", DSL.BLOCK_STATE.in(schema))
        );
        schema.register(map, "minecraft:commandblock_minecart", () -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        schema.register(map, "minecraft:furnace_minecart", () -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        schema.register(
            map,
            "minecraft:hopper_minecart",
            () -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "DisplayState", DSL.BLOCK_STATE.in(schema))
        );
        schema.register(map, "minecraft:minecart", () -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        schema.register(
            map, "minecraft:spawner_minecart", () -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema), DSL.UNTAGGED_SPAWNER.in(schema))
        );
        schema.register(map, "minecraft:tnt_minecart", () -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        return map;
    }
}

