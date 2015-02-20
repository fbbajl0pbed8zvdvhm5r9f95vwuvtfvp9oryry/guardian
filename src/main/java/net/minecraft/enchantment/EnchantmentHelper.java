package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Iterator;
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
    private static final EnchantmentHelper.ProtectionModifier PROTECTION_MODIFIER = new EnchantmentHelper.ProtectionModifier();
    private static final EnchantmentHelper.DamageModifier DAMAGE_MODIFIER = new EnchantmentHelper.DamageModifier();
    private static final EnchantmentHelper.ProtectionWildcard PROTECTION_WILDCARD = new EnchantmentHelper.ProtectionWildcard();
    private static final EnchantmentHelper.DamageWildcard DAMAGE_WILDCARD = new EnchantmentHelper.DamageWildcard();

    public static int getLevel(int i, ItemStack itemStack) {
        if (itemStack == null) {
            return 0;
        }

        NbtList nbtList = itemStack.getEnchantments();
        if (nbtList == null) {
            return 0;
        }

        for (int j = 0; j < nbtList.size(); j++) {
            int k = nbtList.getCompound(j).getShort("id");
            int l = nbtList.getCompound(j).getShort("lvl");
            if (k == i) {
                return l;
            }
        }

        return 0;
    }

    public static Map<Integer, Integer> getEnchantments(ItemStack itemStack) {
        Map<Integer, Integer> map = Maps.newLinkedHashMap();
        NbtList nbtList = itemStack.getItem() == Items.ENCHANTED_BOOK ? Items.ENCHANTED_BOOK.getStoredEnchantments(itemStack) : itemStack.getEnchantments();
        if (nbtList != null) {
            for (int i = 0; i < nbtList.size(); i++) {
                int j = nbtList.getCompound(i).getShort("id");
                int k = nbtList.getCompound(i).getShort("lvl");
                map.put(j, k);
            }
        }

        return map;
    }

    public static void setEnchantments(Map<Integer, Integer> map, ItemStack itemStack) {
        NbtList nbtList = new NbtList();

        for (int i : map.keySet()) {
            Enchantment enchantment = Enchantment.byId(i);
            if (enchantment != null) {
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putShort("id", (short)i);
                nbtCompound.putShort("lvl", (short)map.get(i).intValue());
                nbtList.addElement(nbtCompound);
                if (itemStack.getItem() == Items.ENCHANTED_BOOK) {
                    Items.ENCHANTED_BOOK.addEnchantment(itemStack, new EnchantmentEntry(enchantment, map.get(i)));
                }
            }
        }

        if (nbtList.size() > 0) {
            if (itemStack.getItem() != Items.ENCHANTED_BOOK) {
                itemStack.addToNbt("ench", nbtList);
            }
        } else if (itemStack.hasNbt()) {
            itemStack.getNbt().remove("ench");
        }
    }

    public static int getHighestEnchantmentLevel(int i, ItemStack[] itemStacks) {
        if (itemStacks == null) {
            return 0;
        }

        int j = 0;

        for (ItemStack itemStack : itemStacks) {
            int m = getLevel(i, itemStack);
            if (m > j) {
                j = m;
            }
        }

        return j;
    }

    private static void applyAttackModifier(EnchantmentHelper.AttackModifier attackModifier, ItemStack itemStack) {
        if (itemStack != null) {
            NbtList nbtList = itemStack.getEnchantments();
            if (nbtList != null) {
                for (int i = 0; i < nbtList.size(); i++) {
                    int j = nbtList.getCompound(i).getShort("id");
                    int k = nbtList.getCompound(i).getShort("lvl");
                    if (Enchantment.byId(j) != null) {
                        attackModifier.apply(Enchantment.byId(j), k);
                    }
                }
            }
        }
    }

    private static void applyAttackModifier(EnchantmentHelper.AttackModifier attackModifier, ItemStack[] itemStacks) {
        for (ItemStack itemStack : itemStacks) {
            applyAttackModifier(attackModifier, itemStack);
        }
    }

    public static int modifyProtection(ItemStack[] itemStacks, DamageSource damageSource) {
        PROTECTION_MODIFIER.protection = 0;
        PROTECTION_MODIFIER.source = damageSource;
        applyAttackModifier(PROTECTION_MODIFIER, itemStacks);
        if (PROTECTION_MODIFIER.protection > 25) {
            PROTECTION_MODIFIER.protection = 25;
        } else if (PROTECTION_MODIFIER.protection < 0) {
            PROTECTION_MODIFIER.protection = 0;
        }

        return (PROTECTION_MODIFIER.protection + 1 >> 1) + RANDOM.nextInt((PROTECTION_MODIFIER.protection >> 1) + 1);
    }

    public static float modifyDamage(ItemStack itemStack, MobType mobType) {
        DAMAGE_MODIFIER.damage = 0.0F;
        DAMAGE_MODIFIER.mobType = mobType;
        applyAttackModifier(DAMAGE_MODIFIER, itemStack);
        return DAMAGE_MODIFIER.damage;
    }

    public static void applyProtectionWildcard(LivingEntity livingEntity, Entity entity) {
        PROTECTION_WILDCARD.target = entity;
        PROTECTION_WILDCARD.attacker = livingEntity;
        if (livingEntity != null) {
            applyAttackModifier(PROTECTION_WILDCARD, livingEntity.getEquipment());
        }

        if (entity instanceof PlayerEntity) {
            applyAttackModifier(PROTECTION_WILDCARD, livingEntity.getDisplayItemInHand());
        }
    }

    public static void applyDamageWildcard(LivingEntity livingEntity, Entity entity) {
        DAMAGE_WILDCARD.attacker = livingEntity;
        DAMAGE_WILDCARD.target = entity;
        if (livingEntity != null) {
            applyAttackModifier(DAMAGE_WILDCARD, livingEntity.getEquipment());
        }

        if (livingEntity instanceof PlayerEntity) {
            applyAttackModifier(DAMAGE_WILDCARD, livingEntity.getDisplayItemInHand());
        }
    }

    public static int getKnockbackLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.KNOCKBACK.id, livingEntity.getDisplayItemInHand());
    }

    public static int getFireAspectLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.FIRE_ASPECT.id, livingEntity.getDisplayItemInHand());
    }

    public static int getRespirationLevel(Entity entity) {
        return getHighestEnchantmentLevel(Enchantment.RESPIRATION.id, entity.getEquipment());
    }

    public static int getDepthStriderLevel(Entity entity) {
        return getHighestEnchantmentLevel(Enchantment.DEPTH_STRIDER.id, entity.getEquipment());
    }

    public static int getEfficiencyLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.EFFICIENCY.id, livingEntity.getDisplayItemInHand());
    }

    public static boolean hasSilkTouch(LivingEntity livingEntity) {
        return getLevel(Enchantment.SILK_TOUCH.id, livingEntity.getDisplayItemInHand()) > 0;
    }

    public static int getFortuneLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.FORTUNE.id, livingEntity.getDisplayItemInHand());
    }

    public static int getLuckOfTheSeaLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.LUCK_OF_THE_SEA.id, livingEntity.getDisplayItemInHand());
    }

    public static int getLureLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.LURE.id, livingEntity.getDisplayItemInHand());
    }

    public static int getLootingLevel(LivingEntity livingEntity) {
        return getLevel(Enchantment.LOOTING.id, livingEntity.getDisplayItemInHand());
    }

    public static boolean getAquaAffinityLevel(LivingEntity livingEntity) {
        return getHighestEnchantmentLevel(Enchantment.AQUA_AFFINITY.id, livingEntity.getEquipment()) > 0;
    }

    public static ItemStack getEquipmentWithEnchantment(Enchantment enchantment, LivingEntity livingEntity) {
        for (ItemStack itemStack : livingEntity.getEquipment()) {
            if (itemStack != null && getLevel(enchantment.id, itemStack) > 0) {
                return itemStack;
            }
        }

        return null;
    }

    public static int getRequiredXpLevel(Random random, int i, int j, ItemStack itemStack) {
        Item item = itemStack.getItem();
        int k = item.getEnchantability();
        if (k <= 0) {
            return 0;
        }

        if (j > 15) {
            j = 15;
        }

        int l = random.nextInt(8) + 1 + (j >> 1) + random.nextInt(j + 1);
        if (i == 0) {
            return Math.max(l / 3, 1);
        } else {
            return i == 1 ? l * 2 / 3 + 1 : Math.max(l, j * 2);
        }
    }

    public static ItemStack addRandomEnchantment(Random random, ItemStack itemStack, int i) {
        List<EnchantmentEntry> list = getEnchantmentEntries(random, itemStack, i);
        boolean bl = itemStack.getItem() == Items.BOOK;
        if (bl) {
            itemStack.setItem(Items.ENCHANTED_BOOK);
        }

        if (list != null) {
            for (EnchantmentEntry enchantmentEntry : list) {
                if (bl) {
                    Items.ENCHANTED_BOOK.addEnchantment(itemStack, enchantmentEntry);
                } else {
                    itemStack.addEnchantment(enchantmentEntry.enchantment, enchantmentEntry.level);
                }
            }
        }

        return itemStack;
    }

    public static List<EnchantmentEntry> getEnchantmentEntries(Random random, ItemStack itemStack, int i) {
        Item item = itemStack.getItem();
        int j = item.getEnchantability();
        if (j <= 0) {
            return null;
        }

        j /= 2;
        j = 1 + random.nextInt((j >> 1) + 1) + random.nextInt((j >> 1) + 1);
        int k = j + i;
        float f = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        int l = (int)(k * (1.0F + f) + 0.5F);
        if (l < 1) {
            l = 1;
        }

        List<EnchantmentEntry> list = null;
        Map<Integer, EnchantmentEntry> map = getAvailableEnchantmentEntries(l, itemStack);
        if (map != null && !map.isEmpty()) {
            EnchantmentEntry enchantmentEntry = WeightedPicker.pick(random, map.values());
            if (enchantmentEntry != null) {
                list = Lists.newArrayList();
                list.add(enchantmentEntry);

                for (int m = l; random.nextInt(50) <= m; m >>= 1) {
                    Iterator<Integer> iterator = map.keySet().iterator();

                    while (iterator.hasNext()) {
                        Integer integer = iterator.next();
                        boolean bl = true;

                        for (EnchantmentEntry enchantmentEntry2 : list) {
                            if (!enchantmentEntry2.enchantment.isCompatible(Enchantment.byId(integer))) {
                                bl = false;
                                break;
                            }
                        }

                        if (!bl) {
                            iterator.remove();
                        }
                    }

                    if (!map.isEmpty()) {
                        EnchantmentEntry enchantmentEntry3 = WeightedPicker.pick(random, map.values());
                        list.add(enchantmentEntry3);
                    }
                }
            }
        }

        return list;
    }

    public static Map<Integer, EnchantmentEntry> getAvailableEnchantmentEntries(int i, ItemStack itemStack) {
        Item item = itemStack.getItem();
        Map<Integer, EnchantmentEntry> map = null;
        boolean bl = itemStack.getItem() == Items.BOOK;

        for (Enchantment enchantment : Enchantment.ALL) {
            if (enchantment != null && (enchantment.category.canEnchant(item) || bl)) {
                for (int l = enchantment.getMinLevel(); l <= enchantment.getMaxLevel(); l++) {
                    if (i >= enchantment.getMinXpRequirement(l) && i <= enchantment.getMaxXpRequirement(l)) {
                        if (map == null) {
                            map = Maps.newHashMap();
                        }

                        map.put(enchantment.id, new EnchantmentEntry(enchantment, l));
                    }
                }
            }
        }

        return map;
    }

    interface AttackModifier {
        void apply(Enchantment enchantment, int i);
    }

    static final class DamageModifier implements EnchantmentHelper.AttackModifier {
        public float damage;
        public MobType mobType;

        private DamageModifier() {
        }

        @Override
        public void apply(Enchantment enchantment, int i) {
            this.damage = this.damage + enchantment.getExtraDamage(i, this.mobType);
        }
    }

    static final class DamageWildcard implements EnchantmentHelper.AttackModifier {
        public LivingEntity attacker;
        public Entity target;

        private DamageWildcard() {
        }

        @Override
        public void apply(Enchantment enchantment, int i) {
            enchantment.applyDamageWildcard(this.attacker, this.target, i);
        }
    }

    static final class ProtectionModifier implements EnchantmentHelper.AttackModifier {
        public int protection;
        public DamageSource source;

        private ProtectionModifier() {
        }

        @Override
        public void apply(Enchantment enchantment, int i) {
            this.protection = this.protection + enchantment.getExtraProtection(i, this.source);
        }
    }

    static final class ProtectionWildcard implements EnchantmentHelper.AttackModifier {
        public LivingEntity attacker;
        public Entity target;

        private ProtectionWildcard() {
        }

        @Override
        public void apply(Enchantment enchantment, int i) {
            enchantment.applyProtectionWildcard(this.attacker, this.target, i);
        }
    }
}

