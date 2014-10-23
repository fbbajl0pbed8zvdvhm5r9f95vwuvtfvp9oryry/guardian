package net.minecraft.entity.player;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.FacingBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.particle.ParticleType;
import net.minecraft.client.render.entity.PlayerModelPart;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityGroup;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MultipartEntityProvider;
import net.minecraft.entity.class_868;
import net.minecraft.entity.attribute.EntityAttributeInstance;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.boss.dragon.EnderDragonPart;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.data.Trader;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.ScreenHandlerLock;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.server.MinecraftServer;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.UseAction;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;

public abstract class PlayerEntity extends LivingEntity {
    public PlayerInventory inventory = new PlayerInventory(this);
    private EnderChestInventory enderChest = new EnderChestInventory();
    public ScreenHandler playerScreenHandler;
    public ScreenHandler openScreenHandler;
    protected HungerManager hungerManager = new HungerManager();
    protected int abilityResyncCountdown;
    public float prevStrideDistance;
    public float strideDistance;
    public int experiencePickUpDelay;
    public double capeX;
    public double capeY;
    public double capeZ;
    public double prevCapeX;
    public double prevCapeY;
    public double prevCapeZ;
    protected boolean inBed;
    public BlockPos pos;
    private int sleepTimer;
    public float field_3993;
    @Environment(EnvType.CLIENT)
    public float field_4009;
    public float field_3994;
    private BlockPos spawnPos;
    private boolean spawnForced;
    private BlockPos field_4011;
    public PlayerAbilities abilities = new PlayerAbilities();
    public int experienceLevel;
    public int totalExperience;
    public float experienceProgress;
    private int enchantmentTableSeed;
    private ItemStack useItem;
    private int itemUseTicks;
    protected float field_4005 = 0.1F;
    protected float field_4006 = 0.02F;
    private int lastPlayedLevelUpSoundTime;
    private final GameProfile gameProfile;
    private boolean reducedDebugInfo = false;
    public FishingBobberEntity fishHook;

    public PlayerEntity(World var1, GameProfile var2) {
        super(var1);
        this.playerUuid = getUuidFromProfile(var2);
        this.gameProfile = var2;
        this.playerScreenHandler = new PlayerScreenHandler(this.inventory, !var1.isClient, this);
        this.openScreenHandler = this.playerScreenHandler;
        BlockPos var3 = var1.getSpawnPos();
        this.refreshPositionAndAngles(var3.getX() + 0.5, var3.getY() + 1, var3.getZ() + 0.5, 0.0F, 0.0F);
        this.field_6776 = 180.0F;
        this.fireResistance = 20;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.getAttributeContainer().register(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
        this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).setBaseValue(0.1F);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
        this.dataTracker.track(17, 0.0F);
        this.dataTracker.track(18, 0);
        this.dataTracker.track(10, (byte)0);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getUsedItem() {
        return this.useItem;
    }

    @Environment(EnvType.CLIENT)
    public int getItemUseTicks() {
        return this.itemUseTicks;
    }

    public boolean isUsingItem() {
        return this.useItem != null;
    }

    public void stopUsingItem() {
        if (this.useItem != null) {
            this.useItem.onUseStopped(this.world, this, this.itemUseTicks);
        }

        this.resetUseItem();
    }

    @Environment(EnvType.CLIENT)
    public int getRemainingUseTime() {
        return this.isUsingItem() ? this.useItem.getMaxUseTime() - this.itemUseTicks : 0;
    }

    public void resetUseItem() {
        this.useItem = null;
        this.itemUseTicks = 0;
        if (!this.world.isClient) {
            this.setSwimming(false);
        }
    }

    public boolean method_2611() {
        return this.isUsingItem() && this.useItem.getItem().getUseAction(this.useItem) == UseAction.BLOCK;
    }

    @Override
    public void tick() {
        this.noClip = this.isSpectator();
        if (this.isSpectator()) {
            this.onGround = false;
        }

        if (this.useItem != null) {
            ItemStack var1 = this.inventory.getMainHandStack();
            if (var1 == this.useItem) {
                if (this.itemUseTicks <= 25 && this.itemUseTicks % 4 == 0) {
                    this.drink(var1, 5);
                }

                if (--this.itemUseTicks == 0 && !this.world.isClient) {
                    this.useItem();
                }
            } else {
                this.resetUseItem();
            }
        }

        if (this.experiencePickUpDelay > 0) {
            this.experiencePickUpDelay--;
        }

        if (this.isSleeping()) {
            this.sleepTimer++;
            if (this.sleepTimer > 100) {
                this.sleepTimer = 100;
            }

            if (!this.world.isClient) {
                if (!this.method_3213()) {
                    this.awaken(true, true, false);
                } else if (this.world.isDay()) {
                    this.awaken(false, true, true);
                }
            }
        } else if (this.sleepTimer > 0) {
            this.sleepTimer++;
            if (this.sleepTimer >= 110) {
                this.sleepTimer = 0;
            }
        }

        super.tick();
        if (!this.world.isClient && this.openScreenHandler != null && !this.openScreenHandler.canUse(this)) {
            this.closeHandledScreen();
            this.openScreenHandler = this.playerScreenHandler;
        }

        if (this.isOnFire() && this.abilities.invulnerable) {
            this.extinguish();
        }

        this.capeX = this.prevCapeX;
        this.capeY = this.prevCapeY;
        this.capeZ = this.prevCapeZ;
        double var14 = this.x - this.prevCapeX;
        double var3 = this.y - this.prevCapeY;
        double var5 = this.z - this.prevCapeZ;
        double var7 = 10.0;
        if (var14 > var7) {
            this.capeX = this.prevCapeX = this.x;
        }

        if (var5 > var7) {
            this.capeZ = this.prevCapeZ = this.z;
        }

        if (var3 > var7) {
            this.capeY = this.prevCapeY = this.y;
        }

        if (var14 < -var7) {
            this.capeX = this.prevCapeX = this.x;
        }

        if (var5 < -var7) {
            this.capeZ = this.prevCapeZ = this.z;
        }

        if (var3 < -var7) {
            this.capeY = this.prevCapeY = this.y;
        }

        this.prevCapeX += var14 * 0.25;
        this.prevCapeZ += var5 * 0.25;
        this.prevCapeY += var3 * 0.25;
        if (this.vehicle == null) {
            this.field_4011 = null;
        }

        if (!this.world.isClient) {
            this.hungerManager.update(this);
            this.incrementStat(Stats.MINUTES_PLAYED);
            if (this.isAlive()) {
                this.incrementStat(Stats.TIME_SINCE_DEATH);
            }
        }

        int var9 = 29999999;
        double var10 = MathHelper.clamp(this.x, -2.9999999E7, 2.9999999E7);
        double var12 = MathHelper.clamp(this.z, -2.9999999E7, 2.9999999E7);
        if (var10 != this.x || var12 != this.z) {
            this.updatePosition(var10, this.y, var12);
        }
    }

    @Override
    public int getMaxNetherPortalTime() {
        return this.abilities.invulnerable ? 0 : 80;
    }

    @Override
    protected String getSwimSound() {
        return "game.player.swim";
    }

    @Override
    protected String getSplashSound() {
        return "game.player.swim.splash";
    }

    @Override
    public int getDefaultNetherPortalCooldown() {
        return 10;
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this, var1, var2, var3);
    }

    protected void drink(ItemStack var1, int var2) {
        if (var1.getUseAction() == UseAction.DRINK) {
            this.playSound("random.drink", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (var1.getUseAction() == UseAction.EAT) {
            for (int var3 = 0; var3 < var2; var3++) {
                Vec3d var4 = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                var4 = var4.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                var4 = var4.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                double var5 = -this.random.nextFloat() * 0.6 - 0.3;
                Vec3d var7 = new Vec3d((this.random.nextFloat() - 0.5) * 0.3, var5, 0.6);
                var7 = var7.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                var7 = var7.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                var7 = var7.add(this.x, this.y + this.getEyeHeight(), this.z);
                if (var1.isUnbreakable()) {
                    this.world
                        .addParticle(
                            ParticleType.ITEM_CRACK, var7.x, var7.y, var7.z, var4.x, var4.y + 0.05, var4.z, Item.getRawId(var1.getItem()), var1.getData()
                        );
                } else {
                    this.world.addParticle(ParticleType.ITEM_CRACK, var7.x, var7.y, var7.z, var4.x, var4.y + 0.05, var4.z, Item.getRawId(var1.getItem()));
                }
            }

            this.playSound("random.eat", 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    protected void useItem() {
        if (this.useItem != null) {
            this.drink(this.useItem, 16);
            int var1 = this.useItem.count;
            ItemStack var2 = this.useItem.onFinishUse(this.world, this);
            if (var2 != this.useItem || var2 != null && var2.count != var1) {
                this.inventory.main[this.inventory.selectedSlot] = var2;
                if (var2.count == 0) {
                    this.inventory.main[this.inventory.selectedSlot] = null;
                }
            }

            this.resetUseItem();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void handleStatus(byte var1) {
        if (var1 == 9) {
            this.useItem();
        } else if (var1 == 23) {
            this.reducedDebugInfo = false;
        } else if (var1 == 22) {
            this.reducedDebugInfo = true;
        } else {
            super.handleStatus(var1);
        }
    }

    @Override
    protected boolean method_2610() {
        return this.getHealth() <= 0.0F || this.isSleeping();
    }

    protected void closeHandledScreen() {
        this.openScreenHandler = this.playerScreenHandler;
    }

    @Override
    public void tickRiding() {
        if (!this.world.isClient && this.isSneaking()) {
            this.startRiding(null);
            this.setSneaking(false);
        } else {
            double var1 = this.x;
            double var3 = this.y;
            double var5 = this.z;
            float var7 = this.yaw;
            float var8 = this.pitch;
            super.tickRiding();
            this.prevStrideDistance = this.strideDistance;
            this.strideDistance = 0.0F;
            this.method_3212(this.x - var1, this.y - var3, this.z - var5);
            if (this.vehicle instanceof PigEntity) {
                this.pitch = var8;
                this.yaw = var7;
                this.bodyYaw = ((PigEntity)this.vehicle).bodyYaw;
            }
        }
    }

    @Override
    protected void tickNewAi() {
        super.tickNewAi();
        this.tickHandSwing();
        this.headYaw = this.yaw;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void afterSpawn() {
        this.setBounds(0.6F, 1.8F);
        super.afterSpawn();
        this.setHealth(this.getMaxHealth());
        this.deathTime = 0;
    }

    @Override
    public void tickMovement() {
        if (this.abilityResyncCountdown > 0) {
            this.abilityResyncCountdown--;
        }

        if (this.world.getGlobalDifficulty() == Difficulty.PEACEFUL && this.world.getGameRules().getBoolean("naturalRegeneration")) {
            if (this.getHealth() < this.getMaxHealth() && this.ticksAlive % 20 == 0) {
                this.heal(1.0F);
            }

            if (this.hungerManager.isNotFull() && this.ticksAlive % 10 == 0) {
                this.hungerManager.setFoodLevel(this.hungerManager.getFoodLevel() + 1);
            }
        }

        this.inventory.updateItems();
        this.prevStrideDistance = this.strideDistance;
        super.tickMovement();
        EntityAttributeInstance var1 = this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED);
        if (!this.world.isClient) {
            var1.setBaseValue(this.abilities.getWalkSpeed());
        }

        this.flyingSpeed = this.field_4006;
        if (this.isSprinting()) {
            this.flyingSpeed = (float)(this.flyingSpeed + this.field_4006 * 0.3);
        }

        this.setMovementSpeed((float)var1.getValue());
        float var2 = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float var3 = (float)(Math.atan(-this.velocityY * 0.2F) * 15.0);
        if (var2 > 0.1F) {
            var2 = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F) {
            var2 = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            var3 = 0.0F;
        }

        this.strideDistance = this.strideDistance + (var2 - this.strideDistance) * 0.4F;
        this.field_6753 = this.field_6753 + (var3 - this.field_6753) * 0.8F;
        if (this.getHealth() > 0.0F && !this.isSpectator()) {
            Box var4 = null;
            if (this.vehicle != null && !this.vehicle.removed) {
                var4 = this.getBoundingBox().union(this.vehicle.getBoundingBox()).expand(1.0, 0.0, 1.0);
            } else {
                var4 = this.getBoundingBox().expand(1.0, 0.5, 1.0);
            }

            List var5 = this.world.getEntitiesIn(this, var4);

            for (int var6 = 0; var6 < var5.size(); var6++) {
                Entity var7 = (Entity)var5.get(var6);
                if (!var7.removed) {
                    this.collideWithEntity(var7);
                }
            }
        }
    }

    private void collideWithEntity(Entity var1) {
        var1.onPlayerCollision(this);
    }

    public int getScore() {
        return this.dataTracker.getInt(18);
    }

    public void setScore(int var1) {
        this.dataTracker.setProperty(18, var1);
    }

    public void addScore(int var1) {
        int var2 = this.getScore();
        this.dataTracker.setProperty(18, var2 + var1);
    }

    @Override
    public void onKilled(DamageSource var1) {
        super.onKilled(var1);
        this.setBounds(0.2F, 0.2F);
        this.updatePosition(this.x, this.y, this.z);
        this.velocityY = 0.1F;
        if (this.getTranslationKey().equals("Notch")) {
            this.dropStack(new ItemStack(Items.APPLE, 1), true, false);
        }

        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        if (var1 != null) {
            this.velocityX = -MathHelper.cos((this.knockbackVelocity + this.yaw) * (float) Math.PI / 180.0F) * 0.1F;
            this.velocityZ = -MathHelper.sin((this.knockbackVelocity + this.yaw) * (float) Math.PI / 180.0F) * 0.1F;
        } else {
            this.velocityX = this.velocityZ = 0.0;
        }

        this.incrementStat(Stats.DEATHS);
        this.method_11238(Stats.TIME_SINCE_DEATH);
    }

    @Override
    protected String getHurtSound() {
        return "game.player.hurt";
    }

    @Override
    protected String getDeathSound() {
        return "game.player.die";
    }

    @Override
    public void updateKilledAdvancementCriterion(Entity var1, int var2) {
        this.addScore(var2);
        Collection var3 = this.getScoreboard().getObjective(ScoreboardCriterion.TOTAL_KILLED);
        if (var1 instanceof PlayerEntity) {
            this.incrementStat(Stats.PLAYERS_KILLED);
            var3.addAll(this.getScoreboard().getObjective(ScoreboardCriterion.PLAYERS_KILLED));
            var3.addAll(this.method_11247(var1));
        } else {
            this.incrementStat(Stats.MOB_KILLS);
        }

        for (ScoreboardObjective var5 : var3) {
            ScoreboardPlayerScore var6 = this.getScoreboard().getPlayerScore(this.getTranslationKey(), var5);
            var6.incrementScore();
        }
    }

    private Collection method_11247(Entity var1) {
        Team var2 = this.getScoreboard().getPlayerTeam(this.getTranslationKey());
        if (var2 != null) {
            int var3 = var2.getFormatting().getColorIndex();
            if (var3 >= 0 && var3 < ScoreboardCriterion.KILLED_BY_TEAM.length) {
                for (ScoreboardObjective var5 : this.getScoreboard().getObjective(ScoreboardCriterion.KILLED_BY_TEAM[var3])) {
                    ScoreboardPlayerScore var6 = this.getScoreboard().getPlayerScore(var1.getTranslationKey(), var5);
                    var6.incrementScore();
                }
            }
        }

        Team var7 = this.getScoreboard().getPlayerTeam(var1.getTranslationKey());
        if (var7 != null) {
            int var8 = var7.getFormatting().getColorIndex();
            if (var8 >= 0 && var8 < ScoreboardCriterion.TEAM_KILLS.length) {
                return this.getScoreboard().getObjective(ScoreboardCriterion.TEAM_KILLS[var8]);
            }
        }

        return Lists.newArrayList();
    }

    public ItemEntity dropSelectedItem(boolean var1) {
        return this.dropStack(
            this.inventory
                .takeInvStack(this.inventory.selectedSlot, var1 && this.inventory.getMainHandStack() != null ? this.inventory.getMainHandStack().count : 1),
            false,
            true
        );
    }

    public ItemEntity dropItem(ItemStack var1, boolean var2) {
        return this.dropStack(var1, false, false);
    }

    public ItemEntity dropStack(ItemStack var1, boolean var2, boolean var3) {
        if (var1 == null) {
            return null;
        }

        if (var1.count == 0) {
            return null;
        }

        double var4 = this.y - 0.3F + this.getEyeHeight();
        ItemEntity var6 = new ItemEntity(this.world, this.x, var4, this.z, var1);
        var6.setPickupDelay(40);
        if (var3) {
            var6.setThrower(this.getTranslationKey());
        }

        if (var2) {
            float var7 = this.random.nextFloat() * 0.5F;
            float var8 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            var6.velocityX = -MathHelper.sin(var8) * var7;
            var6.velocityZ = MathHelper.cos(var8) * var7;
            var6.velocityY = 0.2F;
        } else {
            float var9 = 0.3F;
            var6.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var9;
            var6.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var9;
            var6.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * var9 + 0.1F;
            float var11 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            var9 = 0.02F * this.random.nextFloat();
            var6.velocityX = var6.velocityX + Math.cos(var11) * var9;
            var6.velocityY = var6.velocityY + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
            var6.velocityZ = var6.velocityZ + Math.sin(var11) * var9;
        }

        this.spawnItemEntity(var6);
        if (var3) {
            this.incrementStat(Stats.DROPS);
        }

        return var6;
    }

    protected void spawnItemEntity(ItemEntity var1) {
        this.world.spawnEntity(var1);
    }

    public float getMiningSpeed(Block var1) {
        float var2 = this.inventory.getMiningSpeed(var1);
        if (var2 > 1.0F) {
            int var3 = EnchantmentHelper.getEfficiency(this);
            ItemStack var4 = this.inventory.getMainHandStack();
            if (var3 > 0 && var4 != null) {
                var2 += var3 * var3 + 1;
            }
        }

        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            var2 *= 1.0F + (this.getEffectInstance(StatusEffect.HASTE).getAmplifier() + 1) * 0.2F;
        }

        if (this.hasStatusEffect(StatusEffect.MINING_FATIGUE)) {
            float var5 = 1.0F;
            switch (this.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier()) {
                case 0:
                    var5 = 0.3F;
                    break;
                case 1:
                    var5 = 0.09F;
                    break;
                case 2:
                    var5 = 0.0027F;
                    break;
                case 3:
                default:
                    var5 = 8.1E-4F;
            }

            var2 *= var5;
        }

        if (this.isSubmergedIn(Material.WATER) && !EnchantmentHelper.hasAquaAffinity(this)) {
            var2 /= 5.0F;
        }

        if (!this.onGround) {
            var2 /= 5.0F;
        }

        return var2;
    }

    public boolean isUsingEffectiveTool(Block var1) {
        return this.inventory.canToolBreak(var1);
    }

    @Override
    public void readCustomDataFromNbt(NbtCompound var1) {
        super.readCustomDataFromNbt(var1);
        this.playerUuid = getUuidFromProfile(this.gameProfile);
        NbtList var2 = var1.getList("Inventory", 10);
        this.inventory.deserialize(var2);
        this.inventory.selectedSlot = var1.getInt("SelectedItemSlot");
        this.inBed = var1.getBoolean("Sleeping");
        this.sleepTimer = var1.getShort("SleepTimer");
        this.experienceProgress = var1.getFloat("XpP");
        this.experienceLevel = var1.getInt("XpLevel");
        this.totalExperience = var1.getInt("XpTotal");
        this.enchantmentTableSeed = var1.getInt("XpSeed");
        if (this.enchantmentTableSeed == 0) {
            this.enchantmentTableSeed = this.random.nextInt();
        }

        this.setScore(var1.getInt("Score"));
        if (this.inBed) {
            this.pos = new BlockPos(this);
            this.awaken(true, true, false);
        }

        if (var1.contains("SpawnX", 99) && var1.contains("SpawnY", 99) && var1.contains("SpawnZ", 99)) {
            this.spawnPos = new BlockPos(var1.getInt("SpawnX"), var1.getInt("SpawnY"), var1.getInt("SpawnZ"));
            this.spawnForced = var1.getBoolean("SpawnForced");
        }

        this.hungerManager.deserialize(var1);
        this.abilities.deserialize(var1);
        if (var1.contains("EnderItems", 9)) {
            NbtList var3 = var1.getList("EnderItems", 10);
            this.enderChest.readNbtList(var3);
        }
    }

    @Override
    public void writeCustomDataToNbt(NbtCompound var1) {
        super.writeCustomDataToNbt(var1);
        var1.put("Inventory", this.inventory.serialize(new NbtList()));
        var1.putInt("SelectedItemSlot", this.inventory.selectedSlot);
        var1.putBoolean("Sleeping", this.inBed);
        var1.putShort("SleepTimer", (short)this.sleepTimer);
        var1.putFloat("XpP", this.experienceProgress);
        var1.putInt("XpLevel", this.experienceLevel);
        var1.putInt("XpTotal", this.totalExperience);
        var1.putInt("XpSeed", this.enchantmentTableSeed);
        var1.putInt("Score", this.getScore());
        if (this.spawnPos != null) {
            var1.putInt("SpawnX", this.spawnPos.getX());
            var1.putInt("SpawnY", this.spawnPos.getY());
            var1.putInt("SpawnZ", this.spawnPos.getZ());
            var1.putBoolean("SpawnForced", this.spawnForced);
        }

        this.hungerManager.serialize(var1);
        this.abilities.serialize(var1);
        var1.put("EnderItems", this.enderChest.toNbtList());
        ItemStack var2 = this.inventory.getMainHandStack();
        if (var2 != null && var2.getItem() != null) {
            var1.put("SelectedItem", var2.toNbt(new NbtCompound()));
        }
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.isInvulnerableTo(var1)) {
            return false;
        }

        if (this.abilities.invulnerable && !var1.isOutOfWorld()) {
            return false;
        }

        this.despawnCounter = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (this.isSleeping() && !this.world.isClient) {
            this.awaken(true, true, false);
        }

        if (var1.isScaledWithDifficulty()) {
            if (this.world.getGlobalDifficulty() == Difficulty.PEACEFUL) {
                var2 = 0.0F;
            }

            if (this.world.getGlobalDifficulty() == Difficulty.EASY) {
                var2 = var2 / 2.0F + 1.0F;
            }

            if (this.world.getGlobalDifficulty() == Difficulty.HARD) {
                var2 = var2 * 3.0F / 2.0F;
            }
        }

        if (var2 == 0.0F) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof AbstractArrowEntity && ((AbstractArrowEntity)var3).owner != null) {
            var3 = ((AbstractArrowEntity)var3).owner;
        }

        return super.damage(var1, var2);
    }

    public boolean shouldDamagePlayer(PlayerEntity var1) {
        AbstractTeam var2 = this.getScoreboardTeam();
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var2 == null) {
            return true;
        } else {
            return !var2.isEqual(var3) ? true : var2.isFriendlyFireAllowed();
        }
    }

    @Override
    protected void damageArmor(float var1) {
        this.inventory.damageArmor(var1);
    }

    @Override
    public int getArmorProtectionValue() {
        return this.inventory.getArmorProtectionValue();
    }

    public float method_4575() {
        int var1 = 0;

        for (ItemStack var5 : this.inventory.armor) {
            if (var5 != null) {
                var1++;
            }
        }

        return (float)var1 / this.inventory.armor.length;
    }

    @Override
    protected void applyDamage(DamageSource var1, float var2) {
        if (!this.isInvulnerableTo(var1)) {
            if (!var1.bypassesArmor() && this.method_2611() && var2 > 0.0F) {
                var2 = (1.0F + var2) * 0.5F;
            }

            var2 = this.applyArmorDamage(var1, var2);
            var2 = this.applyEnchantmentsToDamage(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (var3 - var2));
            if (var2 != 0.0F) {
                this.addExhaustion(var1.getExhaustion());
                float var4 = this.getHealth();
                this.setHealth(this.getHealth() - var2);
                this.getDamageTracker().onDamage(var1, var4, var2);
                if (var2 < 3.4028235E37F) {
                    this.incrementStat(Stats.DAMAGE_TAKEN, Math.round(var2 * 10.0F));
                }
            }
        }
    }

    public void openEditSignScreen(SignBlockEntity var1) {
    }

    public void openCommandBlockScreen(CommandBlockExecutor var1) {
    }

    public void openTradingScreen(Trader var1) {
    }

    public void openInventory(Inventory var1) {
    }

    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
    }

    public void openHandledScreen(NamedScreenHandlerFactory var1) {
    }

    public void openBookEditScreen(ItemStack var1) {
    }

    public boolean method_3215(Entity var1) {
        if (this.isSpectator()) {
            if (var1 instanceof Inventory) {
                this.openInventory((Inventory)var1);
            }

            return false;
        } else {
            ItemStack var2 = this.getMainHandStack();
            ItemStack var3 = var2 != null ? var2.copy() : null;
            if (!var1.openInventory(this)) {
                if (var2 != null && var1 instanceof LivingEntity) {
                    if (this.abilities.creativeMode) {
                        var2 = var3;
                    }

                    if (var2.canUseOnEntity(this, (LivingEntity)var1)) {
                        if (var2.count <= 0 && !this.abilities.creativeMode) {
                            this.removeSelectedSlotItem();
                        }

                        return true;
                    }
                }

                return false;
            } else {
                if (var2 != null && var2 == this.getMainHandStack()) {
                    if (var2.count <= 0 && !this.abilities.creativeMode) {
                        this.removeSelectedSlotItem();
                    } else if (var2.count < var3.count && this.abilities.creativeMode) {
                        var2.count = var3.count;
                    }
                }

                return true;
            }
        }
    }

    public ItemStack getMainHandStack() {
        return this.inventory.getMainHandStack();
    }

    public void removeSelectedSlotItem() {
        this.inventory.setInvStack(this.inventory.selectedSlot, null);
    }

    @Override
    public double getHeightOffset() {
        return -0.35;
    }

    public void attack(Entity var1) {
        if (var1.isAttackable()) {
            if (!var1.handleAttack(this)) {
                float var2 = (float)this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).getValue();
                int var3 = 0;
                float var4 = 0.0F;
                if (var1 instanceof LivingEntity) {
                    var4 = EnchantmentHelper.getAttackDamage(this.getStackInHand(), ((LivingEntity)var1).getGroup());
                } else {
                    var4 = EnchantmentHelper.getAttackDamage(this.getStackInHand(), EntityGroup.DEFAULT);
                }

                var3 += EnchantmentHelper.getKnockback(this);
                if (this.isSprinting()) {
                    var3++;
                }

                if (var2 > 0.0F || var4 > 0.0F) {
                    boolean var5 = this.fallDistance > 0.0F
                        && !this.onGround
                        && !this.isClimbing()
                        && !this.isTouchingWater()
                        && !this.hasStatusEffect(StatusEffect.BLINDNESS)
                        && this.vehicle == null
                        && var1 instanceof LivingEntity;
                    if (var5 && var2 > 0.0F) {
                        var2 *= 1.5F;
                    }

                    var2 += var4;
                    boolean var6 = false;
                    int var7 = EnchantmentHelper.getFireAspect(this);
                    if (var1 instanceof LivingEntity && var7 > 0 && !var1.isOnFire()) {
                        var6 = true;
                        var1.setOnFireFor(1);
                    }

                    double var8 = var1.velocityX;
                    double var10 = var1.velocityY;
                    double var12 = var1.velocityZ;
                    boolean var14 = var1.damage(DamageSource.player(this), var2);
                    if (var14) {
                        if (var3 > 0) {
                            var1.addVelocity(
                                -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F,
                                0.1,
                                MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * var3 * 0.5F
                            );
                            this.velocityX *= 0.6;
                            this.velocityZ *= 0.6;
                            this.setSprinting(false);
                        }

                        if (var1 instanceof ServerPlayerEntity && var1.velocityModified) {
                            ((ServerPlayerEntity)var1).networkHandler.sendPacket(new EntityVelocityUpdateS2CPacket(var1));
                            var1.velocityModified = false;
                            var1.velocityX = var8;
                            var1.velocityY = var10;
                            var1.velocityZ = var12;
                        }

                        if (var5) {
                            this.addCritParticles(var1);
                        }

                        if (var4 > 0.0F) {
                            this.addEnchantedHitParticles(var1);
                        }

                        if (var2 >= 18.0F) {
                            this.incrementStat(AchievementsAndCriterions.OVERKILL);
                        }

                        this.method_6150(var1);
                        if (var1 instanceof LivingEntity) {
                            EnchantmentHelper.onUserDamaged((LivingEntity)var1, this);
                        }

                        EnchantmentHelper.onTargetDamaged(this, var1);
                        ItemStack var15 = this.getMainHandStack();
                        Entity var16 = var1;
                        if (var1 instanceof EnderDragonPart) {
                            MultipartEntityProvider var17 = ((EnderDragonPart)var1).owner;
                            if (var17 instanceof LivingEntity) {
                                var16 = (LivingEntity)var17;
                            }
                        }

                        if (var15 != null && var16 instanceof LivingEntity) {
                            var15.onEntityHit((LivingEntity)var16, this);
                            if (var15.count <= 0) {
                                this.removeSelectedSlotItem();
                            }
                        }

                        if (var1 instanceof LivingEntity) {
                            this.incrementStat(Stats.DAMAGE_DEALT, Math.round(var2 * 10.0F));
                            if (var7 > 0) {
                                var1.setOnFireFor(var7 * 4);
                            }
                        }

                        this.addExhaustion(0.3F);
                    } else if (var6) {
                        var1.extinguish();
                    }
                }
            }
        }
    }

    public void addCritParticles(Entity var1) {
    }

    public void addEnchantedHitParticles(Entity var1) {
    }

    @Environment(EnvType.CLIENT)
    public void requestRespawn() {
    }

    @Override
    public void remove() {
        super.remove();
        this.playerScreenHandler.close(this);
        if (this.openScreenHandler != null) {
            this.openScreenHandler.close(this);
        }
    }

    @Override
    public boolean isInsideWall() {
        return !this.inBed && super.isInsideWall();
    }

    @Environment(EnvType.CLIENT)
    public boolean isMainPlayer() {
        return false;
    }

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }

    public CanSleepEnum method_11235(BlockPos var1) {
        if (!this.world.isClient) {
            if (this.isSleeping() || !this.isAlive()) {
                return CanSleepEnum.OTHER_PROBLEM;
            }

            if (!this.world.dimension.canPlayersSleep()) {
                return CanSleepEnum.NOT_POSSIBLE_HERE;
            }

            if (this.world.isDay()) {
                return CanSleepEnum.NOT_POSSIBLE_NOW;
            }

            if (Math.abs(this.x - var1.getX()) > 3.0 || Math.abs(this.y - var1.getY()) > 2.0 || Math.abs(this.z - var1.getZ()) > 3.0) {
                return CanSleepEnum.TOO_FAR_AWAY;
            }

            double var2 = 8.0;
            double var4 = 5.0;
            List var6 = this.world
                .getEntitiesInBox(
                    HostileEntity.class,
                    new Box(var1.getX() - var2, var1.getY() - var4, var1.getZ() - var2, var1.getX() + var2, var1.getY() + var4, var1.getZ() + var2)
                );
            if (!var6.isEmpty()) {
                return CanSleepEnum.NOT_SAFE;
            }
        }

        if (this.hasVehicle()) {
            this.startRiding(null);
        }

        this.setBounds(0.2F, 0.2F);
        if (this.world.blockExists(var1)) {
            Direction var7 = (Direction)this.world.getBlockState(var1).get(FacingBlock.FACING);
            float var3 = 0.5F;
            float var8 = 0.5F;
            switch (var7) {
                case SOUTH:
                    var8 = 0.9F;
                    break;
                case NORTH:
                    var8 = 0.1F;
                    break;
                case WEST:
                    var3 = 0.1F;
                    break;
                case EAST:
                    var3 = 0.9F;
            }

            this.method_11237(var7);
            this.updatePosition(var1.getX() + var3, var1.getY() + 0.6875F, var1.getZ() + var8);
        } else {
            this.updatePosition(var1.getX() + 0.5F, var1.getY() + 0.6875F, var1.getZ() + 0.5F);
        }

        this.inBed = true;
        this.sleepTimer = 0;
        this.pos = var1;
        this.velocityX = this.velocityZ = this.velocityY = 0.0;
        if (!this.world.isClient) {
            this.world.updateSleepingStatus();
        }

        return CanSleepEnum.OK;
    }

    private void method_11237(Direction var1) {
        this.field_3993 = 0.0F;
        this.field_3994 = 0.0F;
        switch (var1) {
            case SOUTH:
                this.field_3994 = -1.8F;
                break;
            case NORTH:
                this.field_3994 = 1.8F;
                break;
            case WEST:
                this.field_3993 = 1.8F;
                break;
            case EAST:
                this.field_3993 = -1.8F;
        }
    }

    public void awaken(boolean var1, boolean var2, boolean var3) {
        this.setBounds(0.6F, 1.8F);
        BlockState var4 = this.world.getBlockState(this.pos);
        if (this.pos != null && var4.getBlock() == Blocks.BED) {
            this.world.setBlockState(this.pos, var4.with(BedBlock.OCCUPIED, false), 4);
            BlockPos var5 = BedBlock.findSpawnablePos(this.world, this.pos, 0);
            if (var5 == null) {
                var5 = this.pos.up();
            }

            this.updatePosition(var5.getX() + 0.5F, var5.getY() + 0.1F, var5.getZ() + 0.5F);
        }

        this.inBed = false;
        if (!this.world.isClient && var2) {
            this.world.updateSleepingStatus();
        }

        this.sleepTimer = var1 ? 0 : 100;
        if (var3) {
            this.setPlayerSpawn(this.pos, false);
        }
    }

    private boolean method_3213() {
        return this.world.getBlockState(this.pos).getBlock() == Blocks.BED;
    }

    public static BlockPos findRespawnPosition(World var0, BlockPos var1, boolean var2) {
        if (var0.getBlockState(var1).getBlock() != Blocks.BED) {
            if (!var2) {
                return null;
            }

            Material var3 = var0.getBlockState(var1).getBlock().getMaterial();
            Material var4 = var0.getBlockState(var1.up()).getBlock().getMaterial();
            boolean var5 = !var3.isSolid() && !var3.isFluid();
            boolean var6 = !var4.isSolid() && !var4.isFluid();
            return var5 && var6 ? var1 : null;
        } else {
            return BedBlock.findSpawnablePos(var0, var1, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public float method_3183() {
        if (this.pos != null) {
            Direction var1 = (Direction)this.world.getBlockState(this.pos).get(FacingBlock.FACING);
            switch (var1) {
                case SOUTH:
                    return 90.0F;
                case NORTH:
                    return 270.0F;
                case WEST:
                    return 0.0F;
                case EAST:
                    return 180.0F;
            }
        }

        return 0.0F;
    }

    @Override
    public boolean isSleeping() {
        return this.inBed;
    }

    public boolean isSleepingLongEnough() {
        return this.inBed && this.sleepTimer >= 100;
    }

    @Environment(EnvType.CLIENT)
    public int getSleepTimer() {
        return this.sleepTimer;
    }

    public void addMessage(Text var1) {
    }

    public BlockPos getSpawnPosition() {
        return this.spawnPos;
    }

    public boolean isSpawnForced() {
        return this.spawnForced;
    }

    public void setPlayerSpawn(BlockPos var1, boolean var2) {
        if (var1 != null) {
            this.spawnPos = var1;
            this.spawnForced = var2;
        } else {
            this.spawnPos = null;
            this.spawnForced = false;
        }
    }

    public void incrementStat(Stat var1) {
        this.incrementStat(var1, 1);
    }

    public void incrementStat(Stat var1, int var2) {
    }

    public void method_11238(Stat var1) {
    }

    @Override
    public void jump() {
        super.jump();
        this.incrementStat(Stats.JUMPS);
        if (this.isSprinting()) {
            this.addExhaustion(0.8F);
        } else {
            this.addExhaustion(0.2F);
        }
    }

    @Override
    public void travel(float var1, float var2) {
        double var3 = this.x;
        double var5 = this.y;
        double var7 = this.z;
        if (this.abilities.flying && this.vehicle == null) {
            double var9 = this.velocityY;
            float var11 = this.flyingSpeed;
            this.flyingSpeed = this.abilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
            super.travel(var1, var2);
            this.velocityY = var9 * 0.6;
            this.flyingSpeed = var11;
        } else {
            super.travel(var1, var2);
        }

        this.method_3209(this.x - var3, this.y - var5, this.z - var7);
    }

    @Override
    public float getMovementSpeed() {
        return (float)this.initializeAttribute(EntityAttributes.GENERIC_MOVEMENT_SPEED).getValue();
    }

    public void method_3209(double var1, double var3, double var5) {
        if (this.vehicle == null) {
            if (this.isSubmergedIn(Material.WATER)) {
                int var7 = Math.round(MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
                if (var7 > 0) {
                    this.incrementStat(Stats.CM_DIVED, var7);
                    this.addExhaustion(0.015F * var7 * 0.01F);
                }
            } else if (this.isTouchingWater()) {
                int var8 = Math.round(MathHelper.sqrt(var1 * var1 + var5 * var5) * 100.0F);
                if (var8 > 0) {
                    this.incrementStat(Stats.CM_SWUM, var8);
                    this.addExhaustion(0.015F * var8 * 0.01F);
                }
            } else if (this.isClimbing()) {
                if (var3 > 0.0) {
                    this.incrementStat(Stats.CM_CLIMB, (int)Math.round(var3 * 100.0));
                }
            } else if (this.onGround) {
                int var9 = Math.round(MathHelper.sqrt(var1 * var1 + var5 * var5) * 100.0F);
                if (var9 > 0) {
                    this.incrementStat(Stats.CM_WALKED, var9);
                    if (this.isSprinting()) {
                        this.incrementStat(Stats.CM_SPRINTED, var9);
                        this.addExhaustion(0.099999994F * var9 * 0.01F);
                    } else {
                        if (this.isSneaking()) {
                            this.incrementStat(Stats.CM_SNEAKED, var9);
                        }

                        this.addExhaustion(0.01F * var9 * 0.01F);
                    }
                }
            } else {
                int var10 = Math.round(MathHelper.sqrt(var1 * var1 + var5 * var5) * 100.0F);
                if (var10 > 25) {
                    this.incrementStat(Stats.CM_FLOWN, var10);
                }
            }
        }
    }

    private void method_3212(double var1, double var3, double var5) {
        if (this.vehicle != null) {
            int var7 = Math.round(MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
            if (var7 > 0) {
                if (this.vehicle instanceof AbstractMinecartEntity) {
                    this.incrementStat(Stats.CM_MINECART, var7);
                    if (this.field_4011 == null) {
                        this.field_4011 = new BlockPos(this);
                    } else if (this.field_4011.squaredDistanceTo(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) >= 1000000.0) {
                        this.incrementStat(AchievementsAndCriterions.ON_A_RAIL);
                    }
                } else if (this.vehicle instanceof BoatEntity) {
                    this.incrementStat(Stats.CM_SAILED, var7);
                } else if (this.vehicle instanceof PigEntity) {
                    this.incrementStat(Stats.CM_PIG, var7);
                } else if (this.vehicle instanceof HorseBaseEntity) {
                    this.incrementStat(Stats.CM_HORSE, var7);
                }
            }
        }
    }

    @Override
    public void handleFallDamage(float var1, float var2) {
        if (!this.abilities.allowFlying) {
            if (var1 >= 2.0F) {
                this.incrementStat(Stats.CM_FALLEN, (int)Math.round(var1 * 100.0));
            }

            super.handleFallDamage(var1, var2);
        }
    }

    @Override
    protected void onSwimmingStart() {
        if (!this.isSpectator()) {
            super.onSwimmingStart();
        }
    }

    @Override
    protected String getFallSound(int var1) {
        return var1 > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
    }

    @Override
    public void onKilledOther(LivingEntity var1) {
        if (var1 instanceof Monster) {
            this.incrementStat(AchievementsAndCriterions.KILL_ENEMY);
        }

        class_868 var2 = (class_868)EntityType.SPAWN_EGGS.get(EntityType.getIdByEntity(var1));
        if (var2 != null) {
            this.incrementStat(var2.field_9082);
        }
    }

    @Override
    public void setInWeb() {
        if (!this.abilities.flying) {
            super.setInWeb();
        }
    }

    @Override
    public ItemStack getArmorSlot(int var1) {
        return this.inventory.getArmor(var1);
    }

    public void addExperience(int var1) {
        this.addScore(var1);
        int var2 = Integer.MAX_VALUE - this.totalExperience;
        if (var1 > var2) {
            var1 = var2;
        }

        this.experienceProgress = this.experienceProgress + (float)var1 / this.getNextLevelExperience();

        for (this.totalExperience += var1; this.experienceProgress >= 1.0F; this.experienceProgress = this.experienceProgress / this.getNextLevelExperience()) {
            this.experienceProgress = (this.experienceProgress - 1.0F) * this.getNextLevelExperience();
            this.incrementXp(1);
        }
    }

    public int getEnchantmentTableSeed() {
        return this.enchantmentTableSeed;
    }

    public void decrementXp(int var1) {
        this.experienceLevel -= var1;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0F;
            this.totalExperience = 0;
        }

        this.enchantmentTableSeed = this.random.nextInt();
    }

    public void incrementXp(int var1) {
        this.experienceLevel += var1;
        if (this.experienceLevel < 0) {
            this.experienceLevel = 0;
            this.experienceProgress = 0.0F;
            this.totalExperience = 0;
        }

        if (var1 > 0 && this.experienceLevel % 5 == 0 && this.lastPlayedLevelUpSoundTime < this.ticksAlive - 100.0F) {
            float var2 = this.experienceLevel > 30 ? 1.0F : this.experienceLevel / 30.0F;
            this.world.playSound((Entity)this, "random.levelup", var2 * 0.75F, 1.0F);
            this.lastPlayedLevelUpSoundTime = this.ticksAlive;
        }
    }

    public int getNextLevelExperience() {
        if (this.experienceLevel >= 30) {
            return 112 + (this.experienceLevel - 30) * 9;
        } else {
            return this.experienceLevel >= 15 ? 37 + (this.experienceLevel - 15) * 5 : 7 + this.experienceLevel * 2;
        }
    }

    public void addExhaustion(float var1) {
        if (!this.abilities.invulnerable) {
            if (!this.world.isClient) {
                this.hungerManager.addExhaustion(var1);
            }
        }
    }

    public HungerManager getHungerManager() {
        return this.hungerManager;
    }

    public boolean canConsume(boolean var1) {
        return (var1 || this.hungerManager.isNotFull()) && !this.abilities.invulnerable;
    }

    public boolean canFoodHeal() {
        return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
    }

    public void setUseItem(ItemStack var1, int var2) {
        if (var1 != this.useItem) {
            this.useItem = var1;
            this.itemUseTicks = var2;
            if (!this.world.isClient) {
                this.setSwimming(true);
            }
        }
    }

    public boolean canModifyWorld() {
        return this.abilities.allowModifyWorld;
    }

    public boolean canModify(BlockPos var1, Direction var2, ItemStack var3) {
        if (this.abilities.allowModifyWorld) {
            return true;
        }

        if (var3 == null) {
            return false;
        }

        BlockPos var4 = var1.offset(var2.getOpposite());
        Block var5 = this.world.getBlockState(var4).getBlock();
        return var3.canPlaceOn(var5) || var3.hasSubTypes();
    }

    @Override
    protected int getXpToDrop(PlayerEntity var1) {
        if (this.world.getGameRules().getBoolean("keepInventory")) {
            return 0;
        }

        int var2 = this.experienceLevel * 7;
        return var2 > 100 ? 100 : var2;
    }

    @Override
    protected boolean shouldAlwaysDropXp() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderName() {
        return true;
    }

    public void copyFrom(PlayerEntity var1, boolean var2) {
        if (var2) {
            this.inventory.copy(var1.inventory);
            this.setHealth(var1.getHealth());
            this.hungerManager = var1.hungerManager;
            this.experienceLevel = var1.experienceLevel;
            this.totalExperience = var1.totalExperience;
            this.experienceProgress = var1.experienceProgress;
            this.setScore(var1.getScore());
            this.lastPortalBlockPos = var1.lastPortalBlockPos;
            this.lastPortalVec3d = var1.lastPortalVec3d;
            this.teleportDirection = var1.teleportDirection;
        } else if (this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.copy(var1.inventory);
            this.experienceLevel = var1.experienceLevel;
            this.totalExperience = var1.totalExperience;
            this.experienceProgress = var1.experienceProgress;
            this.setScore(var1.getScore());
        }

        this.enchantmentTableSeed = var1.enchantmentTableSeed;
        this.enderChest = var1.enderChest;
        this.getDataTracker().setProperty(10, var1.getDataTracker().getByte(10));
    }

    @Override
    protected boolean canClimb() {
        return !this.abilities.flying;
    }

    public void sendAbilitiesUpdate() {
    }

    public void method_3170(GameMode var1) {
    }

    @Override
    public String getTranslationKey() {
        return this.gameProfile.getName();
    }

    public EnderChestInventory getEnderChestInventory() {
        return this.enderChest;
    }

    @Override
    public ItemStack getMainSlot(int var1) {
        return var1 == 0 ? this.inventory.getMainHandStack() : this.inventory.armor[var1 - 1];
    }

    @Override
    public ItemStack getStackInHand() {
        return this.inventory.getMainHandStack();
    }

    @Override
    public void setArmorSlot(int var1, ItemStack var2) {
        this.inventory.armor[var1] = var2;
    }

    public abstract boolean isSpectator();

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isInvisibleTo(PlayerEntity var1) {
        if (!this.isInvisible()) {
            return false;
        }

        if (var1.isSpectator()) {
            return false;
        }

        AbstractTeam var2 = this.getScoreboardTeam();
        return var2 == null || var1 == null || var1.getScoreboardTeam() != var2 || !var2.shouldShowFriendlyInvisibles();
    }

    @Override
    public ItemStack[] getArmorStacks() {
        return this.inventory.armor;
    }

    @Override
    public boolean canFly() {
        return !this.abilities.flying;
    }

    public Scoreboard getScoreboard() {
        return this.world.getScoreboard();
    }

    @Override
    public AbstractTeam getScoreboardTeam() {
        return this.getScoreboard().getPlayerTeam(this.getTranslationKey());
    }

    @Override
    public Text getName() {
        LiteralText var1 = new LiteralText(Team.decorateName(this.getScoreboardTeam(), this.getTranslationKey()));
        var1.getStyle().setClickEvent(new ClickEvent(ClickEventAction.SUGGEST_COMMAND, "/msg " + this.getTranslationKey() + " "));
        var1.getStyle().setHoverEvent(this.getHoverEvent());
        var1.getStyle().setInsertion(this.getTranslationKey());
        return var1;
    }

    @Override
    public float getEyeHeight() {
        float var1 = 1.62F;
        if (this.isSleeping()) {
            var1 = 0.2F;
        }

        if (this.isSneaking()) {
            var1 -= 0.08F;
        }

        return var1;
    }

    @Override
    public void setAbsorption(float var1) {
        if (var1 < 0.0F) {
            var1 = 0.0F;
        }

        this.getDataTracker().setProperty(17, var1);
    }

    @Override
    public float getAbsorption() {
        return this.getDataTracker().getFloat(17);
    }

    public static UUID getUuidFromProfile(GameProfile var0) {
        UUID var1 = var0.getId();
        if (var1 == null) {
            var1 = getOfflinePlayerUuid(var0.getName());
        }

        return var1;
    }

    public static UUID getOfflinePlayerUuid(String var0) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0).getBytes(Charsets.UTF_8));
    }

    public boolean isScreenLocked(ScreenHandlerLock var1) {
        if (var1.hasLock()) {
            return true;
        }

        ItemStack var2 = this.getMainHandStack();
        return var2 != null && var2.hasCustomName() ? var2.getCustomName().equals(var1.getKey()) : false;
    }

    @Override
    public boolean sendCommandFeedback() {
        return MinecraftServer.getServer().worlds[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    @Environment(EnvType.CLIENT)
    public boolean isPartVisible(PlayerModelPart var1) {
        return (this.getDataTracker().getByte(10) & var1.getBitFlag()) == var1.getBitFlag();
    }

    @Override
    public boolean equip(int var1, ItemStack var2) {
        if (var1 >= 0 && var1 < this.inventory.main.length) {
            this.inventory.setInvStack(var1, var2);
            return true;
        }

        int var3 = var1 - 100;
        if (var3 >= 0 && var3 < this.inventory.armor.length) {
            int var5 = var3 + 1;
            if (var2 != null && var2.getItem() != null) {
                if (var2.getItem() instanceof ArmorItem) {
                    if (MobEntity.getEquipableSlot(var2) != var5) {
                        return false;
                    }
                } else if (var5 != 4 || var2.getItem() != Items.SKULL && !(var2.getItem() instanceof BlockItem)) {
                    return false;
                }
            }

            this.inventory.setInvStack(var3 + this.inventory.main.length, var2);
            return true;
        } else {
            int var4 = var1 - 200;
            if (var4 >= 0 && var4 < this.enderChest.getInvSize()) {
                this.enderChest.setInvStack(var4, var2);
                return true;
            } else {
                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean getReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    @Environment(EnvType.CLIENT)
    public void setReducedDebugInfo(boolean var1) {
        this.reducedDebugInfo = var1;
    }
}

