package net.minecraft.entity.living.mob.monster;

import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public abstract class MonsterEntity extends PathFinderMobEntity implements Monster {
    public MonsterEntity(World var1) {
        super(var1);
        this.xpDrop = 5;
    }

    @Override
    public void mobTick() {
        this.updateArmSwing();
        float var1 = this.getBrightness(1.0F);
        if (var1 > 0.5F) {
            this.farFromPlayerTicks += 2;
        }

        super.mobTick();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isMultiplayer && this.world.difficulty == Difficulty.PEACEFUL) {
            this.remove();
        }
    }

    @Override
    protected String getSwimSound() {
        return "game.hostile.swim";
    }

    @Override
    protected String getSplashSound() {
        return "game.hostile.swim.splash";
    }

    @Override
    protected Entity findTarget() {
        PlayerEntity var1 = this.world.getNearestPlayerToAttack(this, 16.0);
        return var1 != null && this.canSee(var1) ? var1 : null;
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        if (super.takeDamage(var1, var2)) {
            Entity var3 = var1.getAttacker();
            if (this.rider != var3 && this.vehicle != var3) {
                if (var3 != this) {
                    this.walkTarget = var3;
                }

                return true;
            } else {
                return true;
            }
        } else {
            return false;
        }
    }

    @Override
    protected String getHurtSound() {
        return "game.hostile.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "game.hostile.die";
    }

    @Override
    protected String getFallSound(int var1) {
        return var1 > 4 ? "game.hostile.hurt.fall.big" : "game.hostile.hurt.fall.small";
    }

    @Override
    public boolean tryDamage(Entity var1) {
        float var2 = (float)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
        int var3 = 0;
        if (var1 instanceof LivingEntity) {
            var2 += EnchantmentHelper.modifyDamage(this, (LivingEntity)var1);
            var3 += EnchantmentHelper.getKnockbackLevel(this, (LivingEntity)var1);
        }

        boolean var4 = var1.takeDamage(DamageSource.mob(this), var2);
        if (var4) {
            if (var3 > 0) {
                var1.addVelocity(
                    -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F, 0.1, MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F
                );
                this.velocityX *= 0.6;
                this.velocityZ *= 0.6;
            }

            int var5 = EnchantmentHelper.getFireAspectLevel(this);
            if (var5 > 0) {
                var1.setOnFireFor(var5 * 4);
            }

            if (var1 instanceof LivingEntity) {
                EnchantmentHelper.applyProtectionWildcard((LivingEntity)var1, this);
            }

            EnchantmentHelper.applyDamageWildcard(this, var1);
        }

        return var4;
    }

    @Override
    protected void targetInSight(Entity var1, float var2) {
        if (this.attackTimer <= 0 && var2 < 2.0F && var1.shape.maxY > this.shape.minY && var1.shape.minY < this.shape.maxY) {
            this.attackTimer = 20;
            this.tryDamage(var1);
        }
    }

    @Override
    public float getPathfindingFavor(int var1, int var2, int var3) {
        return 0.5F - this.world.getBrightness(var1, var2, var3);
    }

    protected boolean canSpawnAtLightLevel() {
        int var1 = MathHelper.floor(this.x);
        int var2 = MathHelper.floor(this.shape.minY);
        int var3 = MathHelper.floor(this.z);
        if (this.world.getLight(LightType.SKY, var1, var2, var3) > this.random.nextInt(32)) {
            return false;
        }

        int var4 = this.world.getRawBrightness(var1, var2, var3);
        if (this.world.isThundering()) {
            int var5 = this.world.ambientDarkness;
            this.world.ambientDarkness = 10;
            var4 = this.world.getRawBrightness(var1, var2, var3);
            this.world.ambientDarkness = var5;
        }

        return var4 <= this.random.nextInt(8);
    }

    @Override
    public boolean canSpawn() {
        return this.world.difficulty != Difficulty.PEACEFUL && this.canSpawnAtLightLevel() && super.canSpawn();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
    }

    @Override
    protected boolean isGrownUp() {
        return true;
    }
}

