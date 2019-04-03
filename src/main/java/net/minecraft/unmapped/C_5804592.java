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

public class C_5804592 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.f_3326637,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RABBIT_HIDE).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RABBIT_FOOT).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHICKEN).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FEATHER).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ROTTEN_FLESH).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STRING).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PHANTOM_MEMBRANE).m_3937490(2))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_1549985,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHAINMAIL_HELMET))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHAINMAIL_CHESTPLATE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHAINMAIL_LEGGINGS))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHAINMAIL_BOOTS))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_5852946,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_RABBIT))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_CHICKEN))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_PORKCHOP))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_BEEF))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_MUTTON))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_8950195,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMPTY_MAP))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PAPER))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_5256755,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.REDSTONE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LAPIS_LAZULI))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_1174703,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BREAD))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PUMPKIN_PIE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKIE))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_7990806,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COD))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SALMON))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6138577,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ARROW).m_3937490(26))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:swiftness"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:slowness"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:strength"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:healing")))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:harming")))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:leaping")))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:regeneration"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:fire_resistance"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:water_breathing"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:invisibility"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:night_vision"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(
                                        Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:weakness"))
                                    )
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TIPPED_ARROW)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 1.0F)))
                                .m_3536775(
                                    SetNbtFunction.m_4331560(Utils.make(new NbtCompound(), nbtCompound -> nbtCompound.putString("Potion", "minecraft:poison")))
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_1058636,
            LootTable.m_5881852().m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.LEATHER)))
        );
        biConsumer.accept(
            BuiltInLootTables.f_0706131,
            LootTable.m_5881852().m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.BOOK)))
        );
        biConsumer.accept(
            BuiltInLootTables.f_3552994,
            LootTable.m_5881852().m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.CLAY)))
        );
        biConsumer.accept(
            BuiltInLootTables.f_8906307,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.WHITE_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ORANGE_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.MAGENTA_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LIGHT_BLUE_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.YELLOW_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LIME_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PINK_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GRAY_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LIGHT_GRAY_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CYAN_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.PURPLE_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BLUE_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BROWN_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GREEN_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RED_WOOL))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BLACK_WOOL))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_0440255,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_PICKAXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_AXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_HOE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_SHOVEL))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_0060099,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_AXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_AXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_AXE))
                )
        );
    }
}

