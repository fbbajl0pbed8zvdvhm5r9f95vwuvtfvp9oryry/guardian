package net.minecraft.world.item.enchantment;

import java.util.Map.Entry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

public class ThornsEnchantment extends Enchantment {
    private static final float CHANCE_PER_LEVEL = 0.15F;

    public ThornsEnchantment(Enchantment.EnchantmentDefinition definition) {
        super(definition);
    }

    /**
     * Whenever an entity that has this enchantment on one of its associated items is damaged this method will be called.
     * 
     * @param user The target with the enchantment.
     * @param attacker The entity that attacked the target.
     * @param level The level of the enchantment.
     */
    @Override
    public void doPostHurt(LivingEntity user, Entity attacker, int level) {
        RandomSource randomSource = user.getRandom();
        Entry<EquipmentSlot, ItemStack> entry = EnchantmentHelper.getRandomItemWith(Enchantments.THORNS, user);
        if (shouldHit(level, randomSource)) {
            if (attacker != null) {
                attacker.hurt(user.damageSources().thorns(user), getDamage(level, randomSource));
            }

            if (entry != null) {
                entry.getValue().hurtAndBreak(2, user, entry.getKey());
            }
        }
    }

    public static boolean shouldHit(int level, RandomSource random) {
        return level <= 0 ? false : random.nextFloat() < 0.15F * level;
    }

    public static int getDamage(int level, RandomSource random) {
        return level > 10 ? level - 10 : 1 + random.nextInt(4);
    }
}

