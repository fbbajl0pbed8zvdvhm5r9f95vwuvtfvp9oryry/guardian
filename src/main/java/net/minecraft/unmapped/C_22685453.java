package net.minecraft.unmapped;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.LeavesBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.ai.pathing.PathFinder;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WalkNodeEvaluator;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.illager.IllagerEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.WeightedPicker;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class C_22685453 extends C_83927892 {
    private static final Predicate<Entity> f_80022100 = entity -> entity.isAlive() && !(entity instanceof C_22685453);
    private static final List<C_22685453.C_21696884> f_75004910 = Arrays.asList(
        new C_22685453.C_21696884(EntityType.PILLAGER, 55), new C_22685453.C_21696884(EntityType.VINDICATION_ILLAGER, 27)
    );
    private int f_54644473;
    private int f_25047401;
    private int f_54717482;

    public C_22685453(World world) {
        super(EntityType.ILLAGER_BEAST, world);
        this.setSize(1.95F, 2.2F);
        this.stepHeight = 1.0F;
        this.xpDrop = 20;
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(4, new C_22685453.C_23997068());
        this.goalSelector.addGoal(5, new WaterAvoidingWanderAroundGoal(this, 0.4));
        this.goalSelector.addGoal(6, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(2, new RevengeGoal(this, IllagerEntity.class).m_30474081());
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
        this.targetSelector.addGoal(4, new ActiveTargetGoal<>(this, VillagerEntity.class, true));
        this.targetSelector.addGoal(4, new ActiveTargetGoal<>(this, IronGolemEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(100.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3);
        this.getAttribute(EntityAttributes.KNOCKBACK_RESISTANCE).setBase(0.5);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(12.0);
        this.getAttribute(EntityAttributes.f_35907874).setBase(1.5);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(32.0);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("AttackTick", this.f_54644473);
        nbtCompound.putInt("StunTick", this.f_25047401);
        nbtCompound.putInt("RoarTick", this.f_54717482);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.f_54644473 = nbtCompound.getInt("AttackTick");
        this.f_25047401 = nbtCompound.getInt("StunTick");
        this.f_54717482 = nbtCompound.getInt("RoarTick");
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new C_22685453.C_73630529(this, world);
    }

    @Override
    public int getMaxHeadRotation() {
        return 45;
    }

    @Override
    public double getMountHeight() {
        return 2.1;
    }

    @Override
    public boolean canBeControlledByRider() {
        return true;
    }

    @Nullable
    @Override
    public Entity getControllingPassenger() {
        return this.getPassengers().isEmpty() ? null : this.getPassengers().get(0);
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ILLAGER_BEAST_ENTITIE;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.isDead()) {
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.0);
        } else {
            double d = this.getAttackTarget() != null ? 0.35 : 0.3;
            double e = this.getAttribute(EntityAttributes.MOVEMENT_SPEED).getBase();
            this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(e + (d - e) * 0.1);
        }

        if (this.collidingHorizontally && this.world.getGameRules().getBoolean("mobGriefing")) {
            boolean bl = false;
            Box box = this.getShape().expand(0.2);

            for (BlockPos.Mutable mutable : BlockPos.iterateRegionMutable(
                MathHelper.floor(box.minX),
                MathHelper.floor(box.minY),
                MathHelper.floor(box.minZ),
                MathHelper.floor(box.maxX),
                MathHelper.floor(box.maxY),
                MathHelper.floor(box.maxZ)
            )) {
                BlockState blockState = this.world.getBlockState(mutable);
                Block block = blockState.getBlock();
                if (block instanceof LeavesBlock) {
                    bl = this.world.breakBlock(mutable, true) || bl;
                }
            }

            if (!bl && this.onGround) {
                this.jump();
            }
        }

        if (this.f_54717482 > 0) {
            this.f_54717482--;
            if (this.f_54717482 == 10) {
                this.m_56897252();
            }
        }

        if (this.f_54644473 > 0) {
            this.f_54644473--;
        }

        if (this.f_25047401 > 0) {
            this.f_25047401--;
            this.m_25032882();
            if (this.f_25047401 == 0) {
                this.playSound(SoundEvents.ENTITY_ILLAGER_BEAST_ROAR, 1.0F, 1.0F);
                this.f_54717482 = 20;
            }
        }
    }

    private void m_25032882() {
        if (this.random.nextInt(6) == 0) {
            double d = this.x - this.width * Math.sin(this.bodyYaw * (float) (Math.PI / 180.0)) + (this.random.nextDouble() * 0.6 - 0.3);
            double e = this.y + this.height - 0.3;
            double f = this.z + this.width * Math.cos(this.bodyYaw * (float) (Math.PI / 180.0)) + (this.random.nextDouble() * 0.6 - 0.3);
            this.world.addParticle(ParticleTypes.ENTITY_EFFECT, d, e, f, 0.4980392156862745, 0.5137254901960784, 0.5725490196078431);
        }
    }

    @Override
    protected boolean isDead() {
        return super.isDead() || this.f_54644473 > 0 || this.f_25047401 > 0 || this.f_54717482 > 0;
    }

    @Override
    public boolean canSee(Entity entity) {
        return this.f_25047401 <= 0 && this.f_54717482 <= 0 ? super.canSee(entity) : false;
    }

    @Override
    protected void m_41889401(LivingEntity livingEntity) {
        if (this.f_54717482 == 0) {
            if (this.random.nextDouble() < 0.5) {
                this.f_25047401 = 40;
                this.playSound(SoundEvents.ENTITY_ILLAGER_BEAST_STUNNED, 1.0F, 1.0F);
                this.world.doEntityEvent(this, (byte)39);
                livingEntity.push(this);
            } else {
                this.m_23183576(livingEntity);
            }

            livingEntity.damaged = true;
        }
    }

    private void m_56897252() {
        if (this.isAlive()) {
            for (Entity entity : this.world.getEntities(LivingEntity.class, this.getShape().expand(4.0), f_80022100)) {
                if (!entity.equals(this)) {
                    entity.takeDamage(DamageSource.mob(this), 6.0F);
                    this.m_23183576(entity);
                }
            }

            Vec3d vec3d = this.getShape().center();

            for (int i = 0; i < 40; i++) {
                double d = this.random.nextGaussian() * 0.2;
                double e = this.random.nextGaussian() * 0.2;
                double f = this.random.nextGaussian() * 0.2;
                this.world.addParticle(ParticleTypes.POOF, vec3d.x, vec3d.y, vec3d.z, d, e, f);
            }
        }
    }

    private void m_23183576(Entity entity) {
        double d = entity.x - this.x;
        double e = entity.z - this.z;
        double f = d * d + e * e;
        entity.addVelocity(d / f * 4.0, 0.2, e / f * 4.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 4) {
            this.f_54644473 = 10;
            this.playSound(SoundEvents.ENTITY_ILLAGER_BEAST_ATTACK, 1.0F, 1.0F);
        } else if (b == 39) {
            this.f_25047401 = 40;
        }

        super.doEvent(b);
    }

    @Environment(EnvType.CLIENT)
    public int m_63953220() {
        return this.f_54644473;
    }

    @Environment(EnvType.CLIENT)
    public int m_00235517() {
        return this.f_25047401;
    }

    @Environment(EnvType.CLIENT)
    public int m_27642725() {
        return this.f_54717482;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        this.f_54644473 = 10;
        this.world.doEntityEvent(this, (byte)4);
        this.playSound(SoundEvents.ENTITY_ILLAGER_BEAST_ATTACK, 1.0F, 1.0F);
        return super.tryDamage(entity);
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_ILLAGER_BEAST_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_ILLAGER_BEAST_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ILLAGER_BEAST_DEATH;
    }

    @Override
    protected void playStepSound(BlockPos blockPos, BlockState blockState) {
        this.playSound(SoundEvents.ENTITY_ILLAGER_BEAST_STEP, 0.15F, 1.0F);
    }

    @Override
    public float getPathfindingFavor(BlockPos blockPos, WorldView worldView) {
        return worldView.getBlockState(blockPos.down()).getBlock() == Blocks.GRASS_BLOCK ? 10.0F : worldView.getBrightness(blockPos) - 0.5F;
    }

    @Override
    protected boolean canSpawnAtLightLevel() {
        return true;
    }

    @Override
    public boolean canSpawn(WorldAccess worldAccess, C_31453009 c_31453009) {
        int i = MathHelper.floor(this.x);
        int j = MathHelper.floor(this.getShape().minY);
        int k = MathHelper.floor(this.z);
        BlockPos blockPos = new BlockPos(i, j, k);
        Block block = worldAccess.getBlockState(blockPos.down()).getBlock();
        if (block != Blocks.GRASS_BLOCK && block != Blocks.SAND) {
            return false;
        } else {
            return worldAccess.getLight(LightType.BLOCK, blockPos) <= 8 && worldAccess.getLight(LightType.SKY, blockPos) >= 10
                ? super.canSpawn(worldAccess, c_31453009)
                : false;
        }
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return !worldView.containsFluid(this.getShape()) && worldView.hasNoCollisions(this, this.getShape());
    }

    @Override
    public EntityData initialize(
        WorldAccess worldAccess, LocalDifficulty localDifficulty, C_31453009 c_31453009, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound
    ) {
        if (c_31453009 == C_31453009.NATURAL) {
            this.m_82938612();
        }

        return super.initialize(worldAccess, localDifficulty, c_31453009, entityData, nbtCompound);
    }

    private void m_82938612() {
        LocalDifficulty localDifficulty = this.world.getLocalDifficulty(new BlockPos(this));
        C_22685453.C_21696884 c_21696884 = WeightedPicker.pick(this.random, f_75004910);
        C_83927892 c_83927892 = c_21696884.f_00361720.create(this.world);
        if (c_83927892 != null) {
            c_83927892.m_03458285(true);
            c_83927892.m_42342149();
            c_83927892.setPositionAndAngles(this.x, this.y, this.z, this.yaw, 0.0F);
            c_83927892.initialize(this.world, localDifficulty, C_31453009.NATURAL, null, null);
            this.world.addEntity(c_83927892);
            c_83927892.startRiding(this);
        }

        for (int i = 0; i < 3; i++) {
            C_22685453.C_21696884 c_216968842 = WeightedPicker.pick(this.random, f_75004910);
            MobEntity mobEntity = c_216968842.f_00361720.create(this.world);
            if (mobEntity != null) {
                double d = this.x + this.random.nextInt(5) - this.random.nextInt(5);
                double e = this.z + this.random.nextInt(5) - this.random.nextInt(5);
                mobEntity.setPosition(d, this.y, e);
                mobEntity.initialize(this.world, localDifficulty, C_31453009.NATURAL, null, null);
                this.world.addEntity(mobEntity);
            }
        }
    }

    public static class C_21696884 extends WeightedPicker.Entry {
        public EntityType<? extends C_83927892> f_00361720;

        public C_21696884(EntityType<? extends C_83927892> entityType, int i) {
            super(i);
            this.f_00361720 = entityType;
        }
    }

    class C_23997068 extends MeleeAttackGoal {
        public C_23997068() {
            super(C_22685453.this, 1.0, true);
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            float f = C_22685453.this.width - 0.1F;
            return f * 2.0F * (f * 2.0F) + livingEntity.width;
        }
    }

    static class C_54303514 extends WalkNodeEvaluator {
        private C_54303514() {
        }

        @Override
        protected PathBlockingType getBlockingType(BlockView blockView, boolean bl, boolean bl2, BlockPos blockPos, PathBlockingType pathBlockingType) {
            return pathBlockingType == PathBlockingType.LEAVES ? PathBlockingType.OPEN : super.getBlockingType(blockView, bl, bl2, blockPos, pathBlockingType);
        }
    }

    static class C_73630529 extends GroundPathNavigation {
        public C_73630529(MobEntity mobEntity, World world) {
            super(mobEntity, world);
        }

        @Override
        protected PathFinder createPathFinder() {
            this.nodeEvaluator = new C_22685453.C_54303514();
            return new PathFinder(this.nodeEvaluator);
        }
    }
}

