package net.minecraft.entity.living.effect;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.IntegerBuffer;

public class PotionHelper {
    public static final String NONE = null;
    public static final String SUGAR = "-0+1-2-3&4-4+13";
    public static final String GHAST_TEAR = "+0-1-2-3&4-4+13";
    public static final String SPIDER_EYE = "-0-1+2-3&4-4+13";
    public static final String FERMENTED_SPIDER_EYE = "-0+3-4+13";
    public static final String GLISTERING_MELON = "+0-1+2-3&4-4+13";
    public static final String BLAZE_POWDER = "+0-1-2+3&4-4+13";
    public static final String MAGMA_CREAM = "+0+1-2-3&4-4+13";
    public static final String REDSTONE = "-5+6-7";
    public static final String GLOWSTONE = "+5-6-7";
    public static final String GUNPOWDER = "+14&13-13";
    public static final String GOLDEN_CARROT = "-0+1+2-3+13&4-4";
    public static final String PUFFERFISH = "+0-1+2+3+13&4-4";
    public static final String JUMP_BOOST = "+0+1-2+3&4-4+13";
    private static final Map DURATION_RECIPES = Maps.newHashMap();
    private static final Map AMPLIFIER_RECIPES = Maps.newHashMap();
    private static final Map COLOR_CACHE = Maps.newHashMap();
    private static final String[] PREFIXES = new String[]{
        "potion.prefix.mundane",
        "potion.prefix.uninteresting",
        "potion.prefix.bland",
        "potion.prefix.clear",
        "potion.prefix.milky",
        "potion.prefix.diffuse",
        "potion.prefix.artless",
        "potion.prefix.thin",
        "potion.prefix.awkward",
        "potion.prefix.flat",
        "potion.prefix.bulky",
        "potion.prefix.bungling",
        "potion.prefix.buttered",
        "potion.prefix.smooth",
        "potion.prefix.suave",
        "potion.prefix.debonair",
        "potion.prefix.thick",
        "potion.prefix.elegant",
        "potion.prefix.fancy",
        "potion.prefix.charming",
        "potion.prefix.dashing",
        "potion.prefix.refined",
        "potion.prefix.cordial",
        "potion.prefix.sparkling",
        "potion.prefix.potent",
        "potion.prefix.foul",
        "potion.prefix.odorless",
        "potion.prefix.rank",
        "potion.prefix.harsh",
        "potion.prefix.acrid",
        "potion.prefix.gross",
        "potion.prefix.stinky"
    };

    public static boolean isFlagEnabled(int var0, int var1) {
        return (var0 & 1 << var1) != 0;
    }

    private static int getFlag(int var0, int var1) {
        return isFlagEnabled(var0, var1) ? 1 : 0;
    }

    private static int getFlagInverse(int var0, int var1) {
        return isFlagEnabled(var0, var1) ? 0 : 1;
    }

    public static int getPrefixIndex(int var0) {
        return buildPotionId(var0, 5, 4, 3, 2, 1);
    }

    public static int getColor(Collection var0) {
        int var1 = 3694022;
        if (var0 != null && !var0.isEmpty()) {
            float var2 = 0.0F;
            float var3 = 0.0F;
            float var4 = 0.0F;
            float var5 = 0.0F;

            for (StatusEffectInstance var7 : var0) {
                if (var7.hasParticles()) {
                    int var8 = StatusEffect.BY_ID[var7.getId()].getPotionColor();

                    for (int var9 = 0; var9 <= var7.getAmplifier(); var9++) {
                        var2 += (var8 >> 16 & 0xFF) / 255.0F;
                        var3 += (var8 >> 8 & 0xFF) / 255.0F;
                        var4 += (var8 >> 0 & 0xFF) / 255.0F;
                        var5++;
                    }
                }
            }

            if (var5 == 0.0F) {
                return 0;
            }

            var2 = var2 / var5 * 255.0F;
            var3 = var3 / var5 * 255.0F;
            var4 = var4 / var5 * 255.0F;
            return (int)var2 << 16 | (int)var3 << 8 | (int)var4;
        } else {
            return var1;
        }
    }

    public static boolean isAllAmbient(Collection var0) {
        for (StatusEffectInstance var2 : var0) {
            if (!var2.isAmbient()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public static int getColor(int var0, boolean var1) {
        Integer var2 = IntegerBuffer.get(var0);
        if (!var1) {
            if (COLOR_CACHE.containsKey(var2)) {
                return (Integer)COLOR_CACHE.get(var2);
            }

            int var3 = getColor(getStatusEffects(var2, false));
            COLOR_CACHE.put(var2, var3);
            return var3;
        } else {
            return getColor(getStatusEffects(var2, true));
        }
    }

    public static String getPrefix(int var0) {
        int var1 = getPrefixIndex(var0);
        return PREFIXES[var1];
    }

    private static int evaluateMetadata(boolean var0, boolean var1, boolean var2, int var3, int var4, int var5, int var6) {
        int var7 = 0;
        if (var0) {
            var7 = getFlagInverse(var6, var4);
        } else if (var3 != -1) {
            if (var3 == 0 && countSetFlags(var6) == var4) {
                var7 = 1;
            } else if (var3 == 1 && countSetFlags(var6) > var4) {
                var7 = 1;
            } else if (var3 == 2 && countSetFlags(var6) < var4) {
                var7 = 1;
            }
        } else {
            var7 = getFlag(var6, var4);
        }

        if (var1) {
            var7 *= var5;
        }

        if (var2) {
            var7 *= -1;
        }

        return var7;
    }

    private static int countSetFlags(int var0) {
        int var1;
        for (var1 = 0; var0 > 0; var1++) {
            var0 &= var0 - 1;
        }

        return var1;
    }

    private static int parseRecipe(String var0, int var1, int var2, int var3) {
        if (var1 < var0.length() && var2 >= 0 && var1 < var2) {
            int var4 = var0.indexOf(124, var1);
            if (var4 >= 0 && var4 < var2) {
                int var17 = parseRecipe(var0, var1, var4 - 1, var3);
                if (var17 > 0) {
                    return var17;
                }

                int var19 = parseRecipe(var0, var4 + 1, var2, var3);
                return var19 > 0 ? var19 : 0;
            } else {
                int var5 = var0.indexOf(38, var1);
                if (var5 >= 0 && var5 < var2) {
                    int var18 = parseRecipe(var0, var1, var5 - 1, var3);
                    if (var18 <= 0) {
                        return 0;
                    } else {
                        int var20 = parseRecipe(var0, var5 + 1, var2, var3);
                        if (var20 <= 0) {
                            return 0;
                        } else {
                            return var18 > var20 ? var18 : var20;
                        }
                    }
                } else {
                    boolean var6 = false;
                    boolean var7 = false;
                    boolean var8 = false;
                    boolean var9 = false;
                    boolean var10 = false;
                    byte var11 = -1;
                    int var12 = 0;
                    int var13 = 0;
                    int var14 = 0;

                    for (int var15 = var1; var15 < var2; var15++) {
                        char var16 = var0.charAt(var15);
                        if (var16 >= '0' && var16 <= '9') {
                            if (var6) {
                                var13 = var16 - '0';
                                var7 = true;
                            } else {
                                var12 *= 10;
                                var12 += var16 - '0';
                                var8 = true;
                            }
                        } else if (var16 == '*') {
                            var6 = true;
                        } else if (var16 == '!') {
                            if (var8) {
                                var14 += evaluateMetadata(var9, var7, var10, var11, var12, var13, var3);
                                var9 = false;
                                var10 = false;
                                var6 = false;
                                var7 = false;
                                var8 = false;
                                var13 = 0;
                                var12 = 0;
                                var11 = -1;
                            }

                            var9 = true;
                        } else if (var16 == '-') {
                            if (var8) {
                                var14 += evaluateMetadata(var9, var7, var10, var11, var12, var13, var3);
                                var9 = false;
                                var10 = false;
                                var6 = false;
                                var7 = false;
                                var8 = false;
                                var13 = 0;
                                var12 = 0;
                                var11 = -1;
                            }

                            var10 = true;
                        } else if (var16 != '=' && var16 != '<' && var16 != '>') {
                            if (var16 == '+' && var8) {
                                var14 += evaluateMetadata(var9, var7, var10, var11, var12, var13, var3);
                                var9 = false;
                                var10 = false;
                                var6 = false;
                                var7 = false;
                                var8 = false;
                                var13 = 0;
                                var12 = 0;
                                var11 = -1;
                            }
                        } else {
                            if (var8) {
                                var14 += evaluateMetadata(var9, var7, var10, var11, var12, var13, var3);
                                var9 = false;
                                var10 = false;
                                var6 = false;
                                var7 = false;
                                var8 = false;
                                var13 = 0;
                                var12 = 0;
                                var11 = -1;
                            }

                            if (var16 == '=') {
                                var11 = 0;
                            } else if (var16 == '<') {
                                var11 = 2;
                            } else if (var16 == '>') {
                                var11 = 1;
                            }
                        }
                    }

                    if (var8) {
                        var14 += evaluateMetadata(var9, var7, var10, var11, var12, var13, var3);
                    }

                    return var14;
                }
            }
        } else {
            return 0;
        }
    }

    public static List getStatusEffects(int var0, boolean var1) {
        ArrayList var2 = null;

        for (StatusEffect var6 : StatusEffect.BY_ID) {
            if (var6 != null && (!var6.isUsable() || var1)) {
                String var7 = (String)DURATION_RECIPES.get(var6.getId());
                if (var7 != null) {
                    int var8 = parseRecipe(var7, 0, var7.length(), var0);
                    if (var8 > 0) {
                        int var9 = 0;
                        String var10 = (String)AMPLIFIER_RECIPES.get(var6.getId());
                        if (var10 != null) {
                            var9 = parseRecipe(var10, 0, var10.length(), var0);
                            if (var9 < 0) {
                                var9 = 0;
                            }
                        }

                        if (var6.isInstant()) {
                            var8 = 1;
                        } else {
                            var8 = 1200 * (var8 * 3 + (var8 - 1) * 2);
                            var8 >>= var9;
                            var8 = (int)Math.round(var8 * var6.getDurationMultiplier());
                            if ((var0 & 16384) != 0) {
                                var8 = (int)Math.round(var8 * 0.75 + 0.5);
                            }
                        }

                        if (var2 == null) {
                            var2 = Lists.newArrayList();
                        }

                        StatusEffectInstance var11 = new StatusEffectInstance(var6.getId(), var8, var9);
                        if ((var0 & 16384) != 0) {
                            var11.setSplash(true);
                        }

                        var2.add(var11);
                    }
                }
            }
        }

        return var2;
    }

    private static int modifyMetadata(int var0, int var1, boolean var2, boolean var3, boolean var4) {
        if (var4) {
            if (!isFlagEnabled(var0, var1)) {
                return 0;
            }
        } else if (var2) {
            var0 &= ~(1 << var1);
        } else if (var3) {
            if ((var0 & 1 << var1) == 0) {
                var0 |= 1 << var1;
            } else {
                var0 &= ~(1 << var1);
            }
        } else {
            var0 |= 1 << var1;
        }

        return var0;
    }

    public static int applyIngredient(int var0, String var1) {
        byte var2 = 0;
        int var3 = var1.length();
        boolean var4 = false;
        boolean var5 = false;
        boolean var6 = false;
        boolean var7 = false;
        int var8 = 0;

        for (int var9 = var2; var9 < var3; var9++) {
            char var10 = var1.charAt(var9);
            if (var10 >= '0' && var10 <= '9') {
                var8 *= 10;
                var8 += var10 - '0';
                var4 = true;
            } else if (var10 == '!') {
                if (var4) {
                    var0 = modifyMetadata(var0, var8, var6, var5, var7);
                    var7 = false;
                    var5 = false;
                    var6 = false;
                    var4 = false;
                    var8 = 0;
                }

                var5 = true;
            } else if (var10 == '-') {
                if (var4) {
                    var0 = modifyMetadata(var0, var8, var6, var5, var7);
                    var7 = false;
                    var5 = false;
                    var6 = false;
                    var4 = false;
                    var8 = 0;
                }

                var6 = true;
            } else if (var10 == '+') {
                if (var4) {
                    var0 = modifyMetadata(var0, var8, var6, var5, var7);
                    var7 = false;
                    var5 = false;
                    var6 = false;
                    var4 = false;
                    var8 = 0;
                }
            } else if (var10 == '&') {
                if (var4) {
                    var0 = modifyMetadata(var0, var8, var6, var5, var7);
                    var7 = false;
                    var5 = false;
                    var6 = false;
                    var4 = false;
                    var8 = 0;
                }

                var7 = true;
            }
        }

        if (var4) {
            var0 = modifyMetadata(var0, var8, var6, var5, var7);
        }

        return var0 & 32767;
    }

    public static int buildPotionId(int var0, int var1, int var2, int var3, int var4, int var5) {
        return (isFlagEnabled(var0, var1) ? 16 : 0)
            | (isFlagEnabled(var0, var2) ? 8 : 0)
            | (isFlagEnabled(var0, var3) ? 4 : 0)
            | (isFlagEnabled(var0, var4) ? 2 : 0)
            | (isFlagEnabled(var0, var5) ? 1 : 0);
    }

    static {
        DURATION_RECIPES.put(StatusEffect.REGENERATION.getId(), "0 & !1 & !2 & !3 & 0+6");
        DURATION_RECIPES.put(StatusEffect.SPEED.getId(), "!0 & 1 & !2 & !3 & 1+6");
        DURATION_RECIPES.put(StatusEffect.FIRE_RESISTANCE.getId(), "0 & 1 & !2 & !3 & 0+6");
        DURATION_RECIPES.put(StatusEffect.INSTANT_HEALTH.getId(), "0 & !1 & 2 & !3");
        DURATION_RECIPES.put(StatusEffect.POISON.getId(), "!0 & !1 & 2 & !3 & 2+6");
        DURATION_RECIPES.put(StatusEffect.WEAKNESS.getId(), "!0 & !1 & !2 & 3 & 3+6");
        DURATION_RECIPES.put(StatusEffect.INSTANT_DAMAGE.getId(), "!0 & !1 & 2 & 3");
        DURATION_RECIPES.put(StatusEffect.SLOWNESS.getId(), "!0 & 1 & !2 & 3 & 3+6");
        DURATION_RECIPES.put(StatusEffect.STRENGTH.getId(), "0 & !1 & !2 & 3 & 3+6");
        DURATION_RECIPES.put(StatusEffect.NIGHTVISION.getId(), "!0 & 1 & 2 & !3 & 2+6");
        DURATION_RECIPES.put(StatusEffect.INVISIBILITY.getId(), "!0 & 1 & 2 & 3 & 2+6");
        DURATION_RECIPES.put(StatusEffect.WATER_BREATHING.getId(), "0 & !1 & 2 & 3 & 2+6");
        DURATION_RECIPES.put(StatusEffect.JUMP_BOOST.getId(), "0 & 1 & !2 & 3 & 3+6");
        AMPLIFIER_RECIPES.put(StatusEffect.SPEED.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.HASTE.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.STRENGTH.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.REGENERATION.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.INSTANT_DAMAGE.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.INSTANT_HEALTH.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.RESISTANCE.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.POISON.getId(), "5");
        AMPLIFIER_RECIPES.put(StatusEffect.JUMP_BOOST.getId(), "5");
    }
}

