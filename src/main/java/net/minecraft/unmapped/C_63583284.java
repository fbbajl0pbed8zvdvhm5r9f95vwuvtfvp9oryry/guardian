package net.minecraft.unmapped;

import com.google.common.collect.ImmutableSet;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.util.Map;
import java.util.Set;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Stream;
import net.minecraft.advancement.criterion.EnchantmentPredicate;
import net.minecraft.advancement.criterion.ItemPredicate;
import net.minecraft.advancement.criterion.NumberPredicate;
import net.minecraft.block.BedBlock;
import net.minecraft.block.BeetrootsBlock;
import net.minecraft.block.BerryBushBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BushBlock;
import net.minecraft.block.CarrotsBlock;
import net.minecraft.block.CocoaBlock;
import net.minecraft.block.ComposterBlock;
import net.minecraft.block.DoorBlock;
import net.minecraft.block.FlowerPotBlock;
import net.minecraft.block.NetherWartBlock;
import net.minecraft.block.PotatoesBlock;
import net.minecraft.block.SeaPickleBlock;
import net.minecraft.block.ShulkerBoxBlock;
import net.minecraft.block.SlabBlock;
import net.minecraft.block.SnowLayerBlock;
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
import net.minecraft.util.registry.Registry;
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
    private final Map<Identifier, LootTable.C_96647086> f_14537958 = Maps.newHashMap();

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

    private static LootTable.C_96647086 m_43219701(Block block) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(block)
                                .m_09421508(C_55466442.m_07884428(C_55466442.C_56494535.BLOCK_ENTITY))
                                .m_09421508(
                                    C_72191628.m_62494345(C_72191628.C_37125764.BLOCK_ENTITY)
                                        .m_26573918("Lock", "BlockEntityTag.Lock")
                                        .m_26573918("LootTable", "BlockEntityTag.LootTable")
                                        .m_26573918("LootTableSeed", "BlockEntityTag.LootTableSeed")
                                )
                                .m_09421508(C_48880818.m_68876525().m_61680471(C_34512972.m_16447286(ShulkerBoxBlock.f_64302756)))
                        )
                )
            );
    }

    private static LootTable.C_96647086 m_44463253(Block block) {
        return LootTable.m_10529673()
            .m_97892346(
                m_73059353(
                    block,
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ItemLootEntry.m_01509896(block)
                                .m_09421508(C_55466442.m_07884428(C_55466442.C_56494535.BLOCK_ENTITY))
                                .m_09421508(C_72191628.m_62494345(C_72191628.C_37125764.BLOCK_ENTITY).m_26573918("Patterns", "BlockEntityTag.Patterns"))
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
                                block, ItemLootEntry.m_01509896(Items.STICK).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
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
        this.m_31928298(Blocks.GRANITE);
        this.m_31928298(Blocks.POLISHED_GRANITE);
        this.m_31928298(Blocks.DIORITE);
        this.m_31928298(Blocks.POLISHED_DIORITE);
        this.m_31928298(Blocks.ANDESITE);
        this.m_31928298(Blocks.POLISHED_ANDESITE);
        this.m_31928298(Blocks.DIRT);
        this.m_31928298(Blocks.COARSE_DIRT);
        this.m_31928298(Blocks.COBBLESTONE);
        this.m_31928298(Blocks.OAK_PLANKS);
        this.m_31928298(Blocks.SPRUCE_PLANKS);
        this.m_31928298(Blocks.BIRCH_PLANKS);
        this.m_31928298(Blocks.JUNGLE_PLANKS);
        this.m_31928298(Blocks.ACACIA_PLANKS);
        this.m_31928298(Blocks.DARK_OAK_PLANKS);
        this.m_31928298(Blocks.OAK_SAPLING);
        this.m_31928298(Blocks.ALL);
        this.m_31928298(Blocks.BIRCH_SAPLING);
        this.m_31928298(Blocks.JUNGLE_SAPLING);
        this.m_31928298(Blocks.ACACIA_SAPLING);
        this.m_31928298(Blocks.DARK_OAK_SAPLING);
        this.m_31928298(Blocks.SAND);
        this.m_31928298(Blocks.RED_SAND);
        this.m_31928298(Blocks.GOLD_ORE);
        this.m_31928298(Blocks.IRON_ORE);
        this.m_31928298(Blocks.OAK_LOG);
        this.m_31928298(Blocks.SPRUCE_LOG);
        this.m_31928298(Blocks.BIRCH_LOG);
        this.m_31928298(Blocks.JUNGLE_LOG);
        this.m_31928298(Blocks.ACACIA_LOG);
        this.m_31928298(Blocks.DARK_OAK_LOG);
        this.m_31928298(Blocks.STRIPPED_SPRUCE_LOG);
        this.m_31928298(Blocks.STRIPPED_BIRCH_LOG);
        this.m_31928298(Blocks.STRIPPED_JUNGLE_LOG);
        this.m_31928298(Blocks.STRIPPED_ACACIA_LOG);
        this.m_31928298(Blocks.STRIPPED_DARK_OAK_LOG);
        this.m_31928298(Blocks.STRIPPED_OAK_LOG);
        this.m_31928298(Blocks.OAK_WOOD);
        this.m_31928298(Blocks.SPRUCE_WOOD);
        this.m_31928298(Blocks.BIRCH_WOOD);
        this.m_31928298(Blocks.JUNGLE_WOOD);
        this.m_31928298(Blocks.ACACIA_WOOD);
        this.m_31928298(Blocks.DARK_OAK_WOOD);
        this.m_31928298(Blocks.STRIPPED_OAK_WOOD);
        this.m_31928298(Blocks.STRIPPED_SPRUCE_WOOD);
        this.m_31928298(Blocks.STRIPPED_BIRCH_WOOD);
        this.m_31928298(Blocks.STRIPPED_JUNGLE_WOOD);
        this.m_31928298(Blocks.STRIPPED_ACACIA_WOOD);
        this.m_31928298(Blocks.STRIPPED_DARK_OAK_WOOD);
        this.m_31928298(Blocks.SPONGE);
        this.m_31928298(Blocks.WET_SPONGE);
        this.m_31928298(Blocks.LAPIS_BLOCK);
        this.m_31928298(Blocks.SANDSTONE);
        this.m_31928298(Blocks.CHISELED_SANDSTONE);
        this.m_31928298(Blocks.CUT_SANDSTONE);
        this.m_31928298(Blocks.NOTE_BLOCK);
        this.m_31928298(Blocks.POWERED_RAIL);
        this.m_31928298(Blocks.DETECTOR_RAIL);
        this.m_31928298(Blocks.STICKY_PISTON);
        this.m_31928298(Blocks.PISTON);
        this.m_31928298(Blocks.WHITE_WOOL);
        this.m_31928298(Blocks.ORANGE_WOOL);
        this.m_31928298(Blocks.MAGENTA_WOOL);
        this.m_31928298(Blocks.LIGHT_BLUE_WOOL);
        this.m_31928298(Blocks.YELLOW_WOOL);
        this.m_31928298(Blocks.LIME_WOOL);
        this.m_31928298(Blocks.PINK_WOOL);
        this.m_31928298(Blocks.GRAY_WOOL);
        this.m_31928298(Blocks.LIGHT_GRAY_WOOL);
        this.m_31928298(Blocks.CYAN_WOOL);
        this.m_31928298(Blocks.PURPLE_WOOL);
        this.m_31928298(Blocks.BLUE_WOOL);
        this.m_31928298(Blocks.BROWN_WOOL);
        this.m_31928298(Blocks.GREEN_WOOL);
        this.m_31928298(Blocks.RED_WOOL);
        this.m_31928298(Blocks.BLACK_WOOL);
        this.m_31928298(Blocks.DANDELION);
        this.m_31928298(Blocks.POPPY);
        this.m_31928298(Blocks.BLUE_ORCHID);
        this.m_31928298(Blocks.ALLIUM);
        this.m_31928298(Blocks.AZURE_BLUET);
        this.m_31928298(Blocks.RED_TULIP);
        this.m_31928298(Blocks.ORANGE_TULIP);
        this.m_31928298(Blocks.WHITE_TULIP);
        this.m_31928298(Blocks.PINK_TULIP);
        this.m_31928298(Blocks.OXEYE_DAISY);
        this.m_31928298(Blocks.CORNFLOWER);
        this.m_31928298(Blocks.WITHER_ROSE);
        this.m_31928298(Blocks.LILY_OF_THE_VALLEY);
        this.m_31928298(Blocks.BROWN_MUSHROOM);
        this.m_31928298(Blocks.RED_MUSHROOM);
        this.m_31928298(Blocks.GOLD_BLOCK);
        this.m_31928298(Blocks.IRON_BLOCK);
        this.m_31928298(Blocks.BRICKS);
        this.m_31928298(Blocks.MOSSY_COBBLESTONE);
        this.m_31928298(Blocks.OBSIDIAN);
        this.m_31928298(Blocks.TORCH);
        this.m_31928298(Blocks.OAK_STAIRS);
        this.m_31928298(Blocks.REDSTONE_WIRE);
        this.m_31928298(Blocks.DIAMOND_BLOCK);
        this.m_31928298(Blocks.CRAFTING_TABLE);
        this.m_31928298(Blocks.OAK_STANDING_SIGN);
        this.m_31928298(Blocks.SPRUCE_STANDING_SIGN);
        this.m_31928298(Blocks.BIRCH_STANDING_SIGN);
        this.m_31928298(Blocks.ACACIA_STANDING_SIGN);
        this.m_31928298(Blocks.JUNGLE_STANDING_SIGN);
        this.m_31928298(Blocks.DARK_OAK_STANDING_SIGN);
        this.m_31928298(Blocks.LADDER);
        this.m_31928298(Blocks.RAIL);
        this.m_31928298(Blocks.COBBLESTONE_STAIRS);
        this.m_31928298(Blocks.LEVER);
        this.m_31928298(Blocks.STONE_PRESSURE_PLATE);
        this.m_31928298(Blocks.OAK_PRESSURE_PLATE);
        this.m_31928298(Blocks.SPRUCE_PRESSURE_PLATE);
        this.m_31928298(Blocks.BIRCH_PRESSURE_PLATE);
        this.m_31928298(Blocks.JUNGLE_PRESSURE_PLATE);
        this.m_31928298(Blocks.ACACIA_PRESSURE_PLATE);
        this.m_31928298(Blocks.DARK_OAK_PRESSURE_PLATE);
        this.m_31928298(Blocks.REDSTONE_TORCH);
        this.m_31928298(Blocks.STONE_BUTTON);
        this.m_31928298(Blocks.CACTUS);
        this.m_31928298(Blocks.REEDS);
        this.m_31928298(Blocks.JUKEBOX);
        this.m_31928298(Blocks.FENCE);
        this.m_31928298(Blocks.PUMPKIN);
        this.m_31928298(Blocks.NETHERRACK);
        this.m_31928298(Blocks.SOUL_SAND);
        this.m_31928298(Blocks.CARVED_PUMPKIN);
        this.m_31928298(Blocks.LIT_PUMPKIN);
        this.m_31928298(Blocks.REPEATER);
        this.m_31928298(Blocks.OAK_TRAPDOOR);
        this.m_31928298(Blocks.SPRUCE_TRAPDOOR);
        this.m_31928298(Blocks.BIRCH_TRAPDOOR);
        this.m_31928298(Blocks.JUNGLE_TRAPDOOR);
        this.m_31928298(Blocks.ACACIA_TRAPDOOR);
        this.m_31928298(Blocks.DARK_OAK_TRAPDOOR);
        this.m_31928298(Blocks.STONE_BRICKS);
        this.m_31928298(Blocks.MOSSY_STONE_BRICKS);
        this.m_31928298(Blocks.CRACKED_STONE_BRICKS);
        this.m_31928298(Blocks.CHISELED_STONE_BRICKS);
        this.m_31928298(Blocks.IRON_BARS);
        this.m_31928298(Blocks.FENCE_GATE);
        this.m_31928298(Blocks.BRICK_STAIRS);
        this.m_31928298(Blocks.STONE_BRICK_STAIRS);
        this.m_31928298(Blocks.LILY_PAD);
        this.m_31928298(Blocks.NETHER_BRICKS);
        this.m_31928298(Blocks.NETHER_BRICK_FENCE);
        this.m_31928298(Blocks.NETHER_BRICK_STAIRS);
        this.m_31928298(Blocks.CAULDRON);
        this.m_31928298(Blocks.END_STONE);
        this.m_31928298(Blocks.REDSTONE_LAMP);
        this.m_31928298(Blocks.SANDSTONE_STAIRS);
        this.m_31928298(Blocks.TRIPWIRE_HOOK);
        this.m_31928298(Blocks.EMERALD_BLOCK);
        this.m_31928298(Blocks.SPRUCE_STAIRS);
        this.m_31928298(Blocks.BIRCH_STAIRS);
        this.m_31928298(Blocks.JUNGLE_STAIRS);
        this.m_31928298(Blocks.COBBLESTONE_WALL);
        this.m_31928298(Blocks.MOSSY_COBBLESTONE_WALL);
        this.m_31928298(Blocks.FLOWER_POT);
        this.m_31928298(Blocks.OAK_BUTTON);
        this.m_31928298(Blocks.SPRUCE_BUTTON);
        this.m_31928298(Blocks.BIRCH_BUTTON);
        this.m_31928298(Blocks.JUNGLE_BUTTON);
        this.m_31928298(Blocks.ACACIA_BUTTON);
        this.m_31928298(Blocks.DARK_OAK_BUTTON);
        this.m_31928298(Blocks.SKELETON_SKULL);
        this.m_31928298(Blocks.WITHER_SKELETON_SKULL);
        this.m_31928298(Blocks.ZOMBIE_HEAD);
        this.m_31928298(Blocks.CREEPER_HEAD);
        this.m_31928298(Blocks.DRAGON_HEAD);
        this.m_31928298(Blocks.ANVIL);
        this.m_31928298(Blocks.CHIPPED_ANVIL);
        this.m_31928298(Blocks.DAMAGED_ANVIL);
        this.m_31928298(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
        this.m_31928298(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        this.m_31928298(Blocks.COMPARATOR);
        this.m_31928298(Blocks.DAYLIGHT_DETECTOR);
        this.m_31928298(Blocks.REDSTONE_BLOCK);
        this.m_31928298(Blocks.QUARTZ_BLOCK);
        this.m_31928298(Blocks.CHISELED_QUARTZ_BLOCK);
        this.m_31928298(Blocks.QUARTZ_PILLAR);
        this.m_31928298(Blocks.QUARTZ_STAIRS);
        this.m_31928298(Blocks.ACTIVATOR_RAIL);
        this.m_31928298(Blocks.WHITE_TERRACOTTA);
        this.m_31928298(Blocks.ORANGE_TERRACOTTA);
        this.m_31928298(Blocks.MAGENTA_TERRACOTTA);
        this.m_31928298(Blocks.LIGHT_BLUE_TERRACOTTA);
        this.m_31928298(Blocks.YELLOW_TERRACOTTA);
        this.m_31928298(Blocks.LIME_TERRACOTTA);
        this.m_31928298(Blocks.PINK_TERRACOTTA);
        this.m_31928298(Blocks.GRAY_TERRACOTTA);
        this.m_31928298(Blocks.LIGHT_GRAY_TERRACOTTA);
        this.m_31928298(Blocks.CYAN_TERRACOTTA);
        this.m_31928298(Blocks.PURPLE_TERRACOTTA);
        this.m_31928298(Blocks.BLUE_TERRACOTTA);
        this.m_31928298(Blocks.BROWN_TERRACOTTA);
        this.m_31928298(Blocks.GREEN_TERRACOTTA);
        this.m_31928298(Blocks.RED_TERRACOTTA);
        this.m_31928298(Blocks.BLACK_TERRACOTTA);
        this.m_31928298(Blocks.ACACIA_STAIRS);
        this.m_31928298(Blocks.DARK_OAK_STAIRS);
        this.m_31928298(Blocks.SLIME);
        this.m_31928298(Blocks.IRON_TRAPDOOR);
        this.m_31928298(Blocks.PRISMARINE);
        this.m_31928298(Blocks.PRISMARINE_BRICKS);
        this.m_31928298(Blocks.DARK_PRISMARINE);
        this.m_31928298(Blocks.PRISMARINE_STAIRS);
        this.m_31928298(Blocks.PRISMARINE_BRICK_STAIRS);
        this.m_31928298(Blocks.DARK_PRISMARINE_STAIRS);
        this.m_31928298(Blocks.HAY);
        this.m_31928298(Blocks.WHITE_CARPET);
        this.m_31928298(Blocks.ORANGE_CARPET);
        this.m_31928298(Blocks.MAGENTA_CARPET);
        this.m_31928298(Blocks.LIGHT_BLUE_CARPET);
        this.m_31928298(Blocks.YELLOW_CARPET);
        this.m_31928298(Blocks.LIME_CARPET);
        this.m_31928298(Blocks.PINK_CARPET);
        this.m_31928298(Blocks.GRAY_CARPET);
        this.m_31928298(Blocks.LIGHT_GRAY_CARPET);
        this.m_31928298(Blocks.CYAN_CARPET);
        this.m_31928298(Blocks.PURPLE_CARPET);
        this.m_31928298(Blocks.BLUE_CARPET);
        this.m_31928298(Blocks.BROWN_CARPET);
        this.m_31928298(Blocks.GREEN_CARPET);
        this.m_31928298(Blocks.RED_CARPET);
        this.m_31928298(Blocks.BLACK_CARPET);
        this.m_31928298(Blocks.HARDENED_CLAY);
        this.m_31928298(Blocks.COAL_BLOCK);
        this.m_31928298(Blocks.RED_SANDSTONE);
        this.m_31928298(Blocks.CHISELED_RED_SANDSTONE);
        this.m_31928298(Blocks.CUT_RED_SANDSTONE);
        this.m_31928298(Blocks.RED_SANDSTONE_STAIRS);
        this.m_31928298(Blocks.SMOOTH_STONE);
        this.m_31928298(Blocks.SMOOTH_SANDSTONE);
        this.m_31928298(Blocks.SMOOTH_QUARTZ);
        this.m_31928298(Blocks.SMOOTH_RED_SANDSTONE);
        this.m_31928298(Blocks.SPRUCE_FENCE_GATE);
        this.m_31928298(Blocks.BIRCH_FENCE_GATE);
        this.m_31928298(Blocks.JUNGLE_FENCE_GATE);
        this.m_31928298(Blocks.ACACIA_FENCE_GATE);
        this.m_31928298(Blocks.DARK_OAK_FENCE_GATE);
        this.m_31928298(Blocks.SPRUCE_FENCE);
        this.m_31928298(Blocks.BIRCH_FENCE);
        this.m_31928298(Blocks.JUNGLE_FENCE);
        this.m_31928298(Blocks.ACACIA_FENCE);
        this.m_31928298(Blocks.DARK_OAK_FENCE);
        this.m_31928298(Blocks.END_ROD);
        this.m_31928298(Blocks.PURPUR_BLOCK);
        this.m_31928298(Blocks.PURPUR_PILLAR);
        this.m_31928298(Blocks.PURPUR_STAIRS);
        this.m_31928298(Blocks.END_BRICKS);
        this.m_31928298(Blocks.MAGMA);
        this.m_31928298(Blocks.NETHER_WART_BLOCK);
        this.m_31928298(Blocks.RED_NETHER_BRICK);
        this.m_31928298(Blocks.BONE_BLOCK);
        this.m_31928298(Blocks.OBSERVER);
        this.m_31928298(Blocks.WHITE_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.ORANGE_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.MAGENTA_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.YELLOW_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.LIME_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.PINK_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.GRAY_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.SILVER_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.CYAN_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.PURPLE_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.BLUE_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.BROWN_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.GREEN_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.RED_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.BLACK_GLAZED_TERRACOTTA);
        this.m_31928298(Blocks.WHITE_CONCRETE);
        this.m_31928298(Blocks.ORANGE_CONCRETE);
        this.m_31928298(Blocks.MAGENTA_CONCRETE);
        this.m_31928298(Blocks.LIGHT_BLUE_CONCRETE);
        this.m_31928298(Blocks.YELLOW_CONCRETE);
        this.m_31928298(Blocks.LIME_CONCRETE);
        this.m_31928298(Blocks.PINK_CONCRETE);
        this.m_31928298(Blocks.GRAY_CONCRETE);
        this.m_31928298(Blocks.LIGHT_GRAY_CONCRETE);
        this.m_31928298(Blocks.CYAN_CONCRETE);
        this.m_31928298(Blocks.PURPLE_CONCRETE);
        this.m_31928298(Blocks.BLUE_CONCRETE);
        this.m_31928298(Blocks.BROWN_CONCRETE);
        this.m_31928298(Blocks.GREEN_CONCRETE);
        this.m_31928298(Blocks.RED_CONCRETE);
        this.m_31928298(Blocks.BLACK_CONCRETE);
        this.m_31928298(Blocks.WHITE_CONCRETE_POWDER);
        this.m_31928298(Blocks.ORANGE_CONCRETE_POWDER);
        this.m_31928298(Blocks.MAGENTA_CONCRETE_POWDER);
        this.m_31928298(Blocks.LIGHT_BLUE_CONCRETE_POWDER);
        this.m_31928298(Blocks.YELLOW_CONCRETE_POWDER);
        this.m_31928298(Blocks.LIME_CONCRETE_POWDER);
        this.m_31928298(Blocks.PINK_CONCRETE_POWDER);
        this.m_31928298(Blocks.GRAY_CONCRETE_POWDER);
        this.m_31928298(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        this.m_31928298(Blocks.CYAN_CONCRETE_POWDER);
        this.m_31928298(Blocks.PURPLE_CONCRETE_POWDER);
        this.m_31928298(Blocks.BLUE_CONCRETE_POWDER);
        this.m_31928298(Blocks.BROWN_CONCRETE_POWDER);
        this.m_31928298(Blocks.GREEN_CONCRETE_POWDER);
        this.m_31928298(Blocks.RED_CONCRETE_POWDER);
        this.m_31928298(Blocks.BLACK_CONCRETE_POWDER);
        this.m_31928298(Blocks.KELP);
        this.m_31928298(Blocks.DRIED_KELP_BLOCK);
        this.m_31928298(Blocks.DEAD_TUBE_CORAL_BLOCK);
        this.m_31928298(Blocks.DEAD_BRAIN_CORAL_BLOCK);
        this.m_31928298(Blocks.DEAD_BUBBLE_CORAL_BLOCK);
        this.m_31928298(Blocks.DEAD_FIRE_CORAL_BLOCK);
        this.m_31928298(Blocks.DEAD_HORN_CORAL_BLOCK);
        this.m_31928298(Blocks.CONDUIT);
        this.m_31928298(Blocks.DRAGON_EGG);
        this.m_31928298(Blocks.BAMBOO);
        this.m_31928298(Blocks.POLISHED_GRANITE_STAIRS);
        this.m_31928298(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
        this.m_31928298(Blocks.MOSSY_STONE_BRICK_STAIRS);
        this.m_31928298(Blocks.POLISHED_DIORITE_STAIRS);
        this.m_31928298(Blocks.MOSSY_COBBLESTONE_STAIRS);
        this.m_31928298(Blocks.END_STONE_BRICK_STAIRS);
        this.m_31928298(Blocks.STONE_STAIRS);
        this.m_31928298(Blocks.SMOOTH_SANDSTONE_STAIRS);
        this.m_31928298(Blocks.SMOOTH_QUARTZ_STAIRS);
        this.m_31928298(Blocks.GRANITE_STAIRS);
        this.m_31928298(Blocks.ANDESITE_STAIRS);
        this.m_31928298(Blocks.RED_NETHER_BRICK_STAIRS);
        this.m_31928298(Blocks.POLISHED_ANDESITE_STAIRS);
        this.m_31928298(Blocks.DIORITE_STAIRS);
        this.m_31928298(Blocks.BRICK_WALL);
        this.m_31928298(Blocks.PRISMARINE_WALL);
        this.m_31928298(Blocks.RED_SANDSTONE_WALL);
        this.m_31928298(Blocks.MOSSY_STONE_BRICK_WALL);
        this.m_31928298(Blocks.GRANITE_WALL);
        this.m_31928298(Blocks.STONE_BRICK_WALL);
        this.m_31928298(Blocks.NETHER_BRICK_WALL);
        this.m_31928298(Blocks.ANDESITE_WALL);
        this.m_31928298(Blocks.RED_NETHER_BRICK_WALL);
        this.m_31928298(Blocks.SANDSTONE_WALL);
        this.m_31928298(Blocks.END_STONE_BRICK_WALL);
        this.m_31928298(Blocks.DIORITE_WALL);
        this.m_31928298(Blocks.LOOM);
        this.m_31928298(Blocks.SCAFFOLDING);
        this.m_18133326(Blocks.FARMLAND, Blocks.DIRT);
        this.m_18133326(Blocks.TRIPWIRE, Items.STRING);
        this.m_18133326(Blocks.GRASS_PATH, Blocks.DIRT);
        this.m_18133326(Blocks.KELP_PLANT, Blocks.KELP);
        this.m_18133326(Blocks.BAMBOO_SAPLING, Blocks.BAMBOO);
        this.m_97099237(Blocks.STONE, blockx -> m_14564750(blockx, Blocks.COBBLESTONE));
        this.m_97099237(Blocks.GRASS_BLOCK, blockx -> m_14564750(blockx, Blocks.DIRT));
        this.m_97099237(Blocks.PODZOL, blockx -> m_14564750(blockx, Blocks.DIRT));
        this.m_97099237(Blocks.MYCELIUM, blockx -> m_14564750(blockx, Blocks.DIRT));
        this.m_97099237(Blocks.TUBE_CORAL_BLOCK, blockx -> m_14564750(blockx, Blocks.DEAD_TUBE_CORAL_BLOCK));
        this.m_97099237(Blocks.BRAIN_CORAL_BLOCK, blockx -> m_14564750(blockx, Blocks.DEAD_BRAIN_CORAL_BLOCK));
        this.m_97099237(Blocks.BUBBLE_CORAL_BLOCK, blockx -> m_14564750(blockx, Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        this.m_97099237(Blocks.FIRE_CORAL_BLOCK, blockx -> m_14564750(blockx, Blocks.DEAD_FIRE_CORAL_BLOCK));
        this.m_97099237(Blocks.HORN_CORAL_BLOCK, blockx -> m_14564750(blockx, Blocks.DEAD_HORN_CORAL_BLOCK));
        this.m_97099237(Blocks.BOOKSHELF, blockx -> m_07886919(blockx, Items.BOOK, C_47931295.m_03945948(3)));
        this.m_97099237(Blocks.CLAY, blockx -> m_07886919(blockx, Items.CLAY_BALL, C_47931295.m_03945948(4)));
        this.m_97099237(Blocks.ENDER_CHEST, blockx -> m_07886919(blockx, Blocks.OBSIDIAN, C_47931295.m_03945948(8)));
        this.m_97099237(Blocks.SNOW, blockx -> m_07886919(blockx, Items.SNOWBALL, C_47931295.m_03945948(4)));
        this.m_77462484(Blocks.CHORUS_PLANT, m_11766088(Items.CHORUS_FRUIT, RandomNumberBounds.between(0.0F, 1.0F)));
        this.m_20770328(Blocks.POTTED_OAK_SAPLING);
        this.m_20770328(Blocks.POTTED_SPRUCE_SAPLING);
        this.m_20770328(Blocks.POTTED_BIRCH_SAPLING);
        this.m_20770328(Blocks.POTTED_JUNGLE_SAPLING);
        this.m_20770328(Blocks.POTTED_ACACIA_SAPLING);
        this.m_20770328(Blocks.POTTED_DARK_OAK_SAPLING);
        this.m_20770328(Blocks.POTTED_FERN);
        this.m_20770328(Blocks.POTTED_DANDELION);
        this.m_20770328(Blocks.POTTED_POPPY);
        this.m_20770328(Blocks.POTTED_BLUE_ORCHID);
        this.m_20770328(Blocks.POTTED_ALLIUM);
        this.m_20770328(Blocks.POTTED_AZURE_BLUET);
        this.m_20770328(Blocks.POTTED_RED_TULIP);
        this.m_20770328(Blocks.POTTED_ORANGE_TULIP);
        this.m_20770328(Blocks.POTTED_WHITE_TULIP);
        this.m_20770328(Blocks.POTTED_PINK_TULIP);
        this.m_20770328(Blocks.POTTED_OXEYE_DAISY);
        this.m_20770328(Blocks.POTTED_CORNFLOWER);
        this.m_20770328(Blocks.POTTED_LILY_OF_THE_VALLEY);
        this.m_20770328(Blocks.POTTED_WITHER_ROSE);
        this.m_20770328(Blocks.POTTED_RED_MUSHROOM);
        this.m_20770328(Blocks.POTTED_BROWN_MUSHROOM);
        this.m_20770328(Blocks.POTTED_DEAD_BUSH);
        this.m_20770328(Blocks.POTTED_CACTUS);
        this.m_20770328(Blocks.POTTED_BAMBOO);
        this.m_97099237(Blocks.ACACIA_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.BIRCH_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.COBBLESTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.DARK_OAK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.DARK_PRISMARINE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.JUNGLE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.NETHER_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.OAK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.PETRIFIED_OAK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.PRISMARINE_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.PRISMARINE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.PURPUR_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.QUARTZ_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.RED_SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.CUT_RED_SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.CUT_SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SPRUCE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.STONE_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.STONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SMOOTH_STONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.POLISHED_GRANITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SMOOTH_RED_SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.MOSSY_STONE_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.POLISHED_DIORITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.MOSSY_COBBLESTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.END_STONE_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SMOOTH_SANDSTONE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.SMOOTH_QUARTZ_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.GRANITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.ANDESITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.RED_NETHER_BRICK_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.POLISHED_ANDESITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.DIORITE_SLAB, C_63583284::m_26714110);
        this.m_97099237(Blocks.ACACIA_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.BIRCH_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.DARK_OAK_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.IRON_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.JUNGLE_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.WOODEN_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.SPRUCE_DOOR, blockx -> m_34157653(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.BLACK_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.BLUE_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.BROWN_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.CYAN_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.GRAY_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.GREEN_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.LIGHT_BLUE_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.LIGHT_GRAY_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.LIME_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.MAGENTA_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.PURPLE_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.ORANGE_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.PINK_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.RED_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.WHITE_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.YELLOW_BED, blockx -> m_34157653(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_97099237(Blocks.LILAC, blockx -> m_34157653(blockx, BushBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.SUNFLOWER, blockx -> m_34157653(blockx, BushBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.PEONY, blockx -> m_34157653(blockx, BushBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.ROSE_BUSH, blockx -> m_34157653(blockx, BushBlock.HALF, Half.LOWER));
        this.m_97099237(Blocks.TNT, blockx -> m_34157653(blockx, TntBlock.UNSTABLE, false));
        this.m_97099237(
            Blocks.COCOA,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            (LootPoolEntry.C_09689338<?>)m_93288758(
                                blockx,
                                ItemLootEntry.m_01509896(Items.COCOA_BEANS)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(3))
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(CocoaBlock.AGE, 2))
                                    )
                            )
                        )
                )
        );
        this.m_97099237(
            Blocks.SEA_PICKLE,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            (LootPoolEntry.C_09689338<?>)m_93288758(
                                blockx,
                                ItemLootEntry.m_01509896(blockx)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(2))
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(SeaPickleBlock.PICKLES, 2))
                                    )
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(3))
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(SeaPickleBlock.PICKLES, 3))
                                    )
                                    .m_09421508(
                                        SetCountFunction.m_58223469(C_47931295.m_03945948(4))
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(SeaPickleBlock.PICKLES, 4))
                                    )
                            )
                        )
                )
        );
        this.m_97099237(
            Blocks.COMPOSTER,
            blockx -> LootTable.m_10529673()
                .m_97892346(LootPool.m_03575317().m_37024736((LootPoolEntry.C_09689338<?>)m_93288758(blockx, ItemLootEntry.m_01509896(Items.COMPOSTER))))
                .m_97892346(
                    LootPool.m_03575317()
                        .m_37024736(ItemLootEntry.m_01509896(Items.BONE_MEAL))
                        .m_23307571(C_15427523.m_71307589(blockx).m_40194519(ComposterBlock.LEVEL, 8))
                )
        );
        this.m_97099237(Blocks.BEACON, C_63583284::m_72231448);
        this.m_97099237(Blocks.BREWING_STAND, C_63583284::m_72231448);
        this.m_97099237(Blocks.CHEST, C_63583284::m_72231448);
        this.m_97099237(Blocks.DISPENSER, C_63583284::m_72231448);
        this.m_97099237(Blocks.DROPPER, C_63583284::m_72231448);
        this.m_97099237(Blocks.ENCHANTING_TABLE, C_63583284::m_72231448);
        this.m_97099237(Blocks.FURNACE, C_63583284::m_72231448);
        this.m_97099237(Blocks.HOPPER, C_63583284::m_72231448);
        this.m_97099237(Blocks.TRAPPED_CHEST, C_63583284::m_72231448);
        this.m_97099237(Blocks.SMOKER, C_63583284::m_72231448);
        this.m_97099237(Blocks.BLAST_FURNACE, C_63583284::m_72231448);
        this.m_97099237(Blocks.BARREL, C_63583284::m_72231448);
        this.m_97099237(Blocks.CARTOGRAPHY_TABLE, C_63583284::m_72231448);
        this.m_97099237(Blocks.FLETCHING_TABLE, C_63583284::m_72231448);
        this.m_97099237(Blocks.GRINDSTONE, C_63583284::m_72231448);
        this.m_97099237(Blocks.LECTERN, C_63583284::m_72231448);
        this.m_97099237(Blocks.SMITHING_TABLE, C_63583284::m_72231448);
        this.m_97099237(Blocks.STONECUTTER, C_63583284::m_72231448);
        this.m_97099237(Blocks.BELL, C_63583284::m_89014379);
        this.m_97099237(Blocks.LANTERN, C_63583284::m_89014379);
        this.m_97099237(Blocks.SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.BLACK_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.BLUE_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.BROWN_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.CYAN_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.GRAY_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.GREEN_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.LIGHT_BLUE_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.SILVER_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.LIME_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.MAGENTA_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.ORANGE_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.PINK_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.PURPLE_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.RED_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.WHITE_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.YELLOW_SHULKER_BOX, C_63583284::m_43219701);
        this.m_97099237(Blocks.BLACK_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.BLUE_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.BROWN_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.CYAN_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.GRAY_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.GREEN_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.LIGHT_BLUE_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.LIGHT_GRAY_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.LIME_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.MAGENTA_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.ORANGE_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.PINK_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.PURPLE_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.RED_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.WHITE_BANNER, C_63583284::m_44463253);
        this.m_97099237(Blocks.YELLOW_BANNER, C_63583284::m_44463253);
        this.m_97099237(
            Blocks.PLAYER_HEAD,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    m_73059353(
                        blockx,
                        LootPool.m_03575317()
                            .m_57867773(C_47931295.m_03945948(1))
                            .m_37024736(
                                ItemLootEntry.m_01509896(blockx)
                                    .m_09421508(C_72191628.m_62494345(C_72191628.C_37125764.BLOCK_ENTITY).m_26573918("Owner", "SkullOwner"))
                            )
                    )
                )
        );
        this.m_97099237(Blocks.BIRCH_LEAVES, blockx -> m_06233480(blockx, Blocks.BIRCH_SAPLING, f_06281639));
        this.m_97099237(Blocks.ACACIA_LEAVES, blockx -> m_06233480(blockx, Blocks.ACACIA_SAPLING, f_06281639));
        this.m_97099237(Blocks.JUNGLE_LEAVES, blockx -> m_06233480(blockx, Blocks.JUNGLE_SAPLING, f_69099381));
        this.m_97099237(Blocks.SPRUCE_LEAVES, blockx -> m_06233480(blockx, Blocks.ALL, f_06281639));
        this.m_97099237(Blocks.OAK_LEAVES, blockx -> m_00071090(blockx, Blocks.OAK_SAPLING, f_06281639));
        this.m_97099237(Blocks.DARK_OAK_LEAVES, blockx -> m_00071090(blockx, Blocks.DARK_OAK_SAPLING, f_06281639));
        LootEntityProperty.C_99902508 c_99902508 = C_15427523.m_71307589(Blocks.BEETROOTS).m_40194519(BeetrootsBlock.AGE, 3);
        this.m_97099237(Blocks.BEETROOTS, blockx -> m_34296225(blockx, Items.BEETROOT, Items.BEETROOT_SEEDS, c_99902508));
        LootEntityProperty.C_99902508 c_999025082 = C_15427523.m_71307589(Blocks.WHEAT).m_40194519(WheatBlock.AGE, 7);
        this.m_97099237(Blocks.WHEAT, blockx -> m_34296225(blockx, Items.WHEAT, Items.WHEAT_SEEDS, c_999025082));
        LootEntityProperty.C_99902508 c_999025083 = C_15427523.m_71307589(Blocks.CARROTS).m_40194519(CarrotsBlock.AGE, 7);
        this.m_97099237(
            Blocks.CARROTS,
            blockx -> m_93288758(
                blockx,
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
        this.m_97099237(
            Blocks.POTATOES,
            blockx -> m_93288758(
                blockx,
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
        this.m_97099237(
            Blocks.SWEET_BERRY_BUSH,
            blockx -> m_93288758(
                blockx,
                LootTable.m_10529673()
                    .m_97892346(
                        LootPool.m_03575317()
                            .m_23307571(C_15427523.m_71307589(Blocks.SWEET_BERRY_BUSH).m_40194519(BerryBushBlock.AGE, 3))
                            .m_37024736(ItemLootEntry.m_01509896(Items.SWEET_BERRIES))
                            .m_90047213(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                            .m_90047213(C_89068746.m_77551130(Enchantments.FORTUNE))
                    )
                    .m_97892346(
                        LootPool.m_03575317()
                            .m_23307571(C_15427523.m_71307589(Blocks.SWEET_BERRY_BUSH).m_40194519(BerryBushBlock.AGE, 2))
                            .m_37024736(ItemLootEntry.m_01509896(Items.SWEET_BERRIES))
                            .m_90047213(SetCountFunction.m_58223469(RandomNumberBounds.between(1.0F, 2.0F)))
                            .m_90047213(C_89068746.m_77551130(Enchantments.FORTUNE))
                    )
            )
        );
        this.m_97099237(Blocks.BROWN_MUSHROOM_BLOCK, blockx -> m_34059040(blockx, Blocks.BROWN_MUSHROOM));
        this.m_97099237(Blocks.RED_MUSHROOM_BLOCK, blockx -> m_34059040(blockx, Blocks.RED_MUSHROOM));
        this.m_97099237(Blocks.COAL_ORE, blockx -> m_20008481(blockx, Items.COAL));
        this.m_97099237(Blocks.EMERALD_ORE, blockx -> m_20008481(blockx, Items.EMERALD));
        this.m_97099237(Blocks.QUARTZ_ORE, blockx -> m_20008481(blockx, Items.QUARTZ));
        this.m_97099237(Blocks.DIAMOND_ORE, blockx -> m_20008481(blockx, Items.DIAMOND));
        this.m_97099237(
            Blocks.LAPIS_ORE,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx,
                    ItemLootEntry.m_01509896(Items.LAPIS_LAZULI)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 9.0F)))
                        .m_09421508(C_89068746.m_34985938(Enchantments.FORTUNE))
                )
            )
        );
        this.m_97099237(Blocks.WEB, blockx -> m_84478768(blockx, (LootPoolEntry.C_09689338<?>)m_73059353(blockx, ItemLootEntry.m_01509896(Items.STRING))));
        this.m_97099237(
            Blocks.DEADBUSH,
            blockx -> m_44196159(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx, ItemLootEntry.m_01509896(Items.STICK).m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(0.0F, 2.0F)))
                )
            )
        );
        this.m_97099237(Blocks.SEA_GRASS, C_63583284::m_53307033);
        this.m_97099237(Blocks.VINE, C_63583284::m_53307033);
        this.m_77462484(Blocks.TALL_SEAGRASS, m_53307033(Blocks.SEA_GRASS));
        this.m_77462484(Blocks.LARGE_FERN, m_53307033(Blocks.FERN));
        this.m_97099237(
            Blocks.TALL_GRASS,
            blockx -> m_44196159(
                Blocks.GRASS,
                ((C_45632107.C_52270626)((C_45632107.C_52270626)m_73059353(blockx, ItemLootEntry.m_01509896(Items.WHEAT_SEEDS)))
                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(BushBlock.HALF, Half.LOWER)))
                    .m_38904160(RandomChanceCondition.m_73861721(0.125F))
            )
        );
        this.m_97099237(Blocks.MELON_STEM, blockx -> m_03890930(blockx, Items.MELON_SEEDS));
        this.m_97099237(Blocks.PUMPKIN_STEM, blockx -> m_03890930(blockx, Items.PUMPKIN_SEEDS));
        this.m_97099237(
            Blocks.CHORUS_FLOWER,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_57867773(C_47931295.m_03945948(1))
                        .m_37024736(
                            ((C_45632107.C_52270626)m_73059353(blockx, ItemLootEntry.m_01509896(blockx)))
                                .m_38904160(EntityPropertiesCondition.m_18502299(LootContext.EntityTarget.THIS))
                        )
                )
        );
        this.m_97099237(Blocks.FERN, C_63583284::m_58658556);
        this.m_97099237(Blocks.GRASS, C_63583284::m_58658556);
        this.m_97099237(
            Blocks.GLOWSTONE,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx,
                    ItemLootEntry.m_01509896(Items.GLOWSTONE_DUST)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_43039920(1, 4)))
                )
            )
        );
        this.m_97099237(
            Blocks.MELON_BLOCK,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx,
                    ItemLootEntry.m_01509896(Items.MELON_SLICE)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(3.0F, 7.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_44876593(9)))
                )
            )
        );
        this.m_97099237(
            Blocks.REDSTONE_ORE,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx,
                    ItemLootEntry.m_01509896(Items.REDSTONE)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(4.0F, 5.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                )
            )
        );
        this.m_97099237(
            Blocks.SEA_LANTERN,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_93288758(
                    blockx,
                    ItemLootEntry.m_01509896(Items.PRISMARINE_CRYSTALS)
                        .m_09421508(SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 3.0F)))
                        .m_09421508(C_89068746.m_77551130(Enchantments.FORTUNE))
                        .m_09421508(C_18321779.m_01519936(C_41147915.m_43039920(1, 5)))
                )
            )
        );
        this.m_97099237(
            Blocks.NETHER_WART,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    m_93288758(
                        blockx,
                        LootPool.m_03575317()
                            .m_57867773(C_47931295.m_03945948(1))
                            .m_37024736(
                                ItemLootEntry.m_01509896(Items.NETHER_WART)
                                    .m_09421508(
                                        SetCountFunction.m_58223469(RandomNumberBounds.between(2.0F, 4.0F))
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(NetherWartBlock.AGE, 3))
                                    )
                                    .m_09421508(
                                        C_89068746.m_77551130(Enchantments.FORTUNE)
                                            .m_40608284(C_15427523.m_71307589(blockx).m_40194519(NetherWartBlock.AGE, 3))
                                    )
                            )
                    )
                )
        );
        this.m_97099237(
            Blocks.SNOW_LAYER,
            blockx -> LootTable.m_10529673()
                .m_97892346(
                    LootPool.m_03575317()
                        .m_23307571(EntityPropertiesCondition.m_18502299(LootContext.EntityTarget.THIS))
                        .m_37024736(
                            C_36232424.m_93312085(
                                C_36232424.m_93312085(
                                        ItemLootEntry.m_01509896(Items.SNOWBALL).m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 1)),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 2))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 3))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(3))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 4))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(4))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 5))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(5))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 6))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(6))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL)
                                            .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 7))
                                            .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(7))),
                                        ItemLootEntry.m_01509896(Items.SNOWBALL).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(8)))
                                    )
                                    .m_38904160(f_34952289),
                                C_36232424.m_93312085(
                                    ItemLootEntry.m_01509896(blockx).m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 1)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 2)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(3)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 3)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(4)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 4)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(5)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 5)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(6)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 6)),
                                    ItemLootEntry.m_01509896(blockx)
                                        .m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(7)))
                                        .m_38904160(C_15427523.m_71307589(blockx).m_40194519(SnowLayerBlock.LAYERS, 7)),
                                    ItemLootEntry.m_01509896(Blocks.SNOW)
                                )
                            )
                        )
                )
        );
        this.m_97099237(
            Blocks.GRAVEL,
            blockx -> m_89803343(
                blockx,
                m_73059353(
                    blockx,
                    ItemLootEntry.m_01509896(Items.FLINT)
                        .m_38904160(C_52452108.m_74529658(Enchantments.FORTUNE, 0.1F, 0.14285715F, 0.25F, 1.0F))
                        .m_54230100(ItemLootEntry.m_01509896(blockx))
                )
            )
        );
        this.m_97099237(
            Blocks.CAMPFIRE,
            blockx -> m_89803343(
                blockx,
                (LootPoolEntry.C_09689338<?>)m_73059353(
                    blockx, ItemLootEntry.m_01509896(Items.CHARCOAL).m_09421508(SetCountFunction.m_58223469(C_47931295.m_03945948(2)))
                )
            )
        );
        this.m_37952506(Blocks.GLASS);
        this.m_37952506(Blocks.WHITE_STAINED_GLASS);
        this.m_37952506(Blocks.ORANGE_STAINED_GLASS);
        this.m_37952506(Blocks.MAGENTA_STAINED_GLASS);
        this.m_37952506(Blocks.LIGHT_BLUE_STAINED_GLASS);
        this.m_37952506(Blocks.YELLOW_STAINED_GLASS);
        this.m_37952506(Blocks.LIME_STAINED_GLASS);
        this.m_37952506(Blocks.PINK_STAINED_GLASS);
        this.m_37952506(Blocks.GRAY_STAINED_GLASS);
        this.m_37952506(Blocks.LIGHT_GRAY_STAINED_GLASS);
        this.m_37952506(Blocks.CYAN_STAINED_GLASS);
        this.m_37952506(Blocks.PURPLE_STAINED_GLASS);
        this.m_37952506(Blocks.BLUE_STAINED_GLASS);
        this.m_37952506(Blocks.BROWN_STAINED_GLASS);
        this.m_37952506(Blocks.GREEN_STAINED_GLASS);
        this.m_37952506(Blocks.RED_STAINED_GLASS);
        this.m_37952506(Blocks.BLACK_STAINED_GLASS);
        this.m_37952506(Blocks.GLASS_PANE);
        this.m_37952506(Blocks.WHITE_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.ORANGE_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.MAGENTA_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.YELLOW_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.LIME_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.PINK_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.GRAY_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.CYAN_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.PURPLE_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.BLUE_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.BROWN_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.GREEN_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.RED_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.BLACK_STAINED_GLASS_PANE);
        this.m_37952506(Blocks.ICE);
        this.m_37952506(Blocks.PACKED_ICE);
        this.m_37952506(Blocks.BLUE_ICE);
        this.m_37952506(Blocks.TURTLE_EGG);
        this.m_37952506(Blocks.MUSHROOM_STEM);
        this.m_37952506(Blocks.DEAD_TUBE_CORAL);
        this.m_37952506(Blocks.DEAD_BRAIN_CORAL);
        this.m_37952506(Blocks.DEAD_BUBBLE_CORAL);
        this.m_37952506(Blocks.DEAD_FIRE_CORAL);
        this.m_37952506(Blocks.DEAD_HORN_CORAL);
        this.m_37952506(Blocks.TUBE_CORAL);
        this.m_37952506(Blocks.BRAIN_CORAL);
        this.m_37952506(Blocks.BUBBLE_CORAL);
        this.m_37952506(Blocks.FIRE_CORAL);
        this.m_37952506(Blocks.HORN_CORAL);
        this.m_37952506(Blocks.DEAD_TUBE_CORAL_FAN);
        this.m_37952506(Blocks.DEAD_BRAIN_CORAL_FAN);
        this.m_37952506(Blocks.DEAD_BUBBLE_CORAL_FAN);
        this.m_37952506(Blocks.DEAD_FIRE_CORAL_FAN);
        this.m_37952506(Blocks.DEAD_HORN_CORAL_FAN);
        this.m_37952506(Blocks.TUBE_CORAL_FAN);
        this.m_37952506(Blocks.BRAIN_CORAL_FAN);
        this.m_37952506(Blocks.BUBBLE_CORAL_FAN);
        this.m_37952506(Blocks.FIRE_CORAL_FAN);
        this.m_37952506(Blocks.HORN_CORAL_FAN);
        this.m_60624138(Blocks.INFESTED_STONE, Blocks.STONE);
        this.m_60624138(Blocks.INFESTED_COBBLESTONE, Blocks.COBBLESTONE);
        this.m_60624138(Blocks.INFESTED_STONE_BRICKS, Blocks.STONE_BRICKS);
        this.m_60624138(Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
        this.m_60624138(Blocks.INFESTED_CRACKED_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        this.m_60624138(Blocks.INFESTED_CHISELED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
        this.m_77462484(Blocks.CAKE, m_86247022());
        this.m_77462484(Blocks.ATTACHED_PUMPKIN_STEM, m_86247022());
        this.m_77462484(Blocks.ATTACHED_MELON_STEM, m_86247022());
        this.m_77462484(Blocks.FROSTED_ICE, m_86247022());
        this.m_77462484(Blocks.MOB_SPAWNER, m_86247022());
        Set<Identifier> set = Sets.newHashSet();

        for (Block block : Registry.BLOCK) {
            Identifier identifier = block.getLootTable();
            if (identifier != BuiltInLootTables.EMPTY && set.add(identifier)) {
                LootTable.C_96647086 c_96647086 = this.f_14537958.remove(identifier);
                if (c_96647086 == null) {
                    throw new IllegalStateException(String.format("Missing loottable '%s' for '%s'", identifier, Registry.BLOCK.getKey(block)));
                }

                biConsumer.accept(identifier, c_96647086);
            }
        }

        if (!this.f_14537958.isEmpty()) {
            throw new IllegalStateException("Created block loot tables for non-blocks: " + this.f_14537958.keySet());
        }
    }

    public void m_20770328(Block block) {
        this.m_97099237(block, blockx -> m_83281118(((FlowerPotBlock)blockx).m_90858609()));
    }

    public void m_60624138(Block block, Block block2) {
        this.m_77462484(block, m_60841190(block2));
    }

    public void m_18133326(Block block, ItemLike itemLike) {
        this.m_77462484(block, m_89014379(itemLike));
    }

    public void m_37952506(Block block) {
        this.m_60624138(block, block);
    }

    public void m_31928298(Block block) {
        this.m_18133326(block, block);
    }

    private void m_97099237(Block block, Function<Block, LootTable.C_96647086> function) {
        this.m_77462484(block, function.apply(block));
    }

    private void m_77462484(Block block, LootTable.C_96647086 c_96647086) {
        this.f_14537958.put(block.getLootTable(), c_96647086);
    }
}

