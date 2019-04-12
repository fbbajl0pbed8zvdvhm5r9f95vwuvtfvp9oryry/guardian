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

public class C_2823217 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    private static final LootEntityProperty.C_4630898 f_7051493 = C_9871839.m_5398114(
        ItemPredicate.Builder.item().m_5936219(new EnchantmentPredicate(Enchantments.SILK_TOUCH, NumberPredicate.Ints.ofAtLeast(1)))
    );
    private static final LootEntityProperty.C_4630898 f_0597977 = f_7051493.m_7027678();
    private static final LootEntityProperty.C_4630898 f_1279821 = C_9871839.m_5398114(ItemPredicate.Builder.item().of(Items.SHEARS));
    private static final LootEntityProperty.C_4630898 f_2531399 = f_1279821.m_8399160(f_7051493);
    private static final LootEntityProperty.C_4630898 f_4591632 = f_2531399.m_7027678();
    private static final Set<Item> f_9302761 = Stream.of(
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
    private static final float[] f_7312667 = new float[]{0.05F, 0.0625F, 0.083333336F, 0.1F};
    private static final float[] f_8370086 = new float[]{0.025F, 0.027777778F, 0.03125F, 0.041666668F, 0.1F};
    private final Map<Identifier, LootTable.C_7790605> f_9346775 = Maps.newHashMap();

    private static <T> T m_3229080(ItemLike itemLike, C_1372895<T> c_1372895) {
        return !f_9302761.contains(itemLike.asItem()) ? c_1372895.m_3536775(C_2363830.m_0022691()) : c_1372895.m_8253250();
    }

    private static <T> T m_2437258(ItemLike itemLike, C_1248227<T> c_1248227) {
        return !f_9302761.contains(itemLike.asItem()) ? c_1248227.m_3259801(C_0515710.m_0726878()) : c_1248227.m_8253250();
    }

    private static LootTable.C_7790605 m_9364358(ItemLike itemLike) {
        return LootTable.m_5881852()
            .m_0503544(m_2437258(itemLike, LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(itemLike))));
    }

    private static LootTable.C_7790605 m_9275393(Block block, LootEntityProperty.C_4630898 c_4630898, LootPoolEntry.C_6897528<?> c_6897528) {
        return LootTable.m_5881852()
            .m_0503544(
                LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(block).m_3259801(c_4630898).m_9377052(c_6897528))
            );
    }

    private static LootTable.C_7790605 m_2730453(Block block, LootPoolEntry.C_6897528<?> c_6897528) {
        return m_9275393(block, f_7051493, c_6897528);
    }

    private static LootTable.C_7790605 m_2097928(Block block, LootPoolEntry.C_6897528<?> c_6897528) {
        return m_9275393(block, f_1279821, c_6897528);
    }

    private static LootTable.C_7790605 m_4530391(Block block, LootPoolEntry.C_6897528<?> c_6897528) {
        return m_9275393(block, f_2531399, c_6897528);
    }

    private static LootTable.C_7790605 m_9529112(Block block, ItemLike itemLike) {
        return m_2730453(block, (LootPoolEntry.C_6897528<?>)m_2437258(block, ItemLootEntry.m_5494999(itemLike)));
    }

    private static LootTable.C_7790605 m_0343872(ItemLike itemLike, C_1018704 c_1018704) {
        return LootTable.m_5881852()
            .m_0503544(
                LootPool.m_1751991()
                    .m_1978498(C_8416772.m_4862033(1))
                    .m_1067004(
                        (LootPoolEntry.C_6897528<?>)m_3229080(itemLike, ItemLootEntry.m_5494999(itemLike).m_3536775(SetCountFunction.m_6292668(c_1018704)))
                    )
            );
    }

    private static LootTable.C_7790605 m_9046808(Block block, ItemLike itemLike, C_1018704 c_1018704) {
        return m_2730453(
            block, (LootPoolEntry.C_6897528<?>)m_3229080(block, ItemLootEntry.m_5494999(itemLike).m_3536775(SetCountFunction.m_6292668(c_1018704)))
        );
    }

    private static LootTable.C_7790605 m_5549670(ItemLike itemLike) {
        return LootTable.m_5881852()
            .m_0503544(LootPool.m_1751991().m_3259801(f_7051493).m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(itemLike)));
    }

    private static LootTable.C_7790605 m_5516026(ItemLike itemLike) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(Blocks.FLOWER_POT, LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(Blocks.FLOWER_POT)))
            )
            .m_0503544(m_2437258(itemLike, LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(ItemLootEntry.m_5494999(itemLike))));
    }

    private static LootTable.C_7790605 m_8036282(Block block) {
        return LootTable.m_5881852()
            .m_0503544(
                LootPool.m_1751991()
                    .m_1978498(C_8416772.m_4862033(1))
                    .m_1067004(
                        (LootPoolEntry.C_6897528<?>)m_3229080(
                            block,
                            ItemLootEntry.m_5494999(block)
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_8416772.m_4862033(2))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(SlabBlock.HALF, SlabType.DOUBLE))
                                )
                        )
                    )
            );
    }

    private static <T extends Comparable<T>> LootTable.C_7790605 m_6268329(Block block, Property<T> property, T comparable) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(block).m_3259801(C_6865611.m_5085280(block).m_8940967(property, comparable)))
                )
            );
    }

    private static LootTable.C_7790605 m_0195010(Block block) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(ItemLootEntry.m_5494999(block).m_3536775(C_1686718.m_1610405(C_1686718.C_1099333.f_2801309)))
                )
            );
    }

    private static LootTable.C_7790605 m_0086745(Block block) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(block)
                                .m_3536775(C_1686718.m_1610405(C_1686718.C_1099333.f_2801309))
                                .m_3536775(
                                    C_2678349.m_2391877(C_2678349.C_1106435.f_0822108)
                                        .m_5928329("Lock", "BlockEntityTag.Lock")
                                        .m_5928329("LootTable", "BlockEntityTag.LootTable")
                                        .m_5928329("LootTableSeed", "BlockEntityTag.LootTableSeed")
                                )
                                .m_3536775(C_4751074.m_3076380().m_4597537(C_4516181.m_2555964(ShulkerBoxBlock.f_9006369)))
                        )
                )
            );
    }

    private static LootTable.C_7790605 m_8616849(Block block) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(block)
                                .m_3536775(C_1686718.m_1610405(C_1686718.C_1099333.f_2801309))
                                .m_3536775(C_2678349.m_2391877(C_2678349.C_1106435.f_0822108).m_5928329("Patterns", "BlockEntityTag.Patterns"))
                        )
                )
            );
    }

    private static LootTable.C_7790605 m_2398488(Block block, Item item) {
        return m_2730453(
            block, (LootPoolEntry.C_6897528<?>)m_3229080(block, ItemLootEntry.m_5494999(item).m_3536775(C_9352069.m_6371805(Enchantments.FORTUNE)))
        );
    }

    private static LootTable.C_7790605 m_0376860(Block block, ItemLike itemLike) {
        return m_2730453(
            block,
            (LootPoolEntry.C_6897528<?>)m_3229080(
                block,
                ItemLootEntry.m_5494999(itemLike)
                    .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(-6.0F, 2.0F)))
                    .m_3536775(C_0546124.m_1844475(C_1214231.m_9476918(0)))
            )
        );
    }

    private static LootTable.C_7790605 m_7509095(Block block) {
        return m_2097928(
            block,
            (LootPoolEntry.C_6897528<?>)m_3229080(
                block,
                ItemLootEntry.m_5494999(Items.WHEAT_SEEDS)
                    .m_3259801(RandomChanceCondition.m_7878467(0.125F))
                    .m_3536775(C_9352069.m_3965349(Enchantments.FORTUNE, 2))
            )
        );
    }

    private static LootTable.C_7790605 m_2664724(Block block, Item item) {
        return LootTable.m_5881852()
            .m_0503544(
                m_3229080(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(item)
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.06666667F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 0))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.13333334F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 1))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.2F)).m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 2))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.26666668F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 3))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.33333334F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 4))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.4F)).m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 5))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.46666667F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 6))
                                )
                                .m_3536775(
                                    SetCountFunction.m_6292668(C_2840221.m_4195396(3, 0.53333336F))
                                        .m_3259801(C_6865611.m_5085280(block).m_8940967(StemBlock.AGE, 7))
                                )
                        )
                )
            );
    }

    private static LootTable.C_7790605 m_0796255(ItemLike itemLike) {
        return LootTable.m_5881852()
            .m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_3259801(f_1279821).m_1067004(ItemLootEntry.m_5494999(itemLike)));
    }

    private static LootTable.C_7790605 m_3297809(Block block, Block block2, float... fs) {
        return m_4530391(
                block, ((C_9043935.C_2530295)m_2437258(block, ItemLootEntry.m_5494999(block2))).m_3259801(C_9989529.m_7362119(Enchantments.FORTUNE, fs))
            )
            .m_0503544(
                LootPool.m_1751991()
                    .m_1978498(C_8416772.m_4862033(1))
                    .m_3259801(f_4591632)
                    .m_1067004(
                        ((C_9043935.C_2530295)m_3229080(
                                block, ItemLootEntry.m_5494999(Items.STICK).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                            ))
                            .m_3259801(C_9989529.m_7362119(Enchantments.FORTUNE, 0.02F, 0.022222223F, 0.025F, 0.033333335F, 0.1F))
                    )
            );
    }

    private static LootTable.C_7790605 m_0952430(Block block, Block block2, float... fs) {
        return m_3297809(block, block2, fs)
            .m_0503544(
                LootPool.m_1751991()
                    .m_1978498(C_8416772.m_4862033(1))
                    .m_3259801(f_4591632)
                    .m_1067004(
                        ((C_9043935.C_2530295)m_2437258(block, ItemLootEntry.m_5494999(Items.APPLE)))
                            .m_3259801(C_9989529.m_7362119(Enchantments.FORTUNE, 0.005F, 0.0055555557F, 0.00625F, 0.008333334F, 0.025F))
                    )
            );
    }

    private static LootTable.C_7790605 m_1159403(Block block, Item item, Item item2, LootEntityProperty.C_4630898 c_4630898) {
        return m_3229080(
            block,
            LootTable.m_5881852()
                .m_0503544(LootPool.m_1751991().m_1067004(ItemLootEntry.m_5494999(item).m_3259801(c_4630898).m_9377052(ItemLootEntry.m_5494999(item2))))
                .m_0503544(
                    LootPool.m_1751991()
                        .m_3259801(c_4630898)
                        .m_1067004(ItemLootEntry.m_5494999(item2).m_3536775(C_9352069.m_0648137(Enchantments.FORTUNE, 0.5714286F, 3)))
                )
        );
    }

    public static LootTable.C_7790605 m_3769395() {
        return LootTable.m_5881852();
    }

    public void accept(BiConsumer<Identifier, LootTable.C_7790605> biConsumer) {
        this.m_0404234(Blocks.GRANITE);
        this.m_0404234(Blocks.POLISHED_GRANITE);
        this.m_0404234(Blocks.DIORITE);
        this.m_0404234(Blocks.POLISHED_DIORITE);
        this.m_0404234(Blocks.ANDESITE);
        this.m_0404234(Blocks.POLISHED_ANDESITE);
        this.m_0404234(Blocks.DIRT);
        this.m_0404234(Blocks.COARSE_DIRT);
        this.m_0404234(Blocks.COBBLESTONE);
        this.m_0404234(Blocks.OAK_PLANKS);
        this.m_0404234(Blocks.SPRUCE_PLANKS);
        this.m_0404234(Blocks.BIRCH_PLANKS);
        this.m_0404234(Blocks.JUNGLE_PLANKS);
        this.m_0404234(Blocks.ACACIA_PLANKS);
        this.m_0404234(Blocks.DARK_OAK_PLANKS);
        this.m_0404234(Blocks.OAK_SAPLING);
        this.m_0404234(Blocks.ALL);
        this.m_0404234(Blocks.BIRCH_SAPLING);
        this.m_0404234(Blocks.JUNGLE_SAPLING);
        this.m_0404234(Blocks.ACACIA_SAPLING);
        this.m_0404234(Blocks.DARK_OAK_SAPLING);
        this.m_0404234(Blocks.SAND);
        this.m_0404234(Blocks.RED_SAND);
        this.m_0404234(Blocks.GOLD_ORE);
        this.m_0404234(Blocks.IRON_ORE);
        this.m_0404234(Blocks.OAK_LOG);
        this.m_0404234(Blocks.SPRUCE_LOG);
        this.m_0404234(Blocks.BIRCH_LOG);
        this.m_0404234(Blocks.JUNGLE_LOG);
        this.m_0404234(Blocks.ACACIA_LOG);
        this.m_0404234(Blocks.DARK_OAK_LOG);
        this.m_0404234(Blocks.STRIPPED_SPRUCE_LOG);
        this.m_0404234(Blocks.STRIPPED_BIRCH_LOG);
        this.m_0404234(Blocks.STRIPPED_JUNGLE_LOG);
        this.m_0404234(Blocks.STRIPPED_ACACIA_LOG);
        this.m_0404234(Blocks.STRIPPED_DARK_OAK_LOG);
        this.m_0404234(Blocks.STRIPPED_OAK_LOG);
        this.m_0404234(Blocks.OAK_WOOD);
        this.m_0404234(Blocks.SPRUCE_WOOD);
        this.m_0404234(Blocks.BIRCH_WOOD);
        this.m_0404234(Blocks.JUNGLE_WOOD);
        this.m_0404234(Blocks.ACACIA_WOOD);
        this.m_0404234(Blocks.DARK_OAK_WOOD);
        this.m_0404234(Blocks.STRIPPED_OAK_WOOD);
        this.m_0404234(Blocks.STRIPPED_SPRUCE_WOOD);
        this.m_0404234(Blocks.STRIPPED_BIRCH_WOOD);
        this.m_0404234(Blocks.STRIPPED_JUNGLE_WOOD);
        this.m_0404234(Blocks.STRIPPED_ACACIA_WOOD);
        this.m_0404234(Blocks.STRIPPED_DARK_OAK_WOOD);
        this.m_0404234(Blocks.SPONGE);
        this.m_0404234(Blocks.WET_SPONGE);
        this.m_0404234(Blocks.LAPIS_BLOCK);
        this.m_0404234(Blocks.SANDSTONE);
        this.m_0404234(Blocks.CHISELED_SANDSTONE);
        this.m_0404234(Blocks.CUT_SANDSTONE);
        this.m_0404234(Blocks.NOTE_BLOCK);
        this.m_0404234(Blocks.POWERED_RAIL);
        this.m_0404234(Blocks.DETECTOR_RAIL);
        this.m_0404234(Blocks.STICKY_PISTON);
        this.m_0404234(Blocks.PISTON);
        this.m_0404234(Blocks.WHITE_WOOL);
        this.m_0404234(Blocks.ORANGE_WOOL);
        this.m_0404234(Blocks.MAGENTA_WOOL);
        this.m_0404234(Blocks.LIGHT_BLUE_WOOL);
        this.m_0404234(Blocks.YELLOW_WOOL);
        this.m_0404234(Blocks.LIME_WOOL);
        this.m_0404234(Blocks.PINK_WOOL);
        this.m_0404234(Blocks.GRAY_WOOL);
        this.m_0404234(Blocks.LIGHT_GRAY_WOOL);
        this.m_0404234(Blocks.CYAN_WOOL);
        this.m_0404234(Blocks.PURPLE_WOOL);
        this.m_0404234(Blocks.BLUE_WOOL);
        this.m_0404234(Blocks.BROWN_WOOL);
        this.m_0404234(Blocks.GREEN_WOOL);
        this.m_0404234(Blocks.RED_WOOL);
        this.m_0404234(Blocks.BLACK_WOOL);
        this.m_0404234(Blocks.DANDELION);
        this.m_0404234(Blocks.POPPY);
        this.m_0404234(Blocks.BLUE_ORCHID);
        this.m_0404234(Blocks.ALLIUM);
        this.m_0404234(Blocks.AZURE_BLUET);
        this.m_0404234(Blocks.RED_TULIP);
        this.m_0404234(Blocks.ORANGE_TULIP);
        this.m_0404234(Blocks.WHITE_TULIP);
        this.m_0404234(Blocks.PINK_TULIP);
        this.m_0404234(Blocks.OXEYE_DAISY);
        this.m_0404234(Blocks.CORNFLOWER);
        this.m_0404234(Blocks.WITHER_ROSE);
        this.m_0404234(Blocks.LILY_OF_THE_VALLEY);
        this.m_0404234(Blocks.BROWN_MUSHROOM);
        this.m_0404234(Blocks.RED_MUSHROOM);
        this.m_0404234(Blocks.GOLD_BLOCK);
        this.m_0404234(Blocks.IRON_BLOCK);
        this.m_0404234(Blocks.BRICKS);
        this.m_0404234(Blocks.MOSSY_COBBLESTONE);
        this.m_0404234(Blocks.OBSIDIAN);
        this.m_0404234(Blocks.TORCH);
        this.m_0404234(Blocks.OAK_STAIRS);
        this.m_0404234(Blocks.REDSTONE_WIRE);
        this.m_0404234(Blocks.DIAMOND_BLOCK);
        this.m_0404234(Blocks.CRAFTING_TABLE);
        this.m_0404234(Blocks.OAK_STANDING_SIGN);
        this.m_0404234(Blocks.SPRUCE_STANDING_SIGN);
        this.m_0404234(Blocks.BIRCH_STANDING_SIGN);
        this.m_0404234(Blocks.ACACIA_STANDING_SIGN);
        this.m_0404234(Blocks.JUNGLE_STANDING_SIGN);
        this.m_0404234(Blocks.DARK_OAK_STANDING_SIGN);
        this.m_0404234(Blocks.LADDER);
        this.m_0404234(Blocks.RAIL);
        this.m_0404234(Blocks.COBBLESTONE_STAIRS);
        this.m_0404234(Blocks.LEVER);
        this.m_0404234(Blocks.STONE_PRESSURE_PLATE);
        this.m_0404234(Blocks.OAK_PRESSURE_PLATE);
        this.m_0404234(Blocks.SPRUCE_PRESSURE_PLATE);
        this.m_0404234(Blocks.BIRCH_PRESSURE_PLATE);
        this.m_0404234(Blocks.JUNGLE_PRESSURE_PLATE);
        this.m_0404234(Blocks.ACACIA_PRESSURE_PLATE);
        this.m_0404234(Blocks.DARK_OAK_PRESSURE_PLATE);
        this.m_0404234(Blocks.REDSTONE_TORCH);
        this.m_0404234(Blocks.STONE_BUTTON);
        this.m_0404234(Blocks.CACTUS);
        this.m_0404234(Blocks.REEDS);
        this.m_0404234(Blocks.JUKEBOX);
        this.m_0404234(Blocks.FENCE);
        this.m_0404234(Blocks.PUMPKIN);
        this.m_0404234(Blocks.NETHERRACK);
        this.m_0404234(Blocks.SOUL_SAND);
        this.m_0404234(Blocks.CARVED_PUMPKIN);
        this.m_0404234(Blocks.LIT_PUMPKIN);
        this.m_0404234(Blocks.REPEATER);
        this.m_0404234(Blocks.OAK_TRAPDOOR);
        this.m_0404234(Blocks.SPRUCE_TRAPDOOR);
        this.m_0404234(Blocks.BIRCH_TRAPDOOR);
        this.m_0404234(Blocks.JUNGLE_TRAPDOOR);
        this.m_0404234(Blocks.ACACIA_TRAPDOOR);
        this.m_0404234(Blocks.DARK_OAK_TRAPDOOR);
        this.m_0404234(Blocks.STONE_BRICKS);
        this.m_0404234(Blocks.MOSSY_STONE_BRICKS);
        this.m_0404234(Blocks.CRACKED_STONE_BRICKS);
        this.m_0404234(Blocks.CHISELED_STONE_BRICKS);
        this.m_0404234(Blocks.IRON_BARS);
        this.m_0404234(Blocks.FENCE_GATE);
        this.m_0404234(Blocks.BRICK_STAIRS);
        this.m_0404234(Blocks.STONE_BRICK_STAIRS);
        this.m_0404234(Blocks.LILY_PAD);
        this.m_0404234(Blocks.NETHER_BRICKS);
        this.m_0404234(Blocks.NETHER_BRICK_FENCE);
        this.m_0404234(Blocks.NETHER_BRICK_STAIRS);
        this.m_0404234(Blocks.CAULDRON);
        this.m_0404234(Blocks.END_STONE);
        this.m_0404234(Blocks.REDSTONE_LAMP);
        this.m_0404234(Blocks.SANDSTONE_STAIRS);
        this.m_0404234(Blocks.TRIPWIRE_HOOK);
        this.m_0404234(Blocks.EMERALD_BLOCK);
        this.m_0404234(Blocks.SPRUCE_STAIRS);
        this.m_0404234(Blocks.BIRCH_STAIRS);
        this.m_0404234(Blocks.JUNGLE_STAIRS);
        this.m_0404234(Blocks.COBBLESTONE_WALL);
        this.m_0404234(Blocks.MOSSY_COBBLESTONE_WALL);
        this.m_0404234(Blocks.FLOWER_POT);
        this.m_0404234(Blocks.OAK_BUTTON);
        this.m_0404234(Blocks.SPRUCE_BUTTON);
        this.m_0404234(Blocks.BIRCH_BUTTON);
        this.m_0404234(Blocks.JUNGLE_BUTTON);
        this.m_0404234(Blocks.ACACIA_BUTTON);
        this.m_0404234(Blocks.DARK_OAK_BUTTON);
        this.m_0404234(Blocks.SKELETON_SKULL);
        this.m_0404234(Blocks.WITHER_SKELETON_SKULL);
        this.m_0404234(Blocks.ZOMBIE_HEAD);
        this.m_0404234(Blocks.CREEPER_HEAD);
        this.m_0404234(Blocks.DRAGON_HEAD);
        this.m_0404234(Blocks.ANVIL);
        this.m_0404234(Blocks.CHIPPED_ANVIL);
        this.m_0404234(Blocks.DAMAGED_ANVIL);
        this.m_0404234(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE);
        this.m_0404234(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE);
        this.m_0404234(Blocks.COMPARATOR);
        this.m_0404234(Blocks.DAYLIGHT_DETECTOR);
        this.m_0404234(Blocks.REDSTONE_BLOCK);
        this.m_0404234(Blocks.QUARTZ_BLOCK);
        this.m_0404234(Blocks.CHISELED_QUARTZ_BLOCK);
        this.m_0404234(Blocks.QUARTZ_PILLAR);
        this.m_0404234(Blocks.QUARTZ_STAIRS);
        this.m_0404234(Blocks.ACTIVATOR_RAIL);
        this.m_0404234(Blocks.WHITE_TERRACOTTA);
        this.m_0404234(Blocks.ORANGE_TERRACOTTA);
        this.m_0404234(Blocks.MAGENTA_TERRACOTTA);
        this.m_0404234(Blocks.LIGHT_BLUE_TERRACOTTA);
        this.m_0404234(Blocks.YELLOW_TERRACOTTA);
        this.m_0404234(Blocks.LIME_TERRACOTTA);
        this.m_0404234(Blocks.PINK_TERRACOTTA);
        this.m_0404234(Blocks.GRAY_TERRACOTTA);
        this.m_0404234(Blocks.LIGHT_GRAY_TERRACOTTA);
        this.m_0404234(Blocks.CYAN_TERRACOTTA);
        this.m_0404234(Blocks.PURPLE_TERRACOTTA);
        this.m_0404234(Blocks.BLUE_TERRACOTTA);
        this.m_0404234(Blocks.BROWN_TERRACOTTA);
        this.m_0404234(Blocks.GREEN_TERRACOTTA);
        this.m_0404234(Blocks.RED_TERRACOTTA);
        this.m_0404234(Blocks.BLACK_TERRACOTTA);
        this.m_0404234(Blocks.ACACIA_STAIRS);
        this.m_0404234(Blocks.DARK_OAK_STAIRS);
        this.m_0404234(Blocks.SLIME);
        this.m_0404234(Blocks.IRON_TRAPDOOR);
        this.m_0404234(Blocks.PRISMARINE);
        this.m_0404234(Blocks.PRISMARINE_BRICKS);
        this.m_0404234(Blocks.DARK_PRISMARINE);
        this.m_0404234(Blocks.PRISMARINE_STAIRS);
        this.m_0404234(Blocks.PRISMARINE_BRICK_STAIRS);
        this.m_0404234(Blocks.DARK_PRISMARINE_STAIRS);
        this.m_0404234(Blocks.HAY);
        this.m_0404234(Blocks.WHITE_CARPET);
        this.m_0404234(Blocks.ORANGE_CARPET);
        this.m_0404234(Blocks.MAGENTA_CARPET);
        this.m_0404234(Blocks.LIGHT_BLUE_CARPET);
        this.m_0404234(Blocks.YELLOW_CARPET);
        this.m_0404234(Blocks.LIME_CARPET);
        this.m_0404234(Blocks.PINK_CARPET);
        this.m_0404234(Blocks.GRAY_CARPET);
        this.m_0404234(Blocks.LIGHT_GRAY_CARPET);
        this.m_0404234(Blocks.CYAN_CARPET);
        this.m_0404234(Blocks.PURPLE_CARPET);
        this.m_0404234(Blocks.BLUE_CARPET);
        this.m_0404234(Blocks.BROWN_CARPET);
        this.m_0404234(Blocks.GREEN_CARPET);
        this.m_0404234(Blocks.RED_CARPET);
        this.m_0404234(Blocks.BLACK_CARPET);
        this.m_0404234(Blocks.HARDENED_CLAY);
        this.m_0404234(Blocks.COAL_BLOCK);
        this.m_0404234(Blocks.RED_SANDSTONE);
        this.m_0404234(Blocks.CHISELED_RED_SANDSTONE);
        this.m_0404234(Blocks.CUT_RED_SANDSTONE);
        this.m_0404234(Blocks.RED_SANDSTONE_STAIRS);
        this.m_0404234(Blocks.SMOOTH_STONE);
        this.m_0404234(Blocks.SMOOTH_SANDSTONE);
        this.m_0404234(Blocks.SMOOTH_QUARTZ);
        this.m_0404234(Blocks.SMOOTH_RED_SANDSTONE);
        this.m_0404234(Blocks.SPRUCE_FENCE_GATE);
        this.m_0404234(Blocks.BIRCH_FENCE_GATE);
        this.m_0404234(Blocks.JUNGLE_FENCE_GATE);
        this.m_0404234(Blocks.ACACIA_FENCE_GATE);
        this.m_0404234(Blocks.DARK_OAK_FENCE_GATE);
        this.m_0404234(Blocks.SPRUCE_FENCE);
        this.m_0404234(Blocks.BIRCH_FENCE);
        this.m_0404234(Blocks.JUNGLE_FENCE);
        this.m_0404234(Blocks.ACACIA_FENCE);
        this.m_0404234(Blocks.DARK_OAK_FENCE);
        this.m_0404234(Blocks.END_ROD);
        this.m_0404234(Blocks.PURPUR_BLOCK);
        this.m_0404234(Blocks.PURPUR_PILLAR);
        this.m_0404234(Blocks.PURPUR_STAIRS);
        this.m_0404234(Blocks.END_BRICKS);
        this.m_0404234(Blocks.MAGMA);
        this.m_0404234(Blocks.NETHER_WART_BLOCK);
        this.m_0404234(Blocks.RED_NETHER_BRICK);
        this.m_0404234(Blocks.BONE_BLOCK);
        this.m_0404234(Blocks.OBSERVER);
        this.m_0404234(Blocks.WHITE_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.ORANGE_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.MAGENTA_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.YELLOW_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.LIME_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.PINK_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.GRAY_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.SILVER_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.CYAN_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.PURPLE_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.BLUE_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.BROWN_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.GREEN_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.RED_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.BLACK_GLAZED_TERRACOTTA);
        this.m_0404234(Blocks.WHITE_CONCRETE);
        this.m_0404234(Blocks.ORANGE_CONCRETE);
        this.m_0404234(Blocks.MAGENTA_CONCRETE);
        this.m_0404234(Blocks.LIGHT_BLUE_CONCRETE);
        this.m_0404234(Blocks.YELLOW_CONCRETE);
        this.m_0404234(Blocks.LIME_CONCRETE);
        this.m_0404234(Blocks.PINK_CONCRETE);
        this.m_0404234(Blocks.GRAY_CONCRETE);
        this.m_0404234(Blocks.LIGHT_GRAY_CONCRETE);
        this.m_0404234(Blocks.CYAN_CONCRETE);
        this.m_0404234(Blocks.PURPLE_CONCRETE);
        this.m_0404234(Blocks.BLUE_CONCRETE);
        this.m_0404234(Blocks.BROWN_CONCRETE);
        this.m_0404234(Blocks.GREEN_CONCRETE);
        this.m_0404234(Blocks.RED_CONCRETE);
        this.m_0404234(Blocks.BLACK_CONCRETE);
        this.m_0404234(Blocks.WHITE_CONCRETE_POWDER);
        this.m_0404234(Blocks.ORANGE_CONCRETE_POWDER);
        this.m_0404234(Blocks.MAGENTA_CONCRETE_POWDER);
        this.m_0404234(Blocks.LIGHT_BLUE_CONCRETE_POWDER);
        this.m_0404234(Blocks.YELLOW_CONCRETE_POWDER);
        this.m_0404234(Blocks.LIME_CONCRETE_POWDER);
        this.m_0404234(Blocks.PINK_CONCRETE_POWDER);
        this.m_0404234(Blocks.GRAY_CONCRETE_POWDER);
        this.m_0404234(Blocks.LIGHT_GRAY_CONCRETE_POWDER);
        this.m_0404234(Blocks.CYAN_CONCRETE_POWDER);
        this.m_0404234(Blocks.PURPLE_CONCRETE_POWDER);
        this.m_0404234(Blocks.BLUE_CONCRETE_POWDER);
        this.m_0404234(Blocks.BROWN_CONCRETE_POWDER);
        this.m_0404234(Blocks.GREEN_CONCRETE_POWDER);
        this.m_0404234(Blocks.RED_CONCRETE_POWDER);
        this.m_0404234(Blocks.BLACK_CONCRETE_POWDER);
        this.m_0404234(Blocks.KELP);
        this.m_0404234(Blocks.DRIED_KELP_BLOCK);
        this.m_0404234(Blocks.DEAD_TUBE_CORAL_BLOCK);
        this.m_0404234(Blocks.DEAD_BRAIN_CORAL_BLOCK);
        this.m_0404234(Blocks.DEAD_BUBBLE_CORAL_BLOCK);
        this.m_0404234(Blocks.DEAD_FIRE_CORAL_BLOCK);
        this.m_0404234(Blocks.DEAD_HORN_CORAL_BLOCK);
        this.m_0404234(Blocks.CONDUIT);
        this.m_0404234(Blocks.DRAGON_EGG);
        this.m_0404234(Blocks.BAMBOO);
        this.m_0404234(Blocks.POLISHED_GRANITE_STAIRS);
        this.m_0404234(Blocks.SMOOTH_RED_SANDSTONE_STAIRS);
        this.m_0404234(Blocks.MOSSY_STONE_BRICK_STAIRS);
        this.m_0404234(Blocks.POLISHED_DIORITE_STAIRS);
        this.m_0404234(Blocks.MOSSY_COBBLESTONE_STAIRS);
        this.m_0404234(Blocks.END_STONE_BRICK_STAIRS);
        this.m_0404234(Blocks.STONE_STAIRS);
        this.m_0404234(Blocks.SMOOTH_SANDSTONE_STAIRS);
        this.m_0404234(Blocks.SMOOTH_QUARTZ_STAIRS);
        this.m_0404234(Blocks.GRANITE_STAIRS);
        this.m_0404234(Blocks.ANDESITE_STAIRS);
        this.m_0404234(Blocks.RED_NETHER_BRICK_STAIRS);
        this.m_0404234(Blocks.POLISHED_ANDESITE_STAIRS);
        this.m_0404234(Blocks.DIORITE_STAIRS);
        this.m_0404234(Blocks.BRICK_WALL);
        this.m_0404234(Blocks.PRISMARINE_WALL);
        this.m_0404234(Blocks.RED_SANDSTONE_WALL);
        this.m_0404234(Blocks.MOSSY_STONE_BRICK_WALL);
        this.m_0404234(Blocks.GRANITE_WALL);
        this.m_0404234(Blocks.STONE_BRICK_WALL);
        this.m_0404234(Blocks.NETHER_BRICK_WALL);
        this.m_0404234(Blocks.ANDESITE_WALL);
        this.m_0404234(Blocks.RED_NETHER_BRICK_WALL);
        this.m_0404234(Blocks.SANDSTONE_WALL);
        this.m_0404234(Blocks.END_STONE_BRICK_WALL);
        this.m_0404234(Blocks.DIORITE_WALL);
        this.m_0404234(Blocks.LOOM);
        this.m_0404234(Blocks.SCAFFOLDING);
        this.m_8782092(Blocks.FARMLAND, Blocks.DIRT);
        this.m_8782092(Blocks.TRIPWIRE, Items.STRING);
        this.m_8782092(Blocks.GRASS_PATH, Blocks.DIRT);
        this.m_8782092(Blocks.KELP_PLANT, Blocks.KELP);
        this.m_8782092(Blocks.BAMBOO_SAPLING, Blocks.BAMBOO);
        this.m_0222726(Blocks.STONE, blockx -> m_9529112(blockx, Blocks.COBBLESTONE));
        this.m_0222726(Blocks.GRASS_BLOCK, blockx -> m_9529112(blockx, Blocks.DIRT));
        this.m_0222726(Blocks.PODZOL, blockx -> m_9529112(blockx, Blocks.DIRT));
        this.m_0222726(Blocks.MYCELIUM, blockx -> m_9529112(blockx, Blocks.DIRT));
        this.m_0222726(Blocks.TUBE_CORAL_BLOCK, blockx -> m_9529112(blockx, Blocks.DEAD_TUBE_CORAL_BLOCK));
        this.m_0222726(Blocks.BRAIN_CORAL_BLOCK, blockx -> m_9529112(blockx, Blocks.DEAD_BRAIN_CORAL_BLOCK));
        this.m_0222726(Blocks.BUBBLE_CORAL_BLOCK, blockx -> m_9529112(blockx, Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        this.m_0222726(Blocks.FIRE_CORAL_BLOCK, blockx -> m_9529112(blockx, Blocks.DEAD_FIRE_CORAL_BLOCK));
        this.m_0222726(Blocks.HORN_CORAL_BLOCK, blockx -> m_9529112(blockx, Blocks.DEAD_HORN_CORAL_BLOCK));
        this.m_0222726(Blocks.BOOKSHELF, blockx -> m_9046808(blockx, Items.BOOK, C_8416772.m_4862033(3)));
        this.m_0222726(Blocks.CLAY, blockx -> m_9046808(blockx, Items.CLAY_BALL, C_8416772.m_4862033(4)));
        this.m_0222726(Blocks.ENDER_CHEST, blockx -> m_9046808(blockx, Blocks.OBSIDIAN, C_8416772.m_4862033(8)));
        this.m_0222726(Blocks.SNOW, blockx -> m_9046808(blockx, Items.SNOWBALL, C_8416772.m_4862033(4)));
        this.m_5825812(Blocks.CHORUS_PLANT, m_0343872(Items.CHORUS_FRUIT, RandomNumberBounds.between(0.0F, 1.0F)));
        this.m_6088130(Blocks.POTTED_OAK_SAPLING);
        this.m_6088130(Blocks.POTTED_SPRUCE_SAPLING);
        this.m_6088130(Blocks.POTTED_BIRCH_SAPLING);
        this.m_6088130(Blocks.POTTED_JUNGLE_SAPLING);
        this.m_6088130(Blocks.POTTED_ACACIA_SAPLING);
        this.m_6088130(Blocks.POTTED_DARK_OAK_SAPLING);
        this.m_6088130(Blocks.POTTED_FERN);
        this.m_6088130(Blocks.POTTED_DANDELION);
        this.m_6088130(Blocks.POTTED_POPPY);
        this.m_6088130(Blocks.POTTED_BLUE_ORCHID);
        this.m_6088130(Blocks.POTTED_ALLIUM);
        this.m_6088130(Blocks.POTTED_AZURE_BLUET);
        this.m_6088130(Blocks.POTTED_RED_TULIP);
        this.m_6088130(Blocks.POTTED_ORANGE_TULIP);
        this.m_6088130(Blocks.POTTED_WHITE_TULIP);
        this.m_6088130(Blocks.POTTED_PINK_TULIP);
        this.m_6088130(Blocks.POTTED_OXEYE_DAISY);
        this.m_6088130(Blocks.POTTED_CORNFLOWER);
        this.m_6088130(Blocks.POTTED_LILY_OF_THE_VALLEY);
        this.m_6088130(Blocks.POTTED_WITHER_ROSE);
        this.m_6088130(Blocks.POTTED_RED_MUSHROOM);
        this.m_6088130(Blocks.POTTED_BROWN_MUSHROOM);
        this.m_6088130(Blocks.POTTED_DEAD_BUSH);
        this.m_6088130(Blocks.POTTED_CACTUS);
        this.m_6088130(Blocks.POTTED_BAMBOO);
        this.m_0222726(Blocks.ACACIA_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.BIRCH_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.COBBLESTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.DARK_OAK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.DARK_PRISMARINE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.JUNGLE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.NETHER_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.OAK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.PETRIFIED_OAK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.PRISMARINE_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.PRISMARINE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.PURPUR_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.QUARTZ_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.RED_SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.CUT_RED_SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.CUT_SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SPRUCE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.STONE_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.STONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SMOOTH_STONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.POLISHED_GRANITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SMOOTH_RED_SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.MOSSY_STONE_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.POLISHED_DIORITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.MOSSY_COBBLESTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.END_STONE_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SMOOTH_SANDSTONE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.SMOOTH_QUARTZ_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.GRANITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.ANDESITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.RED_NETHER_BRICK_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.POLISHED_ANDESITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.DIORITE_SLAB, C_2823217::m_8036282);
        this.m_0222726(Blocks.ACACIA_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.BIRCH_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.DARK_OAK_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.IRON_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.JUNGLE_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.WOODEN_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.SPRUCE_DOOR, blockx -> m_6268329(blockx, DoorBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.BLACK_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.BLUE_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.BROWN_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.CYAN_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.GRAY_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.GREEN_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.LIGHT_BLUE_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.LIGHT_GRAY_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.LIME_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.MAGENTA_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.PURPLE_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.ORANGE_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.PINK_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.RED_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.WHITE_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.YELLOW_BED, blockx -> m_6268329(blockx, BedBlock.PART, BedPart.HEAD));
        this.m_0222726(Blocks.LILAC, blockx -> m_6268329(blockx, BushBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.SUNFLOWER, blockx -> m_6268329(blockx, BushBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.PEONY, blockx -> m_6268329(blockx, BushBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.ROSE_BUSH, blockx -> m_6268329(blockx, BushBlock.HALF, Half.LOWER));
        this.m_0222726(Blocks.TNT, blockx -> m_6268329(blockx, TntBlock.UNSTABLE, false));
        this.m_0222726(
            Blocks.COCOA,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            (LootPoolEntry.C_6897528<?>)m_3229080(
                                blockx,
                                ItemLootEntry.m_5494999(Items.COCOA_BEANS)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(3)).m_3259801(C_6865611.m_5085280(blockx).m_8940967(CocoaBlock.AGE, 2))
                                    )
                            )
                        )
                )
        );
        this.m_0222726(
            Blocks.SEA_PICKLE,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            (LootPoolEntry.C_6897528<?>)m_3229080(
                                blockx,
                                ItemLootEntry.m_5494999(blockx)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(2))
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SeaPickleBlock.PICKLES, 2))
                                    )
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(3))
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SeaPickleBlock.PICKLES, 3))
                                    )
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(4))
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SeaPickleBlock.PICKLES, 4))
                                    )
                            )
                        )
                )
        );
        this.m_0222726(
            Blocks.COMPOSTER,
            blockx -> LootTable.m_5881852()
                .m_0503544(LootPool.m_1751991().m_1067004((LootPoolEntry.C_6897528<?>)m_3229080(blockx, ItemLootEntry.m_5494999(Items.COMPOSTER))))
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1067004(ItemLootEntry.m_5494999(Items.BONE_MEAL))
                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(ComposterBlock.LEVEL, 8))
                )
        );
        this.m_0222726(Blocks.BEACON, C_2823217::m_0195010);
        this.m_0222726(Blocks.BREWING_STAND, C_2823217::m_0195010);
        this.m_0222726(Blocks.CHEST, C_2823217::m_0195010);
        this.m_0222726(Blocks.DISPENSER, C_2823217::m_0195010);
        this.m_0222726(Blocks.DROPPER, C_2823217::m_0195010);
        this.m_0222726(Blocks.ENCHANTING_TABLE, C_2823217::m_0195010);
        this.m_0222726(Blocks.FURNACE, C_2823217::m_0195010);
        this.m_0222726(Blocks.HOPPER, C_2823217::m_0195010);
        this.m_0222726(Blocks.TRAPPED_CHEST, C_2823217::m_0195010);
        this.m_0222726(Blocks.SMOKER, C_2823217::m_0195010);
        this.m_0222726(Blocks.BLAST_FURNACE, C_2823217::m_0195010);
        this.m_0222726(Blocks.BARREL, C_2823217::m_0195010);
        this.m_0222726(Blocks.CARTOGRAPHY_TABLE, C_2823217::m_0195010);
        this.m_0222726(Blocks.FLETCHING_TABLE, C_2823217::m_0195010);
        this.m_0222726(Blocks.GRINDSTONE, C_2823217::m_0195010);
        this.m_0222726(Blocks.LECTERN, C_2823217::m_0195010);
        this.m_0222726(Blocks.SMITHING_TABLE, C_2823217::m_0195010);
        this.m_0222726(Blocks.STONECUTTER, C_2823217::m_0195010);
        this.m_0222726(Blocks.BELL, C_2823217::m_9364358);
        this.m_0222726(Blocks.LANTERN, C_2823217::m_9364358);
        this.m_0222726(Blocks.SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.BLACK_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.BLUE_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.BROWN_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.CYAN_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.GRAY_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.GREEN_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.LIGHT_BLUE_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.SILVER_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.LIME_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.MAGENTA_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.ORANGE_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.PINK_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.PURPLE_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.RED_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.WHITE_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.YELLOW_SHULKER_BOX, C_2823217::m_0086745);
        this.m_0222726(Blocks.BLACK_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.BLUE_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.BROWN_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.CYAN_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.GRAY_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.GREEN_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.LIGHT_BLUE_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.LIGHT_GRAY_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.LIME_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.MAGENTA_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.ORANGE_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.PINK_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.PURPLE_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.RED_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.WHITE_BANNER, C_2823217::m_8616849);
        this.m_0222726(Blocks.YELLOW_BANNER, C_2823217::m_8616849);
        this.m_0222726(
            Blocks.PLAYER_HEAD,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    m_2437258(
                        blockx,
                        LootPool.m_1751991()
                            .m_1978498(C_8416772.m_4862033(1))
                            .m_1067004(
                                ItemLootEntry.m_5494999(blockx).m_3536775(C_2678349.m_2391877(C_2678349.C_1106435.f_0822108).m_5928329("Owner", "SkullOwner"))
                            )
                    )
                )
        );
        this.m_0222726(Blocks.BIRCH_LEAVES, blockx -> m_3297809(blockx, Blocks.BIRCH_SAPLING, f_7312667));
        this.m_0222726(Blocks.ACACIA_LEAVES, blockx -> m_3297809(blockx, Blocks.ACACIA_SAPLING, f_7312667));
        this.m_0222726(Blocks.JUNGLE_LEAVES, blockx -> m_3297809(blockx, Blocks.JUNGLE_SAPLING, f_8370086));
        this.m_0222726(Blocks.SPRUCE_LEAVES, blockx -> m_3297809(blockx, Blocks.ALL, f_7312667));
        this.m_0222726(Blocks.OAK_LEAVES, blockx -> m_0952430(blockx, Blocks.OAK_SAPLING, f_7312667));
        this.m_0222726(Blocks.DARK_OAK_LEAVES, blockx -> m_0952430(blockx, Blocks.DARK_OAK_SAPLING, f_7312667));
        LootEntityProperty.C_4630898 c_4630898 = C_6865611.m_5085280(Blocks.BEETROOTS).m_8940967(BeetrootsBlock.AGE, 3);
        this.m_0222726(Blocks.BEETROOTS, blockx -> m_1159403(blockx, Items.BEETROOT, Items.BEETROOT_SEEDS, c_4630898));
        LootEntityProperty.C_4630898 c_46308982 = C_6865611.m_5085280(Blocks.WHEAT).m_8940967(WheatBlock.AGE, 7);
        this.m_0222726(Blocks.WHEAT, blockx -> m_1159403(blockx, Items.WHEAT, Items.WHEAT_SEEDS, c_46308982));
        LootEntityProperty.C_4630898 c_46308983 = C_6865611.m_5085280(Blocks.CARROTS).m_8940967(CarrotsBlock.AGE, 7);
        this.m_0222726(
            Blocks.CARROTS,
            blockx -> m_3229080(
                blockx,
                LootTable.m_5881852()
                    .m_0503544(LootPool.m_1751991().m_1067004(ItemLootEntry.m_5494999(Items.CARROT)))
                    .m_0503544(
                        LootPool.m_1751991()
                            .m_3259801(c_46308983)
                            .m_1067004(ItemLootEntry.m_5494999(Items.CARROT).m_3536775(C_9352069.m_0648137(Enchantments.FORTUNE, 0.5714286F, 3)))
                    )
            )
        );
        LootEntityProperty.C_4630898 c_46308984 = C_6865611.m_5085280(Blocks.POTATOES).m_8940967(PotatoesBlock.AGE, 7);
        this.m_0222726(
            Blocks.POTATOES,
            blockx -> m_3229080(
                blockx,
                LootTable.m_5881852()
                    .m_0503544(LootPool.m_1751991().m_1067004(ItemLootEntry.m_5494999(Items.POTATO)))
                    .m_0503544(
                        LootPool.m_1751991()
                            .m_3259801(c_46308984)
                            .m_1067004(ItemLootEntry.m_5494999(Items.POTATO).m_3536775(C_9352069.m_0648137(Enchantments.FORTUNE, 0.5714286F, 3)))
                    )
                    .m_0503544(
                        LootPool.m_1751991()
                            .m_3259801(c_46308984)
                            .m_1067004(ItemLootEntry.m_5494999(Items.POISONOUS_POTATO).m_3259801(RandomChanceCondition.m_7878467(0.02F)))
                    )
            )
        );
        this.m_0222726(
            Blocks.SWEET_BERRY_BUSH,
            blockx -> m_3229080(
                blockx,
                LootTable.m_5881852()
                    .m_0503544(
                        LootPool.m_1751991()
                            .m_3259801(C_6865611.m_5085280(Blocks.SWEET_BERRY_BUSH).m_8940967(BerryBushBlock.AGE, 3))
                            .m_1067004(ItemLootEntry.m_5494999(Items.SWEET_BERRIES))
                            .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                            .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                    )
                    .m_0503544(
                        LootPool.m_1751991()
                            .m_3259801(C_6865611.m_5085280(Blocks.SWEET_BERRY_BUSH).m_8940967(BerryBushBlock.AGE, 2))
                            .m_1067004(ItemLootEntry.m_5494999(Items.SWEET_BERRIES))
                            .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(1.0F, 2.0F)))
                            .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                    )
            )
        );
        this.m_0222726(Blocks.BROWN_MUSHROOM_BLOCK, blockx -> m_0376860(blockx, Blocks.BROWN_MUSHROOM));
        this.m_0222726(Blocks.RED_MUSHROOM_BLOCK, blockx -> m_0376860(blockx, Blocks.RED_MUSHROOM));
        this.m_0222726(Blocks.COAL_ORE, blockx -> m_2398488(blockx, Items.COAL));
        this.m_0222726(Blocks.EMERALD_ORE, blockx -> m_2398488(blockx, Items.EMERALD));
        this.m_0222726(Blocks.QUARTZ_ORE, blockx -> m_2398488(blockx, Items.QUARTZ));
        this.m_0222726(Blocks.DIAMOND_ORE, blockx -> m_2398488(blockx, Items.DIAMOND));
        this.m_0222726(
            Blocks.LAPIS_ORE,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx,
                    ItemLootEntry.m_5494999(Items.LAPIS_LAZULI)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        .m_3536775(C_9352069.m_6371805(Enchantments.FORTUNE))
                )
            )
        );
        this.m_0222726(Blocks.WEB, blockx -> m_4530391(blockx, (LootPoolEntry.C_6897528<?>)m_2437258(blockx, ItemLootEntry.m_5494999(Items.STRING))));
        this.m_0222726(
            Blocks.DEADBUSH,
            blockx -> m_2097928(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx, ItemLootEntry.m_5494999(Items.STICK).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                )
            )
        );
        this.m_0222726(Blocks.SEA_GRASS, C_2823217::m_0796255);
        this.m_0222726(Blocks.VINE, C_2823217::m_0796255);
        this.m_5825812(Blocks.TALL_SEAGRASS, m_0796255(Blocks.SEA_GRASS));
        this.m_5825812(Blocks.LARGE_FERN, m_0796255(Blocks.FERN));
        this.m_0222726(
            Blocks.TALL_GRASS,
            blockx -> m_2097928(
                Blocks.GRASS,
                ((C_9043935.C_2530295)((C_9043935.C_2530295)m_2437258(blockx, ItemLootEntry.m_5494999(Items.WHEAT_SEEDS)))
                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(BushBlock.HALF, Half.LOWER)))
                    .m_3259801(RandomChanceCondition.m_7878467(0.125F))
            )
        );
        this.m_0222726(Blocks.MELON_STEM, blockx -> m_2664724(blockx, Items.MELON_SEEDS));
        this.m_0222726(Blocks.PUMPKIN_STEM, blockx -> m_2664724(blockx, Items.PUMPKIN_SEEDS));
        this.m_0222726(
            Blocks.CHORUS_FLOWER,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ((C_9043935.C_2530295)m_2437258(blockx, ItemLootEntry.m_5494999(blockx)))
                                .m_3259801(EntityPropertiesCondition.m_4219400(LootContext.EntityTarget.THIS))
                        )
                )
        );
        this.m_0222726(Blocks.FERN, C_2823217::m_7509095);
        this.m_0222726(Blocks.GRASS, C_2823217::m_7509095);
        this.m_0222726(
            Blocks.GLOWSTONE,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx,
                    ItemLootEntry.m_5494999(Items.GLOWSTONE_DUST)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_9250291(1, 4)))
                )
            )
        );
        this.m_0222726(
            Blocks.MELON_BLOCK,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx,
                    ItemLootEntry.m_5494999(Items.MELON_SLICE)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_6833477(9)))
                )
            )
        );
        this.m_0222726(
            Blocks.REDSTONE_ORE,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx,
                    ItemLootEntry.m_5494999(Items.REDSTONE)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 5.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                )
            )
        );
        this.m_0222726(
            Blocks.SEA_LANTERN,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    blockx,
                    ItemLootEntry.m_5494999(Items.PRISMARINE_CRYSTALS)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_9250291(1, 5)))
                )
            )
        );
        this.m_0222726(
            Blocks.NETHER_WART,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    m_3229080(
                        blockx,
                        LootPool.m_1751991()
                            .m_1978498(C_8416772.m_4862033(1))
                            .m_1067004(
                                ItemLootEntry.m_5494999(Items.NETHER_WART)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F))
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(NetherWartBlock.AGE, 3))
                                    )
                                    .m_3536775(
                                        C_9352069.m_1951026(Enchantments.FORTUNE).m_3259801(C_6865611.m_5085280(blockx).m_8940967(NetherWartBlock.AGE, 3))
                                    )
                            )
                    )
                )
        );
        this.m_0222726(
            Blocks.SNOW_LAYER,
            blockx -> LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_3259801(EntityPropertiesCondition.m_4219400(LootContext.EntityTarget.THIS))
                        .m_1067004(
                            C_1565121.m_9583768(
                                C_1565121.m_9583768(
                                        ItemLootEntry.m_5494999(Items.SNOWBALL).m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 1)),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 2))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 3))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(3))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 4))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(4))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 5))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(5))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 6))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(6))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 7))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(7))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(8)))
                                    )
                                    .m_3259801(f_0597977),
                                C_1565121.m_9583768(
                                    ItemLootEntry.m_5494999(blockx).m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 1)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 2)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(3)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 3)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(4)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 4)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(5)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 5)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(6)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 6)),
                                    ItemLootEntry.m_5494999(blockx)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(7)))
                                        .m_3259801(C_6865611.m_5085280(blockx).m_8940967(SnowLayerBlock.LAYERS, 7)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW)
                                )
                            )
                        )
                )
        );
        this.m_0222726(
            Blocks.GRAVEL,
            blockx -> m_2730453(
                blockx,
                m_2437258(
                    blockx,
                    ItemLootEntry.m_5494999(Items.FLINT)
                        .m_3259801(C_9989529.m_7362119(Enchantments.FORTUNE, 0.1F, 0.14285715F, 0.25F, 1.0F))
                        .m_9377052(ItemLootEntry.m_5494999(blockx))
                )
            )
        );
        this.m_0222726(
            Blocks.CAMPFIRE,
            blockx -> m_2730453(
                blockx,
                (LootPoolEntry.C_6897528<?>)m_2437258(
                    blockx, ItemLootEntry.m_5494999(Items.CHARCOAL).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2)))
                )
            )
        );
        this.m_0554135(Blocks.GLASS);
        this.m_0554135(Blocks.WHITE_STAINED_GLASS);
        this.m_0554135(Blocks.ORANGE_STAINED_GLASS);
        this.m_0554135(Blocks.MAGENTA_STAINED_GLASS);
        this.m_0554135(Blocks.LIGHT_BLUE_STAINED_GLASS);
        this.m_0554135(Blocks.YELLOW_STAINED_GLASS);
        this.m_0554135(Blocks.LIME_STAINED_GLASS);
        this.m_0554135(Blocks.PINK_STAINED_GLASS);
        this.m_0554135(Blocks.GRAY_STAINED_GLASS);
        this.m_0554135(Blocks.LIGHT_GRAY_STAINED_GLASS);
        this.m_0554135(Blocks.CYAN_STAINED_GLASS);
        this.m_0554135(Blocks.PURPLE_STAINED_GLASS);
        this.m_0554135(Blocks.BLUE_STAINED_GLASS);
        this.m_0554135(Blocks.BROWN_STAINED_GLASS);
        this.m_0554135(Blocks.GREEN_STAINED_GLASS);
        this.m_0554135(Blocks.RED_STAINED_GLASS);
        this.m_0554135(Blocks.BLACK_STAINED_GLASS);
        this.m_0554135(Blocks.GLASS_PANE);
        this.m_0554135(Blocks.WHITE_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.ORANGE_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.MAGENTA_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.YELLOW_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.LIME_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.PINK_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.GRAY_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.CYAN_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.PURPLE_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.BLUE_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.BROWN_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.GREEN_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.RED_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.BLACK_STAINED_GLASS_PANE);
        this.m_0554135(Blocks.ICE);
        this.m_0554135(Blocks.PACKED_ICE);
        this.m_0554135(Blocks.BLUE_ICE);
        this.m_0554135(Blocks.TURTLE_EGG);
        this.m_0554135(Blocks.MUSHROOM_STEM);
        this.m_0554135(Blocks.DEAD_TUBE_CORAL);
        this.m_0554135(Blocks.DEAD_BRAIN_CORAL);
        this.m_0554135(Blocks.DEAD_BUBBLE_CORAL);
        this.m_0554135(Blocks.DEAD_FIRE_CORAL);
        this.m_0554135(Blocks.DEAD_HORN_CORAL);
        this.m_0554135(Blocks.TUBE_CORAL);
        this.m_0554135(Blocks.BRAIN_CORAL);
        this.m_0554135(Blocks.BUBBLE_CORAL);
        this.m_0554135(Blocks.FIRE_CORAL);
        this.m_0554135(Blocks.HORN_CORAL);
        this.m_0554135(Blocks.DEAD_TUBE_CORAL_FAN);
        this.m_0554135(Blocks.DEAD_BRAIN_CORAL_FAN);
        this.m_0554135(Blocks.DEAD_BUBBLE_CORAL_FAN);
        this.m_0554135(Blocks.DEAD_FIRE_CORAL_FAN);
        this.m_0554135(Blocks.DEAD_HORN_CORAL_FAN);
        this.m_0554135(Blocks.TUBE_CORAL_FAN);
        this.m_0554135(Blocks.BRAIN_CORAL_FAN);
        this.m_0554135(Blocks.BUBBLE_CORAL_FAN);
        this.m_0554135(Blocks.FIRE_CORAL_FAN);
        this.m_0554135(Blocks.HORN_CORAL_FAN);
        this.m_7042095(Blocks.INFESTED_STONE, Blocks.STONE);
        this.m_7042095(Blocks.INFESTED_COBBLESTONE, Blocks.COBBLESTONE);
        this.m_7042095(Blocks.INFESTED_STONE_BRICKS, Blocks.STONE_BRICKS);
        this.m_7042095(Blocks.INFESTED_MOSSY_STONE_BRICKS, Blocks.MOSSY_STONE_BRICKS);
        this.m_7042095(Blocks.INFESTED_CRACKED_STONE_BRICKS, Blocks.CRACKED_STONE_BRICKS);
        this.m_7042095(Blocks.INFESTED_CHISELED_STONE_BRICKS, Blocks.CHISELED_STONE_BRICKS);
        this.m_5825812(Blocks.CAKE, m_3769395());
        this.m_5825812(Blocks.ATTACHED_PUMPKIN_STEM, m_3769395());
        this.m_5825812(Blocks.ATTACHED_MELON_STEM, m_3769395());
        this.m_5825812(Blocks.FROSTED_ICE, m_3769395());
        this.m_5825812(Blocks.MOB_SPAWNER, m_3769395());
        Set<Identifier> set = Sets.newHashSet();

        for (Block block : Registry.BLOCK) {
            Identifier identifier = block.getLootTable();
            if (identifier != BuiltInLootTables.EMPTY && set.add(identifier)) {
                LootTable.C_7790605 c_7790605 = this.f_9346775.remove(identifier);
                if (c_7790605 == null) {
                    throw new IllegalStateException(String.format("Missing loottable '%s' for '%s'", identifier, Registry.BLOCK.getKey(block)));
                }

                biConsumer.accept(identifier, c_7790605);
            }
        }

        if (!this.f_9346775.isEmpty()) {
            throw new IllegalStateException("Created block loot tables for non-blocks: " + this.f_9346775.keySet());
        }
    }

    public void m_6088130(Block block) {
        this.m_0222726(block, blockx -> m_5516026(((FlowerPotBlock)blockx).m_4037381()));
    }

    public void m_7042095(Block block, Block block2) {
        this.m_5825812(block, m_5549670(block2));
    }

    public void m_8782092(Block block, ItemLike itemLike) {
        this.m_5825812(block, m_9364358(itemLike));
    }

    public void m_0554135(Block block) {
        this.m_7042095(block, block);
    }

    public void m_0404234(Block block) {
        this.m_8782092(block, block);
    }

    private void m_0222726(Block block, Function<Block, LootTable.C_7790605> function) {
        this.m_5825812(block, function.apply(block));
    }

    private void m_5825812(Block block, LootTable.C_7790605 c_7790605) {
        this.f_9346775.put(block.getLootTable(), c_7790605);
    }
}

