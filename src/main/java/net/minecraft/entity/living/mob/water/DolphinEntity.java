package net.minecraft.entity.living.mob.water;

import java.util.List;
import java.util.Random;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.crafting.recipe.Ingredient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityData;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.MoverType;
import net.minecraft.entity.SpawnableEntity;
import net.minecraft.entity.ai.TargetFinder;
import net.minecraft.entity.ai.goal.BreatheAirGoal;
import net.minecraft.entity.ai.goal.DolphinJumpGoal;
import net.minecraft.entity.ai.goal.FleeEntityGoal;
import net.minecraft.entity.ai.goal.FollowBoatGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimAroundGoal;
import net.minecraft.entity.ai.goal.TryFindWaterGoal;
import net.minecraft.entity.ai.pathing.PathNavigation;
import net.minecraft.entity.ai.pathing.WaterPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.mob.monster.GuardianEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.fluid.Fluids;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.tag.FluidTags;
import net.minecraft.tag.ItemTags;
import net.minecraft.unmapped.LookControl;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.LocalDifficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldAccess;
import net.minecraft.world.WorldView;
import net.minecraft.world.biome.Biomes;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class DolphinEntity extends PathFinderMobEntity implements SpawnableEntity {
    private static final DataAttribute<BlockPos> TREASURE_POS = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.BLOCK_POS);
    private static final DataAttribute<Boolean> GOT_FISH = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.BOOLEAN);
    private static final DataAttribute<Boolean> MOISTNESS = SyncedData.registerSerializer(DolphinEntity.class, DataSerializers.BOOLEAN);
    public static final Predicate<ItemEntity> ITEMS_CAN_PLAY_WITH = itemEntity -> !itemEntity.hasPickUpDelay() && itemEntity.isAlive();
    private int f_28608138;

    public DolphinEntity(World world) {
        super(EntityType.DOLPHIN, world);
        this.setSize(0.9F, 0.6F);
        this.movementControl = new DolphinEntity.MovementControl(this);
        this.lookControl = new LookControl(this, 10);
        this.setCanPickupLoot(true);
    }

    @Nullable
    @Override
    public EntityData initialize(LocalDifficulty localDifficulty, @Nullable EntityData entityData, @Nullable NbtCompound nbtCompound) {
        this.setBreath(this.getMaxBreath());
        this.f_28608138 = 2400;
        this.pitch = 0.0F;
        return super.initialize(localDifficulty, entityData, nbtCompound);
    }

    public void setTreasurePos(BlockPos blockPos) {
        this.syncedData.set(TREASURE_POS, blockPos);
    }

    public BlockPos getTreasurePos() {
        return this.syncedData.get(TREASURE_POS);
    }

    public boolean hasGotFish() {
        return this.syncedData.get(GOT_FISH);
    }

    public void setGotFish(boolean bl) {
        this.syncedData.set(GOT_FISH, bl);
    }

    public boolean getMoistness() {
        return this.syncedData.get(MOISTNESS);
    }

    public void setMoistness(boolean bl) {
        this.syncedData.set(MOISTNESS, bl);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(TREASURE_POS, BlockPos.ORIGIN);
        this.syncedData.register(GOT_FISH, false);
        this.syncedData.register(MOISTNESS, false);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("TreasurePosX", this.getTreasurePos().getX());
        nbtCompound.putInt("TreasurePosY", this.getTreasurePos().getY());
        nbtCompound.putInt("TreasurePosZ", this.getTreasurePos().getZ());
        nbtCompound.putBoolean("CanFindTreasure", this.hasGotFish());
        nbtCompound.putBoolean("GotFish", this.getMoistness());
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        int i = nbtCompound.getInt("TreasurePosX");
        int j = nbtCompound.getInt("TreasurePosY");
        int k = nbtCompound.getInt("TreasurePosZ");
        this.setTreasurePos(new BlockPos(i, j, k));
        super.readCustomNbt(nbtCompound);
        this.setGotFish(nbtCompound.getBoolean("CanFindTreasure"));
        this.setMoistness(nbtCompound.getBoolean("GotFish"));
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new BreatheAirGoal(this));
        this.goalSelector.addGoal(0, new TryFindWaterGoal(this));
        this.goalSelector.addGoal(1, new DolphinEntity.SwimToTreasureGoal(this));
        this.goalSelector.addGoal(2, new DolphinEntity.SwimWithPlayerGoal(this, 4.0));
        this.goalSelector.addGoal(3, new DolphinEntity.C_29797599(this, Ingredient.of(ItemTags.FISHES)));
        this.goalSelector.addGoal(4, new SwimAroundGoal(this, 1.0, 10));
        this.goalSelector.addGoal(4, new LookAroundGoal(this));
        this.goalSelector.addGoal(5, new LookAtEntityGoal(this, PlayerEntity.class, 6.0F));
        this.goalSelector.addGoal(5, new DolphinJumpGoal(this, 10));
        this.goalSelector.addGoal(6, new MeleeAttackGoal(this, 1.2F, true));
        this.goalSelector.addGoal(8, new DolphinEntity.PlayWithItemsGoal());
        this.goalSelector.addGoal(8, new FollowBoatGoal(this));
        this.goalSelector.addGoal(9, new FleeEntityGoal<>(this, GuardianEntity.class, 8.0F, 1.0, 1.0));
        this.targetSelector.addGoal(1, new RevengeGoal(this, true, GuardianEntity.class));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(10.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(1.2F);
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(3.0);
    }

    @Override
    protected PathNavigation createNavigation(World world) {
        return new WaterPathNavigation(this, world);
    }

    @Override
    protected boolean canDespawn() {
        return !this.hasGotFish();
    }

    @Override
    public boolean tryDamage(Entity entity) {
        boolean bl = entity.takeDamage(DamageSource.mob(this), (int)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get());
        if (bl) {
            this.damageEntity(this, entity);
            this.playSound(SoundEvents.ENTITY_DOLPHIN_ATTACK, 1.0F, 1.0F);
        }

        return bl;
    }

    @Override
    public int getMaxBreath() {
        return 4800;
    }

    @Override
    protected int increaseBreath(int i) {
        return this.getMaxBreath();
    }

    @Override
    public float getEyeHeight() {
        return 0.3F;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 120;
    }

    @Override
    public int getLookPitchSpeed() {
        return 1;
    }

    @Override
    public int getMaxHeadRotation() {
        return 1;
    }

    @Override
    protected boolean canRide(Entity entity) {
        return true;
    }

    @Override
    public MobType getMobType() {
        return MobType.WATER;
    }

    @Override
    protected void updateInventory(ItemEntity itemEntity) {
        if (this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty()) {
            ItemStack itemStack = itemEntity.getItem();
            if (this.canHoldItem(itemStack)) {
                this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
                this.handDropChances[EquipmentSlot.MAIN_HAND.getId()] = 2.0F;
                this.sendPickup(itemEntity, itemStack.getSize());
                itemEntity.remove();
            }
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!this.isNoAi()) {
            if (!this.isWetOrInBubbleColumn()) {
                this.f_28608138--;
                if (this.f_28608138 <= 0) {
                    this.takeDamage(DamageSource.DRYOUT, 1.0F);
                }

                if (this.onGround) {
                    this.velocityY += 0.5;
                    this.velocityX = this.velocityX + (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F;
                    this.velocityZ = this.velocityZ + (this.random.nextFloat() * 2.0F - 1.0F) * 0.2F;
                    this.yaw = this.random.nextFloat() * 360.0F;
                    this.onGround = false;
                    this.velocityDirty = true;
                }
            } else {
                this.f_28608138 = 2400;
            }

            if (this.world.isClient
                && this.isInWater()
                && this.velocityX * this.velocityX + this.velocityY * this.velocityY + this.velocityZ * this.velocityZ > 0.03) {
                Vec3d vec3d = this.getRotationVec(0.0F);
                float f = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * 0.3F;
                float g = MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * 0.3F;
                float h = 1.2F - this.random.nextFloat() * 0.7F;

                for (int i = 0; i < 2; i++) {
                    this.world.addParticle(ParticleTypes.DOLPHIN, this.x - vec3d.x * h + f, this.y - vec3d.y, this.z - vec3d.z * h + g, 0.0, 0.0, 0.0);
                    this.world.addParticle(ParticleTypes.DOLPHIN, this.x - vec3d.x * h - f, this.y - vec3d.y, this.z - vec3d.z * h - g, 0.0, 0.0, 0.0);
                }
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 38) {
            this.addParticles(ParticleTypes.HAPPY_VILLAGER);
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    private void addParticles(ParticleOptions particleOptions) {
        for (int i = 0; i < 7; i++) {
            double d = this.random.nextGaussian() * 0.01;
            double e = this.random.nextGaussian() * 0.01;
            double f = this.random.nextGaussian() * 0.01;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.width * 2.0F - this.width,
                    this.y + 0.2F + this.random.nextFloat() * this.height,
                    this.z + this.random.nextFloat() * this.width * 2.0F - this.width,
                    d,
                    e,
                    f
                );
        }
    }

    @Override
    protected boolean interactMob(PlayerEntity playerEntity, InteractionHand interactionHand) {
        ItemStack itemStack = playerEntity.getItemInHand(interactionHand);
        if (!itemStack.isEmpty() && itemStack.getItem().is(ItemTags.FISHES)) {
            if (!this.world.isClient) {
                this.playSound(SoundEvents.ENTITY_DOLPHIN_EAT, 1.0F, 1.0F);
            }

            this.setMoistness(true);
            if (this.hasGotFish()) {
                this.world.doEntityEvent(this, (byte)38);
            }

            if (!playerEntity.abilities.creativeMode) {
                itemStack.decrease(1);
            }

            return true;
        } else {
            return super.interactMob(playerEntity, interactionHand);
        }
    }

    @Nullable
    public ItemEntity throwItem(ItemStack itemStack) {
        if (itemStack.isEmpty()) {
            return null;
        }

        double d = this.y - 0.3F + this.getEyeHeight();
        ItemEntity itemEntity = new ItemEntity(this.world, this.x, d, this.z, itemStack);
        itemEntity.setPickUpDelay(40);
        itemEntity.setThrower(this.getUuid());
        float f = 0.3F;
        itemEntity.velocityX = -MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * f;
        itemEntity.velocityY = MathHelper.sin(this.pitch * (float) (Math.PI / 180.0)) * f * 1.5F;
        itemEntity.velocityZ = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * f;
        float g = this.random.nextFloat() * (float) (Math.PI * 2);
        f = 0.02F * this.random.nextFloat();
        itemEntity.velocityX = itemEntity.velocityX + MathHelper.cos(g) * f;
        itemEntity.velocityZ = itemEntity.velocityZ + MathHelper.sin(g) * f;
        this.world.addEntity(itemEntity);
        return itemEntity;
    }

    @Override
    public boolean hasLiquidCollision() {
        return false;
    }

    @Override
    public boolean m_73413713(WorldAccess worldAccess) {
        return this.y > 45.0 && this.y < worldAccess.getSeaLevel() && worldAccess.getBiome(new BlockPos(this)) != Biomes.OCEAN
            || worldAccess.getBiome(new BlockPos(this)) != Biomes.DEEP_OCEAN && super.m_73413713(worldAccess);
    }

    @Override
    public boolean isUnobstructed(WorldView worldView) {
        return worldView.isUnobstructed(this, this.getShape());
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        return SoundEvents.ENTITY_DOLPHIN_HURT;
    }

    @Nullable
    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_DOLPHIN_DEATH;
    }

    @Nullable
    @Override
    protected SoundEvent getAmbientSound() {
        return this.isInWater() ? SoundEvents.ENTITY_DOLPHIN_AMBIENT_WATER : SoundEvents.ENTITY_DOLPHIN_AMBIENT;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_DOLPHIN_SPLASH;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_DOLPHIN_SWIM;
    }

    @Nullable
    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.DOLPHIN;
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        return 1 + this.world.random.nextInt(3);
    }

    protected boolean isCloseToTarget() {
        BlockPos blockPos = this.getNavigation().getTarget();
        return blockPos != null ? this.getSquaredDistanceTo(blockPos) < 144.0 : false;
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        if (this.isLocallyControlled() && this.isInWater()) {
            this.updateVelocity(f, g, h, this.getSpeed());
            this.move(MoverType.SELF, this.velocityX, this.velocityY, this.velocityZ);
            this.velocityX *= 0.9F;
            this.velocityY *= 0.9F;
            this.velocityZ *= 0.9F;
            if (this.getAttackTarget() == null) {
                this.velocityY -= 0.005;
            }
        } else {
            super.moveRelative(f, g, h);
        }
    }

    public static void m_30313033(BlockPos blockPos, WorldAccess worldAccess, Random random) {
        int i = random.nextInt(3) + 1;

        for (int j = 0; j < i; j++) {
            DolphinEntity dolphinEntity = new DolphinEntity(worldAccess.getWorld());
            dolphinEntity.setPersistent();
            dolphinEntity.setGotFish(true);
            dolphinEntity.setTreasurePos(blockPos);
            BlockPos blockPos2 = m_18191145(blockPos, worldAccess, random);
            if (blockPos2 != null) {
                dolphinEntity.refreshPositionAndAngles(blockPos2, 0.0F, 0.0F);
                worldAccess.addEntity(dolphinEntity);
            }
        }
    }

    @Nullable
    private static BlockPos m_18191145(BlockPos blockPos, WorldAccess worldAccess, Random random) {
        BlockPos.Mutable mutable = new BlockPos.Mutable(blockPos.add(random.nextInt(2) - random.nextInt(2), 3, random.nextInt(2) - random.nextInt(2)));

        for (int i = 0; i < 20; i++) {
            mutable.setY(mutable.getY() + 1);
            if (worldAccess.getFluidState(mutable).getFluid() == Fluids.WATER && !worldAccess.getBlockState(mutable).blocksAmbientLight()) {
                return mutable;
            }
        }

        return null;
    }

    static class C_29797599 extends Goal {
        private final DolphinEntity f_12821590;
        private int f_45083031;
        private PlayerEntity f_03769935;
        private final Ingredient f_07122943;

        public C_29797599(DolphinEntity dolphinEntity, Ingredient ingredient) {
            this.f_12821590 = dolphinEntity;
            this.f_07122943 = ingredient;
        }

        @Override
        public boolean canStart() {
            if (!this.f_12821590.hasGotFish()) {
                return false;
            } else if (this.f_12821590.getMoistness()) {
                return false;
            } else if (this.f_45083031 > 0) {
                this.f_45083031--;
                return false;
            } else {
                this.f_03769935 = this.f_12821590.world.getNearestPlayer(this.f_12821590, 10.0);
                return this.f_03769935 == null
                    ? false
                    : this.m_98665172(this.f_03769935.getItemInMainHand()) || this.m_98665172(this.f_03769935.getItemInOffHand());
            }
        }

        protected boolean m_98665172(ItemStack itemStack) {
            return this.f_07122943.test(itemStack);
        }

        @Override
        public void stop() {
            this.f_03769935 = null;
            this.f_45083031 = 40;
            this.f_12821590.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.f_12821590.getLookControl().setLookatValues(this.f_03769935, this.f_12821590.getMaxHeadRotation() + 20, this.f_12821590.getLookPitchSpeed());
            if (this.f_12821590.squaredDistanceTo(this.f_03769935) < 6.25) {
                this.f_12821590.getNavigation().stop();
            } else {
                this.f_12821590.getNavigation().moveTo(this.f_03769935, 1.5);
            }
        }
    }

    static class MovementControl extends net.minecraft.entity.ai.control.MovementControl {
        private final DolphinEntity dolphin;

        public MovementControl(DolphinEntity dolphinEntity) {
            super(dolphinEntity);
            this.dolphin = dolphinEntity;
        }

        @Override
        public void tick() {
            if (this.dolphin.isInWater()) {
                this.dolphin.velocityY += 0.005;
            }

            if (this.operation == net.minecraft.entity.ai.control.MovementControl.Operation.MOVE_TO && !this.dolphin.getNavigation().isDone()) {
                double d = this.x - this.dolphin.x;
                double e = this.y - this.dolphin.y;
                double f = this.z - this.dolphin.z;
                double g = d * d + e * e + f * f;
                if (g < 2.5000003E-7F) {
                    this.mob.setForwardsSpeed(0.0F);
                } else {
                    float h = (float)(MathHelper.fastAtan2(f, d) * 180.0F / (float)Math.PI) - 90.0F;
                    this.dolphin.yaw = this.clampAndWrapAngle(this.dolphin.yaw, h, 10.0F);
                    this.dolphin.bodyYaw = this.dolphin.yaw;
                    this.dolphin.headYaw = this.dolphin.yaw;
                    float i = (float)(this.speed * this.dolphin.getAttribute(EntityAttributes.MOVEMENT_SPEED).get());
                    if (this.dolphin.isInWater()) {
                        this.dolphin.setSpeed(i * 0.02F);
                        float j = -((float)(MathHelper.fastAtan2(e, MathHelper.sqrt(d * d + f * f)) * 180.0F / (float)Math.PI));
                        j = MathHelper.clamp(MathHelper.wrapDegrees(j), -85.0F, 85.0F);
                        this.dolphin.pitch = this.clampAndWrapAngle(this.dolphin.pitch, j, 5.0F);
                        float k = MathHelper.cos(this.dolphin.pitch * (float) (Math.PI / 180.0));
                        float l = MathHelper.sin(this.dolphin.pitch * (float) (Math.PI / 180.0));
                        this.dolphin.forwardSpeed = k * i;
                        this.dolphin.verticalSpeed = -l * i;
                    } else {
                        this.dolphin.setSpeed(i * 0.1F);
                    }
                }
            } else {
                this.dolphin.setSpeed(0.0F);
                this.dolphin.setSidewaysSpeed(0.0F);
                this.dolphin.setVerticalSpeed(0.0F);
                this.dolphin.setForwardsSpeed(0.0F);
            }
        }
    }

    class PlayWithItemsGoal extends Goal {
        private int cooldown;

        private PlayWithItemsGoal() {
        }

        @Override
        public boolean canStart() {
            if (this.cooldown > DolphinEntity.this.ticks) {
                return false;
            }

            List<ItemEntity> list = DolphinEntity.this.world
                .getEntitiesOfType(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            return !list.isEmpty() || !DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND).isEmpty();
        }

        @Override
        public void start() {
            List<ItemEntity> list = DolphinEntity.this.world
                .getEntitiesOfType(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            if (!list.isEmpty()) {
                DolphinEntity.this.getNavigation().moveTo(list.get(0), 1.2F);
                DolphinEntity.this.playSound(SoundEvents.ENTITY_DOLPHIN_PLAY, 1.0F, 1.0F);
            }

            this.cooldown = 0;
        }

        @Override
        public void stop() {
            ItemStack itemStack = DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                DolphinEntity.this.throwItem(itemStack);
                DolphinEntity.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                this.cooldown = DolphinEntity.this.ticks + DolphinEntity.this.random.nextInt(100);
            }
        }

        @Override
        public void tick() {
            List<ItemEntity> list = DolphinEntity.this.world
                .getEntitiesOfType(ItemEntity.class, DolphinEntity.this.getShape().grown(8.0, 8.0, 8.0), DolphinEntity.ITEMS_CAN_PLAY_WITH);
            ItemStack itemStack = DolphinEntity.this.getEquipment(EquipmentSlot.MAIN_HAND);
            if (!itemStack.isEmpty()) {
                DolphinEntity.this.throwItem(itemStack);
                DolphinEntity.this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
            } else if (!list.isEmpty()) {
                DolphinEntity.this.getNavigation().moveTo(list.get(0), 1.2F);
            }
        }
    }

    static class SwimToTreasureGoal extends Goal {
        private final DolphinEntity dolphin;
        private boolean stuck;

        SwimToTreasureGoal(DolphinEntity dolphinEntity) {
            this.dolphin = dolphinEntity;
            this.setControls(3);
        }

        @Override
        public boolean canStop() {
            return false;
        }

        @Override
        public boolean canStart() {
            return this.dolphin.hasGotFish() && this.dolphin.getMoistness() && this.dolphin.getBreath() >= 100;
        }

        @Override
        public boolean shouldContinue() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            return this.dolphin.getSquaredDistanceTo(new BlockPos(blockPos.getX(), this.dolphin.y, blockPos.getZ())) > 16.0
                && !this.stuck
                && this.dolphin.getBreath() >= 100;
        }

        @Override
        public void start() {
            this.stuck = false;
            this.dolphin.getNavigation().stop();
        }

        @Override
        public void stop() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            if (this.dolphin.getSquaredDistanceTo(new BlockPos(blockPos.getX(), this.dolphin.y, blockPos.getZ())) <= 16.0) {
                this.dolphin.setMoistness(false);
            }
        }

        @Override
        public void tick() {
            BlockPos blockPos = this.dolphin.getTreasurePos();
            World world = this.dolphin.world;
            if (this.dolphin.isCloseToTarget() || this.dolphin.getNavigation().isDone()) {
                Vec3d vec3d = TargetFinder.getTarget(this.dolphin, 16, 1, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()), (float) (Math.PI / 8));
                if (vec3d == null) {
                    vec3d = TargetFinder.getTargetAwayFromPosition(this.dolphin, 8, 4, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                }

                if (vec3d != null) {
                    BlockPos blockPos2 = new BlockPos(vec3d);
                    if (!world.getFluidState(blockPos2).is(FluidTags.WATER) || !world.getBlockState(blockPos2).canWalkThrough(world, blockPos2)) {
                        vec3d = TargetFinder.getTargetAwayFromPosition(this.dolphin, 8, 5, new Vec3d(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
                    }
                }

                if (vec3d == null) {
                    this.stuck = true;
                    return;
                }

                this.dolphin.getLookControl().lookAt(vec3d.x, vec3d.y, vec3d.z, this.dolphin.getMaxHeadRotation() + 20, this.dolphin.getLookPitchSpeed());
                this.dolphin.getNavigation().moveTo(vec3d.x, vec3d.y, vec3d.z, 1.3);
            }
        }
    }

    static class SwimWithPlayerGoal extends Goal {
        private final DolphinEntity dolphin;
        private final double speed;
        private PlayerEntity player;

        SwimWithPlayerGoal(DolphinEntity dolphinEntity, double d) {
            this.dolphin = dolphinEntity;
            this.speed = d;
            this.setControls(3);
        }

        @Override
        public boolean canStart() {
            this.player = this.dolphin.world.getNearestPlayer(this.dolphin, 10.0);
            return this.player == null ? false : this.player.isSwimming();
        }

        @Override
        public boolean shouldContinue() {
            return this.player != null && this.player.isSwimming() && this.dolphin.squaredDistanceTo(this.player) < 256.0;
        }

        @Override
        public void start() {
            this.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 100));
        }

        @Override
        public void stop() {
            this.player = null;
            this.dolphin.getNavigation().stop();
        }

        @Override
        public void tick() {
            this.dolphin.getLookControl().setLookatValues(this.player, this.dolphin.getMaxHeadRotation() + 20, this.dolphin.getLookPitchSpeed());
            if (this.dolphin.squaredDistanceTo(this.player) < 6.25) {
                this.dolphin.getNavigation().stop();
            } else {
                this.dolphin.getNavigation().moveTo(this.player, this.speed);
            }

            if (this.player.isSwimming() && this.player.world.random.nextInt(6) == 0) {
                this.player.addStatusEffect(new StatusEffectInstance(StatusEffects.DOLPHINS_GRACE, 100));
            }
        }
    }
}

