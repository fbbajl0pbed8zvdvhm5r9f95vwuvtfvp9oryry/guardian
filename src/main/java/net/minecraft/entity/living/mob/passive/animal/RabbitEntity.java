package net.minecraft.entity.living.mob.passive.animal;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.CarrotsBlock;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.AnimalBreedGoal;
import net.minecraft.entity.ai.goal.EscapeDangerGoal;
import net.minecraft.entity.ai.goal.GoToBlockGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.TemptGoal;
import net.minecraft.entity.ai.goal.WaterAvoidingWanderAroundGoal;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.passive.PassiveEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.WolfEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.datafix.DataFixerUpper;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.biome.DesertBiome;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class RabbitEntity extends AnimalEntity {
    private static final DataAttribute<Integer> RABBIT_TYPE = SyncedData.registerSerializer(RabbitEntity.class, DataSerializers.INTEGER);
    private int jumpTicks;
    private int jumpDuration;
    private boolean lastOnGround;
    private int jumpDelayTicks;
    private int ticksBeforeHungry;

    public RabbitEntity(World world) {
        super(world);
        this.setSize(0.4F, 0.5F);
        this.jumpControl = new RabbitEntity.JumpControl(this);
        this.movementControl = new RabbitEntity.MovementControl(this);
        this.setSpeed(0.0);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(1, new SwimGoal(this));
        this.goalSelector.addGoal(1, new RabbitEntity.PanicGoal(this, 2.2));
        this.goalSelector.addGoal(2, new AnimalBreedGoal(this, 0.8));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, Items.CARROT, false));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, Items.GOLDEN_CARROT, false));
        this.goalSelector.addGoal(3, new TemptGoal(this, 1.0, Item.byBlock(Blocks.YELLOW_FLOWER), false));
        this.goalSelector.addGoal(4, new RabbitEntity.FleeEntityGoal<>(this, PlayerEntity.class, 8.0F, 2.2, 2.2));
        this.goalSelector.addGoal(4, new RabbitEntity.FleeEntityGoal<>(this, WolfEntity.class, 10.0F, 2.2, 2.2));
        this.goalSelector.addGoal(4, new RabbitEntity.FleeEntityGoal<>(this, MonsterEntity.class, 4.0F, 2.2, 2.2));
        this.goalSelector.addGoal(5, new RabbitEntity.RaidFarmGoal(this));
        this.goalSelector.addGoal(6, new WaterAvoidingWanderAroundGoal(this, 0.6));
        this.goalSelector.addGoal(11, new LookAtEntityGoal(this, PlayerEntity.class, 10.0F));
    }

    @Override
    protected float getJumpStrength() {
        if (!this.collidingHorizontally && (!this.movementControl.isMoving() || !(this.movementControl.getY() > this.y + 0.5))) {
            Path path = this.entityNavigation.getPath();
            if (path != null && path.getCurrentIndex() < path.length()) {
                Vec3d vec3d = path.getCurrentPos(this);
                if (vec3d.y > this.y) {
                    return 0.5F;
                }
            }

            return this.movementControl.getSpeed() <= 0.6 ? 0.2F : 0.3F;
        } else {
            return 0.5F;
        }
    }

    @Override
    protected void jump() {
        super.jump();
        double d = this.movementControl.getSpeed();
        if (d > 0.0) {
            double e = this.velocityX * this.velocityX + this.velocityZ * this.velocityZ;
            if (e < 0.010000000000000002) {
                this.updateVelocity(0.0F, 1.0F, 0.1F);
            }
        }

        if (!this.world.isClient) {
            this.world.doEntityEvent(this, (byte)1);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getJumpCompletion(float f) {
        return this.jumpDuration == 0 ? 0.0F : (this.jumpTicks + f) / this.jumpDuration;
    }

    public void setSpeed(double d) {
        this.getNavigation().setSpeed(d);
        this.movementControl.update(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ(), d);
    }

    @Override
    public void setJumping(boolean bl) {
        super.setJumping(bl);
        if (bl) {
            this.playSound(this.getJumpSound(), this.getSoundVolume(), ((this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F) * 0.8F);
        }
    }

    public void setAction() {
        this.setJumping(true);
        this.jumpDuration = 10;
        this.jumpTicks = 0;
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(RABBIT_TYPE, 0);
    }

    @Override
    public void mobAiTick() {
        if (this.jumpDelayTicks > 0) {
            this.jumpDelayTicks--;
        }

        if (this.ticksBeforeHungry > 0) {
            this.ticksBeforeHungry = this.ticksBeforeHungry - this.random.nextInt(3);
            if (this.ticksBeforeHungry < 0) {
                this.ticksBeforeHungry = 0;
            }
        }

        if (this.onGround) {
            if (!this.lastOnGround) {
                this.setJumping(false);
                this.checkLandingDelay();
            }

            if (this.getSkin() == 99 && this.jumpDelayTicks == 0) {
                LivingEntity livingEntity = this.getAttackTarget();
                if (livingEntity != null && this.squaredDistanceTo(livingEntity) < 16.0) {
                    this.lookTowards(livingEntity.x, livingEntity.z);
                    this.movementControl.update(livingEntity.x, livingEntity.y, livingEntity.z, this.movementControl.getSpeed());
                    this.setAction();
                    this.lastOnGround = true;
                }
            }

            RabbitEntity.JumpControl jumpControl = (RabbitEntity.JumpControl)this.jumpControl;
            if (!jumpControl.isActive()) {
                if (this.movementControl.isMoving() && this.jumpDelayTicks == 0) {
                    Path path = this.entityNavigation.getPath();
                    Vec3d vec3d = new Vec3d(this.movementControl.getX(), this.movementControl.getY(), this.movementControl.getZ());
                    if (path != null && path.getCurrentIndex() < path.length()) {
                        vec3d = path.getCurrentPos(this);
                    }

                    this.lookTowards(vec3d.x, vec3d.z);
                    this.setAction();
                }
            } else if (!jumpControl.canJump()) {
                this.enableJumping();
            }
        }

        this.lastOnGround = this.onGround;
    }

    @Override
    public void tickSprintingEffect() {
    }

    private void lookTowards(double d, double e) {
        this.yaw = (float)(MathHelper.fastAtan2(e - this.z, d - this.x) * 180.0F / (float)Math.PI) - 90.0F;
    }

    private void enableJumping() {
        ((RabbitEntity.JumpControl)this.jumpControl).setCanJump(true);
    }

    private void disableJumping() {
        ((RabbitEntity.JumpControl)this.jumpControl).setCanJump(false);
    }

    private void setLandingDelay() {
        if (this.movementControl.getSpeed() < 2.2) {
            this.jumpDelayTicks = 10;
        } else {
            this.jumpDelayTicks = 1;
        }
    }

    private void checkLandingDelay() {
        this.setLandingDelay();
        this.disableJumping();
    }

    @Override
    public void mobTick() {
        super.mobTick();
        if (this.jumpTicks != this.jumpDuration) {
            this.jumpTicks++;
        } else if (this.jumpDuration != 0) {
            this.jumpTicks = 0;
            this.jumpDuration = 0;
            this.setJumping(false);
        }
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(3.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
    }

    public static void registerSchema(DataFixerUpper dataFixerUpper) {
        MobEntity.registerSchema(dataFixerUpper, RabbitEntity.class);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("RabbitType", this.getSkin());
        nbtCompound.putInt("MoreCarrotTicks", this.ticksBeforeHungry);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setVariant(nbtCompound.getInt("RabbitType"));
        this.ticksBeforeHungry = nbtCompound.getInt("MoreCarrotTicks");
    }

    protected SoundEvent getJumpSound() {
        return SoundEvents.ENTITY_RABBIT_JUMP;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return SoundEvents.ENTITY_RABBIT_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_RABBIT_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_RABBIT_DEATH;
    }

    @Override
    public boolean tryDamage(Entity entity) {
        if (this.getSkin() == 99) {
            this.playSound(SoundEvents.ENTITY_RABBIT_ATTACK, 1.0F, (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
            return entity.takeDamage(DamageSource.mob(this), 8.0F);
        } else {
            return entity.takeDamage(DamageSource.mob(this), 3.0F);
        }
    }

    @Override
    public SoundCategory getSoundCategory() {
        return this.getSkin() == 99 ? SoundCategory.MOBS : SoundCategory.ANIMALS;
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        return this.isInvulnerable(damageSource) ? false : super.takeDamage(damageSource, f);
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.RABBIT;
    }

    private boolean isTempting(Item item) {
        return item == Items.CARROT || item == Items.GOLDEN_CARROT || item == Item.byBlock(Blocks.YELLOW_FLOWER);
    }

    public RabbitEntity makeChild(PassiveEntity passiveEntity) {
        RabbitEntity rabbitEntity = new RabbitEntity(this.world);
        int i = this.getTypeFromPos();
        if (this.random.nextInt(20) != 0) {
            if (passiveEntity instanceof RabbitEntity && this.random.nextBoolean()) {
                i = ((RabbitEntity)passiveEntity).getSkin();
            } else {
                i = this.getSkin();
            }
        }

        rabbitEntity.setVariant(i);
        return rabbitEntity;
    }

    @Override
    public boolean isBreedingItem(ItemStack itemStack) {
        return this.isTempting(itemStack.getItem());
    }

    public int getSkin() {
        return this.syncedData.get(RABBIT_TYPE);
    }

    public void setVariant(int i) {
        if (i == 99) {
            this.getAttribute(EntityAttributes.ARMOR).setBase(8.0);
            this.goalSelector.addGoal(4, new RabbitEntity.EvilAttackGoal(this));
            this.targetSelector.addGoal(1, new RevengeGoal(this, false));
            this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, PlayerEntity.class, true));
            this.targetSelector.addGoal(2, new ActiveTargetGoal<>(this, WolfEntity.class, true));
            if (!this.hasCustomName()) {
                this.setCustomName(I18n.translate("entity.KillerBunny.name"));
            }
        }

        this.syncedData.set(RABBIT_TYPE, i);
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData) {
        entityData = super.initialize(localDifficulty, entityData);
        int i = this.getTypeFromPos();
        boolean bl = false;
        if (entityData instanceof RabbitEntity.Data) {
            i = ((RabbitEntity.Data)entityData).variant;
            bl = true;
        } else {
            entityData = new RabbitEntity.Data(i);
        }

        this.setVariant(i);
        if (bl) {
            this.setBreedingAge(-24000);
        }

        return entityData;
    }

    private int getTypeFromPos() {
        Biome biome = this.world.getBiome(new BlockPos(this));
        int i = this.random.nextInt(100);
        if (biome.isCold()) {
            return i < 80 ? 1 : 3;
        } else if (biome instanceof DesertBiome) {
            return 4;
        } else {
            return i < 50 ? 0 : (i < 90 ? 5 : 2);
        }
    }

    private boolean isHungry() {
        return this.ticksBeforeHungry == 0;
    }

    protected void onEatFromGarden() {
        CarrotsBlock carrotsBlock = (CarrotsBlock)Blocks.CARROTS;
        BlockState blockState = carrotsBlock.setAge(carrotsBlock.getMaxAge());
        this.world
            .addParticle(
                ParticleType.BLOCK_DUST,
                this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                this.y + 0.5 + this.random.nextFloat() * this.height,
                this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                0.0,
                0.0,
                0.0,
                Block.serialize(blockState)
            );
        this.ticksBeforeHungry = 40;
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        super.onDataValueChanged(dataAttribute);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 1) {
            this.doSprintingEffect();
            this.jumpDuration = 10;
            this.jumpTicks = 0;
        } else {
            super.doEvent(b);
        }
    }

    public static class Data implements EntityData {
        public int variant;

        public Data(int i) {
            this.variant = i;
        }
    }

    static class EvilAttackGoal extends MeleeAttackGoal {
        public EvilAttackGoal(RabbitEntity rabbitEntity) {
            super(rabbitEntity, 1.4, true);
        }

        @Override
        protected double getReach(LivingEntity livingEntity) {
            return 4.0F + livingEntity.width;
        }
    }

    static class FleeEntityGoal<T extends Entity> extends net.minecraft.entity.ai.goal.FleeEntityGoal<T> {
        private final RabbitEntity rabbit;

        public FleeEntityGoal(RabbitEntity rabbitEntity, Class<T> class_, float f, double d, double e) {
            super(rabbitEntity, class_, f, d, e);
            this.rabbit = rabbitEntity;
        }

        @Override
        public boolean canStart() {
            return this.rabbit.getSkin() != 99 && super.canStart();
        }
    }

    public class JumpControl extends net.minecraft.entity.ai.control.JumpControl {
        private final RabbitEntity rabbit;
        private boolean canJump;

        public JumpControl(RabbitEntity rabbitEntity) {
            super(rabbitEntity);
            this.rabbit = rabbitEntity;
        }

        public boolean isActive() {
            return this.active;
        }

        public boolean canJump() {
            return this.canJump;
        }

        public void setCanJump(boolean bl) {
            this.canJump = bl;
        }

        @Override
        public void tick() {
            if (this.active) {
                this.rabbit.setAction();
                this.active = false;
            }
        }
    }

    static class MovementControl extends net.minecraft.entity.ai.control.MovementControl {
        private final RabbitEntity rabbit;
        private double rabbitSpeed;

        public MovementControl(RabbitEntity rabbitEntity) {
            super(rabbitEntity);
            this.rabbit = rabbitEntity;
        }

        @Override
        public void tick() {
            if (this.rabbit.onGround && !this.rabbit.jumping && !((RabbitEntity.JumpControl)this.rabbit.jumpControl).isActive()) {
                this.rabbit.setSpeed(0.0);
            } else if (this.isMoving()) {
                this.rabbit.setSpeed(this.rabbitSpeed);
            }

            super.tick();
        }

        @Override
        public void update(double d, double e, double f, double g) {
            if (this.rabbit.isInWater()) {
                g = 1.5;
            }

            super.update(d, e, f, g);
            if (g > 0.0) {
                this.rabbitSpeed = g;
            }
        }
    }

    static class PanicGoal extends EscapeDangerGoal {
        private final RabbitEntity rabbit;

        public PanicGoal(RabbitEntity rabbitEntity, double d) {
            super(rabbitEntity, d);
            this.rabbit = rabbitEntity;
        }

        @Override
        public void tick() {
            super.tick();
            this.rabbit.setSpeed(this.speed);
        }
    }

    static class RaidFarmGoal extends GoToBlockGoal {
        private final RabbitEntity rabbit;
        private boolean hungry;
        private boolean hasTarget;

        public RaidFarmGoal(RabbitEntity rabbitEntity) {
            super(rabbitEntity, 0.7F, 16);
            this.rabbit = rabbitEntity;
        }

        @Override
        public boolean canStart() {
            if (this.cooldown <= 0) {
                if (!this.rabbit.world.getGameRules().getBoolean("mobGriefing")) {
                    return false;
                }

                this.hasTarget = false;
                this.hungry = this.rabbit.isHungry();
                this.hungry = true;
            }

            return super.canStart();
        }

        @Override
        public boolean shouldContinue() {
            return this.hasTarget && super.shouldContinue();
        }

        @Override
        public void start() {
            super.start();
        }

        @Override
        public void stop() {
            super.stop();
        }

        @Override
        public void tick() {
            super.tick();
            this.rabbit
                .getLookControl()
                .lookAt(this.target.getX() + 0.5, this.target.getY() + 1, this.target.getZ() + 0.5, 10.0F, this.rabbit.getLookPitchSpeed());
            if (this.hasReachedTarget()) {
                World world = this.rabbit.world;
                BlockPos blockPos = this.target.up();
                BlockState blockState = world.getBlockState(blockPos);
                Block block = blockState.getBlock();
                if (this.hasTarget && block instanceof CarrotsBlock) {
                    Integer integer = blockState.get(CarrotsBlock.AGE);
                    if (integer == 0) {
                        world.setBlockState(blockPos, Blocks.AIR.defaultState(), 2);
                        world.breakBlock(blockPos, true);
                    } else {
                        world.setBlockState(blockPos, blockState.set(CarrotsBlock.AGE, integer - 1), 2);
                        world.doEvent(2001, blockPos, Block.serialize(blockState));
                    }

                    this.rabbit.onEatFromGarden();
                }

                this.hasTarget = false;
                this.cooldown = 10;
            }
        }

        @Override
        protected boolean isValidTarget(World world, BlockPos blockPos) {
            Block block = world.getBlockState(blockPos).getBlock();
            if (block == Blocks.FARMLAND && this.hungry && !this.hasTarget) {
                blockPos = blockPos.up();
                BlockState blockState = world.getBlockState(blockPos);
                block = blockState.getBlock();
                if (block instanceof CarrotsBlock && ((CarrotsBlock)block).isMaxAge(blockState)) {
                    this.hasTarget = true;
                    return true;
                }
            }

            return false;
        }
    }
}

