package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_69176614 extends C_16776919 {
    private static final Logger f_70227988 = LogManager.getLogger();
    private static final Map<String, String> f_52453077 = Maps.newHashMap();
    protected static final Function<NbtElement, NbtElement> f_80846155 = nbtElement -> m_47229947(nbtElement, f_52453077, "ArmorStand");

    public C_69176614(int i, C_16776919 c_16776919) {
        super(i, c_16776919);
    }

    protected static C_00455740 m_55265689(C_16776919 c_16776919) {
        return C_17592268.m_52596825("Equipment", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)));
    }

    protected static void m_01251381(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> m_55265689(c_16776919));
    }

    protected static void m_07019298(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
    }

    protected static void m_06201892(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919)));
    }

    protected static void m_75319910(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, String string) {
        c_16776919.m_49239632(map, string, () -> C_17592268.m_52596825("Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))));
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_96755247(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        c_16776919.m_22822763(map, "Item", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_79700567(map, "XPOrb");
        m_07019298(c_16776919, map, "ThrownEgg");
        c_16776919.m_79700567(map, "LeashKnot");
        c_16776919.m_79700567(map, "Painting");
        c_16776919.m_22822763(map, "Arrow", string -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "TippedArrow", string -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        c_16776919.m_22822763(map, "SpectralArrow", string -> C_17592268.m_52596825("inTile", C_17592268.f_92231324.m_97104800(c_16776919)));
        m_07019298(c_16776919, map, "Snowball");
        m_07019298(c_16776919, map, "Fireball");
        m_07019298(c_16776919, map, "SmallFireball");
        m_07019298(c_16776919, map, "ThrownEnderpearl");
        c_16776919.m_79700567(map, "EyeOfEnderSignal");
        c_16776919.m_22822763(
            map,
            "ThrownPotion",
            string -> C_17592268.m_60011126("inTile", C_17592268.f_92231324.m_97104800(c_16776919), "Potion", C_17592268.f_31537164.m_97104800(c_16776919))
        );
        m_07019298(c_16776919, map, "ThrownExpBottle");
        c_16776919.m_22822763(map, "ItemFrame", string -> C_17592268.m_52596825("Item", C_17592268.f_31537164.m_97104800(c_16776919)));
        m_07019298(c_16776919, map, "WitherSkull");
        c_16776919.m_79700567(map, "PrimedTnt");
        c_16776919.m_22822763(
            map,
            "FallingSand",
            string -> C_17592268.m_60011126(
                "Block", C_17592268.f_92231324.m_97104800(c_16776919), "TileEntityData", C_17592268.f_52617100.m_97104800(c_16776919)
            )
        );
        c_16776919.m_22822763(map, "FireworksRocketEntity", string -> C_17592268.m_52596825("FireworksItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        c_16776919.m_79700567(map, "Boat");
        c_16776919.m_49239632(
            map,
            "Minecart",
            () -> C_17592268.m_60011126(
                "DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        m_06201892(c_16776919, map, "MinecartRideable");
        c_16776919.m_22822763(
            map,
            "MinecartChest",
            string -> C_17592268.m_60011126(
                "DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        m_06201892(c_16776919, map, "MinecartFurnace");
        m_06201892(c_16776919, map, "MinecartTNT");
        c_16776919.m_49239632(
            map,
            "MinecartSpawner",
            () -> C_17592268.m_63771250("DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), C_17592268.f_72103131.m_97104800(c_16776919))
        );
        c_16776919.m_22822763(
            map,
            "MinecartHopper",
            string -> C_17592268.m_60011126(
                "DisplayTile", C_17592268.f_92231324.m_97104800(c_16776919), "Items", C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        m_06201892(c_16776919, map, "MinecartCommandBlock");
        m_01251381(c_16776919, map, "ArmorStand");
        m_01251381(c_16776919, map, "Creeper");
        m_01251381(c_16776919, map, "Skeleton");
        m_01251381(c_16776919, map, "Spider");
        m_01251381(c_16776919, map, "Giant");
        m_01251381(c_16776919, map, "Zombie");
        m_01251381(c_16776919, map, "Slime");
        m_01251381(c_16776919, map, "Ghast");
        m_01251381(c_16776919, map, "PigZombie");
        c_16776919.m_22822763(map, "Enderman", string -> C_17592268.m_63771250("carried", C_17592268.f_92231324.m_97104800(c_16776919), m_55265689(c_16776919)));
        m_01251381(c_16776919, map, "CaveSpider");
        m_01251381(c_16776919, map, "Silverfish");
        m_01251381(c_16776919, map, "Blaze");
        m_01251381(c_16776919, map, "LavaSlime");
        m_01251381(c_16776919, map, "EnderDragon");
        m_01251381(c_16776919, map, "WitherBoss");
        m_01251381(c_16776919, map, "Bat");
        m_01251381(c_16776919, map, "Witch");
        m_01251381(c_16776919, map, "Endermite");
        m_01251381(c_16776919, map, "Guardian");
        m_01251381(c_16776919, map, "Pig");
        m_01251381(c_16776919, map, "Sheep");
        m_01251381(c_16776919, map, "Cow");
        m_01251381(c_16776919, map, "Chicken");
        m_01251381(c_16776919, map, "Squid");
        m_01251381(c_16776919, map, "Wolf");
        m_01251381(c_16776919, map, "MushroomCow");
        m_01251381(c_16776919, map, "SnowMan");
        m_01251381(c_16776919, map, "Ozelot");
        m_01251381(c_16776919, map, "VillagerGolem");
        c_16776919.m_22822763(
            map,
            "EntityHorse",
            string -> C_17592268.m_37543283(
                "Items",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "ArmorItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                "SaddleItem",
                C_17592268.f_31537164.m_97104800(c_16776919),
                m_55265689(c_16776919)
            )
        );
        m_01251381(c_16776919, map, "Rabbit");
        c_16776919.m_22822763(
            map,
            "Villager",
            string -> C_17592268.m_93164983(
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "Offers",
                C_17592268.m_52596825(
                    "Recipes",
                    C_17592268.m_99867739(
                        C_17592268.m_43979844(
                            "buy",
                            C_17592268.f_31537164.m_97104800(c_16776919),
                            "buyB",
                            C_17592268.f_31537164.m_97104800(c_16776919),
                            "sell",
                            C_17592268.f_31537164.m_97104800(c_16776919)
                        )
                    )
                ),
                m_55265689(c_16776919)
            )
        );
        c_16776919.m_79700567(map, "EnderCrystal");
        c_16776919.m_79700567(map, "AreaEffectCloud");
        c_16776919.m_79700567(map, "ShulkerBullet");
        m_01251381(c_16776919, map, "Shulker");
        return map;
    }

    @Override
    protected Map<String, Supplier<C_00455740>> m_41376092(C_16776919 c_16776919) {
        Map<String, Supplier<C_00455740>> map = Maps.newHashMap();
        m_75319910(c_16776919, map, "Furnace");
        m_75319910(c_16776919, map, "Chest");
        c_16776919.m_79700567(map, "EnderChest");
        c_16776919.m_22822763(map, "RecordPlayer", string -> C_17592268.m_52596825("RecordItem", C_17592268.f_31537164.m_97104800(c_16776919)));
        m_75319910(c_16776919, map, "Trap");
        m_75319910(c_16776919, map, "Dropper");
        c_16776919.m_79700567(map, "Sign");
        c_16776919.m_22822763(map, "MobSpawner", string -> C_17592268.f_72103131.m_97104800(c_16776919));
        c_16776919.m_79700567(map, "Music");
        c_16776919.m_79700567(map, "Piston");
        m_75319910(c_16776919, map, "Cauldron");
        c_16776919.m_79700567(map, "EnchantTable");
        c_16776919.m_79700567(map, "Airportal");
        c_16776919.m_79700567(map, "Control");
        c_16776919.m_79700567(map, "Beacon");
        c_16776919.m_79700567(map, "Skull");
        c_16776919.m_79700567(map, "DLDetector");
        m_75319910(c_16776919, map, "Hopper");
        c_16776919.m_79700567(map, "Comparator");
        c_16776919.m_22822763(
            map,
            "FlowerPot",
            string -> C_17592268.m_52596825(
                "Item", C_17592268.m_88431945(C_17592268.m_55339833(C_17592268.m_79412863()), C_17592268.f_88183208.m_97104800(c_16776919))
            )
        );
        c_16776919.m_79700567(map, "Banner");
        c_16776919.m_79700567(map, "Structure");
        c_16776919.m_79700567(map, "EndGateway");
        return map;
    }

    @Override
    public void m_08817192(C_16776919 c_16776919, Map<String, Supplier<C_00455740>> map, Map<String, Supplier<C_00455740>> map2) {
        c_16776919.m_36778807(false, C_17592268.f_47653574, () -> C_17592268.m_52596825("Player", C_17592268.f_67382933.m_97104800(c_16776919)));
        c_16776919.m_36778807(
            false,
            C_17592268.f_67382933,
            () -> C_17592268.m_60011126(
                "Inventory",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919)),
                "EnderItems",
                C_17592268.m_99867739(C_17592268.f_31537164.m_97104800(c_16776919))
            )
        );
        c_16776919.m_36778807(
            false,
            C_17592268.f_90491188,
            () -> C_17592268.m_95104174(
                "Level",
                C_17592268.m_43979844(
                    "Entities",
                    C_17592268.m_99867739(C_17592268.f_56349174.m_97104800(c_16776919)),
                    "TileEntities",
                    C_17592268.m_99867739(C_17592268.f_52617100.m_97104800(c_16776919)),
                    "TileTicks",
                    C_17592268.m_99867739(C_17592268.m_95104174("i", C_17592268.f_92231324.m_97104800(c_16776919)))
                )
            )
        );
        c_16776919.m_36778807(true, C_17592268.f_52617100, () -> C_17592268.m_07507935("id", C_17592268.m_63249335(), map2));
        c_16776919.m_36778807(
            true,
            C_17592268.f_56349174,
            () -> C_17592268.m_63771250("Riding", C_17592268.f_56349174.m_97104800(c_16776919), C_17592268.f_06849254.m_97104800(c_16776919))
        );
        c_16776919.m_36778807(true, C_17592268.f_06849254, () -> C_17592268.m_07507935("id", C_17592268.m_63249335(), map));
        c_16776919.m_36778807(
            true,
            C_17592268.f_31537164,
            () -> C_17592268.m_85802030(
                C_17592268.m_60011126(
                    "id",
                    C_17592268.m_88431945(C_17592268.m_55339833(C_17592268.m_79412863()), C_17592268.f_88183208.m_97104800(c_16776919)),
                    "tag",
                    C_17592268.m_01880754(
                        "EntityTag",
                        C_17592268.f_56349174.m_97104800(c_16776919),
                        "BlockEntityTag",
                        C_17592268.f_52617100.m_97104800(c_16776919),
                        "CanDestroy",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919)),
                        "CanPlaceOn",
                        C_17592268.m_99867739(C_17592268.f_92231324.m_97104800(c_16776919))
                    )
                ),
                f_80846155,
                Function.identity()
            )
        );
        c_16776919.m_36778807(false, C_17592268.f_45007476, C_17592268::m_49224253);
        c_16776919.m_36778807(
            false,
            C_17592268.f_92231324,
            () -> C_17592268.m_88431945(C_17592268.m_55339833(C_17592268.m_79412863()), C_17592268.m_55339833(C_17592268.m_73240577()))
        );
        c_16776919.m_36778807(false, C_17592268.f_88183208, () -> C_17592268.m_55339833(C_17592268.m_73240577()));
        c_16776919.m_36778807(false, C_17592268.f_35772802, C_17592268::m_49224253);
        c_16776919.m_36778807(
            false,
            C_17592268.f_73426393,
            () -> C_17592268.m_52596825("data", C_17592268.m_52596825("Features", C_17592268.m_46942576(C_17592268.f_68183984.m_97104800(c_16776919))))
        );
        c_16776919.m_36778807(false, C_17592268.f_68183984, C_17592268::m_49224253);
        c_16776919.m_36778807(true, C_17592268.f_72103131, C_17592268::m_49224253);
    }

    protected static NbtElement m_47229947(NbtElement nbtElement, Map<String, String> map, String string) {
        if (nbtElement instanceof NbtCompound) {
            NbtCompound nbtCompound = (NbtCompound)nbtElement;
            if (!nbtCompound.contains("tag", 10)) {
                return nbtCompound;
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("BlockEntityTag", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("BlockEntityTag");
                String string2 = nbtCompound.getString("id");
                String string3 = map.get(m_37335615(string2));
                if (string3 == null) {
                    f_70227988.warn("Unable to resolve BlockEntity for ItemStack: {}", string2);
                } else {
                    nbtCompound3.putString("id", string3);
                }
            }

            if (nbtCompound2.contains("EntityTag", 10)) {
                NbtCompound nbtCompound4 = nbtCompound2.getCompound("EntityTag");
                String string4 = nbtCompound.getString("id");
                if (Objects.equals(m_37335615(string4), "minecraft:armor_stand")) {
                    nbtCompound4.putString("id", string);
                }
            }

            return nbtCompound;
        } else {
            return nbtElement;
        }
    }

    static {
        Map<String, String> map = f_52453077;
        map.put("minecraft:furnace", "Furnace");
        map.put("minecraft:lit_furnace", "Furnace");
        map.put("minecraft:chest", "Chest");
        map.put("minecraft:trapped_chest", "Chest");
        map.put("minecraft:ender_chest", "EnderChest");
        map.put("minecraft:jukebox", "RecordPlayer");
        map.put("minecraft:dispenser", "Trap");
        map.put("minecraft:dropper", "Dropper");
        map.put("minecraft:sign", "Sign");
        map.put("minecraft:mob_spawner", "MobSpawner");
        map.put("minecraft:noteblock", "Music");
        map.put("minecraft:brewing_stand", "Cauldron");
        map.put("minecraft:enhanting_table", "EnchantTable");
        map.put("minecraft:command_block", "CommandBlock");
        map.put("minecraft:beacon", "Beacon");
        map.put("minecraft:skull", "Skull");
        map.put("minecraft:daylight_detector", "DLDetector");
        map.put("minecraft:hopper", "Hopper");
        map.put("minecraft:banner", "Banner");
        map.put("minecraft:flower_pot", "FlowerPot");
        map.put("minecraft:repeating_command_block", "CommandBlock");
        map.put("minecraft:chain_command_block", "CommandBlock");
        map.put("minecraft:standing_sign", "Sign");
        map.put("minecraft:wall_sign", "Sign");
        map.put("minecraft:piston_head", "Piston");
        map.put("minecraft:daylight_detector_inverted", "DLDetector");
        map.put("minecraft:unpowered_comparator", "Comparator");
        map.put("minecraft:powered_comparator", "Comparator");
        map.put("minecraft:wall_banner", "Banner");
        map.put("minecraft:standing_banner", "Banner");
        map.put("minecraft:structure_block", "Structure");
        map.put("minecraft:end_portal", "Airportal");
        map.put("minecraft:end_gateway", "EndGateway");
        map.put("minecraft:shield", "Banner");
    }
}

