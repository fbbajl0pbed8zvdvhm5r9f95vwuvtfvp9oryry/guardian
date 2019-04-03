package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.functions.SetCountFunction;
import net.minecraft.world.gen.loot.functions.SetNbtFunction;

public class C_84442852 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.CAT_MORNING_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RABBIT_HIDE).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RABBIT_FOOT).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHICKEN).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FEATHER).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ROTTEN_FLESH).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STRING).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PHANTOM_MEMBRANE).m_38569130(2))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_ARMORER_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHAINMAIL_HELMET))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHAINMAIL_CHESTPLATE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHAINMAIL_LEGGINGS))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHAINMAIL_BOOTS))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_BUTCHER_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_RABBIT))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_CHICKEN))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_PORKCHOP))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_BEEF))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_MUTTON))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_CARTOGRAPHER_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMPTY_MAP))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PAPER))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_CLERIC_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.REDSTONE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LAPIS_LAZULI))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_FARMER_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BREAD))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PUMPKIN_PIE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKIE))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_FISHERMAN_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COD))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SALMON))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_FLETCHER_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ARROW).m_38569130(26))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:swiftness"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:slowness"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:strength"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:healing"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:harming"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:leaping"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:regeneration"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:fire_resistance"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:water_breathing"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:invisibility"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:night_vision"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:weakness"))
                                    )
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TIPPED_ARROW)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_09421508(
                                    SetNbtFunction.m_86923356(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:poison")))
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_LEATHERWORKER_GIFT_GAMEPLAY,
            LootTable.m_10529673().m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.LEATHER)))
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_LIBRARIAN_GIFT_GAMEPLAY,
            LootTable.m_10529673().m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.BOOK)))
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_MASON_GIFT_GAMEPLAY,
            LootTable.m_10529673().m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.CLAY)))
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_SHEPHERD_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.WHITE_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ORANGE_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.MAGENTA_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LIGHT_BLUE_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.YELLOW_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LIME_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PINK_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GRAY_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LIGHT_GRAY_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CYAN_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.PURPLE_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BLUE_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BROWN_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GREEN_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RED_WOOL))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BLACK_WOOL))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_TOOLSMITH_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_PICKAXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_AXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_HOE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_SHOVEL))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.HERO_OF_THE_VILLAGE_WEAPONSMITH_GIFT_GAMEPLAY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_AXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_AXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_AXE))
                )
        );
    }
}

