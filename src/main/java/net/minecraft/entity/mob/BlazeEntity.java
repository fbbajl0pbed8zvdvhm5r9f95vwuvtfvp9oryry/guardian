package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2639;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.world.World;

public class BlazeEntity extends HostileEntity {
    private float eyeOffset = 0.5F;
    private int eyeOffsetCooldown;

    public BlazeEntity(World var1) {
        super(var1);
        this.isFireImmune = true;
        this.experiencePoints = 10;
        this.goals.add(4, new class_2639(this));
        this.goals.add(5, new GoToWalkTargetGoal(this, 1.0));
        this.goals.add(7, new WanderAroundGoal(this, 1.0));
        this.goals.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(8, new LookAroundGoal(this));
        this.attackGoals.add(1, new RevengeGoal(this, true));
        this.attackGoals.add(2, new FollowTargetGoal(this, PlayerEntity.class, true));
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(6.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.23F);
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(48.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, new Byte((byte)0));
    }

    @Override
    protected String getAmbientSound() {
        return "mob.blaze.breathe";
    }

    @Override
    protected String getHurtSound() {
        return "mob.blaze.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.blaze.death";
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightmapCoordinates(float var1) {
        return 15728880;
    }

    @Override
    public float getBrightnessAtEyes(float var1) {
        return 1.0F;
    }

    @Override
    public void tickMovement() {
        if (!this.onGround && this.velocityY < 0.0) {
            this.velocityY *= 0.6;
        }

        if (this.world.isClient) {
            if (this.random.nextInt(24) == 0 && !this.isSilent()) {
                this.world
                    .playSound(
                        this.x + 0.5, this.y + 0.5, this.z + 0.5, "fire.fire", 1.0F + this.random.nextFloat(), this.random.nextFloat() * 0.7F + 0.3F, false
                    );
            }

            for (int var1 = 0; var1 < 2; var1++) {
                this.world
                    .addParticle(
                        ParticleType.SMOKE_LARGE,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        0.0,
                        0.0,
                        0.0
                    );
            }
        }

        super.tickMovement();
    }

    @Override
    protected void creatureTick() {
        if (this.tickFire()) {
            this.damage(DamageSource.DROWN, 1.0F);
        }

        this.eyeOffsetCooldown--;
        if (this.eyeOffsetCooldown <= 0) {
            this.eyeOffsetCooldown = 100;
            this.eyeOffset = 0.5F + (float)this.random.nextGaussian() * 3.0F;
        }

        LivingEntity var1 = this.getTarget();
        if (var1 != null && var1.y + var1.getEyeHeight() > this.y + this.getEyeHeight() + this.eyeOffset) {
            this.velocityY = this.velocityY + (0.3F - this.velocityY) * 0.3F;
            this.velocityDirty = true;
        }

        super.creatureTick();
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
    }

    @Override
    protected Item getDefaultDrop() {
        return Items.BLAZE_ROD;
    }

    @Override
    public boolean isOnFire() {
        return this.isFireActive();
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        if (var1) {
            int var3 = this.random.nextInt(2 + var2);

            for (int var4 = 0; var4 < var3; var4++) {
                this.dropItem(Items.BLAZE_ROD, 1);
            }
        }
    }

    public boolean isFireActive() {
        return (this.dataTracker.getByte(16) & 1) != 0;
    }

    public void setFireActive(boolean var1) {
        byte var2 = this.dataTracker.getByte(16);
        if (var1) {
            var2 = (byte)(var2 | 1);
        } else {
            var2 = (byte)(var2 & -2);
        }

        this.dataTracker.setProperty(16, var2);
    }

    @Override
    protected boolean method_3087() {
        return true;
    }
}

