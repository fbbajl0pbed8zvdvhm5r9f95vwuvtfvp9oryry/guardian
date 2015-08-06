package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.GolemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class ShulkerEntity extends GolemEntity implements Monster {
    protected static final int ATTACH_FACE = SyncedData.registerEntity(ShulkerEntity.class);
    protected static final int POSITION = SyncedData.registerEntity(ShulkerEntity.class);
    protected static final int PEEK_DELAY = SyncedData.registerEntity(ShulkerEntity.class);
    public static final BlockPos f_51993849 = new BlockPos(Integer.MIN_VALUE, Integer.MIN_VALUE, Integer.MIN_VALUE);
    private float prevOpenProgress;
    private float openProgress;
    private BlockPos prevAttachedBlock;
    private int teleportLerpTimer;

    public ShulkerEntity(World world) {
        super(world);
        this.setSize(1.0F, 1.0F);
        this.lastBodyYaw = 180.0F;
        this.bodyYaw = 180.0F;
        this.immuneToFire = true;
        this.prevAttachedBlock = f_51993849;
        this.goalSelector.addGoal(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(4, new ShulkerEntity.ShootBulletGoal());
        this.goalSelector.addGoal(7, new ShulkerEntity.PeekGoal());
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ShulkerEntity.TargetPlayerGoal(this));
        this.targetSelector.addGoal(3, new ShulkerEntity.TargetOtherTeamGoal(this));
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(ATTACH_FACE, Byte.valueOf((byte)Direction.DOWN.getId()));
        this.syncedData.register(POSITION, f_51993849);
        this.syncedData.register(PEEK_DELAY, Byte.valueOf((byte)0));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(30.0);
    }

    @Override
    protected BodyControl createBodyControl() {
        return new ShulkerEntity.ShulkerBodyControl(this);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.syncedData.update(ATTACH_FACE, nbtCompound.getByte("AttachFace"));
        this.syncedData.update(PEEK_DELAY, nbtCompound.getByte("Peek"));
        if (nbtCompound.contains("APX")) {
            int i = nbtCompound.getInt("APX");
            int j = nbtCompound.getInt("APY");
            int k = nbtCompound.getInt("APZ");
            this.syncedData.update(POSITION, new BlockPos(i, j, k));
        } else {
            this.syncedData.update(POSITION, f_51993849);
        }
    }

    @Override
    public void tick() {
        super.tick();
        BlockPos blockPos = this.syncedData.getBlockPos(POSITION);
        if ((blockPos == null || f_51993849.equals(blockPos)) && !this.world.isClient) {
            blockPos = new BlockPos(this);
            this.syncedData.update(POSITION, blockPos);
        }

        if (!this.world.isClient) {
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getBlock() != Blocks.AIR) {
                if (blockState.getBlock() == Blocks.MOVING_BLOCK) {
                    Direction direction = blockState.get(PistonBaseBlock.FACING);
                    blockPos = blockPos.offset(direction);
                    this.syncedData.update(POSITION, blockPos);
                } else if (blockState.getBlock() == Blocks.PISTON_HEAD) {
                    Direction direction2 = blockState.get(PistonHeadBlock.FACING);
                    blockPos = blockPos.offset(direction2);
                    this.syncedData.update(POSITION, blockPos);
                } else {
                    this.tryTeleport();
                }
            }
        }

        if (!this.world.isClient) {
            BlockPos blockPos2 = blockPos.offset(this.getAttachedFace());
            if (!this.world.isSolidBlockingCube(blockPos2, false)) {
                boolean bl = false;

                for (Direction direction3 : Direction.values()) {
                    blockPos2 = blockPos.offset(direction3);
                    if (this.world.isSolidBlockingCube(blockPos2, false)) {
                        this.syncedData.update(ATTACH_FACE, (byte)direction3.getId());
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    this.tryTeleport();
                }
            }
        }

        float f = this.getPeekAmount() * 0.01F;
        this.prevOpenProgress = this.openProgress;
        if (this.openProgress > f) {
            this.openProgress = MathHelper.clamp(this.openProgress - 0.05F, f, 1.0F);
        } else if (this.openProgress < f) {
            this.openProgress = MathHelper.clamp(this.openProgress + 0.05F, 0.0F, f);
        }

        if (blockPos != null && !f_51993849.equals(blockPos)) {
            double d = this.openProgress - this.prevOpenProgress;
            double e = 0.0;
            double g = 0.0;
            double h = 0.0;
            if (this.world.isClient) {
                if (this.teleportLerpTimer > 0 && !f_51993849.equals(this.prevAttachedBlock)) {
                    this.teleportLerpTimer--;
                } else {
                    this.prevAttachedBlock = blockPos;
                }
            }

            this.prevX = this.lastX = this.x = blockPos.getX() + 0.5;
            this.prevY = this.lastY = this.y = blockPos.getY();
            this.prevZ = this.lastZ = this.z = blockPos.getZ() + 0.5;
            Direction direction4 = this.getAttachedFace();
            switch (direction4) {
                case DOWN:
                default:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0 + this.openProgress, this.z + 0.5));
                    g = d;
                    break;
                case UP:
                    this.setShape(new Box(this.x - 0.5, this.y - this.openProgress, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    g = -d;
                    break;
                case NORTH:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5 + this.openProgress));
                    h = d;
                    break;
                case SOUTH:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5 - this.openProgress, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    h = -d;
                    break;
                case WEST:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5 + this.openProgress, this.y + 1.0, this.z + 0.5));
                    e = d;
                    break;
                case EAST:
                    this.setShape(new Box(this.x - 0.5 - this.openProgress, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    e = -d;
            }

            if (d > 0.0) {
                List<Entity> list = this.world.getEntities(this, this.getShape());
                if (!list.isEmpty()) {
                    for (Entity entity : list) {
                        if (!(entity instanceof ShulkerEntity) && !entity.noClip) {
                            entity.move(e, g, h);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void setPosition(double d, double e, double f) {
        super.setPosition(d, e, f);
        if (this.syncedData != null) {
            BlockPos blockPos = this.syncedData.getBlockPos(POSITION);
            BlockPos blockPos2 = new BlockPos(d, e, f);
            if (!blockPos2.equals(blockPos)) {
                this.syncedData.update(POSITION, blockPos2);
                this.syncedData.update(PEEK_DELAY, (byte)0);
                this.velocityDirty = true;
            }
        }
    }

    protected boolean tryTeleport() {
        if (this.isNoAi()) {
            return true;
        }

        BlockPos blockPos = new BlockPos(this);

        for (int i = 0; i < 5; i++) {
            BlockPos blockPos2 = blockPos.add(8 - this.random.nextInt(17), 8 - this.random.nextInt(17), 8 - this.random.nextInt(17));
            if (blockPos2.getY() > 0 && this.world.isAir(blockPos2) && this.world.isWithinBorder(this.world.getWorldBorder(), this)) {
                boolean bl = false;

                for (Direction direction : Direction.values()) {
                    if (this.world.isSolidBlockingCube(blockPos2.offset(direction), false)) {
                        this.syncedData.update(ATTACH_FACE, (byte)direction.getId());
                        bl = true;
                        break;
                    }
                }

                if (bl) {
                    this.playSound("mob.endermen.portal", 1.0F, 1.0F);
                    this.syncedData.update(POSITION, blockPos2);
                    this.syncedData.update(PEEK_DELAY, (byte)0);
                    this.setAttackTarget(null);
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public void mobTick() {
        super.mobTick();
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        this.lastBodyYaw = 180.0F;
        this.bodyYaw = 180.0F;
        this.yaw = 180.0F;
    }

    @Override
    public void onDataValueChanged(int i) {
        if (i == POSITION && this.world.isClient) {
            BlockPos blockPos = this.getShulkerPos();
            if (!f_51993849.equals(blockPos)) {
                if (f_51993849.equals(this.prevAttachedBlock)) {
                    this.prevAttachedBlock = blockPos;
                } else {
                    this.teleportLerpTimer = 6;
                }

                this.prevX = this.lastX = this.x = blockPos.getX() + 0.5;
                this.prevY = this.lastY = this.y = blockPos.getY();
                this.prevZ = this.lastZ = this.z = blockPos.getZ() + 0.5;
            }
        }

        super.onDataValueChanged(i);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpSteps = 0;
    }

    @Override
    public int getArmorProtection() {
        return this.getPeekAmount() == 0 ? 20 : super.getArmorProtection();
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.getPeekAmount() == 0) {
            Entity entity = damageSource.getSource();
            if (entity instanceof AbstractArrowEntity) {
                return false;
            }
        }

        if (super.takeDamage(damageSource, f)) {
            if (this.getHealth() < this.getMaxHealth() * 0.5 && this.random.nextInt(4) == 0) {
                this.tryTeleport();
            }

            return true;
        } else {
            return false;
        }
    }

    @Override
    public Box getCollisionShape() {
        return this.isAlive() ? this.getShape() : null;
    }

    public Direction getAttachedFace() {
        return Direction.byId(this.syncedData.getByte(ATTACH_FACE));
    }

    public BlockPos getShulkerPos() {
        return this.syncedData.getBlockPos(POSITION);
    }

    public void setShulkerPos(BlockPos blockPos) {
        this.syncedData.update(POSITION, blockPos);
    }

    public int getPeekAmount() {
        return this.syncedData.getByte(PEEK_DELAY);
    }

    public void setPeekAmount(int i) {
        this.syncedData.update(PEEK_DELAY, (byte)i);
    }

    @Environment(EnvType.CLIENT)
    public float getOpenProgress(float f) {
        return this.prevOpenProgress + (this.openProgress - this.prevOpenProgress) * f;
    }

    @Environment(EnvType.CLIENT)
    public int getTeleportLerpTimer() {
        return this.teleportLerpTimer;
    }

    @Environment(EnvType.CLIENT)
    public BlockPos getPrevAttachedBlock() {
        return this.prevAttachedBlock;
    }

    @Override
    public float getEyeHeight() {
        return 0.5F;
    }

    @Override
    public int getLookPitchSpeed() {
        return 180;
    }

    @Override
    public int getMaxHeadRotation() {
        return 180;
    }

    @Override
    public void push(Entity entity) {
    }

    @Environment(EnvType.CLIENT)
    public boolean isAttachedToBlock() {
        return !f_51993849.equals(this.prevAttachedBlock) && !f_51993849.equals(this.getShulkerPos());
    }

    class PeekGoal extends Goal {
        private int counter;

        private PeekGoal() {
        }

        @Override
        public boolean canStart() {
            return ShulkerEntity.this.getAttackTarget() == null && ShulkerEntity.this.random.nextInt(40) == 0;
        }

        @Override
        public boolean shouldContinue() {
            return ShulkerEntity.this.getAttackTarget() == null && this.counter > 0;
        }

        @Override
        public void start() {
            this.counter = 20 * (1 + ShulkerEntity.this.random.nextInt(3));
            ShulkerEntity.this.setPeekAmount(30);
        }

        @Override
        public void stop() {
            if (ShulkerEntity.this.getAttackTarget() == null) {
                ShulkerEntity.this.setPeekAmount(0);
            }
        }

        @Override
        public void tick() {
            this.counter--;
        }
    }

    class ShootBulletGoal extends Goal {
        private int counter;

        public ShootBulletGoal() {
            this.setControls(3);
        }

        @Override
        public boolean canStart() {
            LivingEntity livingEntity = ShulkerEntity.this.getAttackTarget();
            return livingEntity != null && livingEntity.isAlive();
        }

        @Override
        public void start() {
            this.counter = 20;
            ShulkerEntity.this.setPeekAmount(100);
        }

        @Override
        public void stop() {
            ShulkerEntity.this.setPeekAmount(0);
        }

        @Override
        public void tick() {
            this.counter--;
            LivingEntity livingEntity = ShulkerEntity.this.getAttackTarget();
            ShulkerEntity.this.getLookControl().setLookatValues(livingEntity, 180.0F, 180.0F);
            double d = ShulkerEntity.this.squaredDistanceTo(livingEntity);
            if (d < 400.0) {
                if (this.counter <= 0) {
                    this.counter = 20 + ShulkerEntity.this.random.nextInt(10) * 20 / 2;
                    ShulkerBulletEntity shulkerBulletEntity = new ShulkerBulletEntity(
                        ShulkerEntity.this.world, ShulkerEntity.this, livingEntity, ShulkerEntity.this.getAttachedFace().getAxis()
                    );
                    ShulkerEntity.this.world.addEntity(shulkerBulletEntity);
                    ShulkerEntity.this.playSound(
                        "mob.ghast.fireball", 2.0F, (ShulkerEntity.this.random.nextFloat() - ShulkerEntity.this.random.nextFloat()) * 0.2F + 1.0F
                    );
                }
            } else {
                ShulkerEntity.this.setAttackTarget(null);
            }

            super.tick();
        }
    }

    class ShulkerBodyControl extends BodyControl {
        public ShulkerBodyControl(LivingEntity livingEntity) {
            super(livingEntity);
        }

        @Override
        public void tick() {
        }
    }

    static class TargetOtherTeamGoal extends ActiveTargetGoal<LivingEntity> {
        public TargetOtherTeamGoal(ShulkerEntity shulkerEntity) {
            super(shulkerEntity, LivingEntity.class, 10, true, false, new Predicate<LivingEntity>() {
                public boolean apply(LivingEntity livingEntity) {
                    return livingEntity instanceof Monster;
                }
            });
        }

        @Override
        public boolean canStart() {
            return this.mob.getTeam() == null ? false : super.canStart();
        }

        @Override
        protected Box getSearchBox(double d) {
            Direction direction = ((ShulkerEntity)this.mob).getAttachedFace();
            if (direction.getAxis() == Direction.Axis.X) {
                return this.mob.getShape().grown(4.0, d, d);
            } else {
                return direction.getAxis() == Direction.Axis.Z ? this.mob.getShape().grown(d, d, 4.0) : this.mob.getShape().grown(d, 4.0, d);
            }
        }
    }

    static class TargetPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
        public TargetPlayerGoal(ShulkerEntity shulkerEntity) {
            super(shulkerEntity, PlayerEntity.class, true);
        }

        @Override
        protected Box getSearchBox(double d) {
            Direction direction = ((ShulkerEntity)this.mob).getAttachedFace();
            if (direction.getAxis() == Direction.Axis.X) {
                return this.mob.getShape().grown(4.0, d, d);
            } else {
                return direction.getAxis() == Direction.Axis.Z ? this.mob.getShape().grown(d, d, 4.0) : this.mob.getShape().grown(d, 4.0, d);
            }
        }
    }
}

