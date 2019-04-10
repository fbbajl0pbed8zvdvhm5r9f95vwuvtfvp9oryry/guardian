package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DSL;
import com.mojang.datafixers.DataFixUtils;
import com.mojang.datafixers.Dynamic;
import com.mojang.datafixers.schemas.Schema;
import com.mojang.datafixers.types.DynamicOps;
import com.mojang.datafixers.types.templates.TypeTemplate;
import com.mojang.datafixers.types.templates.Hook.HookFunction;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import net.minecraft.datafixer.TypeReferences;
import net.minecraft.util.datafix.NamespacedSchema;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_69176614 extends Schema {
    private static final Logger f_70227988 = LogManager.getLogger();
    private static final Map<String, String> f_52453077 = DataFixUtils.make(Maps.newHashMap(), hashMap -> {
        hashMap.put("minecraft:furnace", "Furnace");
        hashMap.put("minecraft:lit_furnace", "Furnace");
        hashMap.put("minecraft:chest", "Chest");
        hashMap.put("minecraft:trapped_chest", "Chest");
        hashMap.put("minecraft:ender_chest", "EnderChest");
        hashMap.put("minecraft:jukebox", "RecordPlayer");
        hashMap.put("minecraft:dispenser", "Trap");
        hashMap.put("minecraft:dropper", "Dropper");
        hashMap.put("minecraft:sign", "Sign");
        hashMap.put("minecraft:mob_spawner", "MobSpawner");
        hashMap.put("minecraft:noteblock", "Music");
        hashMap.put("minecraft:brewing_stand", "Cauldron");
        hashMap.put("minecraft:enhanting_table", "EnchantTable");
        hashMap.put("minecraft:command_block", "CommandBlock");
        hashMap.put("minecraft:beacon", "Beacon");
        hashMap.put("minecraft:skull", "Skull");
        hashMap.put("minecraft:daylight_detector", "DLDetector");
        hashMap.put("minecraft:hopper", "Hopper");
        hashMap.put("minecraft:banner", "Banner");
        hashMap.put("minecraft:flower_pot", "FlowerPot");
        hashMap.put("minecraft:repeating_command_block", "CommandBlock");
        hashMap.put("minecraft:chain_command_block", "CommandBlock");
        hashMap.put("minecraft:standing_sign", "Sign");
        hashMap.put("minecraft:wall_sign", "Sign");
        hashMap.put("minecraft:piston_head", "Piston");
        hashMap.put("minecraft:daylight_detector_inverted", "DLDetector");
        hashMap.put("minecraft:unpowered_comparator", "Comparator");
        hashMap.put("minecraft:powered_comparator", "Comparator");
        hashMap.put("minecraft:wall_banner", "Banner");
        hashMap.put("minecraft:standing_banner", "Banner");
        hashMap.put("minecraft:structure_block", "Structure");
        hashMap.put("minecraft:end_portal", "Airportal");
        hashMap.put("minecraft:end_gateway", "EndGateway");
        hashMap.put("minecraft:shield", "Banner");
    });
    protected static final HookFunction f_80846155 = new HookFunction() {
        @Override
        public <T> T apply(DynamicOps<T> dynamicOps, T object) {
            return C_69176614.m_47229947(new Dynamic<>(dynamicOps, object), C_69176614.f_52453077, "ArmorStand");
        }
    };

    public C_69176614(int i, Schema schema) {
        super(i, schema);
    }

    protected static TypeTemplate m_55265689(Schema schema) {
        return DSL.optionalFields("Equipment", DSL.list(TypeReferences.ITEM_STACK.in(schema)));
    }

    protected static void m_01251381(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> m_55265689(schema));
    }

    protected static void m_07019298(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
    }

    protected static void m_06201892(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema)));
    }

    protected static void m_75319910(Schema schema, Map<String, Supplier<TypeTemplate>> map, String string) {
        schema.register(map, string, () -> DSL.optionalFields("Items", DSL.list(TypeReferences.ITEM_STACK.in(schema))));
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = Maps.newHashMap();
        schema.register(map, "Item", string -> DSL.optionalFields("Item", TypeReferences.ITEM_STACK.in(schema)));
        schema.registerSimple(map, "XPOrb");
        m_07019298(schema, map, "ThrownEgg");
        schema.registerSimple(map, "LeashKnot");
        schema.registerSimple(map, "Painting");
        schema.register(map, "Arrow", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
        schema.register(map, "TippedArrow", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
        schema.register(map, "SpectralArrow", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema)));
        m_07019298(schema, map, "Snowball");
        m_07019298(schema, map, "Fireball");
        m_07019298(schema, map, "SmallFireball");
        m_07019298(schema, map, "ThrownEnderpearl");
        schema.registerSimple(map, "EyeOfEnderSignal");
        schema.register(
            map, "ThrownPotion", string -> DSL.optionalFields("inTile", TypeReferences.BLOCK_NAME.in(schema), "Potion", TypeReferences.ITEM_STACK.in(schema))
        );
        m_07019298(schema, map, "ThrownExpBottle");
        schema.register(map, "ItemFrame", string -> DSL.optionalFields("Item", TypeReferences.ITEM_STACK.in(schema)));
        m_07019298(schema, map, "WitherSkull");
        schema.registerSimple(map, "PrimedTnt");
        schema.register(
            map,
            "FallingSand",
            string -> DSL.optionalFields("Block", TypeReferences.BLOCK_NAME.in(schema), "TileEntityData", TypeReferences.BLOCK_ENTITY.in(schema))
        );
        schema.register(map, "FireworksRocketEntity", string -> DSL.optionalFields("FireworksItem", TypeReferences.ITEM_STACK.in(schema)));
        schema.registerSimple(map, "Boat");
        schema.register(
            map,
            "Minecart",
            () -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        m_06201892(schema, map, "MinecartRideable");
        schema.register(
            map,
            "MinecartChest",
            string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        m_06201892(schema, map, "MinecartFurnace");
        m_06201892(schema, map, "MinecartTNT");
        schema.register(
            map, "MinecartSpawner", () -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), TypeReferences.UNTAGGED_SPAWNER.in(schema))
        );
        schema.register(
            map,
            "MinecartHopper",
            string -> DSL.optionalFields("DisplayTile", TypeReferences.BLOCK_NAME.in(schema), "Items", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        m_06201892(schema, map, "MinecartCommandBlock");
        m_01251381(schema, map, "ArmorStand");
        m_01251381(schema, map, "Creeper");
        m_01251381(schema, map, "Skeleton");
        m_01251381(schema, map, "Spider");
        m_01251381(schema, map, "Giant");
        m_01251381(schema, map, "Zombie");
        m_01251381(schema, map, "Slime");
        m_01251381(schema, map, "Ghast");
        m_01251381(schema, map, "PigZombie");
        schema.register(map, "Enderman", string -> DSL.optionalFields("carried", TypeReferences.BLOCK_NAME.in(schema), m_55265689(schema)));
        m_01251381(schema, map, "CaveSpider");
        m_01251381(schema, map, "Silverfish");
        m_01251381(schema, map, "Blaze");
        m_01251381(schema, map, "LavaSlime");
        m_01251381(schema, map, "EnderDragon");
        m_01251381(schema, map, "WitherBoss");
        m_01251381(schema, map, "Bat");
        m_01251381(schema, map, "Witch");
        m_01251381(schema, map, "Endermite");
        m_01251381(schema, map, "Guardian");
        m_01251381(schema, map, "Pig");
        m_01251381(schema, map, "Sheep");
        m_01251381(schema, map, "Cow");
        m_01251381(schema, map, "Chicken");
        m_01251381(schema, map, "Squid");
        m_01251381(schema, map, "Wolf");
        m_01251381(schema, map, "MushroomCow");
        m_01251381(schema, map, "SnowMan");
        m_01251381(schema, map, "Ozelot");
        m_01251381(schema, map, "VillagerGolem");
        schema.register(
            map,
            "EntityHorse",
            string -> DSL.optionalFields(
                "Items",
                DSL.list(TypeReferences.ITEM_STACK.in(schema)),
                "ArmorItem",
                TypeReferences.ITEM_STACK.in(schema),
                "SaddleItem",
                TypeReferences.ITEM_STACK.in(schema),
                m_55265689(schema)
            )
        );
        m_01251381(schema, map, "Rabbit");
        schema.register(
            map,
            "Villager",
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
                m_55265689(schema)
            )
        );
        schema.registerSimple(map, "EnderCrystal");
        schema.registerSimple(map, "AreaEffectCloud");
        schema.registerSimple(map, "ShulkerBullet");
        m_01251381(schema, map, "Shulker");
        return map;
    }

    @Override
    public Map<String, Supplier<TypeTemplate>> registerBlockEntities(Schema schema) {
        Map<String, Supplier<TypeTemplate>> map = Maps.newHashMap();
        m_75319910(schema, map, "Furnace");
        m_75319910(schema, map, "Chest");
        schema.registerSimple(map, "EnderChest");
        schema.register(map, "RecordPlayer", string -> DSL.optionalFields("RecordItem", TypeReferences.ITEM_STACK.in(schema)));
        m_75319910(schema, map, "Trap");
        m_75319910(schema, map, "Dropper");
        schema.registerSimple(map, "Sign");
        schema.register(map, "MobSpawner", string -> TypeReferences.UNTAGGED_SPAWNER.in(schema));
        schema.registerSimple(map, "Music");
        schema.registerSimple(map, "Piston");
        m_75319910(schema, map, "Cauldron");
        schema.registerSimple(map, "EnchantTable");
        schema.registerSimple(map, "Airportal");
        schema.registerSimple(map, "Control");
        schema.registerSimple(map, "Beacon");
        schema.registerSimple(map, "Skull");
        schema.registerSimple(map, "DLDetector");
        m_75319910(schema, map, "Hopper");
        schema.registerSimple(map, "Comparator");
        schema.register(map, "FlowerPot", string -> DSL.optionalFields("Item", DSL.or(DSL.constType(DSL.intType()), TypeReferences.ITEM_NAME.in(schema))));
        schema.registerSimple(map, "Banner");
        schema.registerSimple(map, "Structure");
        schema.registerSimple(map, "EndGateway");
        return map;
    }

    @Override
    public void registerTypes(Schema schema, Map<String, Supplier<TypeTemplate>> map, Map<String, Supplier<TypeTemplate>> map2) {
        schema.registerType(false, TypeReferences.LEVEL, DSL::remainder);
        schema.registerType(
            false,
            TypeReferences.PLAYER,
            () -> DSL.optionalFields("Inventory", DSL.list(TypeReferences.ITEM_STACK.in(schema)), "EnderItems", DSL.list(TypeReferences.ITEM_STACK.in(schema)))
        );
        schema.registerType(
            false,
            TypeReferences.CHUNK,
            () -> DSL.fields(
                "Level",
                DSL.optionalFields(
                    "Entities",
                    DSL.list(TypeReferences.ENTITY_TREE.in(schema)),
                    "TileEntities",
                    DSL.list(TypeReferences.BLOCK_ENTITY.in(schema)),
                    "TileTicks",
                    DSL.list(DSL.fields("i", TypeReferences.BLOCK_NAME.in(schema)))
                )
            )
        );
        schema.registerType(true, TypeReferences.BLOCK_ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.string(), map2));
        schema.registerType(
            true, TypeReferences.ENTITY_TREE, () -> DSL.optionalFields("Riding", TypeReferences.ENTITY_TREE.in(schema), TypeReferences.ENTITY.in(schema))
        );
        schema.registerType(false, TypeReferences.ENTITY_NAME, () -> DSL.constType(DSL.namespacedString()));
        schema.registerType(true, TypeReferences.ENTITY, () -> DSL.taggedChoiceLazy("id", DSL.string(), map));
        schema.registerType(
            true,
            TypeReferences.ITEM_STACK,
            () -> DSL.hook(
                DSL.optionalFields(
                    "id",
                    DSL.or(DSL.constType(DSL.intType()), TypeReferences.ITEM_NAME.in(schema)),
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
                f_80846155,
                HookFunction.IDENTITY
            )
        );
        schema.registerType(false, TypeReferences.OPTIONS, DSL::remainder);
        schema.registerType(false, TypeReferences.BLOCK_NAME, () -> DSL.or(DSL.constType(DSL.intType()), DSL.constType(DSL.namespacedString())));
        schema.registerType(false, TypeReferences.ITEM_NAME, () -> DSL.constType(DSL.namespacedString()));
        schema.registerType(false, TypeReferences.STATS, DSL::remainder);
        schema.registerType(
            false,
            TypeReferences.SAVED_DATA,
            () -> DSL.optionalFields(
                "data",
                DSL.optionalFields(
                    "Features",
                    DSL.compoundList(TypeReferences.STRUCTURE_FEATURE.in(schema)),
                    "Objectives",
                    DSL.list(TypeReferences.OBJECTIVE.in(schema)),
                    "Teams",
                    DSL.list(TypeReferences.TEAM.in(schema))
                )
            )
        );
        schema.registerType(false, TypeReferences.STRUCTURE_FEATURE, DSL::remainder);
        schema.registerType(false, TypeReferences.OBJECTIVE, DSL::remainder);
        schema.registerType(false, TypeReferences.TEAM, DSL::remainder);
        schema.registerType(true, TypeReferences.UNTAGGED_SPAWNER, DSL::remainder);
        schema.registerType(false, TypeReferences.f_41458580, DSL::remainder);
    }

    protected static <T> T m_47229947(Dynamic<T> dynamic, Map<String, String> map, String string) {
        return dynamic.update(
                "tag",
                dynamic2 -> dynamic2.update("BlockEntityTag", dynamic2x -> {
                        String stringxx = dynamic.get("id").asString("");
                        String string2 = map.get(NamespacedSchema.ensureNamespaced(stringxx));
                        if (string2 == null) {
                            f_70227988.warn("Unable to resolve BlockEntity for ItemStack: {}", stringxx);
                            return dynamic2x;
                        } else {
                            return dynamic2x.set("id", dynamic.createString(string2));
                        }
                    })
                    .update(
                        "EntityTag",
                        dynamic2x -> {
                            String string2 = dynamic.get("id").asString("");
                            return Objects.equals(NamespacedSchema.ensureNamespaced(string2), "minecraft:armor_stand")
                                ? dynamic2x.set("id", dynamic.createString(string))
                                : dynamic2x;
                        }
                    )
            )
            .getValue();
    }
}

