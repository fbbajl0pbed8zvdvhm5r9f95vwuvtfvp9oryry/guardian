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

public class C_2823217 implements Consumer<BiConsumer<Identifier, LootTable.C_7790605>> {
    private static final LootEntityProperty.C_4630898 f_7051493 = C_9871839.m_5398114(
        ItemPredicate.Builder.item().m_5936219(new EnchantmentPredicate(Enchantments.SILK_TOUCH, NumberPredicate.Ints.ofAtLeast(1)))
    );
    private static final LootEntityProperty.C_4630898 f_0597977 = f_7051493.invert();
    private static final LootEntityProperty.C_4630898 f_1279821 = C_9871839.m_5398114(ItemPredicate.Builder.item().of(Items.SHEARS));
    private static final LootEntityProperty.C_4630898 f_2531399 = f_1279821.m_8399160(f_7051493);
    private static final LootEntityProperty.C_4630898 f_4591632 = f_2531399.invert();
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

    private static LootTable.C_7790605 m_1611341(Block block, Identifier identifier) {
        return m_3229080(
            block, LootTable.m_5881852().m_0503544(LootPool.m_1751991().m_1978498(C_8416772.m_4862033(1)).m_1067004(C_4516181.m_2555964(identifier)))
        );
    }

    private static LootTable.C_7790605 m_2621657(Block block) {
        return LootTable.m_5881852()
            .m_0503544(
                m_2437258(
                    block,
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ItemLootEntry.m_5494999(block)
                                .m_3536775(C_1686718.m_1610405(C_1686718.C_1099333.f_2801309))
                                .m_3536775(C_4751074.m_3076380().m_4597537(C_4516181.m_2555964(ShulkerBoxBlock.f_9006369)))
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
                                block, ItemLootEntry.m_5494999(Items.STICK).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2)))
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
        biConsumer.accept(BuiltInLootTables.f_2630105, m_9364358(Blocks.GRANITE));
        biConsumer.accept(BuiltInLootTables.f_4709944, m_9364358(Blocks.POLISHED_GRANITE));
        biConsumer.accept(BuiltInLootTables.f_7448693, m_9364358(Blocks.DIORITE));
        biConsumer.accept(BuiltInLootTables.f_9750822, m_9364358(Blocks.POLISHED_DIORITE));
        biConsumer.accept(BuiltInLootTables.f_1662266, m_9364358(Blocks.ANDESITE));
        biConsumer.accept(BuiltInLootTables.f_2880553, m_9364358(Blocks.POLISHED_ANDESITE));
        biConsumer.accept(BuiltInLootTables.f_3887639, m_9364358(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_3345095, m_9364358(Blocks.COARSE_DIRT));
        biConsumer.accept(BuiltInLootTables.f_2084391, m_9364358(Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.f_3816490, m_9364358(Blocks.OAK_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_3370741, m_9364358(Blocks.SPRUCE_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_8244535, m_9364358(Blocks.BIRCH_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_1294795, m_9364358(Blocks.JUNGLE_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_3946989, m_9364358(Blocks.ACACIA_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_9284499, m_9364358(Blocks.DARK_OAK_PLANKS));
        biConsumer.accept(BuiltInLootTables.f_3187766, m_9364358(Blocks.OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_0885596, m_9364358(Blocks.ALL));
        biConsumer.accept(BuiltInLootTables.f_7229436, m_9364358(Blocks.BIRCH_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_9669207, m_9364358(Blocks.JUNGLE_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_5326090, m_9364358(Blocks.ACACIA_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_1633352, m_9364358(Blocks.DARK_OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_1749877, m_9364358(Blocks.SAND));
        biConsumer.accept(BuiltInLootTables.f_7391659, m_9364358(Blocks.RED_SAND));
        biConsumer.accept(BuiltInLootTables.f_3378409, m_9364358(Blocks.GOLD_ORE));
        biConsumer.accept(BuiltInLootTables.f_0965800, m_9364358(Blocks.IRON_ORE));
        biConsumer.accept(BuiltInLootTables.f_4656392, m_9364358(Blocks.OAK_LOG));
        biConsumer.accept(BuiltInLootTables.f_7704653, m_9364358(Blocks.SPRUCE_LOG));
        biConsumer.accept(BuiltInLootTables.f_7285386, m_9364358(Blocks.BIRCH_LOG));
        biConsumer.accept(BuiltInLootTables.f_2666647, m_9364358(Blocks.JUNGLE_LOG));
        biConsumer.accept(BuiltInLootTables.f_5751106, m_9364358(Blocks.ACACIA_LOG));
        biConsumer.accept(BuiltInLootTables.f_3401664, m_9364358(Blocks.DARK_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.f_7480539, m_9364358(Blocks.STRIPPED_SPRUCE_LOG));
        biConsumer.accept(BuiltInLootTables.f_7244014, m_9364358(Blocks.STRIPPED_BIRCH_LOG));
        biConsumer.accept(BuiltInLootTables.f_9580318, m_9364358(Blocks.STRIPPED_JUNGLE_LOG));
        biConsumer.accept(BuiltInLootTables.f_1861784, m_9364358(Blocks.STRIPPED_ACACIA_LOG));
        biConsumer.accept(BuiltInLootTables.f_0017575, m_9364358(Blocks.STRIPPED_DARK_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.f_4921059, m_9364358(Blocks.STRIPPED_OAK_LOG));
        biConsumer.accept(BuiltInLootTables.f_3185158, m_9364358(Blocks.OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.f_0226843, m_9364358(Blocks.SPRUCE_WOOD));
        biConsumer.accept(BuiltInLootTables.f_6647267, m_9364358(Blocks.BIRCH_WOOD));
        biConsumer.accept(BuiltInLootTables.f_1987180, m_9364358(Blocks.JUNGLE_WOOD));
        biConsumer.accept(BuiltInLootTables.f_5403349, m_9364358(Blocks.ACACIA_WOOD));
        biConsumer.accept(BuiltInLootTables.f_8033462, m_9364358(Blocks.DARK_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.f_3254026, m_9364358(Blocks.STRIPPED_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.f_5270486, m_9364358(Blocks.STRIPPED_SPRUCE_WOOD));
        biConsumer.accept(BuiltInLootTables.f_9101330, m_9364358(Blocks.STRIPPED_BIRCH_WOOD));
        biConsumer.accept(BuiltInLootTables.f_5069300, m_9364358(Blocks.STRIPPED_JUNGLE_WOOD));
        biConsumer.accept(BuiltInLootTables.f_8468318, m_9364358(Blocks.STRIPPED_ACACIA_WOOD));
        biConsumer.accept(BuiltInLootTables.f_5139410, m_9364358(Blocks.STRIPPED_DARK_OAK_WOOD));
        biConsumer.accept(BuiltInLootTables.f_9423480, m_9364358(Blocks.SPONGE));
        biConsumer.accept(BuiltInLootTables.f_6800763, m_9364358(Blocks.WET_SPONGE));
        biConsumer.accept(BuiltInLootTables.f_2081276, m_9364358(Blocks.LAPIS_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_7066793, m_9364358(Blocks.SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_7522790, m_9364358(Blocks.CHISELED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_4071186, m_9364358(Blocks.CUT_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_3737917, m_9364358(Blocks.NOTE_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_8548911, m_9364358(Blocks.POWERED_RAIL));
        biConsumer.accept(BuiltInLootTables.f_3254454, m_9364358(Blocks.DETECTOR_RAIL));
        biConsumer.accept(BuiltInLootTables.f_9366151, m_9364358(Blocks.STICKY_PISTON));
        biConsumer.accept(BuiltInLootTables.f_7021808, m_9364358(Blocks.PISTON));
        biConsumer.accept(BuiltInLootTables.f_1929663, m_9364358(Blocks.WHITE_WOOL));
        biConsumer.accept(BuiltInLootTables.f_0863333, m_9364358(Blocks.ORANGE_WOOL));
        biConsumer.accept(BuiltInLootTables.f_5876122, m_9364358(Blocks.MAGENTA_WOOL));
        biConsumer.accept(BuiltInLootTables.f_9026107, m_9364358(Blocks.LIGHT_BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.f_3188342, m_9364358(Blocks.YELLOW_WOOL));
        biConsumer.accept(BuiltInLootTables.f_4684253, m_9364358(Blocks.LIME_WOOL));
        biConsumer.accept(BuiltInLootTables.f_3569994, m_9364358(Blocks.PINK_WOOL));
        biConsumer.accept(BuiltInLootTables.f_0417457, m_9364358(Blocks.GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.f_8061031, m_9364358(Blocks.LIGHT_GRAY_WOOL));
        biConsumer.accept(BuiltInLootTables.f_3933851, m_9364358(Blocks.CYAN_WOOL));
        biConsumer.accept(BuiltInLootTables.f_7758253, m_9364358(Blocks.PURPLE_WOOL));
        biConsumer.accept(BuiltInLootTables.f_0282413, m_9364358(Blocks.BLUE_WOOL));
        biConsumer.accept(BuiltInLootTables.f_4890548, m_9364358(Blocks.BROWN_WOOL));
        biConsumer.accept(BuiltInLootTables.f_3042473, m_9364358(Blocks.GREEN_WOOL));
        biConsumer.accept(BuiltInLootTables.f_2511773, m_9364358(Blocks.RED_WOOL));
        biConsumer.accept(BuiltInLootTables.f_0101083, m_9364358(Blocks.BLACK_WOOL));
        biConsumer.accept(BuiltInLootTables.f_8836241, m_9364358(Blocks.DANDELION));
        biConsumer.accept(BuiltInLootTables.f_5356619, m_9364358(Blocks.POPPY));
        biConsumer.accept(BuiltInLootTables.f_2162162, m_9364358(Blocks.BLUE_ORCHID));
        biConsumer.accept(BuiltInLootTables.f_9602077, m_9364358(Blocks.ALLIUM));
        biConsumer.accept(BuiltInLootTables.f_2888223, m_9364358(Blocks.AZURE_BLUET));
        biConsumer.accept(BuiltInLootTables.f_9741530, m_9364358(Blocks.RED_TULIP));
        biConsumer.accept(BuiltInLootTables.f_6275377, m_9364358(Blocks.ORANGE_TULIP));
        biConsumer.accept(BuiltInLootTables.f_1478255, m_9364358(Blocks.WHITE_TULIP));
        biConsumer.accept(BuiltInLootTables.f_6598622, m_9364358(Blocks.PINK_TULIP));
        biConsumer.accept(BuiltInLootTables.f_2007197, m_9364358(Blocks.OXEYE_DAISY));
        biConsumer.accept(BuiltInLootTables.f_4046861, m_9364358(Blocks.CORNFLOWER));
        biConsumer.accept(BuiltInLootTables.f_7065633, m_9364358(Blocks.WITHER_ROSE));
        biConsumer.accept(BuiltInLootTables.f_0886871, m_9364358(Blocks.LILY_OF_THE_VALLEY));
        biConsumer.accept(BuiltInLootTables.f_0122041, m_9364358(Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_6476588, m_9364358(Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_4395468, m_9364358(Blocks.GOLD_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_9842189, m_9364358(Blocks.IRON_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_1893826, m_9364358(Blocks.BRICKS));
        biConsumer.accept(BuiltInLootTables.f_4706541, m_9364358(Blocks.MOSSY_COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.f_2366003, m_9364358(Blocks.OBSIDIAN));
        biConsumer.accept(BuiltInLootTables.f_9803984, m_9364358(Blocks.TORCH));
        biConsumer.accept(BuiltInLootTables.f_5491076, m_9364358(Blocks.OAK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_2641821, m_9364358(Blocks.REDSTONE_WIRE));
        biConsumer.accept(BuiltInLootTables.f_3219905, m_9364358(Blocks.DIAMOND_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_2385165, m_9364358(Blocks.CRAFTING_TABLE));
        biConsumer.accept(BuiltInLootTables.f_5070851, m_9364358(Blocks.OAK_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_8641300, m_9364358(Blocks.SPRUCE_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_5754561, m_9364358(Blocks.BIRCH_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_3061798, m_9364358(Blocks.ACACIA_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_1577550, m_9364358(Blocks.JUNGLE_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_6936672, m_9364358(Blocks.DARK_OAK_STANDING_SIGN));
        biConsumer.accept(BuiltInLootTables.f_2430217, m_9364358(Blocks.LADDER));
        biConsumer.accept(BuiltInLootTables.f_9788706, m_9364358(Blocks.RAIL));
        biConsumer.accept(BuiltInLootTables.f_9506027, m_9364358(Blocks.COBBLESTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_6541115, m_9364358(Blocks.LEVER));
        biConsumer.accept(BuiltInLootTables.f_2366765, m_9364358(Blocks.STONE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_5511306, m_9364358(Blocks.OAK_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_0245158, m_9364358(Blocks.SPRUCE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_1103138, m_9364358(Blocks.BIRCH_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_1721538, m_9364358(Blocks.JUNGLE_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_4591241, m_9364358(Blocks.ACACIA_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_7434007, m_9364358(Blocks.DARK_OAK_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_8255486, m_9364358(Blocks.REDSTONE_TORCH));
        biConsumer.accept(BuiltInLootTables.f_6415092, m_9364358(Blocks.STONE_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_2239483, m_9364358(Blocks.CACTUS));
        biConsumer.accept(BuiltInLootTables.f_6306747, m_9364358(Blocks.REEDS));
        biConsumer.accept(BuiltInLootTables.f_8710570, m_9364358(Blocks.JUKEBOX));
        biConsumer.accept(BuiltInLootTables.f_9507887, m_9364358(Blocks.FENCE));
        biConsumer.accept(BuiltInLootTables.f_8679870, m_9364358(Blocks.PUMPKIN));
        biConsumer.accept(BuiltInLootTables.f_5195481, m_9364358(Blocks.NETHERRACK));
        biConsumer.accept(BuiltInLootTables.f_7733020, m_9364358(Blocks.SOUL_SAND));
        biConsumer.accept(BuiltInLootTables.f_1006413, m_9364358(Blocks.CARVED_PUMPKIN));
        biConsumer.accept(BuiltInLootTables.f_9090664, m_9364358(Blocks.LIT_PUMPKIN));
        biConsumer.accept(BuiltInLootTables.f_7969962, m_9364358(Blocks.REPEATER));
        biConsumer.accept(BuiltInLootTables.f_8244198, m_9364358(Blocks.OAK_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_8656116, m_9364358(Blocks.SPRUCE_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_4115748, m_9364358(Blocks.BIRCH_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_4608610, m_9364358(Blocks.JUNGLE_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_7440661, m_9364358(Blocks.ACACIA_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_1365110, m_9364358(Blocks.DARK_OAK_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_6342746, m_9364358(Blocks.STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_1712076, m_9364358(Blocks.MOSSY_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_9984457, m_9364358(Blocks.CRACKED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_4861345, m_9364358(Blocks.CHISELED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_7182395, m_9364358(Blocks.IRON_BARS));
        biConsumer.accept(BuiltInLootTables.f_1485812, m_9364358(Blocks.FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_0689213, m_9364358(Blocks.BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3485325, m_9364358(Blocks.STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3611831, m_9364358(Blocks.LILY_PAD));
        biConsumer.accept(BuiltInLootTables.f_3595227, m_9364358(Blocks.NETHER_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_4262675, m_9364358(Blocks.NETHER_BRICK_FENCE));
        biConsumer.accept(BuiltInLootTables.f_3943147, m_9364358(Blocks.NETHER_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_4145887, m_9364358(Blocks.CAULDRON));
        biConsumer.accept(BuiltInLootTables.f_4367441, m_9364358(Blocks.END_STONE));
        biConsumer.accept(BuiltInLootTables.f_0710627, m_9364358(Blocks.REDSTONE_LAMP));
        biConsumer.accept(BuiltInLootTables.f_1253893, m_9364358(Blocks.SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_5773522, m_9364358(Blocks.TRIPWIRE_HOOK));
        biConsumer.accept(BuiltInLootTables.f_6518579, m_9364358(Blocks.EMERALD_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_6103446, m_9364358(Blocks.SPRUCE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_5679144, m_9364358(Blocks.BIRCH_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_1981643, m_9364358(Blocks.JUNGLE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_4353738, m_9364358(Blocks.COBBLESTONE_WALL));
        biConsumer.accept(BuiltInLootTables.f_2433749, m_9364358(Blocks.MOSSY_COBBLESTONE_WALL));
        biConsumer.accept(BuiltInLootTables.f_6687733, m_9364358(Blocks.FLOWER_POT));
        biConsumer.accept(BuiltInLootTables.f_6085688, m_9364358(Blocks.OAK_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_0915082, m_9364358(Blocks.SPRUCE_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_6229216, m_9364358(Blocks.BIRCH_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_7081423, m_9364358(Blocks.JUNGLE_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_7412815, m_9364358(Blocks.ACACIA_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_4422780, m_9364358(Blocks.DARK_OAK_BUTTON));
        biConsumer.accept(BuiltInLootTables.f_3760753, m_9364358(Blocks.SKELETON_SKULL));
        biConsumer.accept(BuiltInLootTables.f_0256826, m_9364358(Blocks.WITHER_SKELETON_SKULL));
        biConsumer.accept(BuiltInLootTables.f_1268475, m_9364358(Blocks.ZOMBIE_HEAD));
        biConsumer.accept(BuiltInLootTables.f_3393042, m_9364358(Blocks.CREEPER_HEAD));
        biConsumer.accept(BuiltInLootTables.f_0544864, m_9364358(Blocks.DRAGON_HEAD));
        biConsumer.accept(BuiltInLootTables.f_9101261, m_9364358(Blocks.ANVIL));
        biConsumer.accept(BuiltInLootTables.f_7641459, m_9364358(Blocks.CHIPPED_ANVIL));
        biConsumer.accept(BuiltInLootTables.f_1652297, m_9364358(Blocks.DAMAGED_ANVIL));
        biConsumer.accept(BuiltInLootTables.f_2671522, m_9364358(Blocks.LIGHT_WEIGHTED_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_3061499, m_9364358(Blocks.HEAVY_WEIGHTED_PRESSURE_PLATE));
        biConsumer.accept(BuiltInLootTables.f_2243640, m_9364358(Blocks.COMPARATOR));
        biConsumer.accept(BuiltInLootTables.f_1814967, m_9364358(Blocks.DAYLIGHT_DETECTOR));
        biConsumer.accept(BuiltInLootTables.f_9713738, m_9364358(Blocks.REDSTONE_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_6609104, m_9364358(Blocks.QUARTZ_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_1071040, m_9364358(Blocks.CHISELED_QUARTZ_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_3496226, m_9364358(Blocks.QUARTZ_PILLAR));
        biConsumer.accept(BuiltInLootTables.f_8282091, m_9364358(Blocks.QUARTZ_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_1885284, m_9364358(Blocks.ACTIVATOR_RAIL));
        biConsumer.accept(BuiltInLootTables.f_5574631, m_9364358(Blocks.WHITE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_7535717, m_9364358(Blocks.ORANGE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9333931, m_9364358(Blocks.MAGENTA_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_3438935, m_9364358(Blocks.LIGHT_BLUE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4916132, m_9364358(Blocks.YELLOW_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_8947049, m_9364358(Blocks.LIME_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_6120990, m_9364358(Blocks.PINK_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9719583, m_9364358(Blocks.GRAY_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4413085, m_9364358(Blocks.LIGHT_GRAY_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_3272056, m_9364358(Blocks.CYAN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_8554537, m_9364358(Blocks.PURPLE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9120121, m_9364358(Blocks.BLUE_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_8157212, m_9364358(Blocks.BROWN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_3015023, m_9364358(Blocks.GREEN_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_7989335, m_9364358(Blocks.RED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_1953299, m_9364358(Blocks.BLACK_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_0530789, m_9364358(Blocks.ACACIA_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_9303055, m_9364358(Blocks.DARK_OAK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_9826996, m_9364358(Blocks.SLIME));
        biConsumer.accept(BuiltInLootTables.f_7624813, m_9364358(Blocks.IRON_TRAPDOOR));
        biConsumer.accept(BuiltInLootTables.f_0235298, m_9364358(Blocks.PRISMARINE));
        biConsumer.accept(BuiltInLootTables.f_4160435, m_9364358(Blocks.PRISMARINE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_8269030, m_9364358(Blocks.DARK_PRISMARINE));
        biConsumer.accept(BuiltInLootTables.f_8828637, m_9364358(Blocks.PRISMARINE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_4612032, m_9364358(Blocks.PRISMARINE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3876166, m_9364358(Blocks.DARK_PRISMARINE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_5018683, m_9364358(Blocks.HAY));
        biConsumer.accept(BuiltInLootTables.f_3080399, m_9364358(Blocks.WHITE_CARPET));
        biConsumer.accept(BuiltInLootTables.f_4717593, m_9364358(Blocks.ORANGE_CARPET));
        biConsumer.accept(BuiltInLootTables.f_8845753, m_9364358(Blocks.MAGENTA_CARPET));
        biConsumer.accept(BuiltInLootTables.f_2433801, m_9364358(Blocks.LIGHT_BLUE_CARPET));
        biConsumer.accept(BuiltInLootTables.f_8503475, m_9364358(Blocks.YELLOW_CARPET));
        biConsumer.accept(BuiltInLootTables.f_0189504, m_9364358(Blocks.LIME_CARPET));
        biConsumer.accept(BuiltInLootTables.f_5919853, m_9364358(Blocks.PINK_CARPET));
        biConsumer.accept(BuiltInLootTables.f_3207457, m_9364358(Blocks.GRAY_CARPET));
        biConsumer.accept(BuiltInLootTables.f_5041484, m_9364358(Blocks.LIGHT_GRAY_CARPET));
        biConsumer.accept(BuiltInLootTables.f_6169668, m_9364358(Blocks.CYAN_CARPET));
        biConsumer.accept(BuiltInLootTables.f_5084610, m_9364358(Blocks.PURPLE_CARPET));
        biConsumer.accept(BuiltInLootTables.f_3804065, m_9364358(Blocks.BLUE_CARPET));
        biConsumer.accept(BuiltInLootTables.f_4992121, m_9364358(Blocks.BROWN_CARPET));
        biConsumer.accept(BuiltInLootTables.f_9467811, m_9364358(Blocks.GREEN_CARPET));
        biConsumer.accept(BuiltInLootTables.f_3214436, m_9364358(Blocks.RED_CARPET));
        biConsumer.accept(BuiltInLootTables.f_1023184, m_9364358(Blocks.BLACK_CARPET));
        biConsumer.accept(BuiltInLootTables.f_7027190, m_9364358(Blocks.HARDENED_CLAY));
        biConsumer.accept(BuiltInLootTables.f_9976819, m_9364358(Blocks.COAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_1455988, m_9364358(Blocks.RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_4725187, m_9364358(Blocks.CHISELED_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_2114595, m_9364358(Blocks.CUT_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_2252583, m_9364358(Blocks.RED_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_7956863, m_9364358(Blocks.SMOOTH_STONE));
        biConsumer.accept(BuiltInLootTables.f_2944736, m_9364358(Blocks.SMOOTH_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_1143008, m_9364358(Blocks.SMOOTH_QUARTZ));
        biConsumer.accept(BuiltInLootTables.f_9901475, m_9364358(Blocks.SMOOTH_RED_SANDSTONE));
        biConsumer.accept(BuiltInLootTables.f_1193588, m_9364358(Blocks.SPRUCE_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_4712121, m_9364358(Blocks.BIRCH_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_2384285, m_9364358(Blocks.JUNGLE_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_3040676, m_9364358(Blocks.ACACIA_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_8403530, m_9364358(Blocks.DARK_OAK_FENCE_GATE));
        biConsumer.accept(BuiltInLootTables.f_2085234, m_9364358(Blocks.SPRUCE_FENCE));
        biConsumer.accept(BuiltInLootTables.f_6030165, m_9364358(Blocks.BIRCH_FENCE));
        biConsumer.accept(BuiltInLootTables.f_4191203, m_9364358(Blocks.JUNGLE_FENCE));
        biConsumer.accept(BuiltInLootTables.f_7035751, m_9364358(Blocks.ACACIA_FENCE));
        biConsumer.accept(BuiltInLootTables.f_1155742, m_9364358(Blocks.DARK_OAK_FENCE));
        biConsumer.accept(BuiltInLootTables.f_0815207, m_9364358(Blocks.END_ROD));
        biConsumer.accept(BuiltInLootTables.f_9008344, m_9364358(Blocks.PURPUR_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_2297215, m_9364358(Blocks.PURPUR_PILLAR));
        biConsumer.accept(BuiltInLootTables.f_6198071, m_9364358(Blocks.PURPUR_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_8790697, m_9364358(Blocks.END_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_5493949, m_9364358(Blocks.MAGMA));
        biConsumer.accept(BuiltInLootTables.f_5533891, m_9364358(Blocks.NETHER_WART_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_3995402, m_9364358(Blocks.RED_NETHER_BRICK));
        biConsumer.accept(BuiltInLootTables.f_7875463, m_9364358(Blocks.BONE_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_9184673, m_9364358(Blocks.OBSERVER));
        biConsumer.accept(BuiltInLootTables.f_5524288, m_9364358(Blocks.WHITE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4900486, m_9364358(Blocks.ORANGE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_6877969, m_9364358(Blocks.MAGENTA_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_7286440, m_9364358(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9903961, m_9364358(Blocks.YELLOW_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4097503, m_9364358(Blocks.LIME_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_1999527, m_9364358(Blocks.PINK_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_1334358, m_9364358(Blocks.GRAY_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_1379933, m_9364358(Blocks.SILVER_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4494116, m_9364358(Blocks.CYAN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9764768, m_9364358(Blocks.PURPLE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_1386650, m_9364358(Blocks.BLUE_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_2626417, m_9364358(Blocks.BROWN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_2757825, m_9364358(Blocks.GREEN_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_9722798, m_9364358(Blocks.RED_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_7977363, m_9364358(Blocks.BLACK_GLAZED_TERRACOTTA));
        biConsumer.accept(BuiltInLootTables.f_4170612, m_9364358(Blocks.WHITE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_8249467, m_9364358(Blocks.ORANGE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_9255574, m_9364358(Blocks.MAGENTA_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_3775251, m_9364358(Blocks.LIGHT_BLUE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_6162584, m_9364358(Blocks.YELLOW_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_2008076, m_9364358(Blocks.LIME_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_3920862, m_9364358(Blocks.PINK_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_3984765, m_9364358(Blocks.GRAY_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_1904089, m_9364358(Blocks.LIGHT_GRAY_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_2433559, m_9364358(Blocks.CYAN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_9554234, m_9364358(Blocks.PURPLE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_7142549, m_9364358(Blocks.BLUE_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_1380272, m_9364358(Blocks.BROWN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_4284523, m_9364358(Blocks.GREEN_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_9027043, m_9364358(Blocks.RED_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_9932056, m_9364358(Blocks.BLACK_CONCRETE));
        biConsumer.accept(BuiltInLootTables.f_0531270, m_9364358(Blocks.WHITE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_3655874, m_9364358(Blocks.ORANGE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_4526935, m_9364358(Blocks.MAGENTA_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_5856877, m_9364358(Blocks.LIGHT_BLUE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_0979162, m_9364358(Blocks.YELLOW_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_9030757, m_9364358(Blocks.LIME_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_7853512, m_9364358(Blocks.PINK_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_2585104, m_9364358(Blocks.GRAY_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_3565185, m_9364358(Blocks.LIGHT_GRAY_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_1438150, m_9364358(Blocks.CYAN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_3873786, m_9364358(Blocks.PURPLE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_7045065, m_9364358(Blocks.BLUE_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_4504569, m_9364358(Blocks.BROWN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_7622964, m_9364358(Blocks.GREEN_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_5288878, m_9364358(Blocks.RED_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_3582515, m_9364358(Blocks.BLACK_CONCRETE_POWDER));
        biConsumer.accept(BuiltInLootTables.f_5307550, m_9364358(Blocks.KELP));
        biConsumer.accept(BuiltInLootTables.f_2720227, m_9364358(Blocks.DRIED_KELP_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_6193841, m_9364358(Blocks.DEAD_TUBE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_8378521, m_9364358(Blocks.DEAD_BRAIN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_4267839, m_9364358(Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_6461300, m_9364358(Blocks.DEAD_FIRE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_9328737, m_9364358(Blocks.DEAD_HORN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_1598347, m_9364358(Blocks.CONDUIT));
        biConsumer.accept(BuiltInLootTables.f_7883304, m_9364358(Blocks.DRAGON_EGG));
        biConsumer.accept(BuiltInLootTables.f_5030327, m_9364358(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.f_5351292, m_9364358(Blocks.POLISHED_GRANITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_6520077, m_9364358(Blocks.SMOOTH_RED_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_1605150, m_9364358(Blocks.MOSSY_STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_2672090, m_9364358(Blocks.POLISHED_DIORITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3638209, m_9364358(Blocks.MOSSY_COBBLESTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_7735414, m_9364358(Blocks.END_STONE_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3293131, m_9364358(Blocks.STONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_6012045, m_9364358(Blocks.SMOOTH_SANDSTONE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_5720553, m_9364358(Blocks.SMOOTH_QUARTZ_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3549675, m_9364358(Blocks.GRANITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_3815334, m_9364358(Blocks.ANDESITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_2813879, m_9364358(Blocks.RED_NETHER_BRICK_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_2559025, m_9364358(Blocks.POLISHED_ANDESITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_0666320, m_9364358(Blocks.DIORITE_STAIRS));
        biConsumer.accept(BuiltInLootTables.f_8888251, m_9364358(Blocks.BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_7163754, m_9364358(Blocks.PRISMARINE_WALL));
        biConsumer.accept(BuiltInLootTables.f_8710170, m_9364358(Blocks.RED_SANDSTONE_WALL));
        biConsumer.accept(BuiltInLootTables.f_2527430, m_9364358(Blocks.MOSSY_STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_0255453, m_9364358(Blocks.GRANITE_WALL));
        biConsumer.accept(BuiltInLootTables.f_7662165, m_9364358(Blocks.STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_1829560, m_9364358(Blocks.NETHER_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_3312655, m_9364358(Blocks.ANDESITE_WALL));
        biConsumer.accept(BuiltInLootTables.f_0213123, m_9364358(Blocks.RED_NETHER_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_2320719, m_9364358(Blocks.SANDSTONE_WALL));
        biConsumer.accept(BuiltInLootTables.f_0359536, m_9364358(Blocks.END_STONE_BRICK_WALL));
        biConsumer.accept(BuiltInLootTables.f_4958151, m_9364358(Blocks.DIORITE_WALL));
        biConsumer.accept(BuiltInLootTables.f_5946925, m_9364358(Blocks.LOOM));
        biConsumer.accept(BuiltInLootTables.f_6220512, m_9364358(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_7043848, m_9364358(Items.STRING));
        biConsumer.accept(BuiltInLootTables.f_8020426, m_9364358(Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_9956832, m_9364358(Blocks.KELP));
        biConsumer.accept(BuiltInLootTables.f_5417695, m_9364358(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.f_4655696, m_9529112(Blocks.STONE, Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.f_9983564, m_9529112(Blocks.GRASS_BLOCK, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_1843008, m_9529112(Blocks.PODZOL, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_1702801, m_9529112(Blocks.MYCELIUM, Blocks.DIRT));
        biConsumer.accept(BuiltInLootTables.f_3261775, m_9529112(Blocks.TUBE_CORAL_BLOCK, Blocks.DEAD_TUBE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_5889887, m_9529112(Blocks.BRAIN_CORAL_BLOCK, Blocks.DEAD_BRAIN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_9293551, m_9529112(Blocks.BUBBLE_CORAL_BLOCK, Blocks.DEAD_BUBBLE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_9507038, m_9529112(Blocks.FIRE_CORAL_BLOCK, Blocks.DEAD_FIRE_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_4142355, m_9529112(Blocks.HORN_CORAL_BLOCK, Blocks.DEAD_HORN_CORAL_BLOCK));
        biConsumer.accept(BuiltInLootTables.f_3256790, m_9046808(Blocks.BOOKSHELF, Items.BOOK, C_8416772.m_4862033(3)));
        biConsumer.accept(BuiltInLootTables.f_5048685, m_9046808(Blocks.CLAY, Items.CLAY_BALL, C_8416772.m_4862033(4)));
        biConsumer.accept(BuiltInLootTables.f_7884812, m_9046808(Blocks.ENDER_CHEST, Blocks.OBSIDIAN, C_8416772.m_4862033(8)));
        biConsumer.accept(BuiltInLootTables.f_4953906, m_9046808(Blocks.SNOW, Items.SNOWBALL, C_8416772.m_4862033(4)));
        biConsumer.accept(BuiltInLootTables.f_4485515, m_0343872(Items.CHORUS_FRUIT, RandomNumberBounds.between(0.0F, 1.0F)));
        biConsumer.accept(BuiltInLootTables.f_7226443, m_5516026(Blocks.OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_6893277, m_5516026(Blocks.ALL));
        biConsumer.accept(BuiltInLootTables.f_3126355, m_5516026(Blocks.BIRCH_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_4814292, m_5516026(Blocks.JUNGLE_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_0239772, m_5516026(Blocks.ACACIA_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_3669189, m_5516026(Blocks.DARK_OAK_SAPLING));
        biConsumer.accept(BuiltInLootTables.f_6022697, m_5516026(Blocks.FERN));
        biConsumer.accept(BuiltInLootTables.f_6221170, m_5516026(Blocks.DANDELION));
        biConsumer.accept(BuiltInLootTables.f_9303872, m_5516026(Blocks.POPPY));
        biConsumer.accept(BuiltInLootTables.f_6083422, m_5516026(Blocks.BLUE_ORCHID));
        biConsumer.accept(BuiltInLootTables.f_7172633, m_5516026(Blocks.ALLIUM));
        biConsumer.accept(BuiltInLootTables.f_6372814, m_5516026(Blocks.AZURE_BLUET));
        biConsumer.accept(BuiltInLootTables.f_4091554, m_5516026(Blocks.RED_TULIP));
        biConsumer.accept(BuiltInLootTables.f_6040548, m_5516026(Blocks.ORANGE_TULIP));
        biConsumer.accept(BuiltInLootTables.f_7810693, m_5516026(Blocks.WHITE_TULIP));
        biConsumer.accept(BuiltInLootTables.f_8513817, m_5516026(Blocks.PINK_TULIP));
        biConsumer.accept(BuiltInLootTables.f_2272837, m_5516026(Blocks.OXEYE_DAISY));
        biConsumer.accept(BuiltInLootTables.f_6028157, m_5516026(Blocks.CORNFLOWER));
        biConsumer.accept(BuiltInLootTables.f_8276496, m_5516026(Blocks.LILY_OF_THE_VALLEY));
        biConsumer.accept(BuiltInLootTables.f_7232692, m_5516026(Blocks.WITHER_ROSE));
        biConsumer.accept(BuiltInLootTables.f_4043879, m_5516026(Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_4316540, m_5516026(Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_1580433, m_5516026(Blocks.DEADBUSH));
        biConsumer.accept(BuiltInLootTables.f_4870909, m_5516026(Blocks.CACTUS));
        biConsumer.accept(BuiltInLootTables.f_0340403, m_5516026(Blocks.BAMBOO));
        biConsumer.accept(BuiltInLootTables.f_3177409, m_8036282(Blocks.ACACIA_SLAB));
        biConsumer.accept(BuiltInLootTables.f_4479036, m_8036282(Blocks.BIRCH_SLAB));
        biConsumer.accept(BuiltInLootTables.f_5284673, m_8036282(Blocks.BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_4623512, m_8036282(Blocks.COBBLESTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_2121065, m_8036282(Blocks.DARK_OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_8252067, m_8036282(Blocks.DARK_PRISMARINE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_7758517, m_8036282(Blocks.JUNGLE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_6875543, m_8036282(Blocks.NETHER_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_8409569, m_8036282(Blocks.OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_2786355, m_8036282(Blocks.PETRIFIED_OAK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_1051941, m_8036282(Blocks.PRISMARINE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_9969077, m_8036282(Blocks.PRISMARINE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_6294560, m_8036282(Blocks.PURPUR_SLAB));
        biConsumer.accept(BuiltInLootTables.f_3535680, m_8036282(Blocks.QUARTZ_SLAB));
        biConsumer.accept(BuiltInLootTables.f_1278071, m_8036282(Blocks.RED_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_2084959, m_8036282(Blocks.SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_0694682, m_8036282(Blocks.SPRUCE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_9461924, m_8036282(Blocks.STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_9967033, m_8036282(Blocks.STONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_4553993, m_8036282(Blocks.SMOOTH_STONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_6639023, m_8036282(Blocks.POLISHED_GRANITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_5508914, m_8036282(Blocks.SMOOTH_RED_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_1855419, m_8036282(Blocks.MOSSY_STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_5731321, m_8036282(Blocks.POLISHED_DIORITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_3540147, m_8036282(Blocks.MOSSY_COBBLESTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_7749115, m_8036282(Blocks.END_STONE_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_9935060, m_8036282(Blocks.SMOOTH_SANDSTONE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_3364994, m_8036282(Blocks.SMOOTH_QUARTZ_SLAB));
        biConsumer.accept(BuiltInLootTables.f_2467205, m_8036282(Blocks.GRANITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_2776953, m_8036282(Blocks.ANDESITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_4340932, m_8036282(Blocks.RED_NETHER_BRICK_SLAB));
        biConsumer.accept(BuiltInLootTables.f_0634485, m_8036282(Blocks.POLISHED_ANDESITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_1712720, m_8036282(Blocks.DIORITE_SLAB));
        biConsumer.accept(BuiltInLootTables.f_8766989, m_6268329(Blocks.ACACIA_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_7236023, m_6268329(Blocks.BIRCH_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_9514722, m_6268329(Blocks.DARK_OAK_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_7326080, m_6268329(Blocks.IRON_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_6101761, m_6268329(Blocks.JUNGLE_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_8293296, m_6268329(Blocks.WOODEN_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_8811104, m_6268329(Blocks.SPRUCE_DOOR, DoorBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_6582146, m_6268329(Blocks.BLACK_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_4350568, m_6268329(Blocks.BLUE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_3992575, m_6268329(Blocks.BROWN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_2245521, m_6268329(Blocks.CYAN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_3812355, m_6268329(Blocks.GRAY_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_0704590, m_6268329(Blocks.GREEN_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_7901994, m_6268329(Blocks.LIGHT_BLUE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_8907119, m_6268329(Blocks.LIGHT_GRAY_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_9348083, m_6268329(Blocks.LIME_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_3479219, m_6268329(Blocks.MAGENTA_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_9632457, m_6268329(Blocks.PURPLE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_9178755, m_6268329(Blocks.ORANGE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_6988856, m_6268329(Blocks.PINK_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_9834979, m_6268329(Blocks.RED_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_9284523, m_6268329(Blocks.WHITE_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_5569181, m_6268329(Blocks.YELLOW_BED, BedBlock.PART, BedPart.HEAD));
        biConsumer.accept(BuiltInLootTables.f_0328906, m_6268329(Blocks.LILAC, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_5116377, m_6268329(Blocks.SUNFLOWER, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_1304282, m_6268329(Blocks.PEONY, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_5920950, m_6268329(Blocks.ROSE_BUSH, BushBlock.HALF, Half.LOWER));
        biConsumer.accept(BuiltInLootTables.f_0807124, m_6268329(Blocks.TNT, TntBlock.UNSTABLE, false));
        biConsumer.accept(
            BuiltInLootTables.f_7958987,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            (LootPoolEntry.C_6897528<?>)m_3229080(
                                Blocks.COCOA,
                                ItemLootEntry.m_5494999(Items.COCOA_BEANS)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(3))
                                            .m_3259801(C_6865611.m_5085280(Blocks.COCOA).m_8940967(CocoaBlock.AGE, 2))
                                    )
                            )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_4986165,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            (LootPoolEntry.C_6897528<?>)m_3229080(
                                Blocks.SEA_PICKLE,
                                ItemLootEntry.m_5494999(Blocks.SEA_PICKLE)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(2))
                                            .m_3259801(C_6865611.m_5085280(Blocks.SEA_PICKLE).m_8940967(SeaPickleBlock.PICKLES, 2))
                                    )
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(3))
                                            .m_3259801(C_6865611.m_5085280(Blocks.SEA_PICKLE).m_8940967(SeaPickleBlock.PICKLES, 3))
                                    )
                                    .m_3536775(
                                        SetCountFunction.m_6292668(C_8416772.m_4862033(4))
                                            .m_3259801(C_6865611.m_5085280(Blocks.SEA_PICKLE).m_8940967(SeaPickleBlock.PICKLES, 4))
                                    )
                            )
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.f_2260122, m_0195010(Blocks.BEACON));
        biConsumer.accept(BuiltInLootTables.f_8283793, m_0195010(Blocks.BREWING_STAND));
        biConsumer.accept(BuiltInLootTables.f_8155721, m_0195010(Blocks.CHEST));
        biConsumer.accept(BuiltInLootTables.f_1032154, m_0195010(Blocks.DISPENSER));
        biConsumer.accept(BuiltInLootTables.f_6368913, m_0195010(Blocks.DROPPER));
        biConsumer.accept(BuiltInLootTables.f_2359029, m_0195010(Blocks.ENCHANTING_TABLE));
        biConsumer.accept(BuiltInLootTables.f_9271560, m_0195010(Blocks.FURNACE));
        biConsumer.accept(BuiltInLootTables.f_5463193, m_0195010(Blocks.HOPPER));
        biConsumer.accept(BuiltInLootTables.f_4892779, m_0195010(Blocks.TRAPPED_CHEST));
        biConsumer.accept(BuiltInLootTables.f_3581896, m_0195010(Blocks.SMOKER));
        biConsumer.accept(BuiltInLootTables.f_4899582, m_0195010(Blocks.BLAST_FURNACE));
        biConsumer.accept(BuiltInLootTables.f_5046769, m_0195010(Blocks.BARREL));
        biConsumer.accept(BuiltInLootTables.f_6135967, m_9364358(Blocks.CARTOGRAPHY_TABLE));
        biConsumer.accept(BuiltInLootTables.f_9490559, m_9364358(Blocks.FLETCHING_TABLE));
        biConsumer.accept(BuiltInLootTables.f_3963491, m_9364358(Blocks.GRINDSTONE));
        biConsumer.accept(BuiltInLootTables.f_4629240, m_9364358(Blocks.LECTERN));
        biConsumer.accept(BuiltInLootTables.f_6859787, m_9364358(Blocks.SMITHING_TABLE));
        biConsumer.accept(BuiltInLootTables.f_8320416, m_9364358(Blocks.STONECUTTER));
        biConsumer.accept(BuiltInLootTables.f_7709281, m_9364358(Blocks.BELL));
        biConsumer.accept(BuiltInLootTables.f_7211631, m_2621657(Blocks.SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_3712817, m_2621657(Blocks.BLACK_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_6836789, m_2621657(Blocks.BLUE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_1773500, m_2621657(Blocks.BROWN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_4779115, m_2621657(Blocks.CYAN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_0331140, m_2621657(Blocks.GRAY_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_0479408, m_2621657(Blocks.GREEN_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_0909236, m_2621657(Blocks.LIGHT_BLUE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_2546705, m_2621657(Blocks.SILVER_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_3330427, m_2621657(Blocks.LIME_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_8731682, m_2621657(Blocks.MAGENTA_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_6957140, m_2621657(Blocks.ORANGE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_3326487, m_2621657(Blocks.PINK_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_4136982, m_2621657(Blocks.PURPLE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_7710496, m_2621657(Blocks.RED_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_7133979, m_2621657(Blocks.WHITE_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_8668153, m_2621657(Blocks.YELLOW_SHULKER_BOX));
        biConsumer.accept(BuiltInLootTables.f_9622812, m_1611341(Blocks.BLACK_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_3953690, m_1611341(Blocks.BLUE_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_2074573, m_1611341(Blocks.BROWN_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_0883906, m_1611341(Blocks.CYAN_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_1510768, m_1611341(Blocks.GRAY_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_2797439, m_1611341(Blocks.GREEN_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_6639479, m_1611341(Blocks.LIGHT_BLUE_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_7136162, m_1611341(Blocks.LIGHT_GRAY_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_8015022, m_1611341(Blocks.LIME_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_2907608, m_1611341(Blocks.MAGENTA_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_2786926, m_1611341(Blocks.ORANGE_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_6465176, m_1611341(Blocks.PINK_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_0153136, m_1611341(Blocks.PURPLE_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_6136183, m_1611341(Blocks.RED_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_2550336, m_1611341(Blocks.WHITE_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_1704389, m_1611341(Blocks.YELLOW_BANNER, StandingBannerBlock.f_2656875));
        biConsumer.accept(BuiltInLootTables.f_3590693, m_1611341(Blocks.PLAYER_HEAD, PlayerFloorSkullBlock.f_6077848));
        biConsumer.accept(BuiltInLootTables.f_8115615, m_3297809(Blocks.BIRCH_LEAVES, Blocks.BIRCH_SAPLING, f_7312667));
        biConsumer.accept(BuiltInLootTables.f_3106098, m_3297809(Blocks.ACACIA_LEAVES, Blocks.ACACIA_SAPLING, f_7312667));
        biConsumer.accept(BuiltInLootTables.f_7702641, m_3297809(Blocks.JUNGLE_LEAVES, Blocks.JUNGLE_SAPLING, f_8370086));
        biConsumer.accept(BuiltInLootTables.f_6958131, m_3297809(Blocks.SPRUCE_LEAVES, Blocks.ALL, f_7312667));
        biConsumer.accept(BuiltInLootTables.f_5668693, m_0952430(Blocks.OAK_LEAVES, Blocks.OAK_SAPLING, f_7312667));
        biConsumer.accept(BuiltInLootTables.f_8000729, m_0952430(Blocks.DARK_OAK_LEAVES, Blocks.DARK_OAK_SAPLING, f_7312667));
        LootEntityProperty.C_4630898 c_4630898 = C_6865611.m_5085280(Blocks.BEETROOTS).m_8940967(BeetrootsBlock.AGE, 3);
        biConsumer.accept(BuiltInLootTables.f_2307605, m_1159403(Blocks.BEETROOTS, Items.BEETROOT, Items.BEETROOT_SEEDS, c_4630898));
        LootEntityProperty.C_4630898 c_46308982 = C_6865611.m_5085280(Blocks.WHEAT).m_8940967(WheatBlock.AGE, 7);
        biConsumer.accept(BuiltInLootTables.f_6203702, m_1159403(Blocks.WHEAT, Items.WHEAT, Items.WHEAT_SEEDS, c_46308982));
        LootEntityProperty.C_4630898 c_46308983 = C_6865611.m_5085280(Blocks.CARROTS).m_8940967(CarrotsBlock.AGE, 7);
        biConsumer.accept(
            BuiltInLootTables.f_8374362,
            m_3229080(
                Blocks.CARROTS,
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
        biConsumer.accept(
            BuiltInLootTables.f_2126245,
            m_3229080(
                Blocks.POTATOES,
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
        biConsumer.accept(BuiltInLootTables.f_7647596, m_0376860(Blocks.BROWN_MUSHROOM_BLOCK, Blocks.BROWN_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_1270932, m_0376860(Blocks.RED_MUSHROOM_BLOCK, Blocks.RED_MUSHROOM));
        biConsumer.accept(BuiltInLootTables.f_1693515, m_2398488(Blocks.COAL_ORE, Items.COAL));
        biConsumer.accept(BuiltInLootTables.f_6006347, m_2398488(Blocks.EMERALD_ORE, Items.EMERALD));
        biConsumer.accept(BuiltInLootTables.f_6694099, m_2398488(Blocks.QUARTZ_ORE, Items.QUARTZ));
        biConsumer.accept(BuiltInLootTables.f_8947340, m_2398488(Blocks.DIAMOND_ORE, Items.DIAMOND));
        biConsumer.accept(
            BuiltInLootTables.f_7677543,
            m_2730453(
                Blocks.LAPIS_ORE,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.LAPIS_ORE,
                    ItemLootEntry.m_5494999(Items.LAPIS_LAZULI)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 9.0F)))
                        .m_3536775(C_9352069.m_6371805(Enchantments.FORTUNE))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.f_7138774, m_4530391(Blocks.WEB, (LootPoolEntry.C_6897528<?>)m_2437258(Blocks.WEB, ItemLootEntry.m_5494999(Items.STRING)))
        );
        biConsumer.accept(
            BuiltInLootTables.f_9973315,
            m_2097928(
                Blocks.DEADBUSH,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.DEADBUSH, ItemLootEntry.m_5494999(Items.STICK).m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(0.0F, 2.0F)))
                )
            )
        );
        biConsumer.accept(BuiltInLootTables.f_6067860, m_0796255(Blocks.SEA_GRASS));
        biConsumer.accept(BuiltInLootTables.f_3516585, m_0796255(Blocks.VINE));
        biConsumer.accept(BuiltInLootTables.f_3596685, m_0796255(Blocks.TALL_SEAGRASS));
        biConsumer.accept(BuiltInLootTables.f_4590375, m_0796255(Blocks.FERN));
        biConsumer.accept(
            BuiltInLootTables.f_7478476,
            m_2097928(
                Blocks.GRASS,
                ((C_9043935.C_2530295)((C_9043935.C_2530295)m_2437258(Blocks.TALL_GRASS, ItemLootEntry.m_5494999(Items.WHEAT_SEEDS)))
                        .m_3259801(C_6865611.m_5085280(Blocks.TALL_GRASS).m_8940967(BushBlock.HALF, Half.LOWER)))
                    .m_3259801(RandomChanceCondition.m_7878467(0.125F))
            )
        );
        biConsumer.accept(BuiltInLootTables.f_9779035, m_2664724(Blocks.MELON_STEM, Items.MELON_SEEDS));
        biConsumer.accept(BuiltInLootTables.f_0971897, m_2664724(Blocks.PUMPKIN_STEM, Items.PUMPKIN_SEEDS));
        biConsumer.accept(
            BuiltInLootTables.f_4356225,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_1978498(C_8416772.m_4862033(1))
                        .m_1067004(
                            ((C_9043935.C_2530295)m_2437258(Blocks.CHORUS_FLOWER, ItemLootEntry.m_5494999(Blocks.CHORUS_FLOWER)))
                                .m_3259801(EntityPropertiesCondition.m_4219400(LootContext.EntityTarget.THIS))
                        )
                )
        );
        biConsumer.accept(BuiltInLootTables.f_5364801, m_7509095(Blocks.FERN));
        biConsumer.accept(BuiltInLootTables.f_8839250, m_7509095(Blocks.GRASS));
        biConsumer.accept(
            BuiltInLootTables.f_4627998,
            m_2730453(
                Blocks.GLOWSTONE,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.GLOWSTONE,
                    ItemLootEntry.m_5494999(Items.GLOWSTONE_DUST)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_9250291(1, 4)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.f_6935990,
            m_2730453(
                Blocks.MELON_BLOCK,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.MELON_BLOCK,
                    ItemLootEntry.m_5494999(Items.MELON_SLICE)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(3.0F, 7.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_6833477(9)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.f_2183617,
            m_2730453(
                Blocks.REDSTONE_ORE,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.REDSTONE_ORE,
                    ItemLootEntry.m_5494999(Items.REDSTONE)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(4.0F, 5.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.f_7829507,
            m_2730453(
                Blocks.SEA_LANTERN,
                (LootPoolEntry.C_6897528<?>)m_3229080(
                    Blocks.SEA_LANTERN,
                    ItemLootEntry.m_5494999(Items.PRISMARINE_CRYSTALS)
                        .m_3536775(SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 3.0F)))
                        .m_3536775(C_9352069.m_1951026(Enchantments.FORTUNE))
                        .m_3536775(C_0546124.m_1844475(C_1214231.m_9250291(1, 5)))
                )
            )
        );
        biConsumer.accept(
            BuiltInLootTables.f_9215925,
            LootTable.m_5881852()
                .m_0503544(
                    m_3229080(
                        Blocks.NETHER_WART,
                        LootPool.m_1751991()
                            .m_1978498(C_8416772.m_4862033(1))
                            .m_1067004(
                                ItemLootEntry.m_5494999(Items.NETHER_WART)
                                    .m_3536775(
                                        SetCountFunction.m_6292668(RandomNumberBounds.between(2.0F, 4.0F))
                                            .m_3259801(C_6865611.m_5085280(Blocks.NETHER_WART).m_8940967(NetherWartBlock.AGE, 3))
                                    )
                                    .m_3536775(
                                        C_9352069.m_1951026(Enchantments.FORTUNE)
                                            .m_3259801(C_6865611.m_5085280(Blocks.NETHER_WART).m_8940967(NetherWartBlock.AGE, 3))
                                    )
                            )
                    )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_9362287,
            LootTable.m_5881852()
                .m_0503544(
                    LootPool.m_1751991()
                        .m_3259801(EntityPropertiesCondition.m_4219400(LootContext.EntityTarget.THIS))
                        .m_1067004(
                            C_1565121.m_9583768(
                                C_1565121.m_9583768(
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 1)),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 2))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 3))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(3))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 4))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(4))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 5))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(5))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 6))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(6))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL)
                                            .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 7))
                                            .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(7))),
                                        ItemLootEntry.m_5494999(Items.SNOWBALL).m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(8)))
                                    )
                                    .m_3259801(f_0597977),
                                C_1565121.m_9583768(
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 1)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(2)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 2)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(3)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 3)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(4)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 4)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(5)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 5)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(6)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 6)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW_LAYER)
                                        .m_3536775(SetCountFunction.m_6292668(C_8416772.m_4862033(7)))
                                        .m_3259801(C_6865611.m_5085280(Blocks.SNOW_LAYER).m_8940967(SnowLayerBlock.LAYERS, 7)),
                                    ItemLootEntry.m_5494999(Blocks.SNOW)
                                )
                            )
                        )
                )
        );
        biConsumer.accept(
            BuiltInLootTables.f_8782794,
            m_2730453(
                Blocks.GRAVEL,
                m_2437258(
                    Blocks.GRAVEL,
                    ItemLootEntry.m_5494999(Items.FLINT)
                        .m_3259801(C_9989529.m_7362119(Enchantments.FORTUNE, 0.1F, 0.14285715F, 0.25F, 1.0F))
                        .m_9377052(ItemLootEntry.m_5494999(Blocks.GRAVEL))
                )
            )
        );
        biConsumer.accept(BuiltInLootTables.f_1928065, m_5549670(Blocks.GLASS));
        biConsumer.accept(BuiltInLootTables.f_5100258, m_5549670(Blocks.WHITE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_2316066, m_5549670(Blocks.ORANGE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_6086058, m_5549670(Blocks.MAGENTA_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_0504803, m_5549670(Blocks.LIGHT_BLUE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_4722974, m_5549670(Blocks.YELLOW_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_8635316, m_5549670(Blocks.LIME_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_5409388, m_5549670(Blocks.PINK_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_5045858, m_5549670(Blocks.GRAY_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_5967122, m_5549670(Blocks.LIGHT_GRAY_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_0250954, m_5549670(Blocks.CYAN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_2833189, m_5549670(Blocks.PURPLE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_1260204, m_5549670(Blocks.BLUE_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_6769832, m_5549670(Blocks.BROWN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_8514541, m_5549670(Blocks.GREEN_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_1368244, m_5549670(Blocks.RED_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_8926175, m_5549670(Blocks.BLACK_STAINED_GLASS));
        biConsumer.accept(BuiltInLootTables.f_1891729, m_5549670(Blocks.GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_8913091, m_5549670(Blocks.WHITE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_2376074, m_5549670(Blocks.ORANGE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_2231116, m_5549670(Blocks.MAGENTA_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_9105408, m_5549670(Blocks.LIGHT_BLUE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_8788834, m_5549670(Blocks.YELLOW_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_8573784, m_5549670(Blocks.LIME_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_8564597, m_5549670(Blocks.PINK_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_4080047, m_5549670(Blocks.GRAY_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_3795950, m_5549670(Blocks.LIGHT_GRAY_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_9030347, m_5549670(Blocks.CYAN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_8462378, m_5549670(Blocks.PURPLE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_2864047, m_5549670(Blocks.BLUE_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_1116002, m_5549670(Blocks.BROWN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_4038188, m_5549670(Blocks.GREEN_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_6797769, m_5549670(Blocks.RED_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_2457863, m_5549670(Blocks.BLACK_STAINED_GLASS_PANE));
        biConsumer.accept(BuiltInLootTables.f_5691358, m_5549670(Blocks.ICE));
        biConsumer.accept(BuiltInLootTables.f_3399318, m_5549670(Blocks.PACKED_ICE));
        biConsumer.accept(BuiltInLootTables.f_3287945, m_5549670(Blocks.BLUE_ICE));
        biConsumer.accept(BuiltInLootTables.f_2723996, m_5549670(Blocks.TURTLE_EGG));
        biConsumer.accept(BuiltInLootTables.f_7767530, m_5549670(Blocks.MUSHROOM_STEM));
        biConsumer.accept(BuiltInLootTables.f_0530543, m_5549670(Blocks.DEAD_TUBE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_1263086, m_5549670(Blocks.DEAD_BRAIN_CORAL));
        biConsumer.accept(BuiltInLootTables.f_4652660, m_5549670(Blocks.DEAD_BUBBLE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_4704472, m_5549670(Blocks.DEAD_FIRE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_1480775, m_5549670(Blocks.DEAD_HORN_CORAL));
        biConsumer.accept(BuiltInLootTables.f_2637304, m_5549670(Blocks.TUBE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_2382190, m_5549670(Blocks.BRAIN_CORAL));
        biConsumer.accept(BuiltInLootTables.f_0444715, m_5549670(Blocks.BUBBLE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_0945677, m_5549670(Blocks.FIRE_CORAL));
        biConsumer.accept(BuiltInLootTables.f_2738253, m_5549670(Blocks.HORN_CORAL));
        biConsumer.accept(BuiltInLootTables.f_1906670, m_5549670(Blocks.DEAD_TUBE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_6803823, m_5549670(Blocks.DEAD_BRAIN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_2922310, m_5549670(Blocks.DEAD_BUBBLE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_8319954, m_5549670(Blocks.DEAD_FIRE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_4155470, m_5549670(Blocks.DEAD_HORN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_5277545, m_5549670(Blocks.TUBE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_5002604, m_5549670(Blocks.BRAIN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_6546538, m_5549670(Blocks.BUBBLE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_2181322, m_5549670(Blocks.FIRE_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_4985858, m_5549670(Blocks.HORN_CORAL_FAN));
        biConsumer.accept(BuiltInLootTables.f_7424182, m_5549670(Blocks.STONE));
        biConsumer.accept(BuiltInLootTables.f_9315392, m_5549670(Blocks.COBBLESTONE));
        biConsumer.accept(BuiltInLootTables.f_1026496, m_5549670(Blocks.STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_8472370, m_5549670(Blocks.MOSSY_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_2291962, m_5549670(Blocks.CRACKED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_3889360, m_5549670(Blocks.CHISELED_STONE_BRICKS));
        biConsumer.accept(BuiltInLootTables.f_7546672, m_3769395());
        biConsumer.accept(BuiltInLootTables.f_3848760, m_3769395());
        biConsumer.accept(BuiltInLootTables.f_8143887, m_3769395());
        biConsumer.accept(BuiltInLootTables.f_1353476, m_3769395());
        biConsumer.accept(BuiltInLootTables.f_9683334, m_3769395());
    }
}

