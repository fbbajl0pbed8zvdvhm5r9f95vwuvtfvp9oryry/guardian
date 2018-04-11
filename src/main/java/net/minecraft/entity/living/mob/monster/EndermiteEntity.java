package net.minecraft.entity.living.mob.monster;

import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class EndermiteEntity extends MonsterEntity {
    private int lifeTime;
    private boolean playerSpawned;

    public EndermiteEntity(World world) {
        super(EntityType.ENDERMITE, world);
        this.xpDrop = 3;
        this.setSize(0.4F, 0.3F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(3, new WaterAvoidingWanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public float getEyeHeight() {
        return 0.1F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(8.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(2.0);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ENDERMITE_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ENDERMITE_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDERMITE_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_ENDERMITE_STEP, 0.15F, 1.0F);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ENDERMITE;
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "endermite");
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.lifeTime = nbtCompound.getInt("Lifetime");
        this.playerSpawned = nbtCompound.getBoolean("PlayerSpawned");
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("Lifetime", this.lifeTime);
        nbtCompound.putBoolean("PlayerSpawned", this.playerSpawned);
    }

    @Override
    public void tick() {
        this.bodyYaw = this.yaw;
        super.tick();
    }

    @Override
    public void setBodyYaw(float f) {
        this.yaw = f;
        super.setBodyYaw(f);
    }

    @Override
    public double getRideHeight() {
        return 0.1;
    }

    public boolean isPlayerSpawned() {
        return this.playerSpawned;
    }

    public void setPlayerSpawned(boolean bl) {
        this.playerSpawned = bl;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.world.isClient) {
            for (int i = 0; i < 2; i++) {
                this.world
                    .addParticle(
                        ParticleTypes.PORTAL,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        (this.random.nextDouble() - 0.5) * 2.0,
                        -this.random.nextDouble(),
                        (this.random.nextDouble() - 0.5) * 2.0
                    );
            }
        } else {
            if (!this.isPersistent()) {
                this.lifeTime++;
            }

            if (this.lifeTime >= 2400) {
                this.remove();
            }
        }
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        if (super.m_73413713(worldAccess)) {
            PlayerEntity playerEntity = worldAccess.getNearestPlayer(this, 5.0);
            return playerEntity == null;
        } else {
            return false;
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }
}

