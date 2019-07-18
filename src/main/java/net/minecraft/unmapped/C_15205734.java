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

public class C_15205734 {
    public static final Map<C_12106340, Int2ObjectMap<C_15205734.C_45502249[]>> f_63549160 = Utils.make(
        Maps.newHashMap(),
        hashMap -> {
            hashMap.put(
                C_12106340.FARMER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.WHEAT, 20, 16, 2),
                            new C_15205734.C_22287061(Items.POTATO, 26, 16, 2),
                            new C_15205734.C_22287061(Items.CARROT, 22, 16, 2),
                            new C_15205734.C_22287061(Items.BEETROOT, 15, 16, 2),
                            new C_15205734.C_12385629(Items.BREAD, 1, 6, 16, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Blocks.PUMPKIN, 6, 12, 10),
                            new C_15205734.C_12385629(Items.PUMPKIN_PIE, 1, 4, 5),
                            new C_15205734.C_12385629(Items.APPLE, 1, 4, 16, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(Items.COOKIE, 3, 18, 10), new C_15205734.C_22287061(Blocks.MELON_BLOCK, 4, 12, 20)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(Blocks.CAKE, 1, 1, 12, 15),
                            new C_15205734.C_87012579(StatusEffects.NIGHT_VISION, 100, 15),
                            new C_15205734.C_87012579(StatusEffects.JUMP_BOOST, 160, 15),
                            new C_15205734.C_87012579(StatusEffects.WEAKNESS, 140, 15),
                            new C_15205734.C_87012579(StatusEffects.BLINDNESS, 120, 15),
                            new C_15205734.C_87012579(StatusEffects.POISON, 280, 15),
                            new C_15205734.C_87012579(StatusEffects.SATURATION, 7, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(Items.GOLDEN_CARROT, 3, 3, 30), new C_15205734.C_12385629(Items.SPECKLED_MELON, 4, 3, 30)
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
                            new C_15205734.C_22287061(Items.STRING, 20, 16, 2),
                            new C_15205734.C_22287061(Items.COAL, 10, 16, 2),
                            new C_15205734.C_79456280(Items.COD, 6, Items.COOKED_COD, 6, 16, 1),
                            new C_15205734.C_12385629(Items.COD_BUCKET, 3, 1, 16, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.COD, 15, 16, 10),
                            new C_15205734.C_79456280(Items.SALMON, 6, Items.COOKED_SALMON, 6, 16, 5),
                            new C_15205734.C_12385629(Items.CAMPFIRE, 2, 1, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.SALMON, 13, 16, 20), new C_15205734.C_66386989(Items.FISHING_ROD, 3, 3, 10, 0.2F)
                        },
                        4,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.TROPICAL_FISH, 6, 12, 30)},
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.PUFFERFISH, 4, 12, 30),
                            new C_15205734.C_33002519(
                                1,
                                12,
                                30,
                                ImmutableMap.<C_21963375, Item>builder()
                                    .put(C_21963375.PLAINS, Items.OAK_BOAT)
                                    .put(C_21963375.TAIGA, Items.SPRUCE_BOAT)
                                    .put(C_21963375.SNOW, Items.SPRUCE_BOAT)
                                    .put(C_21963375.DESERT, Items.JUNGLE_BOAT)
                                    .put(C_21963375.JUNGLE, Items.JUNGLE_BOAT)
                                    .put(C_21963375.SAVANNA, Items.ACACIA_BOAT)
                                    .put(C_21963375.SWAMP, Items.DARK_OAK_BOAT)
                                    .build()
                            )
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.SHEPHERD,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Blocks.WHITE_WOOL, 18, 16, 2),
                            new C_15205734.C_22287061(Blocks.BROWN_WOOL, 18, 16, 2),
                            new C_15205734.C_22287061(Blocks.BLACK_WOOL, 18, 16, 2),
                            new C_15205734.C_22287061(Blocks.GRAY_WOOL, 18, 16, 2),
                            new C_15205734.C_12385629(Items.SHEARS, 2, 1, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.WHITE_DYE, 12, 16, 10),
                            new C_15205734.C_22287061(Items.GRAY_DYE, 12, 16, 10),
                            new C_15205734.C_22287061(Items.BLACK_DYE, 12, 16, 10),
                            new C_15205734.C_22287061(Items.LIGHT_BLUE_DYE, 12, 16, 10),
                            new C_15205734.C_22287061(Items.LIME_DYE, 12, 16, 10),
                            new C_15205734.C_12385629(Blocks.WHITE_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.ORANGE_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.MAGENTA_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIGHT_BLUE_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.YELLOW_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIME_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.PINK_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.GRAY_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIGHT_GRAY_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.CYAN_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.PURPLE_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.BLUE_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.BROWN_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.GREEN_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.RED_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.BLACK_WOOL, 1, 1, 16, 5),
                            new C_15205734.C_12385629(Blocks.WHITE_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.ORANGE_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.MAGENTA_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIGHT_BLUE_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.YELLOW_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIME_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.PINK_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.GRAY_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.LIGHT_GRAY_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.CYAN_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.PURPLE_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.BLUE_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.BROWN_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.GREEN_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.RED_CARPET, 1, 4, 16, 5),
                            new C_15205734.C_12385629(Blocks.BLACK_CARPET, 1, 4, 16, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.YELLOW_DYE, 12, 16, 20),
                            new C_15205734.C_22287061(Items.LIGHT_GRAY_DYE, 12, 16, 20),
                            new C_15205734.C_22287061(Items.ORANGE_DYE, 12, 16, 20),
                            new C_15205734.C_22287061(Items.RED_DYE, 12, 16, 20),
                            new C_15205734.C_22287061(Items.PINK_DYE, 12, 16, 20),
                            new C_15205734.C_12385629(Blocks.WHITE_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.YELLOW_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.RED_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.BLACK_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.BLUE_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.BROWN_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.CYAN_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.GRAY_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.GREEN_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.LIGHT_BLUE_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.LIGHT_GRAY_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.LIME_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.MAGENTA_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.ORANGE_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.PINK_BED, 3, 1, 12, 10),
                            new C_15205734.C_12385629(Blocks.PURPLE_BED, 3, 1, 12, 10)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.BROWN_DYE, 12, 16, 30),
                            new C_15205734.C_22287061(Items.PURPLE_DYE, 12, 16, 30),
                            new C_15205734.C_22287061(Items.BLUE_DYE, 12, 16, 30),
                            new C_15205734.C_22287061(Items.GREEN_DYE, 12, 16, 30),
                            new C_15205734.C_22287061(Items.MAGENTA_DYE, 12, 16, 30),
                            new C_15205734.C_22287061(Items.CYAN_DYE, 12, 16, 30),
                            new C_15205734.C_12385629(Items.WHITE_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.BLUE_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.LIGHT_BLUE_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.RED_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.PINK_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.GREEN_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.LIME_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.GRAY_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.BLACK_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.PURPLE_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.MAGENTA_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.CYAN_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.BROWN_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.YELLOW_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.ORANGE_BANNER, 3, 1, 12, 15),
                            new C_15205734.C_12385629(Items.LIGHT_GRAY_BANNER, 3, 1, 12, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{new C_15205734.C_12385629(Items.PAINTING, 2, 3, 30)}
                    )
                )
            );
            hashMap.put(
                C_12106340.FLETCHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.STICK, 32, 16, 2),
                            new C_15205734.C_12385629(Items.ARROW, 1, 16, 1),
                            new C_15205734.C_79456280(Blocks.GRAVEL, 10, Items.FLINT, 10, 12, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.FLINT, 26, 12, 10), new C_15205734.C_12385629(Items.BOW, 2, 1, 5)},
                        3,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.STRING, 14, 16, 20), new C_15205734.C_12385629(Items.CROSSBOW, 3, 1, 10)},
                        4,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.FEATHER, 24, 16, 30), new C_15205734.C_66386989(Items.BOW, 2, 3, 15)},
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.TRIPWIRE_HOOK, 8, 12, 30),
                            new C_15205734.C_66386989(Items.CROSSBOW, 3, 3, 15),
                            new C_15205734.C_92314336(Items.ARROW, 5, Items.TIPPED_ARROW, 5, 2, 12, 30)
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
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_22287061(Items.PAPER, 24, 16, 2),
                                new C_15205734.C_24151414(1),
                                new C_15205734.C_12385629(Blocks.BOOKSHELF, 6, 3, 12, 1)
                            }
                        )
                        .put(
                            2,
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_22287061(Items.BOOK, 4, 12, 10),
                                new C_15205734.C_24151414(5),
                                new C_15205734.C_12385629(Items.LANTERN, 1, 1, 5)
                            }
                        )
                        .put(
                            3,
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_22287061(Items.INK_SAC, 5, 12, 20),
                                new C_15205734.C_24151414(10),
                                new C_15205734.C_12385629(Items.GLASS, 1, 4, 10)
                            }
                        )
                        .put(
                            4,
                            new C_15205734.C_45502249[]{
                                new C_15205734.C_22287061(Items.WRITABLE_BOOK, 2, 12, 30),
                                new C_15205734.C_24151414(15),
                                new C_15205734.C_12385629(Items.CLOCK, 5, 1, 15),
                                new C_15205734.C_12385629(Items.COMPASS, 4, 1, 15)
                            }
                        )
                        .put(5, new C_15205734.C_45502249[]{new C_15205734.C_12385629(Items.NAME_TAG, 20, 1, 30)})
                        .build()
                )
            );
            hashMap.put(
                C_12106340.CARTOGRAPHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.PAPER, 24, 16, 2), new C_15205734.C_12385629(Items.EMPTY_MAP, 7, 1, 1)},
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.GLASS_PANE, 11, 16, 10),
                            new C_15205734.C_60105851(13, "Monument", MapDecoration.Type.MONUMENT, 12, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.COMPASS, 1, 12, 20), new C_15205734.C_60105851(14, "Mansion", MapDecoration.Type.MANSION, 12, 10)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(Items.ITEM_FRAME, 7, 1, 15),
                            new C_15205734.C_12385629(Items.WHITE_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.BLUE_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.LIGHT_BLUE_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.RED_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.PINK_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.GREEN_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.LIME_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.GRAY_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.BLACK_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.PURPLE_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.MAGENTA_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.CYAN_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.BROWN_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.YELLOW_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.ORANGE_BANNER, 3, 1, 15),
                            new C_15205734.C_12385629(Items.LIGHT_GRAY_BANNER, 3, 1, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{new C_15205734.C_12385629(Items.GLOBE_BANNER_PATTERN, 8, 1, 30)}
                    )
                )
            );
            hashMap.put(
                C_12106340.CLERIC,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.ROTTEN_FLESH, 32, 16, 2), new C_15205734.C_12385629(Items.REDSTONE, 1, 2, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.GOLD_INGOT, 3, 12, 10), new C_15205734.C_12385629(Items.LAPIS_LAZULI, 1, 1, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.RABBIT_FOOT, 2, 12, 20), new C_15205734.C_12385629(Blocks.GLOWSTONE, 4, 1, 12, 10)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.SCUTE, 4, 12, 30),
                            new C_15205734.C_22287061(Items.GLASS_BOTTLE, 9, 12, 30),
                            new C_15205734.C_12385629(Items.ENDER_PEARL, 5, 1, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.NETHER_WART, 22, 12, 30), new C_15205734.C_12385629(Items.EXPERIENCE_BOTTLE, 3, 1, 30)
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.ARMORER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.COAL, 15, 16, 2),
                            new C_15205734.C_12385629(new ItemStack(Items.IRON_LEGGINGS), 7, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.IRON_BOOTS), 4, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.IRON_HELMET), 5, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.IRON_CHESTPLATE), 9, 1, 12, 1, 0.2F)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.IRON_INGOT, 4, 12, 10),
                            new C_15205734.C_12385629(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.CHAINMAIL_BOOTS), 1, 1, 12, 5, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.CHAINMAIL_LEGGINGS), 3, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.LAVA_BUCKET, 1, 12, 20),
                            new C_15205734.C_22287061(Items.DIAMOND, 1, 12, 20),
                            new C_15205734.C_12385629(new ItemStack(Items.CHAINMAIL_HELMET), 1, 1, 12, 10, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.CHAINMAIL_CHESTPLATE), 4, 1, 12, 10, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.SHIELD), 5, 1, 12, 10, 0.2F)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_66386989(Items.DIAMOND_LEGGINGS, 14, 3, 15, 0.2F), new C_15205734.C_66386989(Items.DIAMOND_BOOTS, 8, 3, 15, 0.2F)
                        },
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_66386989(Items.DIAMOND_HELMET, 8, 3, 30, 0.2F),
                            new C_15205734.C_66386989(Items.DIAMOND_CHESTPLATE, 16, 3, 30, 0.2F)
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
                            new C_15205734.C_22287061(Items.COAL, 15, 16, 2),
                            new C_15205734.C_12385629(new ItemStack(Items.IRON_AXE), 3, 1, 12, 1, 0.2F),
                            new C_15205734.C_66386989(Items.IRON_SWORD, 2, 3, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.IRON_INGOT, 4, 12, 10), new C_15205734.C_12385629(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.FLINT, 24, 12, 20)},
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.DIAMOND, 1, 12, 30), new C_15205734.C_66386989(Items.DIAMOND_AXE, 12, 3, 15, 0.2F)
                        },
                        5,
                        new C_15205734.C_45502249[]{new C_15205734.C_66386989(Items.DIAMOND_SWORD, 8, 3, 30, 0.2F)}
                    )
                )
            );
            hashMap.put(
                C_12106340.TOOLSMITH,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.COAL, 15, 16, 2),
                            new C_15205734.C_12385629(new ItemStack(Items.STONE_AXE), 1, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.STONE_SHOVEL), 1, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.STONE_PICKAXE), 1, 1, 12, 1, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.STONE_HOE), 1, 1, 12, 1, 0.2F)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.IRON_INGOT, 4, 12, 10), new C_15205734.C_12385629(new ItemStack(Items.BELL), 36, 1, 12, 5, 0.2F)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.FLINT, 30, 12, 20),
                            new C_15205734.C_66386989(Items.IRON_AXE, 1, 3, 10, 0.2F),
                            new C_15205734.C_66386989(Items.IRON_SHOVEL, 2, 3, 10, 0.2F),
                            new C_15205734.C_66386989(Items.IRON_PICKAXE, 3, 3, 10, 0.2F),
                            new C_15205734.C_12385629(new ItemStack(Items.DIAMOND_HOE), 4, 1, 3, 10, 0.2F)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.DIAMOND, 1, 12, 30),
                            new C_15205734.C_66386989(Items.DIAMOND_AXE, 12, 3, 15, 0.2F),
                            new C_15205734.C_66386989(Items.DIAMOND_SHOVEL, 5, 3, 15, 0.2F)
                        },
                        5,
                        new C_15205734.C_45502249[]{new C_15205734.C_66386989(Items.DIAMOND_PICKAXE, 13, 3, 30, 0.2F)}
                    )
                )
            );
            hashMap.put(
                C_12106340.BUTCHER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.CHICKEN, 14, 16, 2),
                            new C_15205734.C_22287061(Items.PORKCHOP, 7, 16, 2),
                            new C_15205734.C_22287061(Items.RABBIT, 4, 16, 2),
                            new C_15205734.C_12385629(Items.RABBIT_STEW, 1, 1, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.COAL, 15, 16, 2),
                            new C_15205734.C_12385629(Items.COOKED_PORKCHOP, 1, 5, 16, 5),
                            new C_15205734.C_12385629(Items.COOKED_CHICKEN, 1, 8, 16, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.MUTTON, 7, 16, 20), new C_15205734.C_22287061(Items.BEEF, 10, 16, 20)},
                        4,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.DRIED_KELP_BLOCK, 10, 12, 30)},
                        5,
                        new C_15205734.C_45502249[]{new C_15205734.C_22287061(Items.SWEET_BERRIES, 10, 12, 30)}
                    )
                )
            );
            hashMap.put(
                C_12106340.LEATHERWORKER,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.LEATHER, 6, 16, 2),
                            new C_15205734.C_42906967(Items.LEATHER_LEGGINGS, 3),
                            new C_15205734.C_42906967(Items.LEATHER_CHESTPLATE, 7)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.FLINT, 26, 12, 10),
                            new C_15205734.C_42906967(Items.LEATHER_HELMET, 5, 12, 5),
                            new C_15205734.C_42906967(Items.LEATHER_BOOTS, 4, 12, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.RABBIT_HIDE, 9, 12, 20), new C_15205734.C_42906967(Items.LEATHER_CHESTPLATE, 7)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.SCUTE, 4, 12, 30), new C_15205734.C_42906967(Items.LEATHER_HORSE_ARMOR, 6, 12, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(new ItemStack(Items.SADDLE), 6, 1, 12, 30, 0.2F),
                            new C_15205734.C_42906967(Items.LEATHER_HELMET, 5, 12, 30)
                        }
                    )
                )
            );
            hashMap.put(
                C_12106340.MASON,
                m_31365790(
                    ImmutableMap.of(
                        1,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.CLAY_BALL, 10, 16, 2), new C_15205734.C_12385629(Items.BRICK, 1, 10, 16, 1)
                        },
                        2,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Blocks.STONE, 20, 16, 10), new C_15205734.C_12385629(Blocks.CHISELED_STONE_BRICKS, 1, 4, 16, 5)
                        },
                        3,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Blocks.GRANITE, 16, 16, 20),
                            new C_15205734.C_22287061(Blocks.ANDESITE, 16, 16, 20),
                            new C_15205734.C_22287061(Blocks.DIORITE, 16, 16, 20),
                            new C_15205734.C_12385629(Blocks.POLISHED_ANDESITE, 1, 4, 16, 10),
                            new C_15205734.C_12385629(Blocks.POLISHED_DIORITE, 1, 4, 16, 10),
                            new C_15205734.C_12385629(Blocks.POLISHED_GRANITE, 1, 4, 16, 10)
                        },
                        4,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_22287061(Items.QUARTZ, 12, 12, 30),
                            new C_15205734.C_12385629(Blocks.ORANGE_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.WHITE_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BLUE_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.LIGHT_BLUE_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.GRAY_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.LIGHT_GRAY_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BLACK_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.RED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.PINK_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.MAGENTA_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.LIME_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.GREEN_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.CYAN_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.PURPLE_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.YELLOW_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BROWN_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.ORANGE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.WHITE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.LIGHT_BLUE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.GRAY_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.SILVER_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BLACK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.RED_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.PINK_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.MAGENTA_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.LIME_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.GREEN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.CYAN_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.PURPLE_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.YELLOW_GLAZED_TERRACOTTA, 1, 1, 12, 15),
                            new C_15205734.C_12385629(Blocks.BROWN_GLAZED_TERRACOTTA, 1, 1, 12, 15)
                        },
                        5,
                        new C_15205734.C_45502249[]{
                            new C_15205734.C_12385629(Blocks.QUARTZ_PILLAR, 1, 1, 12, 30), new C_15205734.C_12385629(Blocks.QUARTZ_BLOCK, 1, 1, 12, 30)
                        }
                    )
                )
            );
        }
    );
    public static final Int2ObjectMap<C_15205734.C_45502249[]> f_19059951 = m_31365790(
        ImmutableMap.of(
            1,
            new C_15205734.C_45502249[]{
                new C_15205734.C_12385629(Items.SEA_PICKLE, 2, 1, 5, 1),
                new C_15205734.C_12385629(Items.SLIME_BALL, 4, 1, 5, 1),
                new C_15205734.C_12385629(Items.GLOWSTONE, 2, 1, 5, 1),
                new C_15205734.C_12385629(Items.NAUTILUS_SHELL, 5, 1, 5, 1),
                new C_15205734.C_12385629(Items.FERN, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.SUGAR_CANE, 1, 1, 8, 1),
                new C_15205734.C_12385629(Items.PUMPKIN, 1, 1, 4, 1),
                new C_15205734.C_12385629(Items.KELP, 3, 1, 12, 1),
                new C_15205734.C_12385629(Items.CACTUS, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.DANDELION, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.POPPY, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.BLUE_ORCHID, 1, 1, 8, 1),
                new C_15205734.C_12385629(Items.ALLIUM, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.AZURE_BLUET, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.RED_TULIP, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.ORANGE_TULIP, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.WHITE_TULIP, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.PINK_TULIP, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.OXEYE_DAISY, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.CORNFLOWER, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.LILY_OF_THE_VALLEY, 1, 1, 7, 1),
                new C_15205734.C_12385629(Items.WHEAT_SEEDS, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.BEETROOT_SEEDS, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.PUMPKIN_SEEDS, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.MELON_SEEDS, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.ACACIA_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.BIRCH_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.DARK_OAK_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.JUNGLE_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.OAK_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.SPRUCE_SAPLING, 5, 1, 8, 1),
                new C_15205734.C_12385629(Items.RED_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.WHITE_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.BLUE_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.PINK_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.BLACK_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.GREEN_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.LIGHT_GRAY_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.MAGENTA_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.YELLOW_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.GRAY_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.PURPLE_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.LIGHT_BLUE_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.LIME_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.ORANGE_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.BROWN_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.CYAN_DYE, 1, 3, 12, 1),
                new C_15205734.C_12385629(Items.BRAIN_CORAL_BLOCK, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.BUBBLE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.FIRE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.HORN_CORAL_BLOCK, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.TUBE_CORAL_BLOCK, 3, 1, 8, 1),
                new C_15205734.C_12385629(Items.VINE, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.BROWN_MUSHROOM, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.RED_MUSHROOM, 1, 1, 12, 1),
                new C_15205734.C_12385629(Items.LILY_PAD, 1, 2, 5, 1),
                new C_15205734.C_12385629(Items.SAND, 1, 8, 8, 1),
                new C_15205734.C_12385629(Items.RED_SAND, 1, 4, 6, 1)
            },
            2,
            new C_15205734.C_45502249[]{
                new C_15205734.C_12385629(Items.TROPICAL_FISH_BUCKET, 5, 1, 4, 1),
                new C_15205734.C_12385629(Items.PUFFERFISH_BUCKET, 5, 1, 4, 1),
                new C_15205734.C_12385629(Items.PACKED_ICE, 3, 1, 6, 1),
                new C_15205734.C_12385629(Items.BLUE_ICE, 6, 1, 6, 1),
                new C_15205734.C_12385629(Items.GUNPOWDER, 1, 1, 8, 1),
                new C_15205734.C_12385629(Items.PODZOL, 3, 3, 6, 1)
            }
        )
    );

    private static Int2ObjectMap<C_15205734.C_45502249[]> m_31365790(ImmutableMap<Integer, C_15205734.C_45502249[]> immutableMap) {
        return new Int2ObjectOpenHashMap<>(immutableMap);
    }

    static class C_12385629 implements C_15205734.C_45502249 {
        private final ItemStack f_49270907;
        private final int f_63501288;
        private final int f_09768598;
        private final int f_04292639;
        private final int f_13883651;
        private final float f_81404900;

        public C_12385629(Block block, int i, int j, int k, int l) {
            this(new ItemStack(block), i, j, k, l);
        }

        public C_12385629(Item item, int i, int j, int k) {
            this(new ItemStack(item), i, j, 12, k);
        }

        public C_12385629(Item item, int i, int j, int k, int l) {
            this(new ItemStack(item), i, j, k, l);
        }

        public C_12385629(ItemStack itemStack, int i, int j, int k, int l) {
            this(itemStack, i, j, k, l, 0.05F);
        }

        public C_12385629(ItemStack itemStack, int i, int j, int k, int l, float f) {
            this.f_49270907 = itemStack;
            this.f_63501288 = i;
            this.f_09768598 = j;
            this.f_04292639 = k;
            this.f_13883651 = l;
            this.f_81404900 = f;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            return new TradeOffer(
                new ItemStack(Items.EMERALD, this.f_63501288),
                new ItemStack(this.f_49270907.getItem(), this.f_09768598),
                this.f_04292639,
                this.f_13883651,
                this.f_81404900
            );
        }
    }

    static class C_22287061 implements C_15205734.C_45502249 {
        private final Item f_00294493;
        private final int f_83154917;
        private final int f_96334683;
        private final int f_84761020;
        private final float f_23335095;

        public C_22287061(ItemLike itemLike, int i, int j, int k) {
            this.f_00294493 = itemLike.asItem();
            this.f_83154917 = i;
            this.f_96334683 = j;
            this.f_84761020 = k;
            this.f_23335095 = 0.05F;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(this.f_00294493, this.f_83154917);
            return new TradeOffer(itemStack, new ItemStack(Items.EMERALD), this.f_96334683, this.f_84761020, this.f_23335095);
        }
    }

    static class C_24151414 implements C_15205734.C_45502249 {
        private final int f_15613339;

        public C_24151414(int i) {
            this.f_15613339 = i;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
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

            return new TradeOffer(new ItemStack(Items.EMERALD, j), new ItemStack(Items.BOOK), itemStack, 12, this.f_15613339, 0.2F);
        }
    }

    static class C_33002519 implements C_15205734.C_45502249 {
        private final Map<C_21963375, Item> f_89440618;
        private final int f_60752981;
        private final int f_77150019;
        private final int f_26941295;

        public C_33002519(int i, int j, int k, Map<C_21963375, Item> map) {
            Registry.VILLAGER_TYPE.stream().filter(c_21963375 -> !map.containsKey(c_21963375)).findAny().ifPresent(c_21963375 -> {
                throw new IllegalStateException("Missing trade for villager type: " + Registry.VILLAGER_TYPE.getKey(c_21963375));
            });
            this.f_89440618 = map;
            this.f_60752981 = i;
            this.f_77150019 = j;
            this.f_26941295 = k;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            if (entity instanceof C_79834421) {
                ItemStack itemStack = new ItemStack(this.f_89440618.get(((C_79834421)entity).m_18826860().m_46248067()), this.f_60752981);
                return new TradeOffer(itemStack, new ItemStack(Items.EMERALD), this.f_77150019, this.f_26941295, 0.05F);
            } else {
                return null;
            }
        }
    }

    static class C_42906967 implements C_15205734.C_45502249 {
        private final Item f_30462504;
        private final int f_12836895;
        private final int f_83356822;
        private final int f_47677832;

        public C_42906967(Item item, int i) {
            this(item, i, 12, 1);
        }

        public C_42906967(Item item, int i, int j, int k) {
            this.f_30462504 = item;
            this.f_12836895 = i;
            this.f_83356822 = j;
            this.f_47677832 = k;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.EMERALD, this.f_12836895);
            ItemStack itemStack2 = new ItemStack(this.f_30462504);
            if (this.f_30462504 instanceof C_31649886) {
                List<DyeItem> list = Lists.newArrayList();
                list.add(m_78456239(random));
                if (random.nextFloat() > 0.7F) {
                    list.add(m_78456239(random));
                }

                if (random.nextFloat() > 0.8F) {
                    list.add(m_78456239(random));
                }

                itemStack2 = DyeableArmorItem.m_12247440(itemStack2, list);
            }

            return new TradeOffer(itemStack, itemStack2, this.f_83356822, this.f_47677832, 0.2F);
        }

        private static DyeItem m_78456239(Random random) {
            return DyeItem.byColor(DyeColor.byId(random.nextInt(16)));
        }
    }

    public interface C_45502249 {
        @Nullable
        TradeOffer m_90671168(Entity entity, Random random);
    }

    static class C_60105851 implements C_15205734.C_45502249 {
        private final int f_95861988;
        private final String f_59701549;
        private final MapDecoration.Type f_02812960;
        private final int f_24402681;
        private final int f_91698310;

        public C_60105851(int i, String string, MapDecoration.Type type, int j, int k) {
            this.f_95861988 = i;
            this.f_59701549 = string;
            this.f_02812960 = type;
            this.f_24402681 = j;
            this.f_91698310 = k;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            World world = entity.world;
            BlockPos blockPos = world.findNearestStructure(this.f_59701549, new BlockPos(entity), 100, true);
            if (blockPos != null) {
                ItemStack itemStack = FilledMapItem.of(world, blockPos.getX(), blockPos.getZ(), (byte)2, true, true);
                FilledMapItem.updateExplorationMap(world, itemStack);
                SavedMapData.addDecoration(itemStack, blockPos, "+", this.f_02812960);
                itemStack.setHoverName(new TranslatableText("filled_map." + this.f_59701549.toLowerCase(Locale.ROOT)));
                return new TradeOffer(
                    new ItemStack(Items.EMERALD, this.f_95861988), new ItemStack(Items.COMPASS), itemStack, this.f_24402681, this.f_91698310, 0.2F
                );
            } else {
                return null;
            }
        }
    }

    static class C_66386989 implements C_15205734.C_45502249 {
        private final ItemStack f_76997182;
        private final int f_95117610;
        private final int f_36017290;
        private final int f_74041915;
        private final float f_21024324;

        public C_66386989(Item item, int i, int j, int k) {
            this(item, i, j, k, 0.05F);
        }

        public C_66386989(Item item, int i, int j, int k, float f) {
            this.f_76997182 = new ItemStack(item);
            this.f_95117610 = i;
            this.f_36017290 = j;
            this.f_74041915 = k;
            this.f_21024324 = f;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            int i = 5 + random.nextInt(15);
            ItemStack itemStack = EnchantmentHelper.addRandomEnchantment(random, new ItemStack(this.f_76997182.getItem()), i, false);
            int j = Math.min(this.f_95117610 + i, 64);
            ItemStack itemStack2 = new ItemStack(Items.EMERALD, j);
            return new TradeOffer(itemStack2, itemStack, this.f_36017290, this.f_74041915, this.f_21024324);
        }
    }

    static class C_79456280 implements C_15205734.C_45502249 {
        private final ItemStack f_20481414;
        private final int f_09343577;
        private final int f_61400546;
        private final ItemStack f_63463522;
        private final int f_06755964;
        private final int f_55128661;
        private final int f_36993186;
        private final float f_86048900;

        public C_79456280(ItemLike itemLike, int i, Item item, int j, int k, int l) {
            this(itemLike, i, 1, item, j, k, l);
        }

        public C_79456280(ItemLike itemLike, int i, int j, Item item, int k, int l, int m) {
            this.f_20481414 = new ItemStack(itemLike);
            this.f_09343577 = i;
            this.f_61400546 = j;
            this.f_63463522 = new ItemStack(item);
            this.f_06755964 = k;
            this.f_55128661 = l;
            this.f_36993186 = m;
            this.f_86048900 = 0.05F;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            return new TradeOffer(
                new ItemStack(Items.EMERALD, this.f_61400546),
                new ItemStack(this.f_20481414.getItem(), this.f_09343577),
                new ItemStack(this.f_63463522.getItem(), this.f_06755964),
                this.f_55128661,
                this.f_36993186,
                this.f_86048900
            );
        }
    }

    static class C_87012579 implements C_15205734.C_45502249 {
        final StatusEffect f_23045447;
        final int f_98842407;
        final int f_60843315;
        private final float f_55807696;

        public C_87012579(StatusEffect statusEffect, int i, int j) {
            this.f_23045447 = statusEffect;
            this.f_98842407 = i;
            this.f_60843315 = j;
            this.f_55807696 = 0.05F;
        }

        @Nullable
        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.SUSPICIOUS_STEW, 1);
            SuspiciousStewItem.addEffectToItem(itemStack, this.f_23045447, this.f_98842407);
            return new TradeOffer(new ItemStack(Items.EMERALD, 1), itemStack, 12, this.f_60843315, this.f_55807696);
        }
    }

    static class C_92314336 implements C_15205734.C_45502249 {
        private final ItemStack f_57501658;
        private final int f_03043557;
        private final int f_30099724;
        private final int f_67551076;
        private final int f_08640919;
        private final Item f_57770360;
        private final int f_65063456;
        private final float f_34593832;

        public C_92314336(Item item, int i, Item item2, int j, int k, int l, int m) {
            this.f_57501658 = new ItemStack(item2);
            this.f_30099724 = k;
            this.f_67551076 = l;
            this.f_08640919 = m;
            this.f_57770360 = item;
            this.f_65063456 = i;
            this.f_03043557 = j;
            this.f_34593832 = 0.05F;
        }

        @Override
        public TradeOffer m_90671168(Entity entity, Random random) {
            ItemStack itemStack = new ItemStack(Items.EMERALD, this.f_30099724);
            List<Potion> list = Registry.POTION
                .stream()
                .filter(potionx -> !potionx.getEffects().isEmpty() && BrewingRecipes.m_60649517(potionx))
                .collect(Collectors.toList());
            Potion potion = list.get(random.nextInt(list.size()));
            ItemStack itemStack2 = PotionUtils.setPotion(new ItemStack(this.f_57501658.getItem(), this.f_03043557), potion);
            return new TradeOffer(itemStack, new ItemStack(this.f_57770360, this.f_65063456), itemStack2, this.f_67551076, this.f_08640919, this.f_34593832);
        }
    }
}

