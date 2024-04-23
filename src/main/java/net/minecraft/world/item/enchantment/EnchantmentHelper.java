package net.minecraft.world.item.enchantment;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2IntMap.Entry;
import java.util.Collection;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.random.WeightedRandom;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.apache.commons.lang3.mutable.MutableFloat;
import org.apache.commons.lang3.mutable.MutableInt;

public class EnchantmentHelper {
    private static final float SWIFT_SNEAK_EXTRA_FACTOR = 0.15F;

    /**
     * Returns the level of enchantment on the ItemStack passed.
     */
    public static int getItemEnchantmentLevel(Enchantment enchantment, ItemStack stack) {
        ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        return itemEnchantments.getLevel(enchantment);
    }

    public static ItemEnchantments updateEnchantments(ItemStack stack, Consumer<ItemEnchantments.Mutable> updater) {
        DataComponentType<ItemEnchantments> dataComponentType = getComponentType(stack);
        ItemEnchantments itemEnchantments = stack.get(dataComponentType);
        if (itemEnchantments == null) {
            return ItemEnchantments.EMPTY;
        }

        ItemEnchantments.Mutable mutable = new ItemEnchantments.Mutable(itemEnchantments);
        updater.accept(mutable);
        ItemEnchantments itemEnchantments2 = mutable.toImmutable();
        stack.set(dataComponentType, itemEnchantments2);
        return itemEnchantments2;
    }

    public static boolean canStoreEnchantments(ItemStack stack) {
        return stack.has(getComponentType(stack));
    }

    public static void setEnchantments(ItemStack stack, ItemEnchantments enchantments) {
        stack.set(getComponentType(stack), enchantments);
    }

    public static ItemEnchantments getEnchantmentsForCrafting(ItemStack stack) {
        return stack.getOrDefault(getComponentType(stack), ItemEnchantments.EMPTY);
    }

    private static DataComponentType<ItemEnchantments> getComponentType(ItemStack stack) {
        return stack.is(Items.ENCHANTED_BOOK) ? DataComponents.STORED_ENCHANTMENTS : DataComponents.ENCHANTMENTS;
    }

    public static boolean hasAnyEnchantments(ItemStack stack) {
        return !stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty()
            || !stack.getOrDefault(DataComponents.STORED_ENCHANTMENTS, ItemEnchantments.EMPTY).isEmpty();
    }

    public static float getSweepingDamageRatio(int enchantmentLevel) {
        return 1.0F - 1.0F / (enchantmentLevel + 1);
    }

    /**
     * Executes the enchantment modifier on the ItemStack passed.
     */
    private static void runIterationOnItem(EnchantmentHelper.EnchantmentVisitor visitor, ItemStack stack) {
        ItemEnchantments itemEnchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        for (Entry<Holder<Enchantment>> entry : itemEnchantments.entrySet()) {
            visitor.accept(entry.getKey().value(), entry.getIntValue());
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
        runIterationOnInventory((enchantment, i) -> mutableInt.add(enchantment.getDamageProtection(i, source)), stacks);
        return mutableInt.intValue();
    }

    public static float getDamageBonus(ItemStack stack, @Nullable EntityType<?> entityType) {
        MutableFloat mutableFloat = new MutableFloat();
        runIterationOnItem((enchantment, i) -> mutableFloat.add(enchantment.getDamageBonus(i, entityType)), stack);
        return mutableFloat.floatValue();
    }

    public static float getSweepingDamageRatio(LivingEntity entity) {
        int i = getEnchantmentLevel(Enchantments.SWEEPING_EDGE, entity);
        return i > 0 ? getSweepingDamageRatio(i) : 0.0F;
    }

    public static float calculateArmorBreach(@Nullable Entity entity, float armorProtection) {
        if (entity instanceof LivingEntity livingEntity) {
            int i = getEnchantmentLevel(Enchantments.BREACH, livingEntity);
            if (i > 0) {
                return BreachEnchantment.calculateArmorBreach(i, armorProtection);
            }
        }

        return armorProtection;
    }

    public static void doPostHurtEffects(LivingEntity target, Entity attacker) {
        EnchantmentHelper.EnchantmentVisitor enchantmentVisitor = (enchantment, i) -> enchantment.doPostHurt(target, attacker, i);
        if (target != null) {
            runIterationOnInventory(enchantmentVisitor, target.getAllSlots());
        }

        if (attacker instanceof Player) {
            runIterationOnItem(enchantmentVisitor, target.getMainHandItem());
        }
    }

    public static void doPostDamageEffects(LivingEntity attacker, Entity target) {
        EnchantmentHelper.EnchantmentVisitor enchantmentVisitor = (enchantment, i) -> enchantment.doPostAttack(attacker, target, i);
        if (attacker != null) {
            runIterationOnInventory(enchantmentVisitor, attacker.getAllSlots());
        }

        if (attacker instanceof Player) {
            runIterationOnItem(enchantmentVisitor, attacker.getMainHandItem());
        }
    }

    public static void doPostItemStackHurtEffects(LivingEntity attacker, Entity target, ItemEnchantments enchantments) {
        for (Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            entry.getKey().value().doPostItemStackHurt(attacker, target, entry.getIntValue());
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
        return getEnchantmentLevel(Enchantments.EFFICIENCY, entity);
    }

    public static int getFishingLuckBonus(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.LUCK_OF_THE_SEA, stack);
    }

    public static int getFishingSpeedBonus(ItemStack stack) {
        return getItemEnchantmentLevel(Enchantments.LURE, stack);
    }

    public static int getMobLooting(LivingEntity entity) {
        return getEnchantmentLevel(Enchantments.LOOTING, entity);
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
    public static java.util.Map.Entry<EquipmentSlot, ItemStack> getRandomItemWith(Enchantment targetEnchantment, LivingEntity entity) {
        return getRandomItemWith(targetEnchantment, entity, itemStack -> true);
    }

    @Nullable
    public static java.util.Map.Entry<EquipmentSlot, ItemStack> getRandomItemWith(
        Enchantment enchantment, LivingEntity livingEntity, Predicate<ItemStack> stackCondition
    ) {
        Map<EquipmentSlot, ItemStack> map = enchantment.getSlotItems(livingEntity);
        if (map.isEmpty()) {
            return null;
        }

        List<java.util.Map.Entry<EquipmentSlot, ItemStack>> list = Lists.newArrayList();

        for (java.util.Map.Entry<EquipmentSlot, ItemStack> entry : map.entrySet()) {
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

    public static ItemStack enchantItem(FeatureFlagSet enabledFeatures, RandomSource random, ItemStack stack, int level, boolean allowTreasure) {
        List<EnchantmentInstance> list = selectEnchantment(enabledFeatures, random, stack, level, allowTreasure);
        if (stack.is(Items.BOOK)) {
            stack = new ItemStack(Items.ENCHANTED_BOOK);
        }

        for (EnchantmentInstance enchantmentInstance : list) {
            stack.enchant(enchantmentInstance.enchantment, enchantmentInstance.level);
        }

        return stack;
    }

    public static List<EnchantmentInstance> selectEnchantment(
        FeatureFlagSet enabledFeatures, RandomSource random, ItemStack stack, int level, boolean allowTreasure
    ) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        Item item = stack.getItem();
        int i = item.getEnchantmentValue();
        if (i <= 0) {
            return list;
        }

        level += 1 + random.nextInt(i / 4 + 1) + random.nextInt(i / 4 + 1);
        float f = (random.nextFloat() + random.nextFloat() - 1.0F) * 0.15F;
        level = Mth.clamp(Math.round(level + level * f), 1, Integer.MAX_VALUE);
        List<EnchantmentInstance> list2 = getAvailableEnchantmentResults(enabledFeatures, level, stack, allowTreasure);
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

    public static boolean isEnchantmentCompatible(Collection<Holder<Enchantment>> enchantments, Enchantment enchantment) {
        for (Holder<Enchantment> holder : enchantments) {
            if (!holder.value().isCompatibleWith(enchantment)) {
                return false;
            }
        }

        return true;
    }

    public static List<EnchantmentInstance> getAvailableEnchantmentResults(FeatureFlagSet enabledFeatures, int level, ItemStack stack, boolean allowTreasure) {
        List<EnchantmentInstance> list = Lists.newArrayList();
        boolean bl = stack.is(Items.BOOK);

        for (Enchantment enchantment : BuiltInRegistries.ENCHANTMENT) {
            if (enchantment.isEnabled(enabledFeatures)
                && (!enchantment.isTreasureOnly() || allowTreasure)
                && enchantment.isDiscoverable()
                && (bl || enchantment.canEnchant(stack) && enchantment.isPrimaryItem(stack))) {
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

