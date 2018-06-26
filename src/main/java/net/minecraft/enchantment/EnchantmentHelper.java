package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.EnchantedBookItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.resource.Identifier;
import net.minecraft.util.Utils;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.MathHelper;

public class EnchantmentHelper {
    private static final EnchantmentHelper.ProtectionModifier PROTECTION_MODIFIER = new EnchantmentHelper.ProtectionModifier();
    private static final EnchantmentHelper.DamageModifier DAMAGE_MODIFIER = new EnchantmentHelper.DamageModifier();
    private static final EnchantmentHelper.ProtectionWildcard PROTECTION_WILDCARD = new EnchantmentHelper.ProtectionWildcard();
    private static final EnchantmentHelper.DamageWildcard DAMAGE_WILDCARD = new EnchantmentHelper.DamageWildcard();

    public static int getLevel(Enchantment enchantment, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }

        Identifier identifier = Enchantment.REGISTRY.getKey(enchantment);
        NbtList nbtList = itemStack.getEnchantments();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            Identifier identifier2 = Identifier.parse(nbtCompound.getString("id"));
            if (identifier2 != null && identifier2.equals(identifier)) {
                return nbtCompound.getInt("lvl");
            }
        }

        return 0;
    }

    public static Map<Enchantment, Integer> getEnchantments(ItemStack itemStack) {
        Map<Enchantment, Integer> map = Maps.newLinkedHashMap();
        NbtList nbtList = itemStack.getItem() == Items.ENCHANTED_BOOK ? EnchantedBookItem.getStoredEnchantments(itemStack) : itemStack.getEnchantments();

        for (int i = 0; i < nbtList.size(); i++) {
            NbtCompound nbtCompound = nbtList.getCompound(i);
            Enchantment enchantment = Enchantment.REGISTRY.get(Identifier.parse(nbtCompound.getString("id")));
            if (enchantment != null) {
                map.put(enchantment, nbtCompound.getInt("lvl"));
            }
        }

        return map;
    }

    public static void setEnchantments(Map<Enchantment, Integer> map, ItemStack itemStack) {
        NbtList nbtList = new NbtList();

        for (Entry<Enchantment, Integer> entry : map.entrySet()) {
            Enchantment enchantment = entry.getKey();
            if (enchantment != null) {
                int i = entry.getValue();
                NbtCompound nbtCompound = new NbtCompound();
                nbtCompound.putString("id", String.valueOf(Enchantment.REGISTRY.getKey(enchantment)));
                nbtCompound.putShort("lvl", (short)i);
                nbtList.add(nbtCompound);
                if (itemStack.getItem() == Items.ENCHANTED_BOOK) {
                    EnchantedBookItem.addEnchantment(itemStack, new EnchantmentEntry(enchantment, i));
                }
            }
        }

        if (nbtList.isEmpty()) {
            itemStack.removeNbt("Enchantments");
        } else if (itemStack.getItem() != Items.ENCHANTED_BOOK) {
            itemStack.addToNbt("Enchantments", nbtList);
        }
    }

    private static void applyAttackModifier(EnchantmentHelper.AttackModifier attackModifier, ItemStack itemStack) {
        if (!itemStack.isEmpty()) {
            NbtList nbtList = itemStack.getEnchantments();

            for (int i = 0; i < nbtList.size(); i++) {
                String string = nbtList.getCompound(i).getString("id");
                int j = nbtList.getCompound(i).getInt("lvl");
                Enchantment enchantment = Enchantment.REGISTRY.get(Identifier.parse(string));
                if (enchantment != null) {
                    attackModifier.apply(enchantment, j);
                }
            }
        }
    }

    private static void applyAttackModifier(EnchantmentHelper.AttackModifier attackModifier, Iterable<ItemStack> iterable) {
        for (ItemStack itemStack : iterable) {
            applyAttackModifier(attackModifier, itemStack);
        }
    }

    public static int modifyProtection(Iterable<ItemStack> iterable, DamageSource damageSource) {
        PROTECTION_MODIFIER.protection = 0;
        PROTECTION_MODIFIER.source = damageSource;
        applyAttackModifier(PROTECTION_MODIFIER, iterable);
        PROTECTION_MODIFIER.source = null;
        return PROTECTION_MODIFIER.protection;
    }

    public static float modifyDamage(ItemStack itemStack, MobType mobType) {
        DAMAGE_MODIFIER.damage = 0.0F;
        DAMAGE_MODIFIER.mobType = mobType;
        applyAttackModifier(DAMAGE_MODIFIER, itemStack);
        DAMAGE_MODIFIER.mobType = null;
        return DAMAGE_MODIFIER.damage;
    }

    public static float getSweepingDamageRatio(LivingEntity livingEntity) {
        int i = getLevel(Enchantments.SWEEPING, livingEntity);
        return i > 0 ? SweepingEdgeEnchantment.getSweepingDamageRatio(i) : 0.0F;
    }

    public static void applyProtectionWildcard(LivingEntity livingEntity, Entity entity) {
        PROTECTION_WILDCARD.target = entity;
        PROTECTION_WILDCARD.attacker = livingEntity;
        if (livingEntity != null) {
            applyAttackModifier(PROTECTION_WILDCARD, livingEntity.getAllSlots());
        }

        if (entity instanceof PlayerEntity) {
            applyAttackModifier(PROTECTION_WILDCARD, livingEntity.getItemInMainHand());
        }

        PROTECTION_WILDCARD.target = null;
        PROTECTION_WILDCARD.attacker = null;
    }

    public static void applyDamageWildcard(LivingEntity livingEntity, Entity entity) {
        DAMAGE_WILDCARD.attacker = livingEntity;
        DAMAGE_WILDCARD.target = entity;
        if (livingEntity != null) {
            applyAttackModifier(DAMAGE_WILDCARD, livingEntity.getAllSlots());
        }

        if (livingEntity instanceof PlayerEntity) {
            applyAttackModifier(DAMAGE_WILDCARD, livingEntity.getItemInMainHand());
        }

        DAMAGE_WILDCARD.attacker = null;
        PROTECTION_WILDCARD.target = null;
    }

    public static int getLevel(Enchantment enchantment, LivingEntity livingEntity) {
        Iterable<ItemStack> iterable = enchantment.getEquipment(livingEntity);
        if (iterable == null) {
            return 0;
        }

        int i = 0;

        for (ItemStack itemStack : iterable) {
            int j = getLevel(enchantment, itemStack);
            if (j > i) {
                i = j;
            }
        }

        return i;
    }

    public static int getKnockbackLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.KNOCKBACK, livingEntity);
    }

    public static int getFireAspectLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.FIRE_ASPECT, livingEntity);
    }

    public static int getRespirationLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.RESPIRATION, livingEntity);
    }

    public static int getDepthStriderLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.DEPTH_STRIDER, livingEntity);
    }

    public static int getEfficiencyLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.EFFICIENCY, livingEntity);
    }

    public static int getLuckOfTheSeaLevel(ItemStack itemStack) {
        return getLevel(Enchantments.LUCK_OF_THE_SEA, itemStack);
    }

    public static int getLureLevel(ItemStack itemStack) {
        return getLevel(Enchantments.LURE, itemStack);
    }

    public static int getLootingLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.LOOTING, livingEntity);
    }

    public static boolean getAquaAffinityLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.AQUA_AFFINITY, livingEntity) > 0;
    }

    public static boolean getFrostWalkerLevel(LivingEntity livingEntity) {
        return getLevel(Enchantments.FROST_WALKER, livingEntity) > 0;
    }

    public static boolean getBindingCurseLevel(ItemStack itemStack) {
        return getLevel(Enchantments.BINDING_CURSE, itemStack) > 0;
    }

    public static boolean getVanishingCurseLevel(ItemStack itemStack) {
        return getLevel(Enchantments.VANISHING_CURSE, itemStack) > 0;
    }

    public static int getLoyaltyLevel(ItemStack itemStack) {
        return getLevel(Enchantments.LOYALTY, itemStack);
    }

    public static int getRiptideLevel(ItemStack itemStack) {
        return getLevel(Enchantments.RIPTIDE, itemStack);
    }

    public static boolean getChannelingLevel(ItemStack itemStack) {
        return getLevel(Enchantments.CHANNELING, itemStack) > 0;
    }

    public static ItemStack getEquipmentWithEnchantment(Enchantment enchantment, LivingEntity livingEntity) {
        List<ItemStack> list = enchantment.getEquipment(livingEntity);
        if (list.isEmpty()) {
            return ItemStack.EMPTY;
        }

        List<ItemStack> list2 = Lists.newArrayList();

        for (ItemStack itemStack : list) {
            if (!itemStack.isEmpty() && getLevel(enchantment, itemStack) > 0) {
                list2.add(itemStack);
            }
        }

        return list2.isEmpty() ? ItemStack.EMPTY : list2.get(livingEntity.getRandom().nextInt(list2.size()));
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

    public static ItemStack addRandomEnchantment(Random random, ItemStack itemStack, int i, boolean bl) {
        List<EnchantmentEntry> list = getEnchantmentEntries(random, itemStack, i, bl);
        boolean bl2 = itemStack.getItem() == Items.BOOK;
        if (bl2) {
            itemStack = new ItemStack(Items.ENCHANTED_BOOK);
        }

        for (EnchantmentEntry enchantmentEntry : list) {
            if (bl2) {
                EnchantedBookItem.addEnchantment(itemStack, enchantmentEntry);
            } else {
                itemStack.addEnchantment(enchantmentEntry.enchantment, enchantmentEntry.level);
            }
        }

        return itemStack;
    }

    public static List<EnchantmentEntry> getEnchantmentEntries(Random random, ItemStack itemStack, int i, boolean bl) {
        List<EnchantmentEntry> list = Lists.newArrayList();
        Item item = itemStack.getItem();
        int j = item.getEnchantability();
        if (j <= 0) {
            return list;
        }

        i += 1 + random.nextInt(j / 4 + 1) + random.nextInt(j / 4 + 1);
        float f = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        i = MathHelper.clamp(Math.round(i + i * f), 1, Integer.MAX_VALUE);
        List<EnchantmentEntry> list2 = getAvailableEnchantmentEntries(i, itemStack, bl);
        if (!list2.isEmpty()) {
            list.add(WeightedPicker.pick(random, list2));

            while (random.nextInt(50) <= i) {
                removeIncompatibleEnchantmentEntries(list2, Utils.getLast(list));
                if (list2.isEmpty()) {
                    break;
                }

                list.add(WeightedPicker.pick(random, list2));
                i /= 2;
            }
        }

        return list;
    }

    public static void removeIncompatibleEnchantmentEntries(List<EnchantmentEntry> list, EnchantmentEntry enchantmentEntry) {
        Iterator<EnchantmentEntry> iterator = list.iterator();

        while (iterator.hasNext()) {
            if (!enchantmentEntry.enchantment.isCompatibleWith(iterator.next().enchantment)) {
                iterator.remove();
            }
        }
    }

    public static boolean areCompatible(Collection<Enchantment> collection, Enchantment enchantment) {
        for (Enchantment enchantment2 : collection) {
            if (!enchantment2.isCompatibleWith(enchantment)) {
                return false;
            }
        }

        return true;
    }

    public static List<EnchantmentEntry> getAvailableEnchantmentEntries(int i, ItemStack itemStack, boolean bl) {
        List<EnchantmentEntry> list = Lists.newArrayList();
        Item item = itemStack.getItem();
        boolean bl2 = itemStack.getItem() == Items.BOOK;

        for (Enchantment enchantment : Enchantment.REGISTRY) {
            if ((!enchantment.isTreasure() || bl) && (enchantment.category.canEnchant(item) || bl2)) {
                for (int j = enchantment.getMaxLevel(); j > enchantment.getMinLevel() - 1; j--) {
                    if (i >= enchantment.getMinXpRequirement(j) && i <= enchantment.getMaxXpRequirement(j)) {
                        list.add(new EnchantmentEntry(enchantment, j));
                        break;
                    }
                }
            }
        }

        return list;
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

