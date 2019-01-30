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

public class C_3982444 {
    private static final Logger f_4246478 = LogManager.getLogger();
    public static final Map<C_2686800, Int2ObjectMap<C_3982444.C_6431897[]>> f_5072398 = Utils.make(
        Maps.newHashMap(),
        hashMap -> {
            hashMap.put(
                C_2686800.f_8752463,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.WHEAT, new C_3982444.C_5184786(18, 22)),
                            new C_3982444.C_7306513(Items.POTATO, new C_3982444.C_5184786(15, 19)),
                            new C_3982444.C_7306513(Items.CARROT, new C_3982444.C_5184786(15, 19)),
                            new C_3982444.C_1075720(Items.BREAD, new C_3982444.C_5184786(-4, -2))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Blocks.PUMPKIN, new C_3982444.C_5184786(8, 13)),
                            new C_3982444.C_1075720(Items.PUMPKIN_PIE, new C_3982444.C_5184786(-3, -2))
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Blocks.MELON_BLOCK, new C_3982444.C_5184786(7, 12)),
                            new C_3982444.C_1075720(Items.APPLE, new C_3982444.C_5184786(-7, -5))
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(Items.COOKIE, new C_3982444.C_5184786(-10, -6)),
                            new C_3982444.C_1075720(Blocks.CAKE, new C_3982444.C_5184786(1, 1))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3287792,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.STRING, new C_3982444.C_5184786(15, 20)),
                            new C_3982444.C_7306513(Items.COAL, new C_3982444.C_5184786(16, 24)),
                            new C_3982444.C_1664881(Items.COD, new C_3982444.C_5184786(6, 6), Items.COOKED_COD, new C_3982444.C_5184786(6, 6)),
                            new C_3982444.C_1664881(Items.SALMON, new C_3982444.C_5184786(6, 6), Items.COOKED_SALMON, new C_3982444.C_5184786(6, 6))
                        },
                        2,
                        new C_3982444.C_6431897[]{new C_3982444.C_5936683(Items.FISHING_ROD, new C_3982444.C_5184786(7, 8))}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3453380,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Blocks.WHITE_WOOL, new C_3982444.C_5184786(16, 22)),
                            new C_3982444.C_1075720(Items.SHEARS, new C_3982444.C_5184786(3, 4))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(new ItemStack(Blocks.WHITE_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.ORANGE_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.MAGENTA_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.LIGHT_BLUE_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.YELLOW_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.LIME_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.PINK_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.GRAY_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.LIGHT_GRAY_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.CYAN_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.PURPLE_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.BLUE_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.BROWN_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.GREEN_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.RED_WOOL), new C_3982444.C_5184786(1, 2)),
                            new C_3982444.C_1075720(new ItemStack(Blocks.BLACK_WOOL), new C_3982444.C_5184786(1, 2))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_2651034,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.STRING, new C_3982444.C_5184786(15, 20)),
                            new C_3982444.C_1075720(Items.ARROW, new C_3982444.C_5184786(-12, -8))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(Items.BOW, new C_3982444.C_5184786(2, 3)),
                            new C_3982444.C_1664881(Blocks.GRAVEL, new C_3982444.C_5184786(10, 10), Items.FLINT, new C_3982444.C_5184786(6, 10))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_6714482,
                m_5848657(
                    ImmutableMap.<Integer, C_3982444.C_6431897[]>builder()
                        .put(1, new C_3982444.C_6431897[]{new C_3982444.C_7306513(Items.PAPER, new C_3982444.C_5184786(24, 36)), new C_3982444.C_3715023()})
                        .put(
                            2,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_7306513(Items.BOOK, new C_3982444.C_5184786(8, 10)),
                                new C_3982444.C_1075720(Items.COMPASS, new C_3982444.C_5184786(10, 12)),
                                new C_3982444.C_1075720(Blocks.BOOKSHELF, new C_3982444.C_5184786(3, 4))
                            }
                        )
                        .put(
                            3,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_7306513(Items.WRITTEN_BOOK, new C_3982444.C_5184786(2, 2)),
                                new C_3982444.C_1075720(Items.CLOCK, new C_3982444.C_5184786(10, 12)),
                                new C_3982444.C_1075720(Blocks.GLASS, new C_3982444.C_5184786(-5, -3))
                            }
                        )
                        .put(4, new C_3982444.C_6431897[]{new C_3982444.C_3715023()})
                        .put(5, new C_3982444.C_6431897[]{new C_3982444.C_3715023()})
                        .put(6, new C_3982444.C_6431897[]{new C_3982444.C_1075720(Items.NAME_TAG, new C_3982444.C_5184786(20, 22))})
                        .build()
                )
            );
            hashMap.put(
                C_2686800.f_7645670,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{new C_3982444.C_7306513(Items.PAPER, new C_3982444.C_5184786(24, 36))},
                        2,
                        new C_3982444.C_6431897[]{new C_3982444.C_7306513(Items.COMPASS, new C_3982444.C_5184786(1, 1))},
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_1075720(Items.EMPTY_MAP, new C_3982444.C_5184786(7, 11))},
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_6453942(new C_3982444.C_5184786(12, 20), "Monument", MapDecoration.Type.MONUMENT),
                            new C_3982444.C_6453942(new C_3982444.C_5184786(16, 28), "Mansion", MapDecoration.Type.MANSION)
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_0822461,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.ROTTEN_FLESH, new C_3982444.C_5184786(36, 40)),
                            new C_3982444.C_7306513(Items.GOLD_INGOT, new C_3982444.C_5184786(8, 10))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(Items.REDSTONE, new C_3982444.C_5184786(-4, -1)),
                            new C_3982444.C_1075720(new ItemStack(Items.LAPIS_LAZULI), new C_3982444.C_5184786(-2, -1))
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(Items.ENDER_PEARL, new C_3982444.C_5184786(4, 7)),
                            new C_3982444.C_1075720(Blocks.GLOWSTONE, new C_3982444.C_5184786(-3, -1))
                        },
                        4,
                        new C_3982444.C_6431897[]{new C_3982444.C_1075720(Items.EXPERIENCE_BOTTLE, new C_3982444.C_5184786(3, 11))}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3374738,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.COAL, new C_3982444.C_5184786(16, 24)),
                            new C_3982444.C_1075720(Items.IRON_HELMET, new C_3982444.C_5184786(4, 6))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.IRON_INGOT, new C_3982444.C_5184786(7, 9)),
                            new C_3982444.C_1075720(Items.IRON_CHESTPLATE, new C_3982444.C_5184786(10, 14))
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.DIAMOND, new C_3982444.C_5184786(3, 4)),
                            new C_3982444.C_5936683(Items.DIAMOND_CHESTPLATE, new C_3982444.C_5184786(16, 19))
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_1075720(Items.CHAINMAIL_BOOTS, new C_3982444.C_5184786(5, 7)),
                            new C_3982444.C_1075720(Items.CHAINMAIL_LEGGINGS, new C_3982444.C_5184786(9, 11)),
                            new C_3982444.C_1075720(Items.CHAINMAIL_HELMET, new C_3982444.C_5184786(5, 7)),
                            new C_3982444.C_1075720(Items.CHAINMAIL_CHESTPLATE, new C_3982444.C_5184786(11, 15))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_5008122,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.COAL, new C_3982444.C_5184786(16, 24)),
                            new C_3982444.C_1075720(Items.IRON_AXE, new C_3982444.C_5184786(6, 8))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.IRON_INGOT, new C_3982444.C_5184786(7, 9)),
                            new C_3982444.C_5936683(Items.IRON_SWORD, new C_3982444.C_5184786(9, 10))
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.DIAMOND, new C_3982444.C_5184786(3, 4)),
                            new C_3982444.C_5936683(Items.DIAMOND_SWORD, new C_3982444.C_5184786(12, 15)),
                            new C_3982444.C_5936683(Items.DIAMOND_AXE, new C_3982444.C_5184786(9, 12))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_8775902,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.COAL, new C_3982444.C_5184786(16, 24)),
                            new C_3982444.C_5936683(Items.IRON_SHOVEL, new C_3982444.C_5184786(5, 7))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.IRON_INGOT, new C_3982444.C_5184786(7, 9)),
                            new C_3982444.C_5936683(Items.IRON_PICKAXE, new C_3982444.C_5184786(9, 11))
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.DIAMOND, new C_3982444.C_5184786(3, 4)),
                            new C_3982444.C_5936683(Items.DIAMOND_PICKAXE, new C_3982444.C_5184786(12, 15))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_2516148,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.PORKCHOP, new C_3982444.C_5184786(14, 18)),
                            new C_3982444.C_7306513(Items.CHICKEN, new C_3982444.C_5184786(14, 18))
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.COAL, new C_3982444.C_5184786(16, 24)),
                            new C_3982444.C_1075720(Items.COOKED_PORKCHOP, new C_3982444.C_5184786(-7, -5)),
                            new C_3982444.C_1075720(Items.COOKED_CHICKEN, new C_3982444.C_5184786(-8, -6))
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3085493,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_7306513(Items.LEATHER, new C_3982444.C_5184786(9, 12)),
                            new C_3982444.C_1075720(Items.LEATHER_LEGGINGS, new C_3982444.C_5184786(2, 4))
                        },
                        2,
                        new C_3982444.C_6431897[]{new C_3982444.C_5936683(Items.LEATHER_CHESTPLATE, new C_3982444.C_5184786(7, 12))},
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_1075720(Items.SADDLE, new C_3982444.C_5184786(8, 10))}
                    )
                )
            );
        }
    );
    public static final Int2ObjectMap<C_3982444.C_6431897[]> f_4025821 = m_5848657(
        ImmutableMap.of(
            1,
            new C_3982444.C_6431897[]{
                new C_3982444.C_1075720(Items.SEA_PICKLE, new C_3982444.C_5184786(2, 2)),
                new C_3982444.C_1075720(Items.SLIME_BALL, new C_3982444.C_5184786(4, 4)),
                new C_3982444.C_1075720(Items.GLOWSTONE, new C_3982444.C_5184786(2, 2)),
                new C_3982444.C_1075720(Items.NAUTILUS_SHELL, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.FERN, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.SUGAR_CANE, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.PUMPKIN, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.KELP, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.CACTUS, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.DANDELION, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.POPPY, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.BLUE_ORCHID, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.ALLIUM, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.AZURE_BLUET, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.RED_TULIP, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.ORANGE_TULIP, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.WHITE_TULIP, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.PINK_TULIP, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.OXEYE_DAISY, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.CORNFLOWER, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.LILY_OF_THE_VALLEY, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.WHEAT_SEEDS, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.BEETROOT_SEEDS, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.PUMPKIN_SEEDS, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.MELON_SEEDS, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.ACACIA_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.BIRCH_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.DARK_OAK_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.JUNGLE_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.OAK_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.SPRUCE_SAPLING, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.RED_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.WHITE_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.BLUE_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.PINK_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.BLACK_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.GREEN_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.LIGHT_GRAY_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.MAGENTA_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.YELLOW_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.GRAY_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.PURPLE_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.LIGHT_BLUE_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.LIME_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.ORANGE_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.BROWN_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.CYAN_DYE, new C_3982444.C_5184786(-3, -3)),
                new C_3982444.C_1075720(Items.BRAIN_CORAL_BLOCK, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.BUBBLE_CORAL_BLOCK, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.FIRE_CORAL_BLOCK, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.HORN_CORAL_BLOCK, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.TUBE_CORAL_BLOCK, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.VINE, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.BROWN_MUSHROOM, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.RED_MUSHROOM, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.LILY_PAD, new C_3982444.C_5184786(-2, -2)),
                new C_3982444.C_1075720(Items.SAND, new C_3982444.C_5184786(-8, -8)),
                new C_3982444.C_1075720(Items.RED_SAND, new C_3982444.C_5184786(-4, -4))
            },
            2,
            new C_3982444.C_6431897[]{
                new C_3982444.C_1075720(Items.TROPICAL_FISH_BUCKET, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.PUFFERFISH_BUCKET, new C_3982444.C_5184786(5, 5)),
                new C_3982444.C_1075720(Items.PACKED_ICE, new C_3982444.C_5184786(3, 3)),
                new C_3982444.C_1075720(Items.BLUE_ICE, new C_3982444.C_5184786(6, 6)),
                new C_3982444.C_1075720(Items.GUNPOWDER, new C_3982444.C_5184786(1, 1)),
                new C_3982444.C_1075720(Items.PODZOL, new C_3982444.C_5184786(3, 3))
            }
        )
    );

    private static Int2ObjectMap<C_3982444.C_6431897[]> m_5848657(ImmutableMap<Integer, C_3982444.C_6431897[]> immutableMap) {
        return new Int2ObjectOpenHashMap<>(immutableMap);
    }

    static class C_1075720 implements C_3982444.C_6431897 {
        public final ItemStack f_7075806;
        public final C_3982444.C_5184786 f_6592194;

        public C_1075720(Block block, C_3982444.C_5184786 c_5184786) {
            this(new ItemStack(block), c_5184786);
        }

        public C_1075720(Item item, C_3982444.C_5184786 c_5184786) {
            this(new ItemStack(item), c_5184786);
        }

        public C_1075720(ItemStack itemStack, C_3982444.C_5184786 c_5184786) {
            this.f_7075806 = itemStack;
            this.f_6592194 = c_5184786;
        }

        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
            int i = 1;
            if (this.f_6592194 != null) {
                i = this.f_6592194.m_9823706(random);
            }

            ItemStack itemStack;
            ItemStack itemStack2;
            if (i < 0) {
                itemStack = new ItemStack(Items.EMERALD);
                itemStack2 = new ItemStack(this.f_7075806.getItem(), -i);
            } else {
                itemStack = new ItemStack(Items.EMERALD, i);
                itemStack2 = new ItemStack(this.f_7075806.getItem());
            }

            return new TradeOffer(itemStack, itemStack2);
        }
    }

    static class C_1664881 implements C_3982444.C_6431897 {
        public final ItemStack f_4761245;
        public final C_3982444.C_5184786 f_2998444;
        public final ItemStack f_6514228;
        public final C_3982444.C_5184786 f_3185910;

        public C_1664881(ItemLike itemLike, C_3982444.C_5184786 c_5184786, Item item, C_3982444.C_5184786 c_51847862) {
            this.f_4761245 = new ItemStack(itemLike);
            this.f_2998444 = c_5184786;
            this.f_6514228 = new ItemStack(item);
            this.f_3185910 = c_51847862;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
            int i = this.f_2998444.m_9823706(random);
            int j = this.f_3185910.m_9823706(random);
            return new TradeOffer(new ItemStack(this.f_4761245.getItem(), i), new ItemStack(Items.EMERALD), new ItemStack(this.f_6514228.getItem(), j));
        }
    }

    static class C_3715023 implements C_3982444.C_6431897 {
        private C_3715023() {
        }

        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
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

    static class C_5184786 {
        private final int f_3984169;
        private final int f_1575262;

        public C_5184786(int i, int j) {
            this.f_3984169 = i;
            this.f_1575262 = 1 + Math.max(0, j - i);
            if (j < i) {
                C_3982444.f_4246478.warn("PriceRange({}, {}) invalid, {} smaller than {}", i, j, j, i);
            }
        }

        public int m_9823706(Random random) {
            return this.f_3984169 + random.nextInt(this.f_1575262);
        }
    }

    static class C_5936683 implements C_3982444.C_6431897 {
        public final ItemStack f_5152542;
        public final C_3982444.C_5184786 f_7635835;

        public C_5936683(Item item, C_3982444.C_5184786 c_5184786) {
            this.f_5152542 = new ItemStack(item);
            this.f_7635835 = c_5184786;
        }

        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
            int i = 1;
            if (this.f_7635835 != null) {
                i = this.f_7635835.m_9823706(random);
            }

            ItemStack itemStack = new ItemStack(Items.EMERALD, i);
            ItemStack itemStack2 = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(this.f_5152542.getItem()), 5 + random.nextInt(15), false);
            return new TradeOffer(itemStack, itemStack2);
        }
    }

    public interface C_6431897 {
        @Nullable
        TradeOffer m_0112619(Trader trader, Random random);
    }

    static class C_6453942 implements C_3982444.C_6431897 {
        public final C_3982444.C_5184786 f_1853426;
        public final String f_4401790;
        public final MapDecoration.Type f_7961921;

        public C_6453942(C_3982444.C_5184786 c_5184786, String string, MapDecoration.Type type) {
            this.f_1853426 = c_5184786;
            this.f_4401790 = string;
            this.f_7961921 = type;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
            int i = this.f_1853426.m_9823706(random);
            World world = trader.getTradeWorld();
            BlockPos blockPos = world.findNearestStructure(this.f_4401790, trader.getTradePos(), 100, true);
            if (blockPos != null) {
                ItemStack itemStack = FilledMapItem.of(world, blockPos.getX(), blockPos.getZ(), (byte)2, true, true);
                FilledMapItem.updateExplorationMap(world, itemStack);
                SavedMapData.addDecoration(itemStack, blockPos, "+", this.f_7961921);
                itemStack.setHoverName(new TranslatableText("filled_map." + this.f_4401790.toLowerCase(Locale.ROOT)));
                return new TradeOffer(new ItemStack(Items.EMERALD, i), new ItemStack(Items.COMPASS), itemStack);
            } else {
                return null;
            }
        }
    }

    static class C_7306513 implements C_3982444.C_6431897 {
        public final Item f_1449511;
        public final C_3982444.C_5184786 f_0186647;

        public C_7306513(ItemLike itemLike, C_3982444.C_5184786 c_5184786) {
            this.f_1449511 = itemLike.asItem();
            this.f_0186647 = c_5184786;
        }

        @Override
        public TradeOffer m_0112619(Trader trader, Random random) {
            ItemStack itemStack = new ItemStack(this.f_1449511, this.f_0186647 == null ? 1 : this.f_0186647.m_9823706(random));
            return new TradeOffer(itemStack, new ItemStack(Items.EMERALD));
        }
    }
}

