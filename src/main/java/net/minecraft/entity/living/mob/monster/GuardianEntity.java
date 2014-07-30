package net.minecraft.entity.living.mob.monster;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.FishingLootEntry;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.MobEntity__SpawnEnvironment;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.FishItem__Type;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class GuardianEntity extends MonsterEntity {
    private float tailAngle;
    private float prevTailAngle;
    private float spikesExtensionRate;
    private float spikesExtension;
    private float prevSpikesExtension;
    private LivingEntity cachedBeamTarget;
    private int beamTicks;
    private boolean flopping;
    private WanderAroundGoal wanderGoal;

    public GuardianEntity(World var1) {
        super(var1);
        this.xpDrop = 10;
        this.setSize(0.85F, 0.85F);
        this.goalSelector.addGoal(4, new GuardianEntity__GuardianAttackEntityGoal(this));
        WanderThroughVillageGoal var2;
        this.goalSelector.addGoal(5, var2 = new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, this.wanderGoal = new WanderAroundGoal(this, 1.0, 80));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, GuardianEntity.class, 12.0F, 0.01F));
        this.goalSelector.addGoal(9, new LookAroundGoal(this));
        this.wanderGoal.setControls(3);
        var2.setControls(3);
        this.targetSelector.addGoal(1, new ActiveTargetGoal(this, LivingEntity.class, 10, true, false, new GuardianEntity__GuardianTargetValidator(this)));
        this.movementControl = new GuardianEntity__GuardianMovementControl(this);
        this.prevTailAngle = this.tailAngle = this.random.nextFloat();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(6.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(16.0);
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(30.0);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.setElder(var1.getBoolean("Elder"));
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putBoolean("Elder", this.isElder());
    }

    @Override
    protected PathNavigation createNavigation(World var1) {
        return new WaterPathNavigation(this, var1);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, 0);
        this.syncedData.register(17, 0);
    }

    private boolean checkDataFlag(int var1) {
        return (this.syncedData.getInt(16) & var1) != 0;
    }

    private void setDataFlagValue(int var1, boolean var2) {
        int var3 = this.syncedData.getInt(16);
        if (var2) {
            this.syncedData.update(16, var3 | var1);
        } else {
            this.syncedData.update(16, var3 & ~var1);
        }
    }

    public boolean isMoving() {
        return this.checkDataFlag(2);
    }

    private void setMoving(boolean var1) {
        this.setDataFlagValue(2, var1);
    }

    public int getAttackChargeTime() {
        return this.isElder() ? 60 : 80;
    }

    public boolean isElder() {
        return this.checkDataFlag(4);
    }

    public void setElder(boolean var1) {
        this.setDataFlagValue(4, var1);
        if (var1) {
            this.setSize(1.9975F, 1.9975F);
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
            this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(8.0);
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(80.0);
            this.setPersistent();
            this.wanderGoal.setInterval(400);
        }
    }

    @Environment(EnvType.CLIENT)
    public void setGhost() {
        this.setElder(true);
        this.prevSpikesExtension = this.spikesExtension = 1.0F;
    }

    private void setBeamTag(int var1) {
        this.syncedData.update(17, var1);
    }

    public boolean hasBeamTarget() {
        return this.syncedData.getInt(17) != 0;
    }

    public LivingEntity getLaserTarget() {
        if (!this.hasBeamTarget()) {
            return null;
        }

        if (this.world.isClient) {
            if (this.cachedBeamTarget != null) {
                return this.cachedBeamTarget;
            } else {
                Entity var1 = this.world.getEntity(this.syncedData.getInt(17));
                if (var1 instanceof LivingEntity) {
                    this.cachedBeamTarget = (LivingEntity)var1;
                    return this.cachedBeamTarget;
                } else {
                    return null;
                }
            }
        } else {
            return this.getAttackTarget();
        }
    }

    @Override
    public void onDataValueChanged(int var1) {
        super.onDataValueChanged(var1);
        if (var1 == 16) {
            if (this.isElder() && this.width < 1.0F) {
                this.setSize(1.9975F, 1.9975F);
            }
        } else if (var1 == 17) {
            this.beamTicks = 0;
            this.cachedBeamTarget = null;
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected String getAmbientSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.idle";
        } else {
            return this.isElder() ? "mob.guardian.elder.idle" : "mob.guardian.idle";
        }
    }

    @Override
    protected String getHurtSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.hit";
        } else {
            return this.isElder() ? "mob.guardian.elder.hit" : "mob.guardian.hit";
        }
    }

    @Override
    protected String getDeathSound() {
        if (!this.isInWater()) {
            return "mob.guardian.land.death";
        } else {
            return this.isElder() ? "mob.guardian.elder.death" : "mob.guardian.death";
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public MobEntity__SpawnEnvironment getSpawnEnvironment() {
        return MobEntity__SpawnEnvironment.IN_WATER;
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
    public void mobTick() {
        if (this.world.isClient) {
            this.prevTailAngle = this.tailAngle;
            if (!this.isInWater()) {
                this.spikesExtensionRate = 2.0F;
                if (this.velocityY > 0.0 && this.flopping && !this.isSilent()) {
                    this.world.playSound(this.x, this.y, this.z, "mob.guardian.flop", 1.0F, 1.0F, false);
                }

                this.flopping = this.velocityY < 0.0 && this.world.isSolidBlockingCube(new BlockPos(this).down(), false);
            } else if (this.isMoving()) {
                if (this.spikesExtensionRate < 0.5F) {
                    this.spikesExtensionRate = 4.0F;
                } else {
                    this.spikesExtensionRate = this.spikesExtensionRate + (0.5F - this.spikesExtensionRate) * 0.1F;
                }
            } else {
                this.spikesExtensionRate = this.spikesExtensionRate + (0.125F - this.spikesExtensionRate) * 0.2F;
            }

            this.tailAngle = this.tailAngle + this.spikesExtensionRate;
            this.prevSpikesExtension = this.spikesExtension;
            if (!this.isInWater()) {
                this.spikesExtension = this.random.nextFloat();
            } else if (this.isMoving()) {
                this.spikesExtension = this.spikesExtension + (0.0F - this.spikesExtension) * 0.25F;
            } else {
                this.spikesExtension = this.spikesExtension + (1.0F - this.spikesExtension) * 0.06F;
            }

            if (this.isMoving() && this.isInWater()) {
                Vec3d var1 = this.getRotationVec(0.0F);

                for (int var2 = 0; var2 < 2; var2++) {
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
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
                if (this.beamTicks < this.getAttackChargeTime()) {
                    this.beamTicks++;
                }

                LivingEntity var14 = this.getLaserTarget();
                if (var14 != null) {
                    this.getLookControl().setLookatValues(var14, 90.0F, 90.0F);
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
                                ParticleType.WATER_BUBBLE,
                                this.x + var4 * var12,
                                this.y + var6 * var12 + this.getEyeHeight(),
                                this.z + var8 * var12,
                                0.0,
                                0.0,
                                0.0
                            );
                    }
                }
            }
        }

        if (this.inWater) {
            this.setBreath(300);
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

        super.mobTick();
    }

    public float getBeamProgress(float var1) {
        return (this.beamTicks + var1) / this.getAttackChargeTime();
    }

    @Environment(EnvType.CLIENT)
    public float getTailAngle(float var1) {
        return this.prevTailAngle + (this.tailAngle - this.prevTailAngle) * var1;
    }

    @Environment(EnvType.CLIENT)
    public float getSpikesExtension(float var1) {
        return this.prevSpikesExtension + (this.spikesExtension - this.prevSpikesExtension) * var1;
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        if (this.isElder()) {
            short var1 = 1200;
            short var2 = 1200;
            short var3 = 6000;
            byte var4 = 2;
            if ((this.ticks + this.getNetworkId()) % 1200 == 0) {
                StatusEffect var5 = StatusEffect.MINING_FATIGUE;

                for (ServerPlayerEntity var8 : this.world.getPlayers(ServerPlayerEntity.class, new GuardianEntity__71800536(this))) {
                    if (!var8.hasStatusEffect(var5) || var8.getEffectInstance(var5).getAmplifier() < 2 || var8.getEffectInstance(var5).getDuration() < 1200) {
                        var8.networkHandler.sendPacket(new GameEventS2CPacket(10, 0.0F));
                        var8.addStatusEffect(new StatusEffectInstance(var5.id, 6000, 2));
                    }
                }
            }

            if (!this.inVillage()) {
                this.setVillagePosAndRadius(new BlockPos(this), 16);
            }
        }
    }

    @Override
    protected void dropItems(boolean var1, int var2) {
        int var3 = this.random.nextInt(3) + this.random.nextInt(var2 + 1);
        if (var3 > 0) {
            this.dropItem(new ItemStack(Items.PRISMARINE_SHARD, var3, 0), 1.0F);
        }

        if (this.random.nextInt(3 + var2) > 1) {
            this.dropItem(new ItemStack(Items.FISH, 1, FishItem__Type.COD.getId()), 1.0F);
        } else if (this.random.nextInt(3 + var2) > 1) {
            this.dropItem(new ItemStack(Items.PRISMARINE_CRYSTALS, 1, 0), 1.0F);
        }

        if (var1 && this.isElder()) {
            this.dropItem(new ItemStack(Blocks.SPONGE, 1, 1), 1.0F);
        }
    }

    @Override
    protected void dropRareItem() {
        ItemStack var1 = ((FishingLootEntry)WeightedPicker.pick(this.random, FishingBobberEntity.getFishLoot())).getItem(this.random);
        this.dropItem(var1, 1.0F);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean canSpawn() {
        return (this.random.nextInt(20) == 0 || !this.world.hasSkyAccessIgnoreLiquids(new BlockPos(this))) && super.canSpawn();
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (!this.isMoving() && !var1.getMagic() && var1.getSource() instanceof LivingEntity) {
            LivingEntity var3 = (LivingEntity)var1.getSource();
            if (!var1.isExplosive()) {
                var3.takeDamage(DamageSource.thorns(this), 2.0F);
                var3.playSound("damage.thorns", 0.5F, 1.0F);
            }
        }

        this.wanderGoal.updateGoal();
        return super.takeDamage(var1, var2);
    }

    @Override
    public int getLookPitchSpeed() {
        return 180;
    }

    @Override
    public void moveRelative(float var1, float var2) {
        if (this.isLocallyControlled()) {
            if (this.isInWater()) {
                this.updateVelocity(var1, var2, 0.1F);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= 0.9F;
                this.velocityY *= 0.9F;
                this.velocityZ *= 0.9F;
                if (!this.isMoving() && this.getAttackTarget() == null) {
                    this.velocityY -= 0.005;
                }
            } else {
                super.moveRelative(var1, var2);
            }
        } else {
            super.moveRelative(var1, var2);
        }
    }
}

