package net.minecraft.util.datafix;

import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.datafix.fixes.ArmorStandSilentFix;
import net.minecraft.util.datafix.fixes.CookedFishedIdFix;
import net.minecraft.util.datafix.fixes.EntityHealthFix;
import net.minecraft.util.datafix.fixes.EntityInventoryFix;
import net.minecraft.util.datafix.fixes.EntityRidingToPassengersFix;
import net.minecraft.util.datafix.fixes.EntitySlotFix;
import net.minecraft.util.datafix.fixes.EquipmentToArmorAndHandFix;
import net.minecraft.util.datafix.fixes.HorseSaddleFix;
import net.minecraft.util.datafix.fixes.ItemBlockEntityTagFix;
import net.minecraft.util.datafix.fixes.ItemIdFix;
import net.minecraft.util.datafix.fixes.ItemSpawnFix;
import net.minecraft.util.datafix.fixes.MinecartIdFix;
import net.minecraft.util.datafix.fixes.MobSpawnerEntityIdFix;
import net.minecraft.util.datafix.fixes.PaintingItemFrameDirectionFix;
import net.minecraft.util.datafix.fixes.PotionIdFix;
import net.minecraft.util.datafix.fixes.SignTextStrictJsonFix;
import net.minecraft.util.datafix.fixes.SpawnEggFix;
import net.minecraft.util.datafix.fixes.StringUuidFix;
import net.minecraft.util.datafix.fixes.WrittenBookPagesStrictJsonFix;
import net.minecraft.util.datafix.fixes.ZombieVillagerTypeFix;

public class DataFixes {
    private static void addFixes(DataFixerUpper dataFixerUpper) {
        dataFixerUpper.register(References.ENTITY, new EquipmentToArmorAndHandFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new SignTextStrictJsonFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemIdFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new PotionIdFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new SpawnEggFix());
        dataFixerUpper.register(References.ENTITY, new MinecartIdFix());
        dataFixerUpper.register(References.BLOCK_ENTITY, new MobSpawnerEntityIdFix());
        dataFixerUpper.register(References.ENTITY, new StringUuidFix());
        dataFixerUpper.register(References.ENTITY, new EntityHealthFix());
        dataFixerUpper.register(References.ENTITY, new HorseSaddleFix());
        dataFixerUpper.register(References.ENTITY, new PaintingItemFrameDirectionFix());
        dataFixerUpper.register(References.ENTITY, new RedundantChanceNbtFix());
        dataFixerUpper.register(References.ENTITY, new EntityRidingToPassengersFix());
        dataFixerUpper.register(References.ENTITY, new ArmorStandSilentFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new WrittenBookPagesStrictJsonFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new CookedFishedIdFix());
        dataFixerUpper.register(References.ENTITY, new ZombieVillagerTypeFix());
    }

    public static DataFixerUpper createDataFixerUpper() {
        DataFixerUpper dataFixerUpper = new DataFixerUpper(504);
        dataFixerUpper.register(References.LEVEL, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (nbtCompound.contains("Player", 10)) {
                    nbtCompound.put("Player", dataFixer.run(References.PLAYER, nbtCompound.getCompound("Player"), i));
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.PLAYER, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                DataFixes.runList(dataFixer, nbtCompound, i, "Inventory");
                DataFixes.runList(dataFixer, nbtCompound, i, "EnderItems");
                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.CHUNK, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if (nbtCompound.contains("Level", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Level");
                    if (nbtCompound2.contains("Entities", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Entities", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            nbtList.setElement(j, dataFixer.run(References.ENTITY, (NbtCompound)nbtList.getElement(j), i));
                        }
                    }

                    if (nbtCompound2.contains("TileEntities", 9)) {
                        NbtList nbtList2 = nbtCompound2.getList("TileEntities", 10);

                        for (int k = 0; k < nbtList2.size(); k++) {
                            nbtList2.setElement(k, dataFixer.run(References.BLOCK_ENTITY, (NbtCompound)nbtList2.getElement(k), i));
                        }
                    }
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("Item", "Item"));
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("ThrownPotion", "Potion"));
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("ItemFrame", "Item"));
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("FireworksRocketEntity", "FireworksItem"));
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("TippedArrow", "Item"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("MinecartChest", "Items"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("MinecartHopper", "Items"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Enderman", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("ArmorStand", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Bat", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Blaze", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("CaveSpider", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Chicken", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Cow", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Creeper", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("EnderDragon", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Endermite", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Ghast", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Giant", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Guardian", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("LavaSlime", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Mob", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Monster", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("MushroomCow", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Ozelot", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Pig", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("PigZombie", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Rabbit", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Sheep", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Shulker", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Silverfish", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Skeleton", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Slime", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("SnowMan", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Spider", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Squid", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("VillagerGolem", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Witch", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("WitherBoss", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Wolf", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Zombie", "ArmorItems", "HandItems"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("EntityHorse", "ArmorItems", "HandItems", "Items"));
        dataFixerUpper.register(References.ENTITY, new EntitySlotFix("EntityHorse", "ArmorItem", "SaddleItem"));
        dataFixerUpper.register(References.ENTITY, new EntityInventoryFix("Villager", "ArmorItems", "HandItems", "Inventory"));
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if ("Villager".equals(nbtCompound.getString("id")) && nbtCompound.contains("Offers", 10)) {
                    NbtCompound nbtCompound2 = nbtCompound.getCompound("Offers");
                    if (nbtCompound2.contains("Recipes", 9)) {
                        NbtList nbtList = nbtCompound2.getList("Recipes", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            NbtCompound nbtCompound3 = nbtList.getCompound(j);
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "buy");
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "buyB");
                            DataFixes.runCompound(dataFixer, nbtCompound3, i, "sell");
                            nbtList.setElement(j, nbtCompound3);
                        }
                    }
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if ("MinecartSpawner".equals(nbtCompound.getString("id"))) {
                    nbtCompound.putString("id", "MobSpawner");
                    dataFixer.run(References.BLOCK_ENTITY, nbtCompound, i);
                    nbtCompound.putString("id", "MinecartSpawner");
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if ("MinecartCommandBlock".equals(nbtCompound.getString("id"))) {
                    nbtCompound.putString("id", "Control");
                    dataFixer.run(References.BLOCK_ENTITY, nbtCompound, i);
                    nbtCompound.putString("id", "MinecartCommandBlock");
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Furnace", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Chest", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Trap", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Dropper", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Cauldron", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntityInventoryFix("Hopper", "Items"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new EntitySlotFix("RecordPlayer", "RecordItem"));
        dataFixerUpper.register(References.BLOCK_ENTITY, new Schema() {
            @Override
            public NbtCompound run(DataFixer dataFixer, NbtCompound nbtCompound, int i) {
                if ("MobSpawner".equals(nbtCompound.getString("id"))) {
                    if (nbtCompound.contains("SpawnPotentials", 9)) {
                        NbtList nbtList = nbtCompound.getList("SpawnPotentials", 10);

                        for (int j = 0; j < nbtList.size(); j++) {
                            NbtCompound nbtCompound2 = nbtList.getCompound(j);
                            nbtCompound2.put("Entity", dataFixer.run(References.ENTITY, nbtCompound2.getCompound("Entity"), i));
                        }
                    }

                    nbtCompound.put("SpawnData", dataFixer.run(References.ENTITY, nbtCompound.getCompound("SpawnData"), i));
                }

                return nbtCompound;
            }
        });
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemBlockEntityTagFix());
        dataFixerUpper.register(References.ITEM_INSTANCE, new ItemSpawnFix());
        addFixes(dataFixerUpper);
        return dataFixerUpper;
    }

    public static NbtCompound runCompound(DataFixer dataFixer, NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 10)) {
            nbtCompound.put(string, dataFixer.run(References.ITEM_INSTANCE, nbtCompound.getCompound(string), i));
        }

        return nbtCompound;
    }

    public static NbtCompound runList(DataFixer dataFixer, NbtCompound nbtCompound, int i, String string) {
        if (nbtCompound.contains(string, 9)) {
            NbtList nbtList = nbtCompound.getList(string, 10);

            for (int j = 0; j < nbtList.size(); j++) {
                nbtList.setElement(j, dataFixer.run(References.ITEM_INSTANCE, nbtList.getCompound(j), i));
            }
        }

        return nbtCompound;
    }
}

