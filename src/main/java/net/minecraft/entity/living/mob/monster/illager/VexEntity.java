package net.minecraft.entity.living.mob.monster.illager;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.control.MovementControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TrackTargetGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class VexEntity extends MonsterEntity {
    protected static final DataAttribute<Byte> VEX_FLAGS = SyncedData.registerSerializer(VexEntity.class, DataSerializers.BYTE);
    private MobEntity summoner;
    @Nullable
    private BlockPos bounds;
    private boolean alive;
    private int ticksToLive;

    public VexEntity(World world) {
        super(EntityType.VEX, world);
        this.immuneToFire = true;
        this.movementControl = new VexEntity.VexMoveControl(this);
        this.setSize(0.4F, 0.8F);
        this.xpDrop = 3;
    }

    @Override
    public void move(MoverType moverType, double d, double e, double f) {
        super.move(moverType, d, e, f);
        this.checkBlockCollisions();
    }

    @Override
    public void tick() {
        this.noClip = true;
        super.tick();
        this.noClip = false;
        this.setNoGravity(true);
        if (this.alive && --this.ticksToLive <= 0) {
            this.ticksToLive = 20;
            this.takeDamage(DamageSource.STARVE, 1.0F);
        }
    }

    @Override
    protected void initGoals() {
        super.initGoals();
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(4, new VexEntity.ChargeTargetGoal());
        this.goalSelector.addGoal(8, new VexEntity.LookAtTargetGoal());
        this.goalSelector.addGoal(9, new LookAtEntityGoal(this, PlayerEntity.class, 3.0F, 1.0F));
        this.goalSelector.addGoal(10, new LookAtEntityGoal(this, MobEntity.class, 8.0F));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, VexEntity.class));
        this.targetSelector.addGoal(2, new VexEntity.TrackOwnerTargetGoal(this));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(14.0);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(4.0);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(VEX_FLAGS, (byte)0);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, "vex");
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        if (nbtCompound.contains("BoundX")) {
            this.bounds = new BlockPos(nbtCompound.getInt("BoundX"), nbtCompound.getInt("BoundY"), nbtCompound.getInt("BoundZ"));
        }

        if (nbtCompound.contains("LifeTicks")) {
            this.setTicksToLive(nbtCompound.getInt("LifeTicks"));
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        if (this.bounds != null) {
            nbtCompound.putInt("BoundX", this.bounds.getX());
            nbtCompound.putInt("BoundY", this.bounds.getY());
            nbtCompound.putInt("BoundZ", this.bounds.getZ());
        }

        if (this.alive) {
            nbtCompound.putInt("LifeTicks", this.ticksToLive);
        }
    }

    public MobEntity getSummoner() {
        return this.summoner;
    }

    @Nullable
    public BlockPos getBounds() {
        return this.bounds;
    }

    public void setBounds(@Nullable BlockPos blockPos) {
        this.bounds = blockPos;
    }

    private boolean areFlagsSet(int i) {
        int j = this.syncedData.get(VEX_FLAGS);
        return (j & i) != 0;
    }

    private void setVexFlag(int i, boolean bl) {
        int j = this.syncedData.get(VEX_FLAGS);
        if (bl) {
            j |= i;
        } else {
            j &= ~i;
        }

        this.syncedData.set(VEX_FLAGS, (byte)(j & 0xFF));
    }

    public boolean isCharging() {
        return this.areFlagsSet(1);
    }

    public void setCharging(boolean bl) {
        this.setVexFlag(1, bl);
    }

    public void setSummoner(MobEntity mobEntity) {
        this.summoner = mobEntity;
    }

    public void setTicksToLive(int i) {
        this.alive = true;
        this.ticksToLive = i;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_VEX_AMBIENT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_VEX_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_VEX_HURT;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.VEX;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getLightLevel() {
        return 15728880;
    }

    @Override
    public float getBrightness() {
        return 1.0F;
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable ItemStack itemStack) {
        this.addRandomEquipment(localDifficulty);
        this.enchantEquipment(localDifficulty);
        return super.initialize(localDifficulty, entityData, itemStack);
    }

    @Override
    protected void addRandomEquipment(LocalDifficulty localDifficulty) {
        this.setEquipment(EquipmentSlot.MAIN_HAND, new ItemStack(Items.IRON_SWORD));
        this.setInventoryDropChances(EquipmentSlot.MAIN_HAND, 0.0F);
    }

    class ChargeTargetGoal extends Goal {
        public ChargeTargetGoal() {
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            return VexEntity.this.getAttackTarget() != null && !VexEntity.this.getMovementControl().isMoving() && VexEntity.this.random.nextInt(7) == 0
                ? VexEntity.this.squaredDistanceTo(VexEntity.this.getAttackTarget()) > 4.0
                : false;
        }

        @Override
        public boolean shouldContinue() {
            return VexEntity.this.getMovementControl().isMoving()
                && VexEntity.this.isCharging()
                && VexEntity.this.getAttackTarget() != null
                && VexEntity.this.getAttackTarget().isAlive();
        }

        @Override
        public void start() {
            LivingEntity livingEntity = VexEntity.this.getAttackTarget();
            Vec3d vec3d = livingEntity.getEyePosition(1.0F);
            VexEntity.this.movementControl.update(vec3d.x, vec3d.y, vec3d.z, 1.0);
            VexEntity.this.setCharging(true);
            VexEntity.this.playSound(SoundEvents.ENTITY_VEX_CHARGE, 1.0F, 1.0F);
        }

        @Override
        public void stop() {
            VexEntity.this.setCharging(false);
        }

        @Override
        public void tick() {
            LivingEntity livingEntity = VexEntity.this.getAttackTarget();
            if (VexEntity.this.getShape().intersects(livingEntity.getShape())) {
                VexEntity.this.tryDamage(livingEntity);
                VexEntity.this.setCharging(false);
            } else {
                double d = VexEntity.this.squaredDistanceTo(livingEntity);
                if (d < 9.0) {
                    Vec3d vec3d = livingEntity.getEyePosition(1.0F);
                    VexEntity.this.movementControl.update(vec3d.x, vec3d.y, vec3d.z, 1.0);
                }
            }
        }
    }

    class LookAtTargetGoal extends Goal {
        public LookAtTargetGoal() {
            this.setControls(1);
        }

        @Override
        public boolean canStart() {
            return !VexEntity.this.getMovementControl().isMoving() && VexEntity.this.random.nextInt(7) == 0;
        }

        @Override
        public boolean shouldContinue() {
            return false;
        }

        @Override
        public void tick() {
            BlockPos blockPos = VexEntity.this.getBounds();
            if (blockPos == null) {
                blockPos = new BlockPos(VexEntity.this);
            }

            for (int i = 0; i < 3; i++) {
                BlockPos blockPos2 = blockPos.add(
                    VexEntity.this.random.nextInt(15) - 7, VexEntity.this.random.nextInt(11) - 5, VexEntity.this.random.nextInt(15) - 7
                );
                if (VexEntity.this.world.isAir(blockPos2)) {
                    VexEntity.this.movementControl.update(blockPos2.getX() + 0.5, blockPos2.getY() + 0.5, blockPos2.getZ() + 0.5, 0.25);
                    if (VexEntity.this.getAttackTarget() == null) {
                        VexEntity.this.getLookControl().lookAt(blockPos2.getX() + 0.5, blockPos2.getY() + 0.5, blockPos2.getZ() + 0.5, 180.0F, 20.0F);
                    }
                    break;
                }
            }
        }
    }

    class TrackOwnerTargetGoal extends TrackTargetGoal {
        public TrackOwnerTargetGoal(PathFinderMobEntity pathFinderMobEntity) {
            super(pathFinderMobEntity, false);
        }

        @Override
        public boolean canStart() {
            return VexEntity.this.summoner != null
                && VexEntity.this.summoner.getAttackTarget() != null
                && this.canTarget(VexEntity.this.summoner.getAttackTarget(), false);
        }

        @Override
        public void start() {
            VexEntity.this.setAttackTarget(VexEntity.this.summoner.getAttackTarget());
            super.start();
        }
    }

    class VexMoveControl extends MovementControl {
        public VexMoveControl(VexEntity vexEntity) {
            super(vexEntity);
        }

        @Override
        public void tick() {
            if (this.operation == MovementControl.Operation.MOVE_TO) {
                double d = this.x - VexEntity.this.x;
                double e = this.y - VexEntity.this.y;
                double f = this.z - VexEntity.this.z;
                double g = d * d + e * e + f * f;
                g = MathHelper.sqrt(g);
                if (g < VexEntity.this.getShape().getAverageSideLength()) {
                    this.operation = MovementControl.Operation.WAIT;
                    VexEntity.this.velocityX *= 0.5;
                    VexEntity.this.velocityY *= 0.5;
                    VexEntity.this.velocityZ *= 0.5;
                } else {
                    VexEntity.this.velocityX = VexEntity.this.velocityX + d / g * 0.05 * this.speed;
                    VexEntity.this.velocityY = VexEntity.this.velocityY + e / g * 0.05 * this.speed;
                    VexEntity.this.velocityZ = VexEntity.this.velocityZ + f / g * 0.05 * this.speed;
                    if (VexEntity.this.getAttackTarget() == null) {
                        VexEntity.this.yaw = -((float)MathHelper.fastAtan2(VexEntity.this.velocityX, VexEntity.this.velocityZ)) * (180.0F / (float)Math.PI);
                        VexEntity.this.bodyYaw = VexEntity.this.yaw;
                    } else {
                        double h = VexEntity.this.getAttackTarget().x - VexEntity.this.x;
                        double i = VexEntity.this.getAttackTarget().z - VexEntity.this.z;
                        VexEntity.this.yaw = -((float)MathHelper.fastAtan2(h, i)) * (180.0F / (float)Math.PI);
                        VexEntity.this.bodyYaw = VexEntity.this.yaw;
                    }
                }
            }
        }
    }
}

