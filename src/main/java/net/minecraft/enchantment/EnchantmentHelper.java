package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.util.WeightedPicker;

public class EnchantmentHelper {
    private static final Random RANDOM = new Random();
    private static final EnchantmentHelper__ProtectionModifier PROTECTION_MODIFIER = new EnchantmentHelper__ProtectionModifier(null);
    private static final EnchantmentHelper__DamageModifier DAMAGE_MODIFIER = new EnchantmentHelper__DamageModifier(null);
    private static final EnchantmentHelper__ProtectionWildcard PROTECTION_WILDCARD = new EnchantmentHelper__ProtectionWildcard(null);
    private static final EnchantmentHelper__DamageWildcard DAMAGE_WILDCARD = new EnchantmentHelper__DamageWildcard(null);

    public static int getLevel(int var0, ItemStack var1) {
        if (var1 == null) {
            return 0;
        }

        NbtList var2 = var1.getEnchantments();
        if (var2 == null) {
            return 0;
        }

        for (int var3 = 0; var3 < var2.size(); var3++) {
            short var4 = var2.getCompound(var3).getShort("id");
            short var5 = var2.getCompound(var3).getShort("lvl");
            if (var4 == var0) {
                return var5;
            }
        }

        return 0;
    }

    public static Map getEnchantments(ItemStack var0) {
        LinkedHashMap var1 = Maps.newLinkedHashMap();
        NbtList var2 = var0.getItem() == Items.ENCHANTED_BOOK ? Items.ENCHANTED_BOOK.getStoredEnchantments(var0) : var0.getEnchantments();
        if (var2 != null) {
            for (int var3 = 0; var3 < var2.size(); var3++) {
                short var4 = var2.getCompound(var3).getShort("id");
                short var5 = var2.getCompound(var3).getShort("lvl");
                var1.put(Integer.valueOf(var4), Integer.valueOf(var5));
            }
        }

        return var1;
    }

    public static void setEnchantments(Map var0, ItemStack var1) {
        NbtList var2 = new NbtList();

        for (int var4 : var0.keySet()) {
            Enchantment var5 = Enchantment.byId(var4);
            if (var5 != null) {
                NbtCompound var6 = new NbtCompound();
                var6.putShort("id", (short)var4);
                var6.putShort("lvl", (short)((Integer)var0.get(var4)).intValue());
                var2.addElement(var6);
                if (var1.getItem() == Items.ENCHANTED_BOOK) {
                    Items.ENCHANTED_BOOK.addEnchantment(var1, new EnchantmentEntry(var5, (Integer)var0.get(var4)));
                }
            }
        }

        if (var2.size() > 0) {
            if (var1.getItem() != Items.ENCHANTED_BOOK) {
                var1.addToNbt("ench", var2);
            }
        } else if (var1.hasNbt()) {
            var1.getNbt().remove("ench");
        }
    }

    public static int getHighestEnchantmentLevel(int var0, ItemStack[] var1) {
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

    private static void applyAttackModifier(EnchantmentHelper__AttackModifier var0, ItemStack var1) {
        if (var1 != null) {
            NbtList var2 = var1.getEnchantments();
            if (var2 != null) {
                for (int var3 = 0; var3 < var2.size(); var3++) {
                    short var4 = var2.getCompound(var3).getShort("id");
                    short var5 = var2.getCompound(var3).getShort("lvl");
                    if (Enchantment.byId(var4) != null) {
                        var0.apply(Enchantment.byId(var4), var5);
                    }
                }
            }
        }
    }

    private static void applyAttackModifier(EnchantmentHelper__AttackModifier var0, ItemStack[] var1) {
        for (ItemStack var5 : var1) {
            applyAttackModifier(var0, var5);
        }
    }

    public static int modifyProtection(ItemStack[] var0, DamageSource var1) {
        PROTECTION_MODIFIER.protection = 0;
        PROTECTION_MODIFIER.source = var1;
        applyAttackModifier(PROTECTION_MODIFIER, var0);
        if (PROTECTION_MODIFIER.protection > 25) {
            PROTECTION_MODIFIER.protection = 25;
        }

        return (PROTECTION_MODIFIER.protection + 1 >> 1) + RANDOM.nextInt((PROTECTION_MODIFIER.protection >> 1) + 1);
    }

    public static float modifyDamage(LivingEntity var0, LivingEntity var1) {
        return modifyDamage(var0.getDisplayItemInHand(), var1.getMobType());
    }

    public static float modifyDamage(ItemStack var0, MobType var1) {
        DAMAGE_MODIFIER.damage = 0.0F;
        DAMAGE_MODIFIER.mobType = var1;
        applyAttackModifier(DAMAGE_MODIFIER, var0);
        return DAMAGE_MODIFIER.damage;
    }

    public static void applyProtectionWildcard(LivingEntity var0, Entity var1) {
        PROTECTION_WILDCARD.target = var1;
        PROTECTION_WILDCARD.attacker = var0;
        applyAttackModifier(PROTECTION_WILDCARD, var0.getEquipment());
        if (var1 instanceof PlayerEntity) {
            applyAttackModifier(PROTECTION_WILDCARD, var0.getDisplayItemInHand());
        }
    }

    public static void applyDamageWildcard(LivingEntity var0, Entity var1) {
        DAMAGE_WILDCARD.attacker = var0;
        DAMAGE_WILDCARD.target = var1;
        applyAttackModifier(DAMAGE_WILDCARD, var0.getEquipment());
        if (var0 instanceof PlayerEntity) {
            applyAttackModifier(DAMAGE_WILDCARD, var0.getDisplayItemInHand());
        }
    }

    public static int getKnockbackLevel(LivingEntity var0, LivingEntity var1) {
        return getLevel(Enchantment.KNOCKBACK.id, var0.getDisplayItemInHand());
    }

    public static int getFireAspectLevel(LivingEntity var0) {
        return getLevel(Enchantment.FIRE_ASPECT.id, var0.getDisplayItemInHand());
    }

    public static int getRespirationLevel(Entity var0) {
        return getHighestEnchantmentLevel(Enchantment.RESPIRATION.id, var0.getEquipment());
    }

    public static int getDepthStriderLevel(Entity var0) {
        return getHighestEnchantmentLevel(Enchantment.DEPTH_STRIDER.id, var0.getEquipment());
    }

    public static int getEfficiencyLevel(LivingEntity var0) {
        return getLevel(Enchantment.EFFICIENCY.id, var0.getDisplayItemInHand());
    }

    public static boolean hasSilkTouch(LivingEntity var0) {
        return getLevel(Enchantment.SILK_TOUCH.id, var0.getDisplayItemInHand()) > 0;
    }

    public static int getFortuneLevel(LivingEntity var0) {
        return getLevel(Enchantment.FORTUNE.id, var0.getDisplayItemInHand());
    }

    public static int getLuckOfTheSeaLevel(LivingEntity var0) {
        return getLevel(Enchantment.LUCK_OF_THE_SEA.id, var0.getDisplayItemInHand());
    }

    public static int getLureLevel(LivingEntity var0) {
        return getLevel(Enchantment.LURE.id, var0.getDisplayItemInHand());
    }

    public static int getLootingLevel(LivingEntity var0) {
        return getLevel(Enchantment.LOOTING.id, var0.getDisplayItemInHand());
    }

    public static boolean getAquaAffinityLevel(LivingEntity var0) {
        return getHighestEnchantmentLevel(Enchantment.AQUA_AFFINITY.id, var0.getEquipment()) > 0;
    }

    public static ItemStack getEquipmentWithEnchantment(Enchantment var0, LivingEntity var1) {
        for (ItemStack var5 : var1.getEquipment()) {
            if (var5 != null && getLevel(var0.id, var5) > 0) {
                return var5;
            }
        }

        return null;
    }

    public static int getRequiredXpLevel(Random var0, int var1, int var2, ItemStack var3) {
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

    public static ItemStack addRandomEnchantment(Random var0, ItemStack var1, int var2) {
        List var3 = getEnchantmentEntries(var0, var1, var2);
        boolean var4 = var1.getItem() == Items.BOOK;
        if (var4) {
            var1.setItem(Items.ENCHANTED_BOOK);
        }

        if (var3 != null) {
            for (EnchantmentEntry var6 : var3) {
                if (var4) {
                    Items.ENCHANTED_BOOK.addEnchantment(var1, var6);
                } else {
                    var1.addEnchantment(var6.enchantment, var6.level);
                }
            }
        }

        return var1;
    }

    public static List getEnchantmentEntries(Random var0, ItemStack var1, int var2) {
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
        Map var9 = getAvailableEnchantmentEntries(var7, var1);
        if (var9 != null && !var9.isEmpty()) {
            EnchantmentEntry var10 = (EnchantmentEntry)WeightedPicker.pick(var0, var9.values());
            if (var10 != null) {
                var8 = Lists.newArrayList();
                var8.add(var10);

                for (int var11 = var7; var0.nextInt(50) <= var11; var11 >>= 1) {
                    Iterator var12 = var9.keySet().iterator();

                    while (var12.hasNext()) {
                        Integer var13 = (Integer)var12.next();
                        boolean var14 = true;

                        for (EnchantmentEntry var16 : var8) {
                            if (!var16.enchantment.isCompatible(Enchantment.byId(var13))) {
                                var14 = false;
                                break;
                            }
                        }

                        if (!var14) {
                            var12.remove();
                        }
                    }

                    if (!var9.isEmpty()) {
                        EnchantmentEntry var19 = (EnchantmentEntry)WeightedPicker.pick(var0, var9.values());
                        var8.add(var19);
                    }
                }
            }
        }

        return var8;
    }

    public static Map getAvailableEnchantmentEntries(int var0, ItemStack var1) {
        Item var2 = var1.getItem();
        HashMap var3 = null;
        boolean var4 = var1.getItem() == Items.BOOK;

        for (Enchantment var8 : Enchantment.ALL) {
            if (var8 != null && (var8.category.canEnchant(var2) || var4)) {
                for (int var9 = var8.getMinLevel(); var9 <= var8.getMaxLevel(); var9++) {
                    if (var0 >= var8.getMinXpRequirement(var9) && var0 <= var8.getMaxXpRequirement(var9)) {
                        if (var3 == null) {
                            var3 = Maps.newHashMap();
                        }

                        var3.put(var8.id, new EnchantmentEntry(var8, var9));
                    }
                }
            }
        }

        return var3;
    }
}

