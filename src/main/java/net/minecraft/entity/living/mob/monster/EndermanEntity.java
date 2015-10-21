package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Optional;
import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import java.util.Random;
import java.util.Set;
import java.util.UUID;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ai.goal.ActiveTargetGoal;
import net.minecraft.entity.ai.goal.Goal;
import net.minecraft.entity.ai.goal.LookAroundGoal;
import net.minecraft.entity.ai.goal.LookAtEntityGoal;
import net.minecraft.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.entity.ai.goal.RevengeGoal;
import net.minecraft.entity.ai.goal.SwimGoal;
import net.minecraft.entity.ai.goal.WanderAroundGoal;
import net.minecraft.entity.ai.pathing.PathBlockingType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.mob.PathFinderMobEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.gen.loot.BuiltInLootTables;

public class EndermanEntity extends MonsterEntity {
    private static final UUID ATTACK_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACK_SPEED_BOOST = new AttributeModifier(ATTACK_SPEED_BOOST_UUID, "Attacking speed boost", 0.15F, 0)
        .setSerialized(false);
    private static final Set<Block> HOLDABLE_BLOCKS = Sets.newIdentityHashSet();
    private static final DataAttribute<Optional<BlockState>> CARRIED_BLOCK = SyncedData.registerSerializer(
        EndermanEntity.class, DataSerializers.OPTIONAL_BLOCK_STATE
    );
    private static final DataAttribute<Boolean> ANGRY = SyncedData.registerSerializer(EndermanEntity.class, DataSerializers.BOOLEAN);
    private int creepySoundTime = 0;
    private int targetChangeTime = 0;

    public EndermanEntity(World world) {
        super(world);
        this.setSize(0.6F, 2.9F);
        this.stepHeight = 1.0F;
        this.setPathfindingPenalty(PathBlockingType.WATER, -1.0F);
    }

    @Override
    protected void initGoals() {
        this.goalSelector.addGoal(0, new SwimGoal(this));
        this.goalSelector.addGoal(2, new MeleeAttackGoal(this, 1.0, false));
        this.goalSelector.addGoal(7, new WanderAroundGoal(this, 1.0));
        this.goalSelector.addGoal(8, new LookAtEntityGoal(this, PlayerEntity.class, 8.0F));
        this.goalSelector.addGoal(8, new LookAroundGoal(this));
        this.goalSelector.addGoal(10, new EndermanEntity.PlaceBlockGoal(this));
        this.goalSelector.addGoal(11, new EndermanEntity.PickUpBlockGoal(this));
        this.targetSelector.addGoal(1, new RevengeGoal(this, false));
        this.targetSelector.addGoal(2, new EndermanEntity.LookAtPlayerGoal(this));
        this.targetSelector.addGoal(3, new ActiveTargetGoal<>(this, EndermiteEntity.class, 10, true, false, new Predicate<EndermiteEntity>() {
            public boolean apply(EndermiteEntity endermiteEntity) {
                return endermiteEntity.isPlayerSpawned();
            }
        }));
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttribute(EntityAttributes.MAX_HEALTH).setBase(40.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.3F);
        this.getAttribute(EntityAttributes.ATTACK_DAMAGE).setBase(7.0);
        this.getAttribute(EntityAttributes.FOLLOW_RANGE).setBase(64.0);
    }

    @Override
    public void setAttackTarget(LivingEntity livingEntity) {
        super.setAttackTarget(livingEntity);
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (livingEntity == null) {
            this.targetChangeTime = 0;
            this.syncedData.set(ANGRY, false);
            entityAttributeInstance.removeModifier(ATTACK_SPEED_BOOST);
        } else {
            this.targetChangeTime = this.ticks;
            this.syncedData.set(ANGRY, true);
            if (!entityAttributeInstance.hasModifier(ATTACK_SPEED_BOOST)) {
                entityAttributeInstance.addModifier(ATTACK_SPEED_BOOST);
            }
        }
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CARRIED_BLOCK, Optional.absent());
        this.syncedData.register(ANGRY, false);
    }

    public void playCreepySound() {
        if (this.ticks >= this.creepySoundTime + 400) {
            this.creepySoundTime = this.ticks;
            if (!this.isSilent()) {
                this.world.playSound(this.x, this.y + this.getEyeHeight(), this.z, SoundEvents.ENTITY_ENDERMEN_STARE, 2.5F, 1.0F, false);
            }
        }
    }

    @Override
    public void onDataValueChanged(DataAttribute<?> dataAttribute) {
        if (ANGRY.equals(dataAttribute) && this.isAngry() && this.world.isClient) {
            this.playCreepySound();
        }

        super.onDataValueChanged(dataAttribute);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        BlockState blockState = this.getCarriedBlock();
        if (blockState != null) {
            nbtCompound.putShort("carried", (short)Block.getId(blockState.getBlock()));
            nbtCompound.putShort("carriedData", (short)blockState.getBlock().getMetadataFromState(blockState));
        }
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        BlockState blockState;
        if (nbtCompound.contains("carried", 8)) {
            blockState = Block.byKey(nbtCompound.getString("carried")).getStateFromMetadata(nbtCompound.getShort("carriedData") & 65535);
        } else {
            blockState = Block.byId(nbtCompound.getShort("carried")).getStateFromMetadata(nbtCompound.getShort("carriedData") & 65535);
        }

        if (blockState == null || blockState.getBlock() == null || blockState.getMaterial() == Material.AIR) {
            blockState = null;
        }

        this.setCarriedBlock(blockState);
    }

    private boolean isLookedAtBy(PlayerEntity playerEntity) {
        ItemStack itemStack = playerEntity.inventory.armor[3];
        if (itemStack != null && itemStack.getItem() == Item.byBlock(Blocks.PUMPKIN)) {
            return false;
        }

        Vec3d vec3d = playerEntity.getRotationVec(1.0F).normalize();
        Vec3d vec3d2 = new Vec3d(
            this.x - playerEntity.x, this.getShape().minY + this.height / 2.0F - (playerEntity.y + playerEntity.getEyeHeight()), this.z - playerEntity.z
        );
        double d = vec3d2.length();
        vec3d2 = vec3d2.normalize();
        double e = vec3d.dot(vec3d2);
        return e > 1.0 - 0.025 / d ? playerEntity.canSee(this) : false;
    }

    @Override
    public float getEyeHeight() {
        return 2.55F;
    }

    @Override
    public void mobTick() {
        if (this.world.isClient) {
            for (int i = 0; i < 2; i++) {
                this.world
                    .addParticle(
                        ParticleType.PORTAL,
                        this.x + (this.random.nextDouble() - 0.5) * this.width,
                        this.y + this.random.nextDouble() * this.height - 0.25,
                        this.z + (this.random.nextDouble() - 0.5) * this.width,
                        (this.random.nextDouble() - 0.5) * 2.0,
                        -this.random.nextDouble(),
                        (this.random.nextDouble() - 0.5) * 2.0
                    );
            }
        }

        this.jumping = false;
        super.mobTick();
    }

    @Override
    protected void mobAiTick() {
        if (this.isInWaterOrRain()) {
            this.takeDamage(DamageSource.DROWN, 1.0F);
        }

        if (this.world.isSunny() && this.ticks >= this.targetChangeTime + 600) {
            float f = this.getBrightness(1.0F);
            if (f > 0.5F && this.world.hasSkyAccess(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F) {
                this.setAttackTarget(null);
                this.teleport();
            }
        }

        super.mobAiTick();
    }

    protected boolean teleport() {
        double d = this.x + (this.random.nextDouble() - 0.5) * 64.0;
        double e = this.y + (this.random.nextInt(64) - 32);
        double f = this.z + (this.random.nextDouble() - 0.5) * 64.0;
        return teleportTo(this, d, e, f);
    }

    protected boolean teleportTo(Entity entity) {
        Vec3d vec3d = new Vec3d(this.x - entity.x, this.getShape().minY + this.height / 2.0F - entity.y + entity.getEyeHeight(), this.z - entity.z);
        vec3d = vec3d.normalize();
        double d = 16.0;
        double e = this.x + (this.random.nextDouble() - 0.5) * 8.0 - vec3d.x * d;
        double f = this.y + (this.random.nextInt(16) - 8) - vec3d.y * d;
        double g = this.z + (this.random.nextDouble() - 0.5) * 8.0 - vec3d.z * d;
        return teleportTo(this, e, f, g);
    }

    public static boolean teleportTo(LivingEntity livingEntity, double d, double e, double f) {
        double g = livingEntity.x;
        double h = livingEntity.y;
        double i = livingEntity.z;
        livingEntity.x = d;
        livingEntity.y = e;
        livingEntity.z = f;
        boolean bl = false;
        BlockPos blockPos = new BlockPos(livingEntity);
        World world = livingEntity.world;
        Random random = livingEntity.getRandom();
        if (world.isChunkLoaded(blockPos)) {
            boolean bl2 = false;

            while (!bl2 && blockPos.getY() > 0) {
                BlockPos blockPos2 = blockPos.down();
                BlockState blockState = world.getBlockState(blockPos2);
                if (blockState.getMaterial().blocksMovement()) {
                    bl2 = true;
                } else {
                    livingEntity.y--;
                    blockPos = blockPos2;
                }
            }

            if (bl2) {
                livingEntity.teleport(livingEntity.x, livingEntity.y, livingEntity.z);
                if (world.getCollisions(livingEntity, livingEntity.getShape()).isEmpty() && !world.containsLiquid(livingEntity.getShape())) {
                    bl = true;
                }
            }
        }

        if (!bl) {
            livingEntity.teleport(g, h, i);
            return false;
        }

        int j = 128;

        for (int k = 0; k < j; k++) {
            double l = k / (j - 1.0);
            float m = (random.nextFloat() - 0.5F) * 0.2F;
            float n = (random.nextFloat() - 0.5F) * 0.2F;
            float o = (random.nextFloat() - 0.5F) * 0.2F;
            double p = g + (livingEntity.x - g) * l + (random.nextDouble() - 0.5) * livingEntity.width * 2.0;
            double q = h + (livingEntity.y - h) * l + random.nextDouble() * livingEntity.height;
            double r = i + (livingEntity.z - i) * l + (random.nextDouble() - 0.5) * livingEntity.width * 2.0;
            world.addParticle(ParticleType.PORTAL, p, q, r, m, n, o);
        }

        world.playSound(g, h, i, SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
        livingEntity.playSound(SoundEvents.ENTITY_ENDERMEN_TELEPORT, 1.0F, 1.0F);
        if (livingEntity instanceof PathFinderMobEntity) {
            ((PathFinderMobEntity)livingEntity).getNavigation().stop();
        }

        return true;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return this.isAngry() ? SoundEvents.ENTITY_ENDERMEN_SCREAM : SoundEvents.ENTITY_ENDERMEN_AMBIENT;
    }

    @Override
    protected SoundEvent getHurtSound() {
        return SoundEvents.ENTITY_ENDERMEN_HURT;
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_ENDERMEN_DEATH;
    }

    @Override
    protected Item getDropItem() {
        return Items.ENDER_PEARL;
    }

    @Override
    protected void dropItems(boolean bl, int i) {
        Item item = this.getDropItem();
        if (item != null) {
            int j = this.random.nextInt(2 + i);

            for (int k = 0; k < j; k++) {
                this.dropItem(item, 1);
            }
        }

        BlockState blockState = this.getCarriedBlock();
        if (blockState != null) {
            this.dropItem(new ItemStack(blockState.getBlock(), 1, blockState.getBlock().getMetadataFromState(blockState)), 0.0F);
        }
    }

    @Override
    protected Identifier getDefaultLootTable() {
        return BuiltInLootTables.ENDERMAN;
    }

    public void setCarriedBlock(BlockState blockState) {
        this.syncedData.set(CARRIED_BLOCK, Optional.fromNullable(blockState));
    }

    public BlockState getCarriedBlock() {
        return this.syncedData.get(CARRIED_BLOCK).orNull();
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (damageSource instanceof ProjectileDamageSource) {
            for (int i = 0; i < 64; i++) {
                if (this.teleport()) {
                    return true;
                }
            }

            return false;
        } else {
            boolean bl = super.takeDamage(damageSource, f);
            if (damageSource.bypassesArmor() && this.random.nextInt(10) != 0) {
                this.teleport();
            }

            return bl;
        }
    }

    public boolean isAngry() {
        return this.syncedData.get(ANGRY);
    }

    static {
        HOLDABLE_BLOCKS.add(Blocks.GRASS);
        HOLDABLE_BLOCKS.add(Blocks.DIRT);
        HOLDABLE_BLOCKS.add(Blocks.SAND);
        HOLDABLE_BLOCKS.add(Blocks.GRAVEL);
        HOLDABLE_BLOCKS.add(Blocks.YELLOW_FLOWER);
        HOLDABLE_BLOCKS.add(Blocks.RED_FLOWER);
        HOLDABLE_BLOCKS.add(Blocks.BROWN_MUSHROOM);
        HOLDABLE_BLOCKS.add(Blocks.RED_MUSHROOM);
        HOLDABLE_BLOCKS.add(Blocks.TNT);
        HOLDABLE_BLOCKS.add(Blocks.CACTUS);
        HOLDABLE_BLOCKS.add(Blocks.CLAY);
        HOLDABLE_BLOCKS.add(Blocks.PUMPKIN);
        HOLDABLE_BLOCKS.add(Blocks.MELON_BLOCK);
        HOLDABLE_BLOCKS.add(Blocks.MYCELIUM);
    }

    static class LookAtPlayerGoal extends ActiveTargetGoal<PlayerEntity> {
        private final EndermanEntity enderman;
        private PlayerEntity pendingTarget;
        private int creepySoundTimer;
        private int targetFarAwayTicks;

        public LookAtPlayerGoal(EndermanEntity endermanEntity) {
            super(endermanEntity, PlayerEntity.class, false);
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            double d = this.getFollowRange();
            this.pendingTarget = this.enderman
                .world
                .getNearestPlayer(this.enderman.x, this.enderman.y, this.enderman.z, d, d, null, new Predicate<PlayerEntity>() {
                    public boolean apply(PlayerEntity playerEntity) {
                        return playerEntity != null && LookAtPlayerGoal.this.enderman.isLookedAtBy(playerEntity);
                    }
                });
            return this.pendingTarget != null;
        }

        @Override
        public void start() {
            this.creepySoundTimer = 5;
            this.targetFarAwayTicks = 0;
        }

        @Override
        public void stop() {
            this.pendingTarget = null;
            super.stop();
        }

        @Override
        public boolean shouldContinue() {
            if (this.pendingTarget != null) {
                if (!this.enderman.isLookedAtBy(this.pendingTarget)) {
                    return false;
                }

                this.enderman.lookAt(this.pendingTarget, 10.0F, 10.0F);
                return true;
            } else {
                return super.shouldContinue();
            }
        }

        @Override
        public void tick() {
            if (this.pendingTarget != null) {
                if (--this.creepySoundTimer <= 0) {
                    this.target = this.pendingTarget;
                    this.pendingTarget = null;
                    super.start();
                }
            } else {
                if (this.target != null) {
                    if (this.enderman.isLookedAtBy(this.target)) {
                        if (this.target.squaredDistanceTo(this.enderman) < 16.0) {
                            this.enderman.teleport();
                        }

                        this.targetFarAwayTicks = 0;
                    } else if (this.target.squaredDistanceTo(this.enderman) > 256.0 && this.targetFarAwayTicks++ >= 30 && this.enderman.teleportTo(this.target)
                        )
                     {
                        this.targetFarAwayTicks = 0;
                    }
                }

                super.tick();
            }
        }
    }

    static class PickUpBlockGoal extends Goal {
        private final EndermanEntity enderman;

        public PickUpBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (this.enderman.getCarriedBlock() != null) {
                return false;
            } else {
                return !this.enderman.world.getGameRules().getBoolean("mobGriefing") ? false : this.enderman.getRandom().nextInt(20) == 0;
            }
        }

        @Override
        public void tick() {
            Random random = this.enderman.getRandom();
            World world = this.enderman.world;
            int i = MathHelper.floor(this.enderman.x - 2.0 + random.nextDouble() * 4.0);
            int j = MathHelper.floor(this.enderman.y + random.nextDouble() * 3.0);
            int k = MathHelper.floor(this.enderman.z - 2.0 + random.nextDouble() * 4.0);
            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = world.getBlockState(blockPos);
            Block block = blockState.getBlock();
            if (EndermanEntity.HOLDABLE_BLOCKS.contains(block)) {
                this.enderman.setCarriedBlock(blockState);
                world.removeBlock(blockPos);
            }
        }
    }

    static class PlaceBlockGoal extends Goal {
        private final EndermanEntity enderman;

        public PlaceBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (this.enderman.getCarriedBlock() == null) {
                return false;
            } else {
                return !this.enderman.world.getGameRules().getBoolean("mobGriefing") ? false : this.enderman.getRandom().nextInt(2000) == 0;
            }
        }

        @Override
        public void tick() {
            Random random = this.enderman.getRandom();
            World world = this.enderman.world;
            int i = MathHelper.floor(this.enderman.x - 1.0 + random.nextDouble() * 2.0);
            int j = MathHelper.floor(this.enderman.y + random.nextDouble() * 2.0);
            int k = MathHelper.floor(this.enderman.z - 1.0 + random.nextDouble() * 2.0);
            BlockPos blockPos = new BlockPos(i, j, k);
            BlockState blockState = world.getBlockState(blockPos);
            BlockState blockState2 = world.getBlockState(blockPos.down());
            BlockState blockState3 = this.enderman.getCarriedBlock();
            if (blockState3 != null && this.canPlaceBlock(world, blockPos, blockState3.getBlock(), blockState, blockState2)) {
                world.setBlockState(blockPos, blockState3, 3);
                this.enderman.setCarriedBlock(null);
            }
        }

        private boolean canPlaceBlock(World world, BlockPos blockPos, Block block, BlockState blockState, BlockState blockState2) {
            if (!block.canBePlaced(world, blockPos)) {
                return false;
            } else if (blockState.getMaterial() != Material.AIR) {
                return false;
            } else {
                return blockState2.getMaterial() == Material.AIR ? false : blockState2.isCube();
            }
        }
    }
}

