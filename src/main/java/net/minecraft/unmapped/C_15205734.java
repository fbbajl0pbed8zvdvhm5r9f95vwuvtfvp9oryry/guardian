package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.trade.TradeOffer;
import net.minecraft.world.village.trade.Trader;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_15205734 {
    private static final Logger f_29114103 = LogManager.getLogger();
    public static final Map<C_12106340, Int2ObjectMap<C_15205734.C_45502249[]>> f_63549160 = Utils.make(
        Maps.newHashMap(),
        hashMap -> {
            hashMap.put(
                C_12106340.FARMER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.WHEAT, new C_15205734.C_72563546(18, 22)),
                            new C_15205734.C_50251182(Items.POTATO, new C_15205734.C_72563546(15, 19)),
                            new C_15205734.C_50251182(Items.CARROT, new C_15205734.C_72563546(15, 19)),
                            new C_15205734.C_90095473(Items.BREAD, new C_15205734.C_72563546(-4, -2))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Blocks.PUMPKIN, new C_15205734.C_72563546(8, 13)),
                            new C_15205734.C_90095473(Items.PUMPKIN_PIE, new C_15205734.C_72563546(-3, -2))
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Blocks.MELON_BLOCK, new C_15205734.C_72563546(7, 12)),
                            new C_15205734.C_90095473(Items.APPLE, new C_15205734.C_72563546(-7, -5))
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(Items.COOKIE, new C_15205734.C_72563546(-10, -6)),
                            new C_15205734.C_90095473(Blocks.CAKE, new C_15205734.C_72563546(1, 1))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.FISHERMAN,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.STRING, new C_15205734.C_72563546(15, 20)),
                            new C_15205734.C_50251182(Items.COAL, new C_15205734.C_72563546(16, 24)),
                            new C_15205734.C_32926399(Items.COD, new C_15205734.C_72563546(6, 6), Items.COOKED_COD, new C_15205734.C_72563546(6, 6)),
                            new C_15205734.C_32926399(Items.SALMON, new C_15205734.C_72563546(6, 6), Items.COOKED_SALMON, new C_15205734.C_72563546(6, 6))
                        },
                        2,
                        new C_15205734.C_45502249[]{new C_15205734.C_98013150(Items.FISHING_ROD, new C_15205734.C_72563546(7, 8))}
                    )
                )
            );
            hashMap.put(
                C_12106340.SHEPHERD,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Blocks.WHITE_WOOL, new C_15205734.C_72563546(16, 22)),
                            new C_15205734.C_90095473(Items.SHEARS, new C_15205734.C_72563546(3, 4))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(new ItemStack(Blocks.WHITE_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.ORANGE_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.MAGENTA_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.LIGHT_BLUE_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.YELLOW_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.LIME_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.PINK_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.GRAY_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.LIGHT_GRAY_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.CYAN_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.PURPLE_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.BLUE_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.BROWN_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.GREEN_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.RED_WOOL), new C_15205734.C_72563546(1, 2)),
                            new C_15205734.C_90095473(new ItemStack(Blocks.BLACK_WOOL), new C_15205734.C_72563546(1, 2))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.FLETCHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.STRING, new C_15205734.C_72563546(15, 20)),
                            new C_15205734.C_90095473(Items.ARROW, new C_15205734.C_72563546(-12, -8))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(Items.BOW, new C_15205734.C_72563546(2, 3)),
                            new C_15205734.C_32926399(Blocks.GRAVEL, new C_15205734.C_72563546(10, 10), Items.FLINT, new C_15205734.C_72563546(6, 10))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.LIBRARIAN,
                m_31365790(
                    ImmutableMap.<Integer, C_15205734.C_45502249[]>builder()
                        .put(
                            1,
                            new C_15205734.C_45502249[]{new C_15205734.C_50251182(Items.PAPER, new C_15205734.C_72563546(24, 36)), new C_15205734.C_24151414()}
                        )
                        .put(
                            2,
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_50251182(Items.BOOK, new C_15205734.C_72563546(8, 10)),
                                new C_15205734.C_90095473(Items.COMPASS, new C_15205734.C_72563546(10, 12)),
                                new C_15205734.C_90095473(Blocks.BOOKSHELF, new C_15205734.C_72563546(3, 4))
                            }
                        )
                        .put(
                            3,
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_50251182(Items.WRITTEN_BOOK, new C_15205734.C_72563546(2, 2)),
                                new C_15205734.C_90095473(Items.CLOCK, new C_15205734.C_72563546(10, 12)),
                                new C_15205734.C_90095473(Blocks.GLASS, new C_15205734.C_72563546(-5, -3))
                            }
                        )
                        .put(4, new C_15205734.C_45502249[]{new C_15205734.C_24151414()})
                        .put(5, new C_15205734.C_45502249[]{new C_15205734.C_24151414()})
                        .put(6, new C_15205734.C_45502249[]{new C_15205734.C_90095473(Items.NAME_TAG, new C_15205734.C_72563546(20, 22))})
                        .build()
                )
            );
            hashMap.put(
                C_12106340.CARTOGRAPHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{new C_15205734.C_50251182(Items.PAPER, new C_15205734.C_72563546(24, 36))},
                        2,
                        new C_15205734.C_45502249[]{new C_15205734.C_50251182(Items.COMPASS, new C_15205734.C_72563546(1, 1))},
                        3,
                        new C_15205734.C_45502249[]{new C_15205734.C_90095473(Items.EMPTY_MAP, new C_15205734.C_72563546(7, 11))},
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_60105851(new C_15205734.C_72563546(12, 20), "Monument", MapDecoration.Type.MONUMENT),
                            new C_15205734.C_60105851(new C_15205734.C_72563546(16, 28), "Mansion", MapDecoration.Type.MANSION)
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.CLERIC,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.ROTTEN_FLESH, new C_15205734.C_72563546(36, 40)),
                            new C_15205734.C_50251182(Items.GOLD_INGOT, new C_15205734.C_72563546(8, 10))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(Items.REDSTONE, new C_15205734.C_72563546(-4, -1)),
                            new C_15205734.C_90095473(new ItemStack(Items.LAPIS_LAZULI), new C_15205734.C_72563546(-2, -1))
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(Items.ENDER_PEARL, new C_15205734.C_72563546(4, 7)),
                            new C_15205734.C_90095473(Blocks.GLOWSTONE, new C_15205734.C_72563546(-3, -1))
                        },
                        4,
                        new C_15205734.C_45502249[]{new C_15205734.C_90095473(Items.EXPERIENCE_BOTTLE, new C_15205734.C_72563546(3, 11))}
                    )
                )
            );
            hashMap.put(
                C_12106340.ARMORER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.COAL, new C_15205734.C_72563546(16, 24)),
                            new C_15205734.C_90095473(Items.IRON_HELMET, new C_15205734.C_72563546(4, 6))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.IRON_INGOT, new C_15205734.C_72563546(7, 9)),
                            new C_15205734.C_90095473(Items.IRON_CHESTPLATE, new C_15205734.C_72563546(10, 14))
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.DIAMOND, new C_15205734.C_72563546(3, 4)),
                            new C_15205734.C_98013150(Items.DIAMOND_CHESTPLATE, new C_15205734.C_72563546(16, 19))
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_90095473(Items.CHAINMAIL_BOOTS, new C_15205734.C_72563546(5, 7)),
                            new C_15205734.C_90095473(Items.CHAINMAIL_LEGGINGS, new C_15205734.C_72563546(9, 11)),
                            new C_15205734.C_90095473(Items.CHAINMAIL_HELMET, new C_15205734.C_72563546(5, 7)),
                            new C_15205734.C_90095473(Items.CHAINMAIL_CHESTPLATE, new C_15205734.C_72563546(11, 15))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.WEAPONSMITH,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.COAL, new C_15205734.C_72563546(16, 24)),
                            new C_15205734.C_90095473(Items.IRON_AXE, new C_15205734.C_72563546(6, 8))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.IRON_INGOT, new C_15205734.C_72563546(7, 9)),
                            new C_15205734.C_98013150(Items.IRON_SWORD, new C_15205734.C_72563546(9, 10))
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.DIAMOND, new C_15205734.C_72563546(3, 4)),
                            new C_15205734.C_98013150(Items.DIAMOND_SWORD, new C_15205734.C_72563546(12, 15)),
                            new C_15205734.C_98013150(Items.DIAMOND_AXE, new C_15205734.C_72563546(9, 12))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.TOOLSMITH,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.COAL, new C_15205734.C_72563546(16, 24)),
                            new C_15205734.C_98013150(Items.IRON_SHOVEL, new C_15205734.C_72563546(5, 7))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.IRON_INGOT, new C_15205734.C_72563546(7, 9)),
                            new C_15205734.C_98013150(Items.IRON_PICKAXE, new C_15205734.C_72563546(9, 11))
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.DIAMOND, new C_15205734.C_72563546(3, 4)),
                            new C_15205734.C_98013150(Items.DIAMOND_PICKAXE, new C_15205734.C_72563546(12, 15))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.BUTCHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.PORKCHOP, new C_15205734.C_72563546(14, 18)),
                            new C_15205734.C_50251182(Items.CHICKEN, new C_15205734.C_72563546(14, 18))
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.COAL, new C_15205734.C_72563546(16, 24)),
                            new C_15205734.C_90095473(Items.COOKED_PORKCHOP, new C_15205734.C_72563546(-7, -5)),
                            new C_15205734.C_90095473(Items.COOKED_CHICKEN, new C_15205734.C_72563546(-8, -6))
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.LEATHERWORKER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_50251182(Items.LEATHER, new C_15205734.C_72563546(9, 12)),
                            new C_15205734.C_90095473(Items.LEATHER_LEGGINGS, new C_15205734.C_72563546(2, 4))
                        },
                        2,
                        new C_15205734.C_45502249[]{new C_15205734.C_98013150(Items.LEATHER_CHESTPLATE, new C_15205734.C_72563546(7, 12))},
                        3,
                        new C_15205734.C_45502249[]{new C_15205734.C_90095473(Items.SADDLE, new C_15205734.C_72563546(8, 10))}
                    )
                )
            );
        }
    );
    public static final Int2ObjectMap<C_15205734.C_45502249[]> f_19059951 = m_31365790(
        ImmutableMap.of(
            1,
            new C_15205734.C_45502249[]{
                new C_15205734.C_90095473(Items.SEA_PICKLE, new C_15205734.C_72563546(2, 2)),
                new C_15205734.C_90095473(Items.SLIME_BALL, new C_15205734.C_72563546(4, 4)),
                new C_15205734.C_90095473(Items.GLOWSTONE, new C_15205734.C_72563546(2, 2)),
                new C_15205734.C_90095473(Items.NAUTILUS_SHELL, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.FERN, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.SUGAR_CANE, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.PUMPKIN, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.KELP, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.CACTUS, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.DANDELION, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.POPPY, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.BLUE_ORCHID, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.ALLIUM, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.AZURE_BLUET, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.RED_TULIP, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.ORANGE_TULIP, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.WHITE_TULIP, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.PINK_TULIP, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.OXEYE_DAISY, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.CORNFLOWER, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.LILY_OF_THE_VALLEY, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.WHEAT_SEEDS, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.BEETROOT_SEEDS, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.PUMPKIN_SEEDS, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.MELON_SEEDS, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.ACACIA_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.BIRCH_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.DARK_OAK_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.JUNGLE_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.OAK_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.SPRUCE_SAPLING, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.RED_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.WHITE_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.BLUE_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.PINK_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.BLACK_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.GREEN_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.LIGHT_GRAY_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.MAGENTA_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.YELLOW_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.GRAY_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.PURPLE_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.LIGHT_BLUE_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.LIME_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.ORANGE_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.BROWN_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.CYAN_DYE, new C_15205734.C_72563546(-3, -3)),
                new C_15205734.C_90095473(Items.BRAIN_CORAL_BLOCK, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.BUBBLE_CORAL_BLOCK, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.FIRE_CORAL_BLOCK, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.HORN_CORAL_BLOCK, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.TUBE_CORAL_BLOCK, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.VINE, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.BROWN_MUSHROOM, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.RED_MUSHROOM, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.LILY_PAD, new C_15205734.C_72563546(-2, -2)),
                new C_15205734.C_90095473(Items.SAND, new C_15205734.C_72563546(-8, -8)),
                new C_15205734.C_90095473(Items.RED_SAND, new C_15205734.C_72563546(-4, -4))
            },
            2,
            new C_15205734.C_45502249[]{
                new C_15205734.C_90095473(Items.TROPICAL_FISH_BUCKET, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.PUFFERFISH_BUCKET, new C_15205734.C_72563546(5, 5)),
                new C_15205734.C_90095473(Items.PACKED_ICE, new C_15205734.C_72563546(3, 3)),
                new C_15205734.C_90095473(Items.BLUE_ICE, new C_15205734.C_72563546(6, 6)),
                new C_15205734.C_90095473(Items.GUNPOWDER, new C_15205734.C_72563546(1, 1)),
                new C_15205734.C_90095473(Items.PODZOL, new C_15205734.C_72563546(3, 3))
            }
        )
    );

    private static Int2ObjectMap<C_15205734.C_45502249[]> m_31365790(ImmutableMap<Integer, C_15205734.C_45502249[]> immutableMap) {
        return new Int2ObjectOpenHashMap<>(immutableMap);
    }

    static class C_24151414 implements C_15205734.C_45502249 {
        private C_24151414() {
        }

        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            Enchantment enchantment = Registry.ENCHANTMENT.pick(random);
            int i = MathHelper.nextInt(random, enchantment.getMinLevel(), enchantment.getMaxLevel());
            ItemStack itemStack = EnchantedBookItem.withEnchantment(new EnchantmentEntry(enchantment, i));
            int j = 2 + random.nextInt(5 + i * 10) + 3 * i;
            if (enchantment.isTreasure()) {
                j *= 2;
            }

            if (j > 64) {
                j = 64;
            }

            return new TradeOffer(new ItemStack(Items.BOOK), new ItemStack(Items.EMERALD, j), itemStack);
        }
    }

    static class C_32926399 implements C_15205734.C_45502249 {
        public final ItemStack f_39748610;
        public final C_15205734.C_72563546 f_57159663;
        public final ItemStack f_46241268;
        public final C_15205734.C_72563546 f_69852127;

        public C_32926399(ItemLike itemLike, C_15205734.C_72563546 c_72563546, Item item, C_15205734.C_72563546 c_725635462) {
            this.f_39748610 = new ItemStack(itemLike);
            this.f_57159663 = c_72563546;
            this.f_46241268 = new ItemStack(item);
            this.f_69852127 = c_725635462;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            int i = this.f_57159663.m_15450506(random);
            int j = this.f_69852127.m_15450506(random);
            return new TradeOffer(new ItemStack(this.f_39748610.getItem(), i), new ItemStack(Items.EMERALD), new ItemStack(this.f_46241268.getItem(), j));
        }
    }

    public interface C_45502249 {
        @Nullable
        TradeOffer m_90671168(Trader trader, Random random);
    }

    static class C_50251182 implements C_15205734.C_45502249 {
        public final Item f_83816544;
        public final C_15205734.C_72563546 f_71263535;

        public C_50251182(ItemLike itemLike, C_15205734.C_72563546 c_72563546) {
            this.f_83816544 = itemLike.asItem();
            this.f_71263535 = c_72563546;
        }

        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            ItemStack itemStack = new ItemStack(this.f_83816544, this.f_71263535 == null ? 1 : this.f_71263535.m_15450506(random));
            return new TradeOffer(itemStack, new ItemStack(Items.EMERALD));
        }
    }

    static class C_60105851 implements C_15205734.C_45502249 {
        public final C_15205734.C_72563546 f_72819261;
        public final String f_59701549;
        public final MapDecoration.Type f_02812960;

        public C_60105851(C_15205734.C_72563546 c_72563546, String string, MapDecoration.Type type) {
            this.f_72819261 = c_72563546;
            this.f_59701549 = string;
            this.f_02812960 = type;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            int i = this.f_72819261.m_15450506(random);
            World world = trader.getTradeWorld();
            BlockPos blockPos = world.findNearestStructure(this.f_59701549, trader.getTradePos(), 100, true);
            if (blockPos != null) {
                ItemStack itemStack = FilledMapItem.of(world, blockPos.getX(), blockPos.getZ(), (byte)2, true, true);
                FilledMapItem.updateExplorationMap(world, itemStack);
                SavedMapData.addDecoration(itemStack, blockPos, "+", this.f_02812960);
                itemStack.setHoverName(new TranslatableText("filled_map." + this.f_59701549.toLowerCase(Locale.ROOT)));
                return new TradeOffer(new ItemStack(Items.EMERALD, i), new ItemStack(Items.COMPASS), itemStack);
            } else {
                return null;
            }
        }
    }

    static class C_72563546 {
        private final int f_62274086;
        private final int f_55869660;

        public C_72563546(int i, int j) {
            this.f_62274086 = i;
            this.f_55869660 = 1 + Math.max(0, j - i);
            if (j < i) {
                C_15205734.f_29114103.warn("PriceRange({}, {}) invalid, {} smaller than {}", i, j, j, i);
            }
        }

        public int m_15450506(Random random) {
            return this.f_62274086 + random.nextInt(this.f_55869660);
        }
    }

    static class C_90095473 implements C_15205734.C_45502249 {
        public final ItemStack f_17543644;
        public final C_15205734.C_72563546 f_57665255;

        public C_90095473(Block block, C_15205734.C_72563546 c_72563546) {
            this(new ItemStack(block), c_72563546);
        }

        public C_90095473(Item item, C_15205734.C_72563546 c_72563546) {
            this(new ItemStack(item), c_72563546);
        }

        public C_90095473(ItemStack itemStack, C_15205734.C_72563546 c_72563546) {
            this.f_17543644 = itemStack;
            this.f_57665255 = c_72563546;
        }

        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            int i = 1;
            if (this.f_57665255 != null) {
                i = this.f_57665255.m_15450506(random);
            }

            ItemStack itemStack;
            ItemStack itemStack2;
            if (i < 0) {
                itemStack = new ItemStack(Items.EMERALD);
                itemStack2 = new ItemStack(this.f_17543644.getItem(), -i);
            } else {
                itemStack = new ItemStack(Items.EMERALD, i);
                itemStack2 = new ItemStack(this.f_17543644.getItem());
            }

            return new TradeOffer(itemStack, itemStack2);
        }
    }

    static class C_98013150 implements C_15205734.C_45502249 {
        public final ItemStack f_72063635;
        public final C_15205734.C_72563546 f_69017059;

        public C_98013150(Item item, C_15205734.C_72563546 c_72563546) {
            this.f_72063635 = new ItemStack(item);
            this.f_69017059 = c_72563546;
        }

        @Override
        public TradeOffer m_90671168(Trader trader, Random random) {
            int i = 1;
            if (this.f_69017059 != null) {
                i = this.f_69017059.m_15450506(random);
            }

            ItemStack itemStack = new ItemStack(Items.EMERALD, i);
            ItemStack itemStack2 = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(this.f_72063635.getItem()), 5 + random.nextInt(15), false);
            return new TradeOffer(itemStack, itemStack2);
        }
    }
}

