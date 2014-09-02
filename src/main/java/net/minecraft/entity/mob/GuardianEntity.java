package net.minecraft.entity.mob;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2649;
import net.minecraft.class_2650;
import net.minecraft.class_2651;
import net.minecraft.class_4545;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.ai.goal.FollowTargetGoal;
import net.minecraft.entity.ai.goal.GoToWalkTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.EntityNavigation;
import net.minecraft.entity.ai.pathing.SwimNavigation;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.util.FishType;
import net.minecraft.util.WeightedRandomFishingLoot;
import net.minecraft.util.collection.Weighting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GuardianEntity extends HostileEntity {
    private float spikesExtension;
    private float prevSpikesExtension;
    private float spikesExtensionRate;
    private float tailAngle;
    private float prevTailAngle;
    private LivingEntity cachedBeamTarget;
    private int beamTicks;
    private boolean flopping;
    private WanderAroundGoal wanderAroundGoal;

    public GuardianEntity(World var1) {
        super(var1);
        this.experiencePoints = 10;
        this.setBounds(0.85F, 0.85F);
        this.goals.add(4, new class_2649(this));
        GoToWalkTargetGoal var2;
        this.goals.add(5, var2 = new GoToWalkTargetGoal(this, 1.0));
        this.goals.add(7, this.wanderAroundGoal = new WanderAroundGoal(this, 1.0, 80));
        this.goals.add(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goals.add(8, new LookAtEntityGoal(this, GuardianEntity.class, 12.0F, 0.01F));
        this.goals.add(9, new LookAroundGoal(this));
        this.wanderAroundGoal.setCategoryBits(3);
        var2.setCategoryBits(3);
        this.attackGoals.add(1, new FollowTargetGoal(this, LivingEntity.class, 10, true, false, new class_2650(this)));
        this.entityMotionHelper = new class_2651(this);
        this.prevSpikesExtension = this.spikesExtension = this.random.nextFloat();
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(6.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.5);
        this.initializeAttribute(EntityAttributes.GENERIC_FOLLOW_RANGE).setBaseValue(16.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(30.0);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.setElder(var1.getBoolean("Elder"));
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.putBoolean("Elder", this.isElder());
    }

    @Override
    protected EntityNavigation createNavigation(World var1) {
        return new SwimNavigation(this, var1);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, 0);
        this.dataTracker.track(17, 0);
    }

    private boolean method_11192(int var1) {
        return (this.dataTracker.getInt(16) & var1) != 0;
    }

    private void method_11193(int var1, boolean var2) {
        int var3 = this.dataTracker.getInt(16);
        if (var2) {
            this.dataTracker.setProperty(16, var3 | var1);
        } else {
            this.dataTracker.setProperty(16, var3 & ~var1);
        }
    }

    public boolean areSpikesRetracted() {
        return this.method_11192(2);
    }

    private void setSpikesRetracted(boolean var1) {
        this.method_11193(2, var1);
    }

    public int getWarmupTime() {
        return this.isElder() ? 60 : 80;
    }

    public boolean isElder() {
        return this.method_11192(4);
    }

    public void setElder(boolean var1) {
        this.method_11193(4, var1);
        if (var1) {
            this.setBounds(1.9975F, 1.9975F);
            this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.3F);
            this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(8.0);
            this.initializeAttribute(EntityAttributes.GENERIC_MAX_HEALTH).setBaseValue(80.0);
            this.setPersistent();
            this.wanderAroundGoal.setChance(400);
        }
    }

    @Environment(EnvType.CLIENT)
    public void method_11201() {
        this.setElder(true);
        this.prevTailAngle = this.tailAngle = 1.0F;
    }

    private void setBeamTarget(int var1) {
        this.dataTracker.setProperty(17, var1);
    }

    public boolean hasBeamTarget() {
        return this.dataTracker.getInt(17) != 0;
    }

    public LivingEntity getBeamTarget() {
        if (!this.hasBeamTarget()) {
            return null;
        }

        if (this.world.isClient) {
            if (this.cachedBeamTarget != null) {
                return this.cachedBeamTarget;
            } else {
                Entity var1 = this.world.getEntityById(this.dataTracker.getInt(17));
                if (var1 instanceof LivingEntity) {
                    this.cachedBeamTarget = (LivingEntity)var1;
                    return this.cachedBeamTarget;
                } else {
                    return null;
                }
            }
        } else {
            return this.getTarget();
        }
    }

    @Override
    public void method_8364(int var1) {
        super.method_8364(var1);
        if (var1 == 16) {
            if (this.isElder() && this.width < 1.0F) {
                this.setBounds(1.9975F, 1.9975F);
            }
        } else if (var1 == 17) {
            this.beamTicks = 0;
            this.cachedBeamTarget = null;
        }
    }

    @Override
    public int getMinAmbientSoundDelay() {
        return 160;
    }

    @Override
    protected String getAmbientSound() {
        if (!this.isTouchingWater()) {
            return "mob.guardian.land.idle";
        } else {
            return this.isElder() ? "mob.guardian.elder.idle" : "mob.guardian.idle";
        }
    }

    @Override
    protected String getHurtSound() {
        if (!this.isTouchingWater()) {
            return "mob.guardian.land.hit";
        } else {
            return this.isElder() ? "mob.guardian.elder.hit" : "mob.guardian.hit";
        }
    }

    @Override
    protected String getDeathSound() {
        if (!this.isTouchingWater()) {
            return "mob.guardian.land.death";
        } else {
            return this.isElder() ? "mob.guardian.elder.death" : "mob.guardian.death";
        }
    }

    @Override
    protected boolean canClimb() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5F;
    }

    @Override
    public float getPathfindingFavor(BlockPos var1) {
        return this.world.getBlockState(var1).getBlock().getMaterial() == Material.WATER
            ? 10.0F + this.world.getBrightness(var1) - 0.5F
            : super.getPathfindingFavor(var1);
    }

    @Override
    public void tickMovement() {
        if (this.world.isClient) {
            this.prevSpikesExtension = this.spikesExtension;
            if (!this.isTouchingWater()) {
                this.spikesExtensionRate = 2.0F;
                if (this.velocityY > 0.0 && this.flopping && !this.isSilent()) {
                    this.world.playSound(this.x, this.y, this.z, "mob.guardian.flop", 1.0F, 1.0F, false);
                }

                this.flopping = this.velocityY < 0.0 && this.world.renderAsNormalBlock(new BlockPos(this).down(), false);
            } else if (this.areSpikesRetracted()) {
                if (this.spikesExtensionRate < 0.5F) {
                    this.spikesExtensionRate = 4.0F;
                } else {
                    this.spikesExtensionRate = this.spikesExtensionRate + (0.5F - this.spikesExtensionRate) * 0.1F;
                }
            } else {
                this.spikesExtensionRate = this.spikesExtensionRate + (0.125F - this.spikesExtensionRate) * 0.2F;
            }

            this.spikesExtension = this.spikesExtension + this.spikesExtensionRate;
            this.prevTailAngle = this.tailAngle;
            if (!this.isTouchingWater()) {
                this.tailAngle = this.random.nextFloat();
            } else if (this.areSpikesRetracted()) {
                this.tailAngle = this.tailAngle + (0.0F - this.tailAngle) * 0.25F;
            } else {
                this.tailAngle = this.tailAngle + (1.0F - this.tailAngle) * 0.06F;
            }

            if (this.areSpikesRetracted() && this.isTouchingWater()) {
                Vec3d var1 = this.getRotationVector(0.0F);

                for (int var2 = 0; var2 < 2; var2++) {
                    this.world
                        .addParticle(
                            ParticleType.BUBBLE,
                            this.x + (this.random.nextDouble() - 0.5) * this.width - var1.x * 1.5,
                            this.y + this.random.nextDouble() * this.height - var1.y * 1.5,
                            this.z + (this.random.nextDouble() - 0.5) * this.width - var1.z * 1.5,
                            0.0,
                            0.0,
                            0.0
                        );
                }
            }

            if (this.hasBeamTarget()) {
                if (this.beamTicks < this.getWarmupTime()) {
                    this.beamTicks++;
                }

                LivingEntity var14 = this.getBeamTarget();
                if (var14 != null) {
                    this.getLookControl().lookAt(var14, 90.0F, 90.0F);
                    this.getLookControl().tick();
                    double var15 = this.getBeamProgress(0.0F);
                    double var4 = var14.x - this.x;
                    double var6 = var14.y + var14.height * 0.5F - (this.y + this.getEyeHeight());
                    double var8 = var14.z - this.z;
                    double var10 = Math.sqrt(var4 * var4 + var6 * var6 + var8 * var8);
                    var4 /= var10;
                    var6 /= var10;
                    var8 /= var10;
                    double var12 = this.random.nextDouble();

                    while (var12 < var10) {
                        var12 += 1.8 - var15 + this.random.nextDouble() * (1.7 - var15);
                        this.world
                            .addParticle(
                                ParticleType.BUBBLE, this.x + var4 * var12, this.y + var6 * var12 + this.getEyeHeight(), this.z + var8 * var12, 0.0, 0.0, 0.0
                            );
                    }
                }
            }
        }

        if (this.touchingWater) {
            this.setAir(300);
        } else if (this.onGround) {
            this.velocityY += 0.5;
            this.velocityX = this.velocityX + (this.random.nextFloat() * 2.0F - 1.0F) * 0.4F;
            this.velocityZ = this.velocityZ + (this.random.nextFloat() * 2.0F - 1.0F) * 0.4F;
            this.yaw = this.random.nextFloat() * 360.0F;
            this.onGround = false;
            this.velocityDirty = true;
        }

        if (this.hasBeamTarget()) {
            this.yaw = this.headYaw;
        }

        super.tickMovement();
    }

    @Environment(EnvType.CLIENT)
    public float getSpikesExtension(float var1) {
        return this.prevSpikesExtension + (this.spikesExtension - this.prevSpikesExtension) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float getTailAngle(float var1) {
        return this.prevTailAngle + (this.tailAngle - this.prevTailAngle) * var1;
    }

    public float getBeamProgress(float var1) {
        return (this.beamTicks + var1) / this.getWarmupTime();
    }

    @Override
    protected void creatureTick() {
        super.creatureTick();
        if (this.isElder()) {
            short var1 = 1200;
            short var2 = 1200;
            short var3 = 6000;
            byte var4 = 2;
            if ((this.ticksAlive + this.getEntityId()) % 1200 == 0) {
                StatusEffect var5 = StatusEffect.MINING_FATIGUE;

                for (ServerPlayerEntity var8 : this.world.method_8536(ServerPlayerEntity.class, new class_4545(this))) {
                    if (!var8.hasStatusEffect(var5) || var8.getEffectInstance(var5).getAmplifier() < 2 || var8.getEffectInstance(var5).getDuration() < 1200) {
                        var8.networkHandler.sendPacket(new GameStateChangeS2CPacket(10, 0.0F));
                        var8.addStatusEffect(new StatusEffectInstance(var5.id, 6000, 2));
                    }
                }
            }

            if (!this.hasPositionTarget()) {
                this.setPositionTarget(new BlockPos(this), 16);
            }
        }
    }

    @Override
    protected void dropLoot(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(var2 + 1);
        if (var3 > 0) {
            this.dropItem(new ItemStack(Items.PRISMARINE_SHARD, var3, 0), 1.0F);
        }

        if (this.random.nextInt(3 + var2) > 1) {
            this.dropItem(new ItemStack(Items.RAW_FISH, 1, FishType.COD.getMeta()), 1.0F);
        } else if (this.random.nextInt(3 + var2) > 1) {
            this.dropItem(new ItemStack(Items.PRISMARINE_CRYSTALS, 1, 0), 1.0F);
        }

        if (var1 && this.isElder()) {
            this.dropItem(new ItemStack(Blocks.SPONGE, 1, 1), 1.0F);
        }
    }

    @Override
    protected void method_4473() {
        ItemStack var1 = ((WeightedRandomFishingLoot)Weighting.method_10887(this.random, FishingBobberEntity.getFishingLoot())).getItemStack(this.random);
        this.dropItem(var1, 1.0F);
    }

    @Override
    protected boolean method_3087() {
        return true;
    }

    @Override
    public boolean hasNoSpawnCollisions() {
        return this.world.hasEntityIn(this.getBoundingBox(), this) && this.world.doesBoxCollide(this, this.getBoundingBox()).isEmpty();
    }

    @Override
    public boolean canSpawn() {
        return (this.random.nextInt(20) == 0 || !this.world.receivesSunlight(new BlockPos(this))) && super.canSpawn();
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (!this.areSpikesRetracted() && !var1.getMagic() && var1.getSource() instanceof LivingEntity) {
            LivingEntity var3 = (LivingEntity)var1.getSource();
            if (!var1.isExplosive()) {
                var3.damage(DamageSource.thorns(this), 2.0F);
                var3.playSound("damage.thorns", 0.5F, 1.0F);
            }
        }

        this.wanderAroundGoal.ignoreChanceOnce();
        return super.damage(var1, var2);
    }

    @Override
    public int getLookPitchSpeed() {
        return 180;
    }

    @Override
    public void travel(float var1, float var2) {
        if (this.canMoveVoluntarily()) {
            if (this.isTouchingWater()) {
                this.updateVelocity(var1, var2, 0.1F);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= 0.9F;
                this.velocityY *= 0.9F;
                this.velocityZ *= 0.9F;
                if (!this.areSpikesRetracted() && this.getTarget() == null) {
                    this.velocityY -= 0.005;
                }
            } else {
                super.travel(var1, var2);
            }
        } else {
            super.travel(var1, var2);
        }
    }
}

