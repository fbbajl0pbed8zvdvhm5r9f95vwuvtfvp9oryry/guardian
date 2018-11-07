package net.minecraft.entity.living.mob.water;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.state.FluidState;
import net.minecraft.resource.Identifier;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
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

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SquidEntity.SwimAroundGoal(this));
        this.goalSelector.addGoal(1, new SquidEntity.C_21723302());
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

        if (this.isInWaterOrInBubbleColumn()) {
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
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (super.takeDamage(damageSource, f) && this.getAttacker() != null) {
            this.m_46694919();
            return true;
        } else {
            return false;
        }
    }

    private Vec3d m_23299208(Vec3d vec3d) {
        Vec3d vec3d2 = vec3d.rotateX(this.lastBodyPitch * (float) (Math.PI / 180.0));
        return vec3d2.rotateY(-this.lastBodyYaw * (float) (Math.PI / 180.0));
    }

    private void m_46694919() {
        this.playSound(SoundEvents.ENTITY_SQUID_SQUIRT, this.getSoundVolume(), this.getSoundPitch());
        Vec3d vec3d = this.m_23299208(new Vec3d(0.0, -1.0, 0.0)).add(this.x, this.y, this.z);

        for (int i = 0; i < 30; i++) {
            Vec3d vec3d2 = this.m_23299208(new Vec3d(this.random.nextFloat() * 0.6 - 0.3, -1.0, this.random.nextFloat() * 0.6 - 0.3));
            Vec3d vec3d3 = vec3d2.scale(0.3 + this.random.nextFloat() * 2.0F);
            ((ServerWorld)this.world).addParticle(ParticleTypes.SQUID_INK, vec3d.x, vec3d.y + 0.5, vec3d.z, 0, vec3d3.x, vec3d3.y, vec3d3.z, 0.1F);
        }
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        return this.y > 45.0 && this.y < worldAccess.getSeaLevel();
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

    class C_21723302 extends Goal {
        private int f_84331811;

        private C_21723302() {
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = SquidEntity.this.getAttacker();
            return SquidEntity.this.isInWater() && livingEntity != null ? SquidEntity.this.squaredDistanceTo(livingEntity) < 100.0 : false;
        }

        @Override
        public void start() {
            this.f_84331811 = 0;
        }

        @Override
        public void tick() {
            this.f_84331811++;
            LivingEntity livingEntity = SquidEntity.this.getAttacker();
            if (livingEntity != null) {
                Vec3d vec3d = new Vec3d(SquidEntity.this.x - livingEntity.x, SquidEntity.this.y - livingEntity.y, SquidEntity.this.z - livingEntity.z);
                BlockState blockState = SquidEntity.this.world
                    .getBlockState(new BlockPos(SquidEntity.this.x + vec3d.x, SquidEntity.this.y + vec3d.y, SquidEntity.this.z + vec3d.z));
                FluidState fluidState = SquidEntity.this.world
                    .getFluidState(new BlockPos(SquidEntity.this.x + vec3d.x, SquidEntity.this.y + vec3d.y, SquidEntity.this.z + vec3d.z));
                if (fluidState.is(FluidTags.WATER) || blockState.isAir()) {
                    double d = vec3d.length();
                    if (d > 0.0) {
                        vec3d.normalize();
                        float f = 3.0F;
                        if (d > 5.0) {
                            f = (float)(f - (d - 5.0) / 5.0);
                        }

                        if (f > 0.0F) {
                            vec3d = vec3d.scale(f);
                        }
                    }

                    if (blockState.isAir()) {
                        vec3d = vec3d.subtract(0.0, vec3d.y, 0.0);
                    }

                    SquidEntity.this.setTarget((float)vec3d.x / 20.0F, (float)vec3d.y / 20.0F, (float)vec3d.z / 20.0F);
                }

                if (this.f_84331811 % 10 == 5) {
                    SquidEntity.this.world.addParticle(ParticleTypes.BUBBLE, SquidEntity.this.x, SquidEntity.this.y, SquidEntity.this.z, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    class SwimAroundGoal extends Goal {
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

