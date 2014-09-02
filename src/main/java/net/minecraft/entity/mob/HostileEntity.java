package net.minecraft.entity.mob;

import net.minecraft.class_4992;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.PathAwareEntity;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public abstract class HostileEntity extends PathAwareEntity implements Monster {
    protected final Goal field_22424 = new FleeEntityGoal(this, new class_4992(this), 4.0F, 1.0, 2.0);

    public HostileEntity(World var1) {
        super(var1);
        this.experiencePoints = 5;
    }

    @Override
    public void tickMovement() {
        this.tickHandSwing();
        float var1 = this.getBrightnessAtEyes(1.0F);
        if (var1 > 0.5F) {
            this.despawnCounter += 2;
        }

        super.tickMovement();
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.world.isClient && this.world.getGlobalDifficulty() == Difficulty.PEACEFUL) {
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
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        } else if (super.damage(var1, var2)) {
            Entity var3 = var1.getAttacker();
            return this.rider != var3 && this.vehicle != var3 ? true : true;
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
    public boolean tryAttack(Entity var1) {
        float var2 = (float)this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).getValue();
        int var3 = 0;
        if (var1 instanceof LivingEntity) {
            var2 += EnchantmentHelper.getAttackDamage(this.getStackInHand(), ((LivingEntity)var1).getGroup());
            var3 += EnchantmentHelper.getKnockback(this);
        }

        boolean var4 = var1.damage(DamageSource.mob(this), var2);
        if (var4) {
            if (var3 > 0) {
                var1.addVelocity(
                    -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F, 0.1, MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F
                );
                this.velocityX *= 0.6;
                this.velocityZ *= 0.6;
            }

            int var5 = EnchantmentHelper.getFireAspect(this);
            if (var5 > 0) {
                var1.setOnFireFor(var5 * 4);
            }

            this.dealDamage(this, var1);
        }

        return var4;
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return 0.5F - this.world.getBrightness(var1);
    }

    protected boolean method_3087() {
        BlockPos var1 = new BlockPos(this.x, this.getBoundingBox().minY, this.z);
        if (this.world.getLightAtPos(LightType.SKY, var1) > this.random.nextInt(32)) {
            return false;
        }

        int var2 = this.world.getLightLevelWithNeighbours(var1);
        if (this.world.isThundering()) {
            int var3 = this.world.getAmbientDarkness();
            this.world.setAmbientDarkness(10);
            var2 = this.world.getLightLevelWithNeighbours(var1);
            this.world.setAmbientDarkness(var3);
        }

        return var2 <= this.random.nextInt(8);
    }

    @Override
    public boolean canSpawn() {
        return this.world.getGlobalDifficulty() != Difficulty.PEACEFUL && this.method_3087() && super.canSpawn();
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.getAttributeContainer().register(EntityAttributes.GENERIC_ATTACK_DAMAGE);
    }

    @Override
    protected boolean shouldDropXp() {
        return true;
    }
}

