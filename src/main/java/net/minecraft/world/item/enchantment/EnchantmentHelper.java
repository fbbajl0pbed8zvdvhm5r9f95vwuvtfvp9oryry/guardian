package net.minecraft.world.item.enchantment;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;

public class EnchantmentHelper {
    private static final String TAG_ENCH_ID = "id";
    private static final String TAG_ENCH_LEVEL = "lvl";
    private static final float SWIFT_SNEAK_EXTRA_FACTOR = 0.15F;

    public static CompoundTag storeEnchantment(@Nullable ResourceLocation id, int level) {
        CompoundTag compoundTag = new CompoundTag();
        compoundTag.putString("id", String.valueOf(id));
        compoundTag.putShort("lvl", (short)level);
        return compoundTag;
    }

    public static void setEnchantmentLevel(CompoundTag compoundTag, int level) {
        compoundTag.putShort("lvl", (short)level);
    }

    public static int getEnchantmentLevel(CompoundTag compoundTag) {
        return Mth.clamp(compoundTag.getInt("lvl"), 0, 255);
    }

    @Nullable
    public static ResourceLocation getEnchantmentId(CompoundTag compoundTag) {
        return ResourceLocation.tryParse(compoundTag.getString("id"));
    }

    @Nullable
    public static ResourceLocation getEnchantmentId(Enchantment enchantment) {
        return BuiltInRegistries.ENCHANTMENT.getKey(enchantment);
    }

    /**
     * Returns the level of enchantment on the ItemStack passed.
     */
    public static int getItemEnchantmentLevel(Enchantment enchantment, ItemStack stack) {
        if (stack.isEmpty()) {
            return 0;
        }

        ResourceLocation resourceLocation = getEnchantmentId(enchantment);
        ListTag listTag = stack.getEnchantmentTags();

        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag compoundTag = listTag.getCompound(i);
            ResourceLocation resourceLocation2 = getEnchantmentId(compoundTag);
            if (resourceLocation2 != null && resourceLocation2.equals(resourceLocation)) {
                return getEnchantmentLevel(compoundTag);
            }
        }

        return 0;
    }

    /**
     * Return the enchantments for the specified stack.
     */
    public static Map<Enchantment, Integer> getEnchantments(ItemStack stack) {
        ListTag listTag = stack.is(Items.ENCHANTED_BOOK) ? EnchantedBookItem.getEnchantments(stack) : stack.getEnchantmentTags();
        return deserializeEnchantments(listTag);
    }

    public static Map<Enchantment, Integer> deserializeEnchantments(ListTag serialized) {
        Map<Enchantment, Integer> map = Maps.newLinkedHashMap();

        for (int i = 0; i < serialized.size(); i++) {
            CompoundTag compoundTag = serialized.getCompound(i);
            BuiltInRegistries.ENCHANTMENT
                .getOptional(getEnchantmentId(compoundTag))
                .ifPresent(enchantment -> map.put(enchantment, getEnchantmentLevel(compoundTag)));
        }

        return map;
    }

    /**
     * Set the enchantments for the specified stack.
     */
    public static void setEnchantments(Map<Enchantment, Integer> enchantmentsMap, ItemStack stack) {
        ListTag listTag = new ListTag();

        for (Entry<Enchantment, Integer> entry : enchantmentsMap.entrySet()) {
            Enchantment enchantment = entry.getKey();
            if (enchantment != null) {
                int i = entry.getValue();
                listTag.add(storeEnchantment(getEnchantmentId(enchantment), i));
                if (stack.is(Items.ENCHANTED_BOOK)) {
                    EnchantedBookItem.addEnchantment(stack, new EnchantmentInstance(enchantment, i));
                }
            }
        }

        if (listTag.isEmpty()) {
            stack.removeTagKey("Enchantments");
        } else if (!stack.is(Items.ENCHANTED_BOOK)) {
            stack.addTagElement("Enchantments", listTag);
        }
    }

    /**
     * Executes the enchantment modifier on the ItemStack passed.
     */
    private static void runIterationOnItem(EnchantmentHelper.EnchantmentVisitor visitor, ItemStack stack) {
        if (!stack.isEmpty()) {
            ListTag listTag = stack.getEnchantmentTags();

            for (int i = 0; i < listTag.size(); i++) {
                CompoundTag compoundTag = listTag.getCompound(i);
                BuiltInRegistries.ENCHANTMENT
                    .getOptional(getEnchantmentId(compoundTag))
                    .ifPresent(enchantment -> visitor.accept(enchantment, getEnchantmentLevel(compoundTag)));
            }
        }
    }

    /**
     * Executes the enchantment modifier on the array of ItemStack passed.
     */
    private static void runIterationOnInventory(EnchantmentHelper.EnchantmentVisitor visitor, Iterable<ItemStack> stacks) {
        for (ItemStack itemStack : stacks) {
            runIterationOnItem(visitor, itemStack);
        }
    }

    /**
     * Returns the modifier of protection enchantments on armors equipped on player.
     */
    public static int getDamageProtection(Iterable<ItemStack> stacks, DamageSource source) {
        MutableInt mutableInt = new MutableInt();
        runIterationOnInventory((enchantment, level) -> mutableInt.add(enchantment.getDamageProtection(level, source)), stacks);
        return mutableInt.intValue();
    }

    public static float getDamageBonus(ItemStack stack, MobType creatureAttribute) {
        MutableFloat mutableFloat = new MutableFloat();
        runIterationOnItem((enchantment, level) -> mutableFloat.add(enchantment.getDamageBonus(level, creatureAttribute)), stack);
        return mutableFloat.floatValue();
    }

    public static float getSweepingDamageRatio(LivingEntity entity) {
        int i = getEnchantmentLevel(Enchantments.SWEEPING_EDGE, entity);
        return i > 0 ? SweepingEdgeEnchantment.getSweepingDamageRatio(i) : 0.0F;
    }

    public static void doPostHurtEffects(LivingEntity target, Entity attacker) {
        EnchantmentHelper.EnchantmentVisitor enchantmentVisitor = (enchantment, level) -> enchantment.doPostHurt(target, attacker, level);
        if (target != null) {
            runIterationOnInventory(enchantmentVisitor, target.getAllSlots());
        }

        if (attacker instanceof Player) {
            runIterationOnItem(enchantmentVisitor, target.getMainHandItem());
        }
    }

    public static void doPostDamageEffects(LivingEntity attacker, Entity target) {
        EnchantmentHelper.EnchantmentVisitor enchantmentVisitor = (enchantment, level) -> enchantment.doPostAttack(attacker, target, level);
        if (attacker != null) {
            runIterationOnInventory(enchantmentVisitor, attacker.getAllSlots());
        }

        if (attacker instanceof Player) {
            runIterationOnItem(enchantmentVisitor, attacker.getMainHandItem());
        }
    }

    public static int getEnchantmentLevel(Enchantment enchantment, LivingEntity entity) {
        Iterable<ItemStack> iterable = enchantment.getSlotItems(entity).values();
        if (iterable == null) {
            return 0;
        }

        int i = 0;

        for (ItemStack itemStack : iterable) {
            int j = getItemEnchantmentLevel(enchantment, itemStack);
            if (j > i) {
                i = j;
            }
        }

        return i;
    }

    public static float getSneakingSpeedBonus(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.SWIFT_SNEAK, entity) * 0.15F;
    }

    /**
     * Returns the Knockback modifier of the enchantment on the players held item.
     */
    public static int getKnockbackBonus(LivingEntity player) {
        return getEnchantmentLevel(Enchantments.KNOCKBACK, player);
    }

    /**
     * Returns the fire aspect modifier of the players held item.
     */
    public static int getFireAspect(LivingEntity player) {
        return getEnchantmentLevel(Enchantments.FIRE_ASPECT, player);
    }

    public static int getRespiration(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.RESPIRATION, entity);
    }

    public static int getDepthStrider(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.DEPTH_STRIDER, entity);
    }

    public static int getBlockEfficiency(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.BLOCK_EFFICIENCY, entity);
    }

    public static int getFishingLuckBonus(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.FISHING_LUCK, stack);
    }

    public static int getFishingSpeedBonus(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.FISHING_SPEED, stack);
    }

    public static int getMobLooting(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.MOB_LOOTING, entity);
    }

    public static boolean hasAquaAffinity(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.AQUA_AFFINITY, entity) > 0;
    }

    /**
     * Checks if the player has any armor enchanted with the frost walker enchantment.
     * @return If player has equipment with frost walker
     */
    public static boolean hasFrostWalker(LivingEntity player) {
        return getEnchantmentLevel(Enchantments.FROST_WALKER, player) > 0;
    }

    public static boolean hasSoulSpeed(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.SOUL_SPEED, entity) > 0;
    }

    public static boolean hasBindingCurse(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.BINDING_CURSE, stack) > 0;
    }

    public static boolean hasVanishingCurse(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.VANISHING_CURSE, stack) > 0;
    }

    public static boolean hasSilkTouch(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.SILK_TOUCH, stack) > 0;
    }

    public static int getLoyalty(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.LOYALTY, stack);
    }

    public static int getRiptide(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.RIPTIDE, stack);
    }

    public static boolean hasChanneling(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.CHANNELING, stack) > 0;
    }

    /**
     * Gets an item with a specified enchantment from a living entity. If there are more than one valid items a random one will be returned.
     */
    @Nullable
    public static Entry<EquipmentSlot, ItemStack> getRandomItemWith(Enchantment targetEnchantment, LivingEntity entity) {
        return getRandomItemWith(targetEnchantment, entity, stack -> true);
    }

    @Nullable
    public static Entry<EquipmentSlot, ItemStack> getRandomItemWith(Enchantment enchantment, LivingEntity livingEntity, Predicate<ItemStack> stackCondition) {
        Map<EquipmentSlot, ItemStack> map = enchantment.getSlotItems(livingEntity);
        if (map.isEmpty()) {
            return null;
        }

        List<Entry<EquipmentSlot, ItemStack>> list = Lists.newArrayList();

        for (Entry<EquipmentSlot, ItemStack> entry : map.entrySet()) {
            ItemStack itemStack = entry.getValue();
            if (!itemStack.isEmpty() && getItemEnchantmentLevel(enchantment, itemStack) > 0 && stackCondition.test(itemStack)) {
                list.add(entry);
            }
        }

        return list.isEmpty() ? null : list.get(livingEntity.getRandom().nextInt(list.size()));
    }

    /**
     * Returns the enchantability of itemstack, using a separate calculation for each enchantNum (0, 1 or 2), cutting to the max enchantability power of the table, which is locked to a max of 15.
     */
    public static int getEnchantmentCost(RandomSource random, int enchantNum, int power, ItemStack stack) {
        Item item = stack.getItem();
        int i = item.getEnchantmentValue();
        if (i <= 0) {
            return 0;
        }

        if (power > 15) {
            power = 15;
        }

        int j = random.nextInt(8) + 1 + (power >> 1) + random.nextInt(power + 1);
        if (enchantNum == 0) {
            return Math.max(j / 3, 1);
        } else {
            return enchantNum == 1 ? j * 2 / 3 + 1 : Math.max(j, power * 2);
        }
    }

    /**
     * Applies a random enchantment to the specified item.
     */
    public static ItemStack enchantItem(RandomSource random, ItemStack stack, int level, boolean allowTreasure) {
        List<EnchantmentInstance> list = selectEnchantment(random, stack, level, allowTreasure);
        boolean bl = stack.is(Items.BOOK);
        if (bl) {
            stack = new ItemStack(Items.ENCHANTED_BOOK);
        }

        for (EnchantmentInstance enchantmentInstance : list) {
            if (bl) {
                EnchantedBookItem.addEnchantment(stack, enchantmentInstance);
            } else {
                stack.enchant(enchantmentInstance.enchantment, enchantmentInstance.level);
            }
        }

        return stack;
    }

    /**
     * Create a list of random EnchantmentData (enchantments) that can be added together to the ItemStack, the 3rd parameter is the total enchantability level.
     */
    public static List<EnchantmentInstance> selectEnchantment(RandomSource random, ItemStack itemStack, int level, boolean allowTreasure) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        Item item = itemStack.getItem();
        int i = item.getEnchantmentValue();
        if (i <= 0) {
            return list;
        }

        level += 1 + random.nextInt(i / 4 + 1) + random.nextInt(i / 4 + 1);
        float f = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        level = Mth.clamp(Math.round(level + level * f), 1, Integer.MAX_VALUE);
        List<EnchantmentInstance> list2 = getAvailableEnchantmentResults(level, itemStack, allowTreasure);
        if (!list2.isEmpty()) {
            WeightedRandom.getRandomItem(random, list2).ifPresent(list::add);

            while (random.nextInt(50) <= level) {
                if (!list.isEmpty()) {
                    filterCompatibleEnchantments(list2, Util.lastOf(list));
                }

                if (list2.isEmpty()) {
                    break;
                }

                WeightedRandom.getRandomItem(random, list2).ifPresent(list::add);
                level /= 2;
            }
        }

        return list;
    }

    public static void filterCompatibleEnchantments(List<EnchantmentInstance> dataList, EnchantmentInstance data) {
        Iterator<EnchantmentInstance> iterator = dataList.iterator();

        while (iterator.hasNext()) {
            if (!data.enchantment.isCompatibleWith(iterator.next().enchantment)) {
                iterator.remove();
            }
        }
    }

    public static boolean isEnchantmentCompatible(Collection<Enchantment> enchantments, Enchantment enchantment) {
        for (Enchantment enchantment2 : enchantments) {
            if (!enchantment2.isCompatibleWith(enchantment)) {
                return false;
            }
        }

        return true;
    }

    public static List<EnchantmentInstance> getAvailableEnchantmentResults(int level, ItemStack stack, boolean allowTreasure) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        Item item = stack.getItem();
        boolean bl = stack.is(Items.BOOK);

        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if ((!enchantment.isTreasureOnly() || allowTreasure) && enchantment.isDiscoverable() && (enchantment.category.canEnchant(item) || bl)) {
                for (int i = enchantment.getMaxLevel(); i > enchantment.getMinLevel() - 1; i--) {
                    if (level >= enchantment.getMinCost(i) && level <= enchantment.getMaxCost(i)) {
                        list.add(new EnchantmentInstance(enchantment, i));
                        break;
                    }
                }
            }
        }

        return list;
    }

    @FunctionalInterface
    interface EnchantmentVisitor {
        void accept(Enchantment enchantment, int level);
    }
}

