package net.minecraft.entity.player;

import com.google.common.base.Charsets;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancement.AchievementsAndCriterions;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.command.CommandSource;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entity;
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
import net.minecraft.entity.mob.Monster;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.entity.passive.PigEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardCriterion;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.Team;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEventAction;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.CanSleepEnum;
import net.minecraft.util.UseAction;
import net.minecraft.util.Util;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.CommandBlockExecutor;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.World;
import net.minecraft.world.chunk.ChunkProvider;

public abstract class PlayerEntity extends LivingEntity implements CommandSource {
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
    public BlockPos field_3992;
    private int sleepTimer;
    public float field_3993;
    @Environment(EnvType.CLIENT)
    public float field_4009;
    public float field_3994;
    private BlockPos field_4001;
    private boolean spawnForced;
    private BlockPos field_4011;
    public PlayerAbilities abilities = new PlayerAbilities();
    public int experienceLevel;
    public int totalExperience;
    public float experienceProgress;
    private ItemStack useItem;
    private int itemUseTicks;
    protected float field_4005 = 0.1F;
    protected float field_4006 = 0.02F;
    private int lastPlayedLevelUpSoundTime;
    private final GameProfile gameProfile;
    public FishingBobberEntity fishHook;

    public PlayerEntity(World var1, GameProfile var2) {
        super(var1);
        this.playerUuid = getUuidFromProfile(var2);
        this.gameProfile = var2;
        this.playerScreenHandler = new PlayerScreenHandler(this.inventory, !var1.isClient, this);
        this.openScreenHandler = this.playerScreenHandler;
        this.heightOffset = 1.62F;
        BlockPos var3 = var1.getWorldSpawnPos();
        this.refreshPositionAndAngles(var3.x + 0.5, var3.y + 1, var3.z + 0.5, 0.0F, 0.0F);
        this.field_6776 = 180.0F;
        this.fireResistance = 20;
    }

    @Override
    protected void initializeAttributes() {
        super.initializeAttributes();
        this.getAttributeContainer().register(EntityAttributes.GENERIC_ATTACK_DAMAGE).setBaseValue(1.0);
    }

    @Override
    protected void initDataTracker() {
        super.initDataTracker();
        this.dataTracker.track(16, (byte)0);
        this.dataTracker.track(17, 0.0F);
        this.dataTracker.track(18, 0);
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
        double var9 = this.x - this.prevCapeX;
        double var3 = this.y - this.prevCapeY;
        double var5 = this.z - this.prevCapeZ;
        double var7 = 10.0;
        if (var9 > var7) {
            this.capeX = this.prevCapeX = this.x;
        }

        if (var5 > var7) {
            this.capeZ = this.prevCapeZ = this.z;
        }

        if (var3 > var7) {
            this.capeY = this.prevCapeY = this.y;
        }

        if (var9 < -var7) {
            this.capeX = this.prevCapeX = this.x;
        }

        if (var5 < -var7) {
            this.capeZ = this.prevCapeZ = this.z;
        }

        if (var3 < -var7) {
            this.capeY = this.prevCapeY = this.y;
        }

        this.prevCapeX += var9 * 0.25;
        this.prevCapeZ += var5 * 0.25;
        this.prevCapeY += var3 * 0.25;
        if (this.vehicle == null) {
            this.field_4011 = null;
        }

        if (!this.world.isClient) {
            this.hungerManager.update(this);
            this.incrementStat(Stats.MINUTES_PLAYED, 1);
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
                Vec3d var4 = this.world.method_22399().method_22408((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                var4.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                var4.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                Vec3d var5 = this.world.method_22399().method_22408((this.random.nextFloat() - 0.5) * 0.3, -this.random.nextFloat() * 0.6 - 0.3, 0.6);
                var5.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                var5.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                var5 = var5.add(this.x, this.y + this.getEyeHeight(), this.z);
                String var6 = "iconcrack_" + Item.getRawId(var1.getItem());
                if (var1.isUnbreakable()) {
                    var6 = var6 + "_" + var1.getData();
                }

                this.world.spawnParticle(var6, var5.x, var5.y, var5.z, var4.x, var4.y + 0.05, var4.z);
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
    public void startRiding(Entity var1) {
        if (this.vehicle != null && var1 == null) {
            if (!this.world.isClient) {
                this.method_6152(this.vehicle);
            }

            if (this.vehicle != null) {
                this.vehicle.rider = null;
            }

            this.vehicle = null;
        } else {
            super.startRiding(var1);
        }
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

    @Environment(EnvType.CLIENT)
    @Override
    public void afterSpawn() {
        this.heightOffset = 1.62F;
        this.setBounds(0.6F, 1.8F);
        super.afterSpawn();
        this.setHealth(this.getMaxHealth());
        this.deathTime = 0;
    }

    @Override
    protected void tickNewAi() {
        super.tickNewAi();
        this.tickHandSwing();
    }

    @Override
    public void tickMovement() {
        if (this.abilityResyncCountdown > 0) {
            this.abilityResyncCountdown--;
        }

        if (this.world.difficulty == Difficulty.PEACEFUL
            && this.getHealth() < this.getMaxHealth()
            && this.world.getGameRules().getBoolean("naturalRegeneration")
            && this.ticksAlive % 20 * 12 == 0) {
            this.heal(1.0F);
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
        float var3 = (float)Math.atan(-this.velocityY * 0.2F) * 15.0F;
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
        if (this.getHealth() > 0.0F) {
            Box var4 = null;
            if (this.vehicle != null && !this.vehicle.removed) {
                var4 = this.boundingBox.union(this.vehicle.boundingBox).expand(1.0, 0.0, 1.0);
            } else {
                var4 = this.boundingBox.expand(1.0, 0.5, 1.0);
            }

            List var5 = this.world.getEntitiesIn(this, var4);
            if (var5 != null) {
                for (int var6 = 0; var6 < var5.size(); var6++) {
                    Entity var7 = (Entity)var5.get(var6);
                    if (!var7.removed) {
                        this.collideWithEntity(var7);
                    }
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

        this.heightOffset = 0.1F;
        this.incrementStat(Stats.DEATHS, 1);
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
            this.incrementStat(Stats.PLAYERS_KILLED, 1);
            var3.addAll(this.getScoreboard().getObjective(ScoreboardCriterion.PLAYERS_KILLED));
        } else {
            this.incrementStat(Stats.MOB_KILLS, 1);
        }

        for (ScoreboardObjective var5 : var3) {
            ScoreboardPlayerScore var6 = this.getScoreboard().getPlayerScore(this.getTranslationKey(), var5);
            var6.incrementScore();
        }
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

        ItemEntity var4 = new ItemEntity(this.world, this.x, this.y - 0.3F + this.getEyeHeight(), this.z, var1);
        var4.pickupDelay = 40;
        if (var3) {
            var4.setThrower(this.getTranslationKey());
        }

        float var5 = 0.1F;
        if (var2) {
            float var6 = this.random.nextFloat() * 0.5F;
            float var7 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            var4.velocityX = -MathHelper.sin(var7) * var6;
            var4.velocityZ = MathHelper.cos(var7) * var6;
            var4.velocityY = 0.2F;
        } else {
            var5 = 0.3F;
            var4.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var5;
            var4.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * var5;
            var4.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * var5 + 0.1F;
            var5 = 0.02F;
            float var11 = this.random.nextFloat() * (float) Math.PI * 2.0F;
            var5 *= this.random.nextFloat();
            var4.velocityX = var4.velocityX + Math.cos(var11) * var5;
            var4.velocityY = var4.velocityY + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
            var4.velocityZ = var4.velocityZ + Math.sin(var11) * var5;
        }

        this.spawnItemEntity(var4);
        this.incrementStat(Stats.DROPS, 1);
        return var4;
    }

    protected void spawnItemEntity(ItemEntity var1) {
        this.world.spawnEntity(var1);
    }

    public float method_3153(Block var1, boolean var2) {
        float var3 = this.inventory.getMiningSpeed(var1);
        if (var3 > 1.0F) {
            int var4 = EnchantmentHelper.getEfficiency(this);
            ItemStack var5 = this.inventory.getMainHandStack();
            if (var4 > 0 && var5 != null) {
                float var6 = var4 * var4 + 1;
                if (!var5.isEffectiveOn(var1) && !(var3 > 1.0F)) {
                    var3 += var6 * 0.08F;
                } else {
                    var3 += var6;
                }
            }
        }

        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            var3 *= 1.0F + (this.getEffectInstance(StatusEffect.HASTE).getAmplifier() + 1) * 0.2F;
        }

        if (this.hasStatusEffect(StatusEffect.MINING_FATIGUE)) {
            var3 *= 1.0F - (this.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier() + 1) * 0.2F;
        }

        if (this.isSubmergedIn(Material.WATER) && !EnchantmentHelper.hasAquaAffinity(this)) {
            var3 /= 5.0F;
        }

        if (!this.onGround) {
            var3 /= 5.0F;
        }

        return var3;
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
        this.setScore(var1.getInt("Score"));
        if (this.inBed) {
            this.field_3992 = new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
            this.awaken(true, true, false);
        }

        if (var1.contains("SpawnX", 99) && var1.contains("SpawnY", 99) && var1.contains("SpawnZ", 99)) {
            this.field_4001 = new BlockPos(var1.getInt("SpawnX"), var1.getInt("SpawnY"), var1.getInt("SpawnZ"));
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
        var1.putInt("Score", this.getScore());
        if (this.field_4001 != null) {
            var1.putInt("SpawnX", this.field_4001.x);
            var1.putInt("SpawnY", this.field_4001.y);
            var1.putInt("SpawnZ", this.field_4001.z);
            var1.putBoolean("SpawnForced", this.spawnForced);
        }

        this.hungerManager.serialize(var1);
        this.abilities.serialize(var1);
        var1.put("EnderItems", this.enderChest.toNbtList());
    }

    public void openInventory(Inventory var1) {
    }

    public void method_5442(HopperBlockEntity var1) {
    }

    public void method_5443(HopperMinecartEntity var1) {
    }

    public void openHorseInventory(HorseBaseEntity var1, Inventory var2) {
    }

    public void method_3198(int var1, int var2, int var3, String var4) {
    }

    public void method_4578(int var1, int var2, int var3) {
    }

    public void method_3173(int var1, int var2, int var3) {
    }

    @Override
    public float getEyeHeight() {
        return 0.12F;
    }

    protected void method_3203() {
        this.heightOffset = 1.62F;
    }

    @Override
    public boolean damage(DamageSource var1, float var2) {
        if (this.method_4447()) {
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
            if (this.world.difficulty == Difficulty.PEACEFUL) {
                var2 = 0.0F;
            }

            if (this.world.difficulty == Difficulty.EASY) {
                var2 = var2 / 2.0F + 1.0F;
            }

            if (this.world.difficulty == Difficulty.HARD) {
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

        this.incrementStat(Stats.DAMAGE_TAKEN, Math.round(var2 * 10.0F));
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
        if (!this.method_4447()) {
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
            }
        }
    }

    public void method_3156(FurnaceBlockEntity var1) {
    }

    public void method_3155(DispenserBlockEntity var1) {
    }

    public void method_4572(BlockEntity var1) {
    }

    public void openCommandBlockScreen(CommandBlockExecutor var1) {
    }

    public void method_3154(BrewingStandBlockEntity var1) {
    }

    public void method_4571(BeaconBlockEntity var1) {
    }

    public void method_3168(Trader var1, String var2) {
    }

    public void openBookEditScreen(ItemStack var1) {
    }

    public boolean method_3215(Entity var1) {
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

    public ItemStack getMainHandStack() {
        return this.inventory.getMainHandStack();
    }

    public void removeSelectedSlotItem() {
        this.inventory.setInvStack(this.inventory.selectedSlot, null);
    }

    @Override
    public double getHeightOffset() {
        return this.heightOffset - 0.5F;
    }

    public void attack(Entity var1) {
        if (var1.isAttackable()) {
            if (!var1.handleAttack(this)) {
                float var2 = (float)this.initializeAttribute(EntityAttributes.GENERIC_ATTACK_DAMAGE).getValue();
                int var3 = 0;
                float var4 = 0.0F;
                if (var1 instanceof LivingEntity) {
                    var4 = EnchantmentHelper.method_6387(this, (LivingEntity)var1);
                    var3 += EnchantmentHelper.method_5494(this, (LivingEntity)var1);
                }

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

                    boolean var8 = var1.damage(DamageSource.player(this), var2);
                    if (var8) {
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
                        ItemStack var9 = this.getMainHandStack();
                        Entity var10 = var1;
                        if (var1 instanceof EnderDragonPart) {
                            MultipartEntityProvider var11 = ((EnderDragonPart)var1).owner;
                            if (var11 != null && var11 instanceof LivingEntity) {
                                var10 = (LivingEntity)var11;
                            }
                        }

                        if (var9 != null && var10 instanceof LivingEntity) {
                            var9.onEntityHit((LivingEntity)var10, this);
                            if (var9.count <= 0) {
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

    public GameProfile getGameProfile() {
        return this.gameProfile;
    }

    public CanSleepEnum method_3152(int var1, int var2, int var3) {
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

            if (Math.abs(this.x - var1) > 3.0 || Math.abs(this.y - var2) > 2.0 || Math.abs(this.z - var3) > 3.0) {
                return CanSleepEnum.TOO_FAR_AWAY;
            }

            double var4 = 8.0;
            double var6 = 5.0;
            List var8 = this.world
                .getEntitiesInBox(
                    HostileEntity.class, Box.method_22400().method_22403(var1 - var4, var2 - var6, var3 - var4, var1 + var4, var2 + var6, var3 + var4)
                );
            if (!var8.isEmpty()) {
                return CanSleepEnum.NOT_SAFE;
            }
        }

        if (this.hasVehicle()) {
            this.startRiding(null);
        }

        this.setBounds(0.2F, 0.2F);
        this.heightOffset = 0.2F;
        if (this.world.isPosLoaded(var1, var2, var3)) {
            int var9 = this.world.getBlockData(var1, var2, var3);
            int var5 = BedBlock.getRotation(var9);
            float var10 = 0.5F;
            float var7 = 0.5F;
            switch (var5) {
                case 0:
                    var7 = 0.9F;
                    break;
                case 1:
                    var10 = 0.1F;
                    break;
                case 2:
                    var7 = 0.1F;
                    break;
                case 3:
                    var10 = 0.9F;
            }

            this.decrementXp(var5);
            this.updatePosition(var1 + var10, var2 + 0.9375F, var3 + var7);
        } else {
            this.updatePosition(var1 + 0.5F, var2 + 0.9375F, var3 + 0.5F);
        }

        this.inBed = true;
        this.sleepTimer = 0;
        this.field_3992 = new BlockPos(var1, var2, var3);
        this.velocityX = this.velocityZ = this.velocityY = 0.0;
        if (!this.world.isClient) {
            this.world.updateSleepingStatus();
        }

        return CanSleepEnum.OK;
    }

    private void decrementXp(int var1) {
        this.field_3993 = 0.0F;
        this.field_3994 = 0.0F;
        switch (var1) {
            case 0:
                this.field_3994 = -1.8F;
                break;
            case 1:
                this.field_3993 = 1.8F;
                break;
            case 2:
                this.field_3994 = 1.8F;
                break;
            case 3:
                this.field_3993 = -1.8F;
        }
    }

    public void awaken(boolean var1, boolean var2, boolean var3) {
        this.setBounds(0.6F, 1.8F);
        this.method_3203();
        BlockPos var4 = this.field_3992;
        BlockPos var5 = this.field_3992;
        if (var4 != null && this.world.getBlock(var4.x, var4.y, var4.z) == Blocks.BED) {
            BedBlock.method_277(this.world, var4.x, var4.y, var4.z, false);
            var5 = BedBlock.method_279(this.world, var4.x, var4.y, var4.z, 0);
            if (var5 == null) {
                var5 = new BlockPos(var4.x, var4.y + 1, var4.z);
            }

            this.updatePosition(var5.x + 0.5F, var5.y + this.heightOffset + 0.1F, var5.z + 0.5F);
        }

        this.inBed = false;
        if (!this.world.isClient && var2) {
            this.world.updateSleepingStatus();
        }

        if (var1) {
            this.sleepTimer = 0;
        } else {
            this.sleepTimer = 100;
        }

        if (var3) {
            this.method_4573(this.field_3992, false);
        }
    }

    private boolean method_3213() {
        return this.world.getBlock(this.field_3992.x, this.field_3992.y, this.field_3992.z) == Blocks.BED;
    }

    public static BlockPos method_3169(World var0, BlockPos var1, boolean var2) {
        ChunkProvider var3 = var0.getChunkProvider();
        var3.getOrGenerateChunk(var1.x - 3 >> 4, var1.z - 3 >> 4);
        var3.getOrGenerateChunk(var1.x + 3 >> 4, var1.z - 3 >> 4);
        var3.getOrGenerateChunk(var1.x - 3 >> 4, var1.z + 3 >> 4);
        var3.getOrGenerateChunk(var1.x + 3 >> 4, var1.z + 3 >> 4);
        if (var0.getBlock(var1.x, var1.y, var1.z) == Blocks.BED) {
            return BedBlock.method_279(var0, var1.x, var1.y, var1.z, 0);
        }

        Material var4 = var0.getBlock(var1.x, var1.y, var1.z).getMaterial();
        Material var5 = var0.getBlock(var1.x, var1.y + 1, var1.z).getMaterial();
        boolean var6 = !var4.isSolid() && !var4.isFluid();
        boolean var7 = !var5.isSolid() && !var5.isFluid();
        return var2 && var6 && var7 ? var1 : null;
    }

    @Environment(EnvType.CLIENT)
    public float method_3183() {
        if (this.field_3992 != null) {
            int var1 = this.world.getBlockData(this.field_3992.x, this.field_3992.y, this.field_3992.z);
            int var2 = BedBlock.getRotation(var1);
            switch (var2) {
                case 0:
                    return 90.0F;
                case 1:
                    return 0.0F;
                case 2:
                    return 270.0F;
                case 3:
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

    @Environment(EnvType.CLIENT)
    protected boolean method_4583(int var1) {
        return (this.dataTracker.getByte(16) & 1 << var1) != 0;
    }

    protected void method_4574(int var1, boolean var2) {
        byte var3 = this.dataTracker.getByte(16);
        if (var2) {
            this.dataTracker.setProperty(16, (byte)(var3 | 1 << var1));
        } else {
            this.dataTracker.setProperty(16, (byte)(var3 & ~(1 << var1)));
        }
    }

    public void addMessage(Text var1) {
    }

    public BlockPos method_3186() {
        return this.field_4001;
    }

    public boolean isSpawnForced() {
        return this.spawnForced;
    }

    public void method_4573(BlockPos var1, boolean var2) {
        if (var1 != null) {
            this.field_4001 = new BlockPos(var1);
            this.spawnForced = var2;
        } else {
            this.field_4001 = null;
            this.spawnForced = false;
        }
    }

    public void incrementStat(Stat var1) {
        this.incrementStat(var1, 1);
    }

    public void incrementStat(Stat var1, int var2) {
    }

    @Override
    public void jump() {
        super.jump();
        this.incrementStat(Stats.JUMPS, 1);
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
            this.flyingSpeed = this.abilities.getFlySpeed();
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
                        this.addExhaustion(0.099999994F * var9 * 0.01F);
                    } else {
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
                        this.field_4011 = new BlockPos(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z));
                    } else if (this.field_4011.squaredDistanceTo(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z)) >= 1000000.0) {
                        this.incrementStat(AchievementsAndCriterions.ON_A_RAIL, 1);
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
    protected void method_2490(float var1) {
        if (!this.abilities.allowFlying) {
            if (var1 >= 2.0F) {
                this.incrementStat(Stats.CM_FALLEN, (int)Math.round(var1 * 100.0));
            }

            super.method_2490(var1);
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

        int var2 = EntityType.getIdByEntity(var1);
        class_868 var3 = (class_868)EntityType.field_3267.get(var2);
        if (var3 != null) {
            this.incrementStat(var3.field_9082, 1);
        }
    }

    @Override
    public void setInWeb() {
        if (!this.abilities.flying) {
            super.setInWeb();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_2630(ItemStack var1, int var2) {
        Texture var3 = super.method_2630(var1, var2);
        if (var1.getItem() == Items.FISHING_ROD && this.fishHook != null) {
            var3 = Items.FISHING_ROD.getCastTexture();
        } else {
            if (var1.getItem().method_3397()) {
                return var1.getItem().method_3369(var1.getData(), var2);
            }

            if (this.useItem != null && var1.getItem() == Items.BOW) {
                int var4 = var1.getMaxUseTime() - this.itemUseTicks;
                if (var4 >= 18) {
                    return Items.BOW.method_5458(2);
                }

                if (var4 > 13) {
                    return Items.BOW.method_5458(1);
                }

                if (var4 > 0) {
                    return Items.BOW.method_5458(0);
                }
            }
        }

        return var3;
    }

    public ItemStack method_4485(int var1) {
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
            return 62 + (this.experienceLevel - 30) * 7;
        } else {
            return this.experienceLevel >= 15 ? 17 + (this.experienceLevel - 15) * 3 : 17;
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

    public boolean method_4579(int var1, int var2, int var3) {
        if (this.abilities.allowModifyWorld) {
            return true;
        }

        Block var4 = this.world.getBlock(var1, var2, var3);
        if (var4.getMaterial() != Material.AIR) {
            if (var4.getMaterial().canBeBrokenIndAdventureMode()) {
                return true;
            }

            if (this.getMainHandStack() != null) {
                ItemStack var5 = this.getMainHandStack();
                if (var5.isEffectiveOn(var4) || var5.getMiningSpeedMultiplier(var4) > 1.0F) {
                    return true;
                }
            }
        }

        return false;
    }

    public boolean method_4570(int var1, int var2, int var3, int var4, ItemStack var5) {
        if (this.abilities.allowModifyWorld) {
            return true;
        } else {
            return var5 != null ? var5.hasSubTypes() : false;
        }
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

    public void copyFrom(PlayerEntity var1, boolean var2) {
        if (var2) {
            this.inventory.copy(var1.inventory);
            this.setHealth(var1.getHealth());
            this.hungerManager = var1.hungerManager;
            this.experienceLevel = var1.experienceLevel;
            this.totalExperience = var1.totalExperience;
            this.experienceProgress = var1.experienceProgress;
            this.setScore(var1.getScore());
            this.lastNetherPortalAxis = var1.lastNetherPortalAxis;
        } else if (this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.copy(var1.inventory);
            this.experienceLevel = var1.experienceLevel;
            this.totalExperience = var1.totalExperience;
            this.experienceProgress = var1.experienceProgress;
            this.setScore(var1.getScore());
        }

        this.enderChest = var1.enderChest;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_5394() {
        return true;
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

    @Override
    public World getWorld() {
        return this.world;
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

    @Override
    public ItemStack[] getArmorStacks() {
        return this.inventory.armor;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isInvisibleTo(PlayerEntity var1) {
        if (!this.isInvisible()) {
            return false;
        }

        AbstractTeam var2 = this.getScoreboardTeam();
        return var2 == null || var1 == null || var1.getScoreboardTeam() != var2 || !var2.shouldShowFriendlyInvisibles();
    }

    @Environment(EnvType.CLIENT)
    public boolean method_4577() {
        return this.method_4583(1);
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
        UUID var1 = Util.method_22398(var0.getId());
        if (var1 == null) {
            var1 = UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0.getName()).getBytes(Charsets.UTF_8));
        }

        return var1;
    }
}

