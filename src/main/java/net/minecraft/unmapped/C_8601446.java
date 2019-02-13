package net.minecraft.unmapped;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.block.Blocks;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.entries.EmptyLootEntry;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.functions.EnchantRandomlyFunction;
import net.minecraft.world.gen.loot.functions.EnchantWithLevelsFunction;
import net.minecraft.world.gen.loot.functions.SetCountFunction;
import net.minecraft.world.map.MapDecoration;

public class C_8601446 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.ABANDONED_MINESHAFT,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ENCHANTED_GOLDEN_APPLE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.NAME_TAG).m_3937490(30))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(10).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_PICKAXE).m_3937490(5))
                        .m_1067004(EmptyLootEntry.m_2876807().m_3937490(5))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LAPIS_LAZULI)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MELON_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PUMPKIN_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEETROOT_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(3))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.RAIL).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.POWERED_RAIL)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.DETECTOR_RAIL)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.ACTIVATOR_RAIL)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.TORCH).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 16.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.BURIED_TREASURE,
            LootTable.m_5881852()
                .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.HEART_OF_THE_SEA)))
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(5.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(20)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.TNT).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PRISMARINE_CRYSTALS)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(0.0F, 1.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_CHESTPLATE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_SWORD))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_COD).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F))))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COOKED_SALMON).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F))))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.DESERT_PYRAMID,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(15)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(15)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE).m_3937490(25).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SPIDER_EYE)
                                .m_3937490(25)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(25)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(20).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ENCHANTED_GOLDEN_APPLE).m_3937490(2))
                        .m_1067004(EmptyLootEntry.m_2876807().m_3937490(15))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(4))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.SAND).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.END_CITY_TREASURE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 6.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(15)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEETROOT_SEEDS)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(3))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_SWORD)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_BOOTS)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_CHESTPLATE)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_LEGGINGS)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_HELMET)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_PICKAXE)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND_SHOVEL)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_SWORD)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_BOOTS)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_CHESTPLATE)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_LEGGINGS)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_HELMET)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_PICKAXE)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_SHOVEL)
                                .m_3937490(3)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(RandomNumberBounds.between(20.0F, 39.0F)).m_7911271())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.IGLOO,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_AXE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ROTTEN_FLESH).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE)))
        );
        biConsumer.accept(
            BuiltInLootTables.JUNGLE_TEMPLE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 6.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(15)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BAMBOO).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(16)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(3))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 2.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ARROW).m_3937490(30).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.NETHER_BRIDGE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(15)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_SWORD).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_CHESTPLATE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FLINT_AND_STEEL).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.NETHER_WART)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR).m_3937490(8))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR).m_3937490(3))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OBSIDIAN).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_3433395,
            LootTable.m_5881852()
                .m_0503544(LootPool.m_1751991().m_1978498(RandomNumberBounds.between(0.0F, 1.0F)).m_1067004(ItemLootEntry.m_5494999(Items.CROSSBOW)))
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(7).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTATO).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.CARROT).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 5.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.DARK_OAK_LOG).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F))))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EXPERIENCE_BOTTLE).m_3937490(7))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING).m_3937490(4).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ARROW).m_3937490(4).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.TRIPWIRE_HOOK)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(1).m_3536775(EnchantRandomlyFunction.m_3959064()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_MAP,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMPTY_MAP)
                                .m_3536775(
                                    C_4454841.m_1922871()
                                        .m_5465897("buried_treasure")
                                        .m_0524125(MapDecoration.Type.f_4614889)
                                        .m_0800165((byte)1)
                                        .m_7707849(false)
                                )
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(3))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COMPASS))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMPTY_MAP))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CLOCK))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PAPER).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FEATHER).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BOOK).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_SUPPLY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 10.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PAPER).m_3937490(8).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTATO).m_3937490(7).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POISONOUS_POTATO)
                                .m_3937490(7)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.CARROT).m_3937490(7).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(7).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(8.0F, 21.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SUSPICIOUS_STEW)
                                .m_3937490(10)
                                .m_3536775(
                                    C_5859706.m_6281271()
                                        .m_8925867(StatusEffects.SPEED, RandomNumberBounds.between(7.0F, 10.0F))
                                        .m_8925867(StatusEffects.JUMP_BOOST, RandomNumberBounds.between(7.0F, 10.0F))
                                        .m_8925867(StatusEffects.WEAKNESS, RandomNumberBounds.between(6.0F, 8.0F))
                                        .m_8925867(StatusEffects.BLINDNESS, RandomNumberBounds.between(5.0F, 7.0F))
                                        .m_8925867(StatusEffects.POISON, RandomNumberBounds.between(10.0F, 20.0F))
                                        .m_8925867(StatusEffects.SATURATION, RandomNumberBounds.between(7.0F, 10.0F))
                                )
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(5.0F, 24.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.PUMPKIN).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BAMBOO).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.TNT).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F))))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_HELMET).m_3937490(3).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_CHESTPLATE).m_3937490(3).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_LEGGINGS).m_3937490(3).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_BOOTS).m_3937490(3).m_3536775(EnchantRandomlyFunction.m_3959064()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_TREASURE,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 6.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(90)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(40).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EXPERIENCE_BOTTLE).m_3937490(5))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_NUGGET)
                                .m_3937490(50)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LAPIS_LAZULI)
                                .m_3937490(20)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SIMPLE_DUNGEON_CHEST,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ENCHANTED_GOLDEN_APPLE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RECORD_13).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RECORD_CAT).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.NAME_TAG).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(10).m_3536775(EnchantRandomlyFunction.m_3959064()))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BREAD).m_3937490(20))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BUCKET).m_3937490(10))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MELON_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PUMPKIN_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEETROOT_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(3))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SPAWN_BONUS_CHEST,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_AXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.WOODEN_AXE).m_3937490(3))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_PICKAXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.WOODEN_PICKAXE).m_3937490(3))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(3))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SALMON).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(4))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STICK).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OAK_PLANKS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OAK_LOG).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.SPRUCE_LOG)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BIRCH_LOG)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.JUNGLE_LOG)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.ACACIA_LOG)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.DARK_OAK_LOG)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_CORRIDOR,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ENDER_PEARL).m_3937490(10))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_PICKAXE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_SWORD).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_CHESTPLATE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HELMET).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_LEGGINGS).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_BOOTS).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_CROSSING,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_PICKAXE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_LIBRARY,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 10.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BOOK).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PAPER).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMPTY_MAP))
                        .m_1067004(ItemLootEntry.m_5494999(Items.COMPASS))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BOOK)
                                .m_3937490(10)
                                .m_3536775(EnchantWithLevelsFunction.m_0976600(C_8416772.m_4862033(30)).m_7911271())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.UNDERWATER_RUIN_BIG,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(5).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_CHESTPLATE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HELMET))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FISHING_ROD).m_3937490(5).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMPTY_MAP)
                                .m_3937490(10)
                                .m_3536775(
                                    C_4454841.m_1922871()
                                        .m_5465897("buried_treasure")
                                        .m_0524125(MapDecoration.Type.f_4614889)
                                        .m_0800165((byte)1)
                                        .m_7707849(false)
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.UNDERWATER_RUIN_SMALL,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.STONE_AXE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ROTTEN_FLESH).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_CHESTPLATE))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HELMET))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FISHING_ROD).m_3937490(5).m_3536775(EnchantRandomlyFunction.m_3959064()))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMPTY_MAP)
                                .m_3937490(5)
                                .m_3536775(
                                    C_4454841.m_1922871()
                                        .m_5465897("buried_treasure")
                                        .m_0524125(MapDecoration.Type.f_4614889)
                                        .m_0800165((byte)1)
                                        .m_7707849(false)
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_BLACKSMITH,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_PICKAXE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_SWORD).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_CHESTPLATE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HELMET).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_LEGGINGS).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_BOOTS).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OBSIDIAN).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OAK_SAPLING)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(3))
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_HORSE_ARMOR))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HORSE_ARMOR))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_3616069,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.DIAMOND).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_PICKAXE).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STICK).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_SHOVEL).m_3937490(5))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6636724,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMPTY_MAP)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PAPER).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.COMPASS).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OAK_SAPLING)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_8745731,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.CLAY_BALL).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.FLOWER_POT).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.STONE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.STONE_BRICKS).m_3937490(2))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(4).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.YELLOW_DYE).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.SMOOTH_STONE).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_4122510,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(2)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(4).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.IRON_HELMET).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6915446,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.WHITE_WOOL)
                                .m_3937490(6)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BLACK_WOOL)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.GRAY_WOOL)
                                .m_3937490(2)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.BROWN_WOOL)
                                .m_3937490(2)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.LIGHT_GRAY_WOOL)
                                .m_3937490(2)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SHEARS).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 6.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_1007073,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PORKCHOP).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEEF).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MUTTON).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(3).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_7665662,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ARROW).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FEATHER).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EGG).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.FLINT).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STICK).m_3937490(6).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_9198366,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SALMON).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WATER_BUCKET)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BARREL).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT_SEEDS)
                                .m_3937490(3)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_3575988,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LEATHER).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_CHESTPLATE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_BOOTS).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_HELMET).m_3937490(2))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEATHER_LEGGINGS).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6989315,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(7).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(7)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.LAPIS_LAZULI)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_3698284,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.DANDELION).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.POPPY).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTATO).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.APPLE).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FEATHER).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.OAK_SAPLING)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_8463382,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_NUGGET)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.FERN).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LARGE_FERN).m_3937490(2))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTATO).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SWEET_BERRIES)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PUMPKIN_SEEDS)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.PUMPKIN_PIE).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.ALL).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SPRUCE_SIGN).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SPRUCE_LOG)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_0509774,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_NUGGET)
                                .m_3937490(1)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.GRASS).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.TALL_GRASS).m_3937490(5))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.ACACIA_SAPLING)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.SADDLE).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.TORCH).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BUCKET).m_3937490(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_1085332,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.BLUE_ICE).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Blocks.SNOW).m_3937490(4))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.POTATO).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEETROOT_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BEETROOT_SOUP).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.FURNACE).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.SNOWBALL).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(5).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6698956,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CLAY_BALL).m_3937490(1))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GREEN_DYE).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.CACTUS).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BREAD).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Blocks.DEADBUSH).m_3937490(2).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.EMERALD).m_3937490(1).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.WOODLAND_MANSION,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_1067004(ItemLootEntry.m_5494999(Items.LEAD).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.GOLDEN_APPLE).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.ENCHANTED_GOLDEN_APPLE).m_3937490(2))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RECORD_13).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.RECORD_CAT).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.NAME_TAG).m_3937490(20))
                        .m_1067004(ItemLootEntry.m_5494999(Items.CHAINMAIL_CHESTPLATE).m_3937490(10))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_HOE).m_3937490(15))
                        .m_1067004(ItemLootEntry.m_5494999(Items.DIAMOND_CHESTPLATE).m_3937490(5))
                        .m_1067004(ItemLootEntry.m_5494999(Items.BOOK).m_3937490(10).m_3536775(EnchantRandomlyFunction.m_3959064()))
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.IRON_INGOT)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GOLD_INGOT)
                                .m_3937490(5)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BREAD).m_3937490(20))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.WHEAT).m_3937490(20).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(ItemLootEntry.m_5494999(Items.BUCKET).m_3937490(10))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.REDSTONE).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.COAL).m_3937490(15).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.MELON_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.PUMPKIN_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BEETROOT_SEEDS)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(3))
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.BONE).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.GUNPOWDER)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.ROTTEN_FLESH)
                                .m_3937490(10)
                                .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_1067004(
                            ItemLootEntry.m_5494999(Items.STRING).m_3937490(10).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
    }
}

