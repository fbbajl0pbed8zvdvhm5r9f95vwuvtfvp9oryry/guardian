package net.minecraft.server.entity.living.player;

import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BrewingStandBlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.entity.DropperBlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entities__SpawnEggData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.EntityDamageSource;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.living.player.PlayerEntity__ChatVisibility;
import net.minecraft.entity.living.player.PlayerEntity__SleepAllowedStatus;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.entity.vehicle.HopperMinecartEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.AnvilMenu;
import net.minecraft.inventory.menu.BeaconMenu;
import net.minecraft.inventory.menu.BrewingStandMenu;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.CraftingTableMenu;
import net.minecraft.inventory.menu.DispenserMenu;
import net.minecraft.inventory.menu.EnchantingTableMenu;
import net.minecraft.inventory.menu.FurnaceMenu;
import net.minecraft.inventory.menu.HopperMenu;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.ItemStack;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CloseInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityEventS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityRemoveStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuContentS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuDataS2CPacket;
import net.minecraft.network.packet.s2c.play.InventoryMenuSlotContentS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenInventoryMenuS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenSignEditorS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunksS2CPacket;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Text;
import net.minecraft.util.AchievementProgress;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.WorldChunk;
import net.minecraft.world.village.trade.TradeOffers;
import net.minecraft.world.village.trade.Trader;
import net.minecraft.world.village.trade.TraderInventory;
import org.apache.commons.io.Charsets;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class ServerPlayerEntity extends PlayerEntity implements InventoryMenuListener {
    private static final Logger LOGGER = LogManager.getLogger();
    private String language = "en_US";
    public ServerPlayNetworkHandler networkHandler;
    public final MinecraftServer server;
    public final ServerPlayerInteractionManager interactionManager;
    public double trackedX;
    public double trackedZ;
    public final List pendingChunks = new LinkedList();
    private final List removedEntities = new LinkedList();
    private final ServerPlayerStats stats;
    private float completeHealth = Float.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastSentXp = -99999999;
    private int spawnProtectionTicks = 60;
    private PlayerEntity__ChatVisibility chatVisibility;
    private boolean chatColors = true;
    private long lastActionTime = 0L;
    private int menuId;
    public boolean useItemCooldown;
    public int ping;
    public boolean leavingTheEnd;

    public ServerPlayerEntity(MinecraftServer var1, ServerWorld var2, GameProfile var3, ServerPlayerInteractionManager var4) {
        super(var2, var3);
        var4.player = this;
        this.interactionManager = var4;
        Vec3i var5 = var2.getSpawnPoint();
        int var6 = var5.x;
        int var7 = var5.z;
        int var8 = var5.y;
        if (!var2.dimension.noSky && var2.getData().getDefaultGamemode() != WorldSettings__GameMode.ADVENTURE) {
            int var9 = Math.max(5, var1.getSpawnProtectionRadius() - 6);
            var6 += this.random.nextInt(var9 * 2) - var9;
            var7 += this.random.nextInt(var9 * 2) - var9;
            var8 = var2.getSurfaceHeight(var6, var7);
        }

        this.server = var1;
        this.stats = var1.getPlayerManager().getStats(this.getName());
        this.stepHeight = 0.0F;
        this.eyeHeight = 0.0F;
        this.setPositionAndAngles(var6 + 0.5, var8, var7 + 0.5, 0.0F, 0.0F);

        while (!var2.getCollisions(this, this.shape).isEmpty()) {
            this.setPosition(this.x, this.y + 1.0, this.z);
        }
    }

    @Override
    public void readCustomNbt(NbtCompound var1) {
        super.readCustomNbt(var1);
        if (var1.contains("playerGameType", 99)) {
            if (MinecraftServer.getInstance().shouldForceGameMode()) {
                this.interactionManager.setGameMode(MinecraftServer.getInstance().getDefaultGameMode());
            } else {
                this.interactionManager.setGameMode(WorldSettings__GameMode.byId(var1.getInt("playerGameType")));
            }
        }
    }

    @Override
    public void writeCustomNbt(NbtCompound var1) {
        super.writeCustomNbt(var1);
        var1.putInt("playerGameType", this.interactionManager.getGameMode().getId());
    }

    @Override
    public void addXp(int var1) {
        super.addXp(var1);
        this.lastSentXp = -1;
    }

    public void initMenu() {
        this.menu.addListener(this);
    }

    @Override
    protected void setEyeHeight() {
        this.eyeHeight = 0.0F;
    }

    @Override
    public float getEyeHeight() {
        return 1.62F;
    }

    @Override
    public void tick() {
        this.interactionManager.tick();
        this.spawnProtectionTicks--;
        if (this.invulnerableTimer > 0) {
            this.invulnerableTimer--;
        }

        this.menu.updateListeners();
        if (!this.world.isMultiplayer && !this.menu.isValid(this)) {
            this.closeMenu();
            this.menu = this.playerMenu;
        }

        while (!this.removedEntities.isEmpty()) {
            int var1 = Math.min(this.removedEntities.size(), 127);
            int[] var2 = new int[var1];
            Iterator var3 = this.removedEntities.iterator();
            int var4 = 0;

            while (var3.hasNext() && var4 < var1) {
                var2[var4++] = (Integer)var3.next();
                var3.remove();
            }

            this.networkHandler.sendPacket(new RemoveEntitiesS2CPacket(var2));
        }

        if (!this.pendingChunks.isEmpty()) {
            ArrayList var6 = new ArrayList();
            Iterator var7 = this.pendingChunks.iterator();
            ArrayList var8 = new ArrayList();

            while (var7.hasNext() && var6.size() < WorldChunksS2CPacket.getPlayerChunkUpdateLimit()) {
                ChunkPos var9 = (ChunkPos)var7.next();
                if (var9 != null) {
                    if (this.world.isChunkLoaded(var9.x << 4, 0, var9.z << 4)) {
                        WorldChunk var5 = this.world.getChunkAt(var9.x, var9.z);
                        if (var5.isPopulated()) {
                            var6.add(var5);
                            var8.addAll(((ServerWorld)this.world).getBlockEntities(var9.x * 16, 0, var9.z * 16, var9.x * 16 + 16, 256, var9.z * 16 + 16));
                            var7.remove();
                        }
                    }
                } else {
                    var7.remove();
                }
            }

            if (!var6.isEmpty()) {
                this.networkHandler.sendPacket(new WorldChunksS2CPacket(var6));

                for (BlockEntity var12 : var8) {
                    this.updateBlockEntity(var12);
                }

                for (WorldChunk var13 : var6) {
                    this.getServerWorld().getEntityMap().addPlayer(this, var13);
                }
            }
        }

        if (this.lastActionTime > 0L
            && this.server.getPlayerIdleTimeout() > 0
            && MinecraftServer.getTimeMillis() - this.lastActionTime > this.server.getPlayerIdleTimeout() * 1000 * 60) {
            this.networkHandler.disconnect("You have been idle for too long!");
        }
    }

    public void tickPlayer() {
        try {
            super.tick();

            for (int var1 = 0; var1 < this.inventory.getSize(); var1++) {
                ItemStack var6 = this.inventory.getItem(var1);
                if (var6 != null && var6.getItem().isNetworkSynced()) {
                    Packet var8 = ((NetworkSyncedItem)var6.getItem()).getUpdatePacket(var6, this.world, this);
                    if (var8 != null) {
                        this.networkHandler.sendPacket(var8);
                    }
                }
            }

            if (this.getHealth() != this.lastHealth
                || this.lastHungerLevel != this.hungerManager.getFoodLevel()
                || this.hungerManager.getSaturationLevel() == 0.0F != this.wasHungry) {
                this.networkHandler
                    .sendPacket(new PlayerHealthS2CPacket(this.getHealth(), this.hungerManager.getFoodLevel(), this.hungerManager.getSaturationLevel()));
                this.lastHealth = this.getHealth();
                this.lastHungerLevel = this.hungerManager.getFoodLevel();
                this.wasHungry = this.hungerManager.getSaturationLevel() == 0.0F;
            }

            if (this.getHealth() + this.getAbsorption() != this.completeHealth) {
                this.completeHealth = this.getHealth() + this.getAbsorption();

                for (ScoreboardObjective var9 : this.getScoreboard().getObjectives(ScoreboardCriterion.HEALTH)) {
                    this.getScoreboard().getScore(this.getName(), var9).setToTotalOf(Arrays.asList(this));
                }
            }

            if (this.xp != this.lastSentXp) {
                this.lastSentXp = this.xp;
                this.networkHandler.sendPacket(new PlayerXpS2CPacket(this.xpProgress, this.xp, this.xpLevel));
            }

            if (this.ticks % 20 * 5 == 0 && !this.getStats().hasAchievement(Achievements.ENTER_ALL_BIOMES)) {
                this.updateExploredBiomes();
            }
        } catch (Throwable var4) {
            CrashReport var2 = CrashReport.of(var4, "Ticking player");
            CrashReportCategory var3 = var2.addCategory("Player being ticked");
            this.populateCrashReport(var3);
            throw new CrashException(var2);
        }
    }

    protected void updateExploredBiomes() {
        Biome var1 = this.world.getBiome(MathHelper.floor(this.x), MathHelper.floor(this.z));
        if (var1 != null) {
            String var2 = var1.name;
            AchievementProgress var3 = (AchievementProgress)this.getStats().getProgress(Achievements.ENTER_ALL_BIOMES);
            if (var3 == null) {
                var3 = (AchievementProgress)this.getStats().setProgress(Achievements.ENTER_ALL_BIOMES, new AchievementProgress());
            }

            var3.add(var2);
            if (this.getStats().hasParentAchievement(Achievements.ENTER_ALL_BIOMES) && var3.size() == Biome.EXPLORABLE.size()) {
                HashSet var4 = Sets.newHashSet(Biome.EXPLORABLE);

                for (String var6 : var3) {
                    Iterator var7 = var4.iterator();

                    while (var7.hasNext()) {
                        Biome var8 = (Biome)var7.next();
                        if (var8.name.equals(var6)) {
                            var7.remove();
                        }
                    }

                    if (var4.isEmpty()) {
                        break;
                    }
                }

                if (var4.isEmpty()) {
                    this.incrementStat(Achievements.ENTER_ALL_BIOMES);
                }
            }
        }
    }

    @Override
    public void die(DamageSource var1) {
        this.server.getPlayerManager().sendSystemMessage(this.getDamageTracker().getDeathMessage());
        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        for (ScoreboardObjective var4 : this.world.getScoreboard().getObjectives(ScoreboardCriterion.DEATH_COUNT)) {
            ScoreboardScore var5 = this.getScoreboard().getScore(this.getName(), var4);
            var5.increment();
        }

        LivingEntity var6 = this.getLastAttacker();
        if (var6 != null) {
            int var7 = Entities.getId(var6);
            Entities__SpawnEggData var8 = (Entities__SpawnEggData)Entities.SPAWN_EGG_DATA.get(var7);
            if (var8 != null) {
                this.incrementStat(var8.entityKilledByStat, 1);
            }

            var6.takeKillScore(this, this.score);
        }

        this.incrementStat(Stats.DEATHS, 1);
        this.getDamageTracker().resetStatus();
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable()) {
            return false;
        }

        boolean var3 = this.server.isDedicated() && this.server.isPvpEnabled() && "fall".equals(var1.name);
        if (!var3 && this.spawnProtectionTicks > 0 && var1 != DamageSource.OUT_OF_WORLD) {
            return false;
        }

        if (var1 instanceof EntityDamageSource) {
            Entity var4 = var1.getAttacker();
            if (var4 instanceof PlayerEntity && !this.canAttack((PlayerEntity)var4)) {
                return false;
            }

            if (var4 instanceof ArrowEntity) {
                ArrowEntity var5 = (ArrowEntity)var4;
                if (var5.shooter instanceof PlayerEntity && !this.canAttack((PlayerEntity)var5.shooter)) {
                    return false;
                }
            }
        }

        return super.takeDamage(var1, var2);
    }

    @Override
    public boolean canAttack(PlayerEntity var1) {
        return !this.server.isPvpEnabled() ? false : super.canAttack(var1);
    }

    @Override
    public void changeDimension(int var1) {
        if (this.dimension == 1 && var1 == 1) {
            this.incrementStat(Achievements.LEAVE_THE_END);
            this.world.removeEntity(this);
            this.leavingTheEnd = true;
            this.networkHandler.sendPacket(new GameEventS2CPacket(4, 0.0F));
        } else {
            if (this.dimension == 0 && var1 == 1) {
                this.incrementStat(Achievements.ENTER_THE_END);
                Vec3i var2 = this.server.getWorld(var1).getForcedSpawnPoint();
                if (var2 != null) {
                    this.networkHandler.teleport(var2.x, var2.y, var2.z, 0.0F, 0.0F);
                }

                var1 = 1;
            } else {
                this.incrementStat(Achievements.ENTER_THE_NETHER);
            }

            this.server.getPlayerManager().changeDimension(this, var1);
            this.lastSentXp = -1;
            this.lastHealth = -1.0F;
            this.lastHungerLevel = -1;
        }
    }

    private void updateBlockEntity(BlockEntity var1) {
        if (var1 != null) {
            Packet var2 = var1.createUpdatePacket();
            if (var2 != null) {
                this.networkHandler.sendPacket(var2);
            }
        }
    }

    @Override
    public void sendPickup(Entity var1, int var2) {
        super.sendPickup(var1, var2);
        this.menu.updateListeners();
    }

    @Override
    public PlayerEntity__SleepAllowedStatus trySleep(int var1, int var2, int var3) {
        PlayerEntity__SleepAllowedStatus var4 = super.trySleep(var1, var2, var3);
        if (var4 == PlayerEntity__SleepAllowedStatus.OK) {
            PlayerSleepS2CPacket var5 = new PlayerSleepS2CPacket(this, var1, var2, var3);
            this.getServerWorld().getEntityMap().sendPacket(this, var5);
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.networkHandler.sendPacket(var5);
        }

        return var4;
    }

    @Override
    public void wakeUp(boolean var1, boolean var2, boolean var3) {
        if (this.isSleeping()) {
            this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationS2CPacket(this, 2));
        }

        super.wakeUp(var1, var2, var3);
        if (this.networkHandler != null) {
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    public void startRiding(Entity var1) {
        super.startRiding(var1);
        this.networkHandler.sendPacket(new AttachEntityS2CPacket(0, this, this.vehicle));
        this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3) {
    }

    public void handleFall(double var1, boolean var3) {
        super.checkFallDamage(var1, var3);
    }

    @Override
    public void openSignEditor(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            ((SignBlockEntity)var1).setPlayer(this);
            this.networkHandler.sendPacket(new OpenSignEditorS2CPacket(var1.x, var1.y, var1.z));
        }
    }

    private void incrementSyncId() {
        this.menuId = this.menuId % 100 + 1;
    }

    @Override
    public void openCraftingTableMenu(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 1, "Crafting", 9, true));
        this.menu = new CraftingTableMenu(this.inventory, this.world, var1, var2, var3);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openEnchantingTableMenu(int var1, int var2, int var3, String var4) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 4, var4 == null ? "" : var4, 9, var4 != null));
        this.menu = new EnchantingTableMenu(this.inventory, this.world, var1, var2, var3);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openAnvilMenu(int var1, int var2, int var3) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 8, "Repairing", 9, true));
        this.menu = new AnvilMenu(this.inventory, this.world, var1, var2, var3, this);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openChestMenu(Inventory var1) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 0, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new ChestMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openHopperMenu(HopperBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 9, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new HopperMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openHopperMinecartMenu(HopperMinecartEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 9, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new HopperMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openFurnaceMenu(FurnaceBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 2, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new FurnaceMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openDispenserMenu(DispenserBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler
            .sendPacket(
                new OpenInventoryMenuS2CPacket(
                    this.menuId, var1 instanceof DropperBlockEntity ? 10 : 3, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()
                )
            );
        this.menu = new DispenserMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openBrewingStandMenu(BrewingStandBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 5, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new BrewingStandMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openBeaconMenu(BeaconBlockEntity var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 7, var1.getInventoryName(), var1.getSize(), var1.hasCustomName()));
        this.menu = new BeaconMenu(this.inventory, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openTraderMenu(Trader var1, String var2) {
        this.incrementSyncId();
        this.menu = new TraderMenu(this.inventory, var1, this.world);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
        TraderInventory var3 = ((TraderMenu)this.menu).getTraderInventory();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 6, var2 == null ? "" : var2, var3.getSize(), var2 != null));
        TradeOffers var4 = var1.getOffers(this);
        if (var4 != null) {
            try {
                PacketByteBuf var5 = new PacketByteBuf(Unpooled.buffer());
                var5.writeInt(this.menuId);
                var4.serialize(var5);
                this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|TrList", var5));
            } catch (IOException var6) {
                LOGGER.error("Couldn't send trade list", var6);
            }
        }
    }

    @Override
    public void openHorseMenu(HorseBaseEntity var1, Inventory var2) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        this.networkHandler
            .sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, 11, var2.getInventoryName(), var2.getSize(), var2.hasCustomName(), var1.getNetworkId()));
        this.menu = new HorseMenu(this.inventory, var2, var1);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void onSlotChanged(InventoryMenu var1, int var2, ItemStack var3) {
        if (!(var1.getSlot(var2) instanceof CraftingResultSlot)) {
            if (!this.useItemCooldown) {
                this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(var1.networkId, var2, var3));
            }
        }
    }

    public void setMenu(InventoryMenu var1) {
        this.onMenuChanged(var1, var1.getItems());
    }

    @Override
    public void onMenuChanged(InventoryMenu var1, List var2) {
        this.networkHandler.sendPacket(new InventoryMenuContentS2CPacket(var1.networkId, var2));
        this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-1, -1, this.inventory.getCursorItem()));
    }

    @Override
    public void onDataChanged(InventoryMenu var1, int var2, int var3) {
        this.networkHandler.sendPacket(new InventoryMenuDataS2CPacket(var1.networkId, var2, var3));
    }

    @Override
    public void closeMenu() {
        this.networkHandler.sendPacket(new CloseInventoryMenuS2CPacket(this.menu.networkId));
        this.doCloseMenu();
    }

    public void use() {
        if (!this.useItemCooldown) {
            this.networkHandler.sendPacket(new InventoryMenuSlotContentS2CPacket(-1, -1, this.inventory.getCursorItem()));
        }
    }

    public void doCloseMenu() {
        this.menu.close(this);
        this.menu = this.playerMenu;
    }

    public void setPlayerInput(float var1, float var2, boolean var3, boolean var4) {
        if (this.vehicle != null) {
            if (var1 >= -1.0F && var1 <= 1.0F) {
                this.sidewaysSpeed = var1;
            }

            if (var2 >= -1.0F && var2 <= 1.0F) {
                this.forwardSpeed = var2;
            }

            this.jumping = var3;
            this.setSneaking(var4);
        }
    }

    @Override
    public void incrementStat(Stat var1, int var2) {
        if (var1 != null) {
            this.stats.increment(this, var1, var2);

            for (ScoreboardObjective var4 : this.getScoreboard().getObjectives(var1.getCriterion())) {
                this.getScoreboard().getScore(this.getName(), var4).increment();
            }

            if (this.stats.isDirty()) {
                this.stats.sendStats(this);
            }
        }
    }

    public void onDisconnect() {
        if (this.rider != null) {
            this.rider.startRiding(this);
        }

        if (this.sleeping) {
            this.wakeUp(true, false, false);
        }
    }

    public void markHealthDirty() {
        this.lastHealth = -1.0E8F;
    }

    @Override
    public void addMessage(Text var1) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    protected void finishUsingItem() {
        this.networkHandler.sendPacket(new EntityEventS2CPacket(this, (byte)9));
        super.finishUsingItem();
    }

    @Override
    public void setItemInUse(ItemStack var1, int var2) {
        super.setItemInUse(var1, var2);
        if (var1 != null && var1.getItem() != null && var1.getItem().getUseAction(var1) == UseAction.EAT) {
            this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationS2CPacket(this, 3));
        }
    }

    @Override
    public void copyFrom(PlayerEntity var1, boolean var2) {
        super.copyFrom(var1, var2);
        this.lastSentXp = -1;
        this.lastHealth = -1.0F;
        this.lastHungerLevel = -1;
        this.removedEntities.addAll(((ServerPlayerEntity)var1).removedEntities);
    }

    @Override
    protected void onStatusEffectApplied(StatusEffectInstance var1) {
        super.onStatusEffectApplied(var1);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getNetworkId(), var1));
    }

    @Override
    protected void onStatusEffectUpgraded(StatusEffectInstance var1, boolean var2) {
        super.onStatusEffectUpgraded(var1, var2);
        this.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(this.getNetworkId(), var1));
    }

    @Override
    protected void onStatusEffectRemoved(StatusEffectInstance var1) {
        super.onStatusEffectRemoved(var1);
        this.networkHandler.sendPacket(new EntityRemoveStatusEffectS2CPacket(this.getNetworkId(), var1));
    }

    @Override
    public void teleport(double var1, double var3, double var5) {
        this.networkHandler.teleport(var1, var3, var5, this.yaw, this.pitch);
    }

    @Override
    public void addCritParticles(Entity var1) {
        this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationS2CPacket(var1, 4));
    }

    @Override
    public void addEnchantedCritParticles(Entity var1) {
        this.getServerWorld().getEntityMap().sendPacketToAll(this, new EntityAnimationS2CPacket(var1, 5));
    }

    @Override
    public void syncAbilities() {
        if (this.networkHandler != null) {
            this.networkHandler.sendPacket(new PlayerAbilitiesS2CPacket(this.abilities));
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void setGameMode(WorldSettings__GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.networkHandler.sendPacket(new GameEventS2CPacket(3, var1.getId()));
    }

    @Override
    public void sendMessage(Text var1) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        if ("seed".equals(var2) && !this.server.isDedicated()) {
            return true;
        } else if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2)) {
            return this.server.getPlayerManager().isOp(this.getName()) ? this.server.getOpPermissionLevel() >= var1 : false;
        } else {
            return true;
        }
    }

    public String getIp() {
        String var1 = this.networkHandler.connection.getAddress().toString();
        var1 = var1.substring(var1.indexOf("/") + 1);
        return var1.substring(0, var1.indexOf(":"));
    }

    public void updateSettings(ClientSettingsC2SPacket var1) {
        this.language = var1.getLanguage();
        int var2 = 256 >> var1.getViewDistance();
        if (var2 > 3 && var2 < 20) {
        }

        this.chatVisibility = var1.getChatVisibility();
        this.chatColors = var1.getChatColors();
        if (this.server.isSingleplayer() && this.server.getUsername().equals(this.getName())) {
            this.server.setDifficulty(var1.getDifficulty());
        }

        this.setHidesCape(1, !var1.getShowCape());
    }

    public PlayerEntity__ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public void sendResourcePack(String var1) {
        this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|RPack", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    public Vec3i getCommandSourceBlockPos() {
        return new Vec3i(MathHelper.floor(this.x), MathHelper.floor(this.y + 0.5), MathHelper.floor(this.z));
    }

    public void updateLastActionTime() {
        this.lastActionTime = MinecraftServer.getTimeMillis();
    }

    public ServerPlayerStats getStats() {
        return this.stats;
    }

    public void sendRemoveEntity(Entity var1) {
        if (var1 instanceof PlayerEntity) {
            this.networkHandler.sendPacket(new RemoveEntitiesS2CPacket(var1.getNetworkId()));
        } else {
            this.removedEntities.add(var1.getNetworkId());
        }
    }
}

