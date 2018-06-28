package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.util.datafix.NamespacedSchema;

public class C_05446286 extends NamespacedSchema {
    public C_05446286(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_70603429(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    protected static void m_37084274(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema))));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = Maps.newHashMap();
        schema.registerSimple(map, "minecraft:area_effect_cloud");
        m_70603429(schema, map, "minecraft:armor_stand");
        schema.register(map, "minecraft:arrow", string -> DSL.optionalFields("inBlockState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:bat");
        m_70603429(schema, map, "minecraft:blaze");
        schema.registerSimple(map, "minecraft:boat");
        m_70603429(schema, map, "minecraft:cave_spider");
        schema.register(
            map,
            "minecraft:chest_minecart",
            string -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "DisplayState", DSL.BLOCK_STATE.in(schema))
        );
        m_70603429(schema, map, "minecraft:chicken");
        schema.register(map, "minecraft:commandblock_minecart", string -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:cow");
        m_70603429(schema, map, "minecraft:creeper");
        schema.register(
            map,
            "minecraft:donkey",
            string -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "SaddleItem", DSL.ITEM_STACK.in(schema), C_35606293.m_92805970(schema))
        );
        schema.registerSimple(map, "minecraft:dragon_fireball");
        schema.registerSimple(map, "minecraft:egg");
        m_70603429(schema, map, "minecraft:elder_guardian");
        schema.registerSimple(map, "minecraft:ender_crystal");
        m_70603429(schema, map, "minecraft:ender_dragon");
        schema.register(map, "minecraft:enderman", string -> DSL.optionalFields("carriedBlockState", DSL.BLOCK_STATE.in(schema), C_35606293.m_92805970(schema)));
        m_70603429(schema, map, "minecraft:endermite");
        schema.registerSimple(map, "minecraft:ender_pearl");
        schema.registerSimple(map, "minecraft:evocation_fangs");
        m_70603429(schema, map, "minecraft:evocation_illager");
        schema.registerSimple(map, "minecraft:eye_of_ender_signal");
        schema.register(
            map,
            "minecraft:falling_block",
            string -> DSL.optionalFields("BlockState", DSL.BLOCK_STATE.in(schema), "TileEntityData", DSL.BLOCK_ENTITY.in(schema))
        );
        schema.registerSimple(map, "minecraft:fireball");
        schema.register(map, "minecraft:fireworks_rocket", string -> DSL.optionalFields("FireworksItem", DSL.ITEM_STACK.in(schema)));
        schema.register(map, "minecraft:furnace_minecart", string -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:ghast");
        m_70603429(schema, map, "minecraft:giant");
        m_70603429(schema, map, "minecraft:guardian");
        schema.register(
            map,
            "minecraft:hopper_minecart",
            string -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "DisplayState", DSL.BLOCK_STATE.in(schema))
        );
        schema.register(
            map,
            "minecraft:horse",
            string -> DSL.optionalFields("ArmorItem", DSL.ITEM_STACK.in(schema), "SaddleItem", DSL.ITEM_STACK.in(schema), C_35606293.m_92805970(schema))
        );
        m_70603429(schema, map, "minecraft:husk");
        schema.registerSimple(map, "minecraft:illusion_illager");
        schema.register(map, "minecraft:item", string -> DSL.optionalFields("Item", DSL.ITEM_STACK.in(schema)));
        schema.register(map, "minecraft:item_frame", string -> DSL.optionalFields("Item", DSL.ITEM_STACK.in(schema)));
        schema.registerSimple(map, "minecraft:leash_knot");
        schema.register(
            map,
            "minecraft:llama",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "SaddleItem",
                DSL.ITEM_STACK.in(schema),
                "DecorItem",
                DSL.ITEM_STACK.in(schema),
                C_35606293.m_92805970(schema)
            )
        );
        schema.registerSimple(map, "minecraft:llama_spit");
        m_70603429(schema, map, "minecraft:magma_cube");
        schema.register(map, "minecraft:minecart", string -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:mooshroom");
        schema.register(
            map,
            "minecraft:mule",
            string -> DSL.optionalFields("Items", DSL.list(DSL.ITEM_STACK.in(schema)), "SaddleItem", DSL.ITEM_STACK.in(schema), C_35606293.m_92805970(schema))
        );
        m_70603429(schema, map, "minecraft:ocelot");
        schema.registerSimple(map, "minecraft:painting");
        schema.registerSimple(map, "minecraft:parrot");
        m_70603429(schema, map, "minecraft:pig");
        m_70603429(schema, map, "minecraft:polar_bear");
        schema.register(map, "minecraft:potion", string -> DSL.optionalFields("Potion", DSL.ITEM_STACK.in(schema)));
        m_70603429(schema, map, "minecraft:rabbit");
        m_70603429(schema, map, "minecraft:sheep");
        m_70603429(schema, map, "minecraft:shulker");
        schema.registerSimple(map, "minecraft:shulker_bullet");
        m_70603429(schema, map, "minecraft:silverfish");
        m_70603429(schema, map, "minecraft:skeleton");
        schema.register(map, "minecraft:skeleton_horse", string -> DSL.optionalFields("SaddleItem", DSL.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)));
        m_70603429(schema, map, "minecraft:slime");
        schema.registerSimple(map, "minecraft:small_fireball");
        schema.registerSimple(map, "minecraft:snowball");
        m_70603429(schema, map, "minecraft:snowman");
        schema.register(
            map, "minecraft:spawner_minecart", string -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema), DSL.UNTAGGED_SPAWNER.in(schema))
        );
        schema.register(map, "minecraft:spectral_arrow", string -> DSL.optionalFields("inBlockState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:spider");
        m_70603429(schema, map, "minecraft:squid");
        m_70603429(schema, map, "minecraft:stray");
        schema.registerSimple(map, "minecraft:tnt");
        schema.register(map, "minecraft:tnt_minecart", string -> DSL.optionalFields("DisplayState", DSL.BLOCK_STATE.in(schema)));
        m_70603429(schema, map, "minecraft:vex");
        schema.register(
            map,
            "minecraft:villager",
            string -> DSL.optionalFields(
                "Inventory",
                DSL.list(DSL.ITEM_STACK.in(schema)),
                "Offers",
                DSL.optionalFields(
                    "Recipes",
                    DSL.list(DSL.optionalFields("buy", DSL.ITEM_STACK.in(schema), "buyB", DSL.ITEM_STACK.in(schema), "sell", DSL.ITEM_STACK.in(schema)))
                ),
                C_35606293.m_92805970(schema)
            )
        );
        m_70603429(schema, map, "minecraft:villager_golem");
        m_70603429(schema, map, "minecraft:vindication_illager");
        m_70603429(schema, map, "minecraft:witch");
        m_70603429(schema, map, "minecraft:wither");
        m_70603429(schema, map, "minecraft:wither_skeleton");
        schema.registerSimple(map, "minecraft:wither_skull");
        m_70603429(schema, map, "minecraft:wolf");
        schema.registerSimple(map, "minecraft:xp_bottle");
        schema.registerSimple(map, "minecraft:xp_orb");
        m_70603429(schema, map, "minecraft:zombie");
        schema.register(map, "minecraft:zombie_horse", string -> DSL.optionalFields("SaddleItem", DSL.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)));
        m_70603429(schema, map, "minecraft:zombie_pigman");
        m_70603429(schema, map, "minecraft:zombie_villager");
        return map;
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = Maps.newHashMap();
        m_37084274(schema, map, "minecraft:furnace");
        m_37084274(schema, map, "minecraft:chest");
        m_37084274(schema, map, "minecraft:trapped_chest");
        schema.registerSimple(map, "minecraft:ender_chest");
        schema.register(map, "minecraft:jukebox", string -> DSL.optionalFields("RecordItem", DSL.ITEM_STACK.in(schema)));
        m_37084274(schema, map, "minecraft:dispenser");
        m_37084274(schema, map, "minecraft:dropper");
        schema.registerSimple(map, "minecraft:sign");
        schema.register(map, "minecraft:mob_spawner", string -> DSL.UNTAGGED_SPAWNER.in(schema));
        schema.register(map, "minecraft:piston", string -> DSL.optionalFields("blockState", DSL.BLOCK_STATE.in(schema)));
        m_37084274(schema, map, "minecraft:brewing_stand");
        schema.registerSimple(map, "minecraft:enchanting_table");
        schema.registerSimple(map, "minecraft:end_portal");
        schema.registerSimple(map, "minecraft:beacon");
        schema.registerSimple(map, "minecraft:skull");
        schema.registerSimple(map, "minecraft:daylight_detector");
        m_37084274(schema, map, "minecraft:hopper");
        schema.registerSimple(map, "minecraft:comparator");
        schema.registerSimple(map, "minecraft:banner");
        schema.registerSimple(map, "minecraft:structure_block");
        schema.registerSimple(map, "minecraft:end_gateway");
        schema.registerSimple(map, "minecraft:command_block");
        m_37084274(schema, map, "minecraft:shulker_box");
        schema.registerSimple(map, "minecraft:bed");
        return map;
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        schema.registerType(false, DSL.LEVEL, DSL::remainder);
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
                    DSL.list(DSL.optionalFields("Palette", DSL.list(DSL.BLOCK_STATE.in(schema))))
                )
            )
        );
        schema.registerType(true, DSL.BLOCK_ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.namespacedString(), map2));
        schema.registerType(true, DSL.ENTITY_TREE, () -> DSL.optionalFields("Passengers", DSL.list(DSL.ENTITY_TREE.in(schema)), DSL.ENTITY.in(schema)));
        schema.registerType(true, DSL.ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.namespacedString(), map));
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
                C_13445011.f_24321312,
                HookFunction.IDENTITY
            )
        );
        schema.registerType(false, DSL.HOTBAR, () -> DSL.compoundList(DSL.list(DSL.ITEM_STACK.in(schema))));
        schema.registerType(false, DSL.OPTIONS, DSL::remainder);
        schema.registerType(
            false,
            DSL.STRUCTURE,
            () -> DSL.optionalFields(
                "entities",
                DSL.list(DSL.optionalFields("nbt", DSL.ENTITY_TREE.in(schema))),
                "blocks",
                DSL.list(DSL.optionalFields("nbt", DSL.BLOCK_ENTITY.in(schema))),
                "palette",
                DSL.list(DSL.BLOCK_STATE.in(schema))
            )
        );
        schema.registerType(false, DSL.BLOCK_NAME, () -> DSL.constType(DSL.namespacedString()));
        schema.registerType(false, DSL.ITEM_NAME, () -> DSL.constType(DSL.namespacedString()));
        schema.registerType(false, DSL.BLOCK_STATE, DSL::remainder);
        Supplier<TypeTemplate> supplier = () -> DSL.compoundList(DSL.ITEM_NAME.in(schema), DSL.constType(DSL.intType()));
        schema.registerType(
            false,
            DSL.STATS,
            () -> DSL.optionalFields(
                "stats",
                DSL.optionalFields(
                    "minecraft:mined",
                    DSL.compoundList(DSL.BLOCK_NAME.in(schema), DSL.constType(DSL.intType())),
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
                        DSL.compoundList(DSL.constType(DSL.namespacedString()), DSL.constType(DSL.intType())),
                        "minecraft:killed_by",
                        DSL.compoundList(DSL.constType(DSL.namespacedString()), DSL.constType(DSL.intType())),
                        "minecraft:custom",
                        DSL.compoundList(DSL.constType(DSL.namespacedString()), DSL.constType(DSL.intType()))
                    )
                )
            )
        );
        schema.registerType(
            false, DSL.SAVED_DATA, () -> DSL.optionalFields("data", DSL.optionalFields("Features", DSL.compoundList(DSL.STRUCTURE_FEATURE.in(schema))))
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
                )
            )
        );
        schema.registerType(
            true,
            DSL.UNTAGGED_SPAWNER,
            () -> DSL.optionalFields("SpawnPotentials", DSL.list(DSL.fields("Entity", DSL.ENTITY_TREE.in(schema))), "SpawnData", DSL.ENTITY_TREE.in(schema))
        );
        schema.registerType(
            false,
            DSL.ADVANCEMENTS,
            () -> DSL.optionalFields(
                "minecraft:adventure/adventuring_time", DSL.optionalFields("criteria", DSL.compoundList(DSL.BIOME.in(schema), DSL.constType(DSL.string())))
            )
        );
        schema.registerType(false, DSL.BIOME, () -> DSL.constType(DSL.namespacedString()));
    }
}

