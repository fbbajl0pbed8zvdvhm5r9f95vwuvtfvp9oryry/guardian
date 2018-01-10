package net.minecraft.entity.living.mob.water;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SquidEntity extends WaterMobEntity {
    public float bodyPitch;
    public float lastBodyPitch;
    public float bodyRoll;
    public float lastBodyRoll;
    public float tentacleMovement;
    public float lastTentacleMovement;
    public float tentacleRotation;
    public float lastTentacleRotation;
    private float speed;
    private float tentacleSpeed;
    private float rotationSpeed;
    private float targetX;
    private float targetY;
    private float targetZ;

    public SquidEntity(World world) {
        super(EntityType.SQUID, world);
        this.setSize(0.8F, 0.8F);
        this.random.setSeed(1 + this.getNetworkId());
        this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "squid");
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SquidEntity.SwimAroundGoal(this));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5F;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SQUID_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SQUID_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SQUID_DEATH;
    }

    @Override
    protected float getSoundVolume() {
        return 0.4F;
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SQUID;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.lastBodyPitch = this.bodyPitch;
        this.lastBodyRoll = this.bodyRoll;
        this.lastTentacleMovement = this.tentacleMovement;
        this.lastTentacleRotation = this.tentacleRotation;
        this.tentacleMovement = this.tentacleMovement + this.tentacleSpeed;
        if (this.tentacleMovement > Math.PI * 2) {
            if (this.world.isClient) {
                this.tentacleMovement = (float) (Math.PI * 2);
            } else {
                this.tentacleMovement = (float)(this.tentacleMovement - (Math.PI * 2));
                if (this.random.nextInt(10) == 0) {
                    this.tentacleSpeed = 1.0F / (this.random.nextFloat() + 1.0F) * 0.2F;
                }

                this.world.doEntityEvent(this, (byte)19);
            }
        }

        if (this.inWater) {
            if (this.tentacleMovement < (float) Math.PI) {
                float f = this.tentacleMovement / (float) Math.PI;
                this.tentacleRotation = MathHelper.sin(f * f * (float) Math.PI) * (float) Math.PI * 0.25F;
                if (f > 0.75) {
                    this.speed = 1.0F;
                    this.rotationSpeed = 1.0F;
                } else {
                    this.rotationSpeed *= 0.8F;
                }
            } else {
                this.tentacleRotation = 0.0F;
                this.speed *= 0.9F;
                this.rotationSpeed *= 0.99F;
            }

            if (!this.world.isClient) {
                this.velocityX = this.targetX * this.speed;
                this.velocityY = this.targetY * this.speed;
                this.velocityZ = this.targetZ * this.speed;
            }

            float g = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
            this.bodyYaw = this.bodyYaw + (-((float)MathHelper.fastAtan2(this.velocityX, this.velocityZ)) * (180.0F / (float)Math.PI) - this.bodyYaw) * 0.1F;
            this.yaw = this.bodyYaw;
            this.bodyRoll = (float)(this.bodyRoll + Math.PI * this.rotationSpeed * 1.5);
            this.bodyPitch = this.bodyPitch + (-((float)MathHelper.fastAtan2(g, this.velocityY)) * (180.0F / (float)Math.PI) - this.bodyPitch) * 0.1F;
        } else {
            this.tentacleRotation = MathHelper.abs(MathHelper.sin(this.tentacleMovement)) * (float) Math.PI * 0.25F;
            if (!this.world.isClient) {
                this.velocityX = 0.0;
                this.velocityZ = 0.0;
                if (this.hasStatusEffect(StatusEffects.LEVITATION)) {
                    this.velocityY = this.velocityY + (0.05 * (this.getEffectInstance(StatusEffects.LEVITATION).getAmplifier() + 1) - this.velocityY);
                } else if (!this.isNoGravity()) {
                    this.velocityY -= 0.08;
                }

                this.velocityY *= 0.98F;
            }

            this.bodyPitch = (float)(this.bodyPitch + (-90.0F - this.bodyPitch) * 0.02);
        }
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
    }

    @Override
    public boolean canSpawn() {
        return this.y > 45.0 && this.y < this.world.getSeaLevel() && super.canSpawn();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 19) {
            this.tentacleMovement = 0.0F;
        } else {
            super.doEvent(b);
        }
    }

    public void setTarget(float f, float g, float h) {
        this.targetX = f;
        this.targetY = g;
        this.targetZ = h;
    }

    public boolean hasTarget() {
        return this.targetX != 0.0F || this.targetY != 0.0F || this.targetZ != 0.0F;
    }

    static class SwimAroundGoal extends Goal {
        private final SquidEntity squid;

        public SwimAroundGoal(SquidEntity squidEntity) {
            this.squid = squidEntity;
        }

        @Override
        public boolean canStart() {
            return true;
        }

        @Override
        public void tick() {
            int i = this.squid.getDespawnTimer();
            if (i > 100) {
                this.squid.setTarget(0.0F, 0.0F, 0.0F);
            } else if (this.squid.getRandom().nextInt(50) == 0 || !this.squid.inWater || !this.squid.hasTarget()) {
                float f = this.squid.getRandom().nextFloat() * (float) (Math.PI * 2);
                float g = MathHelper.cos(f) * 0.2F;
                float h = -0.1F + this.squid.getRandom().nextFloat() * 0.2F;
                float j = MathHelper.sin(f) * 0.2F;
                this.squid.setTarget(g, h, j);
            }
        }
    }
}

