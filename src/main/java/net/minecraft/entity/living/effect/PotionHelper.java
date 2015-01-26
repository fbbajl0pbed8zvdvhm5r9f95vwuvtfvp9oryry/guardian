package net.minecraft.entity.living.effect;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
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
    private static final Map<Integer, String> DURATION_RECIPES = Maps.newHashMap();
    private static final Map<Integer, String> AMPLIFIER_RECIPES = Maps.newHashMap();
    private static final Map<Integer, Integer> COLOR_CACHE = Maps.newHashMap();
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

    public static boolean isFlagEnabled(int i, int j) {
        return (i & 1 << j) != 0;
    }

    private static int getFlag(int i, int j) {
        return isFlagEnabled(i, j) ? 1 : 0;
    }

    private static int getFlagInverse(int i, int j) {
        return isFlagEnabled(i, j) ? 0 : 1;
    }

    public static int getPrefixIndex(int i) {
        return buildPotionId(i, 5, 4, 3, 2, 1);
    }

    public static int getColor(Collection<StatusEffectInstance> collection) {
        int i = 3694022;
        if (collection != null && !collection.isEmpty()) {
            float f = 0.0F;
            float g = 0.0F;
            float h = 0.0F;
            float j = 0.0F;

            for (StatusEffectInstance statusEffectInstance : collection) {
                if (statusEffectInstance.hasParticles()) {
                    int k = StatusEffect.BY_ID[statusEffectInstance.getId()].getPotionColor();

                    for (int l = 0; l <= statusEffectInstance.getAmplifier(); l++) {
                        f += (k >> 16 & 0xFF) / 255.0F;
                        g += (k >> 8 & 0xFF) / 255.0F;
                        h += (k >> 0 & 0xFF) / 255.0F;
                        j++;
                    }
                }
            }

            if (j == 0.0F) {
                return 0;
            }

            f = f / j * 255.0F;
            g = g / j * 255.0F;
            h = h / j * 255.0F;
            return (int)f << 16 | (int)g << 8 | (int)h;
        } else {
            return i;
        }
    }

    public static boolean isAllAmbient(Collection<StatusEffectInstance> collection) {
        for (StatusEffectInstance statusEffectInstance : collection) {
            if (!statusEffectInstance.isAmbient()) {
                return false;
            }
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    public static int getColor(int i, boolean bl) {
        Integer integer = IntegerBuffer.get(i);
        if (!bl) {
            if (COLOR_CACHE.containsKey(integer)) {
                return COLOR_CACHE.get(integer);
            }

            int j = getColor(getStatusEffects(integer, false));
            COLOR_CACHE.put(integer, j);
            return j;
        } else {
            return getColor(getStatusEffects(integer, true));
        }
    }

    public static String getPrefix(int i) {
        int j = getPrefixIndex(i);
        return PREFIXES[j];
    }

    private static int evaluateMetadata(boolean bl, boolean bl2, boolean bl3, int i, int j, int k, int l) {
        int m = 0;
        if (bl) {
            m = getFlagInverse(l, j);
        } else if (i != -1) {
            if (i == 0 && countSetFlags(l) == j) {
                m = 1;
            } else if (i == 1 && countSetFlags(l) > j) {
                m = 1;
            } else if (i == 2 && countSetFlags(l) < j) {
                m = 1;
            }
        } else {
            m = getFlag(l, j);
        }

        if (bl2) {
            m *= k;
        }

        if (bl3) {
            m *= -1;
        }

        return m;
    }

    private static int countSetFlags(int i) {
        int j;
        for (j = 0; i > 0; j++) {
            i &= i - 1;
        }

        return j;
    }

    private static int parseRecipe(String string, int i, int j, int k) {
        if (i < string.length() && j >= 0 && i < j) {
            int l = string.indexOf(124, i);
            if (l >= 0 && l < j) {
                int m = parseRecipe(string, i, l - 1, k);
                if (m > 0) {
                    return m;
                }

                int n = parseRecipe(string, l + 1, j, k);
                return n > 0 ? n : 0;
            } else {
                int o = string.indexOf(38, i);
                if (o >= 0 && o < j) {
                    int p = parseRecipe(string, i, o - 1, k);
                    if (p <= 0) {
                        return 0;
                    } else {
                        int q = parseRecipe(string, o + 1, j, k);
                        if (q <= 0) {
                            return 0;
                        } else {
                            return p > q ? p : q;
                        }
                    }
                } else {
                    boolean bl = false;
                    boolean bl2 = false;
                    boolean bl3 = false;
                    boolean bl4 = false;
                    boolean bl5 = false;
                    int r = -1;
                    int s = 0;
                    int t = 0;
                    int u = 0;

                    for (int v = i; v < j; v++) {
                        char c = string.charAt(v);
                        if (c >= '0' && c <= '9') {
                            if (bl) {
                                t = c - '0';
                                bl2 = true;
                            } else {
                                s *= 10;
                                s += c - '0';
                                bl3 = true;
                            }
                        } else if (c == '*') {
                            bl = true;
                        } else if (c == '!') {
                            if (bl3) {
                                u += evaluateMetadata(bl4, bl2, bl5, r, s, t, k);
                                bl4 = false;
                                bl5 = false;
                                bl = false;
                                bl2 = false;
                                bl3 = false;
                                t = 0;
                                s = 0;
                                r = -1;
                            }

                            bl4 = true;
                        } else if (c == '-') {
                            if (bl3) {
                                u += evaluateMetadata(bl4, bl2, bl5, r, s, t, k);
                                bl4 = false;
                                bl5 = false;
                                bl = false;
                                bl2 = false;
                                bl3 = false;
                                t = 0;
                                s = 0;
                                r = -1;
                            }

                            bl5 = true;
                        } else if (c != '=' && c != '<' && c != '>') {
                            if (c == '+' && bl3) {
                                u += evaluateMetadata(bl4, bl2, bl5, r, s, t, k);
                                bl4 = false;
                                bl5 = false;
                                bl = false;
                                bl2 = false;
                                bl3 = false;
                                t = 0;
                                s = 0;
                                r = -1;
                            }
                        } else {
                            if (bl3) {
                                u += evaluateMetadata(bl4, bl2, bl5, r, s, t, k);
                                bl4 = false;
                                bl5 = false;
                                bl = false;
                                bl2 = false;
                                bl3 = false;
                                t = 0;
                                s = 0;
                                r = -1;
                            }

                            if (c == '=') {
                                r = 0;
                            } else if (c == '<') {
                                r = 2;
                            } else if (c == '>') {
                                r = 1;
                            }
                        }
                    }

                    if (bl3) {
                        u += evaluateMetadata(bl4, bl2, bl5, r, s, t, k);
                    }

                    return u;
                }
            }
        } else {
            return 0;
        }
    }

    public static List<StatusEffectInstance> getStatusEffects(int i, boolean bl) {
        List<StatusEffectInstance> list = null;

        for (StatusEffect statusEffect : StatusEffect.BY_ID) {
            if (statusEffect != null && (!statusEffect.isUsable() || bl)) {
                String string = DURATION_RECIPES.get(statusEffect.getId());
                if (string != null) {
                    int l = parseRecipe(string, 0, string.length(), i);
                    if (l > 0) {
                        int m = 0;
                        String string2 = AMPLIFIER_RECIPES.get(statusEffect.getId());
                        if (string2 != null) {
                            m = parseRecipe(string2, 0, string2.length(), i);
                            if (m < 0) {
                                m = 0;
                            }
                        }

                        if (statusEffect.isInstant()) {
                            l = 1;
                        } else {
                            l = 1200 * (l * 3 + (l - 1) * 2);
                            l >>= m;
                            l = (int)Math.round(l * statusEffect.getDurationMultiplier());
                            if ((i & 16384) != 0) {
                                l = (int)Math.round(l * 0.75 + 0.5);
                            }
                        }

                        if (list == null) {
                            list = Lists.newArrayList();
                        }

                        StatusEffectInstance statusEffectInstance = new StatusEffectInstance(statusEffect.getId(), l, m);
                        if ((i & 16384) != 0) {
                            statusEffectInstance.setSplash(true);
                        }

                        list.add(statusEffectInstance);
                    }
                }
            }
        }

        return list;
    }

    private static int modifyMetadata(int i, int j, boolean bl, boolean bl2, boolean bl3) {
        if (bl3) {
            if (!isFlagEnabled(i, j)) {
                return 0;
            }
        } else if (bl) {
            i &= ~(1 << j);
        } else if (bl2) {
            if ((i & 1 << j) == 0) {
                i |= 1 << j;
            } else {
                i &= ~(1 << j);
            }
        } else {
            i |= 1 << j;
        }

        return i;
    }

    public static int applyIngredient(int i, String string) {
        int j = 0;
        int k = string.length();
        boolean bl = false;
        boolean bl2 = false;
        boolean bl3 = false;
        boolean bl4 = false;
        int l = 0;

        for (int m = j; m < k; m++) {
            char c = string.charAt(m);
            if (c >= '0' && c <= '9') {
                l *= 10;
                l += c - '0';
                bl = true;
            } else if (c == '!') {
                if (bl) {
                    i = modifyMetadata(i, l, bl3, bl2, bl4);
                    bl4 = false;
                    bl2 = false;
                    bl3 = false;
                    bl = false;
                    l = 0;
                }

                bl2 = true;
            } else if (c == '-') {
                if (bl) {
                    i = modifyMetadata(i, l, bl3, bl2, bl4);
                    bl4 = false;
                    bl2 = false;
                    bl3 = false;
                    bl = false;
                    l = 0;
                }

                bl3 = true;
            } else if (c == '+') {
                if (bl) {
                    i = modifyMetadata(i, l, bl3, bl2, bl4);
                    bl4 = false;
                    bl2 = false;
                    bl3 = false;
                    bl = false;
                    l = 0;
                }
            } else if (c == '&') {
                if (bl) {
                    i = modifyMetadata(i, l, bl3, bl2, bl4);
                    bl4 = false;
                    bl2 = false;
                    bl3 = false;
                    bl = false;
                    l = 0;
                }

                bl4 = true;
            }
        }

        if (bl) {
            i = modifyMetadata(i, l, bl3, bl2, bl4);
        }

        return i & 32767;
    }

    public static int buildPotionId(int i, int j, int k, int l, int m, int n) {
        return (isFlagEnabled(i, j) ? 16 : 0)
            | (isFlagEnabled(i, k) ? 8 : 0)
            | (isFlagEnabled(i, l) ? 4 : 0)
            | (isFlagEnabled(i, m) ? 2 : 0)
            | (isFlagEnabled(i, n) ? 1 : 0);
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

