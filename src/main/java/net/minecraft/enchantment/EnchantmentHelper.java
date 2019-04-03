package net.minecraft.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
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
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.registry.Registry;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;

public class EnchantmentHelper {
    public static int getLevel(Enchantment enchantment, ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return 0;
        }

        Identifier identifier = Registry.ENCHANTMENT.getKey(enchantment);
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
            Registry.ENCHANTMENT.m_6375686(Identifier.parse(nbtCompound.getString("id"))).ifPresent(enchantment -> {
                Integer var10000 = map.put(enchantment, nbtCompound.getInt("lvl"));
            });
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
                nbtCompound.putString("id", String.valueOf(Registry.ENCHANTMENT.getKey(enchantment)));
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
                Registry.ENCHANTMENT.m_6375686(Identifier.parse(string)).ifPresent(enchantment -> attackModifier.accept(enchantment, j));
            }
        }
    }

    private static void applyAttackModifier(EnchantmentHelper.AttackModifier attackModifier, Iterable<ItemStack> iterable) {
        for (ItemStack itemStack : iterable) {
            applyAttackModifier(attackModifier, itemStack);
        }
    }

    public static int modifyProtection(Iterable<ItemStack> iterable, DamageSource damageSource) {
        MutableInt mutableInt = new MutableInt();
        applyAttackModifier((enchantment, i) -> mutableInt.add(enchantment.getExtraProtection(i, damageSource)), iterable);
        return mutableInt.intValue();
    }

    public static float modifyDamage(ItemStack itemStack, MobType mobType) {
        MutableFloat mutableFloat = new MutableFloat();
        applyAttackModifier((enchantment, i) -> mutableFloat.add(enchantment.getExtraDamage(i, mobType)), itemStack);
        return mutableFloat.floatValue();
    }

    public static float getSweepingDamageRatio(LivingEntity livingEntity) {
        int i = getLevel(Enchantments.SWEEPING, livingEntity);
        return i > 0 ? SweepingEdgeEnchantment.getSweepingDamageRatio(i) : 0.0F;
    }

    public static void applyProtectionWildcard(LivingEntity livingEntity, Entity entity) {
        EnchantmentHelper.AttackModifier attackModifier = (enchantment, i) -> enchantment.applyProtectionWildcard(livingEntity, entity, i);
        if (livingEntity != null) {
            applyAttackModifier(attackModifier, livingEntity.getAllSlots());
        }

        if (entity instanceof PlayerEntity) {
            applyAttackModifier(attackModifier, livingEntity.getItemInMainHand());
        }
    }

    public static void applyDamageWildcard(LivingEntity livingEntity, Entity entity) {
        EnchantmentHelper.AttackModifier attackModifier = (enchantment, i) -> enchantment.applyDamageWildcard(livingEntity, entity, i);
        if (livingEntity != null) {
            applyAttackModifier(attackModifier, livingEntity.getAllSlots());
        }

        if (livingEntity instanceof PlayerEntity) {
            applyAttackModifier(attackModifier, livingEntity.getItemInMainHand());
        }
    }

    public static int getLevel(Enchantment enchantment, LivingEntity livingEntity) {
        Iterable<ItemStack> iterable = enchantment.getEquipment(livingEntity).values();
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

    @Nullable
    public static Entry<EquipmentSlot, ItemStack> getEquipmentWithEnchantment(Enchantment enchantment, LivingEntity livingEntity) {
        Map<EquipmentSlot, ItemStack> map = enchantment.getEquipment(livingEntity);
        if (map.isEmpty()) {
            return null;
        }

        List<Entry<EquipmentSlot, ItemStack>> list = Lists.newArrayList();

        for (Entry<EquipmentSlot, ItemStack> entry : map.entrySet()) {
            ItemStack itemStack = entry.getValue();
            if (!itemStack.isEmpty() && getLevel(enchantment, itemStack) > 0) {
                list.add(entry);
            }
        }

        return list.isEmpty() ? null : list.get(livingEntity.getRandom().nextInt(list.size()));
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
                i = i * 4 / 5 + 1;
                list2 = getAvailableEnchantmentEntries(i, itemStack, bl);

                for (EnchantmentEntry enchantmentEntry : list) {
                    removeIncompatibleEnchantmentEntries(list2, enchantmentEntry);
                }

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

        for (Enchantment enchantment : Registry.ENCHANTMENT) {
            if ((!enchantment.isTreasure() || bl) && (enchantment.category.canEnchant(item) || bl2)) {
                for (int j = enchantment.getMaxLevel(); j > enchantment.getMinLevel() - 1; j--) {
                    if (i >= enchantment.getMinXpRequirement(j)) {
                        list.add(new EnchantmentEntry(enchantment, j));
                        break;
                    }
                }
            }
        }

        return list;
    }

    @FunctionalInterface
    interface AttackModifier {
        void accept(Enchantment enchantment, int i);
    }
}

