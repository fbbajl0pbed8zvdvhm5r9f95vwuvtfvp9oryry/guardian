package net.minecraft.entity.ai.goal;

import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.projectile.SnowballEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ProjectileAttackGoal extends Goal {
    World world;
    MobEntity mob;
    MobEntity target;
    int ticksUntilNextAttack = 0;
    float speed;
    int seenTargetTicks = 0;
    int projectileType;
    int cooldown;

    public ProjectileAttackGoal(MobEntity var1, float var2, int var3, int var4) {
        this.mob = var1;
        this.world = var1.world;
        this.speed = var2;
        this.projectileType = var3;
        this.cooldown = var4;
        this.setControls(3);
    }

    @Override
    public boolean canStart() {
        MobEntity var1 = this.mob.getAttackTarget();
        if (var1 == null) {
            return false;
        }

        this.target = var1;
        return true;
    }

    @Override
    public boolean shouldContinue() {
        return this.canStart() || !this.mob.getPathNavigation().isDone();
    }

    @Override
    public void stop() {
        this.target = null;
    }

    @Override
    public void tick() {
        double var1 = 100.0;
        double var3 = this.mob.squaredDistanceTo(this.target.x, this.target.shape.minY, this.target.z);
        boolean var5 = this.mob.getVisibilityCache().canSee(this.target);
        if (var5) {
            this.seenTargetTicks++;
        } else {
            this.seenTargetTicks = 0;
        }

        if (!(var3 > var1) && this.seenTargetTicks >= 20) {
            this.mob.getPathNavigation().stop();
        } else {
            this.mob.getPathNavigation().moveTo(this.target, this.speed);
        }

        this.mob.getLookControl().setLookatValues(this.target, 30.0F, 30.0F);
        this.ticksUntilNextAttack = Math.max(this.ticksUntilNextAttack - 1, 0);
        if (this.ticksUntilNextAttack <= 0) {
            if (!(var3 > var1) && var5) {
                this.shootProjectile();
                this.ticksUntilNextAttack = this.cooldown;
            }
        }
    }

    private void shootProjectile() {
        if (this.projectileType == 1) {
            ArrowEntity var1 = new ArrowEntity(this.world, this.mob, this.target, 1.6F, 12.0F);
            int var2 = EnchantmentHelper.getLevel(Enchantment.POWER.id, this.mob.getDisplayItemInHand());
            int var3 = EnchantmentHelper.getLevel(Enchantment.PUNCH.id, this.mob.getDisplayItemInHand());
            if (var2 > 0) {
                var1.setDamage(var1.getDamage() + var2 * 0.5 + 0.5);
            }

            if (var3 > 0) {
                var1.setPunchLevel(var3);
            }

            if (EnchantmentHelper.getLevel(Enchantment.FLAME.id, this.mob.getDisplayItemInHand()) > 0) {
                var1.setOnFireFor(100);
            }

            this.world.playSound(this.mob, "random.bow", 1.0F, 1.0F / (this.mob.getRandom().nextFloat() * 0.4F + 0.8F));
            this.world.addEntity(var1);
        } else if (this.projectileType == 2) {
            SnowballEntity var9 = new SnowballEntity(this.world, this.mob);
            double var10 = this.target.x - this.mob.x;
            double var4 = this.target.y + this.target.getEyeHeight() - 1.1F - var9.y;
            double var6 = this.target.z - this.mob.z;
            float var8 = MathHelper.sqrt(var10 * var10 + var6 * var6) * 0.2F;
            var9.thrown(var10, var4 + var8, var6, 1.6F, 12.0F);
            this.world.playSound(this.mob, "random.bow", 1.0F, 1.0F / (this.mob.getRandom().nextFloat() * 0.4F + 0.8F));
            this.world.addEntity(var9);
        }
    }
}

