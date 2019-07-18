package net.minecraft.unmapped;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentEntry;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.item.DyeColor;
import net.minecraft.item.DyeItem;
import net.minecraft.item.DyeableArmorItem;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.FilledMapItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemLike;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SuspiciousStewItem;
import net.minecraft.potion.BrewingRecipes;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionUtils;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Utils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;
import net.minecraft.world.map.MapDecoration;
import net.minecraft.world.map.SavedMapData;
import net.minecraft.world.village.trade.TradeOffer;

public class C_3982444 {
    public static final Map<C_2686800, Int2ObjectMap<C_3982444.C_6431897[]>> f_5072398 = Utils.make(
        Maps.newHashMap(),
        hashMap -> {
            hashMap.put(
                C_2686800.f_8752463,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.WHEAT, 20, 16, 2),
                            new C_3982444.C_3631031(Items.POTATO, 26, 16, 2),
                            new C_3982444.C_3631031(Items.CARROT, 22, 16, 2),
                            new C_3982444.C_3631031(Items.BEETROOT, 15, 16, 2),
                            new C_3982444.C_5867065(Items.BREAD, 1, 6, 16, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Blocks.PUMPKIN, 6, 12, 10),
                            new C_3982444.C_5867065(Items.PUMPKIN_PIE, 1, 4, 5),
                            new C_3982444.C_5867065(Items.APPLE, 1, 4, 16, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_5867065(Items.COOKIE, 3, 18, 10), new C_3982444.C_3631031(Blocks.MELON_BLOCK, 4, 12, 20)},
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_5867065(Blocks.CAKE, 1, 1, 12, 15),
                            new C_3982444.C_3082853(StatusEffects.NIGHT_VISION, 100, 15),
                            new C_3982444.C_3082853(StatusEffects.JUMP_BOOST, 160, 15),
                            new C_3982444.C_3082853(StatusEffects.WEAKNESS, 140, 15),
                            new C_3982444.C_3082853(StatusEffects.BLINDNESS, 120, 15),
                            new C_3982444.C_3082853(StatusEffects.POISON, 280, 15),
                            new C_3982444.C_3082853(StatusEffects.SATURATION, 7, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_5867065(Items.GOLDEN_CARROT, 3, 3, 30), new C_3982444.C_5867065(Items.SPECKLED_MELON, 4, 3, 30)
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
                            new C_3982444.C_3631031(Items.STRING, 20, 16, 2),
                            new C_3982444.C_3631031(Items.COAL, 10, 16, 2),
                            new C_3982444.C_7878714(Items.COD, 6, Items.COOKED_COD, 6, 16, 1),
                            new C_3982444.C_5867065(Items.COD_BUCKET, 3, 1, 16, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.COD, 15, 16, 10),
                            new C_3982444.C_7878714(Items.SALMON, 6, Items.COOKED_SALMON, 6, 16, 5),
                            new C_3982444.C_5867065(Items.CAMPFIRE, 2, 1, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.SALMON, 13, 16, 20), new C_3982444.C_8564427(Items.FISHING_ROD, 3, 3, 10, 0.2F)
                        },
                        4,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.TROPICAL_FISH, 6, 12, 30)},
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.PUFFERFISH, 4, 12, 30),
                            new C_3982444.C_7865544(
                                1,
                                12,
                                30,
                                ImmutableMap.<C_7594746, Item>builder()
                                    .put(C_7594746.f_6284939, Items.OAK_BOAT)
                                    .put(C_7594746.f_6055758, Items.SPRUCE_BOAT)
                                    .put(C_7594746.f_2030014, Items.SPRUCE_BOAT)
                                    .put(C_7594746.f_9279913, Items.JUNGLE_BOAT)
                                    .put(C_7594746.f_3410935, Items.JUNGLE_BOAT)
                                    .put(C_7594746.f_8592639, Items.ACACIA_BOAT)
                                    .put(C_7594746.f_9413490, Items.DARK_OAK_BOAT)
                                    .build()
                            )
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3453380,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Blocks.WHITE_WOOL, 18, 16, 2),
                            new C_3982444.C_3631031(Blocks.BROWN_WOOL, 18, 16, 2),
                            new C_3982444.C_3631031(Blocks.BLACK_WOOL, 18, 16, 2),
                            new C_3982444.C_3631031(Blocks.GRAY_WOOL, 18, 16, 2),
                            new C_3982444.C_5867065(Items.SHEARS, 2, 1, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.WHITE_DYE, 12, 16, 10),
                            new C_3982444.C_3631031(Items.GRAY_DYE, 12, 16, 10),
                            new C_3982444.C_3631031(Items.BLACK_DYE, 12, 16, 10),
                            new C_3982444.C_3631031(Items.LIGHT_BLUE_DYE, 12, 16, 10),
                            new C_3982444.C_3631031(Items.LIME_DYE, 12, 16, 10),
                            new C_3982444.C_5867065(Blocks.WHITE_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.ORANGE_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.MAGENTA_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIGHT_BLUE_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.YELLOW_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIME_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.PINK_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.GRAY_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIGHT_GRAY_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.CYAN_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.PURPLE_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.BLUE_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.BROWN_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.GREEN_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.RED_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.BLACK_WOOL, 1, 1, 16, 5),
                            new C_3982444.C_5867065(Blocks.WHITE_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.ORANGE_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.MAGENTA_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIGHT_BLUE_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.YELLOW_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIME_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.PINK_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.GRAY_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.LIGHT_GRAY_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.CYAN_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.PURPLE_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.BLUE_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.BROWN_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.GREEN_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.RED_CARPET, 1, 4, 16, 5),
                            new C_3982444.C_5867065(Blocks.BLACK_CARPET, 1, 4, 16, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.YELLOW_DYE, 12, 16, 20),
                            new C_3982444.C_3631031(Items.LIGHT_GRAY_DYE, 12, 16, 20),
                            new C_3982444.C_3631031(Items.ORANGE_DYE, 12, 16, 20),
                            new C_3982444.C_3631031(Items.RED_DYE, 12, 16, 20),
                            new C_3982444.C_3631031(Items.PINK_DYE, 12, 16, 20),
                            new C_3982444.C_5867065(Blocks.WHITE_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.YELLOW_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.RED_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.BLACK_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.BLUE_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.BROWN_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.CYAN_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.GRAY_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.GREEN_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.LIGHT_BLUE_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.LIGHT_GRAY_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.LIME_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.MAGENTA_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.ORANGE_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.PINK_BED, 3, 1, 12, 10),
                            new C_3982444.C_5867065(Blocks.PURPLE_BED, 3, 1, 12, 10)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.BROWN_DYE, 12, 16, 30),
                            new C_3982444.C_3631031(Items.PURPLE_DYE, 12, 16, 30),
                            new C_3982444.C_3631031(Items.BLUE_DYE, 12, 16, 30),
                            new C_3982444.C_3631031(Items.GREEN_DYE, 12, 16, 30),
                            new C_3982444.C_3631031(Items.MAGENTA_DYE, 12, 16, 30),
                            new C_3982444.C_3631031(Items.CYAN_DYE, 12, 16, 30),
                            new C_3982444.C_5867065(Items.WHITE_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.BLUE_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.LIGHT_BLUE_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.RED_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.PINK_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.GREEN_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.LIME_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.GRAY_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.BLACK_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.PURPLE_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.MAGENTA_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.CYAN_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.BROWN_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.YELLOW_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.ORANGE_BANNER, 3, 1, 12, 15),
                            new C_3982444.C_5867065(Items.LIGHT_GRAY_BANNER, 3, 1, 12, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{new C_3982444.C_5867065(Items.PAINTING, 2, 3, 30)}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_2651034,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.STICK, 32, 16, 2),
                            new C_3982444.C_5867065(Items.ARROW, 1, 16, 1),
                            new C_3982444.C_7878714(Blocks.GRAVEL, 10, Items.FLINT, 10, 12, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.FLINT, 26, 12, 10), new C_3982444.C_5867065(Items.BOW, 2, 1, 5)},
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.STRING, 14, 16, 20), new C_3982444.C_5867065(Items.CROSSBOW, 3, 1, 10)},
                        4,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.FEATHER, 24, 16, 30), new C_3982444.C_8564427(Items.BOW, 2, 3, 15)},
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.TRIPWIRE_HOOK, 8, 12, 30),
                            new C_3982444.C_8564427(Items.CROSSBOW, 3, 3, 15),
                            new C_3982444.C_1707741(Items.ARROW, 5, Items.TIPPED_ARROW, 5, 2, 12, 30)
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_6714482,
                m_5848657(
                    ImmutableMap.<Integer, C_3982444.C_6431897[]>builder()
                        .put(
                            1,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_3631031(Items.PAPER, 24, 16, 2),
                                new C_3982444.C_3715023(1),
                                new C_3982444.C_5867065(Blocks.BOOKSHELF, 6, 3, 12, 1)
                            }
                        )
                        .put(
                            2,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_3631031(Items.BOOK, 4, 12, 10), new C_3982444.C_3715023(5), new C_3982444.C_5867065(Items.LANTERN, 1, 1, 5)
                            }
                        )
                        .put(
                            3,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_3631031(Items.INK_SAC, 5, 12, 20), new C_3982444.C_3715023(10), new C_3982444.C_5867065(Items.GLASS, 1, 4, 10)
                            }
                        )
                        .put(
                            4,
                            new C_3982444.C_6431897[]{
                                new C_3982444.C_3631031(Items.WRITABLE_BOOK, 2, 12, 30),
                                new C_3982444.C_3715023(15),
                                new C_3982444.C_5867065(Items.CLOCK, 5, 1, 15),
                                new C_3982444.C_5867065(Items.COMPASS, 4, 1, 15)
                            }
                        )
                        .put(5, new C_3982444.C_6431897[]{new C_3982444.C_5867065(Items.NAME_TAG, 20, 1, 30)})
                        .build()
                )
            );
            hashMap.put(
                C_2686800.f_7645670,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.PAPER, 24, 16, 2), new C_3982444.C_5867065(Items.EMPTY_MAP, 7, 1, 1)},
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.GLASS_PANE, 11, 16, 10), new C_3982444.C_6453942(13, "Monument", MapDecoration.Type.MONUMENT, 12, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.COMPASS, 1, 12, 20), new C_3982444.C_6453942(14, "Mansion", MapDecoration.Type.MANSION, 12, 10)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_5867065(Items.ITEM_FRAME, 7, 1, 15),
                            new C_3982444.C_5867065(Items.WHITE_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.BLUE_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.LIGHT_BLUE_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.RED_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.PINK_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.GREEN_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.LIME_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.GRAY_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.BLACK_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.PURPLE_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.MAGENTA_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.CYAN_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.BROWN_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.YELLOW_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.ORANGE_BANNER, 3, 1, 15),
                            new C_3982444.C_5867065(Items.LIGHT_GRAY_BANNER, 3, 1, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{new C_3982444.C_5867065(Items.GLOBE_BANNER_PATTERN, 8, 1, 30)}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_0822461,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.ROTTEN_FLESH, 32, 16, 2), new C_3982444.C_5867065(Items.REDSTONE, 1, 2, 1)},
                        2,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.GOLD_INGOT, 3, 12, 10), new C_3982444.C_5867065(Items.LAPIS_LAZULI, 1, 1, 5)},
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.RABBIT_FOOT, 2, 12, 20), new C_3982444.C_5867065(Blocks.GLOWSTONE, 4, 1, 12, 10)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.SCUTE, 4, 12, 30),
                            new C_3982444.C_3631031(Items.GLASS_BOTTLE, 9, 12, 30),
                            new C_3982444.C_5867065(Items.ENDER_PEARL, 5, 1, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.NETHER_WART, 22, 12, 30), new C_3982444.C_5867065(Items.EXPERIENCE_BOTTLE, 3, 1, 30)
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3374738,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.COAL, 15, 16, 2),
                            new C_3982444.C_5867065(new ItemStack(Items.IRON_LEGGINGS), 7, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.IRON_BOOTS), 4, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.IRON_HELMET), 5, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.IRON_CHESTPLATE), 9, 1, 12, 1, 0.2F)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.IRON_INGOT, 4, 12, 10),
                            new C_3982444.C_5867065(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.CHAINMAIL_BOOTS), 1, 1, 12, 5, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.CHAINMAIL_LEGGINGS), 3, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.LAVA_BUCKET, 1, 12, 20),
                            new C_3982444.C_3631031(Items.DIAMOND, 1, 12, 20),
                            new C_3982444.C_5867065(new ItemStack(Items.CHAINMAIL_HELMET), 1, 1, 12, 10, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.CHAINMAIL_CHESTPLATE), 4, 1, 12, 10, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.SHIELD), 5, 1, 12, 10, 0.2F)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_8564427(Items.DIAMOND_LEGGINGS, 14, 3, 15, 0.2F), new C_3982444.C_8564427(Items.DIAMOND_BOOTS, 8, 3, 15, 0.2F)
                        },
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_8564427(Items.DIAMOND_HELMET, 8, 3, 30, 0.2F), new C_3982444.C_8564427(Items.DIAMOND_CHESTPLATE, 16, 3, 30, 0.2F)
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
                            new C_3982444.C_3631031(Items.COAL, 15, 16, 2),
                            new C_3982444.C_5867065(new ItemStack(Items.IRON_AXE), 3, 1, 12, 1, 0.2F),
                            new C_3982444.C_8564427(Items.IRON_SWORD, 2, 3, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.IRON_INGOT, 4, 12, 10), new C_3982444.C_5867065(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.FLINT, 24, 12, 20)},
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.DIAMOND, 1, 12, 30), new C_3982444.C_8564427(Items.DIAMOND_AXE, 12, 3, 15, 0.2F)
                        },
                        5,
                        new C_3982444.C_6431897[]{new C_3982444.C_8564427(Items.DIAMOND_SWORD, 8, 3, 30, 0.2F)}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_8775902,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.COAL, 15, 16, 2),
                            new C_3982444.C_5867065(new ItemStack(Items.STONE_AXE), 1, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.STONE_SHOVEL), 1, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.STONE_PICKAXE), 1, 1, 12, 1, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.STONE_HOE), 1, 1, 12, 1, 0.2F)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.IRON_INGOT, 4, 12, 10), new C_3982444.C_5867065(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.FLINT, 30, 12, 20),
                            new C_3982444.C_8564427(Items.IRON_AXE, 1, 3, 10, 0.2F),
                            new C_3982444.C_8564427(Items.IRON_SHOVEL, 2, 3, 10, 0.2F),
                            new C_3982444.C_8564427(Items.IRON_PICKAXE, 3, 3, 10, 0.2F),
                            new C_3982444.C_5867065(new ItemStack(Items.DIAMOND_HOE), 4, 1, 3, 10, 0.2F)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.DIAMOND, 1, 12, 30),
                            new C_3982444.C_8564427(Items.DIAMOND_AXE, 12, 3, 15, 0.2F),
                            new C_3982444.C_8564427(Items.DIAMOND_SHOVEL, 5, 3, 15, 0.2F)
                        },
                        5,
                        new C_3982444.C_6431897[]{new C_3982444.C_8564427(Items.DIAMOND_PICKAXE, 13, 3, 30, 0.2F)}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_2516148,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.CHICKEN, 14, 16, 2),
                            new C_3982444.C_3631031(Items.PORKCHOP, 7, 16, 2),
                            new C_3982444.C_3631031(Items.RABBIT, 4, 16, 2),
                            new C_3982444.C_5867065(Items.RABBIT_STEW, 1, 1, 1)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.COAL, 15, 16, 2),
                            new C_3982444.C_5867065(Items.COOKED_PORKCHOP, 1, 5, 16, 5),
                            new C_3982444.C_5867065(Items.COOKED_CHICKEN, 1, 8, 16, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.MUTTON, 7, 16, 20), new C_3982444.C_3631031(Items.BEEF, 10, 16, 20)},
                        4,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.DRIED_KELP_BLOCK, 10, 12, 30)},
                        5,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.SWEET_BERRIES, 10, 12, 30)}
                    )
                )
            );
            hashMap.put(
                C_2686800.f_3085493,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.LEATHER, 6, 16, 2),
                            new C_3982444.C_6826938(Items.LEATHER_LEGGINGS, 3),
                            new C_3982444.C_6826938(Items.LEATHER_CHESTPLATE, 7)
                        },
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.FLINT, 26, 12, 10),
                            new C_3982444.C_6826938(Items.LEATHER_HELMET, 5, 12, 5),
                            new C_3982444.C_6826938(Items.LEATHER_BOOTS, 4, 12, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.RABBIT_HIDE, 9, 12, 20), new C_3982444.C_6826938(Items.LEATHER_CHESTPLATE, 7)},
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.SCUTE, 4, 12, 30), new C_3982444.C_6826938(Items.LEATHER_HORSE_ARMOR, 6, 12, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_5867065(new ItemStack(Items.SADDLE), 6, 1, 12, 30, 0.2F), new C_3982444.C_6826938(Items.LEATHER_HELMET, 5, 12, 30)
                        }
                    )
                )
            );
            hashMap.put(
                C_2686800.f_8216118,
                m_5848657(
                    ImmutableMap.of(
                        1,
                        new C_3982444.C_6431897[]{new C_3982444.C_3631031(Items.CLAY_BALL, 10, 16, 2), new C_3982444.C_5867065(Items.BRICK, 1, 10, 16, 1)},
                        2,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Blocks.STONE, 20, 16, 10), new C_3982444.C_5867065(Blocks.CHISELED_STONE_BRICKS, 1, 4, 16, 5)
                        },
                        3,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Blocks.GRANITE, 16, 16, 20),
                            new C_3982444.C_3631031(Blocks.ANDESITE, 16, 16, 20),
                            new C_3982444.C_3631031(Blocks.DIORITE, 16, 16, 20),
                            new C_3982444.C_5867065(Blocks.POLISHED_ANDESITE, 1, 4, 16, 10),
                            new C_3982444.C_5867065(Blocks.POLISHED_DIORITE, 1, 4, 16, 10),
                            new C_3982444.C_5867065(Blocks.POLISHED_GRANITE, 1, 4, 16, 10)
                        },
                        4,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_3631031(Items.QUARTZ, 12, 12, 30),
                            new C_3982444.C_5867065(Blocks.ORANGE_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.WHITE_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BLUE_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.LIGHT_BLUE_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.GRAY_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.LIGHT_GRAY_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BLACK_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.RED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.PINK_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.MAGENTA_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.LIME_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.GREEN_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.CYAN_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.PURPLE_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.YELLOW_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BROWN_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.ORANGE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.WHITE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.GRAY_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.SILVER_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BLACK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.RED_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.PINK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.MAGENTA_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.LIME_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.GREEN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.CYAN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.PURPLE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.YELLOW_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_3982444.C_5867065(Blocks.BROWN_GLAZED_TERRACOTTA, 1, 1, 12, 15)
                        },
                        5,
                        new C_3982444.C_6431897[]{
                            new C_3982444.C_5867065(Blocks.QUARTZ_PILLAR, 1, 1, 12, 30), new C_3982444.C_5867065(Blocks.QUARTZ_BLOCK, 1, 1, 12, 30)
                        }
                    )
                )
            );
        }
    );
    public static final Int2ObjectMap<C_3982444.C_6431897[]> f_4025821 = m_5848657(
        ImmutableMap.of(
            1,
            new C_3982444.C_6431897[]{
                new C_3982444.C_5867065(Items.SEA_PICKLE, 2, 1, 5, 1),
                new C_3982444.C_5867065(Items.SLIME_BALL, 4, 1, 5, 1),
                new C_3982444.C_5867065(Items.GLOWSTONE, 2, 1, 5, 1),
                new C_3982444.C_5867065(Items.NAUTILUS_SHELL, 5, 1, 5, 1),
                new C_3982444.C_5867065(Items.FERN, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.SUGAR_CANE, 1, 1, 8, 1),
                new C_3982444.C_5867065(Items.PUMPKIN, 1, 1, 4, 1),
                new C_3982444.C_5867065(Items.KELP, 3, 1, 12, 1),
                new C_3982444.C_5867065(Items.CACTUS, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.DANDELION, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.POPPY, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.BLUE_ORCHID, 1, 1, 8, 1),
                new C_3982444.C_5867065(Items.ALLIUM, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.AZURE_BLUET, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.RED_TULIP, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.ORANGE_TULIP, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.WHITE_TULIP, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.PINK_TULIP, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.OXEYE_DAISY, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.CORNFLOWER, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.LILY_OF_THE_VALLEY, 1, 1, 7, 1),
                new C_3982444.C_5867065(Items.WHEAT_SEEDS, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.BEETROOT_SEEDS, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.PUMPKIN_SEEDS, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.MELON_SEEDS, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.ACACIA_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.BIRCH_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.DARK_OAK_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.JUNGLE_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.OAK_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.SPRUCE_SAPLING, 5, 1, 8, 1),
                new C_3982444.C_5867065(Items.RED_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.WHITE_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.BLUE_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.PINK_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.BLACK_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.GREEN_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.LIGHT_GRAY_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.MAGENTA_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.YELLOW_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.GRAY_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.PURPLE_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.LIGHT_BLUE_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.LIME_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.ORANGE_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.BROWN_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.CYAN_DYE, 1, 3, 12, 1),
                new C_3982444.C_5867065(Items.BRAIN_CORAL_BLOCK, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.BUBBLE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.FIRE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.HORN_CORAL_BLOCK, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.TUBE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_3982444.C_5867065(Items.VINE, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.BROWN_MUSHROOM, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.RED_MUSHROOM, 1, 1, 12, 1),
                new C_3982444.C_5867065(Items.LILY_PAD, 1, 2, 5, 1),
                new C_3982444.C_5867065(Items.SAND, 1, 8, 8, 1),
                new C_3982444.C_5867065(Items.RED_SAND, 1, 4, 6, 1)
            },
            2,
            new C_3982444.C_6431897[]{
                new C_3982444.C_5867065(Items.TROPICAL_FISH_BUCKET, 5, 1, 4, 1),
                new C_3982444.C_5867065(Items.PUFFERFISH_BUCKET, 5, 1, 4, 1),
                new C_3982444.C_5867065(Items.PACKED_ICE, 3, 1, 6, 1),
                new C_3982444.C_5867065(Items.BLUE_ICE, 6, 1, 6, 1),
                new C_3982444.C_5867065(Items.GUNPOWDER, 1, 1, 8, 1),
                new C_3982444.C_5867065(Items.PODZOL, 3, 3, 6, 1)
            }
        )
    );

    private static Int2ObjectMap<C_3982444.C_6431897[]> m_5848657(ImmutableMap<Integer, C_3982444.C_6431897[]> immutableMap) {
        return new Int2ObjectOpenHashMap<>(immutableMap);
    }

    static class C_1707741 implements C_3982444.C_6431897 {
        private final ItemStack f_4338695;
        private final int f_8453041;
        private final int f_7129722;
        private final int f_1651023;
        private final int f_8286851;
        private final Item f_3536287;
        private final int f_9816749;
        private final float f_2489167;

        public C_1707741(Item item, int i, Item item2, int j, int k, int l, int m) {
            this.f_4338695 = new ItemStack(item2);
            this.f_7129722 = k;
            this.f_1651023 = l;
            this.f_8286851 = m;
            this.f_3536287 = item;
            this.f_9816749 = i;
            this.f_8453041 = j;
            this.f_2489167 = 0.05F;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.EMERALD, this.f_7129722);
            List<Potion> list = Registry.POTION
                .stream()
                .filter(potionx -> !potionx.getEffects().isEmpty() && BrewingRecipes.m_4118305(potionx))
                .collect(Collectors.toList());
            Potion potion = list.get(random.nextInt(list.size()));
            ItemStack itemStack2 = PotionUtils.setPotion(new ItemStack(this.f_4338695.getItem(), this.f_8453041), potion);
            return new TradeOffer(itemStack, new ItemStack(this.f_3536287, this.f_9816749), itemStack2, this.f_1651023, this.f_8286851, this.f_2489167);
        }
    }

    static class C_3082853 implements C_3982444.C_6431897 {
        final StatusEffect f_4078184;
        final int f_1289655;
        final int f_7646505;
        private final float f_2680901;

        public C_3082853(StatusEffect statusEffect, int i, int j) {
            this.f_4078184 = statusEffect;
            this.f_1289655 = i;
            this.f_7646505 = j;
            this.f_2680901 = 0.05F;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.SUSPICIOUS_STEW, 1);
            SuspiciousStewItem.addEffectToItem(itemStack, this.f_4078184, this.f_1289655);
            return new TradeOffer(new ItemStack(Items.EMERALD, 1), itemStack, 12, this.f_7646505, this.f_2680901);
        }
    }

    static class C_3631031 implements C_3982444.C_6431897 {
        private final Item f_1833772;
        private final int f_3380880;
        private final int f_4355004;
        private final int f_6239988;
        private final float f_7697597;

        public C_3631031(ItemLike itemLike, int i, int j, int k) {
            this.f_1833772 = itemLike.asItem();
            this.f_3380880 = i;
            this.f_4355004 = j;
            this.f_6239988 = k;
            this.f_7697597 = 0.05F;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(this.f_1833772, this.f_3380880);
            return new TradeOffer(itemStack, new ItemStack(Items.EMERALD), this.f_4355004, this.f_6239988, this.f_7697597);
        }
    }

    static class C_3715023 implements C_3982444.C_6431897 {
        private final int f_6940662;

        public C_3715023(int i) {
            this.f_6940662 = i;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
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

            return new TradeOffer(new ItemStack(Items.EMERALD, j), new ItemStack(Items.BOOK), itemStack, 12, this.f_6940662, 0.2F);
        }
    }

    static class C_5867065 implements C_3982444.C_6431897 {
        private final ItemStack f_3520078;
        private final int f_7400957;
        private final int f_6671793;
        private final int f_8612622;
        private final int f_5340374;
        private final float f_4230711;

        public C_5867065(Block block, int i, int j, int k, int l) {
            this(new ItemStack(block), i, j, k, l);
        }

        public C_5867065(Item item, int i, int j, int k) {
            this(new ItemStack(item), i, j, 12, k);
        }

        public C_5867065(Item item, int i, int j, int k, int l) {
            this(new ItemStack(item), i, j, k, l);
        }

        public C_5867065(ItemStack itemStack, int i, int j, int k, int l) {
            this(itemStack, i, j, k, l, 0.05F);
        }

        public C_5867065(ItemStack itemStack, int i, int j, int k, int l, float f) {
            this.f_3520078 = itemStack;
            this.f_7400957 = i;
            this.f_6671793 = j;
            this.f_8612622 = k;
            this.f_5340374 = l;
            this.f_4230711 = f;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            return new TradeOffer(
                new ItemStack(Items.EMERALD, this.f_7400957),
                new ItemStack(this.f_3520078.getItem(), this.f_6671793),
                this.f_8612622,
                this.f_5340374,
                this.f_4230711
            );
        }
    }

    public interface C_6431897 {
        @Nullable
        TradeOffer m_0112619(Entity entity, Random random);
    }

    static class C_6453942 implements C_3982444.C_6431897 {
        private final int f_9362622;
        private final String f_4401790;
        private final MapDecoration.Type f_7961921;
        private final int f_6308968;
        private final int f_6375259;

        public C_6453942(int i, String string, MapDecoration.Type type, int j, int k) {
            this.f_9362622 = i;
            this.f_4401790 = string;
            this.f_7961921 = type;
            this.f_6308968 = j;
            this.f_6375259 = k;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            World world = entity.world;
            BlockPos blockPos = world.findNearestStructure(this.f_4401790, new BlockPos(entity), 100, true);
            if (blockPos != null) {
                ItemStack itemStack = FilledMapItem.of(world, blockPos.getX(), blockPos.getZ(), (byte)2, true, true);
                FilledMapItem.updateExplorationMap(world, itemStack);
                SavedMapData.addDecoration(itemStack, blockPos, "+", this.f_7961921);
                itemStack.setHoverName(new TranslatableText("filled_map." + this.f_4401790.toLowerCase(Locale.ROOT)));
                return new TradeOffer(
                    new ItemStack(Items.EMERALD, this.f_9362622), new ItemStack(Items.COMPASS), itemStack, this.f_6308968, this.f_6375259, 0.2F
                );
            } else {
                return null;
            }
        }
    }

    static class C_6826938 implements C_3982444.C_6431897 {
        private final Item f_5938591;
        private final int f_9552651;
        private final int f_2051456;
        private final int f_1118093;

        public C_6826938(Item item, int i) {
            this(item, i, 12, 1);
        }

        public C_6826938(Item item, int i, int j, int k) {
            this.f_5938591 = item;
            this.f_9552651 = i;
            this.f_2051456 = j;
            this.f_1118093 = k;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.EMERALD, this.f_9552651);
            ItemStack itemStack2 = new ItemStack(this.f_5938591);
            if (this.f_5938591 instanceof C_4029353) {
                List<DyeItem> list = Lists.newArrayList();
                list.add(m_7917144(random));
                if (random.nextFloat() > 0.7F) {
                    list.add(m_7917144(random));
                }

                if (random.nextFloat() > 0.8F) {
                    list.add(m_7917144(random));
                }

                itemStack2 = DyeableArmorItem.m_0998902(itemStack2, list);
            }

            return new TradeOffer(itemStack, itemStack2, this.f_2051456, this.f_1118093, 0.2F);
        }

        private static DyeItem m_7917144(Random random) {
            return DyeItem.byColor(DyeColor.byId(random.nextInt(16)));
        }
    }

    static class C_7865544 implements C_3982444.C_6431897 {
        private final Map<C_7594746, Item> f_8615132;
        private final int f_6482059;
        private final int f_8254711;
        private final int f_4090633;

        public C_7865544(int i, int j, int k, Map<C_7594746, Item> map) {
            Registry.f_0855735.stream().filter(c_7594746 -> !map.containsKey(c_7594746)).findAny().ifPresent(c_7594746 -> {
                throw new IllegalStateException("Missing trade for villager type: " + Registry.f_0855735.getKey(c_7594746));
            });
            this.f_8615132 = map;
            this.f_6482059 = i;
            this.f_8254711 = j;
            this.f_4090633 = k;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            if (entity instanceof C_5665176) {
                ItemStack itemStack = new ItemStack(this.f_8615132.get(((C_5665176)entity).m_4252004().m_8333445()), this.f_6482059);
                return new TradeOffer(itemStack, new ItemStack(Items.EMERALD), this.f_8254711, this.f_4090633, 0.05F);
            } else {
                return null;
            }
        }
    }

    static class C_7878714 implements C_3982444.C_6431897 {
        private final ItemStack f_6221899;
        private final int f_3154687;
        private final int f_1330096;
        private final ItemStack f_3539076;
        private final int f_6311275;
        private final int f_6659756;
        private final int f_8572012;
        private final float f_0718200;

        public C_7878714(ItemLike itemLike, int i, Item item, int j, int k, int l) {
            this(itemLike, i, 1, item, j, k, l);
        }

        public C_7878714(ItemLike itemLike, int i, int j, Item item, int k, int l, int m) {
            this.f_6221899 = new ItemStack(itemLike);
            this.f_3154687 = i;
            this.f_1330096 = j;
            this.f_3539076 = new ItemStack(item);
            this.f_6311275 = k;
            this.f_6659756 = l;
            this.f_8572012 = m;
            this.f_0718200 = 0.05F;
        }

        @Nullable
        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            return new TradeOffer(
                new ItemStack(Items.EMERALD, this.f_1330096),
                new ItemStack(this.f_6221899.getItem(), this.f_3154687),
                new ItemStack(this.f_3539076.getItem(), this.f_6311275),
                this.f_6659756,
                this.f_8572012,
                this.f_0718200
            );
        }
    }

    static class C_8564427 implements C_3982444.C_6431897 {
        private final ItemStack f_1691395;
        private final int f_5031219;
        private final int f_2856281;
        private final int f_8872190;
        private final float f_6922930;

        public C_8564427(Item item, int i, int j, int k) {
            this(item, i, j, k, 0.05F);
        }

        public C_8564427(Item item, int i, int j, int k, float f) {
            this.f_1691395 = new ItemStack(item);
            this.f_5031219 = i;
            this.f_2856281 = j;
            this.f_8872190 = k;
            this.f_6922930 = f;
        }

        @Override
        public TradeOffer m_0112619(Entity entity, Random random) {
            int i = 5 + random.nextInt(15);
            ItemStack itemStack = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(this.f_1691395.getItem()), i, false);
            int j = Math.min(this.f_5031219 + i, 64);
            ItemStack itemStack2 = new ItemStack(Items.EMERALD, j);
            return new TradeOffer(itemStack2, itemStack, this.f_2856281, this.f_8872190, this.f_6922930);
        }
    }
}

