package net.minecraft.entity.living.player;

import com.google.common.base.Charsets;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.Collection;
import java.util.List;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BedBlock;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.client.render.model.PlayerModelPart;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.FishingBobberEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.MobType;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.attribute.EntityAttributeInstance;
import net.minecraft.entity.living.attribute.EntityAttributes;
import net.minecraft.entity.living.effect.StatusEffect;
import net.minecraft.entity.living.mob.MobEntity;
import net.minecraft.entity.living.mob.monster.Monster;
import net.minecraft.entity.living.mob.monster.MonsterEntity;
import net.minecraft.entity.living.mob.monster.boss.EnderDragon;
import net.minecraft.entity.living.mob.monster.boss.EnderDragonPart;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.mob.passive.animal.PigEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.entity.vehicle.MinecartEntity;
import net.minecraft.inventory.EnderChestInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.InventoryLock;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.inventory.menu.PlayerMenu;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.network.packet.s2c.play.EntityVelocityS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.source.CommandExecutor;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.ClickEvent;
import net.minecraft.text.ClickEvent__Action;
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.village.trade.Trader;

public abstract class PlayerEntity extends LivingEntity {
    public PlayerInventory inventory = new PlayerInventory(this);
    private EnderChestInventory enderchest = new EnderChestInventory();
    public InventoryMenu playerMenu;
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
    private BlockPos spawnPoint;
    private boolean respawnForced;
    private BlockPos minecartTravelStartPos;
    public PlayerAbilities abilities = new PlayerAbilities();
    public int xpLevel;
    public int xp;
    public float xpProgress;
    private int enchantmentTableSeed;
    private ItemStack itemInUse;
    private int itemUseTimer;
    protected float speed = 0.1F;
    protected float flyingSpeed = 0.02F;
    private int lastXpSoundTime;
    private final GameProfile profile;
    private boolean reducedDebugInfo = false;
    public FishingBobberEntity fishingBobber;

    public PlayerEntity(World var1, GameProfile var2) {
        super(var1);
        this.uuid = getUuid(var2);
        this.profile = var2;
        this.playerMenu = new PlayerMenu(this.inventory, !var1.isClient, this);
        this.menu = this.playerMenu;
        BlockPos var3 = var1.getSpawnPoint();
        this.setPositionAndAngles(var3.getX() + 0.5, var3.getY() + 1, var3.getZ() + 0.5, 0.0F, 0.0F);
        this.rotationOffset = 180.0F;
        this.safeOnFireTime = 20;
    }

    @Override
    protected void initAttributes() {
        super.initAttributes();
        this.getAttributes().register(EntityAttributes.ATTACK_DAMAGE).setBase(1.0);
        this.getAttribute(EntityAttributes.MOVEMENT_SPEED).setBase(0.1F);
    }

    @Override
    protected void registerSyncedData() {
        super.registerSyncedData();
        this.syncedData.register(16, (byte)0);
        this.syncedData.register(17, 0.0F);
        this.syncedData.register(18, 0);
        this.syncedData.register(10, (byte)0);
    }

    @Environment(EnvType.CLIENT)
    public ItemStack getItemInUse() {
        return this.itemInUse;
    }

    @Environment(EnvType.CLIENT)
    public int getItemUseTimer() {
        return this.itemUseTimer;
    }

    public boolean hasItemInUse() {
        return this.itemInUse != null;
    }

    public void stopUsingItem() {
        if (this.itemInUse != null) {
            this.itemInUse.stopUsing(this.world, this, this.itemUseTimer);
        }

        this.clearItemInUse();
    }

    @Environment(EnvType.CLIENT)
    public int getRemainingItemUseDuration() {
        return this.hasItemInUse() ? this.itemInUse.getUseDuration() - this.itemUseTimer : 0;
    }

    public void clearItemInUse() {
        this.itemInUse = null;
        this.itemUseTimer = 0;
        if (!this.world.isClient) {
            this.setUsingItem(false);
        }
    }

    public boolean isSwordBlocking() {
        return this.hasItemInUse() && this.itemInUse.getItem().getUseAction(this.itemInUse) == UseAction.BLOCK;
    }

    @Override
    public void tick() {
        this.noClip = this.isSpectator();
        if (this.isSpectator()) {
            this.onGround = false;
        }

        if (this.itemInUse != null) {
            ItemStack var1 = this.inventory.getSelectedItem();
            if (var1 == this.itemInUse) {
                if (this.itemUseTimer <= 25 && this.itemUseTimer % 4 == 0) {
                    this.onConsumeItem(var1, 5);
                }

                if (--this.itemUseTimer == 0 && !this.world.isClient) {
                    this.finishUsingItem();
                }
            } else {
                this.clearItemInUse();
            }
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

        super.tick();
        if (!this.world.isClient && this.menu != null && !this.menu.isValid(this)) {
            this.closeMenu();
            this.menu = this.playerMenu;
        }

        if (this.isOnFire() && this.abilities.invulnerable) {
            this.extinguish();
        }

        this.lastCapeX = this.capeX;
        this.lastCapeY = this.capeY;
        this.lastCapeZ = this.capeZ;
        double var14 = this.x - this.capeX;
        double var3 = this.y - this.capeY;
        double var5 = this.z - this.capeZ;
        double var7 = 10.0;
        if (var14 > var7) {
            this.lastCapeX = this.capeX = this.x;
        }

        if (var5 > var7) {
            this.lastCapeZ = this.capeZ = this.z;
        }

        if (var3 > var7) {
            this.lastCapeY = this.capeY = this.y;
        }

        if (var14 < -var7) {
            this.lastCapeX = this.capeX = this.x;
        }

        if (var5 < -var7) {
            this.lastCapeZ = this.capeZ = this.z;
        }

        if (var3 < -var7) {
            this.lastCapeY = this.capeY = this.y;
        }

        this.capeX += var14 * 0.25;
        this.capeZ += var5 * 0.25;
        this.capeY += var3 * 0.25;
        if (this.vehicle == null) {
            this.minecartTravelStartPos = null;
        }

        if (!this.world.isClient) {
            this.hungerManager.tick(this);
            this.incrementStat(Stats.MINUTES_PLAYED);
            if (this.isAlive()) {
                this.incrementStat(Stats.TIME_SINCE_DEATH);
            }
        }

        int var9 = 29999999;
        double var10 = MathHelper.clamp(this.x, -2.9999999E7, 2.9999999E7);
        double var12 = MathHelper.clamp(this.z, -2.9999999E7, 2.9999999E7);
        if (var10 != this.x || var12 != this.z) {
            this.setPosition(var10, this.y, var12);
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
    public int getPortalCooldown() {
        return 10;
    }

    @Override
    public void playSound(String var1, float var2, float var3) {
        this.world.playSound(this, var1, var2, var3);
    }

    protected void onConsumeItem(ItemStack var1, int var2) {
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
                if (var1.hasCustomData()) {
                    this.world
                        .addParticle(
                            ParticleType.ITEM_CRACK, var7.x, var7.y, var7.z, var4.x, var4.y + 0.05, var4.z, Item.getId(var1.getItem()), var1.getMetadata()
                        );
                } else {
                    this.world.addParticle(ParticleType.ITEM_CRACK, var7.x, var7.y, var7.z, var4.x, var4.y + 0.05, var4.z, Item.getId(var1.getItem()));
                }
            }

            this.playSound("random.eat", 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    protected void finishUsingItem() {
        if (this.itemInUse != null) {
            this.onConsumeItem(this.itemInUse, 16);
            int var1 = this.itemInUse.size;
            ItemStack var2 = this.itemInUse.finishUsing(this.world, this);
            if (var2 != this.itemInUse || var2 != null && var2.size != var1) {
                this.inventory.items[this.inventory.selectedSlot] = var2;
                if (var2.size == 0) {
                    this.inventory.items[this.inventory.selectedSlot] = null;
                }
            }

            this.clearItemInUse();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte var1) {
        if (var1 == 9) {
            this.finishUsingItem();
        } else if (var1 == 23) {
            this.reducedDebugInfo = false;
        } else if (var1 == 22) {
            this.reducedDebugInfo = true;
        } else {
            super.doEvent(var1);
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
        if (!this.world.isClient && this.isSneaking()) {
            this.startRiding(null);
            this.setSneaking(false);
        } else {
            double var1 = this.x;
            double var3 = this.y;
            double var5 = this.z;
            float var7 = this.yaw;
            float var8 = this.pitch;
            super.rideTick();
            this.lastBob = this.bob;
            this.bob = 0.0F;
            this.tickRidingRelatedStats(this.x - var1, this.y - var3, this.z - var5);
            if (this.vehicle instanceof PigEntity) {
                this.pitch = var8;
                this.yaw = var7;
                this.bodyYaw = ((PigEntity)this.vehicle).bodyYaw;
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
        EntityAttributeInstance var1 = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (!this.world.isClient) {
            var1.setBase(this.abilities.getWalkSpeed());
        }

        this.flyingSpeed = this.flyingSpeed;
        if (this.isSprinting()) {
            this.flyingSpeed = (float)(this.flyingSpeed + this.flyingSpeed * 0.3);
        }

        this.setSpeed((float)var1.get());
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

        this.bob = this.bob + (var2 - this.bob) * 0.4F;
        this.tilt = this.tilt + (var3 - this.tilt) * 0.8F;
        if (this.getHealth() > 0.0F && !this.isSpectator()) {
            Box var4 = null;
            if (this.vehicle != null && !this.vehicle.removed) {
                var4 = this.getShape().union(this.vehicle.getShape()).grown(1.0, 0.0, 1.0);
            } else {
                var4 = this.getShape().grown(1.0, 0.5, 1.0);
            }

            List var5 = this.world.getEntities(this, var4);

            for (int var6 = 0; var6 < var5.size(); var6++) {
                Entity var7 = (Entity)var5.get(var6);
                if (!var7.removed) {
                    this.onEntityCollision(var7);
                }
            }
        }
    }

    private void onEntityCollision(Entity var1) {
        var1.onPlayerCollision(this);
    }

    public int getScore() {
        return this.syncedData.getInt(18);
    }

    public void setScore(int var1) {
        this.syncedData.update(18, var1);
    }

    public void addToScore(int var1) {
        int var2 = this.getScore();
        this.syncedData.update(18, var2 + var1);
    }

    @Override
    public void die(DamageSource var1) {
        super.die(var1);
        this.setSize(0.2F, 0.2F);
        this.setPosition(this.x, this.y, this.z);
        this.velocityY = 0.1F;
        if (this.getName().equals("Notch")) {
            this.dropItem(new ItemStack(Items.APPLE, 1), true, false);
        }

        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        if (var1 != null) {
            this.velocityX = -MathHelper.cos((this.damagedSwingDir + this.yaw) * (float) Math.PI / 180.0F) * 0.1F;
            this.velocityZ = -MathHelper.sin((this.damagedSwingDir + this.yaw) * (float) Math.PI / 180.0F) * 0.1F;
        } else {
            this.velocityX = this.velocityZ = 0.0;
        }

        this.incrementStat(Stats.DEATHS);
        this.clearStat(Stats.TIME_SINCE_DEATH);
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
    public void takeKillScore(Entity var1, int var2) {
        this.addToScore(var2);
        Collection var3 = this.getScoreboard().getObjectives(ScoreboardCriterion.TOTAL_KILL_COUNT);
        if (var1 instanceof PlayerEntity) {
            this.incrementStat(Stats.PLAYERS_KILLED);
            var3.addAll(this.getScoreboard().getObjectives(ScoreboardCriterion.PLAYER_KILL_COUNT));
            var3.addAll(this.handleTeamKill(var1));
        } else {
            this.incrementStat(Stats.MOBS_KILLED);
        }

        for (ScoreboardObjective var5 : var3) {
            ScoreboardScore var6 = this.getScoreboard().getScore(this.getName(), var5);
            var6.increment();
        }
    }

    private Collection handleTeamKill(Entity var1) {
        Team var2 = this.getScoreboard().getTeamOfMember(this.getName());
        if (var2 != null) {
            int var3 = var2.getColor().getId();
            if (var3 >= 0 && var3 < ScoreboardCriterion.KILLED_BY_TEAM_BY_COLOR.length) {
                for (ScoreboardObjective var5 : this.getScoreboard().getObjectives(ScoreboardCriterion.KILLED_BY_TEAM_BY_COLOR[var3])) {
                    ScoreboardScore var6 = this.getScoreboard().getScore(var1.getName(), var5);
                    var6.increment();
                }
            }
        }

        Team var7 = this.getScoreboard().getTeamOfMember(var1.getName());
        if (var7 != null) {
            int var8 = var7.getColor().getId();
            if (var8 >= 0 && var8 < ScoreboardCriterion.TEAM_KILL_BY_COLOR.length) {
                return this.getScoreboard().getObjectives(ScoreboardCriterion.TEAM_KILL_BY_COLOR[var8]);
            }
        }

        return Lists.newArrayList();
    }

    public ItemEntity dropItem(boolean var1) {
        return this.dropItem(
            this.inventory
                .removeItem(this.inventory.selectedSlot, var1 && this.inventory.getSelectedItem() != null ? this.inventory.getSelectedItem().size : 1),
            false,
            true
        );
    }

    public ItemEntity dropItem(ItemStack var1, boolean var2) {
        return this.dropItem(var1, false, false);
    }

    public ItemEntity dropItem(ItemStack var1, boolean var2, boolean var3) {
        if (var1 == null) {
            return null;
        }

        if (var1.size == 0) {
            return null;
        }

        double var4 = this.y - 0.3F + this.getEyeHeight();
        ItemEntity var6 = new ItemEntity(this.world, this.x, var4, this.z, var1);
        var6.setPickUpDelay(40);
        if (var3) {
            var6.setThrower(this.getName());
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

        this.spawnItem(var6);
        if (var3) {
            this.incrementStat(Stats.DROPS);
        }

        return var6;
    }

    protected void spawnItem(ItemEntity var1) {
        this.world.addEntity(var1);
    }

    public float getMiningSpeed(Block var1) {
        float var2 = this.inventory.getMiningSpeed(var1);
        if (var2 > 1.0F) {
            int var3 = EnchantmentHelper.getEfficiencyLevel(this);
            ItemStack var4 = this.inventory.getSelectedItem();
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

        if (this.isSubmergedIn(Material.WATER) && !EnchantmentHelper.getAquaAffinityLevel(this)) {
            var2 /= 5.0F;
        }

        if (!this.onGround) {
            var2 /= 5.0F;
        }

        return var2;
    }

    public boolean canMineBlock(Block var1) {
        return this.inventory.canMineBlock(var1);
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        this.uuid = getUuid(this.profile);
        NbtList var2 = var1.getList("Inventory", 10);
        this.inventory.readNbt(var2);
        this.inventory.selectedSlot = var1.getInt("SelectedItemSlot");
        this.sleeping = var1.getBoolean("Sleeping");
        this.sleepingTime = var1.getShort("SleepTimer");
        this.xpProgress = var1.getFloat("XpP");
        this.xpLevel = var1.getInt("XpLevel");
        this.xp = var1.getInt("XpTotal");
        this.enchantmentTableSeed = var1.getInt("XpSeed");
        if (this.enchantmentTableSeed == 0) {
            this.enchantmentTableSeed = this.random.nextInt();
        }

        this.setScore(var1.getInt("Score"));
        if (this.sleeping) {
            this.sleepingPos = new BlockPos(this);
            this.wakeUp(true, true, false);
        }

        if (var1.contains("SpawnX", 99) && var1.contains("SpawnY", 99) && var1.contains("SpawnZ", 99)) {
            this.spawnPoint = new BlockPos(var1.getInt("SpawnX"), var1.getInt("SpawnY"), var1.getInt("SpawnZ"));
            this.respawnForced = var1.getBoolean("SpawnForced");
        }

        this.hungerManager.readNbt(var1);
        this.abilities.readNbt(var1);
        if (var1.contains("EnderItems", 9)) {
            NbtList var3 = var1.getList("EnderItems", 10);
            this.enderchest.readNbt(var3);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.put("Inventory", this.inventory.writeNbt(new NbtList()));
        var1.putInt("SelectedItemSlot", this.inventory.selectedSlot);
        var1.putBoolean("Sleeping", this.sleeping);
        var1.putShort("SleepTimer", (short)this.sleepingTime);
        var1.putFloat("XpP", this.xpProgress);
        var1.putInt("XpLevel", this.xpLevel);
        var1.putInt("XpTotal", this.xp);
        var1.putInt("XpSeed", this.enchantmentTableSeed);
        var1.putInt("Score", this.getScore());
        if (this.spawnPoint != null) {
            var1.putInt("SpawnX", this.spawnPoint.getX());
            var1.putInt("SpawnY", this.spawnPoint.getY());
            var1.putInt("SpawnZ", this.spawnPoint.getZ());
            var1.putBoolean("SpawnForced", this.respawnForced);
        }

        this.hungerManager.writeNbt(var1);
        this.abilities.writeNbt(var1);
        var1.put("EnderItems", this.enderchest.toNbt());
        ItemStack var2 = this.inventory.getSelectedItem();
        if (var2 != null && var2.getItem() != null) {
            var1.put("SelectedItem", var2.writeNbt(new NbtCompound()));
        }
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
            return false;
        }

        if (this.abilities.invulnerable && !var1.isOutOfWorld()) {
            return false;
        }

        this.farFromPlayerTicks = 0;
        if (this.getHealth() <= 0.0F) {
            return false;
        }

        if (this.isSleeping() && !this.world.isClient) {
            this.wakeUp(true, true, false);
        }

        if (var1.isScaledWithDifficulty()) {
            if (this.world.getDifficulty() == Difficulty.PEACEFUL) {
                var2 = 0.0F;
            }

            if (this.world.getDifficulty() == Difficulty.EASY) {
                var2 = var2 / 2.0F + 1.0F;
            }

            if (this.world.getDifficulty() == Difficulty.HARD) {
                var2 = var2 * 3.0F / 2.0F;
            }
        }

        if (var2 == 0.0F) {
            return false;
        }

        Entity var3 = var1.getAttacker();
        if (var3 instanceof ArrowEntity && ((ArrowEntity)var3).shooter != null) {
            var3 = ((ArrowEntity)var3).shooter;
        }

        return super.takeDamage(var1, var2);
    }

    public boolean canAttack(PlayerEntity var1) {
        AbstractTeam var2 = this.getScoreboardTeam();
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var2 == null) {
            return true;
        } else {
            return !var2.isAlliedTo(var3) ? true : var2.allowFriendlyFire();
        }
    }

    @Override
    protected void damageArmor(float var1) {
        this.inventory.damageArmor(var1);
    }

    @Override
    public int getArmorProtection() {
        return this.inventory.getArmorProtection();
    }

    public float getArmorEquippedRatio() {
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
        if (!this.isInvulnerable(var1)) {
            if (!var1.bypassesArmor() && this.isSwordBlocking() && var2 > 0.0F) {
                var2 = (1.0F + var2) * 0.5F;
            }

            var2 = this.getDamageAfterArmor(var1, var2);
            var2 = this.getDamageAfterEffectsAndEnchantments(var1, var2);
            float var3 = var2;
            var2 = Math.max(var2 - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (var3 - var2));
            if (var2 != 0.0F) {
                this.addFatigue(var1.getExhaustion());
                float var4 = this.getHealth();
                this.setHealth(this.getHealth() - var2);
                this.getDamageTracker().recordDamage(var1, var4, var2);
                if (var2 < 3.4028235E37F) {
                    this.incrementStat(Stats.DAMAGE_TAKEN, Math.round(var2 * 10.0F));
                }
            }
        }
    }

    public void openSignEditor(SignBlockEntity var1) {
    }

    public void openCommandBlockMenu(CommandExecutor var1) {
    }

    public void openTraderMenu(Trader var1) {
    }

    public void openChestMenu(Inventory var1) {
    }

    public void openHorseMenu(HorseBaseEntity var1, Inventory var2) {
    }

    public void openMenu(MenuProvider var1) {
    }

    public void openEditBookScreen(ItemStack var1) {
    }

    public boolean interact(Entity var1) {
        if (this.isSpectator()) {
            if (var1 instanceof Inventory) {
                this.openChestMenu((Inventory)var1);
            }

            return false;
        } else {
            ItemStack var2 = this.getItemInHand();
            ItemStack var3 = var2 != null ? var2.copy() : null;
            if (!var1.interact(this)) {
                if (var2 != null && var1 instanceof LivingEntity) {
                    if (this.abilities.creativeMode) {
                        var2 = var3;
                    }

                    if (var2.interact(this, (LivingEntity)var1)) {
                        if (var2.size <= 0 && !this.abilities.creativeMode) {
                            this.clearItemInHand();
                        }

                        return true;
                    }
                }

                return false;
            } else {
                if (var2 != null && var2 == this.getItemInHand()) {
                    if (var2.size <= 0 && !this.abilities.creativeMode) {
                        this.clearItemInHand();
                    } else if (var2.size < var3.size && this.abilities.creativeMode) {
                        var2.size = var3.size;
                    }
                }

                return true;
            }
        }
    }

    public ItemStack getItemInHand() {
        return this.inventory.getSelectedItem();
    }

    public void clearItemInHand() {
        this.inventory.setItem(this.inventory.selectedSlot, null);
    }

    @Override
    public double getRideHeight() {
        return -0.35;
    }

    public void attack(Entity var1) {
        if (var1.canBePunched()) {
            if (!var1.onPunched(this)) {
                float var2 = (float)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
                int var3 = 0;
                float var4 = 0.0F;
                if (var1 instanceof LivingEntity) {
                    var4 = EnchantmentHelper.modifyDamage(this.getDisplayItemInHand(), ((LivingEntity)var1).getMobType());
                } else {
                    var4 = EnchantmentHelper.modifyDamage(this.getDisplayItemInHand(), MobType.UNDEFINED);
                }

                var3 += EnchantmentHelper.getKnockbackLevel(this);
                if (this.isSprinting()) {
                    var3++;
                }

                if (var2 > 0.0F || var4 > 0.0F) {
                    boolean var5 = this.fallDistance > 0.0F
                        && !this.onGround
                        && !this.isClimbing()
                        && !this.isInWater()
                        && !this.hasStatusEffect(StatusEffect.BLINDNESS)
                        && this.vehicle == null
                        && var1 instanceof LivingEntity;
                    if (var5 && var2 > 0.0F) {
                        var2 *= 1.5F;
                    }

                    var2 += var4;
                    boolean var6 = false;
                    int var7 = EnchantmentHelper.getFireAspectLevel(this);
                    if (var1 instanceof LivingEntity && var7 > 0 && !var1.isOnFire()) {
                        var6 = true;
                        var1.setOnFireFor(1);
                    }

                    double var8 = var1.velocityX;
                    double var10 = var1.velocityY;
                    double var12 = var1.velocityZ;
                    boolean var14 = var1.takeDamage(DamageSource.player(this), var2);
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

                        if (var1 instanceof ServerPlayerEntity && var1.damaged) {
                            ((ServerPlayerEntity)var1).networkHandler.sendPacket(new EntityVelocityS2CPacket(var1));
                            var1.damaged = false;
                            var1.velocityX = var8;
                            var1.velocityY = var10;
                            var1.velocityZ = var12;
                        }

                        if (var5) {
                            this.addCritParticles(var1);
                        }

                        if (var4 > 0.0F) {
                            this.addEnchantedCritParticles(var1);
                        }

                        if (var2 >= 18.0F) {
                            this.incrementStat(Achievements.DEAL_OVERKILL_DAMAGE);
                        }

                        this.setLastAttackedMob(var1);
                        if (var1 instanceof LivingEntity) {
                            EnchantmentHelper.applyProtectionWildcard((LivingEntity)var1, this);
                        }

                        EnchantmentHelper.applyDamageWildcard(this, var1);
                        ItemStack var15 = this.getItemInHand();
                        Entity var16 = var1;
                        if (var1 instanceof EnderDragonPart) {
                            EnderDragon var17 = ((EnderDragonPart)var1).dragon;
                            if (var17 instanceof LivingEntity) {
                                var16 = (LivingEntity)var17;
                            }
                        }

                        if (var15 != null && var16 instanceof LivingEntity) {
                            var15.attack((LivingEntity)var16, this);
                            if (var15.size <= 0) {
                                this.clearItemInHand();
                            }
                        }

                        if (var1 instanceof LivingEntity) {
                            this.incrementStat(Stats.DAMAGE_DEALT, Math.round(var2 * 10.0F));
                            if (var7 > 0) {
                                var1.setOnFireFor(var7 * 4);
                            }
                        }

                        this.addFatigue(0.3F);
                    } else if (var6) {
                        var1.extinguish();
                    }
                }
            }
        }
    }

    public void addCritParticles(Entity var1) {
    }

    public void addEnchantedCritParticles(Entity var1) {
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

    @Environment(EnvType.CLIENT)
    public boolean isLocal() {
        return false;
    }

    public GameProfile getGameProfile() {
        return this.profile;
    }

    public PlayerEntity__SleepAllowedStatus trySleep(BlockPos var1) {
        if (!this.world.isClient) {
            if (this.isSleeping() || !this.isAlive()) {
                return PlayerEntity__SleepAllowedStatus.OTHER_PROBLEM;
            }

            if (!this.world.dimension.isNatural()) {
                return PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_HERE;
            }

            if (this.world.isSunny()) {
                return PlayerEntity__SleepAllowedStatus.NOT_POSSIBLE_NOW;
            }

            if (Math.abs(this.x - var1.getX()) > 3.0 || Math.abs(this.y - var1.getY()) > 2.0 || Math.abs(this.z - var1.getZ()) > 3.0) {
                return PlayerEntity__SleepAllowedStatus.TOO_FAR_AWAY;
            }

            double var2 = 8.0;
            double var4 = 5.0;
            List var6 = this.world
                .getEntitiesOfType(
                    MonsterEntity.class,
                    new Box(var1.getX() - var2, var1.getY() - var4, var1.getZ() - var2, var1.getX() + var2, var1.getY() + var4, var1.getZ() + var2)
                );
            if (!var6.isEmpty()) {
                return PlayerEntity__SleepAllowedStatus.NOT_SAFE;
            }
        }

        if (this.isRiding()) {
            this.startRiding(null);
        }

        this.setSize(0.2F, 0.2F);
        if (this.world.isChunkLoaded(var1)) {
            Direction var7 = (Direction)this.world.getBlockState(var1).get(HorizontalFacingBlock.FACING);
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

            this.setSleepingCameraOffset(var7);
            this.setPosition(var1.getX() + var3, var1.getY() + 0.6875F, var1.getZ() + var8);
        } else {
            this.setPosition(var1.getX() + 0.5F, var1.getY() + 0.6875F, var1.getZ() + 0.5F);
        }

        this.sleeping = true;
        this.sleepingTime = 0;
        this.sleepingPos = var1;
        this.velocityX = this.velocityZ = this.velocityY = 0.0;
        if (!this.world.isClient) {
            this.world.updatePlayersSleepingStatus();
        }

        return PlayerEntity__SleepAllowedStatus.OK;
    }

    private void setSleepingCameraOffset(Direction var1) {
        this.sleepingCameraOffsetX = 0.0F;
        this.sleepingCameraOffsetZ = 0.0F;
        switch (var1) {
            case SOUTH:
                this.sleepingCameraOffsetZ = -1.8F;
                break;
            case NORTH:
                this.sleepingCameraOffsetZ = 1.8F;
                break;
            case WEST:
                this.sleepingCameraOffsetX = 1.8F;
                break;
            case EAST:
                this.sleepingCameraOffsetX = -1.8F;
        }
    }

    public void wakeUp(boolean var1, boolean var2, boolean var3) {
        this.setSize(0.6F, 1.8F);
        BlockState var4 = this.world.getBlockState(this.sleepingPos);
        if (this.sleepingPos != null && var4.getBlock() == Blocks.BED) {
            this.world.setBlockState(this.sleepingPos, var4.set(BedBlock.OCCUPIED, false), 4);
            BlockPos var5 = BedBlock.getSpawnPoint(this.world, this.sleepingPos, 0);
            if (var5 == null) {
                var5 = this.sleepingPos.up();
            }

            this.setPosition(var5.getX() + 0.5F, var5.getY() + 0.1F, var5.getZ() + 0.5F);
        }

        this.sleeping = false;
        if (!this.world.isClient && var2) {
            this.world.updatePlayersSleepingStatus();
        }

        this.sleepingTime = var1 ? 0 : 100;
        if (var3) {
            this.setSpawnPoint(this.sleepingPos, false);
        }
    }

    private boolean checkSleepingPosition() {
        return this.world.getBlockState(this.sleepingPos).getBlock() == Blocks.BED;
    }

    public static BlockPos loadSpawnPoint(World var0, BlockPos var1, boolean var2) {
        if (var0.getBlockState(var1).getBlock() != Blocks.BED) {
            if (!var2) {
                return null;
            }

            Material var3 = var0.getBlockState(var1).getBlock().getMaterial();
            Material var4 = var0.getBlockState(var1.up()).getBlock().getMaterial();
            boolean var5 = !var3.isSolid() && !var3.isLiquid();
            boolean var6 = !var4.isSolid() && !var4.isLiquid();
            return var5 && var6 ? var1 : null;
        } else {
            return BedBlock.getSpawnPoint(var0, var1, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getSleepingCameraAngle() {
        if (this.sleepingPos != null) {
            Direction var1 = (Direction)this.world.getBlockState(this.sleepingPos).get(HorizontalFacingBlock.FACING);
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
        return this.sleeping;
    }

    public boolean isSleepingLongEnough() {
        return this.sleeping && this.sleepingTime >= 100;
    }

    @Environment(EnvType.CLIENT)
    public int getSleepingTime() {
        return this.sleepingTime;
    }

    public void addMessage(Text var1) {
    }

    public BlockPos getSpawnPoint() {
        return this.spawnPoint;
    }

    public boolean isRespawnForced() {
        return this.respawnForced;
    }

    public void setSpawnPoint(BlockPos var1, boolean var2) {
        if (var1 != null) {
            this.spawnPoint = var1;
            this.respawnForced = var2;
        } else {
            this.spawnPoint = null;
            this.respawnForced = false;
        }
    }

    public void incrementStat(Stat var1) {
        this.incrementStat(var1, 1);
    }

    public void incrementStat(Stat var1, int var2) {
    }

    public void clearStat(Stat var1) {
    }

    @Override
    public void jump() {
        super.jump();
        this.incrementStat(Stats.JUMPS);
        if (this.isSprinting()) {
            this.addFatigue(0.8F);
        } else {
            this.addFatigue(0.2F);
        }
    }

    @Override
    public void moveRelative(float var1, float var2) {
        double var3 = this.x;
        double var5 = this.y;
        double var7 = this.z;
        if (this.abilities.flying && this.vehicle == null) {
            double var9 = this.velocityY;
            float var11 = this.flyingSpeed;
            this.flyingSpeed = this.abilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
            super.moveRelative(var1, var2);
            this.velocityY = var9 * 0.6;
            this.flyingSpeed = var11;
        } else {
            super.moveRelative(var1, var2);
        }

        this.tickNonRidingMovementRelatedStats(this.x - var3, this.y - var5, this.z - var7);
    }

    @Override
    public float getSpeed() {
        return (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
    }

    public void tickNonRidingMovementRelatedStats(double var1, double var3, double var5) {
        if (this.vehicle == null) {
            if (this.isSubmergedIn(Material.WATER)) {
                int var7 = Math.round(MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
                if (var7 > 0) {
                    this.incrementStat(Stats.CM_DIVEN, var7);
                    this.addFatigue(0.015F * var7 * 0.01F);
                }
            } else if (this.isInWater()) {
                int var8 = Math.round(MathHelper.sqrt(var1 * var1 + var5 * var5) * 100.0F);
                if (var8 > 0) {
                    this.incrementStat(Stats.CM_SWUM, var8);
                    this.addFatigue(0.015F * var8 * 0.01F);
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
                        this.incrementStat(Stats.SPRINT_ONE_CM, var9);
                        this.addFatigue(0.099999994F * var9 * 0.01F);
                    } else {
                        if (this.isSneaking()) {
                            this.incrementStat(Stats.CROUCH_ONE_CM, var9);
                        }

                        this.addFatigue(0.01F * var9 * 0.01F);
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

    private void tickRidingRelatedStats(double var1, double var3, double var5) {
        if (this.vehicle != null) {
            int var7 = Math.round(MathHelper.sqrt(var1 * var1 + var3 * var3 + var5 * var5) * 100.0F);
            if (var7 > 0) {
                if (this.vehicle instanceof MinecartEntity) {
                    this.incrementStat(Stats.CM_MINECART, var7);
                    if (this.minecartTravelStartPos == null) {
                        this.minecartTravelStartPos = new BlockPos(this);
                    } else if (this.minecartTravelStartPos.squaredDistanceTo(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                        >= 1000000.0) {
                        this.incrementStat(Achievements.TRAVEL_KILOMETER_BY_MINECART);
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
    public void takeFallDamage(float var1, float var2) {
        if (!this.abilities.canFly) {
            if (var1 >= 2.0F) {
                this.incrementStat(Stats.CM_FALLEN, (int)Math.round(var1 * 100.0));
            }

            super.takeFallDamage(var1, var2);
        }
    }

    @Override
    protected void doSplashEffect() {
        if (!this.isSpectator()) {
            super.doSplashEffect();
        }
    }

    @Override
    protected String getFallSound(int var1) {
        return var1 > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
    }

    @Override
    public void onKill(LivingEntity var1) {
        if (var1 instanceof Monster) {
            this.incrementStat(Achievements.KILL_ENEMY);
        }

        Entities__SpawnEggData var2 = (Entities__SpawnEggData)Entities.SPAWN_EGG_DATA.get(Entities.getId(var1));
        if (var2 != null) {
            this.incrementStat(var2.killEntityStat);
        }
    }

    @Override
    public void onCobwebCollision() {
        if (!this.abilities.flying) {
            super.onCobwebCollision();
        }
    }

    @Override
    public ItemStack getArmor(int var1) {
        return this.inventory.getArmor(var1);
    }

    public void increaseXp(int var1) {
        this.addToScore(var1);
        int var2 = Integer.MAX_VALUE - this.xp;
        if (var1 > var2) {
            var1 = var2;
        }

        this.xpProgress = this.xpProgress + (float)var1 / this.getNextLevelExperience();

        for (this.xp += var1; this.xpProgress >= 1.0F; this.xpProgress = this.xpProgress / this.getNextLevelExperience()) {
            this.xpProgress = (this.xpProgress - 1.0F) * this.getNextLevelExperience();
            this.addXp(1);
        }
    }

    public int getEnchantingSeed() {
        return this.enchantmentTableSeed;
    }

    public void applyEnchantmentCosts(int var1) {
        this.xpLevel -= var1;
        if (this.xpLevel < 0) {
            this.xpLevel = 0;
            this.xpProgress = 0.0F;
            this.xp = 0;
        }

        this.enchantmentTableSeed = this.random.nextInt();
    }

    public void addXp(int var1) {
        this.xpLevel += var1;
        if (this.xpLevel < 0) {
            this.xpLevel = 0;
            this.xpProgress = 0.0F;
            this.xp = 0;
        }

        if (var1 > 0 && this.xpLevel % 5 == 0 && this.lastXpSoundTime < this.ticks - 100.0F) {
            float var2 = this.xpLevel > 30 ? 1.0F : this.xpLevel / 30.0F;
            this.world.playSound((Entity)this, "random.levelup", var2 * 0.75F, 1.0F);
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

    public void addFatigue(float var1) {
        if (!this.abilities.invulnerable) {
            if (!this.world.isClient) {
                this.hungerManager.addExhaustion(var1);
            }
        }
    }

    public HungerManager getHungerManager() {
        return this.hungerManager;
    }

    public boolean canEat(boolean var1) {
        return (var1 || this.hungerManager.needsFood()) && !this.abilities.invulnerable;
    }

    public boolean needsHealing() {
        return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
    }

    public void setItemInUse(ItemStack var1, int var2) {
        if (var1 != this.itemInUse) {
            this.itemInUse = var1;
            this.itemUseTimer = var2;
            if (!this.world.isClient) {
                this.setUsingItem(true);
            }
        }
    }

    public boolean canModifyWorld() {
        return this.abilities.canModifyWorld;
    }

    public boolean canUseItemOn(BlockPos var1, Direction var2, ItemStack var3) {
        if (this.abilities.canModifyWorld) {
            return true;
        }

        if (var3 == null) {
            return false;
        }

        BlockPos var4 = var1.offset(var2.getOpposite());
        Block var5 = this.world.getBlockState(var4).getBlock();
        return var3.hasPlaceOnBlockOverride(var5) || var3.canUseOnBlockInAdventureMode();
    }

    @Override
    protected int getXpDrop(PlayerEntity var1) {
        if (this.world.getGameRules().getBoolean("keepInventory")) {
            return 0;
        }

        int var2 = this.xpLevel * 7;
        return var2 > 100 ? 100 : var2;
    }

    @Override
    protected boolean shouldDropXp() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldShowNameTag() {
        return true;
    }

    public void copyFrom(PlayerEntity var1, boolean var2) {
        if (var2) {
            this.inventory.copy(var1.inventory);
            this.setHealth(var1.getHealth());
            this.hungerManager = var1.hungerManager;
            this.xpLevel = var1.xpLevel;
            this.xp = var1.xp;
            this.xpProgress = var1.xpProgress;
            this.setScore(var1.getScore());
            this.lastPortalPos = var1.lastPortalPos;
            this.lastPortalOffset = var1.lastPortalOffset;
            this.lastPortalFacing = var1.lastPortalFacing;
        } else if (this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.copy(var1.inventory);
            this.xpLevel = var1.xpLevel;
            this.xp = var1.xp;
            this.xpProgress = var1.xpProgress;
            this.setScore(var1.getScore());
        }

        this.enchantmentTableSeed = var1.enchantmentTableSeed;
        this.enderchest = var1.enderchest;
        this.getSyncedData().update(10, var1.getSyncedData().getByte(10));
    }

    @Override
    protected boolean makesSteps() {
        return !this.abilities.flying;
    }

    public void syncAbilities() {
    }

    public void setGameMode(WorldSettings__GameMode var1) {
    }

    @Override
    public String getName() {
        return this.profile.getName();
    }

    public EnderChestInventory getEnderChestInventory() {
        return this.enderchest;
    }

    @Override
    public ItemStack getEquipment(int var1) {
        return var1 == 0 ? this.inventory.getSelectedItem() : this.inventory.armor[var1 - 1];
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.inventory.getSelectedItem();
    }

    @Override
    public void setEquipment(int var1, ItemStack var2) {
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
        return var2 == null || var1 == null || var1.getScoreboardTeam() != var2 || !var2.showFriendlyInvisibles();
    }

    @Override
    public ItemStack[] getEquipment() {
        return this.inventory.armor;
    }

    @Override
    public boolean hasLiquidCollision() {
        return !this.abilities.flying;
    }

    public Scoreboard getScoreboard() {
        return this.world.getScoreboard();
    }

    @Override
    public AbstractTeam getScoreboardTeam() {
        return this.getScoreboard().getTeamOfMember(this.getName());
    }

    @Override
    public Text getDisplayName() {
        LiteralText var1 = new LiteralText(Team.getMemberDisplayName(this.getScoreboardTeam(), this.getName()));
        var1.getStyle().setClickEvent(new ClickEvent(ClickEvent__Action.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
        var1.getStyle().setHoverEvent(this.getHoverEvent());
        var1.getStyle().setInsertion(this.getName());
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

        this.getSyncedData().update(17, var1);
    }

    @Override
    public float getAbsorption() {
        return this.getSyncedData().getFloat(17);
    }

    public static UUID getUuid(GameProfile var0) {
        UUID var1 = var0.getId();
        if (var1 == null) {
            var1 = getUuidForOffline(var0.getName());
        }

        return var1;
    }

    public static UUID getUuidForOffline(String var0) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + var0).getBytes(Charsets.UTF_8));
    }

    public boolean canUnlockInventory(InventoryLock var1) {
        if (var1.isEmpty()) {
            return true;
        }

        ItemStack var2 = this.getItemInHand();
        return var2 != null && var2.hasCustomHoverName() ? var2.getHoverName().equals(var1.getKey()) : false;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return MinecraftServer.getInstance().worlds[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    @Environment(EnvType.CLIENT)
    public boolean isModelPartVisible(PlayerModelPart var1) {
        return (this.getSyncedData().getByte(10) & var1.getFlag()) == var1.getFlag();
    }

    @Override
    public boolean replaceItem(int var1, ItemStack var2) {
        if (var1 >= 0 && var1 < this.inventory.items.length) {
            this.inventory.setItem(var1, var2);
            return true;
        }

        int var3 = var1 - 100;
        if (var3 >= 0 && var3 < this.inventory.armor.length) {
            int var5 = var3 + 1;
            if (var2 != null && var2.getItem() != null) {
                if (var2.getItem() instanceof ArmorItem) {
                    if (MobEntity.getEquipmentSlot(var2) != var5) {
                        return false;
                    }
                } else if (var5 != 4 || var2.getItem() != Items.SKULL && !(var2.getItem() instanceof BlockItem)) {
                    return false;
                }
            }

            this.inventory.setItem(var3 + this.inventory.items.length, var2);
            return true;
        } else {
            int var4 = var1 - 200;
            if (var4 >= 0 && var4 < this.enderchest.getSize()) {
                this.enderchest.setItem(var4, var2);
                return true;
            } else {
                return false;
            }
        }
    }

    @Environment(EnvType.CLIENT)
    public boolean hasReducedDebugInfo() {
        return this.reducedDebugInfo;
    }

    @Environment(EnvType.CLIENT)
    public void setReducedDebugInfo(boolean var1) {
        this.reducedDebugInfo = var1;
    }
}

