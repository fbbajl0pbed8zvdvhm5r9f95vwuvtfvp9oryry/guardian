package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import java.util.Map;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;

public class C_13445011 extends NamespacedSchema {
    protected static final HookFunction f_24321312 = new HookFunction() {
        @Override
        public <T> T apply(DynamicOps<T> dynamicOps, T object) {
            return C_69176614.m_47229947(new Dynamic<>(dynamicOps, object), ItemBlockEntityTagFix.OLD_IDS, "minecraft:armor_stand");
        }
    };

    public C_13445011(int i, Schema schema) {
        super(i, schema);
    }

    protected static void m_44718058(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> C_35606293.m_92805970(schema));
    }

    protected static void m_41334022(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = Maps.newHashMap();
        schema.registerSimple(map, "minecraft:area_effect_cloud");
        m_44718058(schema, map, "minecraft:armor_stand");
        schema.register(map, "minecraft:arrow", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_44718058(schema, map, "minecraft:bat");
        m_44718058(schema, map, "minecraft:blaze");
        schema.registerSimple(map, "minecraft:boat");
        m_44718058(schema, map, "minecraft:cave_spider");
        schema.register(
            map,
            "minecraft:chest_minecart",
            string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        m_44718058(schema, map, "minecraft:chicken");
        schema.register(map, "minecraft:commandblock_minecart", string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_44718058(schema, map, "minecraft:cow");
        m_44718058(schema, map, "minecraft:creeper");
        schema.register(
            map,
            "minecraft:donkey",
            string -> DSL.optionalFields(
                "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        schema.registerSimple(map, "minecraft:dragon_fireball");
        m_41334022(schema, map, "minecraft:egg");
        m_44718058(schema, map, "minecraft:elder_guardian");
        schema.registerSimple(map, "minecraft:ender_crystal");
        m_44718058(schema, map, "minecraft:ender_dragon");
        schema.register(map, "minecraft:enderman", string -> DSL.optionalFields("carried", TypeReferences.BLOCK_NAME.in(schema), C_35606293.m_92805970(schema)));
        m_44718058(schema, map, "minecraft:endermite");
        m_41334022(schema, map, "minecraft:ender_pearl");
        schema.registerSimple(map, "minecraft:eye_of_ender_signal");
        schema.register(
            map,
            "minecraft:falling_block",
            string -> DSL.optionalFields("Block", TypeReferences.BLOCK_NAME.in(schema), "TileEntityData", TypeReferences.BLOCK_ENTITY.in(schema))
        );
        m_41334022(schema, map, "minecraft:fireball");
        schema.register(map, "minecraft:fireworks_rocket", string -> DSL.optionalFields("FireworksItem", TypeReferences.ITEM_STACK.in(schema)));
        schema.register(map, "minecraft:furnace_minecart", string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_44718058(schema, map, "minecraft:ghast");
        m_44718058(schema, map, "minecraft:giant");
        m_44718058(schema, map, "minecraft:guardian");
        schema.register(
            map,
            "minecraft:hopper_minecart",
            string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        schema.register(
            map,
            "minecraft:horse",
            string -> DSL.optionalFields(
                "ArmorItem", TypeReferences.ITEM_STACK.in(schema), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        m_44718058(schema, map, "minecraft:husk");
        schema.register(map, "minecraft:item", string -> DSL.optionalFields("Item", TypeReferences.ITEM_STACK.in(schema)));
        schema.register(map, "minecraft:item_frame", string -> DSL.optionalFields("Item", TypeReferences.ITEM_STACK.in(schema)));
        schema.registerSimple(map, "minecraft:leash_knot");
        m_44718058(schema, map, "minecraft:magma_cube");
        schema.register(map, "minecraft:minecart", string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_44718058(schema, map, "minecraft:mooshroom");
        schema.register(
            map,
            "minecraft:mule",
            string -> DSL.optionalFields(
                "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema)
            )
        );
        m_44718058(schema, map, "minecraft:ocelot");
        schema.registerSimple(map, "minecraft:painting");
        schema.registerSimple(map, "minecraft:parrot");
        m_44718058(schema, map, "minecraft:pig");
        m_44718058(schema, map, "minecraft:polar_bear");
        schema.register(
            map,
            "minecraft:potion",
            string -> DSL.optionalFields("Potion", TypeReferences.ITEM_STACK.in(schema), "inTile", TypeReferences.BLOCK_NAME.in(schema))
        );
        m_44718058(schema, map, "minecraft:rabbit");
        m_44718058(schema, map, "minecraft:sheep");
        m_44718058(schema, map, "minecraft:shulker");
        schema.registerSimple(map, "minecraft:shulker_bullet");
        m_44718058(schema, map, "minecraft:silverfish");
        m_44718058(schema, map, "minecraft:skeleton");
        schema.register(
            map, "minecraft:skeleton_horse", string -> DSL.optionalFields("SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema))
        );
        m_44718058(schema, map, "minecraft:slime");
        m_41334022(schema, map, "minecraft:small_fireball");
        m_41334022(schema, map, "minecraft:snowball");
        m_44718058(schema, map, "minecraft:snowman");
        schema.register(
            map,
            "minecraft:spawner_minecart",
            string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), TypeReferences.UNTAGGED_SPAWNER.in(schema))
        );
        schema.register(map, "minecraft:spectral_arrow", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_44718058(schema, map, "minecraft:spider");
        m_44718058(schema, map, "minecraft:squid");
        m_44718058(schema, map, "minecraft:stray");
        schema.registerSimple(map, "minecraft:tnt");
        schema.register(map, "minecraft:tnt_minecart", string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema)));
        schema.register(
            map,
            "minecraft:villager",
            string -> DSL.optionalFields(
                "Inventory",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "Offers",
                DSL.optionalFields(
                    "Recipes",
                    DSL.list(
                        DSL.optionalFields(
                            "buy",
                            TypeReferences.ITEM_STACK.in(schema),
                            "buyB",
                            TypeReferences.ITEM_STACK.in(schema),
                            "sell",
                            TypeReferences.ITEM_STACK.in(schema)
                        )
                    )
                ),
                C_35606293.m_92805970(schema)
            )
        );
        m_44718058(schema, map, "minecraft:villager_golem");
        m_44718058(schema, map, "minecraft:witch");
        m_44718058(schema, map, "minecraft:wither");
        m_44718058(schema, map, "minecraft:wither_skeleton");
        m_41334022(schema, map, "minecraft:wither_skull");
        m_44718058(schema, map, "minecraft:wolf");
        m_41334022(schema, map, "minecraft:xp_bottle");
        schema.registerSimple(map, "minecraft:xp_orb");
        m_44718058(schema, map, "minecraft:zombie");
        schema.register(
            map, "minecraft:zombie_horse", string -> DSL.optionalFields("SaddleItem", TypeReferences.ITEM_STACK.in(schema), C_35606293.m_92805970(schema))
        );
        m_44718058(schema, map, "minecraft:zombie_pigman");
        m_44718058(schema, map, "minecraft:zombie_villager");
        schema.registerSimple(map, "minecraft:evocation_fangs");
        m_44718058(schema, map, "minecraft:evocation_illager");
        schema.registerSimple(map, "minecraft:illusion_illager");
        schema.register(
            map,
            "minecraft:llama",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "SaddleItem",
                TypeReferences.ITEM_STACK.in(schema),
                "DecorItem",
                TypeReferences.ITEM_STACK.in(schema),
                C_35606293.m_92805970(schema)
            )
        );
        schema.registerSimple(map, "minecraft:llama_spit");
        m_44718058(schema, map, "minecraft:vex");
        m_44718058(schema, map, "minecraft:vindication_illager");
        return map;
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        super.registerTypes(schema, map, map2);
        schema.registerType(true, TypeReferences.ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.namespacedString(), map));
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
                f_24321312,
                HookFunction.IDENTITY
            )
        );
    }
}

