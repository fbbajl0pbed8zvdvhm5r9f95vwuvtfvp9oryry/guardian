package net.minecraft.unmapped;

import com.google.common.collect.Maps;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_1585647 extends C_2367458 {
    private static final Logger f_3108957 = LogManager.getLogger();
    private static final Map<String, String> f_2556913 = Utils.make(Maps.newHashMap(), hashMap -> {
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
    protected static final Function<NbtElement, NbtElement> f_3205031 = nbtElement -> m_3020681(nbtElement, f_2556913, "ArmorStand");

    public C_1585647(int i, C_2367458 c_2367458) {
        super(i, c_2367458);
    }

    protected static C_4932706 m_6802434(C_2367458 c_2367458) {
        return C_3580359.m_6105835("Equipment", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)));
    }

    protected static void m_1201754(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> m_6802434(c_2367458));
    }

    protected static void m_5744710(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
    }

    protected static void m_5884191(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458)));
    }

    protected static void m_2476745(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, String string) {
        c_2367458.m_4735297(map, string, () -> C_3580359.m_6105835("Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))));
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_0961383(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        c_2367458.m_1827204(map, "Item", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_6828827(map, "XPOrb");
        m_5744710(c_2367458, map, "ThrownEgg");
        c_2367458.m_6828827(map, "LeashKnot");
        c_2367458.m_6828827(map, "Painting");
        c_2367458.m_1827204(map, "Arrow", string -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "TippedArrow", string -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        c_2367458.m_1827204(map, "SpectralArrow", string -> C_3580359.m_6105835("inTile", C_3580359.f_8006064.m_5264018(c_2367458)));
        m_5744710(c_2367458, map, "Snowball");
        m_5744710(c_2367458, map, "Fireball");
        m_5744710(c_2367458, map, "SmallFireball");
        m_5744710(c_2367458, map, "ThrownEnderpearl");
        c_2367458.m_6828827(map, "EyeOfEnderSignal");
        c_2367458.m_1827204(
            map,
            "ThrownPotion",
            string -> C_3580359.m_5084778("inTile", C_3580359.f_8006064.m_5264018(c_2367458), "Potion", C_3580359.f_3739301.m_5264018(c_2367458))
        );
        m_5744710(c_2367458, map, "ThrownExpBottle");
        c_2367458.m_1827204(map, "ItemFrame", string -> C_3580359.m_6105835("Item", C_3580359.f_3739301.m_5264018(c_2367458)));
        m_5744710(c_2367458, map, "WitherSkull");
        c_2367458.m_6828827(map, "PrimedTnt");
        c_2367458.m_1827204(
            map,
            "FallingSand",
            string -> C_3580359.m_5084778("Block", C_3580359.f_8006064.m_5264018(c_2367458), "TileEntityData", C_3580359.f_2715054.m_5264018(c_2367458))
        );
        c_2367458.m_1827204(map, "FireworksRocketEntity", string -> C_3580359.m_6105835("FireworksItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        c_2367458.m_6828827(map, "Boat");
        c_2367458.m_4735297(
            map,
            "Minecart",
            () -> C_3580359.m_5084778(
                "DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        m_5884191(c_2367458, map, "MinecartRideable");
        c_2367458.m_1827204(
            map,
            "MinecartChest",
            string -> C_3580359.m_5084778(
                "DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        m_5884191(c_2367458, map, "MinecartFurnace");
        m_5884191(c_2367458, map, "MinecartTNT");
        c_2367458.m_4735297(
            map,
            "MinecartSpawner",
            () -> C_3580359.m_6069340("DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), C_3580359.f_4822976.m_5264018(c_2367458))
        );
        c_2367458.m_1827204(
            map,
            "MinecartHopper",
            string -> C_3580359.m_5084778(
                "DisplayTile", C_3580359.f_8006064.m_5264018(c_2367458), "Items", C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        m_5884191(c_2367458, map, "MinecartCommandBlock");
        m_1201754(c_2367458, map, "ArmorStand");
        m_1201754(c_2367458, map, "Creeper");
        m_1201754(c_2367458, map, "Skeleton");
        m_1201754(c_2367458, map, "Spider");
        m_1201754(c_2367458, map, "Giant");
        m_1201754(c_2367458, map, "Zombie");
        m_1201754(c_2367458, map, "Slime");
        m_1201754(c_2367458, map, "Ghast");
        m_1201754(c_2367458, map, "PigZombie");
        c_2367458.m_1827204(map, "Enderman", string -> C_3580359.m_6069340("carried", C_3580359.f_8006064.m_5264018(c_2367458), m_6802434(c_2367458)));
        m_1201754(c_2367458, map, "CaveSpider");
        m_1201754(c_2367458, map, "Silverfish");
        m_1201754(c_2367458, map, "Blaze");
        m_1201754(c_2367458, map, "LavaSlime");
        m_1201754(c_2367458, map, "EnderDragon");
        m_1201754(c_2367458, map, "WitherBoss");
        m_1201754(c_2367458, map, "Bat");
        m_1201754(c_2367458, map, "Witch");
        m_1201754(c_2367458, map, "Endermite");
        m_1201754(c_2367458, map, "Guardian");
        m_1201754(c_2367458, map, "Pig");
        m_1201754(c_2367458, map, "Sheep");
        m_1201754(c_2367458, map, "Cow");
        m_1201754(c_2367458, map, "Chicken");
        m_1201754(c_2367458, map, "Squid");
        m_1201754(c_2367458, map, "Wolf");
        m_1201754(c_2367458, map, "MushroomCow");
        m_1201754(c_2367458, map, "SnowMan");
        m_1201754(c_2367458, map, "Ozelot");
        m_1201754(c_2367458, map, "VillagerGolem");
        c_2367458.m_1827204(
            map,
            "EntityHorse",
            string -> C_3580359.m_9948429(
                "Items",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "ArmorItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                "SaddleItem",
                C_3580359.f_3739301.m_5264018(c_2367458),
                m_6802434(c_2367458)
            )
        );
        m_1201754(c_2367458, map, "Rabbit");
        c_2367458.m_1827204(
            map,
            "Villager",
            string -> C_3580359.m_7709974(
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "Offers",
                C_3580359.m_6105835(
                    "Recipes",
                    C_3580359.m_7051433(
                        C_3580359.m_3030383(
                            "buy",
                            C_3580359.f_3739301.m_5264018(c_2367458),
                            "buyB",
                            C_3580359.f_3739301.m_5264018(c_2367458),
                            "sell",
                            C_3580359.f_3739301.m_5264018(c_2367458)
                        )
                    )
                ),
                m_6802434(c_2367458)
            )
        );
        c_2367458.m_6828827(map, "EnderCrystal");
        c_2367458.m_6828827(map, "AreaEffectCloud");
        c_2367458.m_6828827(map, "ShulkerBullet");
        m_1201754(c_2367458, map, "Shulker");
        return map;
    }

    @Override
    protected Map<String, Supplier<C_4932706>> m_2292066(C_2367458 c_2367458) {
        Map<String, Supplier<C_4932706>> map = Maps.newHashMap();
        m_2476745(c_2367458, map, "Furnace");
        m_2476745(c_2367458, map, "Chest");
        c_2367458.m_6828827(map, "EnderChest");
        c_2367458.m_1827204(map, "RecordPlayer", string -> C_3580359.m_6105835("RecordItem", C_3580359.f_3739301.m_5264018(c_2367458)));
        m_2476745(c_2367458, map, "Trap");
        m_2476745(c_2367458, map, "Dropper");
        c_2367458.m_6828827(map, "Sign");
        c_2367458.m_1827204(map, "MobSpawner", string -> C_3580359.f_4822976.m_5264018(c_2367458));
        c_2367458.m_6828827(map, "Music");
        c_2367458.m_6828827(map, "Piston");
        m_2476745(c_2367458, map, "Cauldron");
        c_2367458.m_6828827(map, "EnchantTable");
        c_2367458.m_6828827(map, "Airportal");
        c_2367458.m_6828827(map, "Control");
        c_2367458.m_6828827(map, "Beacon");
        c_2367458.m_6828827(map, "Skull");
        c_2367458.m_6828827(map, "DLDetector");
        m_2476745(c_2367458, map, "Hopper");
        c_2367458.m_6828827(map, "Comparator");
        c_2367458.m_1827204(
            map,
            "FlowerPot",
            string -> C_3580359.m_6105835("Item", C_3580359.m_8327565(C_3580359.m_7181426(C_3580359.m_2631574()), C_3580359.f_6399317.m_5264018(c_2367458)))
        );
        c_2367458.m_6828827(map, "Banner");
        c_2367458.m_6828827(map, "Structure");
        c_2367458.m_6828827(map, "EndGateway");
        return map;
    }

    @Override
    public void m_7004238(C_2367458 c_2367458, Map<String, Supplier<C_4932706>> map, Map<String, Supplier<C_4932706>> map2) {
        c_2367458.m_7997887(false, C_3580359.f_5912040, C_3580359::m_7046980);
        c_2367458.m_7997887(
            false,
            C_3580359.f_4002796,
            () -> C_3580359.m_5084778(
                "Inventory",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458)),
                "EnderItems",
                C_3580359.m_7051433(C_3580359.f_3739301.m_5264018(c_2367458))
            )
        );
        c_2367458.m_7997887(
            false,
            C_3580359.f_6861002,
            () -> C_3580359.m_3806015(
                "Level",
                C_3580359.m_3030383(
                    "Entities",
                    C_3580359.m_7051433(C_3580359.f_5351318.m_5264018(c_2367458)),
                    "TileEntities",
                    C_3580359.m_7051433(C_3580359.f_2715054.m_5264018(c_2367458)),
                    "TileTicks",
                    C_3580359.m_7051433(C_3580359.m_3806015("i", C_3580359.f_8006064.m_5264018(c_2367458)))
                )
            )
        );
        c_2367458.m_7997887(true, C_3580359.f_2715054, () -> C_3580359.m_3071852("id", C_3580359.m_5109893(), map2));
        c_2367458.m_7997887(
            true, C_3580359.f_5351318, () -> C_3580359.m_6069340("Riding", C_3580359.f_5351318.m_5264018(c_2367458), C_3580359.f_1648932.m_5264018(c_2367458))
        );
        c_2367458.m_7997887(true, C_3580359.f_1648932, () -> C_3580359.m_3071852("id", C_3580359.m_5109893(), map));
        c_2367458.m_7997887(
            true,
            C_3580359.f_3739301,
            () -> C_3580359.m_3073695(
                C_3580359.m_5084778(
                    "id",
                    C_3580359.m_8327565(C_3580359.m_7181426(C_3580359.m_2631574()), C_3580359.f_6399317.m_5264018(c_2367458)),
                    "tag",
                    C_3580359.m_1135012(
                        "EntityTag",
                        C_3580359.f_5351318.m_5264018(c_2367458),
                        "BlockEntityTag",
                        C_3580359.f_2715054.m_5264018(c_2367458),
                        "CanDestroy",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458)),
                        "CanPlaceOn",
                        C_3580359.m_7051433(C_3580359.f_8006064.m_5264018(c_2367458))
                    )
                ),
                f_3205031,
                Function.identity()
            )
        );
        c_2367458.m_7997887(false, C_3580359.f_8066837, C_3580359::m_7046980);
        c_2367458.m_7997887(
            false, C_3580359.f_8006064, () -> C_3580359.m_8327565(C_3580359.m_7181426(C_3580359.m_2631574()), C_3580359.m_7181426(C_3580359.m_0433448()))
        );
        c_2367458.m_7997887(false, C_3580359.f_6399317, () -> C_3580359.m_7181426(C_3580359.m_0433448()));
        c_2367458.m_7997887(false, C_3580359.f_1489295, C_3580359::m_7046980);
        c_2367458.m_7997887(
            false,
            C_3580359.f_7140573,
            () -> C_3580359.m_6105835("data", C_3580359.m_6105835("Features", C_3580359.m_5990017(C_3580359.f_0114598.m_5264018(c_2367458))))
        );
        c_2367458.m_7997887(false, C_3580359.f_0114598, C_3580359::m_7046980);
        c_2367458.m_7997887(true, C_3580359.f_4822976, C_3580359::m_7046980);
    }

    protected static NbtElement m_3020681(NbtElement nbtElement, Map<String, String> map, String string) {
        if (nbtElement instanceof NbtCompound) {
            NbtCompound nbtCompound = (NbtCompound)nbtElement;
            if (!nbtCompound.contains("tag", 10)) {
                return nbtCompound;
            }

            NbtCompound nbtCompound2 = nbtCompound.getCompound("tag");
            if (nbtCompound2.contains("BlockEntityTag", 10)) {
                NbtCompound nbtCompound3 = nbtCompound2.getCompound("BlockEntityTag");
                String string2 = nbtCompound.getString("id");
                String string3 = map.get(m_3583339(string2));
                if (string3 == null) {
                    f_3108957.warn("Unable to resolve BlockEntity for ItemStack: {}", string2);
                } else {
                    nbtCompound3.putString("id", string3);
                }
            }

            if (nbtCompound2.contains("EntityTag", 10)) {
                NbtCompound nbtCompound4 = nbtCompound2.getCompound("EntityTag");
                String string4 = nbtCompound.getString("id");
                if (Objects.equals(m_3583339(string4), "minecraft:armor_stand")) {
                    nbtCompound4.putString("id", string);
                }
            }

            return nbtCompound;
        } else {
            return nbtElement;
        }
    }
}

