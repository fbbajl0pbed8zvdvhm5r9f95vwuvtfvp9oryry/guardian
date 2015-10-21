package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ai.control.LookControl;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.water.SquidEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.FishItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class GuardianEntity extends MonsterEntity {
    private static final DataAttribute<Byte> SPIKES_RETRACTED = SyncedData.registerSerializer(GuardianEntity.class, DataSerializers.BYTE);
    private static final DataAttribute<Integer> BEAM_TARGET_ID = SyncedData.registerSerializer(GuardianEntity.class, DataSerializers.INTEGER);
    private float tailAngle;
    private float prevTailAngle;
    private float spikesExtensionRate;
    private float spikesExtension;
    private float prevSpikesExtension;
    private LivingEntity cachedBeamTarget;
    private int beamTicks;
    private boolean flopping;
    private WanderAroundGoal wanderGoal;

    public GuardianEntity(World world) {
        super(world);
        this.xpDrop = 10;
        this.setSize(0.85F, 0.85F);
        this.movementControl = new GuardianEntity.GuardianMovementControl(this);
        this.prevTailAngle = this.tailAngle = this.random.nextFloat();
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(4, new GuardianEntity.GuardianAttackEntityGoal(this));
        WanderThroughVillageGoal wanderThroughVillageGoal;
        this.goalSelector.addGoal(5, wanderThroughVillageGoal = new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(7, this.wanderGoal = new WanderAroundGoal(this, 1.0, 80));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, GuardianEntity.class, 12.0F, 0.01F));
        this.goalSelector.addGoal(9, new LookAroundGoal(this));
        this.wanderGoal.setControls(3);
        wanderThroughVillageGoal.setControls(3);
        this.targetSelector.addGoal(1, new ActiveTargetGoal<>(this, LivingEntity.class, 10, true, false, new GuardianEntity.GuardianTargetValidator(this)));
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
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setElder(nbtCompound.getBoolean("Elder"));
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("Elder", this.isElder());
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(SPIKES_RETRACTED, (byte)0);
        this.syncedData.register(BEAM_TARGET_ID, 0);
    }

    private boolean checkDataFlag(int i) {
        return (this.syncedData.get(SPIKES_RETRACTED) & i) != 0;
    }

    private void setDataFlagValue(int i, boolean bl) {
        byte b = this.syncedData.get(SPIKES_RETRACTED);
        if (bl) {
            this.syncedData.set(SPIKES_RETRACTED, (byte)(b | i));
        } else {
            this.syncedData.set(SPIKES_RETRACTED, (byte)(b & ~i));
        }
    }

    public boolean isMoving() {
        return this.checkDataFlag(2);
    }

    private void setMoving(boolean bl) {
        this.setDataFlagValue(2, bl);
    }

    public int getAttackChargeTime() {
        return this.isElder() ? 60 : 80;
    }

    public boolean isElder() {
        return this.checkDataFlag(4);
    }

    public void setElder(boolean bl) {
        this.setDataFlagValue(4, bl);
        if (bl) {
            this.setSize(1.9975F, 1.9975F);
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
            this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(8.0);
            this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(80.0);
            this.setPersistent();
            if (this.wanderGoal != null) {
                this.wanderGoal.setInterval(400);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public void setGhost() {
        this.setElder(true);
        this.prevSpikesExtension = this.spikesExtension = 1.0F;
    }

    private void setBeamTag(int i) {
        this.syncedData.set(BEAM_TARGET_ID, i);
    }

    public boolean hasBeamTarget() {
        return this.syncedData.get(BEAM_TARGET_ID) != 0;
    }

    public LivingEntity getLaserTarget() {
        if (!this.hasBeamTarget()) {
            return null;
        }

        if (this.world.isClient) {
            if (this.cachedBeamTarget != null) {
                return this.cachedBeamTarget;
            } else {
                Entity entity = this.world.getEntity(this.syncedData.get(BEAM_TARGET_ID));
                if (entity instanceof LivingEntity) {
                    this.cachedBeamTarget = (LivingEntity)entity;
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
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
        if (SPIKES_RETRACTED.equals(dataAttribute)) {
            if (this.isElder() && this.width < 1.0F) {
                this.setSize(1.9975F, 1.9975F);
            }
        } else if (BEAM_TARGET_ID.equals(dataAttribute)) {
            this.beamTicks = 0;
            this.cachedBeamTarget = null;
        }
    }

    @Override
    public int getAmbientSoundInterval() {
        return 160;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        if (this.isElder()) {
            return this.isInWater() ? SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT : SoundEvents.ENTITY_ELDER_GUARDIAN_AMBIENT_LAND;
        } else {
            return this.isInWater() ? SoundEvents.ENTITY_GUARDIAN_AMBIENT : SoundEvents.ENTITY_GUARDIAN_AMBIENT_LAND;
        }
    }

    @Override
    protected SoundEvent getHurtSound() {
        if (this.isElder()) {
            return this.isInWater() ? SoundEvents.ENTITY_ELDER_GUARDIAN_HURT : SoundEvents.ENTITY_ELDER_GUARDIAN_HURT_LAND;
        } else {
            return this.isInWater() ? SoundEvents.ENTITY_GUARDIAN_HURT : SoundEvents.ENTITY_GUARDIAN_HURT_LAND;
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        if (this.isElder()) {
            return this.isInWater() ? SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH : SoundEvents.ENTITY_ELDER_GUARDIAN_DEATH_LAND;
        } else {
            return this.isInWater() ? SoundEvents.ENTITY_GUARDIAN_DEATH : SoundEvents.ENTITY_GUARDIAN_DEATH_LAND;
        }
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public float getEyeHeight() {
        return this.height * 0.5F;
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos) {
        return this.world.getBlockState(blockPos).getMaterial() == Material.WATER
            ? 10.0F + this.world.getBrightness(blockPos) - 0.5F
            : super.getPathfindingFavor(blockPos);
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            this.prevTailAngle = this.tailAngle;
            if (!this.isInWater()) {
                this.spikesExtensionRate = 2.0F;
                if (this.velocityY > 0.0 && this.flopping && !this.isSilent()) {
                    this.world.playSound(this.x, this.y, this.z, SoundEvents.ENTITY_GUARDIAN_FLOP, 1.0F, 1.0F, false);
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
                Vec3d vec3d = this.getRotationVec(0.0F);

                for (int i = 0; i < 2; i++) {
                    this.world
                        .addParticle(
                            ParticleType.WATER_BUBBLE,
                            this.x + (this.random.nextDouble() - 0.5) * this.width - vec3d.x * 1.5,
                            this.y + this.random.nextDouble() * this.height - vec3d.y * 1.5,
                            this.z + (this.random.nextDouble() - 0.5) * this.width - vec3d.z * 1.5,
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

                LivingEntity livingEntity = this.getLaserTarget();
                if (livingEntity != null) {
                    this.getLookControl().setLookatValues(livingEntity, 90.0F, 90.0F);
                    this.getLookControl().tick();
                    double d = this.getBeamProgress(0.0F);
                    double e = livingEntity.x - this.x;
                    double f = livingEntity.y + livingEntity.height * 0.5F - (this.y + this.getEyeHeight());
                    double g = livingEntity.z - this.z;
                    double h = Math.sqrt(e * e + f * f + g * g);
                    e /= h;
                    f /= h;
                    g /= h;
                    double j = this.random.nextDouble();

                    while (j < h) {
                        j += 1.8 - d + this.random.nextDouble() * (1.7 - d);
                        this.world.addParticle(ParticleType.WATER_BUBBLE, this.x + e * j, this.y + f * j + this.getEyeHeight(), this.z + g * j, 0.0, 0.0, 0.0);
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

    @Environment(EnvType.CLIENT)
    public float getTailAngle(float f) {
        return this.prevTailAngle + (this.tailAngle - this.prevTailAngle) * f;
    }

    @Environment(EnvType.CLIENT)
    public float getSpikesExtension(float f) {
        return this.prevSpikesExtension + (this.spikesExtension - this.prevSpikesExtension) * f;
    }

    public float getBeamProgress(float f) {
        return (this.beamTicks + f) / this.getAttackChargeTime();
    }

    @Override
    protected void mobAiTick() {
        super.mobAiTick();
        if (this.isElder()) {
            int i = 1200;
            int j = 1200;
            int k = 6000;
            int l = 2;
            if ((this.ticks + this.getNetworkId()) % 1200 == 0) {
                StatusEffect statusEffect = StatusEffects.MINING_FATIGUE;

                for (ServerPlayerEntity serverPlayerEntity : this.world.getPlayers(ServerPlayerEntity.class, new Predicate<ServerPlayerEntity>() {
                    public boolean apply(ServerPlayerEntity serverPlayerEntity) {
                        return GuardianEntity.this.squaredDistanceTo(serverPlayerEntity) < 2500.0 && serverPlayerEntity.interactionManager.isSurvival();
                    }
                })) {
                    if (!serverPlayerEntity.hasStatusEffect(statusEffect)
                        || serverPlayerEntity.getEffectInstance(statusEffect).getAmplifier() < 2
                        || serverPlayerEntity.getEffectInstance(statusEffect).getDuration() < 1200) {
                        serverPlayerEntity.networkHandler.sendPacket(new GameEventS2CPacket(10, 0.0F));
                        serverPlayerEntity.addStatusEffect(new StatusEffectInstance(statusEffect, 6000, 2));
                    }
                }
            }

            if (!this.inVillage()) {
                this.setVillagePosAndRadius(new BlockPos(this), 16);
            }
        }
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        int j = this.random.nextInt(3) + this.random.nextInt(i + 1);
        if (j > 0) {
            this.dropItem(new ItemStack(Items.PRISMARINE_SHARD, j, 0), 1.0F);
        }

        if (this.random.nextInt(3 + i) > 1) {
            this.dropItem(new ItemStack(Items.FISH, 1, FishItem.Type.COD.getId()), 1.0F);
        } else if (this.random.nextInt(3 + i) > 1) {
            this.dropItem(new ItemStack(Items.PRISMARINE_CRYSTALS), 1.0F);
        }

        if (bl && this.isElder()) {
            this.dropItem(new ItemStack(Blocks.SPONGE, 1, 1), 1.0F);
        }
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return this.isElder() ? BuiltInLootTables.ELDER_GUARDIAN : BuiltInLootTables.GUARDIAN;
    }

    @Override
    protected void dropRareItem() {
        ItemStack itemStack = WeightedPicker.pick(this.random, FishingBobberEntity.getFishLoot()).getItem(this.random);
        this.dropItem(itemStack, 1.0F);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean isUnobstructed() {
        return this.world.isUnobstructed(this.getShape(), this) && this.world.getCollisions(this, this.getShape()).isEmpty();
    }

    @Override
    public boolean canSpawn() {
        return (this.random.nextInt(20) == 0 || !this.world.hasSkyAccessIgnoreLiquids(new BlockPos(this))) && super.canSpawn();
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (!this.isMoving() && !damageSource.getMagic() && damageSource.getSource() instanceof LivingEntity) {
            LivingEntity livingEntity = (LivingEntity)damageSource.getSource();
            if (!damageSource.isExplosive()) {
                livingEntity.takeDamage(DamageSource.thorns(this), 2.0F);
                livingEntity.playSound(SoundEvents.ENTITY_GUARDIAN_THORNS, 0.5F, 1.0F);
            }
        }

        if (this.wanderGoal != null) {
            this.wanderGoal.updateGoal();
        }

        return super.takeDamage(damageSource, f);
    }

    @Override
    public int getLookPitchSpeed() {
        return 180;
    }

    @Override
    public void moveRelative(float f, float g) {
        if (this.isLocallyControlled()) {
            if (this.isInWater()) {
                this.updateVelocity(f, g, 0.1F);
                this.move(this.velocityX, this.velocityY, this.velocityZ);
                this.velocityX *= 0.9F;
                this.velocityY *= 0.9F;
                this.velocityZ *= 0.9F;
                if (!this.isMoving() && this.getAttackTarget() == null) {
                    this.velocityY -= 0.005;
                }
            } else {
                super.moveRelative(f, g);
            }
        } else {
            super.moveRelative(f, g);
        }
    }

    static class GuardianAttackEntityGoal extends Goal {
        private GuardianEntity guardianEntity;
        private int attackChargeTicks;

        public GuardianAttackEntityGoal(GuardianEntity guardianEntity) {
            this.guardianEntity = guardianEntity;
            this.setControls(3);
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = this.guardianEntity.getAttackTarget();
            return livingEntity != null && livingEntity.isAlive();
        }

        @Override
        public boolean shouldContinue() {
            return super.shouldContinue()
                && (this.guardianEntity.isElder() || this.guardianEntity.squaredDistanceTo(this.guardianEntity.getAttackTarget()) > 9.0);
        }

        @Override
        public void start() {
            this.attackChargeTicks = -10;
            this.guardianEntity.getNavigation().stop();
            this.guardianEntity.getLookControl().setLookatValues(this.guardianEntity.getAttackTarget(), 90.0F, 90.0F);
            this.guardianEntity.velocityDirty = true;
        }

        @Override
        public void stop() {
            this.guardianEntity.setBeamTag(0);
            this.guardianEntity.setAttackTarget(null);
            this.guardianEntity.wanderGoal.updateGoal();
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = this.guardianEntity.getAttackTarget();
            this.guardianEntity.getNavigation().stop();
            this.guardianEntity.getLookControl().setLookatValues(livingEntity, 90.0F, 90.0F);
            if (!this.guardianEntity.canSee(livingEntity)) {
                this.guardianEntity.setAttackTarget(null);
            } else {
                this.attackChargeTicks++;
                if (this.attackChargeTicks == 0) {
                    this.guardianEntity.setBeamTag(this.guardianEntity.getAttackTarget().getNetworkId());
                    this.guardianEntity.world.doEntityEvent(this.guardianEntity, (byte)21);
                } else if (this.attackChargeTicks >= this.guardianEntity.getAttackChargeTime()) {
                    float f = 1.0F;
                    if (this.guardianEntity.world.getDifficulty() == Difficulty.HARD) {
                        f += 2.0F;
                    }

                    if (this.guardianEntity.isElder()) {
                        f += 2.0F;
                    }

                    livingEntity.takeDamage(DamageSource.magic(this.guardianEntity, this.guardianEntity), f);
                    livingEntity.takeDamage(
                        DamageSource.mob(this.guardianEntity), (float)this.guardianEntity.getAttribute(EntityAttributes.ATTACK_DAMAGE).get()
                    );
                    this.guardianEntity.setAttackTarget(null);
                } else if (this.attackChargeTicks >= 60 && this.attackChargeTicks % 20 == 0) {
                }

                super.tick();
            }
        }
    }

    static class GuardianMovementControl extends MovementControl {
        private GuardianEntity guardianEntity;

        public GuardianMovementControl(GuardianEntity guardianEntity) {
            super(guardianEntity);
            this.guardianEntity = guardianEntity;
        }

        @Override
        public void tick() {
            if (this.operation == MovementControl.Operation.MOVE_TO && !this.guardianEntity.getNavigation().isDone()) {
                double d = this.x - this.guardianEntity.x;
                double e = this.y - this.guardianEntity.y;
                double f = this.z - this.guardianEntity.z;
                double g = d * d + e * e + f * f;
                g = MathHelper.sqrt(g);
                e /= g;
                float h = (float)(MathHelper.fastAtan2(f, d) * 180.0 / (float) Math.PI) - 90.0F;
                this.guardianEntity.yaw = this.clampAndWrapAngle(this.guardianEntity.yaw, h, 30.0F);
                this.guardianEntity.bodyYaw = this.guardianEntity.yaw;
                float i = (float)(this.speed * this.guardianEntity.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                this.guardianEntity.setSpeed(this.guardianEntity.getSpeed() + (i - this.guardianEntity.getSpeed()) * 0.125F);
                double j = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.5) * 0.05;
                double k = Math.cos(this.guardianEntity.yaw * (float) Math.PI / 180.0F);
                double l = Math.sin(this.guardianEntity.yaw * (float) Math.PI / 180.0F);
                this.guardianEntity.velocityX += j * k;
                this.guardianEntity.velocityZ += j * l;
                j = Math.sin((this.guardianEntity.ticks + this.guardianEntity.getNetworkId()) * 0.75) * 0.05;
                this.guardianEntity.velocityY += j * (l + k) * 0.25;
                this.guardianEntity.velocityY = this.guardianEntity.velocityY + this.guardianEntity.getSpeed() * e * 0.1;
                LookControl lookControl = this.guardianEntity.getLookControl();
                double m = this.guardianEntity.x + d / g * 2.0;
                double n = this.guardianEntity.getEyeHeight() + this.guardianEntity.y + e / g * 1.0;
                double o = this.guardianEntity.z + f / g * 2.0;
                double p = lookControl.getLookX();
                double q = lookControl.getLookY();
                double r = lookControl.getLookZ();
                if (!lookControl.isLookingAtSpecificPosition()) {
                    p = m;
                    q = n;
                    r = o;
                }

                this.guardianEntity.getLookControl().lookAt(p + (m - p) * 0.125, q + (n - q) * 0.125, r + (o - r) * 0.125, 10.0F, 40.0F);
                this.guardianEntity.setMoving(true);
            } else {
                this.guardianEntity.setSpeed(0.0F);
                this.guardianEntity.setMoving(false);
            }
        }
    }

    static class GuardianTargetValidator implements Predicate<LivingEntity> {
        private GuardianEntity guardianEntity;

        public GuardianTargetValidator(GuardianEntity guardianEntity) {
            this.guardianEntity = guardianEntity;
        }

        public boolean apply(LivingEntity livingEntity) {
            return (livingEntity instanceof PlayerEntity || livingEntity instanceof SquidEntity) && livingEntity.squaredDistanceTo(this.guardianEntity) > 9.0;
        }
    }
}

