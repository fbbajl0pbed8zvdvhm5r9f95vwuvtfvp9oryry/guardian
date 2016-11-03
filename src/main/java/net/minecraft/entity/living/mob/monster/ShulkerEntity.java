package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import java.util.List;
import java.util.UUID;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Blocks;
import net.minecraft.block.PistonBaseBlock;
import net.minecraft.block.PistonHeadBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.ai.control.BodyControl;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.GolemEntity;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.ShulkerBulletEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.Difficulty;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class ShulkerEntity extends GolemEntity implements Monster {
    private static final UUID ARMOR_BONUS_UUID = UUID.fromString("7E0292F2-9434-48D5-A29F-9583AF7DF27F");
    private static final AttributeModifier ARMOR_BONUS = new AttributeModifier(ARMOR_BONUS_UUID, "Covered armor bonus", 20.0, 0).setSerialized(false);
    protected static final DataAttribute<Direction> ATTACH_FACE = SyncedData.registerSerializer(ShulkerEntity.class, DataSerializers.DIRECTION);
    protected static final DataAttribute<Optional<BlockPos>> POSITION = SyncedData.registerSerializer(ShulkerEntity.class, DataSerializers.OPTIONAL_BLOCK_POS);
    protected static final DataAttribute<Byte> PEEK_DELAY = SyncedData.registerSerializer(ShulkerEntity.class, DataSerializers.BYTE);
    protected static final DataAttribute<Byte> SHELL_COLOR = SyncedData.registerSerializer(ShulkerEntity.class, DataSerializers.BYTE);
    public static final DyeColor DEFAULT_SHELL_COLOR = DyeColor.PURPLE;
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
        this.prevAttachedBlock = null;
        this.xpDrop = 5;
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        this.bodyYaw = 180.0F;
        this.lastBodyYaw = 180.0F;
        this.yaw = 180.0F;
        this.lastYaw = 180.0F;
        this.headYaw = 180.0F;
        this.lastHeadYaw = 180.0F;
        return super.initialize(localDifficulty, entityData);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(4, new ShulkerEntity.ShootBulletGoal());
        this.goalSelector.addGoal(7, new ShulkerEntity.PeekGoal());
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true));
        this.targetSelector.addGoal(2, new ShulkerEntity.TargetPlayerGoal(this));
        this.targetSelector.addGoal(3, new ShulkerEntity.TargetOtherTeamGoal(this));
    }

    @Override
    protected boolean makesSteps() {
        return false;
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.MOBS;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_SHULKER_AMBIENT;
    }

    @Override
    public void playAmbientSound() {
        if (!this.isClosed()) {
            super.playAmbientSound();
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_SHULKER_DEATH;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return this.isClosed() ? SoundEvents.ENTITY_SHULKER_HURT_CLOSED : SoundEvents.ENTITY_SHULKER_HURT;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(ATTACH_FACE, Direction.DOWN);
        this.syncedData.register(POSITION, Optional.absent());
        this.syncedData.register(PEEK_DELAY, (byte)0);
        this.syncedData.register(SHELL_COLOR, (byte)DEFAULT_SHELL_COLOR.getId());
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

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, ShulkerEntity.class);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.syncedData.set(ATTACH_FACE, Direction.byId(nbtCompound.getByte("AttachFace")));
        this.syncedData.set(PEEK_DELAY, nbtCompound.getByte("Peek"));
        this.syncedData.set(SHELL_COLOR, nbtCompound.getByte("Color"));
        if (nbtCompound.contains("APX")) {
            int i = nbtCompound.getInt("APX");
            int j = nbtCompound.getInt("APY");
            int k = nbtCompound.getInt("APZ");
            this.syncedData.set(POSITION, Optional.of(new BlockPos(i, j, k)));
        } else {
            this.syncedData.set(POSITION, Optional.absent());
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putByte("AttachFace", (byte)this.syncedData.get(ATTACH_FACE).getId());
        nbtCompound.putByte("Peek", this.syncedData.get(PEEK_DELAY));
        nbtCompound.putByte("Color", this.syncedData.get(SHELL_COLOR));
        BlockPos blockPos = this.getShulkerPos();
        if (blockPos != null) {
            nbtCompound.putInt("APX", blockPos.getX());
            nbtCompound.putInt("APY", blockPos.getY());
            nbtCompound.putInt("APZ", blockPos.getZ());
        }
    }

    @Override
    public void tick() {
        super.tick();
        BlockPos blockPos = this.syncedData.get(POSITION).orNull();
        if (blockPos == null && !this.world.isClient) {
            blockPos = new BlockPos(this);
            this.syncedData.set(POSITION, Optional.of(blockPos));
        }

        if (this.isRiding()) {
            blockPos = null;
            float f = this.getMount().yaw;
            this.yaw = f;
            this.bodyYaw = f;
            this.lastBodyYaw = f;
            this.teleportLerpTimer = 0;
        } else if (!this.world.isClient) {
            BlockState blockState = this.world.getBlockState(blockPos);
            if (blockState.getMaterial() != Material.AIR) {
                if (blockState.getBlock() == Blocks.MOVING_BLOCK) {
                    Direction direction = blockState.get(PistonBaseBlock.FACING);
                    if (this.world.isAir(blockPos.offset(direction))) {
                        blockPos = blockPos.offset(direction);
                        this.syncedData.set(POSITION, Optional.of(blockPos));
                    } else {
                        this.tryTeleport();
                    }
                } else if (blockState.getBlock() == Blocks.PISTON_HEAD) {
                    Direction direction2 = blockState.get(PistonHeadBlock.FACING);
                    if (this.world.isAir(blockPos.offset(direction2))) {
                        blockPos = blockPos.offset(direction2);
                        this.syncedData.set(POSITION, Optional.of(blockPos));
                    } else {
                        this.tryTeleport();
                    }
                } else {
                    this.tryTeleport();
                }
            }

            BlockPos blockPos2 = blockPos.offset(this.getAttachedFace());
            if (!this.world.isSolidBlockingCube(blockPos2, false)) {
                boolean bl = false;

                for (Direction direction3 : Direction.values()) {
                    blockPos2 = blockPos.offset(direction3);
                    if (this.world.isSolidBlockingCube(blockPos2, false)) {
                        this.syncedData.set(ATTACH_FACE, direction3);
                        bl = true;
                        break;
                    }
                }

                if (!bl) {
                    this.tryTeleport();
                }
            }

            BlockPos blockPos3 = blockPos.offset(this.getAttachedFace().getOpposite());
            if (this.world.isSolidBlockingCube(blockPos3, false)) {
                this.tryTeleport();
            }
        }

        float g = this.getPeekAmount() * 0.01F;
        this.prevOpenProgress = this.openProgress;
        if (this.openProgress > g) {
            this.openProgress = MathHelper.clamp(this.openProgress - 0.05F, g, 1.0F);
        } else if (this.openProgress < g) {
            this.openProgress = MathHelper.clamp(this.openProgress + 0.05F, 0.0F, g);
        }

        if (blockPos != null) {
            if (this.world.isClient) {
                if (this.teleportLerpTimer > 0 && this.prevAttachedBlock != null) {
                    this.teleportLerpTimer--;
                } else {
                    this.prevAttachedBlock = blockPos;
                }
            }

            this.x = blockPos.getX() + 0.5;
            this.y = blockPos.getY();
            this.z = blockPos.getZ() + 0.5;
            this.lastX = this.x;
            this.lastY = this.y;
            this.lastZ = this.z;
            this.prevX = this.x;
            this.prevY = this.y;
            this.prevZ = this.z;
            double d = 0.5 - MathHelper.sin((0.5F + this.openProgress) * (float) Math.PI) * 0.5;
            double e = 0.5 - MathHelper.sin((0.5F + this.prevOpenProgress) * (float) Math.PI) * 0.5;
            double h = d - e;
            double i = 0.0;
            double j = 0.0;
            double k = 0.0;
            Direction direction4 = this.getAttachedFace();
            switch (direction4) {
                case DOWN:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0 + d, this.z + 0.5));
                    j = h;
                    break;
                case UP:
                    this.setShape(new Box(this.x - 0.5, this.y - d, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    j = -h;
                    break;
                case NORTH:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5 + d));
                    k = h;
                    break;
                case SOUTH:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5 - d, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    k = -h;
                    break;
                case WEST:
                    this.setShape(new Box(this.x - 0.5, this.y, this.z - 0.5, this.x + 0.5 + d, this.y + 1.0, this.z + 0.5));
                    i = h;
                    break;
                case EAST:
                    this.setShape(new Box(this.x - 0.5 - d, this.y, this.z - 0.5, this.x + 0.5, this.y + 1.0, this.z + 0.5));
                    i = -h;
            }

            if (h > 0.0) {
                List<Entity> list = this.world.getEntities(this, this.getShape());
                if (!list.isEmpty()) {
                    for (Entity entity : list) {
                        if (!(entity instanceof ShulkerEntity) && !entity.noClip) {
                            entity.move(MoverType.SHULKER, i, j, k);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void move(MoverType moverType, double d, double e, double f) {
        if (moverType == MoverType.SHULKER_BOX) {
            this.tryTeleport();
        } else {
            super.move(moverType, d, e, f);
        }
    }

    @Override
    public void setPosition(double d, double e, double f) {
        super.setPosition(d, e, f);
        if (this.syncedData != null && this.ticks != 0) {
            Optional<BlockPos> optional = this.syncedData.get(POSITION);
            Optional<BlockPos> optional2 = Optional.of(new BlockPos(d, e, f));
            if (!optional2.equals(optional)) {
                this.syncedData.set(POSITION, optional2);
                this.syncedData.set(PEEK_DELAY, (byte)0);
                this.velocityDirty = true;
            }
        }
    }

    protected boolean tryTeleport() {
        if (!this.isNoAi() && this.isAlive()) {
            BlockPos blockPos = new BlockPos(this);

            for (int i = 0; i < 5; i++) {
                BlockPos blockPos2 = blockPos.add(8 - this.random.nextInt(17), 8 - this.random.nextInt(17), 8 - this.random.nextInt(17));
                if (blockPos2.getY() > 0
                    && this.world.isAir(blockPos2)
                    && this.world.isWithinBorder(this.world.getWorldBorder(), this)
                    && this.world.getCollisions(this, new Box(blockPos2)).isEmpty()) {
                    boolean bl = false;

                    for (Direction direction : Direction.values()) {
                        if (this.world.isSolidBlockingCube(blockPos2.offset(direction), false)) {
                            this.syncedData.set(ATTACH_FACE, direction);
                            bl = true;
                            break;
                        }
                    }

                    if (bl) {
                        this.playSound(SoundEvents.ENTITY_SHULKER_TELEPORT, 1.0F, 1.0F);
                        this.syncedData.set(POSITION, Optional.of(blockPos2));
                        this.syncedData.set(PEEK_DELAY, (byte)0);
                        this.setAttackTarget(null);
                        return true;
                    }
                }
            }

            return false;
        } else {
            return true;
        }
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
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (POSITION.equals(dataAttribute) && this.world.isClient && !this.isRiding()) {
            BlockPos blockPos = this.getShulkerPos();
            if (blockPos != null) {
                if (this.prevAttachedBlock == null) {
                    this.prevAttachedBlock = blockPos;
                } else {
                    this.teleportLerpTimer = 6;
                }

                this.x = blockPos.getX() + 0.5;
                this.y = blockPos.getY();
                this.z = blockPos.getZ() + 0.5;
                this.lastX = this.x;
                this.lastY = this.y;
                this.lastZ = this.z;
                this.prevX = this.x;
                this.prevY = this.y;
                this.prevZ = this.z;
            }
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void lerpPositionAndAngles(double d, double e, double f, float g, float h, int i, boolean bl) {
        this.lerpSteps = 0;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isClosed()) {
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

    private boolean isClosed() {
        return this.getPeekAmount() == 0;
    }

    @Nullable
    @Override
    public Box getCollisionShape() {
        return this.isAlive() ? this.getShape() : null;
    }

    public Direction getAttachedFace() {
        return this.syncedData.get(ATTACH_FACE);
    }

    @Nullable
    public BlockPos getShulkerPos() {
        return this.syncedData.get(POSITION).orNull();
    }

    public void setShulkerPos(@Nullable BlockPos blockPos) {
        this.syncedData.set(POSITION, Optional.fromNullable(blockPos));
    }

    public int getPeekAmount() {
        return this.syncedData.get(PEEK_DELAY);
    }

    public void setPeekAmount(int i) {
        if (!this.world.isClient) {
            this.getAttribute(EntityAttributes.ARMOR).removeModifier(ARMOR_BONUS);
            if (i == 0) {
                this.getAttribute(EntityAttributes.ARMOR).addModifier(ARMOR_BONUS);
                this.playSound(SoundEvents.ENTITY_SHULKER_CLOSE, 1.0F, 1.0F);
            } else {
                this.playSound(SoundEvents.ENTITY_SHULKER_OPEN, 1.0F, 1.0F);
            }
        }

        this.syncedData.set(PEEK_DELAY, (byte)i);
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

    @Override
    public float getPickRadius() {
        return 0.0F;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.SHULKER;
    }

    @Environment(EnvType.CLIENT)
    public boolean isAttachedToBlock() {
        return this.prevAttachedBlock != null && this.getShulkerPos() != null;
    }

    @Environment(EnvType.CLIENT)
    public DyeColor getColor() {
        return DyeColor.byId(this.syncedData.get(SHELL_COLOR));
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
            return livingEntity != null && livingEntity.isAlive() ? ShulkerEntity.this.world.getDifficulty() != Difficulty.PEACEFUL : false;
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
            if (ShulkerEntity.this.world.getDifficulty() != Difficulty.PEACEFUL) {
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
                            SoundEvents.ENTITY_SHULKER_SHOOT,
                            2.0F,
                            (ShulkerEntity.this.random.nextFloat() - ShulkerEntity.this.random.nextFloat()) * 0.2F + 1.0F
                        );
                    }
                } else {
                    ShulkerEntity.this.setAttackTarget(null);
                }

                super.tick();
            }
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
                public boolean apply(@Nullable LivingEntity livingEntity) {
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

    class TargetPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
        public TargetPlayerGoal(ShulkerEntity shulkerEntity) {
            super(shulkerEntity, PlayerEntity.class, true);
        }

        @Override
        public boolean canStart() {
            return ShulkerEntity.this.world.getDifficulty() == Difficulty.PEACEFUL ? false : super.canStart();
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

