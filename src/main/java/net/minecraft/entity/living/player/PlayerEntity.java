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
import net.minecraft.text.LiteralText;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.Difficulty;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings;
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

    public PlayerEntity(World world, GameProfile gameProfile) {
        super(world);
        this.uuid = getUuid(gameProfile);
        this.profile = gameProfile;
        this.playerMenu = new PlayerMenu(this.inventory, !world.isClient, this);
        this.menu = this.playerMenu;
        BlockPos blockPos = world.getSpawnPoint();
        this.setPositionAndAngles(blockPos.getX() + 0.5, blockPos.getY() + 1, blockPos.getZ() + 0.5, 0.0F, 0.0F);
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
            ItemStack itemStack = this.inventory.getSelectedItem();
            if (itemStack == this.itemInUse) {
                if (this.itemUseTimer <= 25 && this.itemUseTimer % 4 == 0) {
                    this.onConsumeItem(itemStack, 5);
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
        double d = this.x - this.capeX;
        double e = this.y - this.capeY;
        double f = this.z - this.capeZ;
        double g = 10.0;
        if (d > g) {
            this.lastCapeX = this.capeX = this.x;
        }

        if (f > g) {
            this.lastCapeZ = this.capeZ = this.z;
        }

        if (e > g) {
            this.lastCapeY = this.capeY = this.y;
        }

        if (d < -g) {
            this.lastCapeX = this.capeX = this.x;
        }

        if (f < -g) {
            this.lastCapeZ = this.capeZ = this.z;
        }

        if (e < -g) {
            this.lastCapeY = this.capeY = this.y;
        }

        this.capeX += d * 0.25;
        this.capeZ += f * 0.25;
        this.capeY += e * 0.25;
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

        int i = 29999999;
        double h = MathHelper.clamp(this.x, -2.9999999E7, 2.9999999E7);
        double j = MathHelper.clamp(this.z, -2.9999999E7, 2.9999999E7);
        if (h != this.x || j != this.z) {
            this.setPosition(h, this.y, j);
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
    public void playSound(String string, float f, float g) {
        this.world.playSound(this, string, f, g);
    }

    protected void onConsumeItem(ItemStack itemStack, int i) {
        if (itemStack.getUseAction() == UseAction.DRINK) {
            this.playSound("random.drink", 0.5F, this.world.random.nextFloat() * 0.1F + 0.9F);
        }

        if (itemStack.getUseAction() == UseAction.EAT) {
            for (int j = 0; j < i; j++) {
                Vec3d vec3d = new Vec3d((this.random.nextFloat() - 0.5) * 0.1, Math.random() * 0.1 + 0.1, 0.0);
                vec3d = vec3d.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                vec3d = vec3d.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                double d = -this.random.nextFloat() * 0.6 - 0.3;
                Vec3d vec3d2 = new Vec3d((this.random.nextFloat() - 0.5) * 0.3, d, 0.6);
                vec3d2 = vec3d2.rotateX(-this.pitch * (float) Math.PI / 180.0F);
                vec3d2 = vec3d2.rotateY(-this.yaw * (float) Math.PI / 180.0F);
                vec3d2 = vec3d2.add(this.x, this.y + this.getEyeHeight(), this.z);
                if (itemStack.hasCustomData()) {
                    this.world
                        .addParticle(
                            ParticleType.ITEM_CRACK,
                            vec3d2.x,
                            vec3d2.y,
                            vec3d2.z,
                            vec3d.x,
                            vec3d.y + 0.05,
                            vec3d.z,
                            Item.getId(itemStack.getItem()),
                            itemStack.getMetadata()
                        );
                } else {
                    this.world
                        .addParticle(ParticleType.ITEM_CRACK, vec3d2.x, vec3d2.y, vec3d2.z, vec3d.x, vec3d.y + 0.05, vec3d.z, Item.getId(itemStack.getItem()));
                }
            }

            this.playSound("random.eat", 0.5F + 0.5F * this.random.nextInt(2), (this.random.nextFloat() - this.random.nextFloat()) * 0.2F + 1.0F);
        }
    }

    protected void finishUsingItem() {
        if (this.itemInUse != null) {
            this.onConsumeItem(this.itemInUse, 16);
            int i = this.itemInUse.size;
            ItemStack itemStack = this.itemInUse.finishUsing(this.world, this);
            if (itemStack != this.itemInUse || itemStack != null && itemStack.size != i) {
                this.inventory.items[this.inventory.selectedSlot] = itemStack;
                if (itemStack.size == 0) {
                    this.inventory.items[this.inventory.selectedSlot] = null;
                }
            }

            this.clearItemInUse();
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void doEvent(byte b) {
        if (b == 9) {
            this.finishUsingItem();
        } else if (b == 23) {
            this.reducedDebugInfo = false;
        } else if (b == 22) {
            this.reducedDebugInfo = true;
        } else {
            super.doEvent(b);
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
            double d = this.x;
            double e = this.y;
            double f = this.z;
            float g = this.yaw;
            float h = this.pitch;
            super.rideTick();
            this.lastBob = this.bob;
            this.bob = 0.0F;
            this.tickRidingRelatedStats(this.x - d, this.y - e, this.z - f);
            if (this.vehicle instanceof PigEntity) {
                this.pitch = h;
                this.yaw = g;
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
        EntityAttributeInstance entityAttributeInstance = this.getAttribute(EntityAttributes.MOVEMENT_SPEED);
        if (!this.world.isClient) {
            entityAttributeInstance.setBase(this.abilities.getWalkSpeed());
        }

        this.flyingSpeed = this.flyingSpeed;
        if (this.isSprinting()) {
            this.flyingSpeed = (float)(this.flyingSpeed + this.flyingSpeed * 0.3);
        }

        this.setSpeed((float)entityAttributeInstance.get());
        float f = MathHelper.sqrt(this.velocityX * this.velocityX + this.velocityZ * this.velocityZ);
        float g = (float)(Math.atan(-this.velocityY * 0.2F) * 15.0);
        if (f > 0.1F) {
            f = 0.1F;
        }

        if (!this.onGround || this.getHealth() <= 0.0F) {
            f = 0.0F;
        }

        if (this.onGround || this.getHealth() <= 0.0F) {
            g = 0.0F;
        }

        this.bob = this.bob + (f - this.bob) * 0.4F;
        this.tilt = this.tilt + (g - this.tilt) * 0.8F;
        if (this.getHealth() > 0.0F && !this.isSpectator()) {
            Box box = null;
            if (this.vehicle != null && !this.vehicle.removed) {
                box = this.getShape().union(this.vehicle.getShape()).grown(1.0, 0.0, 1.0);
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
    }

    private void onEntityCollision(Entity entity) {
        entity.onPlayerCollision(this);
    }

    public int getScore() {
        return this.syncedData.getInt(18);
    }

    public void setScore(int i) {
        this.syncedData.update(18, i);
    }

    public void addToScore(int i) {
        int j = this.getScore();
        this.syncedData.update(18, j + i);
    }

    @Override
    public void die(DamageSource damageSource) {
        super.die(damageSource);
        this.setSize(0.2F, 0.2F);
        this.setPosition(this.x, this.y, this.z);
        this.velocityY = 0.1F;
        if (this.getName().equals("Notch")) {
            this.dropItem(new ItemStack(Items.APPLE, 1), true, false);
        }

        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        if (damageSource != null) {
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
    public void takeKillScore(Entity entity, int i) {
        this.addToScore(i);
        Collection<ScoreboardObjective> collection = this.getScoreboard().getObjectives(ScoreboardCriterion.TOTAL_KILL_COUNT);
        if (entity instanceof PlayerEntity) {
            this.incrementStat(Stats.PLAYERS_KILLED);
            collection.addAll(this.getScoreboard().getObjectives(ScoreboardCriterion.PLAYER_KILL_COUNT));
            collection.addAll(this.handleTeamKill(entity));
        } else {
            this.incrementStat(Stats.MOBS_KILLED);
        }

        for (ScoreboardObjective scoreboardObjective : collection) {
            ScoreboardScore scoreboardScore = this.getScoreboard().getScore(this.getName(), scoreboardObjective);
            scoreboardScore.increment();
        }
    }

    private Collection<ScoreboardObjective> handleTeamKill(Entity entity) {
        Team team = this.getScoreboard().getTeamOfMember(this.getName());
        if (team != null) {
            int i = team.getColor().getId();
            if (i >= 0 && i < ScoreboardCriterion.KILLED_BY_TEAM_BY_COLOR.length) {
                for (ScoreboardObjective scoreboardObjective : this.getScoreboard().getObjectives(ScoreboardCriterion.KILLED_BY_TEAM_BY_COLOR[i])) {
                    ScoreboardScore scoreboardScore = this.getScoreboard().getScore(entity.getName(), scoreboardObjective);
                    scoreboardScore.increment();
                }
            }
        }

        Team team2 = this.getScoreboard().getTeamOfMember(entity.getName());
        if (team2 != null) {
            int j = team2.getColor().getId();
            if (j >= 0 && j < ScoreboardCriterion.TEAM_KILL_BY_COLOR.length) {
                return this.getScoreboard().getObjectives(ScoreboardCriterion.TEAM_KILL_BY_COLOR[j]);
            }
        }

        return Lists.newArrayList();
    }

    public ItemEntity dropItem(boolean bl) {
        return this.dropItem(
            this.inventory.removeItem(this.inventory.selectedSlot, bl && this.inventory.getSelectedItem() != null ? this.inventory.getSelectedItem().size : 1),
            false,
            true
        );
    }

    public ItemEntity dropItem(ItemStack itemStack, boolean bl) {
        return this.dropItem(itemStack, false, false);
    }

    public ItemEntity dropItem(ItemStack itemStack, boolean bl, boolean bl2) {
        if (itemStack == null) {
            return null;
        }

        if (itemStack.size == 0) {
            return null;
        }

        double d = this.y - 0.3F + this.getEyeHeight();
        ItemEntity itemEntity = new ItemEntity(this.world, this.x, d, this.z, itemStack);
        itemEntity.setPickUpDelay(40);
        if (bl2) {
            itemEntity.setThrower(this.getName());
        }

        if (bl) {
            float f = this.random.nextFloat() * 0.5F;
            float g = this.random.nextFloat() * (float) Math.PI * 2.0F;
            itemEntity.velocityX = -MathHelper.sin(g) * f;
            itemEntity.velocityZ = MathHelper.cos(g) * f;
            itemEntity.velocityY = 0.2F;
        } else {
            float h = 0.3F;
            itemEntity.velocityX = -MathHelper.sin(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * h;
            itemEntity.velocityZ = MathHelper.cos(this.yaw / 180.0F * (float) Math.PI) * MathHelper.cos(this.pitch / 180.0F * (float) Math.PI) * h;
            itemEntity.velocityY = -MathHelper.sin(this.pitch / 180.0F * (float) Math.PI) * h + 0.1F;
            float i = this.random.nextFloat() * (float) Math.PI * 2.0F;
            h = 0.02F * this.random.nextFloat();
            itemEntity.velocityX = itemEntity.velocityX + Math.cos(i) * h;
            itemEntity.velocityY = itemEntity.velocityY + (this.random.nextFloat() - this.random.nextFloat()) * 0.1F;
            itemEntity.velocityZ = itemEntity.velocityZ + Math.sin(i) * h;
        }

        this.spawnItem(itemEntity);
        if (bl2) {
            this.incrementStat(Stats.DROPS);
        }

        return itemEntity;
    }

    protected void spawnItem(ItemEntity itemEntity) {
        this.world.addEntity(itemEntity);
    }

    public float getMiningSpeed(Block block) {
        float f = this.inventory.getMiningSpeed(block);
        if (f > 1.0F) {
            int i = EnchantmentHelper.getEfficiencyLevel(this);
            ItemStack itemStack = this.inventory.getSelectedItem();
            if (i > 0 && itemStack != null) {
                f += i * i + 1;
            }
        }

        if (this.hasStatusEffect(StatusEffect.HASTE)) {
            f *= 1.0F + (this.getEffectInstance(StatusEffect.HASTE).getAmplifier() + 1) * 0.2F;
        }

        if (this.hasStatusEffect(StatusEffect.MINING_FATIGUE)) {
            float g = 1.0F;
            switch (this.getEffectInstance(StatusEffect.MINING_FATIGUE).getAmplifier()) {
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

        if (this.isSubmergedIn(Material.WATER) && !EnchantmentHelper.getAquaAffinityLevel(this)) {
            f /= 5.0F;
        }

        if (!this.onGround) {
            f /= 5.0F;
        }

        return f;
    }

    public boolean canMineBlock(Block block) {
        return this.inventory.canMineBlock(block);
    }

    @Override
    public void readCustomNbt(NbtCompound nbtCompound) {
        super.readCustomNbt(nbtCompound);
        this.uuid = getUuid(this.profile);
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
            NbtList nbtList2 = nbtCompound.getList("EnderItems", 10);
            this.enderchest.readNbt(nbtList2);
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound nbtCompound) {
        super.writeCustomNbt(nbtCompound);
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
        ItemStack itemStack = this.inventory.getSelectedItem();
        if (itemStack != null && itemStack.getItem() != null) {
            nbtCompound.put("SelectedItem", itemStack.writeNbt(new NbtCompound()));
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

        if (damageSource.isScaledWithDifficulty()) {
            if (this.world.getDifficulty() == Difficulty.PEACEFUL) {
                f = 0.0F;
            }

            if (this.world.getDifficulty() == Difficulty.EASY) {
                f = f / 2.0F + 1.0F;
            }

            if (this.world.getDifficulty() == Difficulty.HARD) {
                f = f * 3.0F / 2.0F;
            }
        }

        if (f == 0.0F) {
            return false;
        }

        Entity entity = damageSource.getAttacker();
        if (entity instanceof ArrowEntity && ((ArrowEntity)entity).shooter != null) {
            entity = ((ArrowEntity)entity).shooter;
        }

        return super.takeDamage(damageSource, f);
    }

    public boolean canAttack(PlayerEntity playerEntity) {
        AbstractTeam abstractTeam = this.getScoreboardTeam();
        AbstractTeam abstractTeam2 = playerEntity.getScoreboardTeam();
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
    public int getArmorProtection() {
        return this.inventory.getArmorProtection();
    }

    public float getArmorEquippedRatio() {
        int i = 0;

        for (ItemStack itemStack : this.inventory.armor) {
            if (itemStack != null) {
                i++;
            }
        }

        return (float)i / this.inventory.armor.length;
    }

    @Override
    protected void applyDamage(DamageSource damageSource, float f) {
        if (!this.isInvulnerable(damageSource)) {
            if (!damageSource.bypassesArmor() && this.isSwordBlocking() && f > 0.0F) {
                f = (1.0F + f) * 0.5F;
            }

            f = this.getDamageAfterArmor(damageSource, f);
            f = this.getDamageAfterEffectsAndEnchantments(damageSource, f);
            float g = f;
            f = Math.max(f - this.getAbsorption(), 0.0F);
            this.setAbsorption(this.getAbsorption() - (g - f));
            if (f != 0.0F) {
                this.addFatigue(damageSource.getExhaustion());
                float h = this.getHealth();
                this.setHealth(this.getHealth() - f);
                this.getDamageTracker().recordDamage(damageSource, h, f);
                if (f < 3.4028235E37F) {
                    this.incrementStat(Stats.DAMAGE_TAKEN, Math.round(f * 10.0F));
                }
            }
        }
    }

    public void openSignEditor(SignBlockEntity signBlockEntity) {
    }

    public void openCommandBlockMenu(CommandExecutor commandExecutor) {
    }

    public void openTraderMenu(Trader trader) {
    }

    public void openChestMenu(Inventory inventory) {
    }

    public void openHorseMenu(HorseBaseEntity horseBaseEntity, Inventory inventory) {
    }

    public void openMenu(MenuProvider menuProvider) {
    }

    public void openEditBookScreen(ItemStack itemStack) {
    }

    public boolean interact(Entity entity) {
        if (this.isSpectator()) {
            if (entity instanceof Inventory) {
                this.openChestMenu((Inventory)entity);
            }

            return false;
        } else {
            ItemStack itemStack = this.getItemInHand();
            ItemStack itemStack2 = itemStack != null ? itemStack.copy() : null;
            if (!entity.interact(this)) {
                if (itemStack != null && entity instanceof LivingEntity) {
                    if (this.abilities.creativeMode) {
                        itemStack = itemStack2;
                    }

                    if (itemStack.interact(this, (LivingEntity)entity)) {
                        if (itemStack.size <= 0 && !this.abilities.creativeMode) {
                            this.clearItemInHand();
                        }

                        return true;
                    }
                }

                return false;
            } else {
                if (itemStack != null && itemStack == this.getItemInHand()) {
                    if (itemStack.size <= 0 && !this.abilities.creativeMode) {
                        this.clearItemInHand();
                    } else if (itemStack.size < itemStack2.size && this.abilities.creativeMode) {
                        itemStack.size = itemStack2.size;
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

    public void attack(Entity entity) {
        if (entity.canBePunched()) {
            if (!entity.onPunched(this)) {
                float f = (float)this.getAttribute(EntityAttributes.ATTACK_DAMAGE).get();
                int i = 0;
                float g = 0.0F;
                if (entity instanceof LivingEntity) {
                    g = EnchantmentHelper.modifyDamage(this.getDisplayItemInHand(), ((LivingEntity)entity).getMobType());
                } else {
                    g = EnchantmentHelper.modifyDamage(this.getDisplayItemInHand(), MobType.UNDEFINED);
                }

                i += EnchantmentHelper.getKnockbackLevel(this);
                if (this.isSprinting()) {
                    i++;
                }

                if (f > 0.0F || g > 0.0F) {
                    boolean bl = this.fallDistance > 0.0F
                        && !this.onGround
                        && !this.isClimbing()
                        && !this.isInWater()
                        && !this.hasStatusEffect(StatusEffect.BLINDNESS)
                        && this.vehicle == null
                        && entity instanceof LivingEntity;
                    if (bl && f > 0.0F) {
                        f *= 1.5F;
                    }

                    f += g;
                    boolean bl2 = false;
                    int j = EnchantmentHelper.getFireAspectLevel(this);
                    if (entity instanceof LivingEntity && j > 0 && !entity.isOnFire()) {
                        bl2 = true;
                        entity.setOnFireFor(1);
                    }

                    double d = entity.velocityX;
                    double e = entity.velocityY;
                    double h = entity.velocityZ;
                    boolean bl3 = entity.takeDamage(DamageSource.player(this), f);
                    if (bl3) {
                        if (i > 0) {
                            entity.addVelocity(
                                -MathHelper.sin(this.yaw * (float) Math.PI / 180.0F) * i * 0.5F,
                                0.1,
                                MathHelper.cos(this.yaw * (float) Math.PI / 180.0F) * i * 0.5F
                            );
                            this.velocityX *= 0.6;
                            this.velocityZ *= 0.6;
                            this.setSprinting(false);
                        }

                        if (entity instanceof ServerPlayerEntity && entity.damaged) {
                            ((ServerPlayerEntity)entity).networkHandler.sendPacket(new EntityVelocityS2CPacket(entity));
                            entity.damaged = false;
                            entity.velocityX = d;
                            entity.velocityY = e;
                            entity.velocityZ = h;
                        }

                        if (bl) {
                            this.addCritParticles(entity);
                        }

                        if (g > 0.0F) {
                            this.addEnchantedCritParticles(entity);
                        }

                        if (f >= 18.0F) {
                            this.incrementStat(Achievements.DEAL_OVERKILL_DAMAGE);
                        }

                        this.setLastAttackedMob(entity);
                        if (entity instanceof LivingEntity) {
                            EnchantmentHelper.applyProtectionWildcard((LivingEntity)entity, this);
                        }

                        EnchantmentHelper.applyDamageWildcard(this, entity);
                        ItemStack itemStack = this.getItemInHand();
                        Entity entity2 = entity;
                        if (entity instanceof EnderDragonPart) {
                            EnderDragon enderDragon = ((EnderDragonPart)entity).dragon;
                            if (enderDragon instanceof LivingEntity) {
                                entity2 = (LivingEntity)enderDragon;
                            }
                        }

                        if (itemStack != null && entity2 instanceof LivingEntity) {
                            itemStack.attack((LivingEntity)entity2, this);
                            if (itemStack.size <= 0) {
                                this.clearItemInHand();
                            }
                        }

                        if (entity instanceof LivingEntity) {
                            this.incrementStat(Stats.DAMAGE_DEALT, Math.round(f * 10.0F));
                            if (j > 0) {
                                entity.setOnFireFor(j * 4);
                            }
                        }

                        this.addFatigue(0.3F);
                    } else if (bl2) {
                        entity.extinguish();
                    }
                }
            }
        }
    }

    public void addCritParticles(Entity entity) {
    }

    public void addEnchantedCritParticles(Entity entity) {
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

    public PlayerEntity.SleepAllowedStatus trySleep(BlockPos blockPos) {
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

            if (Math.abs(this.x - blockPos.getX()) > 3.0 || Math.abs(this.y - blockPos.getY()) > 2.0 || Math.abs(this.z - blockPos.getZ()) > 3.0) {
                return PlayerEntity.SleepAllowedStatus.TOO_FAR_AWAY;
            }

            double d = 8.0;
            double e = 5.0;
            List<MonsterEntity> list = this.world
                .getEntitiesOfType(
                    MonsterEntity.class,
                    new Box(blockPos.getX() - d, blockPos.getY() - e, blockPos.getZ() - d, blockPos.getX() + d, blockPos.getY() + e, blockPos.getZ() + d)
                );
            if (!list.isEmpty()) {
                return PlayerEntity.SleepAllowedStatus.NOT_SAFE;
            }
        }

        if (this.isRiding()) {
            this.startRiding(null);
        }

        this.setSize(0.2F, 0.2F);
        if (this.world.isChunkLoaded(blockPos)) {
            Direction direction = this.world.getBlockState(blockPos).get(HorizontalFacingBlock.FACING);
            float f = 0.5F;
            float g = 0.5F;
            switch (direction) {
                case SOUTH:
                    g = 0.9F;
                    break;
                case NORTH:
                    g = 0.1F;
                    break;
                case WEST:
                    f = 0.1F;
                    break;
                case EAST:
                    f = 0.9F;
            }

            this.setSleepingCameraOffset(direction);
            this.setPosition(blockPos.getX() + f, blockPos.getY() + 0.6875F, blockPos.getZ() + g);
        } else {
            this.setPosition(blockPos.getX() + 0.5F, blockPos.getY() + 0.6875F, blockPos.getZ() + 0.5F);
        }

        this.sleeping = true;
        this.sleepingTime = 0;
        this.sleepingPos = blockPos;
        this.velocityX = this.velocityZ = this.velocityY = 0.0;
        if (!this.world.isClient) {
            this.world.updatePlayersSleepingStatus();
        }

        return PlayerEntity.SleepAllowedStatus.OK;
    }

    private void setSleepingCameraOffset(Direction direction) {
        this.sleepingCameraOffsetX = 0.0F;
        this.sleepingCameraOffsetZ = 0.0F;
        switch (direction) {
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

    public void wakeUp(boolean bl, boolean bl2, boolean bl3) {
        this.setSize(0.6F, 1.8F);
        BlockState blockState = this.world.getBlockState(this.sleepingPos);
        if (this.sleepingPos != null && blockState.getBlock() == Blocks.BED) {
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
        return this.world.getBlockState(this.sleepingPos).getBlock() == Blocks.BED;
    }

    public static BlockPos loadSpawnPoint(World world, BlockPos blockPos, boolean bl) {
        if (world.getBlockState(blockPos).getBlock() != Blocks.BED) {
            if (!bl) {
                return null;
            }

            Material material = world.getBlockState(blockPos).getBlock().getMaterial();
            Material material2 = world.getBlockState(blockPos.up()).getBlock().getMaterial();
            boolean bl2 = !material.isSolid() && !material.isLiquid();
            boolean bl3 = !material2.isSolid() && !material2.isLiquid();
            return bl2 && bl3 ? blockPos : null;
        } else {
            return BedBlock.getSpawnPoint(world, blockPos, 0);
        }
    }

    @Environment(EnvType.CLIENT)
    public float getSleepingCameraAngle() {
        if (this.sleepingPos != null) {
            Direction direction = this.world.getBlockState(this.sleepingPos).get(HorizontalFacingBlock.FACING);
            switch (direction) {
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

    public void addMessage(Text text) {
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

    public void incrementStat(Stat stat) {
        this.incrementStat(stat, 1);
    }

    public void incrementStat(Stat stat, int i) {
    }

    public void clearStat(Stat stat) {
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
    public void moveRelative(float f, float g) {
        double d = this.x;
        double e = this.y;
        double h = this.z;
        if (this.abilities.flying && this.vehicle == null) {
            double i = this.velocityY;
            float j = this.flyingSpeed;
            this.flyingSpeed = this.abilities.getFlySpeed() * (this.isSprinting() ? 2 : 1);
            super.moveRelative(f, g);
            this.velocityY = i * 0.6;
            this.flyingSpeed = j;
        } else {
            super.moveRelative(f, g);
        }

        this.tickNonRidingMovementRelatedStats(this.x - d, this.y - e, this.z - h);
    }

    @Override
    public float getSpeed() {
        return (float)this.getAttribute(EntityAttributes.MOVEMENT_SPEED).get();
    }

    public void tickNonRidingMovementRelatedStats(double d, double e, double f) {
        if (this.vehicle == null) {
            if (this.isSubmergedIn(Material.WATER)) {
                int i = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
                if (i > 0) {
                    this.incrementStat(Stats.CM_DIVEN, i);
                    this.addFatigue(0.015F * i * 0.01F);
                }
            } else if (this.isInWater()) {
                int j = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (j > 0) {
                    this.incrementStat(Stats.CM_SWUM, j);
                    this.addFatigue(0.015F * j * 0.01F);
                }
            } else if (this.isClimbing()) {
                if (e > 0.0) {
                    this.incrementStat(Stats.CM_CLIMB, (int)Math.round(e * 100.0));
                }
            } else if (this.onGround) {
                int k = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (k > 0) {
                    this.incrementStat(Stats.CM_WALKED, k);
                    if (this.isSprinting()) {
                        this.incrementStat(Stats.SPRINT_ONE_CM, k);
                        this.addFatigue(0.099999994F * k * 0.01F);
                    } else {
                        if (this.isSneaking()) {
                            this.incrementStat(Stats.CROUCH_ONE_CM, k);
                        }

                        this.addFatigue(0.01F * k * 0.01F);
                    }
                }
            } else {
                int l = Math.round(MathHelper.sqrt(d * d + f * f) * 100.0F);
                if (l > 25) {
                    this.incrementStat(Stats.CM_FLOWN, l);
                }
            }
        }
    }

    private void tickRidingRelatedStats(double d, double e, double f) {
        if (this.vehicle != null) {
            int i = Math.round(MathHelper.sqrt(d * d + e * e + f * f) * 100.0F);
            if (i > 0) {
                if (this.vehicle instanceof MinecartEntity) {
                    this.incrementStat(Stats.CM_MINECART, i);
                    if (this.minecartTravelStartPos == null) {
                        this.minecartTravelStartPos = new BlockPos(this);
                    } else if (this.minecartTravelStartPos.squaredDistanceTo(MathHelper.floor(this.x), MathHelper.floor(this.y), MathHelper.floor(this.z))
                        >= 1000000.0) {
                        this.incrementStat(Achievements.TRAVEL_KILOMETER_BY_MINECART);
                    }
                } else if (this.vehicle instanceof BoatEntity) {
                    this.incrementStat(Stats.CM_SAILED, i);
                } else if (this.vehicle instanceof PigEntity) {
                    this.incrementStat(Stats.CM_PIG, i);
                } else if (this.vehicle instanceof HorseBaseEntity) {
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
    protected String getFallSound(int i) {
        return i > 4 ? "game.player.hurt.fall.big" : "game.player.hurt.fall.small";
    }

    @Override
    public void onKill(LivingEntity livingEntity) {
        if (livingEntity instanceof Monster) {
            this.incrementStat(Achievements.KILL_ENEMY);
        }

        Entities.SpawnEggData spawnEggData = Entities.SPAWN_EGG_DATA.get(Entities.getId(livingEntity));
        if (spawnEggData != null) {
            this.incrementStat(spawnEggData.killEntityStat);
        }
    }

    @Override
    public void onCobwebCollision() {
        if (!this.abilities.flying) {
            super.onCobwebCollision();
        }
    }

    @Override
    public ItemStack getArmor(int i) {
        return this.inventory.getArmor(i);
    }

    public void increaseXp(int i) {
        this.addToScore(i);
        int j = Integer.MAX_VALUE - this.xp;
        if (i > j) {
            i = j;
        }

        this.xpProgress = this.xpProgress + (float)i / this.getNextLevelExperience();

        for (this.xp += i; this.xpProgress >= 1.0F; this.xpProgress = this.xpProgress / this.getNextLevelExperience()) {
            this.xpProgress = (this.xpProgress - 1.0F) * this.getNextLevelExperience();
            this.addXp(1);
        }
    }

    public int getEnchantingSeed() {
        return this.enchantmentTableSeed;
    }

    public void applyEnchantmentCosts(int i) {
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
            this.world.playSound((Entity)this, "random.levelup", f * 0.75F, 1.0F);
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
        return (bl || this.hungerManager.needsFood()) && !this.abilities.invulnerable;
    }

    public boolean needsHealing() {
        return this.getHealth() > 0.0F && this.getHealth() < this.getMaxHealth();
    }

    public void setItemInUse(ItemStack itemStack, int i) {
        if (itemStack != this.itemInUse) {
            this.itemInUse = itemStack;
            this.itemUseTimer = i;
            if (!this.world.isClient) {
                this.setUsingItem(true);
            }
        }
    }

    public boolean canModifyWorld() {
        return this.abilities.canModifyWorld;
    }

    public boolean canUseItemOn(BlockPos blockPos, Direction direction, ItemStack itemStack) {
        if (this.abilities.canModifyWorld) {
            return true;
        }

        if (itemStack == null) {
            return false;
        }

        BlockPos blockPos2 = blockPos.offset(direction.getOpposite());
        Block block = this.world.getBlockState(blockPos2).getBlock();
        return itemStack.hasPlaceOnBlockOverride(block) || itemStack.canUseOnBlockInAdventureMode();
    }

    @Override
    protected int getXpDrop(PlayerEntity playerEntity) {
        if (this.world.getGameRules().getBoolean("keepInventory")) {
            return 0;
        }

        int i = this.xpLevel * 7;
        return i > 100 ? 100 : i;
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

    public void copyFrom(PlayerEntity playerEntity, boolean bl) {
        if (bl) {
            this.inventory.copy(playerEntity.inventory);
            this.setHealth(playerEntity.getHealth());
            this.hungerManager = playerEntity.hungerManager;
            this.xpLevel = playerEntity.xpLevel;
            this.xp = playerEntity.xp;
            this.xpProgress = playerEntity.xpProgress;
            this.setScore(playerEntity.getScore());
            this.lastPortalPos = playerEntity.lastPortalPos;
            this.lastPortalOffset = playerEntity.lastPortalOffset;
            this.lastPortalFacing = playerEntity.lastPortalFacing;
        } else if (this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.copy(playerEntity.inventory);
            this.xpLevel = playerEntity.xpLevel;
            this.xp = playerEntity.xp;
            this.xpProgress = playerEntity.xpProgress;
            this.setScore(playerEntity.getScore());
        }

        this.enchantmentTableSeed = playerEntity.enchantmentTableSeed;
        this.enderchest = playerEntity.enderchest;
        this.getSyncedData().update(10, playerEntity.getSyncedData().getByte(10));
    }

    @Override
    protected boolean makesSteps() {
        return !this.abilities.flying;
    }

    public void syncAbilities() {
    }

    public void setGameMode(WorldSettings.GameMode gameMode) {
    }

    @Override
    public String getName() {
        return this.profile.getName();
    }

    public EnderChestInventory getEnderChestInventory() {
        return this.enderchest;
    }

    @Override
    public ItemStack getEquipment(int i) {
        return i == 0 ? this.inventory.getSelectedItem() : this.inventory.armor[i - 1];
    }

    @Override
    public ItemStack getDisplayItemInHand() {
        return this.inventory.getSelectedItem();
    }

    @Override
    public void setEquipment(int i, ItemStack itemStack) {
        this.inventory.armor[i] = itemStack;
    }

    public abstract boolean isSpectator();

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isInvisibleTo(PlayerEntity playerEntity) {
        if (!this.isInvisible()) {
            return false;
        }

        if (playerEntity.isSpectator()) {
            return false;
        }

        AbstractTeam abstractTeam = this.getScoreboardTeam();
        return abstractTeam == null || playerEntity == null || playerEntity.getScoreboardTeam() != abstractTeam || !abstractTeam.showFriendlyInvisibles();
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
        Text text = new LiteralText(Team.getMemberDisplayName(this.getScoreboardTeam(), this.getName()));
        text.getStyle().setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, "/msg " + this.getName() + " "));
        text.getStyle().setHoverEvent(this.getHoverEvent());
        text.getStyle().setInsertion(this.getName());
        return text;
    }

    @Override
    public float getEyeHeight() {
        float f = 1.62F;
        if (this.isSleeping()) {
            f = 0.2F;
        }

        if (this.isSneaking()) {
            f -= 0.08F;
        }

        return f;
    }

    @Override
    public void setAbsorption(float f) {
        if (f < 0.0F) {
            f = 0.0F;
        }

        this.getSyncedData().update(17, f);
    }

    @Override
    public float getAbsorption() {
        return this.getSyncedData().getFloat(17);
    }

    public static UUID getUuid(GameProfile gameProfile) {
        UUID uUID = gameProfile.getId();
        if (uUID == null) {
            uUID = getUuidForOffline(gameProfile.getName());
        }

        return uUID;
    }

    public static UUID getUuidForOffline(String string) {
        return UUID.nameUUIDFromBytes(("OfflinePlayer:" + string).getBytes(Charsets.UTF_8));
    }

    public boolean canUnlockInventory(InventoryLock inventoryLock) {
        if (inventoryLock.isEmpty()) {
            return true;
        }

        ItemStack itemStack = this.getItemInHand();
        return itemStack != null && itemStack.hasCustomHoverName() ? itemStack.getHoverName().equals(inventoryLock.getKey()) : false;
    }

    @Override
    public boolean sendCommandSuccessToOps() {
        return MinecraftServer.getInstance().worlds[0].getGameRules().getBoolean("sendCommandFeedback");
    }

    @Environment(EnvType.CLIENT)
    public boolean isModelPartVisible(PlayerModelPart playerModelPart) {
        return (this.getSyncedData().getByte(10) & playerModelPart.getFlag()) == playerModelPart.getFlag();
    }

    @Override
    public boolean replaceItem(int i, ItemStack itemStack) {
        if (i >= 0 && i < this.inventory.items.length) {
            this.inventory.setItem(i, itemStack);
            return true;
        }

        int j = i - 100;
        if (j >= 0 && j < this.inventory.armor.length) {
            int k = j + 1;
            if (itemStack != null && itemStack.getItem() != null) {
                if (itemStack.getItem() instanceof ArmorItem) {
                    if (MobEntity.getEquipmentSlot(itemStack) != k) {
                        return false;
                    }
                } else if (k != 4 || itemStack.getItem() != Items.SKULL && !(itemStack.getItem() instanceof BlockItem)) {
                    return false;
                }
            }

            this.inventory.setItem(j + this.inventory.items.length, itemStack);
            return true;
        } else {
            int l = i - 200;
            if (l >= 0 && l < this.enderchest.getSize()) {
                this.enderchest.setItem(l, itemStack);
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
    public void setReducedDebugInfo(boolean bl) {
        this.reducedDebugInfo = bl;
    }

    public enum ChatVisibility {
        FULL(0, "options.chat.visibility.full"),
        SYSTEM(1, "options.chat.visibility.system"),
        HIDDEN(2, "options.chat.visibility.hidden");

        private static final PlayerEntity.ChatVisibility[] ALL = new PlayerEntity.ChatVisibility[values().length];
        private final int index;
        private final String id;

        ChatVisibility(int i, String string) {
            this.index = i;
            this.id = string;
        }

        public int getIndex() {
            return this.index;
        }

        public static PlayerEntity.ChatVisibility byIndex(int i) {
            return ALL[i % ALL.length];
        }

        @Environment(EnvType.CLIENT)
        public String getId() {
            return this.id;
        }

        static {
            for (PlayerEntity.ChatVisibility chatVisibility : values()) {
                ALL[chatVisibility.index] = chatVisibility;
            }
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

