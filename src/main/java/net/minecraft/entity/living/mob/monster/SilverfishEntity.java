package net.minecraft.entity.living.mob.monster;

import java.util.EnumSet;
import java.util.Random;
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
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.unmapped.C_31453009;
import net.minecraft.unmapped.C_33411697;
import net.minecraft.unmapped.C_40419101;
import net.minecraft.unmapped.C_76709098;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.GameRules;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;

public class SilverfishEntity extends MonsterEntity {
    private static final C_33411697 f_92259942 = new C_33411697().m_19840068(5.0).m_04264265();
    private SilverfishEntity.WakeUpFriendsGoal wakeUpFriendsGoal;

    public SilverfishEntity(EntityType<? extends SilverfishEntity> entityType, World world) {
        super(entityType, world);
    }

    @Override
    protected void initGoals() {
        this.wakeUpFriendsGoal = new SilverfishEntity.WakeUpFriendsGoal(this);
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(3, this.wakeUpFriendsGoal);
        this.goalSelector.addGoal(4, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(5, new SilverfishEntity.InfestStoneGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this).m_30474081());
        this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    public double getRideHeight() {
        return 0.1;
    }

    @Override
    protected float m_86089714(C_76709098 c_76709098, C_40419101 c_40419101) {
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
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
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

    public static boolean m_53691164(EntityType<SilverfishEntity> entityType, WorldAccess worldAccess, C_31453009 c_31453009, BlockPos blockPos, Random random) {
        if (m_57917779(entityType, worldAccess, c_31453009, blockPos, random)) {
            PlayerEntity playerEntity = worldAccess.m_74058616(f_92259942, blockPos.getX() + 0.5, blockPos.getY() + 0.5, blockPos.getZ() + 0.5);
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
            this.setControls(EnumSet.of(Goal.C_33472295.MOVE));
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
            if (this.entity.world.getGameRules().getBoolean(GameRules.MOB_GRIEFING) && random.nextInt(10) == 0) {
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
                                if (world.getGameRules().getBoolean(GameRules.MOB_GRIEFING)) {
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

