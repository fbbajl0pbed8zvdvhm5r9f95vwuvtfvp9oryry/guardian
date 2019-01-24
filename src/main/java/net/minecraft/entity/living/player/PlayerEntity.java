package net.minecraft.entity.living.player;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.OptionalInt;
import java.util.UUID;
import java.util.function.Predicate;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.BubbleColumnBlock;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.CommandBlockBlockEntity;
import net.minecraft.block.entity.JigsawBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.entity.StructureBlockEntity;
import net.minecraft.block.pattern.BlockPointer;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.crafting.recipe.Recipe;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.DataAttribute;
import net.minecraft.entity.data.DataSerializers;
import net.minecraft.entity.data.SyncedData;
import net.minecraft.entity.living.Arm;
import net.minecraft.entity.living.ArmorStandEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.effect.StatusEffectUtils;
import net.minecraft.entity.living.effect.StatusEffects;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragon;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.ParrotEntity;
import net.minecraft.entity.living.mob.passive.animal.tameable.TameableEntity;
import net.minecraft.entity.particle.ParticleOptions;
import net.minecraft.entity.particle.ParticleTypes;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.NamedMenuProvider;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.AxeItem;
import net.minecraft.item.ElytraItem;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.SwordItem;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.resource.Identifier;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.tag.FluidTags;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.World;
import net.minecraft.world.village.trade.TradeOffers;

public abstract class PlayerEntity extends LivingEntity {
    private static final DataAttribute<Float> ABSORPTION_AMOUNT = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.FLOAT);
    private static final DataAttribute<Integer> SCORE = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.INTEGER);
    protected static final DataAttribute<Byte> MODEL_PARTS = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.BYTE);
    protected static final DataAttribute<Byte> MAIN_ARM = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.BYTE);
    protected static final DataAttribute<NbtCompound> LEFT_SHOULDER_DATA = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.NBT_COMPOUND);
    protected static final DataAttribute<NbtCompound> RIGHT_SHOULDER_DATA = SyncedData.registerSerializer(PlayerEntity.class, DataSerializers.NBT_COMPOUND);
    public final PlayerInventory inventory = new PlayerInventory(this);
    protected EnderChestInventory enderchest = new EnderChestInventory();
    public final PlayerMenu playerMenu;
    public InventoryMenu menu;
    protected HungerManager hungerManager = new HungerManager();
    protected int pressedJumpTwiceTimer;
    public float lastBob;
    public float bob;
    public int xpCooldown;
    public double lastCapeX;
    public double lastCapeY;
    public double lastCapeZ;
    public double capeX;
    public double capeY;
    public double capeZ;
    protected boolean sleeping;
    public BlockPos sleepingPos;
    private int sleepingTime;
    public float sleepingCameraOffsetX;
    @Environment(EnvType.CLIENT)
    public float sleepingCameraOffsetY;
    public float sleepingCameraOffsetZ;
    private boolean f_48541506;
    protected boolean isSubmergedInWater;
    private BlockPos spawnPoint;
    private boolean respawnForced;
    public final PlayerAbilities abilities = new PlayerAbilities();
    public int xpLevel;
    public int xp;
    public float xpProgress;
    protected int enchantmentTableSeed;
    protected final float flyingSpeed = 0.02F;
    private int lastXpSoundTime;
    private final GameProfile profile;
    private ItemStack lastItemInMainHand = ItemStack.EMPTY;
    @Environment(EnvType.CLIENT)
    private boolean reducedDebugInfo;
    private final ItemCooldownManager itemCooldownManager = this.createCooldownManager();
    @Nullable
    public FishingBobberEntity fishingBobber;

    public PlayerEntity(World world, GameProfile gameProfile) {
        super(EntityType.PLAYER, world);
        this.setUuid(getUuid(gameProfile));
        this.profile = gameProfile;
        this.playerMenu = new PlayerMenu(this.inventory, !world.isClient, this);
        this.menu = this.playerMenu;
        BlockPos blockPos = world.getSpawnPoint();
        this.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5, 0.0F, 0.0F);
        this.rotationOffset = 180.0F;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(1.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.1F);
        this.getAttributes().register(EntityAttributes.ATTACK_SPEED);
        this.getAttributes().register(EntityAttributes.LUCK);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(ABSORPTION_AMOUNT, 0.0F);
        this.syncedData.register(SCORE, 0);
        this.syncedData.register(MODEL_PARTS, (byte)0);
        this.syncedData.register(MAIN_ARM, (byte)1);
        this.syncedData.register(LEFT_SHOULDER_DATA, new NbtCompound());
        this.syncedData.register(RIGHT_SHOULDER_DATA, new NbtCompound());
    }

    @Override
    public void tick() {
        this.noClip = this.isSpectator();
        if (this.isSpectator()) {
            this.onGround = false;
        }

        if (this.xpCooldown > 0) {
            this.xpCooldown--;
        }

        if (this.isSleeping()) {
            this.sleepingTime++;
            if (this.sleepingTime > 100) {
                this.sleepingTime = 100;
            }

            if (!this.world.isClient) {
                if (!this.checkSleepingPosition()) {
                    this.wakeUp(true, true, false);
                } else if (this.world.isSunny()) {
                    this.wakeUp(false, true, true);
                }
            }
        } else if (this.sleepingTime > 0) {
            this.sleepingTime++;
            if (this.sleepingTime >= 110) {
                this.sleepingTime = 0;
            }
        }

        this.m_89205834();
        this.updateWaterSubmersion();
        super.tick();
        if (!this.world.isClient && this.menu != null && !this.menu.isValid(this)) {
            this.closeMenu();
            this.menu = this.playerMenu;
        }

        if (this.isOnFire() && this.abilities.invulnerable) {
            this.extinguish();
        }

        this.updateCapeAngles();
        if (!this.world.isClient) {
            this.hungerManager.tick(this);
            this.incrementStat(Stats.MINUTES_PLAYED);
            if (this.isAlive()) {
                this.incrementStat(Stats.TIME_SINCE_DEATH);
            }

            if (this.isSneaking()) {
                this.incrementStat(Stats.SNEAK_TIME);
            }

            if (!this.isSleeping()) {
                this.incrementStat(Stats.TIME_SINCE_REST);
            }
        }

        int i = 29999999;
        double d = MathHelper.clamp(this.x, -2.9999999E7, 2.9999999E7);
        double e = MathHelper.clamp(this.z, -2.9999999E7, 2.9999999E7);
        if (d != this.x || e != this.z) {
            this.setPosition(d, this.y, e);
        }

        this.lastAttackedTicks++;
        ItemStack itemStack = this.getItemInMainHand();
        if (!ItemStack.matches(this.lastItemInMainHand, itemStack)) {
            if (!ItemStack.matchesItemIgnoreDamage(this.lastItemInMainHand, itemStack)) {
                this.resetLastAttackedTicks();
            }

            this.lastItemInMainHand = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
        }

        this.updateTurtleHelmet();
        this.itemCooldownManager.update();
        this.updatePlayerPose();
    }

    protected boolean updateWaterSubmersion() {
        this.isSubmergedInWater = this.m_69330161(FluidTags.WATER, true);
        return this.isSubmergedInWater;
    }

    private void updateTurtleHelmet() {
        ItemStack itemStack = this.getEquipment(EquipmentSlot.HEAD);
        if (itemStack.getItem() == Items.TURTLE_HELMET && !this.isSubmergedIn(FluidTags.WATER)) {
            this.addStatusEffect(new StatusEffectInstance(StatusEffects.WATER_BREATHING, 200, 0, false, false, true));
        }
    }

    protected ItemCooldownManager createCooldownManager() {
        return new ItemCooldownManager();
    }

    private void m_89205834() {
        BlockState blockState = this.world.containsBlock(this.getShape().grown(0.0, -0.4F, 0.0).contract(0.001), Blocks.BUBBLE_COLUMN);
        if (blockState != null) {
            if (!this.f_48541506 && !this.firstTick && blockState.getBlock() == Blocks.BUBBLE_COLUMN && !this.isSpectator()) {
                boolean bl = blockState.get(BubbleColumnBlock.DRAG);
                if (bl) {
                    this.world.playSound(this.x, this.y, this.z, SoundEvents.BLOCK_BUBBLE_COLUMN_WHIRLPOOL_INSIDE, this.getSoundCategory(), 1.0F, 1.0F, false);
                } else {
                    this.world.playSound(this.x, this.y, this.z, SoundEvents.BLOCK_BUBBLE_COLUMN_UPWARDS_INSIDE, this.getSoundCategory(), 1.0F, 1.0F, false);
                }
            }

            this.f_48541506 = true;
        } else {
            this.f_48541506 = false;
        }
    }

    private void updateCapeAngles() {
        this.lastCapeX = this.capeX;
        this.lastCapeY = this.capeY;
        this.lastCapeZ = this.capeZ;
        double d = this.x - this.capeX;
        double e = this.y - this.capeY;
        double f = this.z - this.capeZ;
        double g = 10.0;
        if (d > 10.0) {
            this.capeX = this.x;
            this.lastCapeX = this.capeX;
        }

        if (f > 10.0) {
            this.capeZ = this.z;
            this.lastCapeZ = this.capeZ;
        }

        if (e > 10.0) {
            this.capeY = this.y;
            this.lastCapeY = this.capeY;
        }

        if (d < -10.0) {
            this.capeX = this.x;
            this.lastCapeX = this.capeX;
        }

        if (f < -10.0) {
            this.capeZ = this.z;
            this.lastCapeZ = this.capeZ;
        }

        if (e < -10.0) {
            this.capeY = this.y;
            this.lastCapeY = this.capeY;
        }

        this.capeX += d * 0.25;
        this.capeZ += f * 0.25;
        this.capeY += e * 0.25;
    }

    protected void updatePlayerPose() {
        float f;
        float g;
        if (this.isFallFlying()) {
            f = 0.6F;
            g = 0.6F;
        } else if (this.isSleeping()) {
            f = 0.2F;
            g = 0.2F;
        } else if (this.isSwimming() || this.isDoingSpinAttack()) {
            f = 0.6F;
            g = 0.6F;
        } else if (this.isSneaking()) {
            f = 0.6F;
            g = 1.65F;
        } else {
            f = 0.6F;
            g = 1.8F;
        }

        if (f != this.m_64705399() || g != this.m_94915055()) {
            Box box = this.getShape();
            box = new Box(box.minX, box.minY, box.minZ, box.minX + f, box.minY + g, box.minZ + f);
            if (this.world.hasNoCollisions(null, box)) {
                this.setSize(f, g);
            }
        }
    }

    @Override
    public int getMaxNetherPortalTime() {
        return this.abilities.invulnerable ? 1 : 80;
    }

    @Override
    protected SoundEvent getSwimSound() {
        return SoundEvents.ENTITY_PLAYER_SWIM;
    }

    @Override
    protected SoundEvent getSplashSound() {
        return SoundEvents.ENTITY_PLAYER_SPLASH;
    }

    @Override
    protected SoundEvent getHighSpeedSplashSound() {
        return SoundEvents.ENTITY_PLAYER_SPLASH_HIGH_SPEED;
    }

    @Override
    public int getPortalCooldown() {
        return 10;
    }

    @Override
    public void playSound(SoundEvent soundEvent, float f, float g) {
        this.world.playSound(this, this.x, this.y, this.z, soundEvent, this.getSoundCategory(), f, g);
    }

    public void m_02744415(SoundEvent soundEvent, SoundCategory soundCategory, float f, float g) {
    }

    @Override
    public SoundCategory getSoundCategory() {
        return SoundCategory.PLAYERS;
    }

    @Override
    protected int getImmuneToFireTime() {
        return 20;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 9) {
            this.consumeItem();
        } else if (b == 23) {
            this.reducedDebugInfo = false;
        } else if (b == 22) {
            this.reducedDebugInfo = true;
        } else if (b == 43) {
            this.m_85569469(ParticleTypes.CLOUD);
        } else {
            super.doEvent(b);
        }
    }

    @Environment(EnvType.CLIENT)
    private void m_85569469(ParticleOptions particleOptions) {
        for (int i = 0; i < 5; i++) {
            double d = this.random.nextGaussian() * 0.02;
            double e = this.random.nextGaussian() * 0.02;
            double f = this.random.nextGaussian() * 0.02;
            this.world
                .addParticle(
                    particleOptions,
                    this.x + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    this.y + 1.0 + this.random.nextFloat() * this.m_94915055(),
                    this.z + this.random.nextFloat() * this.m_64705399() * 2.0F - this.m_64705399(),
                    d,
                    e,
                    f
                );
        }
    }

    @Override
    protected boolean isDead() {
        return this.getHealth() <= 0.0F || this.isSleeping();
    }

    protected void closeMenu() {
        this.menu = this.playerMenu;
    }

    @Override
    public void rideTick() {
        if (!this.world.isClient && this.isSneaking() && this.isRiding()) {
            this.stopRiding();
            this.setSneaking(false);
        } else {
            double d = this.x;
            double e = this.y;
            double f = this.z;
            float g = this.yaw;
            float h = this.pitch;
            super.rideTick();
            this.lastBob = this.bob;
            this.bob = 0.0F;
            this.tickRidingRelatedStats(this.x - d, this.y - e, this.z - f);
            if (this.getMount() instanceof PigEntity) {
                this.pitch = h;
                this.yaw = g;
                this.bodyYaw = ((PigEntity)this.getMount()).bodyYaw;
            }
        }
    }

    @Override
    protected void serverTickAi() {
        super.serverTickAi();
        this.updateArmSwing();
        this.headYaw = this.yaw;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void resetPos() {
        this.setSize(0.6F, 1.8F);
        super.resetPos();
        this.setHealth(this.getMaxHealth());
        this.deathTicks = 0;
    }

    @Override
    public void mobTick() {
        if (this.pressedJumpTwiceTimer > 0) {
            this.pressedJumpTwiceTimer--;
        }

        if (this.world.getDifficulty() == Difficulty.PEACEFUL && this.world.getGameRules().getBoolean("naturalRegeneration")) {
            if (this.getHealth() < this.getMaxHealth() && this.ticks % 20 == 0) {
                this.heal(1.0F);
            }

            if (this.hungerManager.needsFood() && this.ticks % 10 == 0) {
                this.hungerManager.setFoodLevel(this.hungerManager.getFoodLevel() + 1);
            }
        }

        this.inventory.tick();
        this.lastBob = this.bob;
        super.mobTick();
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (!this.world.isClient) {
            entityAttributeInstance.setBase(this.abilities.getWalkSpeed());
        }

        this.flyingSpeed = 0.02F;
        if (this.isSprinting()) {
            this.flyingSpeed = (float)(this.flyingSpeed + 0.005999999865889549);
        }

        this.setSpeed((float)entityAttributeInstance.get());
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float g = (float)(Math.atan(-this.velocityY * 0.2F) * 15.0);
        if (f > 0.1F) {
            f = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F || this.isSwimming()) {
            f = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            g = 0.0F;
        }

        this.bob = this.bob + (f - this.bob) * 0.4F;
        this.tilt = this.tilt + (g - this.tilt) * 0.8F;
        if (this.getHealth() > 0.0F && !this.isSpectator()) {
            Box box;
            if (this.isRiding() && !this.getMount().removed) {
                box = this.getShape().union(this.getMount().getShape()).grown(1.0, 0.0, 1.0);
            } else {
                box = this.getShape().grown(1.0, 0.5, 1.0);
            }

            List<Entity> list = this.world.getEntities(this, box);

            for (int i = 0; i < list.size(); i++) {
                Entity entity = list.get(i);
                if (!entity.removed) {
                    this.onEntityCollision(entity);
                }
            }
        }

        this.playShoulderAmbientSound(this.getLeftShoulderData());
        this.playShoulderAmbientSound(this.getRightShoulderData());
        if (!this.world.isClient && (this.fallDistance > 0.5F || this.isInWater() || this.isRiding()) || this.abilities.flying) {
            this.dropShoulderEntities();
        }
    }

    private void playShoulderAmbientSound(@Nullable NbtCompound nbtCompound) {
        if (nbtCompound != null && !nbtCompound.contains("Silent") || !nbtCompound.getBoolean("Silent")) {
            String string = nbtCompound.getString("id");
            EntityType.getType(string)
                .filter(entityType -> entityType == EntityType.PARROT)
                .ifPresent(entityType -> ParrotEntity.playAmbientSound(this.world, this));
        }
    }

    private void onEntityCollision(Entity entity) {
        entity.onPlayerCollision(this);
    }

    public int getScore() {
        return this.syncedData.get(SCORE);
    }

    public void setScore(int i) {
        this.syncedData.set(SCORE, i);
    }

    public void addToScore(int i) {
        int j = this.getScore();
        this.syncedData.set(SCORE, j + i);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.setSize(0.2F, 0.2F);
        this.setPosition(this.x, this.y, this.z);
        this.velocityY = 0.1F;
        if ("Notch".equals(this.getName().getString())) {
            this.dropItem(new ItemStack(Items.APPLE), true, false);
        }

        if (!this.isSpectator()) {
            this.m_72373583(damageSource);
        }

        if (damageSource != null) {
            this.velocityX = -MathHelper.cos((this.damagedSwingDir + this.yaw) * (float) (Math.PI / 180.0)) * 0.1F;
            this.velocityZ = -MathHelper.sin((this.damagedSwingDir + this.yaw) * (float) (Math.PI / 180.0)) * 0.1F;
        } else {
            this.velocityX = 0.0;
            this.velocityZ = 0.0;
        }

        this.incrementStat(Stats.DEATHS);
        this.clearStat(Stats.CUSTOM.get(Stats.TIME_SINCE_DEATH));
        this.clearStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        this.extinguish();
        this.setFlag(0, false);
    }

    @Override
    protected void m_36977034() {
        super.m_36977034();
        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.vanishCursedItems();
            this.inventory.dropAll();
        }
    }

    protected void vanishCursedItems() {
        for (int i = 0; i < this.inventory.getSize(); i++) {
            ItemStack itemStack = this.inventory.getItem(i);
            if (!itemStack.isEmpty() && EnchantmentHelper.getVanishingCurseLevel(itemStack)) {
                this.inventory.removeItemQuietly(i);
            }
        }
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource damageSource) {
        if (damageSource == DamageSource.ON_FIRE) {
            return SoundEvents.ENTITY_PLAYER_HURT_ON_FIRE;
        } else if (damageSource == DamageSource.DROWN) {
            return SoundEvents.ENTITY_PLAYER_HURT_DROWN;
        } else {
            return damageSource == DamageSource.SWEET_BERRY_BUSH ? SoundEvents.ENTITY_PLAYER_HURT_SWEET_BERRY_BUSH : SoundEvents.ENTITY_PLAYER_HURT;
        }
    }

    @Override
    protected SoundEvent getDeathSound() {
        return SoundEvents.ENTITY_PLAYER_DEATH;
    }

    @Nullable
    public ItemEntity dropItem(boolean bl) {
        return this.dropItem(
            this.inventory
                .removeItem(this.inventory.selectedSlot, bl && !this.inventory.getSelectedItem().isEmpty() ? this.inventory.getSelectedItem().getSize() : 1),
            false,
            true
        );
    }

    @Nullable
    public ItemEntity dropItem(ItemStack itemStack, boolean bl) {
        return this.dropItem(itemStack, false, bl);
    }

    @Nullable
    public ItemEntity dropItem(ItemStack itemStack, boolean bl, boolean bl2) {
        if (itemStack.isEmpty()) {
            return null;
        }

        double d = this.y - 0.3F + this.getEyeHeight();
        ItemEntity itemEntity = new ItemEntity(this.world, this.x, d, this.z, itemStack);
        itemEntity.setPickUpDelay(40);
        if (bl2) {
            itemEntity.setThrower(this.getUuid());
        }

        if (bl) {
            float f = this.random.nextFloat() * 0.5F;
            float g = this.random.nextFloat() * (float) (Math.PI * 2);
            itemEntity.velocityX = -MathHelper.sin(g) * f;
            itemEntity.velocityZ = MathHelper.cos(g) * f;
            itemEntity.velocityY = 0.2F;
        } else {
            float h = 0.3F;
            itemEntity.velocityX = -MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * h;
            itemEntity.velocityZ = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * MathHelper.cos(this.pitch * (float) (Math.PI / 180.0)) * h;
            itemEntity.velocityY = -MathHelper.sin(this.pitch * (float) (Math.PI / 180.0)) * h + 0.1F;
            float i = this.random.nextFloat() * (float) (Math.PI * 2);
            h = 0.02F * this.random.nextFloat();
            itemEntity.velocityX = itemEntity.velocityX + Math.cos(i) * h;
            itemEntity.velocityY = itemEntity.velocityY + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
            itemEntity.velocityZ = itemEntity.velocityZ + Math.sin(i) * h;
        }

        ItemStack itemStack2 = this.spawnItem(itemEntity);
        if (bl2) {
            if (!itemStack2.isEmpty()) {
                this.incrementStat(Stats.DROPPED.get(itemStack2.getItem()), itemStack.getSize());
            }

            this.incrementStat(Stats.DROPS);
        }

        return itemEntity;
    }

    protected ItemStack spawnItem(ItemEntity itemEntity) {
        this.world.addEntity(itemEntity);
        return itemEntity.getItem();
    }

    public float getMiningSpeed(BlockState blockState) {
        float f = this.inventory.getMiningSpeed(blockState);
        if (f > 1.0F) {
            int i = EnchantmentHelper.getEfficiencyLevel(this);
            ItemStack itemStack = this.getItemInMainHand();
            if (i > 0 && !itemStack.isEmpty()) {
                f += i * i + 1;
            }
        }

        if (StatusEffectUtils.hasHaste(this)) {
            f *= 1.0F + (StatusEffectUtils.getHasteAmplifier(this) + 1) * 0.2F;
        }

        if (this.hasStatusEffect(StatusEffects.MINING_FATIGUE)) {
            float g;
            switch (this.getEffectInstance(StatusEffects.MINING_FATIGUE).getAmplifier()) {
                case 0:
                    g = 0.3F;
                    break;
                case 1:
                    g = 0.09F;
                    break;
                case 2:
                    g = 0.0027F;
                    break;
                case 3:
                default:
                    g = 8.1E-4F;
            }

            f *= g;
        }

        if (this.isSubmergedIn(FluidTags.WATER) && !EnchantmentHelper.getAquaAffinityLevel(this)) {
            f /= 5.0F;
        }

        if (!this.onGround) {
            f /= 5.0F;
        }

        return f;
    }

    public boolean canMineBlock(BlockState blockState) {
        return blockState.getMaterial().isToolNotRequired() || this.inventory.canMineBlock(blockState);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.setUuid(getUuid(this.profile));
        NbtList nbtList = nbtCompound.getList("Inventory", 10);
        this.inventory.readNbt(nbtList);
        this.inventory.selectedSlot = nbtCompound.getInt("SelectedItemSlot");
        this.sleeping = nbtCompound.getBoolean("Sleeping");
        this.sleepingTime = nbtCompound.getShort("SleepTimer");
        this.xpProgress = nbtCompound.getFloat("XpP");
        this.xpLevel = nbtCompound.getInt("XpLevel");
        this.xp = nbtCompound.getInt("XpTotal");
        this.enchantmentTableSeed = nbtCompound.getInt("XpSeed");
        if (this.enchantmentTableSeed == 0) {
            this.enchantmentTableSeed = this.random.nextInt();
        }

        this.setScore(nbtCompound.getInt("Score"));
        if (this.sleeping) {
            this.sleepingPos = new BlockPos(this);
            this.wakeUp(true, true, false);
        }

        if (nbtCompound.contains("SpawnX", 99) && nbtCompound.contains("SpawnY", 99) && nbtCompound.contains("SpawnZ", 99)) {
            this.spawnPoint = new BlockPos(nbtCompound.getInt("SpawnX"), nbtCompound.getInt("SpawnY"), nbtCompound.getInt("SpawnZ"));
            this.respawnForced = nbtCompound.getBoolean("SpawnForced");
        }

        this.hungerManager.readNbt(nbtCompound);
        this.abilities.readNbt(nbtCompound);
        if (nbtCompound.contains("EnderItems", 9)) {
            this.enderchest.readNbt(nbtCompound.getList("EnderItems", 10));
        }

        if (nbtCompound.contains("ShoulderEntityLeft", 10)) {
            this.setLeftShoulderData(nbtCompound.getCompound("ShoulderEntityLeft"));
        }

        if (nbtCompound.contains("ShoulderEntityRight", 10)) {
            this.setRightShoulderData(nbtCompound.getCompound("ShoulderEntityRight"));
        }

        if (!this.world.isClient && this.world.m_53677758() != null && this.getEffects().keySet().contains(StatusEffects.BAD_OMEN)) {
            this.world.m_53677758().m_35888662(this);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
        nbtCompound.putInt("DataVersion", SharedConstants.m_66841122().getWorldVersion());
        nbtCompound.put("Inventory", this.inventory.writeNbt(new NbtList()));
        nbtCompound.putInt("SelectedItemSlot", this.inventory.selectedSlot);
        nbtCompound.putBoolean("Sleeping", this.sleeping);
        nbtCompound.putShort("SleepTimer", (short)this.sleepingTime);
        nbtCompound.putFloat("XpP", this.xpProgress);
        nbtCompound.putInt("XpLevel", this.xpLevel);
        nbtCompound.putInt("XpTotal", this.xp);
        nbtCompound.putInt("XpSeed", this.enchantmentTableSeed);
        nbtCompound.putInt("Score", this.getScore());
        if (this.spawnPoint != null) {
            nbtCompound.putInt("SpawnX", this.spawnPoint.getX());
            nbtCompound.putInt("SpawnY", this.spawnPoint.getY());
            nbtCompound.putInt("SpawnZ", this.spawnPoint.getZ());
            nbtCompound.putBoolean("SpawnForced", this.respawnForced);
        }

        this.hungerManager.writeNbt(nbtCompound);
        this.abilities.writeNbt(nbtCompound);
        nbtCompound.put("EnderItems", this.enderchest.toNbt());
        if (!this.getLeftShoulderData().isEmpty()) {
            nbtCompound.put("ShoulderEntityLeft", this.getLeftShoulderData());
        }

        if (!this.getRightShoulderData().isEmpty()) {
            nbtCompound.put("ShoulderEntityRight", this.getRightShoulderData());
        }
    }

    @Override
    public boolean takeDamage(DamageSource damageSource, float f) {
        if (this.isInvulnerable(damageSource)) {
            return false;
        }

        if (this.abilities.invulnerable && !damageSource.isOutOfWorld()) {
            return false;
        }

        this.farFromPlayerTicks = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (this.isSleeping() && !this.world.isClient) {
            this.wakeUp(true, true, false);
        }

        this.dropShoulderEntities();
        if (damageSource.isScaledWithDifficulty()) {
            if (this.world.getDifficulty() == Difficulty.PEACEFUL) {
                f = 0.0F;
            }

            if (this.world.getDifficulty() == Difficulty.EASY) {
                f = Math.min(f / 2.0F + 1.0F, f);
            }

            if (this.world.getDifficulty() == Difficulty.HARD) {
                f = f * 3.0F / 2.0F;
            }
        }

        return f == 0.0F ? false : super.takeDamage(damageSource, f);
    }

    @Override
    protected void blockWithShield(LivingEntity livingEntity) {
        super.blockWithShield(livingEntity);
        if (livingEntity.getItemInMainHand().getItem() instanceof AxeItem) {
            this.disableShield(true);
        }
    }

    public boolean canAttack(PlayerEntity playerEntity) {
        AbstractTeam abstractTeam = this.getTeam();
        AbstractTeam abstractTeam2 = playerEntity.getTeam();
        if (abstractTeam == null) {
            return true;
        } else {
            return !abstractTeam.isAlliedTo(abstractTeam2) ? true : abstractTeam.allowFriendlyFire();
        }
    }

    @Override
    protected void damageArmor(float f) {
        this.inventory.damageArmor(f);
    }

    @Override
    protected void damageShield(float f) {
        if (f >= 3.0F && this.itemInUse.getItem() == Items.SHIELD) {
            int i = 1 + MathHelper.floor(f);
            this.itemInUse.takeDamageAndBreak(i, this);
            if (this.itemInUse.isEmpty()) {
                InteractionHand interactionHand = this.getHandInUse();
                if (interactionHand == InteractionHand.MAIN_HAND) {
                    this.setEquipment(EquipmentSlot.MAIN_HAND, ItemStack.EMPTY);
                } else {
                    this.setEquipment(EquipmentSlot.OFF_HAND, ItemStack.EMPTY);
                }

                this.itemInUse = ItemStack.EMPTY;
                this.playSound(SoundEvents.ITEM_SHIELD_BREAK, 0.8F, 0.8F + this.world.random.nextFloat() * 0.4F);
            }
        }
    }

    public float getArmorEquippedRatio() {
        int i = 0;

        for (ItemStack itemStack : this.inventory.armor) {
            if (!itemStack.isEmpty()) {
                i++;
            }
        }

        return (float)i / this.inventory.armor.size();
    }

    @Override
    protected void applyDamage(DamageSource damageSource, float f) {
        if (!this.isInvulnerable(damageSource)) {
            f = this.getDamageAfterArmor(damageSource, f);
            f = this.getDamageAfterEffectsAndEnchantments(damageSource, f);
            float g = f;
            f = Math.max(f - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (g - f));
            float h = g - f;
            if (h > 0.0F && h < 3.4028235E37F) {
                this.incrementStat(Stats.DAMAGE_ABSORBED, Math.round(h * 10.0F));
            }

            if (f != 0.0F) {
                this.addFatigue(damageSource.getExhaustion());
                float i = this.getHealth();
                this.setHealth(this.getHealth() - f);
                this.getDamageTracker().recordDamage(damageSource, i, f);
                if (f < 3.4028235E37F) {
                    this.incrementStat(Stats.DAMAGE_TAKEN, Math.round(f * 10.0F));
                }
            }
        }
    }

    public void openSignEditor(SignBlockEntity signBlockEntity) {
    }

    public void openCommandBlockMinecartMenu(CommandExecutor commandExecutor) {
    }

    public void openCommandBlockMenu(CommandBlockBlockEntity commandBlockBlockEntity) {
    }

    public void openStructureBlockMenu(StructureBlockEntity structureBlockEntity) {
    }

    public void m_94915624(JigsawBlockEntity jigsawBlockEntity) {
    }

    public void openHorseMenu(HorseBaseEntity horseBaseEntity, Inventory inventory) {
    }

    public OptionalInt m_82890790(@Nullable NamedMenuProvider namedMenuProvider) {
        return OptionalInt.empty();
    }

    public void m_71098426(int i, TradeOffers tradeOffers) {
    }

    public void openEditBookScreen(ItemStack itemStack, InteractionHand interactionHand) {
    }

    public InteractionResult interact(Entity entity, InteractionHand interactionHand) {
        if (this.isSpectator()) {
            if (entity instanceof NamedMenuProvider) {
                this.m_82890790((NamedMenuProvider)entity);
            }

            return InteractionResult.PASS;
        } else {
            ItemStack itemStack = this.getItemInHand(interactionHand);
            ItemStack itemStack2 = itemStack.isEmpty() ? ItemStack.EMPTY : itemStack.copy();
            if (entity.interact(this, interactionHand)) {
                if (this.abilities.creativeMode && itemStack == this.getItemInHand(interactionHand) && itemStack.getSize() < itemStack2.getSize()) {
                    itemStack.setSize(itemStack2.getSize());
                }

                return InteractionResult.SUCCESS;
            } else {
                if (!itemStack.isEmpty() && entity instanceof LivingEntity) {
                    if (this.abilities.creativeMode) {
                        itemStack = itemStack2;
                    }

                    if (itemStack.interact(this, (LivingEntity)entity, interactionHand)) {
                        if (itemStack.isEmpty() && !this.abilities.creativeMode) {
                            this.setItemInHand(interactionHand, ItemStack.EMPTY);
                        }

                        return InteractionResult.SUCCESS;
                    }
                }

                return InteractionResult.PASS;
            }
        }
    }

    @Override
    public double getRideHeight() {
        return -0.35;
    }

    @Override
    public void stopRiding() {
        super.stopRiding();
        this.boardingCooldown = 0;
    }

    public void attack(Entity entity) {
        if (entity.canBePunched()) {
            if (!entity.onPunched(this)) {
                float f = (float)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
                float g;
                if (entity instanceof LivingEntity) {
                    g = EnchantmentHelper.modifyDamage(this.getItemInMainHand(), ((LivingEntity)entity).getMobType());
                } else {
                    g = EnchantmentHelper.modifyDamage(this.getItemInMainHand(), MobType.UNDEFINED);
                }

                float i = this.setAttackSpeed(0.5F);
                f *= 0.2F + i * i * 0.8F;
                g *= i;
                this.resetLastAttackedTicks();
                if (f > 0.0F || g > 0.0F) {
                    boolean bl = i > 0.9F;
                    boolean bl2 = false;
                    int j = 0;
                    j += EnchantmentHelper.getKnockbackLevel(this);
                    if (this.isSprinting() && bl) {
                        this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_KNOCKBACK, this.getSoundCategory(), 1.0F, 1.0F);
                        j++;
                        bl2 = true;
                    }

                    boolean bl3 = bl
                        && this.fallDistance > 0.0F
                        && !this.onGround
                        && !this.isClimbing()
                        && !this.isInWater()
                        && !this.hasStatusEffect(StatusEffects.BLINDNESS)
                        && !this.isRiding()
                        && entity instanceof LivingEntity;
                    bl3 = bl3 && !this.isSprinting();
                    if (bl3) {
                        f *= 1.5F;
                    }

                    f += g;
                    boolean bl4 = false;
                    double d = this.walkDistance - this.lastWalkDistance;
                    if (bl && !bl3 && !bl2 && this.onGround && d < this.getSpeed()) {
                        ItemStack itemStack = this.getItemInHand(InteractionHand.MAIN_HAND);
                        if (itemStack.getItem() instanceof SwordItem) {
                            bl4 = true;
                        }
                    }

                    float k = 0.0F;
                    boolean bl5 = false;
                    int l = EnchantmentHelper.getFireAspectLevel(this);
                    if (entity instanceof LivingEntity) {
                        k = ((LivingEntity)entity).getHealth();
                        if (l > 0 && !entity.isOnFire()) {
                            bl5 = true;
                            entity.setOnFireFor(1);
                        }
                    }

                    double e = entity.velocityX;
                    double m = entity.velocityY;
                    double n = entity.velocityZ;
                    boolean bl6 = entity.takeDamage(DamageSource.player(this), f);
                    if (bl6) {
                        if (j > 0) {
                            if (entity instanceof LivingEntity) {
                                ((LivingEntity)entity)
                                    .applyKnockback(
                                        this,
                                        j * 0.5F,
                                        MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)),
                                        -MathHelper.cos(this.yaw * (float) (Math.PI / 180.0))
                                    );
                            } else {
                                entity.addVelocity(
                                    -MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)) * j * 0.5F,
                                    0.1,
                                    MathHelper.cos(this.yaw * (float) (Math.PI / 180.0)) * j * 0.5F
                                );
                            }

                            this.velocityX *= 0.6;
                            this.velocityZ *= 0.6;
                            this.setSprinting(false);
                        }

                        if (bl4) {
                            float o = 1.0F + EnchantmentHelper.getSweepingDamageRatio(this) * f;

                            for (LivingEntity livingEntity : this.world.getEntities(LivingEntity.class, entity.getShape().grown(1.0, 0.25, 1.0))) {
                                if (livingEntity != this
                                    && livingEntity != entity
                                    && !this.isAlliedTo(livingEntity)
                                    && (!(livingEntity instanceof ArmorStandEntity) || !((ArmorStandEntity)livingEntity).isMarker())
                                    && this.squaredDistanceTo(livingEntity) < 9.0) {
                                    livingEntity.applyKnockback(
                                        this, 0.4F, MathHelper.sin(this.yaw * (float) (Math.PI / 180.0)), -MathHelper.cos(this.yaw * (float) (Math.PI / 180.0))
                                    );
                                    livingEntity.takeDamage(DamageSource.player(this), o);
                                }
                            }

                            this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_SWEEP, this.getSoundCategory(), 1.0F, 1.0F);
                            this.doSweepAttackEffect();
                        }

                        if (entity instanceof ServerPlayerEntity && entity.damaged) {
                            ((ServerPlayerEntity)entity).networkHandler.sendPacket(new EntityVelocityS2CPacket(entity));
                            entity.damaged = false;
                            entity.velocityX = e;
                            entity.velocityY = m;
                            entity.velocityZ = n;
                        }

                        if (bl3) {
                            this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_CRIT, this.getSoundCategory(), 1.0F, 1.0F);
                            this.addCritParticles(entity);
                        }

                        if (!bl3 && !bl4) {
                            if (bl) {
                                this.world
                                    .playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_STRONG, this.getSoundCategory(), 1.0F, 1.0F);
                            } else {
                                this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_WEAK, this.getSoundCategory(), 1.0F, 1.0F);
                            }
                        }

                        if (g > 0.0F) {
                            this.addEnchantedCritParticles(entity);
                        }

                        this.setLastAttackedMob(entity);
                        if (entity instanceof LivingEntity) {
                            EnchantmentHelper.applyProtectionWildcard((LivingEntity)entity, this);
                        }

                        EnchantmentHelper.applyDamageWildcard(this, entity);
                        ItemStack itemStack2 = this.getItemInMainHand();
                        Entity entity2 = entity;
                        if (entity instanceof EnderDragonPart) {
                            EnderDragon enderDragon = ((EnderDragonPart)entity).dragon;
                            if (enderDragon instanceof LivingEntity) {
                                entity2 = (LivingEntity)enderDragon;
                            }
                        }

                        if (!itemStack2.isEmpty() && entity2 instanceof LivingEntity) {
                            itemStack2.attack((LivingEntity)entity2, this);
                            if (itemStack2.isEmpty()) {
                                this.setItemInHand(InteractionHand.MAIN_HAND, ItemStack.EMPTY);
                            }
                        }

                        if (entity instanceof LivingEntity) {
                            float p = k - ((LivingEntity)entity).getHealth();
                            this.incrementStat(Stats.DAMAGE_DEALT, Math.round(p * 10.0F));
                            if (l > 0) {
                                entity.setOnFireFor(l * 4);
                            }

                            if (this.world instanceof ServerWorld && p > 2.0F) {
                                int q = (int)(p * 0.5);
                                ((ServerWorld)this.world)
                                    .addParticle(
                                        ParticleTypes.DAMAGE_INDICATOR, entity.x, entity.y + entity.m_94915055() * 0.5F, entity.z, q, 0.1, 0.0, 0.1, 0.2
                                    );
                            }
                        }

                        this.addFatigue(0.1F);
                    } else {
                        this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_ATTACK_NODAMAGE, this.getSoundCategory(), 1.0F, 1.0F);
                        if (bl5) {
                            entity.extinguish();
                        }
                    }
                }
            }
        }
    }

    @Override
    protected void m_33985211(LivingEntity livingEntity) {
        this.attack(livingEntity);
    }

    public void disableShield(boolean bl) {
        float f = 0.25F + EnchantmentHelper.getEfficiencyLevel(this) * 0.05F;
        if (bl) {
            f += 0.75F;
        }

        if (this.random.nextFloat() < f) {
            this.getItemCooldownManager().set(Items.SHIELD, 100);
            this.clearItemInUse();
            this.world.doEntityEvent(this, (byte)30);
        }
    }

    public void addCritParticles(Entity entity) {
    }

    public void addEnchantedCritParticles(Entity entity) {
    }

    public void doSweepAttackEffect() {
        double d = -MathHelper.sin(this.yaw * (float) (Math.PI / 180.0));
        double e = MathHelper.cos(this.yaw * (float) (Math.PI / 180.0));
        if (this.world instanceof ServerWorld) {
            ((ServerWorld)this.world).addParticle(ParticleTypes.SWEEP_ATTACK, this.x + d, this.y + this.m_94915055() * 0.5, this.z + e, 0, d, 0.0, e, 0.0);
        }
    }

    @Environment(EnvType.CLIENT)
    public void respawn() {
    }

    @Override
    public void remove() {
        super.remove();
        this.playerMenu.close(this);
        if (this.menu != null) {
            this.menu.close(this);
        }
    }

    @Override
    public boolean isInWall() {
        return !this.sleeping && super.isInWall();
    }

    public boolean isLocal() {
        return false;
    }

    public GameProfile getGameProfile() {
        return this.profile;
    }

    public PlayerEntity.SleepAllowedStatus trySleep(BlockPos blockPos) {
        Direction direction = this.world.getBlockState(blockPos).get(HorizontalFacingBlock.FACING);
        if (!this.world.isClient) {
            if (this.isSleeping() || !this.isAlive()) {
                return PlayerEntity.SleepAllowedStatus.OTHER_PROBLEM;
            }

            if (!this.world.dimension.isNatural()) {
                return PlayerEntity.SleepAllowedStatus.NOT_POSSIBLE_HERE;
            }

            if (this.world.isSunny()) {
                return PlayerEntity.SleepAllowedStatus.NOT_POSSIBLE_NOW;
            }

            if (!this.isBedWithinRange(blockPos, direction)) {
                return PlayerEntity.SleepAllowedStatus.TOO_FAR_AWAY;
            }

            if (!this.isCreative()) {
                double d = 8.0;
                double e = 5.0;
                List<MonsterEntity> list = this.world
                    .getEntities(
                        MonsterEntity.class,
                        new Box(
                            blockPos.getX() - 8.0,
                            blockPos.getY() - 5.0,
                            blockPos.getZ() - 8.0,
                            blockPos.getX() + 8.0,
                            blockPos.getY() + 5.0,
                            blockPos.getZ() + 8.0
                        ),
                        new PlayerEntity.IsAngryAtPlayerPredicate(this)
                    );
                if (!list.isEmpty()) {
                    return PlayerEntity.SleepAllowedStatus.NOT_SAFE;
                }
            }
        }

        if (this.isRiding()) {
            this.stopRiding();
        }

        this.dropShoulderEntities();
        this.clearStat(Stats.CUSTOM.get(Stats.TIME_SINCE_REST));
        this.setSize(0.2F, 0.2F);
        if (this.world.isChunkLoaded(blockPos)) {
            float f = 0.5F + direction.getOffsetX() * 0.4F;
            float g = 0.5F + direction.getOffsetZ() * 0.4F;
            this.setSleepingCameraOffset(direction);
            this.setPosition(blockPos.getX() + f, blockPos.getY() + 0.6875F, blockPos.getZ() + g);
        } else {
            this.setPosition(blockPos.getX() + 0.5F, blockPos.getY() + 0.6875F, blockPos.getZ() + 0.5F);
        }

        this.sleeping = true;
        this.sleepingTime = 0;
        this.sleepingPos = blockPos;
        this.velocityX = 0.0;
        this.velocityY = 0.0;
        this.velocityZ = 0.0;
        if (!this.world.isClient) {
            this.world.updatePlayersSleepingStatus();
        }

        return PlayerEntity.SleepAllowedStatus.OK;
    }

    private boolean isBedWithinRange(BlockPos blockPos, Direction direction) {
        if (Math.abs(this.x - blockPos.getX()) <= 3.0 && Math.abs(this.y - blockPos.getY()) <= 2.0 && Math.abs(this.z - blockPos.getZ()) <= 3.0) {
            return true;
        }

        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        return Math.abs(this.x - blockPos2.getX()) <= 3.0 && Math.abs(this.y - blockPos2.getY()) <= 2.0 && Math.abs(this.z - blockPos2.getZ()) <= 3.0;
    }

    private void setSleepingCameraOffset(Direction direction) {
        this.sleepingCameraOffsetX = -1.8F * direction.getOffsetX();
        this.sleepingCameraOffsetZ = -1.8F * direction.getOffsetZ();
    }

    public void wakeUp(boolean bl, boolean bl2, boolean bl3) {
        this.setSize(0.6F, 1.8F);
        BlockState blockState = this.world.getBlockState(this.sleepingPos);
        if (this.sleepingPos != null && blockState.getBlock() instanceof BedBlock) {
            this.world.setBlockState(this.sleepingPos, blockState.set(BedBlock.OCCUPIED, false), 4);
            BlockPos blockPos = BedBlock.getSpawnPoint(this.world, this.sleepingPos, 0);
            if (blockPos == null) {
                blockPos = this.sleepingPos.up();
            }

            this.setPosition(blockPos.getX() + 0.5F, blockPos.getY() + 0.1F, blockPos.getZ() + 0.5F);
        }

        this.sleeping = false;
        if (!this.world.isClient && bl2) {
            this.world.updatePlayersSleepingStatus();
        }

        this.sleepingTime = bl ? 0 : 100;
        if (bl3) {
            this.setSpawnPoint(this.sleepingPos, false);
        }
    }

    private boolean checkSleepingPosition() {
        return this.world.getBlockState(this.sleepingPos).getBlock() instanceof BedBlock;
    }

    @Nullable
    public static BlockPos loadSpawnPoint(BlockView blockView, BlockPos blockPos, boolean bl) {
        Block block = blockView.getBlockState(blockPos).getBlock();
        if (!(block instanceof BedBlock)) {
            if (!bl) {
                return null;
            }

            boolean bl2 = block.canRespawnIn();
            boolean bl3 = blockView.getBlockState(blockPos.up()).getBlock().canRespawnIn();
            return bl2 && bl3 ? blockPos : null;
        } else {
            return BedBlock.getSpawnPoint(blockView, blockPos, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getSleepingCameraAngle() {
        if (this.sleepingPos != null) {
            Direction direction = this.world.getBlockState(this.sleepingPos).get(HorizontalFacingBlock.FACING);
            switch (direction) {
                case SOUTH:
                    return 90.0F;
                case WEST:
                    return 0.0F;
                case NORTH:
                    return 270.0F;
                case EAST:
                    return 180.0F;
            }
        }

        return 0.0F;
    }

    @Override
    public boolean isSleeping() {
        return this.sleeping;
    }

    public boolean isSleepingLongEnough() {
        return this.sleeping && this.sleepingTime >= 100;
    }

    public int getSleepingTime() {
        return this.sleepingTime;
    }

    public void addMessage(Text text, boolean bl) {
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
    }

    public boolean isRespawnForced() {
        return this.respawnForced;
    }

    public void setSpawnPoint(BlockPos blockPos, boolean bl) {
        if (blockPos != null) {
            this.spawnPoint = blockPos;
            this.respawnForced = bl;
        } else {
            this.spawnPoint = null;
            this.respawnForced = false;
        }
    }

    public void incrementStat(Identifier identifier) {
        this.incrementStat(Stats.CUSTOM.get(identifier));
    }

    public void incrementStat(Identifier identifier, int i) {
        this.incrementStat(Stats.CUSTOM.get(identifier), i);
    }

    public void incrementStat(Stat<?> stat) {
        this.incrementStat(stat, 1);
    }

    public void incrementStat(Stat<?> stat, int i) {
    }

    public void clearStat(Stat<?> stat) {
    }

    public int unlockRecipes(Collection<Recipe<?>> collection) {
        return 0;
    }

    public void unlockRecipes(Identifier[] identifiers) {
    }

    public int lockRecipes(Collection<Recipe<?>> collection) {
        return 0;
    }

    @Override
    public void jump() {
        super.jump();
        this.incrementStat(Stats.JUMPS);
        if (this.isSprinting()) {
            this.addFatigue(0.2F);
        } else {
            this.addFatigue(0.05F);
        }
    }

    @Override
    public void moveRelative(float f, float g, float h) {
        double d = this.x;
        double e = this.y;
        double i = this.z;
        if (this.isSwimming() && !this.isRiding()) {
            double j = this.getLookVector().y;
            double k = j < -0.2 ? 0.085 : 0.06;
            if (j <= 0.0 || this.jumping || !this.world.getBlockState(new BlockPos(this.x, this.y + 1.0 - 0.1, this.z)).getFluidState().isEmpty()) {
                this.velocityY = this.velocityY + (j - this.velocityY) * k;
            }
        }

        if (this.abilities.flying && !this.isRiding()) {
            double l = this.velocityY;
            float m = this.flyingSpeed;
            this.flyingSpeed = this.abilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
            super.moveRelative(f, g, h);
            this.velocityY = l * 0.6;
            this.flyingSpeed = m;
            this.fallDistance = 0.0F;
            this.setFlag(7, false);
        } else {
            super.moveRelative(f, g, h);
        }

        this.tickNonRidingMovementRelatedStats(this.x - d, this.y - e, this.z - i);
    }

    @Override
    public void updateSwimming() {
        if (this.abilities.flying) {
            this.setSwimming(false);
        } else {
            super.updateSwimming();
        }
    }

    @Environment(EnvType.CLIENT)
    protected boolean doesNotSuffocate(BlockPos blockPos) {
        BlockPos blockPos2 = blockPos.up();
        return this.shouldSuffocate(blockPos) && !this.world.getBlockState(blockPos2).isSolid(this.world, blockPos2);
    }

    @Environment(EnvType.CLIENT)
    protected boolean shouldSuffocate(BlockPos blockPos) {
        return !this.world.getBlockState(blockPos).isSolid(this.world, blockPos);
    }

    @Override
    public float getSpeed() {
        return (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
    }

    public void tickNonRidingMovementRelatedStats(double d, double e, double f) {
        if (!this.isRiding()) {
            if (this.isSwimming()) {
                int i = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
                if (i > 0) {
                    this.incrementStat(Stats.CM_SWUM, i);
                    this.addFatigue(0.01F * i * 0.01F);
                }
            } else if (this.m_69330161(FluidTags.WATER, true)) {
                int j = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
                if (j > 0) {
                    this.incrementStat(Stats.CM_DIVEN, j);
                    this.addFatigue(0.01F * j * 0.01F);
                }
            } else if (this.isInWater()) {
                int k = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (k > 0) {
                    this.incrementStat(Stats.WALK_ON_WATER_ONE_CM, k);
                    this.addFatigue(0.01F * k * 0.01F);
                }
            } else if (this.isClimbing()) {
                if (e > 0.0) {
                    this.incrementStat(Stats.CM_CLIMB, (int)Math.round(e * 100.0));
                }
            } else if (this.onGround) {
                int l = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (l > 0) {
                    if (this.isSprinting()) {
                        this.incrementStat(Stats.SPRINT_ONE_CM, l);
                        this.addFatigue(0.1F * l * 0.01F);
                    } else if (this.isSneaking()) {
                        this.incrementStat(Stats.CROUCH_ONE_CM, l);
                        this.addFatigue(0.0F * l * 0.01F);
                    } else {
                        this.incrementStat(Stats.CM_WALKED, l);
                        this.addFatigue(0.0F * l * 0.01F);
                    }
                }
            } else if (this.isFallFlying()) {
                int m = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
                this.incrementStat(Stats.CM_AVIATED, m);
            } else {
                int n = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (n > 25) {
                    this.incrementStat(Stats.CM_FLOWN, n);
                }
            }
        }
    }

    private void tickRidingRelatedStats(double d, double e, double f) {
        if (this.isRiding()) {
            int i = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
            if (i > 0) {
                if (this.getMount() instanceof MinecartEntity) {
                    this.incrementStat(Stats.CM_MINECART, i);
                } else if (this.getMount() instanceof BoatEntity) {
                    this.incrementStat(Stats.CM_SAILED, i);
                } else if (this.getMount() instanceof PigEntity) {
                    this.incrementStat(Stats.CM_PIG, i);
                } else if (this.getMount() instanceof HorseBaseEntity) {
                    this.incrementStat(Stats.CM_HORSE, i);
                }
            }
        }
    }

    @Override
    public void takeFallDamage(float f, float g) {
        if (!this.abilities.canFly) {
            if (f >= 2.0F) {
                this.incrementStat(Stats.CM_FALLEN, (int)Math.round(f * 100.0));
            }

            super.takeFallDamage(f, g);
        }
    }

    @Override
    protected void doSplashEffect() {
        if (!this.isSpectator()) {
            super.doSplashEffect();
        }
    }

    @Override
    protected SoundEvent getFallSound(int i) {
        return i > 4 ? SoundEvents.ENTITY_PLAYER_BIG_FALL : SoundEvents.ENTITY_PLAYER_SMALL_FALL;
    }

    @Override
    public void onKill(LivingEntity livingEntity) {
        this.incrementStat(Stats.KILLED.get(livingEntity.getType()));
    }

    @Override
    public void onCobwebCollision(BlockState blockState, Vec3d vec3d) {
        if (!this.abilities.flying) {
            super.onCobwebCollision(blockState, vec3d);
        }
    }

    public void increaseXp(int i) {
        this.addToScore(i);
        this.xpProgress = this.xpProgress + (float)i / this.getNextLevelExperience();
        this.xp = MathHelper.clamp(this.xp + i, 0, Integer.MAX_VALUE);

        while (this.xpProgress < 0.0F) {
            float f = this.xpProgress * this.getNextLevelExperience();
            if (this.xpLevel > 0) {
                this.addXp(-1);
                this.xpProgress = 1.0F + f / this.getNextLevelExperience();
            } else {
                this.addXp(-1);
                this.xpProgress = 0.0F;
            }
        }

        while (this.xpProgress >= 1.0F) {
            this.xpProgress = (this.xpProgress - 1.0F) * this.getNextLevelExperience();
            this.addXp(1);
            this.xpProgress = this.xpProgress / this.getNextLevelExperience();
        }
    }

    public int getEnchantingSeed() {
        return this.enchantmentTableSeed;
    }

    public void applyEnchantmentCosts(ItemStack itemStack, int i) {
        this.xpLevel -= i;
        if (this.xpLevel < 0) {
            this.xpLevel = 0;
            this.xpProgress = 0.0F;
            this.xp = 0;
        }

        this.enchantmentTableSeed = this.random.nextInt();
    }

    public void addXp(int i) {
        this.xpLevel += i;
        if (this.xpLevel < 0) {
            this.xpLevel = 0;
            this.xpProgress = 0.0F;
            this.xp = 0;
        }

        if (i > 0 && this.xpLevel % 5 == 0 && this.lastXpSoundTime < this.ticks - 100.0F) {
            float f = this.xpLevel > 30 ? 1.0F : this.xpLevel / 30.0F;
            this.world.playSound(null, this.x, this.y, this.z, SoundEvents.ENTITY_PLAYER_LEVELUP, this.getSoundCategory(), f * 0.75F, 1.0F);
            this.lastXpSoundTime = this.ticks;
        }
    }

    public int getNextLevelExperience() {
        if (this.xpLevel >= 30) {
            return 112 + (this.xpLevel - 30) * 9;
        } else {
            return this.xpLevel >= 15 ? 37 + (this.xpLevel - 15) * 5 : 7 + this.xpLevel * 2;
        }
    }

    public void addFatigue(float f) {
        if (!this.abilities.invulnerable) {
            if (!this.world.isClient) {
                this.hungerManager.addExhaustion(f);
            }
        }
    }

    public HungerManager getHungerManager() {
        return this.hungerManager;
    }

    public boolean canEat(boolean bl) {
        return !this.abilities.invulnerable && (bl || this.hungerManager.needsFood());
    }

    public boolean needsHealing() {
        return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
    }

    public boolean canModifyWorld() {
        return this.abilities.canModifyWorld;
    }

    public boolean canUseItemOn(BlockPos blockPos, Direction direction, ItemStack itemStack) {
        if (this.abilities.canModifyWorld) {
            return true;
        }

        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        BlockPointer blockPointer = new BlockPointer(this.world, blockPos2, false);
        return itemStack.hasPlaceOnBlockOverride(this.world.getTagManager(), blockPointer);
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        if (!this.world.getGameRules().getBoolean("keepInventory") && !this.isSpectator()) {
            int i = this.xpLevel * 7;
            return i > 100 ? 100 : i;
        } else {
            return 0;
        }
    }

    @Override
    protected boolean shouldDropXp() {
        return true;
    }

    @Override
    protected boolean makesSteps() {
        return !this.abilities.flying;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldShowNameTag() {
        return true;
    }

    public void syncAbilities() {
    }

    public void setGameMode(GameMode gameMode) {
    }

    @Override
    public Text getName() {
        return new LiteralText(this.profile.getName());
    }

    public EnderChestInventory getEnderChestInventory() {
        return this.enderchest;
    }

    @Override
    public ItemStack getEquipment(EquipmentSlot equipmentSlot) {
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            return this.inventory.getSelectedItem();
        } else if (equipmentSlot == EquipmentSlot.OFF_HAND) {
            return this.inventory.offhand.get(0);
        } else {
            return equipmentSlot.getType() == EquipmentSlot.Type.ARMOR ? this.inventory.armor.get(equipmentSlot.getId()) : ItemStack.EMPTY;
        }
    }

    @Override
    public void setEquipment(EquipmentSlot equipmentSlot, ItemStack itemStack) {
        if (equipmentSlot == EquipmentSlot.MAIN_HAND) {
            this.playEquipSound(itemStack);
            this.inventory.items.set(this.inventory.selectedSlot, itemStack);
        } else if (equipmentSlot == EquipmentSlot.OFF_HAND) {
            this.playEquipSound(itemStack);
            this.inventory.offhand.set(0, itemStack);
        } else if (equipmentSlot.getType() == EquipmentSlot.Type.ARMOR) {
            this.playEquipSound(itemStack);
            this.inventory.armor.set(equipmentSlot.getId(), itemStack);
        }
    }

    public boolean addItem(ItemStack itemStack) {
        this.playEquipSound(itemStack);
        return this.inventory.addItem(itemStack);
    }

    @Override
    public Iterable<ItemStack> getItemsInHands() {
        return Lists.newArrayList(this.getItemInMainHand(), this.getItemInOffHand());
    }

    @Override
    public Iterable<ItemStack> getArmor() {
        return this.inventory.armor;
    }

    public boolean placeOnShoulder(NbtCompound nbtCompound) {
        if (this.isRiding() || !this.onGround || this.isInWater()) {
            return false;
        } else if (this.getLeftShoulderData().isEmpty()) {
            this.setLeftShoulderData(nbtCompound);
            return true;
        } else if (this.getRightShoulderData().isEmpty()) {
            this.setRightShoulderData(nbtCompound);
            return true;
        } else {
            return false;
        }
    }

    protected void dropShoulderEntities() {
        this.dropShoulderEntity(this.getLeftShoulderData());
        this.setLeftShoulderData(new NbtCompound());
        this.dropShoulderEntity(this.getRightShoulderData());
        this.setRightShoulderData(new NbtCompound());
    }

    private void dropShoulderEntity(@Nullable NbtCompound nbtCompound) {
        if (!this.world.isClient && !nbtCompound.isEmpty()) {
            EntityType.create(nbtCompound, this.world).ifPresent(entity -> {
                if (entity instanceof TameableEntity) {
                    ((TameableEntity)entity).setOwnerUuid(this.uuid);
                }

                entity.setPosition(this.x, this.y + 0.7F, this.z);
                this.world.addEntity(entity);
            });
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isInvisibleTo(PlayerEntity playerEntity) {
        if (!this.isInvisible()) {
            return false;
        }

        if (playerEntity.isSpectator()) {
            return false;
        }

        AbstractTeam abstractTeam = this.getTeam();
        return abstractTeam == null || playerEntity == null || playerEntity.getTeam() != abstractTeam || !abstractTeam.showFriendlyInvisibles();
    }

    public abstract boolean isSpectator();

    @Override
    public boolean isSwimming() {
        return !this.abilities.flying && !this.isSpectator() && super.isSwimming();
    }

    public abstract boolean isCreative();

    @Override
    public boolean hasLiquidCollision() {
        return !this.abilities.flying;
    }

    public Scoreboard getScoreboard() {
        return this.world.getScoreboard();
    }

    @Override
    public Text getDisplayName() {
        Text text = Team.getMemberDisplayName(this.getTeam(), this.getName());
        return this.m_02314333(text);
    }

    public Text getDisplayNameWithUuid() {
        return new LiteralText("").append(this.getName()).append(" (").append(this.profile.getId().toString()).append(")");
    }

    private Text m_02314333(Text text) {
        String string = this.getGameProfile().getName();
        return text.withStyle(
            style -> style.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/tell " + string + " "))
                .setHoverEvent(this.getHoverEvent())
                .setInsertion(string)
        );
    }

    @Override
    public String getScoreboardName() {
        return this.getGameProfile().getName();
    }

    @Override
    public float getEyeHeight() {
        float f = 1.62F;
        if (this.isSleeping()) {
            f = 0.2F;
        } else if (this.isSwimming() || this.isFallFlying() || this.m_94915055() == 0.6F) {
            f = 0.4F;
        } else if (this.isSneaking() || this.m_94915055() == 1.65F) {
            f -= 0.08F;
        }

        return f;
    }

    @Override
    public void setAbsorption(float f) {
        if (f < 0.0F) {
            f = 0.0F;
        }

        this.getSyncedData().set(ABSORPTION_AMOUNT, f);
    }

    @Override
    public float getAbsorption() {
        return this.getSyncedData().get(ABSORPTION_AMOUNT);
    }

    public static UUID getUuid(GameProfile gameProfile) {
        UUID uUID = gameProfile.getId();
        if (uUID == null) {
            uUID = getUuidForOffline(gameProfile.getName());
        }

        return uUID;
    }

    public static UUID getUuidForOffline(String string) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + string).getBytes(StandardCharsets.UTF_8));
    }

    @Environment(EnvType.CLIENT)
    public boolean isModelPartVisible(PlayerModelPart playerModelPart) {
        return (this.getSyncedData().get(MODEL_PARTS) & playerModelPart.getFlag()) == playerModelPart.getFlag();
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i >= 0 && i < this.inventory.items.size()) {
            this.inventory.setItem(i, itemStack);
            return true;
        }

        EquipmentSlot equipmentSlot;
        if (i == 100 + EquipmentSlot.HEAD.getId()) {
            equipmentSlot = EquipmentSlot.HEAD;
        } else if (i == 100 + EquipmentSlot.CHEST.getId()) {
            equipmentSlot = EquipmentSlot.CHEST;
        } else if (i == 100 + EquipmentSlot.LEGS.getId()) {
            equipmentSlot = EquipmentSlot.LEGS;
        } else if (i == 100 + EquipmentSlot.FEET.getId()) {
            equipmentSlot = EquipmentSlot.FEET;
        } else {
            equipmentSlot = null;
        }

        if (i == 98) {
            this.setEquipment(EquipmentSlot.MAIN_HAND, itemStack);
            return true;
        }

        if (i == 99) {
            this.setEquipment(EquipmentSlot.OFF_HAND, itemStack);
            return true;
        }

        if (equipmentSlot == null) {
            int j = i - 200;
            if (j >= 0 && j < this.enderchest.getSize()) {
                this.enderchest.setItem(j, itemStack);
                return true;
            } else {
                return false;
            }
        } else {
            if (!itemStack.isEmpty()) {
                if (!(itemStack.getItem() instanceof ArmorItem) && !(itemStack.getItem() instanceof ElytraItem)) {
                    if (equipmentSlot != EquipmentSlot.HEAD) {
                        return false;
                    }
                } else if (MobEntity.getEquipmentSlot(itemStack) != equipmentSlot) {
                    return false;
                }
            }

            this.inventory.setItem(equipmentSlot.getId() + this.inventory.items.size(), itemStack);
            return true;
        }
    }

    @Override
    public Arm getMainArm() {
        return this.syncedData.get(MAIN_ARM) == 0 ? Arm.LEFT : Arm.RIGHT;
    }

    @Environment(EnvType.CLIENT)
    public boolean hasReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    @Environment(EnvType.CLIENT)
    public void setReducedDebugInfo(boolean bl) {
        this.reducedDebugInfo = bl;
    }

    public void setMainArm(Arm arm) {
        this.syncedData.set(MAIN_ARM, (byte)(arm == Arm.LEFT ? 0 : 1));
    }

    public NbtCompound getLeftShoulderData() {
        return this.syncedData.get(LEFT_SHOULDER_DATA);
    }

    protected void setLeftShoulderData(NbtCompound nbtCompound) {
        this.syncedData.set(LEFT_SHOULDER_DATA, nbtCompound);
    }

    public NbtCompound getRightShoulderData() {
        return this.syncedData.get(RIGHT_SHOULDER_DATA);
    }

    protected void setRightShoulderData(NbtCompound nbtCompound) {
        this.syncedData.set(RIGHT_SHOULDER_DATA, nbtCompound);
    }

    public float getAttackSpeed() {
        return (float)(1.0 / this.getAttribute(EntityAttributes.ATTACK_SPEED).get() * 20.0);
    }

    public float setAttackSpeed(float f) {
        return MathHelper.clamp((this.lastAttackedTicks + f) / this.getAttackSpeed(), 0.0F, 1.0F);
    }

    public void resetLastAttackedTicks() {
        this.lastAttackedTicks = 0;
    }

    public ItemCooldownManager getItemCooldownManager() {
        return this.itemCooldownManager;
    }

    @Override
    public void push(Entity entity) {
        if (!this.isSleeping()) {
            super.push(entity);
        }
    }

    public float getLuck() {
        return (float)this.getAttribute(EntityAttributes.LUCK).get();
    }

    public boolean canUseMasterBlocks() {
        return this.abilities.creativeMode && this.getPermissions() >= 2;
    }

    @Override
    protected void onStatusEffectApplied(StatusEffectInstance statusEffectInstance) {
        super.onStatusEffectApplied(statusEffectInstance);
        if (!this.world.isClient && this.world.m_53677758() != null && statusEffectInstance.getEffect() == StatusEffects.BAD_OMEN) {
            this.world.m_53677758().m_35888662(this);
        }
    }

    @Override
    protected void onStatusEffectRemoved(StatusEffectInstance statusEffectInstance) {
        super.onStatusEffectRemoved(statusEffectInstance);
        if (!this.world.isClient && this.world.m_53677758() != null && statusEffectInstance.getEffect() == StatusEffects.BAD_OMEN) {
            this.world.m_53677758().m_95935621(this);
        }
    }

    public enum ChatVisibility {
        FULL(0, "options.chat.visibility.full"),
        SYSTEM(1, "options.chat.visibility.system"),
        HIDDEN(2, "options.chat.visibility.hidden");

        private static final PlayerEntity.ChatVisibility[] ALL = Arrays.stream(values())
            .sorted(Comparator.comparingInt(PlayerEntity.ChatVisibility::getIndex))
            .toArray(PlayerEntity.ChatVisibility[]::new);
        private final int index;
        private final String id;

        ChatVisibility(int i, String string) {
            this.index = i;
            this.id = string;
        }

        public int getIndex() {
            return this.index;
        }

        @Environment(EnvType.CLIENT)
        public static PlayerEntity.ChatVisibility byIndex(int i) {
            return ALL[i % ALL.length];
        }

        @Environment(EnvType.CLIENT)
        public String getId() {
            return this.id;
        }
    }

    static class IsAngryAtPlayerPredicate implements Predicate<MonsterEntity> {
        private final PlayerEntity target;

        private IsAngryAtPlayerPredicate(PlayerEntity playerEntity) {
            this.target = playerEntity;
        }

        public boolean test(@Nullable MonsterEntity monsterEntity) {
            return monsterEntity.isAngryAt(this.target);
        }
    }

    public enum SleepAllowedStatus {
        OK,
        NOT_POSSIBLE_HERE,
        NOT_POSSIBLE_NOW,
        TOO_FAR_AWAY,
        OTHER_PROBLEM,
        NOT_SAFE;
    }
}

