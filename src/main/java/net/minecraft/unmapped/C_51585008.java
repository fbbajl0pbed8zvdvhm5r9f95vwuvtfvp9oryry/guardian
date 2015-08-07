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

public class C_51585008 {
    private static final Logger f_53980193 = LogManager.getLogger();
    private static final Map<String, String> f_59688662 = Maps.newHashMap();
    private static final List<C_13133052> f_08429810 = Lists.newArrayList();
    private static final List<TypeReference> f_61564418 = Lists.newArrayList();
    private static final List f_29511260 = Lists.newArrayList();
    private static final List f_60397006 = Lists.newArrayList();
    private static final List f_45186010 = Lists.newArrayList();
    private static final List<C_73872267> f_72332562 = Lists.newArrayList();

    private static <T extends DataFix> void m_72089279(List<T> list, T dataFix) {
        int i = dataFix.getVersion();
        if (i > 104) {
            f_53980193.warn("Ignored fix registered for version: {} as the DataVersion of the game is: {}", i, 104);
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

    private static <T extends DataFix> NbtCompound m_43472611(List<T> list, int i, NbtCompound nbtCompound) {
        for (int j = 0; j < list.size(); j++) {
            T dataFix = (T)list.get(j);
            if (dataFix.getVersion() > i) {
                nbtCompound = dataFix.run(nbtCompound);
            }
        }

        return nbtCompound;
    }

    public static void m_66575753(C_13133052 c_13133052) {
        m_72089279(f_08429810, c_13133052);
    }

    public static void m_72820741(TypeReference typeReference) {
        m_72089279(f_61564418, typeReference);
    }

    public static void m_25091784(C_73872267 c_73872267) {
        m_72089279(f_72332562, c_73872267);
    }

    public static NbtCompound m_09421284(NbtCompound nbtCompound) {
        int i = m_30410198(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_55555148(nbtCompound, i);
    }

    public static NbtCompound m_72673579(NbtCompound nbtCompound) {
        int i = m_30410198(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_30643685(nbtCompound, i);
    }

    public static NbtCompound m_17470977(NbtCompound nbtCompound) {
        int i = m_30410198(nbtCompound, "DataVersion");
        return i >= 104 ? nbtCompound : m_35930626(nbtCompound, i);
    }

    private static int m_30410198(NbtCompound nbtCompound, String string) {
        return nbtCompound.contains(string, 99) ? nbtCompound.getInt(string) : -1;
    }

    private static NbtCompound m_55555148(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_60397006, i, nbtCompound);
        if (nbtCompound.contains("Player", 10)) {
            nbtCompound.put("Player", m_72673579(nbtCompound.getCompound("Player")));
        }

        return nbtCompound;
    }

    public static NbtCompound m_30643685(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_45186010, i, nbtCompound);
        m_02698342(nbtCompound, i, "Inventory");
        m_02698342(nbtCompound, i, "EnderItems");
        return nbtCompound;
    }

    public static NbtCompound m_35930626(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_29511260, i, nbtCompound);
        if (nbtCompound.contains("Level", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
            if (nbtCompound2.contains("Entities", 9)) {
                NbtList nbtList = nbtCompound2.getList("Entities", 10);

                for (int j = 0; j < nbtList.size(); j++) {
                    nbtList.setElement(j, m_12733874((NbtCompound)nbtList.getElement(j), i));
                }
            }

            if (nbtCompound2.contains("TileEntities", 9)) {
                NbtList nbtList2 = nbtCompound2.getList("TileEntities", 10);

                for (int k = 0; k < nbtList2.size(); k++) {
                    nbtList2.setElement(k, m_79861856((NbtCompound)nbtList2.getElement(k), i));
                }
            }
        }

        return nbtCompound;
    }

    private static NbtCompound m_12733874(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_08429810, i, nbtCompound);
        if (nbtCompound.contains("id", 8)) {
            String string = nbtCompound.getString("id");
            if ("Item".equals(string)) {
                m_36878341(nbtCompound, i, "Item");
            } else if ("ThrownPotion".equals(string)) {
                m_36878341(nbtCompound, i, "Potion");
            } else if ("ItemFrame".equals(string)) {
                m_36878341(nbtCompound, i, "Item");
            } else if ("FireworksRocketEntity".equals(string)) {
                m_36878341(nbtCompound, i, "FireworksItem");
            } else if ("TippedArrow".equals(string)) {
                m_36878341(nbtCompound, i, "Item");
            } else if ("MinecartChest".equals(string)) {
                m_02698342(nbtCompound, i, "Items");
            } else if ("MinecartHopper".equals(string)) {
                m_02698342(nbtCompound, i, "Items");
            } else if ("Enderman".equals(string)) {
                m_02698342(nbtCompound, i, "ArmorItems");
                m_02698342(nbtCompound, i, "HandItems");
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
                m_02698342(nbtCompound, i, "ArmorItems");
                m_02698342(nbtCompound, i, "HandItems");
            } else if ("EntityHorse".equals(string)) {
                m_02698342(nbtCompound, i, "ArmorItems");
                m_02698342(nbtCompound, i, "HandItems");
                m_02698342(nbtCompound, i, "Items");
                m_36878341(nbtCompound, i, "ArmorItem");
                m_36878341(nbtCompound, i, "SaddleItem");
            } else if ("Villager".equals(string)) {
                m_02698342(nbtCompound, i, "ArmorItems");
                m_02698342(nbtCompound, i, "HandItems");
                m_02698342(nbtCompound, i, "Inventory");
                if (nbtCompound.contains("Offers", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Offers");
                    if (nbtCompound2.contains("Recipes", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Recipes", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            NbtCompound nbtCompound3 = nbtList.getCompound(j);
                            m_36878341(nbtCompound3, i, "buy");
                            m_36878341(nbtCompound3, i, "buyB");
                            m_36878341(nbtCompound3, i, "sell");
                            nbtList.setElement(j, nbtCompound3);
                        }
                    }
                }
            } else if ("MinecartSpawner".equals(string)) {
                nbtCompound.putString("id", "MobSpawner");
                m_79861856(nbtCompound, i);
                nbtCompound.putString("id", "MinecartSpawner");
            } else if ("MinecartCommandBlock".equals(string)) {
                nbtCompound.putString("id", "Control");
                m_79861856(nbtCompound, i);
                nbtCompound.putString("id", "MinecartCommandBlock");
            }
        }

        return nbtCompound;
    }

    private static NbtCompound m_79861856(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_61564418, i, nbtCompound);
        if (nbtCompound.contains("id", 8)) {
            String string = nbtCompound.getString("id");
            if ("Furnace".equals(string)
                || "Chest".equals(string)
                || "Trap".equals(string)
                || "Dropper".equals(string)
                || "Cauldron".equals(string)
                || "Hopper".equals(string)) {
                m_02698342(nbtCompound, i, "Items");
            } else if ("RecordPlayer".equals(string)) {
                m_36878341(nbtCompound, i, "RecordItem");
            } else if ("MobSpawner".equals(string)) {
                if (nbtCompound.contains("SpawnPotentials", 9)) {
                    NbtList nbtList = nbtCompound.getList("SpawnPotentials", 10);

                    for (int j = 0; j < nbtList.size(); j++) {
                        NbtCompound nbtCompound2 = nbtList.getCompound(j);
                        if (nbtCompound2.contains("Properties", 10) && nbtCompound2.contains("Type", 8)) {
                            NbtCompound nbtCompound3 = nbtCompound2.getCompound("Properties");
                            String string2 = nbtCompound2.getString("Type");
                            nbtCompound3.putString("id", string2);
                            m_12733874(nbtCompound3, i);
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
                    m_12733874(nbtCompound4, i);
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

    private static void m_36878341(NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 10)) {
            nbtCompound.put(string, m_04603147(nbtCompound.getCompound(string), i));
        }
    }

    private static void m_02698342(NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 9)) {
            NbtList nbtList = nbtCompound.getList(string, 10);

            for (int j = 0; j < nbtList.size(); j++) {
                nbtList.setElement(j, m_04603147(nbtList.getCompound(j), i));
            }
        }
    }

    private static NbtCompound m_04603147(NbtCompound nbtCompound, int i) {
        nbtCompound = m_43472611(f_72332562, i, nbtCompound);
        if (nbtCompound.contains("BlockEntityTag", 10)) {
            NbtCompound nbtCompound2 = nbtCompound.getCompound("BlockEntityTag");
            boolean bl = nbtCompound2.contains("id", 8);
            if (!bl) {
                String string = nbtCompound.getString("id");
                String string2 = m_73755686(string);
                if (string2 == null) {
                    f_53980193.warn("Unable to resolve BlockEntity for ItemInstance: {}", new Object[]{string});
                } else {
                    nbtCompound2.putString("id", string2);
                }
            }

            m_79861856(nbtCompound2, i);
            if (!bl) {
                nbtCompound2.remove("id");
            }
        }

        return nbtCompound;
    }

    private static String m_73755686(String string) {
        return f_59688662.get(new Identifier(string).toString());
    }

    static {
        Map<String, String> map = f_59688662;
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

