package net.minecraft.world.item.enchantment;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.ItemStack;

public class DamageEnchantment extends Enchantment {
    public static final int ALL = 0;
    public static final int UNDEAD = 1;
    public static final int ARTHROPODS = 2;
    private static final String[] NAMES = new String[]{"all", "undead", "arthropods"};
    private static final int[] MIN_COST = new int[]{1, 5, 5};
    private static final int[] LEVEL_COST = new int[]{11, 8, 8};
    private static final int[] LEVEL_COST_SPAN = new int[]{20, 20, 20};
    public final int type;

    public DamageEnchantment(Enchantment.Rarity rarity, int type, EquipmentSlot... applicableSlots) {
        super(rarity, EnchantmentCategory.WEAPON, applicableSlots);
        this.type = type;
    }

    /**
     * Returns the minimal value of enchantability needed on the enchantment level passed.
     */
    @Override
    public int getMinCost(int enchantmentLevel) {
        return MIN_COST[this.type] + (enchantmentLevel - 1) * LEVEL_COST[this.type];
    }

    @Override
    public int getMaxCost(int enchantmentLevel) {
        return this.getMinCost(enchantmentLevel) + LEVEL_COST_SPAN[this.type];
    }

    /**
     * Returns the maximum level that the enchantment can have.
     */
    @Override
    public int getMaxLevel() {
        return 5;
    }

    /**
     * Calculates the additional damage that will be dealt by an item with this enchantment. This alternative to calcModifierDamage is sensitive to the targets EnumCreatureAttribute.
     * 
     * @param level The level of the enchantment being used.
     */
    @Override
    public float getDamageBonus(int level, MobType creatureType) {
        if (this.type == 0) {
            return 1.0F + Math.max(0, level - 1) * 0.5F;
        } else if (this.type == 1 && creatureType == MobType.UNDEAD) {
            return level * 2.5F;
        } else {
            return this.type == 2 && creatureType == MobType.ARTHROPOD ? level * 2.5F : 0.0F;
        }
    }

    /**
     * Determines if the enchantment passed can be applyied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        return !(ench instanceof DamageEnchantment);
    }

    /**
     * Determines if this enchantment can be applied to a specific ItemStack.
     * 
     * @param stack The ItemStack to test.
     */
    @Override
    public boolean canEnchant(ItemStack stack) {
        return stack.getItem() instanceof AxeItem ? true : super.canEnchant(stack);
    }

    /**
     * Called whenever a mob is damaged with an item that has this enchantment on it.
     * 
     * @param user The user of the enchantment.
     * @param target The entity being attacked.
     * @param level The level of the enchantment.
     */
    @Override
    public void doPostAttack(LivingEntity user, Entity target, int level) {
        if (target instanceof LivingEntity livingEntity && this.type == 2 && level > 0 && livingEntity.getMobType() == MobType.ARTHROPOD) {
            int i = 20 + user.getRandom().nextInt(10 * level);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, i, 3));
        }
    }
}

