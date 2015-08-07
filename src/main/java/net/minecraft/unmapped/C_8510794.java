package net.minecraft.unmapped;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.List;
import java.util.Map;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.datafix.DataFix;
import net.minecraft.util.datafix.TypeReference;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_8510794 {
    private static final Logger f_7125336 = LogManager.getLogger();
    private static final Map<String, String> f_4141843 = Maps.newHashMap();
    private static final List<C_5940281> f_6643192 = Lists.newArrayList();
    private static final List<TypeReference> f_9886370 = Lists.newArrayList();
    private static final List f_6234130 = Lists.newArrayList();
    private static final List f_2442230 = Lists.newArrayList();
    private static final List f_6041943 = Lists.newArrayList();
    private static final List<C_3425393> f_7314827 = Lists.newArrayList();

    private static <T extends DataFix> void m_1150329(List<T> list, T dataFix) {
        int i = dataFix.getVersion();
        if (i > 104) {
            f_7125336.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", i, 104);
        } else {
            if (!list.isEmpty() && Utils.<T>getLast(list).getVersion() > i) {
                for (int j = 0; j < list.size(); j++) {
                    if (list.get(j).getVersion() > i) {
                        list.add(j, dataFix);
                        break;
                    }
                }
            } else {
                list.add(dataFix);
            }
        }
    }

    private static <T extends DataFix> NbtCompound m_8077423(List<T> list, int i, NbtCompound nbtCompound) {
        for (int j = 0; j < list.size(); j++) {
            T dataFix = (T)list.get(j);
            if (dataFix.getVersion() > i) {
                nbtCompound = dataFix.run(nbtCompound);
            }
        }

        return nbtCompound;
    }

    public static void m_5234641(C_5940281 c_5940281) {
        m_1150329(f_6643192, c_5940281);
    }

    public static void m_6555100(TypeReference typeReference) {
        m_1150329(f_9886370, typeReference);
    }

    public static void m_8798277(C_3425393 c_3425393) {
        m_1150329(f_7314827, c_3425393);
    }

    public static NbtCompound m_5789986(NbtCompound nbtCompound) {
        int i = m_6771575(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_4487215(nbtCompound, i);
    }

    public static NbtCompound m_6642415(NbtCompound nbtCompound) {
        int i = m_6771575(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_4285779(nbtCompound, i);
    }

    public static NbtCompound m_4486480(NbtCompound nbtCompound) {
        int i = m_6771575(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_4559804(nbtCompound, i);
    }

    private static int m_6771575(NbtCompound nbtCompound, String string) {
        return nbtCompound.contains(string, 99) ? nbtCompound.getInt(string) : -1;
    }

    private static NbtCompound m_4487215(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_2442230, i, nbtCompound);
        if (nbtCompound.contains("Player", 10)) {
            nbtCompound.put("Player", m_6642415(nbtCompound.getCompound("Player")));
        }

        return nbtCompound;
    }

    public static NbtCompound m_4285779(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_6041943, i, nbtCompound);
        m_3538663(nbtCompound, i, "Inventory");
        m_3538663(nbtCompound, i, "EnderItems");
        return nbtCompound;
    }

    public static NbtCompound m_4559804(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_6234130, i, nbtCompound);
        if (nbtCompound.contains("Level", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            if (nbtCompound2.contains("Entities", 9)) {
                NbtList nbtList = nbtCompound2.getList("Entities", 10);

                for (int j = 0; j < nbtList.size(); j++) {
                    nbtList.setElement(j, m_1784125((NbtCompound)nbtList.getElement(j), i));
                }
            }

            if (nbtCompound2.contains("TileEntities", 9)) {
                NbtList nbtList2 = nbtCompound2.getList("TileEntities", 10);

                for (int k = 0; k < nbtList2.size(); k++) {
                    nbtList2.setElement(k, m_2840948((NbtCompound)nbtList2.getElement(k), i));
                }
            }
        }

        return nbtCompound;
    }

    private static NbtCompound m_1784125(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_6643192, i, nbtCompound);
        if (nbtCompound.contains("id", 8)) {
            String string = nbtCompound.getString("id");
            if ("Item".equals(string)) {
                m_0336605(nbtCompound, i, "Item");
            } else if ("ThrownPotion".equals(string)) {
                m_0336605(nbtCompound, i, "Potion");
            } else if ("ItemFrame".equals(string)) {
                m_0336605(nbtCompound, i, "Item");
            } else if ("FireworksRocketEntity".equals(string)) {
                m_0336605(nbtCompound, i, "FireworksItem");
            } else if ("TippedArrow".equals(string)) {
                m_0336605(nbtCompound, i, "Item");
            } else if ("MinecartChest".equals(string)) {
                m_3538663(nbtCompound, i, "Items");
            } else if ("MinecartHopper".equals(string)) {
                m_3538663(nbtCompound, i, "Items");
            } else if ("Enderman".equals(string)) {
                m_3538663(nbtCompound, i, "ArmorItems");
                m_3538663(nbtCompound, i, "HandItems");
            } else if ("ArmorStand".equals(string)
                || "Bat".equals(string)
                || "Blaze".equals(string)
                || "CaveSpider".equals(string)
                || "Chicken".equals(string)
                || "Cow".equals(string)
                || "Creeper".equals(string)
                || "EnderDragon".equals(string)
                || "Endermite".equals(string)
                || "Ghast".equals(string)
                || "Giant".equals(string)
                || "Guardian".equals(string)
                || "LavaSlime".equals(string)
                || "Mob".equals(string)
                || "Monster".equals(string)
                || "MushroomCow".equals(string)
                || "Ozelot".equals(string)
                || "Pig".equals(string)
                || "PigZombie".equals(string)
                || "Rabbit".equals(string)
                || "Sheep".equals(string)
                || "Shulker".equals(string)
                || "Silverfish".equals(string)
                || "Skeleton".equals(string)
                || "Slime".equals(string)
                || "SnowMan".equals(string)
                || "Spider".equals(string)
                || "Squid".equals(string)
                || "VillagerGolem".equals(string)
                || "Witch".equals(string)
                || "WitherBoss".equals(string)
                || "Wolf".equals(string)
                || "Zombie".equals(string)) {
                m_3538663(nbtCompound, i, "ArmorItems");
                m_3538663(nbtCompound, i, "HandItems");
            } else if ("EntityHorse".equals(string)) {
                m_3538663(nbtCompound, i, "ArmorItems");
                m_3538663(nbtCompound, i, "HandItems");
                m_3538663(nbtCompound, i, "Items");
                m_0336605(nbtCompound, i, "ArmorItem");
                m_0336605(nbtCompound, i, "SaddleItem");
            } else if ("Villager".equals(string)) {
                m_3538663(nbtCompound, i, "ArmorItems");
                m_3538663(nbtCompound, i, "HandItems");
                m_3538663(nbtCompound, i, "Inventory");
                if (nbtCompound.contains("Offers", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Offers");
                    if (nbtCompound2.contains("Recipes", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Recipes", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            NbtCompound nbtCompound3 = nbtList.getCompound(j);
                            m_0336605(nbtCompound3, i, "buy");
                            m_0336605(nbtCompound3, i, "buyB");
                            m_0336605(nbtCompound3, i, "sell");
                            nbtList.setElement(j, nbtCompound3);
                        }
                    }
                }
            } else if ("MinecartSpawner".equals(string)) {
                nbtCompound.putString("id", "MobSpawner");
                m_2840948(nbtCompound, i);
                nbtCompound.putString("id", "MinecartSpawner");
            } else if ("MinecartCommandBlock".equals(string)) {
                nbtCompound.putString("id", "Control");
                m_2840948(nbtCompound, i);
                nbtCompound.putString("id", "MinecartCommandBlock");
            }
        }

        return nbtCompound;
    }

    private static NbtCompound m_2840948(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_9886370, i, nbtCompound);
        if (nbtCompound.contains("id", 8)) {
            String string = nbtCompound.getString("id");
            if ("Furnace".equals(string)
                || "Chest".equals(string)
                || "Trap".equals(string)
                || "Dropper".equals(string)
                || "Cauldron".equals(string)
                || "Hopper".equals(string)) {
                m_3538663(nbtCompound, i, "Items");
            } else if ("RecordPlayer".equals(string)) {
                m_0336605(nbtCompound, i, "RecordItem");
            } else if ("MobSpawner".equals(string)) {
                if (nbtCompound.contains("SpawnPotentials", 9)) {
                    NbtList nbtList = nbtCompound.getList("SpawnPotentials", 10);

                    for (int j = 0; j < nbtList.size(); j++) {
                        NbtCompound nbtCompound2 = nbtList.getCompound(j);
                        if (nbtCompound2.contains("Properties", 10) && nbtCompound2.contains("Type", 8)) {
                            NbtCompound nbtCompound3 = nbtCompound2.getCompound("Properties");
                            String string2 = nbtCompound2.getString("Type");
                            nbtCompound3.putString("id", string2);
                            m_1784125(nbtCompound3, i);
                            String string3 = nbtCompound3.getString("id");
                            if (!string2.equals(string3)) {
                                nbtCompound2.putString("Type", string3);
                            }

                            nbtCompound3.remove("id");
                        }
                    }
                }

                NbtCompound nbtCompound4 = nbtCompound.getCompound("SpawnData");
                if (nbtCompound.contains("EntityId", 8)) {
                    String string4 = nbtCompound.getString("EntityId");
                    nbtCompound4.putString("id", string4);
                    m_1784125(nbtCompound4, i);
                    String string5 = nbtCompound4.getString("id");
                    if (!string4.equals(string5)) {
                        nbtCompound4.putString("EntityId", string5);
                    }

                    nbtCompound4.remove("id");
                }

                if (nbtCompound.contains("SpawnData", 10)) {
                    nbtCompound.put("SpawnData", nbtCompound4);
                }
            }
        }

        return nbtCompound;
    }

    private static void m_0336605(NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 10)) {
            nbtCompound.put(string, m_4841970(nbtCompound.getCompound(string), i));
        }
    }

    private static void m_3538663(NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 9)) {
            NbtList nbtList = nbtCompound.getList(string, 10);

            for (int j = 0; j < nbtList.size(); j++) {
                nbtList.setElement(j, m_4841970(nbtList.getCompound(j), i));
            }
        }
    }

    private static NbtCompound m_4841970(NbtCompound nbtCompound, int i) {
        nbtCompound = m_8077423(f_7314827, i, nbtCompound);
        if (nbtCompound.contains("BlockEntityTag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockEntityTag");
            boolean bl = nbtCompound2.contains("id", 8);
            if (!bl) {
                String string = nbtCompound.getString("id");
                String string2 = m_5928800(string);
                if (string2 == null) {
                    f_7125336.warn("Unable to resolve BlockEntity for ItemInstance: {}", new Object[]{string});
                } else {
                    nbtCompound2.putString("id", string2);
                }
            }

            m_2840948(nbtCompound2, i);
            if (!bl) {
                nbtCompound2.remove("id");
            }
        }

        return nbtCompound;
    }

    private static String m_5928800(String string) {
        return f_4141843.get(new Identifier(string).toString());
    }

    static {
        Map<String, String> map = f_4141843;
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
        map.put("minecraft:command_block", "Control");
        map.put("minecraft:beacon", "Beacon");
        map.put("minecraft:skull", "Skull");
        map.put("minecraft:daylight_detector", "DLDetector");
        map.put("minecraft:hopper", "Hopper");
        map.put("minecraft:banner", "Banner");
        map.put("minecraft:flower_pot", "FlowerPot");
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
    }
}

