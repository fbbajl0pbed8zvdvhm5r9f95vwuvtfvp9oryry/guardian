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

public class C_21311657 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(
            BuiltInLootTables.ABANDONED_MINESHAFT,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ENCHANTED_GOLDEN_APPLE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.NAME_TAG).m_38569130(30))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(10).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_PICKAXE).m_38569130(5))
                        .m_37024736(EmptyLootEntry.m_57810768().m_38569130(5))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LAPIS_LAZULI)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MELON_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PUMPKIN_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEETROOT_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(3))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.RAIL)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.POWERED_RAIL)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.DETECTOR_RAIL)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.ACTIVATOR_RAIL)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.TORCH)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 16.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.BURIED_TREASURE,
            LootTable.m_10529673()
                .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.HEART_OF_THE_SEA)))
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(5.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.TNT).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PRISMARINE_CRYSTALS)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(0.0F, 1.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_CHESTPLATE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_SWORD))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COOKED_COD).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F))))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COOKED_SALMON).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.DESERT_PYRAMID,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE).m_38569130(25).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SPIDER_EYE)
                                .m_38569130(25)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(25)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(20).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ENCHANTED_GOLDEN_APPLE).m_38569130(2))
                        .m_37024736(EmptyLootEntry.m_57810768().m_38569130(15))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(4))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.SAND)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.END_CITY_TREASURE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 6.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEETROOT_SEEDS)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(3))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_SWORD)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_BOOTS)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_CHESTPLATE)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_LEGGINGS)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_HELMET)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_PICKAXE)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND_SHOVEL)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_SWORD)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_BOOTS)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_CHESTPLATE)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_LEGGINGS)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_HELMET)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_PICKAXE)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_SHOVEL)
                                .m_38569130(3)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(RandomNumberBounds.between(20.0F, 39.0F)).m_80506829())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.IGLOO,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(15).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_AXE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ROTTEN_FLESH).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE)))
        );
        biConsumer.accept(
            BuiltInLootTables.JUNGLE_TEMPLE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 6.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BAMBOO)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE).m_38569130(20).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(16)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(3))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.JUNGLE_TEMPLE_DISPENSER,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 2.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ARROW)
                                .m_38569130(30)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.NETHER_BRIDGE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_SWORD).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_CHESTPLATE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FLINT_AND_STEEL).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.NETHER_WART)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR).m_38569130(8))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR).m_38569130(3))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OBSIDIAN)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.PILLAGER_OUTPOST_CHEST,
            LootTable.m_10529673()
                .m_97892346(LootPool.m_03575317().m_57867773(RandomNumberBounds.between(0.0F, 1.0F)).m_37024736(ItemLootEntry.m_01509896(Items.CROSSBOW)))
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT).m_38569130(7).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTATO)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.CARROT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 5.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.DARK_OAK_LOG).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EXPERIENCE_BOTTLE).m_38569130(7))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_38569130(4)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ARROW).m_38569130(4).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.TRIPWIRE_HOOK)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(1).m_09421508(EnchantRandomlyFunction.m_23200015()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_MAP,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMPTY_MAP)
                                .m_09421508(
                                    C_21188872.m_35476034()
                                        .m_19936349("buried_treasure")
                                        .m_85829487(MapDecoration.Type.RED_X)
                                        .m_43087686((byte)1)
                                        .m_85766490(false)
                                )
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(3))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COMPASS))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMPTY_MAP))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CLOCK))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PAPER)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FEATHER)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_SUPPLY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 10.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PAPER)
                                .m_38569130(8)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTATO)
                                .m_38569130(7)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POISONOUS_POTATO)
                                .m_38569130(7)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 6.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.CARROT)
                                .m_38569130(7)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(7)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(8.0F, 21.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SUSPICIOUS_STEW)
                                .m_38569130(10)
                                .m_09421508(
                                    C_36034722.m_49657560()
                                        .m_38369133(StatusEffects.SPEED, RandomNumberBounds.between(7.0F, 10.0F))
                                        .m_38369133(StatusEffects.JUMP_BOOST, RandomNumberBounds.between(7.0F, 10.0F))
                                        .m_38369133(StatusEffects.WEAKNESS, RandomNumberBounds.between(6.0F, 8.0F))
                                        .m_38369133(StatusEffects.BLINDNESS, RandomNumberBounds.between(5.0F, 7.0F))
                                        .m_38369133(StatusEffects.POISON, RandomNumberBounds.between(10.0F, 20.0F))
                                        .m_38369133(StatusEffects.SATURATION, RandomNumberBounds.between(7.0F, 10.0F))
                                )
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(5.0F, 24.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.PUMPKIN)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BAMBOO)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.TNT).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F))))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_HELMET).m_38569130(3).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_CHESTPLATE).m_38569130(3).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_LEGGINGS).m_38569130(3).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_BOOTS).m_38569130(3).m_09421508(EnchantRandomlyFunction.m_23200015()))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SHIPWRECK_TREASURE,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 6.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(90)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(40)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EXPERIENCE_BOTTLE).m_38569130(5))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_NUGGET)
                                .m_38569130(50)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LAPIS_LAZULI)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 10.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SIMPLE_DUNGEON_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ENCHANTED_GOLDEN_APPLE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RECORD_13).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RECORD_CAT).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.NAME_TAG).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(10).m_09421508(EnchantRandomlyFunction.m_23200015()))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BREAD).m_38569130(20))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BUCKET).m_38569130(10))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(15).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MELON_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PUMPKIN_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEETROOT_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(3))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SPAWN_BONUS_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_AXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.WOODEN_AXE).m_38569130(3))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_PICKAXE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.WOODEN_PICKAXE).m_38569130(3))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(3))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD).m_38569130(3).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SALMON)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(4))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STICK)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OAK_PLANKS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 12.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OAK_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.SPRUCE_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BIRCH_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.JUNGLE_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.ACACIA_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.DARK_OAK_LOG)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_CORRIDOR,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 3.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ENDER_PEARL).m_38569130(10))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_PICKAXE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_SWORD).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_CHESTPLATE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HELMET).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_LEGGINGS).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_BOOTS).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_CROSSING,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_PICKAXE))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.STRONGHOLD_LIBRARY,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 10.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK).m_38569130(20).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PAPER)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 7.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMPTY_MAP))
                        .m_37024736(ItemLootEntry.m_01509896(Items.COMPASS))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BOOK)
                                .m_38569130(10)
                                .m_09421508(EnchantWithLevelsFunction.m_83301877(C_47931295.m_03945948(30)).m_80506829())
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.UNDERWATER_RUIN_BIG,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(5).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_CHESTPLATE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HELMET))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FISHING_ROD).m_38569130(5).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMPTY_MAP)
                                .m_38569130(10)
                                .m_09421508(
                                    C_21188872.m_35476034()
                                        .m_19936349("buried_treasure")
                                        .m_85829487(MapDecoration.Type.RED_X)
                                        .m_43087686((byte)1)
                                        .m_85766490(false)
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.UNDERWATER_RUIN_SMALL,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(2.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.STONE_AXE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ROTTEN_FLESH).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_CHESTPLATE))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HELMET))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FISHING_ROD).m_38569130(5).m_09421508(EnchantRandomlyFunction.m_23200015()))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMPTY_MAP)
                                .m_38569130(5)
                                .m_09421508(
                                    C_21188872.m_35476034()
                                        .m_19936349("buried_treasure")
                                        .m_85829487(MapDecoration.Type.RED_X)
                                        .m_43087686((byte)1)
                                        .m_85766490(false)
                                )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_BLACKSMITH,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_PICKAXE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_SWORD).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_CHESTPLATE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HELMET).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_LEGGINGS).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_BOOTS).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OBSIDIAN)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OAK_SAPLING)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(3))
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_HORSE_ARMOR))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HORSE_ARMOR))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_TOOLSMITH_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.DIAMOND)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_PICKAXE).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(1).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STICK)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_SHOVEL).m_38569130(5))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_CARTOGRAPHER_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMPTY_MAP)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PAPER)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.COMPASS).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OAK_SAPLING)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_MASON_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.CLAY_BALL)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.FLOWER_POT).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.STONE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.STONE_BRICKS).m_38569130(2))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD).m_38569130(4).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.YELLOW_DYE).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.SMOOTH_STONE).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_ARMORER_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD).m_38569130(4).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.IRON_HELMET).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_SHEPHERD_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.WHITE_WOOL)
                                .m_38569130(6)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BLACK_WOOL)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.GRAY_WOOL)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.BROWN_WOOL)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.LIGHT_GRAY_WOOL)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SHEARS).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 6.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_BUTCHER_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PORKCHOP)
                                .m_38569130(6)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEEF).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MUTTON)
                                .m_38569130(6)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(3).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_FLETCHER_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ARROW).m_38569130(2).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FEATHER)
                                .m_38569130(6)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EGG).m_38569130(2).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.FLINT).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STICK).m_38569130(6).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_FISHER_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.EMERALD).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COD).m_38569130(2).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SALMON)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WATER_BUCKET)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BARREL)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT_SEEDS)
                                .m_38569130(3)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(2).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_TANNERY_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 5.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LEATHER)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_CHESTPLATE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_BOOTS).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_HELMET).m_38569130(2))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEATHER_LEGGINGS).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_TEMPLE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD).m_38569130(7).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(7)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.LAPIS_LAZULI)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_PLAINS_HOUSE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.DANDELION).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.POPPY).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTATO)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.APPLE)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FEATHER).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.OAK_SAPLING)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_TAIGA_HOUSE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_NUGGET)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.FERN).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LARGE_FERN).m_38569130(2))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTATO)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SWEET_BERRIES)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PUMPKIN_SEEDS)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.PUMPKIN_PIE).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.ALL).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SPRUCE_SIGN).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SPRUCE_LOG)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_SAVANNA_HOUSE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_NUGGET)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.GRASS).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.TALL_GRASS).m_38569130(5))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.ACACIA_SAPLING)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.SADDLE).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.TORCH)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BUCKET).m_38569130(1))
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_SNOWY_HOUSE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.BLUE_ICE).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Blocks.SNOW).m_38569130(4))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.POTATO)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEETROOT_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 5.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BEETROOT_SOUP).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.FURNACE).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.SNOWBALL)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(5).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.VILLAGE_VILLAGE_DESERT_HOUSE_CHEST,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(3.0F, 8.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CLAY_BALL).m_38569130(1))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GREEN_DYE).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.CACTUS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 7.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BREAD)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Blocks.DEADBUSH)
                                .m_38569130(2)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.EMERALD)
                                .m_38569130(1)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 3.0F)))
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.WOODLAND_MANSION,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 3.0F))
                        .m_37024736(ItemLootEntry.m_01509896(Items.LEAD).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.GOLDEN_APPLE).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.ENCHANTED_GOLDEN_APPLE).m_38569130(2))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RECORD_13).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.RECORD_CAT).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.NAME_TAG).m_38569130(20))
                        .m_37024736(ItemLootEntry.m_01509896(Items.CHAINMAIL_CHESTPLATE).m_38569130(10))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_HOE).m_38569130(15))
                        .m_37024736(ItemLootEntry.m_01509896(Items.DIAMOND_CHESTPLATE).m_38569130(5))
                        .m_37024736(ItemLootEntry.m_01509896(Items.BOOK).m_38569130(10).m_09421508(EnchantRandomlyFunction.m_23200015()))
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(RandomNumberBounds.between(1.0F, 4.0F))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.IRON_INGOT)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GOLD_INGOT)
                                .m_38569130(5)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BREAD).m_38569130(20))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.WHEAT)
                                .m_38569130(20)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(ItemLootEntry.m_01509896(Items.BUCKET).m_38569130(10))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.REDSTONE)
                                .m_38569130(15)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.COAL).m_38569130(15).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.MELON_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.PUMPKIN_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BEETROOT_SEEDS)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        )
                )
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(3))
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.BONE).m_38569130(10).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.GUNPOWDER)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.ROTTEN_FLESH)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                        .m_37024736(
                            ItemLootEntry.m_01509896(Items.STRING)
                                .m_38569130(10)
                                .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 8.0F)))
                        )
                )
        );
    }
}

