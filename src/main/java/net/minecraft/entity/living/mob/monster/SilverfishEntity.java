package net.minecraft.entity.living.mob.monster;

import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.block.Block;
import net.minecraft.block.InfestedBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.MobType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class SilverfishEntity extends MonsterEntity {
    private SilverfishEntity.WakeUpFriendsGoal wakeUpFriendsGoal;

    public SilverfishEntity(World world) {
        super(EntityType.SILVERFISH, world);
        this.setSize(0.4F, 0.3F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "silverfish");
    }

    @Override
    protected void initGoals() {
        this.wakeUpFriendsGoal = new SilverfishEntity.WakeUpFriendsGoal(this);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, this.wakeUpFriendsGoal);
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new SilverfishEntity.InfestStoneGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public double getRideHeight() {
        return 0.1;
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
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(1.0);
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SILVERFISH_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_SILVERFISH_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SILVERFISH_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, Block block) {
        this.playSound(SoundEvents.ENTITY_SILVERFISH_STEP, 0.15F, 1.0F);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if ((damageSource instanceof EntityDamageSource || damageSource == DamageSource.MAGIC) && this.wakeUpFriendsGoal != null) {
            this.wakeUpFriendsGoal.onDamaged();
        }

        return super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SILVERFISH;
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
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return InfestedBlock.canBeInfested(worldView.getBlockState(blockPos.down())) ? 10.0F : super.getPathfindingFavor(blockPos, worldView);
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        if (super.m_73413713(worldAccess)) {
            PlayerEntity playerEntity = worldAccess.getNearestNonCreativePlayer(this, 5.0);
            return playerEntity == null;
        } else {
            return false;
        }
    }

    @Override
    public MobType getMobType() {
        return MobType.ARTHROPOD;
    }

    static class InfestStoneGoal extends WanderAroundGoal {
        private Direction dir;
        private boolean infest;

        public InfestStoneGoal(SilverfishEntity silverfishEntity) {
            super(silverfishEntity, 1.0, 10);
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            if (this.entity.getAttackTarget() != null) {
                return false;
            }

            if (!this.entity.getNavigation().isDone()) {
                return false;
            }

            Random random = this.entity.getRandom();
            if (this.entity.world.getGameRules().getBoolean("mobGriefing") && random.nextInt(10) == 0) {
                this.dir = Direction.pick(random);
                BlockPos blockPos = new BlockPos(this.entity.x, this.entity.y + 0.5, this.entity.z).offset(this.dir);
                BlockState blockState = this.entity.world.getBlockState(blockPos);
                if (InfestedBlock.canBeInfested(blockState)) {
                    this.infest = true;
                    return true;
                }
            }

            this.infest = false;
            return super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return this.infest ? false : super.shouldContinue();
        }

        @Override
        public void start() {
            if (!this.infest) {
                super.start();
            } else {
                WorldAccess worldAccess = this.entity.world;
                BlockPos blockPos = new BlockPos(this.entity.x, this.entity.y + 0.5, this.entity.z).offset(this.dir);
                BlockState blockState = worldAccess.getBlockState(blockPos);
                if (InfestedBlock.canBeInfested(blockState)) {
                    worldAccess.setBlockState(blockPos, InfestedBlock.byHost(blockState.getBlock()), 3);
                    this.entity.animateSpawn();
                    this.entity.remove();
                }
            }
        }
    }

    static class WakeUpFriendsGoal extends Goal {
        private final SilverfishEntity silverfish;
        private int cooldown;

        public WakeUpFriendsGoal(SilverfishEntity silverfishEntity) {
            this.silverfish = silverfishEntity;
        }

        public void onDamaged() {
            if (this.cooldown == 0) {
                this.cooldown = 20;
            }
        }

        @Override
        public boolean canStart() {
            return this.cooldown > 0;
        }

        @Override
        public void tick() {
            this.cooldown--;
            if (this.cooldown <= 0) {
                World world = this.silverfish.world;
                Random random = this.silverfish.getRandom();
                BlockPos blockPos = new BlockPos(this.silverfish);

                for (int i = 0; i <= 5 && i >= -5; i = (i <= 0 ? 1 : 0) - i) {
                    for (int j = 0; j <= 10 && j >= -10; j = (j <= 0 ? 1 : 0) - j) {
                        for (int k = 0; k <= 10 && k >= -10; k = (k <= 0 ? 1 : 0) - k) {
                            BlockPos blockPos2 = blockPos.add(j, i, k);
                            BlockState blockState = world.getBlockState(blockPos2);
                            Block block = blockState.getBlock();
                            if (block instanceof InfestedBlock) {
                                if (world.getGameRules().getBoolean("mobGriefing")) {
                                    world.breakBlock(blockPos2, true);
                                } else {
                                    world.setBlockState(blockPos2, ((InfestedBlock)block).getHost().defaultState(), 3);
                                }

                                if (random.nextBoolean()) {
                                    return;
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

