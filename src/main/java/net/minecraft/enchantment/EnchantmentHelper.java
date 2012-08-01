package net.minecraft.enchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.collection.Weighting;

public class EnchantmentHelper {
    private static final Random RANDOM = new Random();
    private static final class_1133 field_4490 = new class_1133(null);
    private static final class_1132 field_4491 = new class_1132(null);

    public static int getLevel(int var0, ItemStack var1) {
        if (var1 == null) {
            return 0;
        }

        NbtList var2 = var1.getEnchantments();
        if (var2 == null) {
            return 0;
        }

        for (int var3 = 0; var3 < var2.size(); var3++) {
            short var4 = ((NbtCompound)var2.getItem(var3)).getShort("id");
            short var5 = ((NbtCompound)var2.getItem(var3)).getShort("lvl");
            if (var4 == var0) {
                return var5;
            }
        }

        return 0;
    }

    private static int getLevel(int var0, ItemStack[] var1) {
        int var2 = 0;

        for (ItemStack var6 : var1) {
            int var7 = getLevel(var0, var6);
            if (var7 > var2) {
                var2 = var7;
            }
        }

        return var2;
    }

    private static void method_3526(class_1131 var0, ItemStack var1) {
        if (var1 != null) {
            NbtList var2 = var1.getEnchantments();
            if (var2 != null) {
                for (int var3 = 0; var3 < var2.size(); var3++) {
                    short var4 = ((NbtCompound)var2.getItem(var3)).getShort("id");
                    short var5 = ((NbtCompound)var2.getItem(var3)).getShort("lvl");
                    if (Enchantment.ALL_ENCHANTMENTS[var4] != null) {
                        var0.method_3538(Enchantment.ALL_ENCHANTMENTS[var4], var5);
                    }
                }
            }
        }
    }

    private static void method_3527(class_1131 var0, ItemStack[] var1) {
        for (ItemStack var5 : var1) {
            method_3526(var0, var5);
        }
    }

    public static int method_3524(PlayerInventory var0, DamageSource var1) {
        field_4490.field_4494 = 0;
        field_4490.field_4495 = var1;
        method_3527(field_4490, var0.armor);
        if (field_4490.field_4494 > 25) {
            field_4490.field_4494 = 25;
        }

        return (field_4490.field_4494 + 1 >> 1) + RANDOM.nextInt((field_4490.field_4494 >> 1) + 1);
    }

    public static int method_3525(PlayerInventory var0, MobEntity var1) {
        field_4491.field_4492 = 0;
        field_4491.field_4493 = var1;
        method_3526(field_4491, var0.getMainHandStack());
        return field_4491.field_4492 > 0 ? 1 + RANDOM.nextInt(field_4491.field_4492) : 0;
    }

    public static int method_3531(PlayerInventory var0, MobEntity var1) {
        return getLevel(Enchantment.KNOCK_BACK.id, var0.getMainHandStack());
    }

    public static int method_3533(PlayerInventory var0, MobEntity var1) {
        return getLevel(Enchantment.FIRE_ASPECT.id, var0.getMainHandStack());
    }

    public static int method_3523(PlayerInventory var0) {
        return getLevel(Enchantment.RESPIRATION_.id, var0.armor);
    }

    public static int method_3530(PlayerInventory var0) {
        return getLevel(Enchantment.EFFICIENCY.id, var0.getMainHandStack());
    }

    public static int method_3532(PlayerInventory var0) {
        return getLevel(Enchantment.UNBREAKING.id, var0.getMainHandStack());
    }

    public static boolean method_3534(PlayerInventory var0) {
        return getLevel(Enchantment.SILK_TOUCH.id, var0.getMainHandStack()) > 0;
    }

    public static int method_3535(PlayerInventory var0) {
        return getLevel(Enchantment.FORTUNE.id, var0.getMainHandStack());
    }

    public static int method_3536(PlayerInventory var0) {
        return getLevel(Enchantment.LOOTING.id, var0.getMainHandStack());
    }

    public static boolean method_3537(PlayerInventory var0) {
        return getLevel(Enchantment.AQUA_AFFINITY.id, var0.armor) > 0;
    }

    /**
     * {@return the required experience level for an enchanting option in the
     * enchanting table's screen, or the enchantment screen}
     * 
     * @param random the random, which guarantees consistent results with the same seed
     * @param slotIndex the index of the enchanting option
     * @param bookshelfCount the number of bookshelves
     * @param stack the item stack to enchant
     */
    public static int calculateRequiredExperienceLevel(Random var0, int var1, int var2, ItemStack var3) {
        Item var4 = var3.getItem();
        int var5 = var4.getEnchantability();
        if (var5 <= 0) {
            return 0;
        }

        if (var2 > 15) {
            var2 = 15;
        }

        int var6 = var0.nextInt(8) + 1 + (var2 >> 1) + var0.nextInt(var2 + 1);
        if (var1 == 0) {
            return Math.max(var6 / 3, 1);
        } else {
            return var1 == 1 ? var6 * 2 / 3 + 1 : Math.max(var6, var2 * 2);
        }
    }

    public static ItemStack method_3522(Random var0, ItemStack var1, int var2) {
        List var3 = getEnchantmentInfoEntries(var0, var1, var2);
        if (var3 != null) {
            for (EnchantmentLevelEntry var5 : var3) {
                var1.addEnchantment(var5.enchantment, var5.level);
            }
        }

        return var1;
    }

    public static List getEnchantmentInfoEntries(Random var0, ItemStack var1, int var2) {
        Item var3 = var1.getItem();
        int var4 = var3.getEnchantability();
        if (var4 <= 0) {
            return null;
        }

        var4 /= 2;
        var4 = 1 + var0.nextInt((var4 >> 1) + 1) + var0.nextInt((var4 >> 1) + 1);
        int var5 = var4 + var2;
        float var6 = (var0.nextFloat() + var0.nextFloat() - 1.0F) * 0.15F;
        int var7 = (int)(var5 * (1.0F + var6) + 0.5F);
        if (var7 < 1) {
            var7 = 1;
        }

        ArrayList var8 = null;
        Map var9 = method_3528(var7, var1);
        if (var9 != null && !var9.isEmpty()) {
            EnchantmentLevelEntry var10 = (EnchantmentLevelEntry)Weighting.getRandom(var0, var9.values());
            if (var10 != null) {
                var8 = new ArrayList();
                var8.add(var10);

                for (int var11 = var7; var0.nextInt(50) <= var11; var11 >>= 1) {
                    Iterator var12 = var9.keySet().iterator();

                    while (var12.hasNext()) {
                        Integer var13 = (Integer)var12.next();
                        boolean var14 = true;

                        for (EnchantmentLevelEntry var16 : var8) {
                            if (!var16.enchantment.differs(Enchantment.ALL_ENCHANTMENTS[var13])) {
                                var14 = false;
                                break;
                            }
                        }

                        if (!var14) {
                            var12.remove();
                        }
                    }

                    if (!var9.isEmpty()) {
                        EnchantmentLevelEntry var19 = (EnchantmentLevelEntry)Weighting.getRandom(var0, var9.values());
                        var8.add(var19);
                    }
                }
            }
        }

        return var8;
    }

    public static Map method_3528(int var0, ItemStack var1) {
        Item var2 = var1.getItem();
        HashMap var3 = null;

        for (Enchantment var7 : Enchantment.ALL_ENCHANTMENTS) {
            if (var7 != null && var7.target.method_3518(var2)) {
                for (int var8 = var7.getMinimumLevel(); var8 <= var7.getMaximumLevel(); var8++) {
                    if (var0 >= var7.getMinimumPower(var8) && var0 <= var7.getMaximumPower(var8)) {
                        if (var3 == null) {
                            var3 = new HashMap();
                        }

                        var3.put(var7.id, new EnchantmentLevelEntry(var7, var8));
                    }
                }
            }
        }

        return var3;
    }
}

