package net.minecraft.enchantment;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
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

    /**
     * Gets the enchantments on an item stack.
     * 
     * <p>For enchanted books, it retrieves from the item stack's stored than
     * regular enchantments.
     * 
     * @see net.minecraft.item.ItemStack#getEnchantments()
     * @see net.minecraft.item.EnchantedBookItem#getEnchantmentNbt(ItemStack)
     */
    public static Map get(ItemStack var0) {
        LinkedHashMap var1 = new LinkedHashMap();
        NbtList var2 = var0.id == Item.ENCHANTED_BOOK.id ? Item.ENCHANTED_BOOK.getEnchantmentNbt(var0) : var0.getEnchantments();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.size(); var3++) {
                short var4 = ((NbtCompound)var2.getItem(var3)).getShort("id");
                short var5 = ((NbtCompound)var2.getItem(var3)).getShort("lvl");
                var1.put(Integer.valueOf(var4), Integer.valueOf(var5));
            }
        }

        return var1;
    }

    /**
     * Sets the enchantments on an item stack.
     * 
     * <p>For enchanted books, it sets the enchantments to the item stack's
     * stored enchantments than regular enchantments.
     * 
     * @see net.minecraft.item.ItemStack#getEnchantments()
     * @see net.minecraft.item.EnchantedBookItem#getEnchantmentNbt(ItemStack)
     */
    public static void set(Map var0, ItemStack var1) {
        NbtList var2 = new NbtList();

        for (int var4 : var0.keySet()) {
            NbtCompound var5 = new NbtCompound();
            var5.putShort("id", (short)var4);
            var5.putShort("lvl", (short)((Integer)var0.get(var4)).intValue());
            var2.addItem(var5);
            if (var1.id == Item.ENCHANTED_BOOK.id) {
                Item.ENCHANTED_BOOK.addEnchantment(var1, new EnchantmentLevelEntry(var4, (Integer)var0.get(var4)));
            }
        }

        if (var2.size() > 0) {
            if (var1.id != Item.ENCHANTED_BOOK.id) {
                var1.putSubNbt("ench", var2);
            }
        } else if (var1.hasNbt()) {
            var1.getNbt().remove("ench");
        }
    }

    public static int getLevel(int var0, ItemStack[] var1) {
        if (var1 == null) {
            return 0;
        }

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

    public static int method_3524(ItemStack[] var0, DamageSource var1) {
        field_4490.field_4494 = 0;
        field_4490.field_4495 = var1;
        method_3527(field_4490, var0);
        if (field_4490.field_4494 > 25) {
            field_4490.field_4494 = 25;
        }

        return (field_4490.field_4494 + 1 >> 1) + RANDOM.nextInt((field_4490.field_4494 >> 1) + 1);
    }

    public static float method_5492(LivingEntity var0, LivingEntity var1) {
        field_4491.field_6227 = 0.0F;
        field_4491.field_6228 = var1;
        method_3526(field_4491, var0.getStackInHand());
        return field_4491.field_6227;
    }

    public static int method_5494(LivingEntity var0, LivingEntity var1) {
        return getLevel(Enchantment.KNOCK_BACK.id, var0.getStackInHand());
    }

    public static int getFireAspect(LivingEntity var0) {
        return getLevel(Enchantment.FIRE_ASPECT.id, var0.getStackInHand());
    }

    public static int getKnockback(LivingEntity var0) {
        return getLevel(Enchantment.RESPIRATION_.id, var0.getArmorStacks());
    }

    public static int getEfficiency(LivingEntity var0) {
        return getLevel(Enchantment.EFFICIENCY.id, var0.getStackInHand());
    }

    public static boolean hasSilkTouch(LivingEntity var0) {
        return getLevel(Enchantment.SILK_TOUCH.id, var0.getStackInHand()) > 0;
    }

    public static int getFortune(LivingEntity var0) {
        return getLevel(Enchantment.FORTUNE.id, var0.getStackInHand());
    }

    public static int getLooting(LivingEntity var0) {
        return getLevel(Enchantment.LOOTING.id, var0.getStackInHand());
    }

    public static boolean hasAquaAffinity(LivingEntity var0) {
        return getLevel(Enchantment.AQUA_AFFINITY.id, var0.getArmorStacks()) > 0;
    }

    public static int method_5500(LivingEntity var0) {
        return getLevel(Enchantment.THORNS.id, var0.getArmorStacks());
    }

    public static ItemStack chooseEquipmentWith(Enchantment var0, LivingEntity var1) {
        for (ItemStack var5 : var1.getArmorStacks()) {
            if (var5 != null && getLevel(var0.id, var5) > 0) {
                return var5;
            }
        }

        return null;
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
        boolean var4 = var1.id == Item.BOOK.id;
        if (var4) {
            var1.id = Item.ENCHANTED_BOOK.id;
        }

        if (var3 != null) {
            for (EnchantmentLevelEntry var6 : var3) {
                if (var4) {
                    Item.ENCHANTED_BOOK.addEnchantment(var1, var6);
                } else {
                    var1.addEnchantment(var6.enchantment, var6.level);
                }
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
        boolean var4 = var1.id == Item.BOOK.id;

        for (Enchantment var8 : Enchantment.ALL_ENCHANTMENTS) {
            if (var8 != null && (var8.target.method_3518(var2) || var4)) {
                for (int var9 = var8.getMinimumLevel(); var9 <= var8.getMaximumLevel(); var9++) {
                    if (var0 >= var8.getMinimumPower(var9) && var0 <= var8.getMaximumPower(var9)) {
                        if (var3 == null) {
                            var3 = new HashMap();
                        }

                        var3.put(var8.id, new EnchantmentLevelEntry(var8, var9));
                    }
                }
            }
        }

        return var3;
    }
}

