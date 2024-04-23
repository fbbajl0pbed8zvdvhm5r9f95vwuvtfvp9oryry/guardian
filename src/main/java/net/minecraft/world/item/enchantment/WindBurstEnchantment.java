package net.minecraft.world.item.enchantment;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.windcharge.AbstractWindCharge;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;

public class WindBurstEnchantment extends Enchantment {
    public WindBurstEnchantment() {
        super(
            Enchantment.definition(
                ItemTags.MACE_ENCHANTABLE,
                2,
                3,
                Enchantment.dynamicCost(15, 9),
                Enchantment.dynamicCost(65, 9),
                4,
                FeatureFlagSet.of(FeatureFlags.UPDATE_1_21),
                EquipmentSlot.MAINHAND
            )
        );
    }

    @Override
    public void doPostItemStackHurt(LivingEntity attacker, Entity target, int level) {
        float f = 0.25F + 0.25F * level;
        attacker.level()
            .explode(
                null,
                null,
                new WindBurstEnchantment.WindBurstEnchantmentDamageCalculator(f),
                attacker.getX(),
                attacker.getY(),
                attacker.getZ(),
                3.5F,
                false,
                Level.ExplosionInteraction.BLOW,
                ParticleTypes.GUST_EMITTER_SMALL,
                ParticleTypes.GUST_EMITTER_LARGE,
                SoundEvents.WIND_CHARGE_BURST
            );
    }

    /**
     * Checks if the enchantment can be traded by NPCs like villagers.
     * @return Whether this enchantment can be traded.
     */
    @Override
    public boolean isTradeable() {
        return false;
    }

    /**
     * Checks if the enchantment can be discovered by game mechanics which pull random enchantments from the enchantment registry.
     * @return Whether the enchantment can be discovered.
     */
    @Override
    public boolean isDiscoverable() {
        return false;
    }

    static final class WindBurstEnchantmentDamageCalculator extends AbstractWindCharge.WindChargeDamageCalculator {
        private final float knockBackPower;

        public WindBurstEnchantmentDamageCalculator(float knockbackPower) {
            this.knockBackPower = knockbackPower;
        }

        @Override
        public float getKnockbackMultiplier(Entity entity) {
            boolean bl = entity instanceof Player player && player.getAbilities().flying;
            return !bl ? this.knockBackPower : 0.0F;
        }
    }
}

