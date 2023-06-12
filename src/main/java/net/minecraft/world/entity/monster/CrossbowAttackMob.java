package net.minecraft.world.entity.monster;

import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

public interface CrossbowAttackMob extends RangedAttackMob {
    void setChargingCrossbow(boolean chargingCrossbow);

    void shootCrossbowProjectile(LivingEntity target, ItemStack crossbowStack, Projectile projectile, float projectileAngle);

    /**
     * Gets the active target the Task system uses for tracking
     */
    @Nullable
    LivingEntity getTarget();

    void onCrossbowAttackPerformed();

    default void performCrossbowAttack(LivingEntity user, float velocity) {
        InteractionHand interactionHand = ProjectileUtil.getWeaponHoldingHand(user, Items.CROSSBOW);
        ItemStack itemStack = user.getItemInHand(interactionHand);
        if (user.isHolding(Items.CROSSBOW)) {
            CrossbowItem.performShooting(user.level(), user, interactionHand, itemStack, velocity, 14 - user.level().getDifficulty().getId() * 4);
        }

        this.onCrossbowAttackPerformed();
    }

    default void shootCrossbowProjectile(LivingEntity user, LivingEntity target, Projectile projectile, float projectileAngle, float velocity) {
        double d = target.getX() - user.getX();
        double e = target.getZ() - user.getZ();
        double f = Math.sqrt(d * d + e * e);
        double g = target.getY(0.3333333333333333) - projectile.getY() + f * 0.2F;
        Vector3f vector3f = this.getProjectileShotVector(user, new Vec3(d, g, e), projectileAngle);
        projectile.shoot(vector3f.x(), vector3f.y(), vector3f.z(), velocity, 14 - user.level().getDifficulty().getId() * 4);
        user.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F / (user.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    default Vector3f getProjectileShotVector(LivingEntity user, Vec3 vectorTowardsTarget, float projectileAngle) {
        Vector3f vector3f = vectorTowardsTarget.toVector3f().normalize();
        Vector3f vector3f2 = new Vector3f(vector3f).cross(new Vector3f(0.0F, 1.0F, 0.0F));
        if (vector3f2.lengthSquared() <= 1.0E-7) {
            Vec3 vec3 = user.getUpVector(1.0F);
            vector3f2 = new Vector3f(vector3f).cross(vec3.toVector3f());
        }

        Vector3f vector3f3 = new Vector3f(vector3f).rotateAxis((float) (Math.PI / 2), vector3f2.x, vector3f2.y, vector3f2.z);
        return new Vector3f(vector3f).rotateAxis(projectileAngle * (float) (Math.PI / 180.0), vector3f3.x, vector3f3.y, vector3f3.z);
    }
}

