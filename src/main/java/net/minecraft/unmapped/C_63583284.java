package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.stream.Stream;
import net.minecraft.advancement.criterion.EnchantmentPredicate;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BeetrootsBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.CarrotsBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.PlayerFloorSkullBlock;
import net.minecraft.block.PotatoesBlock;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
import net.minecraft.block.StandingBannerBlock;
import net.minecraft.block.StemBlock;
import net.minecraft.block.TntBlock;
import net.minecraft.block.WheatBlock;
import net.minecraft.block.state.property.BedPart;
import net.minecraft.block.state.property.Half;
import net.minecraft.block.state.property.SlabType;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.Items;
import net.minecraft.resource.Identifier;
import net.minecraft.state.property.Property;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.gen.loot.LootContext;
import net.minecraft.world.gen.loot.LootPool;
import net.minecraft.world.gen.loot.LootTable;
import net.minecraft.world.gen.loot.RandomNumberBounds;
import net.minecraft.world.gen.loot.conditions.EntityPropertiesCondition;
import net.minecraft.world.gen.loot.conditions.RandomChanceCondition;
import net.minecraft.world.gen.loot.entries.ItemLootEntry;
import net.minecraft.world.gen.loot.entries.LootPoolEntry;
import net.minecraft.world.gen.loot.functions.SetCountFunction;
import net.minecraft.world.gen.loot.properties.LootEntityProperty;

public class C_63583284 implements Consumer<BiConsumer<Identifier, LootTable.C_96647086>> {
    private static final LootEntityProperty.C_99902508 f_23903660 = C_31771603.m_46056789(
        ItemPredicate.Builder.item().m_72064536(new EnchantmentPredicate(Enchantments.SILK_TOUCH, NumberPredicate.Ints.ofAtLeast(1)))
    );
    private static final LootEntityProperty.C_99902508 f_34952289 = f_23903660.m_01016753();
    private static final LootEntityProperty.C_99902508 f_39409500 = C_31771603.m_46056789(ItemPredicate.Builder.item().of(Items.SHEARS));
    private static final LootEntityProperty.C_99902508 f_03235127 = f_39409500.m_48750296(f_23903660);
    private static final LootEntityProperty.C_99902508 f_98092146 = f_03235127.m_01016753();
    private static final Set<Item> f_90782060 = Stream.of(
            Blocks.DRAGON_EGG,
            Blocks.BEACON,
            Blocks.CONDUIT,
            Blocks.SKELETON_SKULL,
            Blocks.WITHER_SKELETON_SKULL,
            Blocks.PLAYER_HEAD,
            Blocks.ZOMBIE_HEAD,
            Blocks.CREEPER_HEAD,
            Blocks.DRAGON_HEAD,
            Blocks.SHULKER_BOX,
            Blocks.BLACK_SHULKER_BOX,
            Blocks.BLUE_SHULKER_BOX,
            Blocks.BROWN_SHULKER_BOX,
            Blocks.CYAN_SHULKER_BOX,
            Blocks.GRAY_SHULKER_BOX,
            Blocks.GREEN_SHULKER_BOX,
            Blocks.LIGHT_BLUE_SHULKER_BOX,
            Blocks.SILVER_SHULKER_BOX,
            Blocks.LIME_SHULKER_BOX,
            Blocks.MAGENTA_SHULKER_BOX,
            Blocks.ORANGE_SHULKER_BOX,
            Blocks.PINK_SHULKER_BOX,
            Blocks.PURPLE_SHULKER_BOX,
            Blocks.RED_SHULKER_BOX,
            Blocks.WHITE_SHULKER_BOX,
            Blocks.YELLOW_SHULKER_BOX
        )
        .map(ItemLike::asItem)
        .collect(ImmutableSet.toImmutableSet());
    private static final float[] f_06281639 = new float[]{0.05F, 0.0625F, 0.083333336F, 0.1F};
    private static final float[] f_69099381 = new float[]{0.025F, 0.027777778F, 0.03125F, 0.041666668F, 0.1F};

    private static <T> T m_93288758(ItemLike itemLike, C_53726905<T> c_53726905) {
        return !f_90782060.contains(itemLike.asItem()) ? c_53726905.m_09443759(C_74391760.m_47290374()) : c_53726905.m_97486607();
    }

    private static <T> T m_73059353(ItemLike itemLike, C_54245947<T> c_54245947) {
        return !f_90782060.contains(itemLike.asItem()) ? c_54245947.m_46216094(C_54551586.m_49659609()) : c_54245947.m_97486607();
    }

    private static LootTable.C_96647086 m_89014379(ItemLike itemLike) {
        return LootTable.m_10529673()
            .m_97892346(m_73059353(itemLike, LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(itemLike))));
    }

    private static LootTable.C_96647086 m_16781713(Block block, LootEntityProperty.C_99902508 c_99902508, LootPoolEntry.C_09689338<?> c_09689338) {
        return LootTable.m_10529673()
            .m_97892346(
                LootPool.m_03575317()
                    .m_57867773(C_47931295.m_03945948(1))
                    .m_37024736(ItemLootEntry.m_01509896(block).m_38904160(c_99902508).m_54230100(c_09689338))
            );
    }

    private static LootTable.C_96647086 m_89803343(Block block, LootPoolEntry.C_09689338<?> c_09689338) {
        return m_16781713(block, f_23903660, c_09689338);
    }

    private static LootTable.C_96647086 m_44196159(Block block, LootPoolEntry.C_09689338<?> c_09689338) {
        return m_16781713(block, f_39409500, c_09689338);
    }

    private static LootTable.C_96647086 m_84478768(Block block, LootPoolEntry.C_09689338<?> c_09689338) {
        return m_16781713(block, f_03235127, c_09689338);
    }

    private static LootTable.C_96647086 m_14564750(Block block, ItemLike itemLike) {
        return m_89803343(block, (LootPoolEntry.C_09689338<?>)m_73059353(block, ItemLootEntry.m_01509896(itemLike)));
    }

    private static LootTable.C_96647086 m_11766088(ItemLike itemLike, C_31499326 c_31499326) {
        return LootTable.m_10529673()
            .m_97892346(
                LootPool.m_03575317()
                    .m_57867773(C_47931295.m_03945948(1))
                    .m_37024736(
                        (LootPoolEntry.C_09689338<?>)m_93288758(
                            itemLike, ItemLootEntry.m_01509896(itemLike).m_09421508(SetCountFunction.m_58223469(c_31499326))
                        )
                    )
            );
    }

    private static LootTable.C_96647086 m_07886919(Block block, ItemLike itemLike, C_31499326 c_31499326) {
        return m_89803343(
            block, (LootPoolEntry.C_09689338<?>)m_93288758(block, ItemLootEntry.m_01509896(itemLike).m_09421508(SetCountFunction.m_58223469(c_31499326)))
        );
    }

    private static LootTable.C_96647086 m_60841190(ItemLike itemLike) {
        return LootTable.m_10529673()
            .m_97892346(LootPool.m_03575317().m_23307571(f_23903660).m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(itemLike)));
    }

    private static LootTable.C_96647086 m_83281118(ItemLike itemLike) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    Blocks.FLOWER_POT, LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(Blocks.FLOWER_POT))
                )
            )
            .m_97892346(m_73059353(itemLike, LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(ItemLootEntry.m_01509896(itemLike))));
    }

    private static LootTable.C_96647086 m_26714110(Block block) {
        return LootTable.m_10529673()
            .m_97892346(
                LootPool.m_03575317()
                    .m_57867773(C_47931295.m_03945948(1))
                    .m_37024736(
                        (LootPoolEntry.C_09689338<?>)m_93288758(
                            block,
                            ItemLootEntry.m_01509896(block)
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_47931295.m_03945948(2))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(SlabBlock.HALF, SlabType.DOUBLE))
                                )
                        )
                    )
            );
    }

    private static <T extends Comparable<T>> LootTable.C_96647086 m_34157653(Block block, Property<T> property, T comparable) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(block).m_38904160(C_15427523.m_71307589(block).m_40194519(property, comparable)))
                )
            );
    }

    private static LootTable.C_96647086 m_72231448(Block block) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(ItemLootEntry.m_01509896(block).m_09421508(C_55466442.m_07884428(C_55466442.C_56494535.BLOCK_ENTITY)))
                )
            );
    }

    private static LootTable.C_96647086 m_83566788(Block block, Identifier identifier) {
        return m_93288758(
            block, LootTable.m_10529673().m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_37024736(C_34512972.m_16447286(identifier)))
        );
    }

    private static LootTable.C_96647086 m_57540912(Block block) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(block)
                                .m_09421508(C_55466442.m_07884428(C_55466442.C_56494535.BLOCK_ENTITY))
                                .m_09421508(C_48880818.m_68876525().m_61680471(C_34512972.m_16447286(ShulkerBoxBlock.f_64302756)))
                        )
                )
            );
    }

    private static LootTable.C_96647086 m_20008481(Block block, Item item) {
        return m_89803343(
            block, (LootPoolEntry.C_09689338<?>)m_93288758(block, ItemLootEntry.m_01509896(item).m_09421508(C_89068746.m_34985938(Enchantments.FORTUNE)))
        );
    }

    private static LootTable.C_96647086 m_34059040(Block block, ItemLike itemLike) {
        return m_89803343(
            block,
            (LootPoolEntry.C_09689338<?>)m_93288758(
                block,
                ItemLootEntry.m_01509896(itemLike)
                    .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(-6.0F, 2.0F)))
                    .m_09421508(C_18321779.m_01519936(C_41147915.m_77315725(0)))
            )
        );
    }

    private static LootTable.C_96647086 m_58658556(Block block) {
        return m_44196159(
            block,
            (LootPoolEntry.C_09689338<?>)m_93288758(
                block,
                ItemLootEntry.m_01509896(Items.WHEAT_SEEDS)
                    .m_38904160(RandomChanceCondition.m_73861721(0.125F))
                    .m_09421508(C_89068746.m_88071939(Enchantments.FORTUNE, 2))
            )
        );
    }

    private static LootTable.C_96647086 m_03890930(Block block, Item item) {
        return LootTable.m_10529673()
            .m_97892346(
                m_93288758(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(item)
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.06666667F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 0))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.13333334F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 1))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.2F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 2))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.26666668F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 3))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.33333334F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 4))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.4F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 5))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.46666667F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 6))
                                )
                                .m_09421508(
                                    SetCountFunction.m_58223469(C_76037924.m_18793891(3, 0.53333336F))
                                        .m_40608284(C_15427523.m_71307589(block).m_40194519(StemBlock.AGE, 7))
                                )
                        )
                )
            );
    }

    private static LootTable.C_96647086 m_53307033(ItemLike itemLike) {
        return LootTable.m_10529673()
            .m_97892346(LootPool.m_03575317().m_57867773(C_47931295.m_03945948(1)).m_23307571(f_39409500).m_37024736(ItemLootEntry.m_01509896(itemLike)));
    }

    private static LootTable.C_96647086 m_06233480(Block block, Block block2, float... fs) {
        return m_84478768(
                block, ((C_45632107.C_52270626)m_73059353(block, ItemLootEntry.m_01509896(block2))).m_38904160(C_52452108.m_74529658(Enchantments.FORTUNE, fs))
            )
            .m_97892346(
                LootPool.m_03575317()
                    .m_57867773(C_47931295.m_03945948(1))
                    .m_23307571(f_98092146)
                    .m_37024736(
                        ((C_45632107.C_52270626)m_93288758(
                                block, ItemLootEntry.m_01509896(Items.STICK).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2)))
                            ))
                            .m_38904160(C_52452108.m_74529658(Enchantments.FORTUNE, 0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F))
                    )
            );
    }

    private static LootTable.C_96647086 m_00071090(Block block, Block block2, float... fs) {
        return m_06233480(block, block2, fs)
            .m_97892346(
                LootPool.m_03575317()
                    .m_57867773(C_47931295.m_03945948(1))
                    .m_23307571(f_98092146)
                    .m_37024736(
                        ((C_45632107.C_52270626)m_73059353(block, ItemLootEntry.m_01509896(Items.APPLE)))
                            .m_38904160(C_52452108.m_74529658(Enchantments.FORTUNE, 0.005F, 0.0055555557F, 0.00625F, 0.008333334F, 0.025F))
                    )
            );
    }

    private static LootTable.C_96647086 m_34296225(Block block, Item item, Item item2, LootEntityProperty.C_99902508 c_99902508) {
        return m_93288758(
            block,
            LootTable.m_10529673()
                .m_97892346(LootPool.m_03575317().m_37024736(ItemLootEntry.m_01509896(item).m_38904160(c_99902508).m_54230100(ItemLootEntry.m_01509896(item2))))
                .m_97892346(
                    LootPool.m_03575317()
                        .m_23307571(c_99902508)
                        .m_37024736(ItemLootEntry.m_01509896(item2).m_09421508(C_89068746.m_22116478(Enchantments.FORTUNE, 0.5714286F, 3)))
                )
        );
    }

    public static LootTable.C_96647086 m_86247022() {
        return LootTable.m_10529673();
    }

    public void accept(BiConsumer<Identifier, LootTable.C_96647086> biConsumer) {
        biConsumer.accept(BuiltInLootTables.GRANITE_BLOCK, m_89014379(Blocks.GRANITE));
        biConsumer.accept(BuiltInLootTables.POLISHED_GRANITE_BLOCK, m_89014379(Blocks.POLISHED_GRANITE));
        biConsumer.accept(BuiltInLootTables.DIORITE_BLOCK, m_89014379(Blocks.DIORITE));
        biConsumer.accept(BuiltInLootTables.POLISHED_DIORITE_BLOCK, m_89014379(Blocks.POLISHED_DIORITE));
        biConsumer.accept(BuiltInLootTables.ANDESITE_BLOCK, m_89014379(Blocks.ANDESITE));
        biConsumer.accept(BuiltInLootTables.POLISHED_ANDESITE_BLOCK, m_89014379(Blocks.POLISHED_ANDESITE));
        biConsumer.accept(BuiltInLootTables.DIRT_BLOCK, m_89014379(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.COARSE_DIRT_BLOCK, m_89014379(Blocks.COARSE_DIRT));
        biConsumer.accept(BuiltInLootTables.COBBLESTONE_BLOCK, m_89014379(Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.OAK_PLANKS_BLOCK, m_89014379(Blocks.OAK_PLANKS));
        biConsumer.accept(BuiltInLootTables.SPRUCE_PLANKS_BLOCK, m_89014379(Blocks.SPRUCE_PLANKS));
        biConsumer.accept(BuiltInLootTables.BIRCH_PLANKS_BLOCK, m_89014379(Blocks.BIRCH_PLANKS));
        biConsumer.accept(BuiltInLootTables.JUNGLE_PLANKS_BLOCK, m_89014379(Blocks.JUNGLE_PLANKS));
        biConsumer.accept(BuiltInLootTables.ACACIA_PLANKS_BLOCK, m_89014379(Blocks.ACACIA_PLANKS));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_PLANKS_BLOCK, m_89014379(Blocks.DARK_OAK_PLANKS));
        biConsumer.accept(BuiltInLootTables.OAK_SAPLING_BLOCK, m_89014379(Blocks.OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.SPRUCE_SAPLING_BLOCK, m_89014379(Blocks.ALL));
        biConsumer.accept(BuiltInLootTables.BIRCH_SAPLING_BLOCK, m_89014379(Blocks.BIRCH_SAPLING));
        biConsumer.accept(BuiltInLootTables.JUNGLE_SAPLING_BLOCK, m_89014379(Blocks.JUNGLE_SAPLING));
        biConsumer.accept(BuiltInLootTables.ACACIA_SAPLING_BLOCK, m_89014379(Blocks.ACACIA_SAPLING));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_SAPLING_BLOCK, m_89014379(Blocks.DARK_OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.SAND_BLOCK, m_89014379(Blocks.SAND));
        biConsumer.accept(BuiltInLootTables.RED_SAND_BLOCK, m_89014379(Blocks.RED_SAND));
        biConsumer.accept(BuiltInLootTables.GOLD_ORE_BLOCK, m_89014379(Blocks.GOLD_ORE));
        biConsumer.accept(BuiltInLootTables.IRON_ORE_BLOCK, m_89014379(Blocks.IRON_ORE));
        biConsumer.accept(BuiltInLootTables.OAK_LOG_BLOCK, m_89014379(Blocks.OAK_LOG));
        biConsumer.accept(BuiltInLootTables.SPRUCE_LOG_BLOCK, m_89014379(Blocks.SPRUCE_LOG));
        biConsumer.accept(BuiltInLootTables.BIRCH_LOG_BLOCK, m_89014379(Blocks.BIRCH_LOG));
        biConsumer.accept(BuiltInLootTables.JUNGLE_LOG_BLOCK, m_89014379(Blocks.JUNGLE_LOG));
        biConsumer.accept(BuiltInLootTables.ACACIA_LOG_BLOCK, m_89014379(Blocks.ACACIA_LOG));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_LOG_BLOCK, m_89014379(Blocks.DARK_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_SPRUCE_LOG_BLOCK, m_89014379(Blocks.STRIPPED_SPRUCE_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_BIRCH_LOG_BLOCK, m_89014379(Blocks.STRIPPED_BIRCH_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_JUNGLE_LOG_BLOCK, m_89014379(Blocks.STRIPPED_JUNGLE_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_ACACIA_LOG_BLOCK, m_89014379(Blocks.STRIPPED_ACACIA_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_DARK_OAK_LOG_BLOCK, m_89014379(Blocks.STRIPPED_DARK_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.STRIPPED_OAK_LOG_BLOCK, m_89014379(Blocks.STRIPPED_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.OAK_WOOD_BLOCK, m_89014379(Blocks.OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.SPRUCE_WOOD_BLOCK, m_89014379(Blocks.SPRUCE_WOOD));
        biConsumer.accept(BuiltInLootTables.BIRCH_WOOD_BLOCK, m_89014379(Blocks.BIRCH_WOOD));
        biConsumer.accept(BuiltInLootTables.JUNGLE_WOOD_BLOCK, m_89014379(Blocks.JUNGLE_WOOD));
        biConsumer.accept(BuiltInLootTables.ACACIA_WOOD_BLOCK, m_89014379(Blocks.ACACIA_WOOD));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_WOOD_BLOCK, m_89014379(Blocks.DARK_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_OAK_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_SPRUCE_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_SPRUCE_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_BIRCH_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_BIRCH_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_JUNGLE_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_JUNGLE_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_ACACIA_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_ACACIA_WOOD));
        biConsumer.accept(BuiltInLootTables.STRIPPED_DARK_OAK_WOOD_BLOCK, m_89014379(Blocks.STRIPPED_DARK_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.SPONGE_BLOCK, m_89014379(Blocks.SPONGE));
        biConsumer.accept(BuiltInLootTables.WET_SPONGE_BLOCK, m_89014379(Blocks.WET_SPONGE));
        biConsumer.accept(BuiltInLootTables.LAPIS_BLOCK_BLOCK, m_89014379(Blocks.LAPIS_BLOCK));
        biConsumer.accept(BuiltInLootTables.SANDSTONE_BLOCK, m_89014379(Blocks.SANDSTONE));
        biConsumer.accept(BuiltInLootTables.CHISELED_SANDSTONE_BLOCK, m_89014379(Blocks.CHISELED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.CUT_SANDSTONE_BLOCK, m_89014379(Blocks.CUT_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.NOTE_BLOCK_BLOCK, m_89014379(Blocks.NOTE_BLOCK));
        biConsumer.accept(BuiltInLootTables.POWERED_RAIL_BLOCK, m_89014379(Blocks.POWERED_RAIL));
        biConsumer.accept(BuiltInLootTables.DETECTOR_RAIL_BLOCK, m_89014379(Blocks.DETECTOR_RAIL));
        biConsumer.accept(BuiltInLootTables.STICKY_PISTON_BLOCK, m_89014379(Blocks.STICKY_PISTON));
        biConsumer.accept(BuiltInLootTables.PISTON_BLOCK, m_89014379(Blocks.PISTON));
        biConsumer.accept(BuiltInLootTables.WHITE_WOOL_BLOCK, m_89014379(Blocks.WHITE_WOOL));
        biConsumer.accept(BuiltInLootTables.ORANGE_WOOL_BLOCK, m_89014379(Blocks.ORANGE_WOOL));
        biConsumer.accept(BuiltInLootTables.MAGENTA_WOOL_BLOCK, m_89014379(Blocks.MAGENTA_WOOL));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_WOOL_BLOCK, m_89014379(Blocks.LIGHT_BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.YELLOW_WOOL_BLOCK, m_89014379(Blocks.YELLOW_WOOL));
        biConsumer.accept(BuiltInLootTables.LIME_WOOL_BLOCK, m_89014379(Blocks.LIME_WOOL));
        biConsumer.accept(BuiltInLootTables.PINK_WOOL_BLOCK, m_89014379(Blocks.PINK_WOOL));
        biConsumer.accept(BuiltInLootTables.GRAY_WOOL_BLOCK, m_89014379(Blocks.GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_WOOL_BLOCK, m_89014379(Blocks.LIGHT_GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.CYAN_WOOL_BLOCK, m_89014379(Blocks.CYAN_WOOL));
        biConsumer.accept(BuiltInLootTables.PURPLE_WOOL_BLOCK, m_89014379(Blocks.PURPLE_WOOL));
        biConsumer.accept(BuiltInLootTables.BLUE_WOOL_BLOCK, m_89014379(Blocks.BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.BROWN_WOOL_BLOCK, m_89014379(Blocks.BROWN_WOOL));
        biConsumer.accept(BuiltInLootTables.GREEN_WOOL_BLOCK, m_89014379(Blocks.GREEN_WOOL));
        biConsumer.accept(BuiltInLootTables.RED_WOOL_BLOCK, m_89014379(Blocks.RED_WOOL));
        biConsumer.accept(BuiltInLootTables.BLACK_WOOL_BLOCK, m_89014379(Blocks.BLACK_WOOL));
        biConsumer.accept(BuiltInLootTables.DANDELION_BLOCK, m_89014379(Blocks.DANDELION));
        biConsumer.accept(BuiltInLootTables.POPPY_BLOCK, m_89014379(Blocks.POPPY));
        biConsumer.accept(BuiltInLootTables.BLUE_ORCHID_BLOCK, m_89014379(Blocks.BLUE_ORCHID));
        biConsumer.accept(BuiltInLootTables.ALLIUM_BLOCK, m_89014379(Blocks.ALLIUM));
        biConsumer.accept(BuiltInLootTables.AZURE_BLUET_BLOCK, m_89014379(Blocks.AZURE_BLUET));
        biConsumer.accept(BuiltInLootTables.RED_TULIP_BLOCK, m_89014379(Blocks.RED_TULIP));
        biConsumer.accept(BuiltInLootTables.ORANGE_TULIP_BLOCK, m_89014379(Blocks.ORANGE_TULIP));
        biConsumer.accept(BuiltInLootTables.WHITE_TULIP_BLOCK, m_89014379(Blocks.WHITE_TULIP));
        biConsumer.accept(BuiltInLootTables.PINK_TULIP_BLOCK, m_89014379(Blocks.PINK_TULIP));
        biConsumer.accept(BuiltInLootTables.OXEYE_DAISY_BLOCK, m_89014379(Blocks.OXEYE_DAISY));
        biConsumer.accept(BuiltInLootTables.CORNFLOWER_BLOCK, m_89014379(Blocks.CORNFLOWER));
        biConsumer.accept(BuiltInLootTables.WITHER_ROSE_BLOCK, m_89014379(Blocks.WITHER_ROSE));
        biConsumer.accept(BuiltInLootTables.LILY_OF_THE_VALLEY_BLOCK, m_89014379(Blocks.LILY_OF_THE_VALLEY));
        biConsumer.accept(BuiltInLootTables.BROWN_MUSHROOM_BLOCK, m_89014379(Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.RED_MUSHROOM_BLOCK, m_89014379(Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.GOLD_BLOCK_BLOCK, m_89014379(Blocks.GOLD_BLOCK));
        biConsumer.accept(BuiltInLootTables.IRON_BLOCK_BLOCK, m_89014379(Blocks.IRON_BLOCK));
        biConsumer.accept(BuiltInLootTables.BRICKS_BLOCK, m_89014379(Blocks.BRICKS));
        biConsumer.accept(BuiltInLootTables.MOSSY_COBBLESTONE_BLOCK, m_89014379(Blocks.MOSSY_COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.OBSIDIAN_BLOCK, m_89014379(Blocks.OBSIDIAN));
        biConsumer.accept(BuiltInLootTables.TORCH_BLOCK, m_89014379(Blocks.TORCH));
        biConsumer.accept(BuiltInLootTables.OAK_STAIRS_BLOCK, m_89014379(Blocks.OAK_STAIRS));
        biConsumer.accept(BuiltInLootTables.REDSTONE_WIRE_BLOCK, m_89014379(Blocks.REDSTONE_WIRE));
        biConsumer.accept(BuiltInLootTables.DIAMOND_BLOCK_BLOCK, m_89014379(Blocks.DIAMOND_BLOCK));
        biConsumer.accept(BuiltInLootTables.CRAFTING_TABLE_BLOCK, m_89014379(Blocks.CRAFTING_TABLE));
        biConsumer.accept(BuiltInLootTables.OAK_SIGN_BLOCK, m_89014379(Blocks.OAK_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.SPRUCE_SIGN_BLOCK, m_89014379(Blocks.SPRUCE_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.BIRCH_SIGN_BLOCK, m_89014379(Blocks.BIRCH_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.ACACIA_SIGN_BLOCK, m_89014379(Blocks.ACACIA_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.JUNGLE_SIGN_BLOCK, m_89014379(Blocks.JUNGLE_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_SIGN_BLOCK, m_89014379(Blocks.DARK_OAK_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.LADDER_BLOCK, m_89014379(Blocks.LADDER));
        biConsumer.accept(BuiltInLootTables.RAIL_BLOCK, m_89014379(Blocks.RAIL));
        biConsumer.accept(BuiltInLootTables.COBBLESTONE_STAIRS_BLOCK, m_89014379(Blocks.COBBLESTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.LEVER_BLOCK, m_89014379(Blocks.LEVER));
        biConsumer.accept(BuiltInLootTables.STONE_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.STONE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.OAK_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.OAK_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.SPRUCE_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.SPRUCE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.BIRCH_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.BIRCH_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.JUNGLE_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.JUNGLE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.ACACIA_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.ACACIA_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.DARK_OAK_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.REDSTONE_TORCH_BLOCK, m_89014379(Blocks.REDSTONE_TORCH));
        biConsumer.accept(BuiltInLootTables.STONE_BUTTON_BLOCK, m_89014379(Blocks.STONE_BUTTON));
        biConsumer.accept(BuiltInLootTables.CACTUS_BLOCK, m_89014379(Blocks.CACTUS));
        biConsumer.accept(BuiltInLootTables.SUGAR_CANE_BLOCK, m_89014379(Blocks.REEDS));
        biConsumer.accept(BuiltInLootTables.JUKEBOX_BLOCK, m_89014379(Blocks.JUKEBOX));
        biConsumer.accept(BuiltInLootTables.OAK_FENCE_BLOCK, m_89014379(Blocks.FENCE));
        biConsumer.accept(BuiltInLootTables.PUMPKIN_BLOCK, m_89014379(Blocks.PUMPKIN));
        biConsumer.accept(BuiltInLootTables.NETHERRACK_BLOCK, m_89014379(Blocks.NETHERRACK));
        biConsumer.accept(BuiltInLootTables.SOUL_SAND_BLOCK, m_89014379(Blocks.SOUL_SAND));
        biConsumer.accept(BuiltInLootTables.CARVED_PUMPKIN_BLOCK, m_89014379(Blocks.CARVED_PUMPKIN));
        biConsumer.accept(BuiltInLootTables.JACK_O_LANTERN_BLOCK, m_89014379(Blocks.LIT_PUMPKIN));
        biConsumer.accept(BuiltInLootTables.REPEATER_BLOCK, m_89014379(Blocks.REPEATER));
        biConsumer.accept(BuiltInLootTables.OAK_TRAPDOOR_BLOCK, m_89014379(Blocks.OAK_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.SPRUCE_TRAPDOOR_BLOCK, m_89014379(Blocks.SPRUCE_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.BIRCH_TRAPDOOR_BLOCK, m_89014379(Blocks.BIRCH_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.JUNGLE_TRAPDOOR_BLOCK, m_89014379(Blocks.JUNGLE_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.ACACIA_TRAPDOOR_BLOCK, m_89014379(Blocks.ACACIA_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_TRAPDOOR_BLOCK, m_89014379(Blocks.DARK_OAK_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.STONE_BRICKS_BLOCK, m_89014379(Blocks.STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.MOSSY_STONE_BRICKS_BLOCK, m_89014379(Blocks.MOSSY_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.CRACKED_STONE_BRICKS_BLOCK, m_89014379(Blocks.CRACKED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.CHISELED_STONE_BRICKS_BLOCK, m_89014379(Blocks.CHISELED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.IRON_BARS_BLOCK, m_89014379(Blocks.IRON_BARS));
        biConsumer.accept(BuiltInLootTables.OAK_FENCE_GATE_BLOCK, m_89014379(Blocks.FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.BRICK_STAIRS_BLOCK, m_89014379(Blocks.BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.STONE_BRICK_STAIRS_BLOCK, m_89014379(Blocks.STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.LILY_PAD_BLOCK, m_89014379(Blocks.LILY_PAD));
        biConsumer.accept(BuiltInLootTables.NETHER_BRICKS_BLOCK, m_89014379(Blocks.NETHER_BRICKS));
        biConsumer.accept(BuiltInLootTables.NETHER_BRICK_FENCE_BLOCK, m_89014379(Blocks.NETHER_BRICK_FENCE));
        biConsumer.accept(BuiltInLootTables.NETHER_BRICK_STAIRS_BLOCK, m_89014379(Blocks.NETHER_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.CAULDRON_BLOCK, m_89014379(Blocks.CAULDRON));
        biConsumer.accept(BuiltInLootTables.END_STONE_BLOCK, m_89014379(Blocks.END_STONE));
        biConsumer.accept(BuiltInLootTables.REDSTONE_LAMP_BLOCK, m_89014379(Blocks.REDSTONE_LAMP));
        biConsumer.accept(BuiltInLootTables.SANDSTONE_STAIRS_BLOCK, m_89014379(Blocks.SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.TRIPWIRE_HOOK_BLOCK, m_89014379(Blocks.TRIPWIRE_HOOK));
        biConsumer.accept(BuiltInLootTables.EMERALD_BLOCK_BLOCK, m_89014379(Blocks.EMERALD_BLOCK));
        biConsumer.accept(BuiltInLootTables.SPRUCE_STAIRS_BLOCK, m_89014379(Blocks.SPRUCE_STAIRS));
        biConsumer.accept(BuiltInLootTables.BIRCH_STAIRS_BLOCK, m_89014379(Blocks.BIRCH_STAIRS));
        biConsumer.accept(BuiltInLootTables.JUNGLE_STAIRS_BLOCK, m_89014379(Blocks.JUNGLE_STAIRS));
        biConsumer.accept(BuiltInLootTables.COBBLESTONE_WALL_BLOCK, m_89014379(Blocks.COBBLESTONE_WALL));
        biConsumer.accept(BuiltInLootTables.MOSSY_COBBLESTONE_WALL_BLOCK, m_89014379(Blocks.MOSSY_COBBLESTONE_WALL));
        biConsumer.accept(BuiltInLootTables.FLOWER_POT_BLOCK, m_89014379(Blocks.FLOWER_POT));
        biConsumer.accept(BuiltInLootTables.OAK_BUTTON_BLOCK, m_89014379(Blocks.OAK_BUTTON));
        biConsumer.accept(BuiltInLootTables.SPRUCE_BUTTON_BLOCK, m_89014379(Blocks.SPRUCE_BUTTON));
        biConsumer.accept(BuiltInLootTables.BIRCH_BUTTON_BLOCK, m_89014379(Blocks.BIRCH_BUTTON));
        biConsumer.accept(BuiltInLootTables.JUNGLE_BUTTON_BLOCK, m_89014379(Blocks.JUNGLE_BUTTON));
        biConsumer.accept(BuiltInLootTables.ACACIA_BUTTON_BLOCK, m_89014379(Blocks.ACACIA_BUTTON));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_BUTTON_BLOCK, m_89014379(Blocks.DARK_OAK_BUTTON));
        biConsumer.accept(BuiltInLootTables.SKELETON_SKULL_BLOCK, m_89014379(Blocks.SKELETON_SKULL));
        biConsumer.accept(BuiltInLootTables.WITHER_SKELETON_SKULL_BLOCK, m_89014379(Blocks.WITHER_SKELETON_SKULL));
        biConsumer.accept(BuiltInLootTables.ZOMBIE_HEAD_BLOCK, m_89014379(Blocks.ZOMBIE_HEAD));
        biConsumer.accept(BuiltInLootTables.CREEPER_HEAD_BLOCK, m_89014379(Blocks.CREEPER_HEAD));
        biConsumer.accept(BuiltInLootTables.DRAGON_HEAD_BLOCK, m_89014379(Blocks.DRAGON_HEAD));
        biConsumer.accept(BuiltInLootTables.ANVIL_BLOCK, m_89014379(Blocks.ANVIL));
        biConsumer.accept(BuiltInLootTables.CHIPPED_ANVIL_BLOCK, m_89014379(Blocks.CHIPPED_ANVIL));
        biConsumer.accept(BuiltInLootTables.DAMAGED_ANVIL_BLOCK, m_89014379(Blocks.DAMAGED_ANVIL));
        biConsumer.accept(BuiltInLootTables.LIGHT_WEIGHTED_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.HEAVY_WEIGHTED_PRESSURE_PLATE_BLOCK, m_89014379(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.COMPARATOR_BLOCK, m_89014379(Blocks.COMPARATOR));
        biConsumer.accept(BuiltInLootTables.DAYLIGHT_DETECTOR_BLOCK, m_89014379(Blocks.DAYLIGHT_DETECTOR));
        biConsumer.accept(BuiltInLootTables.REDSTONE_BLOCK_BLOCK, m_89014379(Blocks.REDSTONE_BLOCK));
        biConsumer.accept(BuiltInLootTables.QUARTZ_BLOCK_BLOCK, m_89014379(Blocks.QUARTZ_BLOCK));
        biConsumer.accept(BuiltInLootTables.CHISELED_QUARTZ_BLOCK_BLOCK, m_89014379(Blocks.CHISELED_QUARTZ_BLOCK));
        biConsumer.accept(BuiltInLootTables.QUARTZ_PILLAR_BLOCK, m_89014379(Blocks.QUARTZ_PILLAR));
        biConsumer.accept(BuiltInLootTables.QUARTZ_STAIRS_BLOCK, m_89014379(Blocks.QUARTZ_STAIRS));
        biConsumer.accept(BuiltInLootTables.ACTIVATOR_RAIL_BLOCK, m_89014379(Blocks.ACTIVATOR_RAIL));
        biConsumer.accept(BuiltInLootTables.WHITE_TERRACOTTA_BLOCK, m_89014379(Blocks.WHITE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.ORANGE_TERRACOTTA_BLOCK, m_89014379(Blocks.ORANGE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.MAGENTA_TERRACOTTA_BLOCK, m_89014379(Blocks.MAGENTA_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_TERRACOTTA_BLOCK, m_89014379(Blocks.LIGHT_BLUE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.YELLOW_TERRACOTTA_BLOCK, m_89014379(Blocks.YELLOW_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIME_TERRACOTTA_BLOCK, m_89014379(Blocks.LIME_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.PINK_TERRACOTTA_BLOCK, m_89014379(Blocks.PINK_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.GRAY_TERRACOTTA_BLOCK, m_89014379(Blocks.GRAY_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_TERRACOTTA_BLOCK, m_89014379(Blocks.LIGHT_GRAY_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.CYAN_TERRACOTTA_BLOCK, m_89014379(Blocks.CYAN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.PURPLE_TERRACOTTA_BLOCK, m_89014379(Blocks.PURPLE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BLUE_TERRACOTTA_BLOCK, m_89014379(Blocks.BLUE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BROWN_TERRACOTTA_BLOCK, m_89014379(Blocks.BROWN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.GREEN_TERRACOTTA_BLOCK, m_89014379(Blocks.GREEN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.RED_TERRACOTTA_BLOCK, m_89014379(Blocks.RED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BLACK_TERRACOTTA_BLOCK, m_89014379(Blocks.BLACK_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.ACACIA_STAIRS_BLOCK, m_89014379(Blocks.ACACIA_STAIRS));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_STAIRS_BLOCK, m_89014379(Blocks.DARK_OAK_STAIRS));
        biConsumer.accept(BuiltInLootTables.SLIME_BLOCK_BLOCK, m_89014379(Blocks.SLIME));
        biConsumer.accept(BuiltInLootTables.IRON_TRAPDOOR_BLOCK, m_89014379(Blocks.IRON_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_BLOCK, m_89014379(Blocks.PRISMARINE));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_BRICKS_BLOCK, m_89014379(Blocks.PRISMARINE_BRICKS));
        biConsumer.accept(BuiltInLootTables.DARK_PRISMARINE_BLOCK, m_89014379(Blocks.DARK_PRISMARINE));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_STAIRS_BLOCK, m_89014379(Blocks.PRISMARINE_STAIRS));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_BRICK_STAIRS_BLOCK, m_89014379(Blocks.PRISMARINE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.DARK_PRISMARINE_STAIRS_BLOCK, m_89014379(Blocks.DARK_PRISMARINE_STAIRS));
        biConsumer.accept(BuiltInLootTables.HAY_BLOCK_BLOCK, m_89014379(Blocks.HAY));
        biConsumer.accept(BuiltInLootTables.WHITE_CARPET_BLOCK, m_89014379(Blocks.WHITE_CARPET));
        biConsumer.accept(BuiltInLootTables.ORANGE_CARPET_BLOCK, m_89014379(Blocks.ORANGE_CARPET));
        biConsumer.accept(BuiltInLootTables.MAGENTA_CARPET_BLOCK, m_89014379(Blocks.MAGENTA_CARPET));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_CARPET_BLOCK, m_89014379(Blocks.LIGHT_BLUE_CARPET));
        biConsumer.accept(BuiltInLootTables.YELLOW_CARPET_BLOCK, m_89014379(Blocks.YELLOW_CARPET));
        biConsumer.accept(BuiltInLootTables.LIME_CARPET_BLOCK, m_89014379(Blocks.LIME_CARPET));
        biConsumer.accept(BuiltInLootTables.PINK_CARPET_BLOCK, m_89014379(Blocks.PINK_CARPET));
        biConsumer.accept(BuiltInLootTables.GRAY_CARPET_BLOCK, m_89014379(Blocks.GRAY_CARPET));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_CARPET_BLOCK, m_89014379(Blocks.LIGHT_GRAY_CARPET));
        biConsumer.accept(BuiltInLootTables.CYAN_CARPET_BLOCK, m_89014379(Blocks.CYAN_CARPET));
        biConsumer.accept(BuiltInLootTables.PURPLE_CARPET_BLOCK, m_89014379(Blocks.PURPLE_CARPET));
        biConsumer.accept(BuiltInLootTables.BLUE_CARPET_BLOCK, m_89014379(Blocks.BLUE_CARPET));
        biConsumer.accept(BuiltInLootTables.BROWN_CARPET_BLOCK, m_89014379(Blocks.BROWN_CARPET));
        biConsumer.accept(BuiltInLootTables.GREEN_CARPET_BLOCK, m_89014379(Blocks.GREEN_CARPET));
        biConsumer.accept(BuiltInLootTables.RED_CARPET_BLOCK, m_89014379(Blocks.RED_CARPET));
        biConsumer.accept(BuiltInLootTables.BLACK_CARPET_BLOCK, m_89014379(Blocks.BLACK_CARPET));
        biConsumer.accept(BuiltInLootTables.TERRACOTTA_BLOCK, m_89014379(Blocks.HARDENED_CLAY));
        biConsumer.accept(BuiltInLootTables.COAL_BLOCK_BLOCK, m_89014379(Blocks.COAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.RED_SANDSTONE_BLOCK, m_89014379(Blocks.RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.CHISELED_RED_SANDSTONE_BLOCK, m_89014379(Blocks.CHISELED_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.CUT_RED_SANDSTONE_BLOCK, m_89014379(Blocks.CUT_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.RED_SANDSTONE_STAIRS_BLOCK, m_89014379(Blocks.RED_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.SMOOTH_STONE_BLOCK, m_89014379(Blocks.SMOOTH_STONE));
        biConsumer.accept(BuiltInLootTables.SMOOTH_SANDSTONE_BLOCK, m_89014379(Blocks.SMOOTH_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.SMOOTH_QUARTZ_BLOCK, m_89014379(Blocks.SMOOTH_QUARTZ));
        biConsumer.accept(BuiltInLootTables.SMOOTH_RED_SANDSTONE_BLOCK, m_89014379(Blocks.SMOOTH_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.SPRUCE_FENCE_GATE_BLOCK, m_89014379(Blocks.SPRUCE_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.BIRCH_FENCE_GATE_BLOCK, m_89014379(Blocks.BIRCH_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.JUNGLE_FENCE_GATE_BLOCK, m_89014379(Blocks.JUNGLE_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.ACACIA_FENCE_GATE_BLOCK, m_89014379(Blocks.ACACIA_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_FENCE_GATE_BLOCK, m_89014379(Blocks.DARK_OAK_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.SPRUCE_FENCE_BLOCK, m_89014379(Blocks.SPRUCE_FENCE));
        biConsumer.accept(BuiltInLootTables.BIRCH_FENCE_BLOCK, m_89014379(Blocks.BIRCH_FENCE));
        biConsumer.accept(BuiltInLootTables.JUNGLE_FENCE_BLOCK, m_89014379(Blocks.JUNGLE_FENCE));
        biConsumer.accept(BuiltInLootTables.ACACIA_FENCE_BLOCK, m_89014379(Blocks.ACACIA_FENCE));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_FENCE_BLOCK, m_89014379(Blocks.DARK_OAK_FENCE));
        biConsumer.accept(BuiltInLootTables.END_ROD_BLOCK, m_89014379(Blocks.END_ROD));
        biConsumer.accept(BuiltInLootTables.PURPUR_BLOCK_BLOCK, m_89014379(Blocks.PURPUR_BLOCK));
        biConsumer.accept(BuiltInLootTables.PURPUR_PILLAR_BLOCK, m_89014379(Blocks.PURPUR_PILLAR));
        biConsumer.accept(BuiltInLootTables.PURPUR_STAIRS_BLOCK, m_89014379(Blocks.PURPUR_STAIRS));
        biConsumer.accept(BuiltInLootTables.END_STONE_BRICKS_BLOCK, m_89014379(Blocks.END_BRICKS));
        biConsumer.accept(BuiltInLootTables.MAGMA_BLOCK_BLOCK, m_89014379(Blocks.MAGMA));
        biConsumer.accept(BuiltInLootTables.NETHER_WART_BLOCK_BLOCK, m_89014379(Blocks.NETHER_WART_BLOCK));
        biConsumer.accept(BuiltInLootTables.RED_NETHER_BRICKS_BLOCK, m_89014379(Blocks.RED_NETHER_BRICK));
        biConsumer.accept(BuiltInLootTables.BONE_BLOCK_BLOCK, m_89014379(Blocks.BONE_BLOCK));
        biConsumer.accept(BuiltInLootTables.OBSERVER_BLOCK, m_89014379(Blocks.OBSERVER));
        biConsumer.accept(BuiltInLootTables.WHITE_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.WHITE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.ORANGE_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.ORANGE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.MAGENTA_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.MAGENTA_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.YELLOW_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.YELLOW_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIME_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.LIME_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.PINK_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.PINK_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.GRAY_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.GRAY_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.SILVER_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.CYAN_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.CYAN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.PURPLE_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.PURPLE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BLUE_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.BLUE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BROWN_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.BROWN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.GREEN_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.GREEN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.RED_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.RED_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.BLACK_GLAZED_TERRACOTTA_BLOCK, m_89014379(Blocks.BLACK_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.WHITE_CONCRETE_BLOCK, m_89014379(Blocks.WHITE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.ORANGE_CONCRETE_BLOCK, m_89014379(Blocks.ORANGE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.MAGENTA_CONCRETE_BLOCK, m_89014379(Blocks.MAGENTA_CONCRETE));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_CONCRETE_BLOCK, m_89014379(Blocks.LIGHT_BLUE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.YELLOW_CONCRETE_BLOCK, m_89014379(Blocks.YELLOW_CONCRETE));
        biConsumer.accept(BuiltInLootTables.LIME_CONCRETE_BLOCK, m_89014379(Blocks.LIME_CONCRETE));
        biConsumer.accept(BuiltInLootTables.PINK_CONCRETE_BLOCK, m_89014379(Blocks.PINK_CONCRETE));
        biConsumer.accept(BuiltInLootTables.GRAY_CONCRETE_BLOCK, m_89014379(Blocks.GRAY_CONCRETE));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_CONCRETE_BLOCK, m_89014379(Blocks.LIGHT_GRAY_CONCRETE));
        biConsumer.accept(BuiltInLootTables.CYAN_CONCRETE_BLOCK, m_89014379(Blocks.CYAN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.PURPLE_CONCRETE_BLOCK, m_89014379(Blocks.PURPLE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.BLUE_CONCRETE_BLOCK, m_89014379(Blocks.BLUE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.BROWN_CONCRETE_BLOCK, m_89014379(Blocks.BROWN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.GREEN_CONCRETE_BLOCK, m_89014379(Blocks.GREEN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.RED_CONCRETE_BLOCK, m_89014379(Blocks.RED_CONCRETE));
        biConsumer.accept(BuiltInLootTables.BLACK_CONCRETE_BLOCK, m_89014379(Blocks.BLACK_CONCRETE));
        biConsumer.accept(BuiltInLootTables.WHITE_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.WHITE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.ORANGE_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.ORANGE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.MAGENTA_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.MAGENTA_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.LIGHT_BLUE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.YELLOW_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.YELLOW_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.LIME_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.LIME_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.PINK_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.PINK_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.GRAY_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.GRAY_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.LIGHT_GRAY_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.CYAN_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.CYAN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.PURPLE_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.PURPLE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.BLUE_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.BLUE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.BROWN_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.BROWN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.GREEN_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.GREEN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.RED_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.RED_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.BLACK_CONCRETE_POWDER_BLOCK, m_89014379(Blocks.BLACK_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.KELP_BLOCK, m_89014379(Blocks.KELP));
        biConsumer.accept(BuiltInLootTables.DRIED_KELP_BLOCK_BLOCK, m_89014379(Blocks.DRIED_KELP_BLOCK));
        biConsumer.accept(BuiltInLootTables.DEAD_TUBE_CORAL_BLOCK_BLOCK, m_89014379(Blocks.DEAD_TUBE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.DEAD_BRAIN_CORAL_BLOCK_BLOCK, m_89014379(Blocks.DEAD_BRAIN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.DEAD_BUBBLE_CORAL_BLOCK_BLOCK, m_89014379(Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.DEAD_FIRE_CORAL_BLOCK_BLOCK, m_89014379(Blocks.DEAD_FIRE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.DEAD_HORN_CORAL_BLOCK_BLOCK, m_89014379(Blocks.DEAD_HORN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.CONDUIT_BLOCK, m_89014379(Blocks.CONDUIT));
        biConsumer.accept(BuiltInLootTables.DRAGON_EGG_BLOCK, m_89014379(Blocks.DRAGON_EGG));
        biConsumer.accept(BuiltInLootTables.BAMBOO_BLOCK, m_89014379(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.POLISHED_GRANITE_STAIRS_BLOCK, m_89014379(Blocks.POLISHED_GRANITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.SMOOTH_RED_SANDSTONE_STAIRS_BLOCK, m_89014379(Blocks.SMOOTH_RED_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.MOSSY_STONE_BRICK_STAIRS_BLOCK, m_89014379(Blocks.MOSSY_STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.POLISHED_DIORITE_STAIRS_BLOCK, m_89014379(Blocks.POLISHED_DIORITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.MOSSY_COBBLESTONE_STAIRS_BLOCK, m_89014379(Blocks.MOSSY_COBBLESTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.END_STONE_BRICK_STAIRS_BLOCK, m_89014379(Blocks.END_STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.STONE_STAIRS_BLOCK, m_89014379(Blocks.STONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.SMOOTH_SANDSTONE_STAIRS_BLOCK, m_89014379(Blocks.SMOOTH_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.SMOOTH_QUARTZ_STAIRS_BLOCK, m_89014379(Blocks.SMOOTH_QUARTZ_STAIRS));
        biConsumer.accept(BuiltInLootTables.GRANITE_STAIRS_BLOCK, m_89014379(Blocks.GRANITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.ANDESITE_STAIRS_BLOCK, m_89014379(Blocks.ANDESITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.RED_NETHER_BRICK_STAIRS_BLOCK, m_89014379(Blocks.RED_NETHER_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.POLISHED_ANDESITE_STAIRS_BLOCK, m_89014379(Blocks.POLISHED_ANDESITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.DIORITE_STAIRS_BLOCK, m_89014379(Blocks.DIORITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.BRICK_WALL_BLOCK, m_89014379(Blocks.BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_WALL_BLOCK, m_89014379(Blocks.PRISMARINE_WALL));
        biConsumer.accept(BuiltInLootTables.RED_SANDSTONE_WALL_BLOCK, m_89014379(Blocks.RED_SANDSTONE_WALL));
        biConsumer.accept(BuiltInLootTables.MOSSY_STONE_BRICK_WALL_BLOCK, m_89014379(Blocks.MOSSY_STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.GRANITE_WALL_BLOCK, m_89014379(Blocks.GRANITE_WALL));
        biConsumer.accept(BuiltInLootTables.STONE_BRICK_WALL_BLOCK, m_89014379(Blocks.STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.NETHER_BRICK_WALL_BLOCK, m_89014379(Blocks.NETHER_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.ANDESITE_WALL_BLOCK, m_89014379(Blocks.ANDESITE_WALL));
        biConsumer.accept(BuiltInLootTables.RED_NETHER_BRICK_WALL_BLOCK, m_89014379(Blocks.RED_NETHER_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.SANDSTONE_WALL_BLOCK, m_89014379(Blocks.SANDSTONE_WALL));
        biConsumer.accept(BuiltInLootTables.END_STONE_BRICK_WALL_BLOCK, m_89014379(Blocks.END_STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.DIORITE_WALL_BLOCK, m_89014379(Blocks.DIORITE_WALL));
        biConsumer.accept(BuiltInLootTables.LOOM_BLOCK, m_89014379(Blocks.LOOM));
        biConsumer.accept(BuiltInLootTables.FARMLAND_BLOCK, m_89014379(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.TRIPWIRE_BLOCK, m_89014379(Items.STRING));
        biConsumer.accept(BuiltInLootTables.GRASS_PATH_BLOCK, m_89014379(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.KELP_PLANT_BLOCK, m_89014379(Blocks.KELP));
        biConsumer.accept(BuiltInLootTables.BAMBOO_SAPLING_BLOCK, m_89014379(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.STONE_BLOCK, m_14564750(Blocks.STONE, Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.GRASS_BLOCK_BLOCK, m_14564750(Blocks.GRASS_BLOCK, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.PODZOL_BLOCK, m_14564750(Blocks.PODZOL, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.MYCELIUM_BLOCK, m_14564750(Blocks.MYCELIUM, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.TUBE_CORAL_BLOCK_BLOCK, m_14564750(Blocks.TUBE_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.BRAIN_CORAL_BLOCK_BLOCK, m_14564750(Blocks.BRAIN_CORAL_BLOCK, Blocks.DEAD_BRAIN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.BUBBLE_CORAL_BLOCK_BLOCK, m_14564750(Blocks.BUBBLE_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.FIRE_CORAL_BLOCK_BLOCK, m_14564750(Blocks.FIRE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.HORN_CORAL_BLOCK_BLOCK, m_14564750(Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.BOOKSHELF_BLOCK, m_07886919(Blocks.BOOKSHELF, Items.BOOK, C_47931295.m_03945948(3)));
        biConsumer.accept(BuiltInLootTables.CLAY_BLOCK, m_07886919(Blocks.CLAY, Items.CLAY_BALL, C_47931295.m_03945948(4)));
        biConsumer.accept(BuiltInLootTables.ENDER_CHEST_BLOCK, m_07886919(Blocks.ENDER_CHEST, Blocks.OBSIDIAN, C_47931295.m_03945948(8)));
        biConsumer.accept(BuiltInLootTables.SNOW_BLOCK_BLOCK, m_07886919(Blocks.SNOW, Items.SNOWBALL, C_47931295.m_03945948(4)));
        biConsumer.accept(BuiltInLootTables.CHORUS_PLANT_BLOCK, m_11766088(Items.CHORUS_FRUIT, RandomNumberBounds.between(0.0F, 1.0F)));
        biConsumer.accept(BuiltInLootTables.POTTED_OAK_SAPLING_BLOCK, m_83281118(Blocks.OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.POTTED_SPRUCE_SAPLING_BLOCK, m_83281118(Blocks.ALL));
        biConsumer.accept(BuiltInLootTables.POTTED_BIRCH_SAPLING_BLOCK, m_83281118(Blocks.BIRCH_SAPLING));
        biConsumer.accept(BuiltInLootTables.POTTED_JUNGLE_SAPLING_BLOCK, m_83281118(Blocks.JUNGLE_SAPLING));
        biConsumer.accept(BuiltInLootTables.POTTED_ACACIA_SAPLING_BLOCK, m_83281118(Blocks.ACACIA_SAPLING));
        biConsumer.accept(BuiltInLootTables.POTTED_DARK_OAK_SAPLING_BLOCK, m_83281118(Blocks.DARK_OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.POTTED_FERN_BLOCK, m_83281118(Blocks.FERN));
        biConsumer.accept(BuiltInLootTables.POTTED_DANDELION_BLOCK, m_83281118(Blocks.DANDELION));
        biConsumer.accept(BuiltInLootTables.POTTED_POPPY_BLOCK, m_83281118(Blocks.POPPY));
        biConsumer.accept(BuiltInLootTables.POTTED_BLUE_ORCHID_BLOCK, m_83281118(Blocks.BLUE_ORCHID));
        biConsumer.accept(BuiltInLootTables.POTTED_ALLIUM_BLOCK, m_83281118(Blocks.ALLIUM));
        biConsumer.accept(BuiltInLootTables.POTTED_AZURE_BLUET_BLOCK, m_83281118(Blocks.AZURE_BLUET));
        biConsumer.accept(BuiltInLootTables.POTTED_RED_TULIP_BLOCK, m_83281118(Blocks.RED_TULIP));
        biConsumer.accept(BuiltInLootTables.POTTED_ORANGE_TULIP_BLOCK, m_83281118(Blocks.ORANGE_TULIP));
        biConsumer.accept(BuiltInLootTables.POTTED_WHITE_TULIP_BLOCK, m_83281118(Blocks.WHITE_TULIP));
        biConsumer.accept(BuiltInLootTables.POTTED_PINK_TULIP_BLOCK, m_83281118(Blocks.PINK_TULIP));
        biConsumer.accept(BuiltInLootTables.POTTED_OXEYE_DAISY_BLOCK, m_83281118(Blocks.OXEYE_DAISY));
        biConsumer.accept(BuiltInLootTables.POTTED_CORNFLOWER_BLOCK, m_83281118(Blocks.CORNFLOWER));
        biConsumer.accept(BuiltInLootTables.POTTED_LILY_OF_THE_VALLEY_BLOCK, m_83281118(Blocks.LILY_OF_THE_VALLEY));
        biConsumer.accept(BuiltInLootTables.POTTED_WITHER_ROSE_BLOCK, m_83281118(Blocks.WITHER_ROSE));
        biConsumer.accept(BuiltInLootTables.POTTED_RED_MUSHROOM_BLOCK, m_83281118(Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.POTTED_BROWN_MUSHROOM_BLOCK, m_83281118(Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.POTTED_DEAD_BUSH_BLOCK, m_83281118(Blocks.DEADBUSH));
        biConsumer.accept(BuiltInLootTables.POTTED_CACTUS_BLOCK, m_83281118(Blocks.CACTUS));
        biConsumer.accept(BuiltInLootTables.POTTED_BAMBOO_BLOCK, m_83281118(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.ACACIA_SLAB_BLOCK, m_26714110(Blocks.ACACIA_SLAB));
        biConsumer.accept(BuiltInLootTables.BIRCH_SLAB_BLOCK, m_26714110(Blocks.BIRCH_SLAB));
        biConsumer.accept(BuiltInLootTables.BRICK_SLAB_BLOCK, m_26714110(Blocks.BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.COBBLESTONE_SLAB_BLOCK, m_26714110(Blocks.COBBLESTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_SLAB_BLOCK, m_26714110(Blocks.DARK_OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.DARK_PRISMARINE_SLAB_BLOCK, m_26714110(Blocks.DARK_PRISMARINE_SLAB));
        biConsumer.accept(BuiltInLootTables.JUNGLE_SLAB_BLOCK, m_26714110(Blocks.JUNGLE_SLAB));
        biConsumer.accept(BuiltInLootTables.NETHER_BRICK_SLAB_BLOCK, m_26714110(Blocks.NETHER_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.OAK_SLAB_BLOCK, m_26714110(Blocks.OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.PETRIFIED_OAK_SLAB_BLOCK, m_26714110(Blocks.PETRIFIED_OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_BRICK_SLAB_BLOCK, m_26714110(Blocks.PRISMARINE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.PRISMARINE_SLAB_BLOCK, m_26714110(Blocks.PRISMARINE_SLAB));
        biConsumer.accept(BuiltInLootTables.PURPUR_SLAB_BLOCK, m_26714110(Blocks.PURPUR_SLAB));
        biConsumer.accept(BuiltInLootTables.QUARTZ_SLAB_BLOCK, m_26714110(Blocks.QUARTZ_SLAB));
        biConsumer.accept(BuiltInLootTables.RED_SANDSTONE_SLAB_BLOCK, m_26714110(Blocks.RED_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.SANDSTONE_SLAB_BLOCK, m_26714110(Blocks.SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.SPRUCE_SLAB_BLOCK, m_26714110(Blocks.SPRUCE_SLAB));
        biConsumer.accept(BuiltInLootTables.STONE_BRICK_SLAB_BLOCK, m_26714110(Blocks.STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.STONE_SLAB_BLOCK, m_26714110(Blocks.STONE_SLAB));
        biConsumer.accept(BuiltInLootTables.SMOOTH_STONE_SLAB_BLOCK, m_26714110(Blocks.SMOOTH_STONE_SLAB));
        biConsumer.accept(BuiltInLootTables.POLISHED_GRANITE_SLAB_BLOCK, m_26714110(Blocks.POLISHED_GRANITE_SLAB));
        biConsumer.accept(BuiltInLootTables.SMOOTH_RED_SANDSTONE_SLAB_BLOCK, m_26714110(Blocks.SMOOTH_RED_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.MOSSY_STONE_BRICK_SLAB_BLOCK, m_26714110(Blocks.MOSSY_STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.POLISHED_DIORITE_SLAB_BLOCK, m_26714110(Blocks.POLISHED_DIORITE_SLAB));
        biConsumer.accept(BuiltInLootTables.MOSSY_COBBLESTONE_SLAB_BLOCK, m_26714110(Blocks.MOSSY_COBBLESTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.END_STONE_BRICK_SLAB_BLOCK, m_26714110(Blocks.END_STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.SMOOTH_SANDSTONE_SLAB_BLOCK, m_26714110(Blocks.SMOOTH_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.SMOOTH_QUARTZ_SLAB_BLOCK, m_26714110(Blocks.SMOOTH_QUARTZ_SLAB));
        biConsumer.accept(BuiltInLootTables.GRANITE_SLAB_BLOCK, m_26714110(Blocks.GRANITE_SLAB));
        biConsumer.accept(BuiltInLootTables.ANDESITE_SLAB_BLOCK, m_26714110(Blocks.ANDESITE_SLAB));
        biConsumer.accept(BuiltInLootTables.RED_NETHER_BRICK_SLAB_BLOCK, m_26714110(Blocks.RED_NETHER_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.POLISHED_ANDESITE_SLAB_BLOCK, m_26714110(Blocks.POLISHED_ANDESITE_SLAB));
        biConsumer.accept(BuiltInLootTables.DIORITE_SLAB_BLOCK, m_26714110(Blocks.DIORITE_SLAB));
        biConsumer.accept(BuiltInLootTables.ACACIA_DOOR_BLOCK, m_34157653(Blocks.ACACIA_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.BIRCH_DOOR_BLOCK, m_34157653(Blocks.BIRCH_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_DOOR_BLOCK, m_34157653(Blocks.DARK_OAK_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.IRON_DOOR_BLOCK, m_34157653(Blocks.IRON_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.JUNGLE_DOOR_BLOCK, m_34157653(Blocks.JUNGLE_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.OAK_DOOR_BLOCK, m_34157653(Blocks.WOODEN_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.SPRUCE_DOOR_BLOCK, m_34157653(Blocks.SPRUCE_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.BLACK_BED_BLOCK, m_34157653(Blocks.BLACK_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.BLUE_BED_BLOCK, m_34157653(Blocks.BLUE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.BROWN_BED_BLOCK, m_34157653(Blocks.BROWN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.CYAN_BED_BLOCK, m_34157653(Blocks.CYAN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.GRAY_BED_BLOCK, m_34157653(Blocks.GRAY_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.GREEN_BED_BLOCK, m_34157653(Blocks.GREEN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_BED_BLOCK, m_34157653(Blocks.LIGHT_BLUE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_BED_BLOCK, m_34157653(Blocks.LIGHT_GRAY_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.LIME_BED_BLOCK, m_34157653(Blocks.LIME_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.MAGENTA_BED_BLOCK, m_34157653(Blocks.MAGENTA_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.PURPLE_BED_BLOCK, m_34157653(Blocks.PURPLE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.ORANGE_BED_BLOCK, m_34157653(Blocks.ORANGE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.PINK_BED_BLOCK, m_34157653(Blocks.PINK_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.RED_BED_BLOCK, m_34157653(Blocks.RED_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.WHITE_BED_BLOCK, m_34157653(Blocks.WHITE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.YELLOW_BED_BLOCK, m_34157653(Blocks.YELLOW_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.LILAC_BLOCK, m_34157653(Blocks.LILAC, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.SUNFLOWER_BLOCK, m_34157653(Blocks.SUNFLOWER, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.PEONY_BLOCK, m_34157653(Blocks.PEONY, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.ROSE_BUSH_BLOCK, m_34157653(Blocks.ROSE_BUSH, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.TNT_BLOCK, m_34157653(Blocks.TNT, TntBlock.UNSTABLE, false));
        biConsumer.accept(
            BuiltInLootTables.COCOA_BLOCK,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            (LootPoolEntry.C_09689338<?>)m_93288758(
                                Blocks.COCOA,
                                ItemLootEntry.m_01509896(Items.COCOA_BEANS)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(3))
                                            .m_40608284(C_15427523.m_71307589(Blocks.COCOA).m_40194519(CocoaBlock.AGE, 2))
                                    )
                            )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SEA_PICKLE_BLOCK,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            (LootPoolEntry.C_09689338<?>)m_93288758(
                                Blocks.SEA_PICKLE,
                                ItemLootEntry.m_01509896(Blocks.SEA_PICKLE)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(2))
                                            .m_40608284(C_15427523.m_71307589(Blocks.SEA_PICKLE).m_40194519(SeaPickleBlock.PICKLES, 2))
                                    )
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(3))
                                            .m_40608284(C_15427523.m_71307589(Blocks.SEA_PICKLE).m_40194519(SeaPickleBlock.PICKLES, 3))
                                    )
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(4))
                                            .m_40608284(C_15427523.m_71307589(Blocks.SEA_PICKLE).m_40194519(SeaPickleBlock.PICKLES, 4))
                                    )
                            )
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.BEACON_BLOCK, m_72231448(Blocks.BEACON));
        biConsumer.accept(BuiltInLootTables.BREWING_STAND_BLOCK, m_72231448(Blocks.BREWING_STAND));
        biConsumer.accept(BuiltInLootTables.CHEST_BLOCK, m_72231448(Blocks.CHEST));
        biConsumer.accept(BuiltInLootTables.DISPENSER_BLOCK, m_72231448(Blocks.DISPENSER));
        biConsumer.accept(BuiltInLootTables.DROPPER_BLOCK, m_72231448(Blocks.DROPPER));
        biConsumer.accept(BuiltInLootTables.ENCHANTING_TABLE_BLOCK, m_72231448(Blocks.ENCHANTING_TABLE));
        biConsumer.accept(BuiltInLootTables.FURNACE_BLOCK, m_72231448(Blocks.FURNACE));
        biConsumer.accept(BuiltInLootTables.HOPPER_BLOCK, m_72231448(Blocks.HOPPER));
        biConsumer.accept(BuiltInLootTables.TRAPPED_CHEST_BLOCK, m_72231448(Blocks.TRAPPED_CHEST));
        biConsumer.accept(BuiltInLootTables.SMOKER_BLOCK, m_72231448(Blocks.SMOKER));
        biConsumer.accept(BuiltInLootTables.BLAST_FURNACE_BLOCK, m_72231448(Blocks.BLAST_FURNACE));
        biConsumer.accept(BuiltInLootTables.BARREL_BLOCK, m_72231448(Blocks.BARREL));
        biConsumer.accept(BuiltInLootTables.CARTOGRAPHY_TABLE_BLOCK, m_89014379(Blocks.CARTOGRAPHY_TABLE));
        biConsumer.accept(BuiltInLootTables.FLETCHING_TABLE_BLOCK, m_89014379(Blocks.FLETCHING_TABLE));
        biConsumer.accept(BuiltInLootTables.GRINDSTONE_BLOCK, m_89014379(Blocks.GRINDSTONE));
        biConsumer.accept(BuiltInLootTables.LECTERN_BLOCK, m_89014379(Blocks.LECTERN));
        biConsumer.accept(BuiltInLootTables.SMITHING_TABLE_BLOCK, m_89014379(Blocks.SMITHING_TABLE));
        biConsumer.accept(BuiltInLootTables.STONECUTTER_BLOCK, m_89014379(Blocks.STONECUTTER));
        biConsumer.accept(BuiltInLootTables.BELL_BLOCK, m_89014379(Blocks.BELL));
        biConsumer.accept(BuiltInLootTables.SHULKER_BOX_BLOCK, m_57540912(Blocks.SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.BLACK_SHULKER_BOX_BLOCK, m_57540912(Blocks.BLACK_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.BLUE_SHULKER_BOX_BLOCK, m_57540912(Blocks.BLUE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.BROWN_SHULKER_BOX_BLOCK, m_57540912(Blocks.BROWN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.CYAN_SHULKER_BOX_BLOCK, m_57540912(Blocks.CYAN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.GRAY_SHULKER_BOX_BLOCK, m_57540912(Blocks.GRAY_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.GREEN_SHULKER_BOX_BLOCK, m_57540912(Blocks.GREEN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_SHULKER_BOX_BLOCK, m_57540912(Blocks.LIGHT_BLUE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_SHULKER_BOX_BLOCK, m_57540912(Blocks.SILVER_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.LIME_SHULKER_BOX_BLOCK, m_57540912(Blocks.LIME_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.MAGENTA_SHULKER_BOX_BLOCK, m_57540912(Blocks.MAGENTA_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.ORANGE_SHULKER_BOX_BLOCK, m_57540912(Blocks.ORANGE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.PINK_SHULKER_BOX_BLOCK, m_57540912(Blocks.PINK_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.PURPLE_SHULKER_BOX_BLOCK, m_57540912(Blocks.PURPLE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.RED_SHULKER_BOX_BLOCK, m_57540912(Blocks.RED_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.WHITE_SHULKER_BOX_BLOCK, m_57540912(Blocks.WHITE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.YELLOW_SHULKER_BOX_BLOCK, m_57540912(Blocks.YELLOW_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.BLACK_BANNER_BLOCK, m_83566788(Blocks.BLACK_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.BLUE_BANNER_BLOCK, m_83566788(Blocks.BLUE_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.BROWN_BANNER_BLOCK, m_83566788(Blocks.BROWN_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.CYAN_BANNER_BLOCK, m_83566788(Blocks.CYAN_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.GRAY_BANNER_BLOCK, m_83566788(Blocks.GRAY_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.GREEN_BANNER_BLOCK, m_83566788(Blocks.GREEN_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_BANNER_BLOCK, m_83566788(Blocks.LIGHT_BLUE_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_BANNER_BLOCK, m_83566788(Blocks.LIGHT_GRAY_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.LIME_BANNER_BLOCK, m_83566788(Blocks.LIME_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.MAGENTA_BANNER_BLOCK, m_83566788(Blocks.MAGENTA_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.ORANGE_BANNER_BLOCK, m_83566788(Blocks.ORANGE_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.PINK_BANNER_BLOCK, m_83566788(Blocks.PINK_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.PURPLE_BANNER_BLOCK, m_83566788(Blocks.PURPLE_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.RED_BANNER_BLOCK, m_83566788(Blocks.RED_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.WHITE_BANNER_BLOCK, m_83566788(Blocks.WHITE_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.YELLOW_BANNER_BLOCK, m_83566788(Blocks.YELLOW_BANNER, StandingBannerBlock.f_24918885));
        biConsumer.accept(BuiltInLootTables.PLAYER_HEAD_BLOCK, m_83566788(Blocks.PLAYER_HEAD, PlayerFloorSkullBlock.f_33255771));
        biConsumer.accept(BuiltInLootTables.BIRCH_LEAVES_BLOCK, m_06233480(Blocks.BIRCH_LEAVES, Blocks.BIRCH_SAPLING, f_06281639));
        biConsumer.accept(BuiltInLootTables.ACACIA_LEAVES_BLOCK, m_06233480(Blocks.ACACIA_LEAVES, Blocks.ACACIA_SAPLING, f_06281639));
        biConsumer.accept(BuiltInLootTables.JUNGLE_LEAVES_BLOCK, m_06233480(Blocks.JUNGLE_LEAVES, Blocks.JUNGLE_SAPLING, f_69099381));
        biConsumer.accept(BuiltInLootTables.SPRUCE_LEAVES_BLOCK, m_06233480(Blocks.SPRUCE_LEAVES, Blocks.ALL, f_06281639));
        biConsumer.accept(BuiltInLootTables.OAK_LEAVES_BLOCK, m_00071090(Blocks.OAK_LEAVES, Blocks.OAK_SAPLING, f_06281639));
        biConsumer.accept(BuiltInLootTables.DARK_OAK_LEAVES_BLOCK, m_00071090(Blocks.DARK_OAK_LEAVES, Blocks.DARK_OAK_SAPLING, f_06281639));
        LootEntityProperty.C_99902508 c_99902508 = C_15427523.m_71307589(Blocks.BEETROOTS).m_40194519(BeetrootsBlock.AGE, 3);
        biConsumer.accept(BuiltInLootTables.BEETROOTS_BLOCK, m_34296225(Blocks.BEETROOTS, Items.BEETROOT, Items.BEETROOT_SEEDS, c_99902508));
        LootEntityProperty.C_99902508 c_999025082 = C_15427523.m_71307589(Blocks.WHEAT).m_40194519(WheatBlock.AGE, 7);
        biConsumer.accept(BuiltInLootTables.WHEAT_BLOCK, m_34296225(Blocks.WHEAT, Items.WHEAT, Items.WHEAT_SEEDS, c_999025082));
        LootEntityProperty.C_99902508 c_999025083 = C_15427523.m_71307589(Blocks.CARROTS).m_40194519(CarrotsBlock.AGE, 7);
        biConsumer.accept(
            BuiltInLootTables.CARROTS_BLOCK,
            m_93288758(
                Blocks.CARROTS,
                LootTable.m_10529673()
                    .m_97892346(LootPool.m_03575317().m_37024736(ItemLootEntry.m_01509896(Items.CARROT)))
                    .m_97892346(
                        LootPool.m_03575317()
                            .m_23307571(c_999025083)
                            .m_37024736(ItemLootEntry.m_01509896(Items.CARROT).m_09421508(C_89068746.m_22116478(Enchantments.FORTUNE, 0.5714286F, 3)))
                    )
            )
        );
        LootEntityProperty.C_99902508 c_999025084 = C_15427523.m_71307589(Blocks.POTATOES).m_40194519(PotatoesBlock.AGE, 7);
        biConsumer.accept(
            BuiltInLootTables.POTATOES_BLOCK,
            m_93288758(
                Blocks.POTATOES,
                LootTable.m_10529673()
                    .m_97892346(LootPool.m_03575317().m_37024736(ItemLootEntry.m_01509896(Items.POTATO)))
                    .m_97892346(
                        LootPool.m_03575317()
                            .m_23307571(c_999025084)
                            .m_37024736(ItemLootEntry.m_01509896(Items.POTATO).m_09421508(C_89068746.m_22116478(Enchantments.FORTUNE, 0.5714286F, 3)))
                    )
                    .m_97892346(
                        LootPool.m_03575317()
                            .m_23307571(c_999025084)
                            .m_37024736(ItemLootEntry.m_01509896(Items.POISONOUS_POTATO).m_38904160(RandomChanceCondition.m_73861721(0.02F)))
                    )
            )
        );
        biConsumer.accept(BuiltInLootTables.BROWN_MUSHROOM_BLOCK_BLOCK, m_34059040(Blocks.BROWN_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.RED_MUSHROOM_BLOCK_BLOCK, m_34059040(Blocks.RED_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.COAL_ORE_BLOCK, m_20008481(Blocks.COAL_ORE, Items.COAL));
        biConsumer.accept(BuiltInLootTables.EMERALD_ORE_BLOCK, m_20008481(Blocks.EMERALD_ORE, Items.EMERALD));
        biConsumer.accept(BuiltInLootTables.NETHER_QUARTZ_ORE_BLOCK, m_20008481(Blocks.QUARTZ_ORE, Items.QUARTZ));
        biConsumer.accept(BuiltInLootTables.DIAMOND_ORE_BLOCK, m_20008481(Blocks.DIAMOND_ORE, Items.DIAMOND));
        biConsumer.accept(
            BuiltInLootTables.LAPIS_ORE_BLOCK,
            m_89803343(
                Blocks.LAPIS_ORE,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.LAPIS_ORE,
                    ItemLootEntry.m_01509896(Items.LAPIS_LAZULI)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        .m_09421508(C_89068746.m_34985938(Enchantments.FORTUNE))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.COBWEB_BLOCK, m_84478768(Blocks.WEB, (LootPoolEntry.C_09689338<?>)m_73059353(Blocks.WEB, ItemLootEntry.m_01509896(Items.STRING)))
        );
        biConsumer.accept(
            BuiltInLootTables.DEAD_BUSH_BLOCK,
            m_44196159(
                Blocks.DEADBUSH,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.DEADBUSH, ItemLootEntry.m_01509896(Items.STICK).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                )
            )
        );
        biConsumer.accept(BuiltInLootTables.SEAGRASS_BLOCK, m_53307033(Blocks.SEA_GRASS));
        biConsumer.accept(BuiltInLootTables.VINE_BLOCK, m_53307033(Blocks.VINE));
        biConsumer.accept(BuiltInLootTables.TALL_SEAGRASS_BLOCK, m_53307033(Blocks.TALL_SEAGRASS));
        biConsumer.accept(BuiltInLootTables.LARGE_FERN_BLOCK, m_53307033(Blocks.FERN));
        biConsumer.accept(
            BuiltInLootTables.TALL_GRASS_BLOCK,
            m_44196159(
                Blocks.GRASS,
                ((C_45632107.C_52270626)((C_45632107.C_52270626)m_73059353(Blocks.TALL_GRASS, ItemLootEntry.m_01509896(Items.WHEAT_SEEDS)))
                        .m_38904160(C_15427523.m_71307589(Blocks.TALL_GRASS).m_40194519(BushBlock.HALF, Half.LOWER)))
                    .m_38904160(RandomChanceCondition.m_73861721(0.125F))
            )
        );
        biConsumer.accept(BuiltInLootTables.MELON_STEM_BLOCK, m_03890930(Blocks.MELON_STEM, Items.MELON_SEEDS));
        biConsumer.accept(BuiltInLootTables.PUMPKIN_STEM_BLOCK, m_03890930(Blocks.PUMPKIN_STEM, Items.PUMPKIN_SEEDS));
        biConsumer.accept(
            BuiltInLootTables.CHORUS_FLOWER_BLOCK,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ((C_45632107.C_52270626)m_73059353(Blocks.CHORUS_FLOWER, ItemLootEntry.m_01509896(Blocks.CHORUS_FLOWER)))
                                .m_38904160(EntityPropertiesCondition.m_18502299(LootContext.EntityTarget.THIS))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.FERN_BLOCK, m_58658556(Blocks.FERN));
        biConsumer.accept(BuiltInLootTables.GRASS_BLOCK, m_58658556(Blocks.GRASS));
        biConsumer.accept(
            BuiltInLootTables.GLOWSTONE_BLOCK,
            m_89803343(
                Blocks.GLOWSTONE,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.GLOWSTONE,
                    ItemLootEntry.m_01509896(Items.GLOWSTONE_DUST)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_43039920(1, 4)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.MELON_BLOCK,
            m_89803343(
                Blocks.MELON_BLOCK,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.MELON_BLOCK,
                    ItemLootEntry.m_01509896(Items.MELON_SLICE)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_44876593(9)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.REDSTONE_ORE_BLOCK,
            m_89803343(
                Blocks.REDSTONE_ORE,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.REDSTONE_ORE,
                    ItemLootEntry.m_01509896(Items.REDSTONE)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 5.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.SEA_LANTERN_BLOCK,
            m_89803343(
                Blocks.SEA_LANTERN,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    Blocks.SEA_LANTERN,
                    ItemLootEntry.m_01509896(Items.PRISMARINE_CRYSTALS)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_43039920(1, 5)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.NETHER_WART_BLOCK,
            LootTable.m_10529673()
                .m_97892346(
                    m_93288758(
                        Blocks.NETHER_WART,
                        LootPool.m_03575317()
                            .m_57867773(C_47931295.m_03945948(1))
                            .m_37024736(
                                ItemLootEntry.m_01509896(Items.NETHER_WART)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F))
                                            .m_40608284(C_15427523.m_71307589(Blocks.NETHER_WART).m_40194519(NetherWartBlock.AGE, 3))
                                    )
                                    .m_09421508(
                                        C_89068746.m_77551130(Enchantments.FORTUNE)
                                            .m_40608284(C_15427523.m_71307589(Blocks.NETHER_WART).m_40194519(NetherWartBlock.AGE, 3))
                                    )
                            )
                    )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.SNOW_BLOCK,
            LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_23307571(EntityPropertiesCondition.m_18502299(LootContext.EntityTarget.THIS))
                        .m_37024736(
                            C_36232424.m_93312085(
                                C_36232424.m_93312085(
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 1)),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 2))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 3))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(3))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 4))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(4))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 5))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(5))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 6))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(6))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 7))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(7))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(8)))
                                    )
                                    .m_38904160(f_34952289),
                                C_36232424.m_93312085(
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 1)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 2)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(3)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 3)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(4)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 4)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(5)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 5)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(6)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 6)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW_LAYER)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(7)))
                                        .m_38904160(C_15427523.m_71307589(Blocks.SNOW_LAYER).m_40194519(SnowLayerBlock.LAYERS, 7)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW)
                                )
                            )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.GRAVEL_BLOCK,
            m_89803343(
                Blocks.GRAVEL,
                m_73059353(
                    Blocks.GRAVEL,
                    ItemLootEntry.m_01509896(Items.FLINT)
                        .m_38904160(C_52452108.m_74529658(Enchantments.FORTUNE, 0.1F, 0.14285715F, 0.25F, 1.0F))
                        .m_54230100(ItemLootEntry.m_01509896(Blocks.GRAVEL))
                )
            )
        );
        biConsumer.accept(BuiltInLootTables.GLASS_BLOCK, m_60841190(Blocks.GLASS));
        biConsumer.accept(BuiltInLootTables.WHITE_STAINED_GLASS_BLOCK, m_60841190(Blocks.WHITE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.ORANGE_STAINED_GLASS_BLOCK, m_60841190(Blocks.ORANGE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.MAGENTA_STAINED_GLASS_BLOCK, m_60841190(Blocks.MAGENTA_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_STAINED_GLASS_BLOCK, m_60841190(Blocks.LIGHT_BLUE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.YELLOW_STAINED_GLASS_BLOCK, m_60841190(Blocks.YELLOW_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.LIME_STAINED_GLASS_BLOCK, m_60841190(Blocks.LIME_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.PINK_STAINED_GLASS_BLOCK, m_60841190(Blocks.PINK_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.GRAY_STAINED_GLASS_BLOCK, m_60841190(Blocks.GRAY_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_STAINED_GLASS_BLOCK, m_60841190(Blocks.LIGHT_GRAY_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.CYAN_STAINED_GLASS_BLOCK, m_60841190(Blocks.CYAN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.PURPLE_STAINED_GLASS_BLOCK, m_60841190(Blocks.PURPLE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.BLUE_STAINED_GLASS_BLOCK, m_60841190(Blocks.BLUE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.BROWN_STAINED_GLASS_BLOCK, m_60841190(Blocks.BROWN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.GREEN_STAINED_GLASS_BLOCK, m_60841190(Blocks.GREEN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.RED_STAINED_GLASS_BLOCK, m_60841190(Blocks.RED_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.BLACK_STAINED_GLASS_BLOCK, m_60841190(Blocks.BLACK_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.GLASS_PANE_BLOCK, m_60841190(Blocks.GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.WHITE_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.WHITE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.ORANGE_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.ORANGE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.MAGENTA_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.MAGENTA_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.LIGHT_BLUE_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.YELLOW_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.YELLOW_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.LIME_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.LIME_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.PINK_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.PINK_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.GRAY_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.GRAY_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.LIGHT_GRAY_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.CYAN_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.CYAN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.PURPLE_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.PURPLE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.BLUE_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.BLUE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.BROWN_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.BROWN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.GREEN_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.GREEN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.RED_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.RED_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.BLACK_STAINED_GLASS_PANE_BLOCK, m_60841190(Blocks.BLACK_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.ICE_BLOCK, m_60841190(Blocks.ICE));
        biConsumer.accept(BuiltInLootTables.PACKED_ICE_BLOCK, m_60841190(Blocks.PACKED_ICE));
        biConsumer.accept(BuiltInLootTables.BLUE_ICE_BLOCK, m_60841190(Blocks.BLUE_ICE));
        biConsumer.accept(BuiltInLootTables.TURTLE_EGG_BLOCK, m_60841190(Blocks.TURTLE_EGG));
        biConsumer.accept(BuiltInLootTables.MUSHROOM_STEM_BLOCK, m_60841190(Blocks.MUSHROOM_STEM));
        biConsumer.accept(BuiltInLootTables.DEAD_TUBE_CORAL_BLOCK, m_60841190(Blocks.DEAD_TUBE_CORAL));
        biConsumer.accept(BuiltInLootTables.DEAD_BRAIN_CORAL_BLOCK, m_60841190(Blocks.DEAD_BRAIN_CORAL));
        biConsumer.accept(BuiltInLootTables.DEAD_BUBBLE_CORAL_BLOCK, m_60841190(Blocks.DEAD_BUBBLE_CORAL));
        biConsumer.accept(BuiltInLootTables.DEAD_FIRE_CORAL_BLOCK, m_60841190(Blocks.DEAD_FIRE_CORAL));
        biConsumer.accept(BuiltInLootTables.DEAD_HORN_CORAL_BLOCK, m_60841190(Blocks.DEAD_HORN_CORAL));
        biConsumer.accept(BuiltInLootTables.TUBE_CORAL_BLOCK, m_60841190(Blocks.TUBE_CORAL));
        biConsumer.accept(BuiltInLootTables.BRAIN_CORAL_BLOCK, m_60841190(Blocks.BRAIN_CORAL));
        biConsumer.accept(BuiltInLootTables.BUBBLE_CORAL_BLOCK, m_60841190(Blocks.BUBBLE_CORAL));
        biConsumer.accept(BuiltInLootTables.FIRE_CORAL_BLOCK, m_60841190(Blocks.FIRE_CORAL));
        biConsumer.accept(BuiltInLootTables.HORN_CORAL_BLOCK, m_60841190(Blocks.HORN_CORAL));
        biConsumer.accept(BuiltInLootTables.DEAD_TUBE_CORAL_FAN_BLOCK, m_60841190(Blocks.DEAD_TUBE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.DEAD_BRAIN_CORAL_FAN_BLOCK, m_60841190(Blocks.DEAD_BRAIN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.DEAD_BUBBLE_CORAL_FAN_BLOCK, m_60841190(Blocks.DEAD_BUBBLE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.DEAD_FIRE_CORAL_FAN_BLOCK, m_60841190(Blocks.DEAD_FIRE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.DEAD_HORN_CORAL_FAN_BLOCK, m_60841190(Blocks.DEAD_HORN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.TUBE_CORAL_FAN_BLOCK, m_60841190(Blocks.TUBE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.BRAIN_CORAL_FAN_BLOCK, m_60841190(Blocks.BRAIN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.BUBBLE_CORAL_FAN_BLOCK, m_60841190(Blocks.BUBBLE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.FIRE_CORAL_FAN_BLOCK, m_60841190(Blocks.FIRE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.HORN_CORAL_FAN_BLOCK, m_60841190(Blocks.HORN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.INFESTED_STONE_BLOCK, m_60841190(Blocks.STONE));
        biConsumer.accept(BuiltInLootTables.INFESTED_COBBLESTONE_BLOCK, m_60841190(Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.INFESTED_STONE_BRICKS_BLOCK, m_60841190(Blocks.STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.INFESTED_MOSSY_STONE_BRICKS_BLOCK, m_60841190(Blocks.MOSSY_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.INFESTED_CRACKED_STONE_BRICKS_BLOCK, m_60841190(Blocks.CRACKED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.INFESTED_CHISELED_STONE_BRICKS_BLOCK, m_60841190(Blocks.CHISELED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.CAKE_BLOCK, m_86247022());
        biConsumer.accept(BuiltInLootTables.ATTACHED_PUMPKIN_STEM_BLOCK, m_86247022());
        biConsumer.accept(BuiltInLootTables.ATTACHED_MELON_STEM_BLOCK, m_86247022());
        biConsumer.accept(BuiltInLootTables.FROSTED_ICE_BLOCK, m_86247022());
        biConsumer.accept(BuiltInLootTables.SPAWNER_BLOCK, m_86247022());
    }
}

