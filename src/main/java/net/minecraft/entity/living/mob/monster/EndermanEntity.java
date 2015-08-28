package net.minecraft.entity.living.mob.monster;

import com.google.common.base.Predicate;
import com.google.common.collect.Sets;
import java.util.Collections;
import java.util.List;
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
import net.minecraft.entity.ai.pathing.GroundPathNavigation;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.damage.ProjectileDamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.AttributeModifier;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class EndermanEntity extends MonsterEntity {
    private static final UUID ATTACK_SPEED_BOOST_UUID = UUID.fromString("020E0DFB-87AE-4653-9556-831010E291A0");
    private static final AttributeModifier ATTACK_SPEED_BOOST = new AttributeModifier(ATTACK_SPEED_BOOST_UUID, "Attacking speed boost", 0.15F, 0)
        .setSerialized(false);
    private static final Set<Block> HOLDABLE_BLOCKS = Sets.newIdentityHashSet();
    private static final BlockState AIR = Blocks.AIR.defaultState();
    private static final DataAttribute<Integer> CARRIED_BLOCK = SyncedData.registerSerializer(EndermanEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Integer> CARRIED_BLOCK_METADATA = SyncedData.registerSerializer(EndermanEntity.class, DataSerializers.INTEGER);
    private static final DataAttribute<Boolean> ANGRY = SyncedData.registerSerializer(EndermanEntity.class, DataSerializers.BOOLEAN);
    private boolean attackedByPlayer;

    public EndermanEntity(World world) {
        super(world);
        this.setSize(0.6F, 2.9F);
        this.stepHeight = 1.0F;
        ((GroundPathNavigation)this.getNavigation()).setCanSwim(true);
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

    private boolean isCarryingBlock() {
        return this.getCarriedBlock() != AIR;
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
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(CARRIED_BLOCK, 0);
        this.syncedData.register(CARRIED_BLOCK_METADATA, 0);
        this.syncedData.register(ANGRY, false);
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        BlockState blockState = this.getCarriedBlock();
        nbtCompound.putShort("carried", (short)Block.getId(blockState.getBlock()));
        nbtCompound.putShort("carriedData", (short)blockState.getBlock().getMetadataFromState(blockState));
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

        if (this.isAngry() && !this.attackedByPlayer && this.random.nextInt(100) == 0) {
            this.setAngry(false);
        }

        if (this.world.isSunny()) {
            float f = this.getBrightness(1.0F);
            if (f > 0.5F && this.world.hasSkyAccess(new BlockPos(this)) && this.random.nextFloat() * 30.0F < (f - 0.4F) * 2.0F) {
                this.setAttackTarget(null);
                this.setAngry(false);
                this.attackedByPlayer = false;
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
                Block block = world.getBlockState(blockPos2).getBlock();
                if (block.getMaterial().blocksMovement()) {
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

        world.playSound(g, h, i, "mob.endermen.portal", 1.0F, 1.0F);
        livingEntity.playSound("mob.endermen.portal", 1.0F, 1.0F);
        return true;
    }

    @Override
    protected String getAmbientSound() {
        return this.isAngry() ? "mob.endermen.scream" : "mob.endermen.idle";
    }

    @Override
    protected String getHurtSound() {
        return "mob.endermen.hit";
    }

    @Override
    protected String getDeathSound() {
        return "mob.endermen.death";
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
        if (blockState != AIR) {
            this.dropItem(new ItemStack(blockState.getBlock(), 1, blockState.getBlock().getMetadataFromState(blockState)), 0.0F);
        }
    }

    public void setCarriedBlock(BlockState blockState) {
        this.syncedData.set(CARRIED_BLOCK, Block.serialize(blockState) & 65535);
    }

    public BlockState getCarriedBlock() {
        return Block.deserialize(this.syncedData.get(CARRIED_BLOCK) & 65535);
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (damageSource.getAttacker() == null || !(damageSource.getAttacker() instanceof EndermiteEntity)) {
            if (!this.world.isClient) {
                this.setAngry(true);
            }

            if (damageSource instanceof EntityDamageSource && damageSource.getAttacker() instanceof PlayerEntity) {
                if (damageSource.getAttacker() instanceof ServerPlayerEntity
                    && ((ServerPlayerEntity)damageSource.getAttacker()).interactionManager.isCreative()) {
                    this.setAngry(false);
                } else {
                    this.attackedByPlayer = true;
                }
            }

            if (damageSource instanceof ProjectileDamageSource) {
                this.attackedByPlayer = false;

                for (int i = 0; i < 64; i++) {
                    if (this.teleport()) {
                        return true;
                    }
                }

                return false;
            }
        }

        boolean bl = super.takeDamage(damageSource, f);
        if (damageSource.bypassesArmor() && this.random.nextInt(10) != 0) {
            this.teleport();
        }

        return bl;
    }

    public boolean isAngry() {
        return this.syncedData.get(ANGRY);
    }

    public void setAngry(boolean bl) {
        this.syncedData.set(ANGRY, bl);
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

    static class LookAtPlayerGoal extends ActiveTargetGoal {
        private PlayerEntity pendingTarget;
        private int creepySoundTimer;
        private int targetFarAwayTicks;
        private EndermanEntity enderman;

        public LookAtPlayerGoal(EndermanEntity endermanEntity) {
            super(endermanEntity, PlayerEntity.class, true);
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            double d = this.getFollowRange();
            List<PlayerEntity> list = this.mob.world.getEntitiesOfType(PlayerEntity.class, this.mob.getShape().grown(d, 4.0, d), this.targetFilter);
            Collections.sort(list, this.comparator);
            if (list.isEmpty()) {
                return false;
            }

            this.pendingTarget = list.get(0);
            return true;
        }

        @Override
        public void start() {
            this.creepySoundTimer = 5;
            this.targetFarAwayTicks = 0;
        }

        @Override
        public void stop() {
            this.pendingTarget = null;
            this.enderman.setAngry(false);
            EntityAttributeInstance entityAttributeInstance = this.enderman.getAttribute(EntityAttributes.MOVEMENT_SPEED);
            entityAttributeInstance.removeModifier(EndermanEntity.ATTACK_SPEED_BOOST);
            super.stop();
        }

        @Override
        public boolean shouldContinue() {
            if (this.pendingTarget != null) {
                if (!this.enderman.isLookedAtBy(this.pendingTarget)) {
                    return false;
                }

                this.enderman.attackedByPlayer = true;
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
                    this.enderman.playSound("mob.endermen.stare", 1.0F, 1.0F);
                    this.enderman.setAngry(true);
                    EntityAttributeInstance entityAttributeInstance = this.enderman.getAttribute(EntityAttributes.MOVEMENT_SPEED);
                    entityAttributeInstance.addModifier(EndermanEntity.ATTACK_SPEED_BOOST);
                }
            } else {
                if (this.target != null) {
                    if (this.target instanceof PlayerEntity && this.enderman.isLookedAtBy((PlayerEntity)this.target)) {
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
        private EndermanEntity enderman;

        public PickUpBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (this.enderman.isCarryingBlock()) {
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
                world.setBlockState(blockPos, EndermanEntity.AIR);
            }
        }
    }

    static class PlaceBlockGoal extends Goal {
        private EndermanEntity enderman;

        public PlaceBlockGoal(EndermanEntity endermanEntity) {
            this.enderman = endermanEntity;
        }

        @Override
        public boolean canStart() {
            if (!this.enderman.isCarryingBlock()) {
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
            Block block = world.getBlockState(blockPos).getBlock();
            Block block2 = world.getBlockState(blockPos.down()).getBlock();
            if (this.canPlaceBlock(world, blockPos, this.enderman.getCarriedBlock().getBlock(), block, block2)) {
                world.setBlockState(blockPos, this.enderman.getCarriedBlock(), 3);
                this.enderman.setCarriedBlock(EndermanEntity.AIR);
            }
        }

        private boolean canPlaceBlock(World world, BlockPos blockPos, Block block, Block block2, Block block3) {
            if (!block.canBePlaced(world, blockPos)) {
                return false;
            } else if (block2.getMaterial() != Material.AIR) {
                return false;
            } else {
                return block3.getMaterial() == Material.AIR ? false : block3.isCube();
            }
        }
    }
}

