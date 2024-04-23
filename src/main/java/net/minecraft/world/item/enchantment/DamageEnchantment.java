package net.minecraft.world.item.enchantment;

import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;

public class DamageEnchantment extends Enchantment {
    private final Optional<TagKey<EntityType<?>>> targets;

    public DamageEnchantment(Enchantment.EnchantmentDefinition definition, Optional<TagKey<EntityType<?>>> targets) {
        super(definition);
        this.targets = targets;
    }

    @Override
    public float getDamageBonus(int level, @Nullable EntityType<?> creatureType) {
        if (this.targets.isEmpty()) {
            return 1.0F + Math.max(0, level - 1) * 0.5F;
        } else {
            return creatureType != null && creatureType.is(this.targets.get()) ? level * 2.5F : 0.0F;
        }
    }

    /**
     * Determines if the enchantment passed can be applied together with this enchantment.
     * 
     * @param ench The other enchantment to test compatibility with.
     */
    @Override
    public boolean checkCompatibility(Enchantment ench) {
        return !(ench instanceof DamageEnchantment);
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
        if (this.targets.isPresent()
            && target instanceof LivingEntity livingEntity
            && this.targets.get() == EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS
            && level > 0
            && livingEntity.getType().is(this.targets.get())) {
            int i = 20 + user.getRandom().nextInt(10 * level);
            livingEntity.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, i, 3));
        }
    }
}

