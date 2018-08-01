package net.minecraft.entity.living.mob;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.GoToEntityTargetGoal;
import net.minecraft.entity.ai.goal.IronGolemLookGoal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.TrackIronGolemTargetGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageAtNightGoal;
import net.minecraft.entity.ai.goal.WanderThroughVillageGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.monster.CreeperEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.BlockParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluids;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.NaturalSpawner;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;
import net.minecraft.world.village.Village;

public class IronGolemEntity extends GolemEntity {
    protected static final DataAttribute<Byte> PLAYER_CREATED = SyncedData.registerSerializer(IronGolemEntity.class, DataSerializers.BYTE);
    private int mobTickCooldown;
    @Nullable
    private Village village;
    private int attackTicksLeft;
    private int lookingAtVillagerTicksLeft;

    public IronGolemEntity(World world) {
        super(EntityType.IRON_GOLEM, world);
        this.setSize(1.4F, 2.7F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true));
        this.goalSelector.addGoal(2, new GoToEntityTargetGoal(this, 0.9, 32.0F));
        this.goalSelector.addGoal(3, new WanderThroughVillageAtNightGoal(this, 0.6, true));
        this.goalSelector.addGoal(4, new WanderThroughVillageGoal(this, 1.0));
        this.goalSelector.addGoal(5, new IronGolemLookGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(7, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new TrackIronGolemTargetGoal(this));
        this.targetSelector.addGoal(2, new RevengeGoal(this, false));
        this.targetSelector
            .addGoal(
                3,
                new ActiveTargetGoal<>(
                    this,
                    MobEntity.class,
                    10,
                    false,
                    true,
                    mobEntity -> mobEntity != null && Monster.VISIBLE_MONSTER_FILTER.test(mobEntity) && !(mobEntity instanceof CreeperEntity)
                )
            );
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(PLAYER_CREATED, (byte)0);
    }

    @Override
    protected void mobAiTick() {
        if (--this.mobTickCooldown <= 0) {
            this.mobTickCooldown = 70 + this.random.nextInt(50);
            this.village = this.world.getVillages().getNearestVillage(new BlockPos(this), 32);
            if (this.village == null) {
                this.resetVillageRadius();
            } else {
                BlockPos blockPos = this.village.getCenter();
                this.setVillagePosAndRadius(blockPos, (int)(this.village.getRadius() * 0.6F));
            }
        }

        super.mobAiTick();
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(100.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.25);
        this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).setBase(1.0);
    }

    @Override
    protected int updateBreathUnderwater(int i) {
        return i;
    }

    @Override
    protected void pushAway(Entity entity) {
        if (entity instanceof Monster && !(entity instanceof CreeperEntity) && this.getRandom().nextInt(20) == 0) {
            this.setAttackTarget((LivingEntity)entity);
        }

        super.pushAway(entity);
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.attackTicksLeft > 0) {
            this.attackTicksLeft--;
        }

        if (this.lookingAtVillagerTicksLeft > 0) {
            this.lookingAtVillagerTicksLeft--;
        }

        if (this.velocityX * this.velocityX + this.velocityZ * this.velocityZ > 2.5000003E-7F && this.random.nextInt(5) == 0) {
            int i = MathHelper.floor(this.x);
            int j = MathHelper.floor(this.y - 0.2F);
            int k = MathHelper.floor(this.z);
            BlockState blockState = this.world.getBlockState(new BlockPos(i, j, k));
            if (!blockState.isAir()) {
                this.world
                    .addParticle(
                        new BlockParticleOptions(ParticleTypes.BLOCK, blockState),
                        this.x + (this.random.nextFloat() - 0.5) * this.width,
                        this.getShape().minY + 0.1,
                        this.z + (this.random.nextFloat() - 0.5) * this.width,
                        4.0 * (this.random.nextFloat() - 0.5),
                        0.5,
                        (this.random.nextFloat() - 0.5) * 4.0
                    );
            }
        }
    }

    @Override
    public boolean canAttack(Class<? extends LivingEntity> class_) {
        if (this.isPlayerCreated() && PlayerEntity.class.isAssignableFrom(class_)) {
            return false;
        } else {
            return class_ == CreeperEntity.class ? false : super.canAttack(class_);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putBoolean("PlayerCreated", this.isPlayerCreated());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setPlayerCreated(nbtCompound.getBoolean("PlayerCreated"));
    }

    @Override
    public boolean tryDamage(Entity entity) {
        this.attackTicksLeft = 10;
        this.world.doEntityEvent(this, (byte)4);
        boolean bl = entity.takeDamage(DamageSource.mob(this), 7 + this.random.nextInt(15));
        if (bl) {
            entity.velocityY += 0.4F;
            this.damageEntity(this, entity);
        }

        this.playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.0F);
        return bl;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 4) {
            this.attackTicksLeft = 10;
            this.playSound(SoundEvents.ENTITY_IRONGOLEM_ATTACK, 1.0F, 1.0F);
        } else if (b == 11) {
            this.lookingAtVillagerTicksLeft = 400;
        } else if (b == 34) {
            this.lookingAtVillagerTicksLeft = 0;
        } else {
            super.doEvent(b);
        }
    }

    public Village getVillage() {
        return this.village;
    }

    public void setLookingAtVillager(boolean bl) {
        if (bl) {
            this.lookingAtVillagerTicksLeft = 400;
            this.world.doEntityEvent(this, (byte)11);
        } else {
            this.lookingAtVillagerTicksLeft = 0;
            this.world.doEntityEvent(this, (byte)34);
        }
    }

    @Environment(EnvType.CLIENT)
    public int getAttackTicksLeft() {
        return this.attackTicksLeft;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_IRONGOLEM_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_IRONGOLEM_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_IRONGOLEM_STEP, 1.0F, 1.0F);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.IRON_GOLEM;
    }

    public int getLookingAtVillagerTicks() {
        return this.lookingAtVillagerTicksLeft;
    }

    public boolean isPlayerCreated() {
        return (this.syncedData.get(PLAYER_CREATED) & 1) != 0;
    }

    public void setPlayerCreated(boolean bl) {
        byte b = this.syncedData.get(PLAYER_CREATED);
        if (bl) {
            this.syncedData.set(PLAYER_CREATED, (byte)(b | 1));
        } else {
            this.syncedData.set(PLAYER_CREATED, (byte)(b & -2));
        }
    }

    @Override
    public void die(DamageSource damageSource) {
        if (!this.isPlayerCreated() && this.attackingPlayer != null && this.village != null) {
            this.village.updateReputation(this.attackingPlayer.getGameProfile().getName(), -5);
        }

        super.die(damageSource);
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        BlockPos blockPos = new BlockPos(this.x, this.y, this.z);
        BlockState blockState = worldView.getBlockState(blockPos);
        BlockState blockState2 = worldView.getBlockState(blockPos.down());
        BlockState blockState3 = worldView.getBlockState(blockPos.up());
        return blockState2.isFullBlock()
            && NaturalSpawner.canSpawnInside(blockState3, blockState3.getFluidState())
            && NaturalSpawner.canSpawnInside(blockState, Fluids.EMPTY.defaultState())
            && worldView.hasNoCollisions(this, this.getShape())
            && worldView.isUnobstructed(this, this.getShape());
    }
}

