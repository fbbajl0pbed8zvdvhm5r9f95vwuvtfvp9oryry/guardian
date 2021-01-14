package net.minecraft.world.entity.monster;

import com.mojang.math.Quaternion;
import com.mojang.math.Vector3f;
import javax.annotation.Nullable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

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
            CrossbowItem.performShooting(user.level, user, interactionHand, itemStack, velocity, 14 - user.level.getDifficulty().getId() * 4);
        }

        this.onCrossbowAttackPerformed();
    }

    default void shootCrossbowProjectile(LivingEntity user, LivingEntity target, Projectile projectile, float projectileAngle, float velocity) {
        Entity entity = projectile;
        double d = target.getX() - user.getX();
        double e = target.getZ() - user.getZ();
        double f = Mth.sqrt(d * d + e * e);
        double g = target.getY(0.3333333333333333) - entity.getY() + f * 0.2F;
        Vector3f vector3f = this.getProjectileShotVector(user, new Vec3(d, g, e), projectileAngle);
        projectile.shoot(vector3f.x(), vector3f.y(), vector3f.z(), velocity, 14 - user.level.getDifficulty().getId() * 4);
        user.playSound(SoundEvents.CROSSBOW_SHOOT, 1.0F, 1.0F / (user.getRandom().nextFloat() * 0.4F + 0.8F));
    }

    default Vector3f getProjectileShotVector(LivingEntity user, Vec3 vectorTowardTarget, float projectileAngle) {
        Vec3 vec3 = vectorTowardTarget.normalize();
        Vec3 vec32 = vec3.cross(new Vec3(0.0, 1.0, 0.0));
        if (vec32.lengthSqr() <= 1.0E-7) {
            vec32 = vec3.cross(user.getUpVector(1.0F));
        }

        Quaternion quaternion = new Quaternion(new Vector3f(vec32), 90.0F, true);
        Vector3f vector3f = new Vector3f(vec3);
        vector3f.transform(quaternion);
        Quaternion quaternion2 = new Quaternion(vector3f, projectileAngle, true);
        Vector3f vector3f2 = new Vector3f(vec3);
        vector3f2.transform(quaternion2);
        return vector3f2;
    }
}

