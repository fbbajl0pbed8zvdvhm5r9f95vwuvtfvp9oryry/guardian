package net.minecraft.util.datafix.schemas;

import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import java.util.Map;
import java.util.function.Supplier;

public class V4317 extends NamespacedSchema {
    public V4317(int i, Schema schema) {
        super(i, schema);
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerBlockEntities(schema);
        schema.registerSimple(map, "minecraft:mine_crafter");
        schema.registerSimple(map, "minecraft:mine_travelling_block");
        schema.registerSimple(map, "minecraft:mine_revisitor");
        schema.registerSimple(map, "minecraft:mob_trophy");
        return map;
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = super.registerEntities(schema);
        schema.registerSimple(map, "minecraft:angry_ghast");
        schema.registerSimple(map, "minecraft:pet_armadillo");
        schema.registerSimple(map, "minecraft:pet_axolotl");
        schema.registerSimple(map, "minecraft:pet_bee");
        schema.registerSimple(map, "minecraft:pet_cat");
        schema.registerSimple(map, "minecraft:pet_chicken");
        schema.registerSimple(map, "minecraft:pet_cow");
        schema.registerSimple(map, "minecraft:pet_creeper");
        schema.registerSimple(map, "minecraft:pet_fox");
        schema.registerSimple(map, "minecraft:pet_frog");
        schema.registerSimple(map, "minecraft:pet_slime");
        schema.registerSimple(map, "minecraft:pet_turtle");
        schema.registerSimple(map, "minecraft:pet_wolf");
        schema.registerSimple(map, "minecraft:pet_polar_bear");
        schema.registerSimple(map, "minecraft:pet_mooshroom");
        return map;
    }
}

