package net.minecraft.server.entity.living.player;

import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.FenceBlock;
import net.minecraft.block.FenceGateBlock;
import net.minecraft.block.WallBlock;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.SignBlockEntity;
import net.minecraft.block.material.Material;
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
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.ChestMenu;
import net.minecraft.inventory.menu.HorseMenu;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.inventory.menu.InventoryMenuListener;
import net.minecraft.inventory.menu.LockableMenuProvider;
import net.minecraft.inventory.menu.MenuProvider;
import net.minecraft.inventory.menu.TraderMenu;
import net.minecraft.inventory.slot.CraftingResultSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.NetworkSyncedItem;
import net.minecraft.item.UseAction;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.play.ClientSettingsC2SPacket;
import net.minecraft.network.packet.s2c.play.AttachEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.CameraS2CPacket;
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
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerCombatS2CPacket__Event;
import net.minecraft.network.packet.s2c.play.PlayerHealthS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSleepS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.RemoveEntitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.SoundEventS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunkS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldChunksS2CPacket;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
import net.minecraft.scoreboard.criterion.ScoreboardCriterion;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.AbstractTeam__Visibility;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.OpEntry;
import net.minecraft.server.ServerPlayerInteractionManager;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stat;
import net.minecraft.stat.Stats;
import net.minecraft.stat.achievement.Achievements;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.AchievementProgress;
import net.minecraft.util.crash.CrashException;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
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
    public final List pendingChunks = Lists.newLinkedList();
    private final List removedEntities = Lists.newLinkedList();
    private final ServerPlayerStats stats;
    private float completeHealth = Float.MIN_VALUE;
    private float lastHealth = -1.0E8F;
    private int lastHungerLevel = -99999999;
    private boolean wasHungry = true;
    private int lastSentXp = -99999999;
    private int spawnProtectionTicks = 60;
    private PlayerEntity__ChatVisibility chatVisibility;
    private boolean chatColors = true;
    private long lastActionTime = System.currentTimeMillis();
    private Entity camera = null;
    private int menuId;
    public boolean useItemCooldown;
    public int ping;
    public boolean leavingTheEnd;

    public ServerPlayerEntity(MinecraftServer var1, ServerWorld var2, GameProfile var3, ServerPlayerInteractionManager var4) {
        super(var2, var3);
        var4.player = this;
        this.interactionManager = var4;
        BlockPos var5 = var2.getSpawnPoint();
        if (!var2.dimension.hasNoSky() && var2.getData().getDefaultGamemode() != WorldSettings__GameMode.ADVENTURE) {
            int var6 = Math.max(5, var1.getSpawnProtectionRadius() - 6);
            int var7 = MathHelper.floor(var2.getWorldBorder().getDistanceFrom(var5.getX(), var5.getZ()));
            if (var7 < var6) {
                var6 = var7;
            }

            if (var7 <= 1) {
                var6 = 1;
            }

            var5 = var2.getSurfaceHeight(var5.add(this.random.nextInt(var6 * 2) - var6, 0, this.random.nextInt(var6 * 2) - var6));
        }

        this.server = var1;
        this.stats = var1.getPlayerManager().getStats(this);
        this.stepHeight = 0.0F;
        this.refreshPositionAndAngles(var5, 0.0F, 0.0F);

        while (!var2.getCollisions(this, this.getShape()).isEmpty() && this.y < 255.0) {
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

    @Override
    public void applyEnchantmentCosts(int var1) {
        super.applyEnchantmentCosts(var1);
        this.lastSentXp = -1;
    }

    public void initMenu() {
        this.menu.addListener(this);
    }

    @Override
    public void enterCombat() {
        super.enterCombat();
        this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket__Event.ENTER_COMBAT));
    }

    @Override
    public void endCombat() {
        super.endCombat();
        this.networkHandler.sendPacket(new PlayerCombatS2CPacket(this.getDamageTracker(), PlayerCombatS2CPacket__Event.END_COMBAT));
    }

    @Override
    public void tick() {
        this.interactionManager.tick();
        this.spawnProtectionTicks--;
        if (this.invulnerableTimer > 0) {
            this.invulnerableTimer--;
        }

        this.menu.updateListeners();
        if (!this.world.isClient && !this.menu.isValid(this)) {
            this.closeMenu();
            this.menu = this.playerMenu;
        }

        while (!this.removedEntities.isEmpty()) {
            int var1 = Math.min(this.removedEntities.size(), Integer.MAX_VALUE);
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
            ArrayList var6 = Lists.newArrayList();
            Iterator var8 = this.pendingChunks.iterator();
            ArrayList var9 = Lists.newArrayList();

            while (var8.hasNext() && var6.size() < 10) {
                ChunkPos var10 = (ChunkPos)var8.next();
                if (var10 != null) {
                    if (this.world.isChunkLoaded(new BlockPos(var10.x << 4, 0, var10.z << 4))) {
                        WorldChunk var5 = this.world.getChunkAt(var10.x, var10.z);
                        if (var5.isPopulated()) {
                            var6.add(var5);
                            var9.addAll(((ServerWorld)this.world).getBlockEntities(var10.x * 16, 0, var10.z * 16, var10.x * 16 + 16, 256, var10.z * 16 + 16));
                            var8.remove();
                        }
                    }
                } else {
                    var8.remove();
                }
            }

            if (!var6.isEmpty()) {
                if (var6.size() == 1) {
                    this.networkHandler.sendPacket(new WorldChunkS2CPacket((WorldChunk)var6.get(0), true, 65535));
                } else {
                    this.networkHandler.sendPacket(new WorldChunksS2CPacket(var6));
                }

                for (BlockEntity var13 : var9) {
                    this.updateBlockEntity(var13);
                }

                for (WorldChunk var14 : var6) {
                    this.getServerWorld().getEntityMap().addPlayer(this, var14);
                }
            }
        }

        Entity var7 = this.getCamera();
        if (var7 != this) {
            if (!var7.isAlive()) {
                this.setCamera(this);
            } else {
                this.updatePositionAndAngles(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
                this.server.getPlayerManager().move(this);
                if (this.isSneaking()) {
                    this.setCamera(this);
                }
            }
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
        Biome var1 = this.world.getBiome(new BlockPos(MathHelper.floor(this.x), 0, MathHelper.floor(this.z)));
        String var2 = var1.name;
        AchievementProgress var3 = (AchievementProgress)this.getStats().getProgress(Achievements.ENTER_ALL_BIOMES);
        if (var3 == null) {
            var3 = (AchievementProgress)this.getStats().setProgress(Achievements.ENTER_ALL_BIOMES, new AchievementProgress());
        }

        var3.add(var2);
        if (this.getStats().hasParentAchievement(Achievements.ENTER_ALL_BIOMES) && var3.size() >= Biome.EXPLORABLE.size()) {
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

    @Override
    public void die(DamageSource var1) {
        if (this.world.getGameRules().getBoolean("showDeathMessages")) {
            AbstractTeam var2 = this.getScoreboardTeam();
            if (var2 == null || var2.getDeathMessageVisibility() == AbstractTeam__Visibility.ALWAYS) {
                this.server.getPlayerManager().sendSystemMessage(this.getDamageTracker().getDeathMessage());
            } else if (var2.getDeathMessageVisibility() == AbstractTeam__Visibility.HIDE_FOR_OTHER_TEAMS) {
                this.server.getPlayerManager().sendMessageToTeamMembers(this, this.getDamageTracker().getDeathMessage());
            } else if (var2.getDeathMessageVisibility() == AbstractTeam__Visibility.HIDE_FOR_OWN_TEAM) {
                this.server.getPlayerManager().sendMessageToNonTeamMembers(this, this.getDamageTracker().getDeathMessage());
            }
        }

        if (!this.world.getGameRules().getBoolean("keepInventory")) {
            this.inventory.dropAll();
        }

        for (ScoreboardObjective var4 : this.world.getScoreboard().getObjectives(ScoreboardCriterion.DEATH_COUNT)) {
            ScoreboardScore var5 = this.getScoreboard().getScore(this.getName(), var4);
            var5.increment();
        }

        LivingEntity var7 = this.getLastAttacker();
        if (var7 != null) {
            int var8 = Entities.getId(var7);
            Entities__SpawnEggData var9 = (Entities__SpawnEggData)Entities.SPAWN_EGG_DATA.get(var8);
            if (var9 != null) {
                this.incrementStat(var9.entityKilledByStat);
            }

            var7.takeKillScore(this, this.score);
        }

        this.incrementStat(Stats.DEATHS);
        this.clearStat(Stats.TIME_SINCE_DEATH);
        this.getDamageTracker().resetStatus();
    }

    @Override
    public boolean takeDamage(DamageSource var1, float var2) {
        if (this.isInvulnerable(var1)) {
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
                BlockPos var2 = this.server.getWorld(var1).getForcedSpawnPoint();
                if (var2 != null) {
                    this.networkHandler.teleport(var2.getX(), var2.getY(), var2.getZ(), 0.0F, 0.0F);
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

    @Override
    public boolean broadcastTo(ServerPlayerEntity var1) {
        if (var1.isSpectator()) {
            return this.getCamera() == this;
        } else {
            return this.isSpectator() ? false : super.broadcastTo(var1);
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
    public PlayerEntity__SleepAllowedStatus trySleep(BlockPos var1) {
        PlayerEntity__SleepAllowedStatus var2 = super.trySleep(var1);
        if (var2 == PlayerEntity__SleepAllowedStatus.OK) {
            PlayerSleepS2CPacket var3 = new PlayerSleepS2CPacket(this, var1);
            this.getServerWorld().getEntityMap().sendPacket(this, var3);
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
            this.networkHandler.sendPacket(var3);
        }

        return var2;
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
        Entity var2 = this.vehicle;
        super.startRiding(var1);
        if (var1 != var2) {
            this.networkHandler.sendPacket(new AttachEntityS2CPacket(0, this, this.vehicle));
            this.networkHandler.teleport(this.x, this.y, this.z, this.yaw, this.pitch);
        }
    }

    @Override
    protected void checkFallDamage(double var1, boolean var3, Block var4, BlockPos var5) {
    }

    public void handleFall(double var1, boolean var3) {
        int var4 = MathHelper.floor(this.x);
        int var5 = MathHelper.floor(this.y - 0.2F);
        int var6 = MathHelper.floor(this.z);
        BlockPos var7 = new BlockPos(var4, var5, var6);
        Block var8 = this.world.getBlockState(var7).getBlock();
        if (var8.getMaterial() == Material.AIR) {
            Block var9 = this.world.getBlockState(var7.down()).getBlock();
            if (var9 instanceof FenceBlock || var9 instanceof WallBlock || var9 instanceof FenceGateBlock) {
                var7 = var7.down();
                var8 = this.world.getBlockState(var7).getBlock();
            }
        }

        super.checkFallDamage(var1, var3, var8, var7);
    }

    @Override
    public void openSignEditor(BlockEntity var1) {
        if (var1 instanceof SignBlockEntity) {
            ((SignBlockEntity)var1).setPlayer(this);
            BlockPos var2 = var1.getPos();
            this.networkHandler.sendPacket(new OpenSignEditorS2CPacket(var2));
        }
    }

    private void incrementSyncId() {
        this.menuId = this.menuId % 100 + 1;
    }

    @Override
    public void openMenu(MenuProvider var1) {
        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, var1.getMenuType(), var1.getDisplayName()));
        this.menu = var1.createMenu(this.inventory, this);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openChestMenu(Inventory var1) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        if (var1 instanceof LockableMenuProvider) {
            LockableMenuProvider var2 = (LockableMenuProvider)var1;
            if (var2.isLocked() && !this.canUnlockInventory(var2.getLock()) && !this.isSpectator()) {
                this.networkHandler.sendPacket(new ChatMessageS2CPacket(new TranslatableText("container.isLocked", var1.getDisplayName()), (byte)2));
                this.networkHandler.sendPacket(new SoundEventS2CPacket("random.door_close", this.x, this.y, this.z, 1.0F, 1.0F));
                return;
            }
        }

        this.incrementSyncId();
        if (var1 instanceof MenuProvider) {
            this.networkHandler
                .sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, ((MenuProvider)var1).getMenuType(), var1.getDisplayName(), var1.getSize()));
            this.menu = ((MenuProvider)var1).createMenu(this.inventory, this);
        } else {
            this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, "minecraft:container", var1.getDisplayName(), var1.getSize()));
            this.menu = new ChestMenu(this.inventory, var1, this);
        }

        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openTraderMenu(Trader var1) {
        this.incrementSyncId();
        this.menu = new TraderMenu(this.inventory, var1, this.world);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
        TraderInventory var2 = ((TraderMenu)this.menu).getTraderInventory();
        Text var3 = var1.getDisplayName();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, "minecraft:villager", var3, var2.getSize()));
        TradeOffers var4 = var1.getOffers(this);
        if (var4 != null) {
            PacketByteBuf var5 = new PacketByteBuf(Unpooled.buffer());

            try {
                var5.writeInt(this.menuId);
                var4.serialize(var5);
                this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|TrList", var5));
            } catch (IOException var10) {
                LOGGER.error("Couldn't send trade list", var10);
            } finally {
                var5.release();
            }
        }
    }

    @Override
    public void openHorseMenu(HorseBaseEntity var1, Inventory var2) {
        if (this.menu != this.playerMenu) {
            this.closeMenu();
        }

        this.incrementSyncId();
        this.networkHandler.sendPacket(new OpenInventoryMenuS2CPacket(this.menuId, "EntityHorse", var2.getDisplayName(), var2.getSize(), var1.getNetworkId()));
        this.menu = new HorseMenu(this.inventory, var2, var1, this);
        this.menu.networkId = this.menuId;
        this.menu.addListener(this);
    }

    @Override
    public void openEditBookScreen(ItemStack var1) {
        Item var2 = var1.getItem();
        if (var2 == Items.WRITTEN_BOOK) {
            this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|BOpen", new byte[0]));
        }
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
    public void updateData(InventoryMenu var1, Inventory var2) {
        for (int var3 = 0; var3 < var2.getDataSize(); var3++) {
            this.networkHandler.sendPacket(new InventoryMenuDataS2CPacket(var1.networkId, var3, var2.getData(var3)));
        }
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
                this.getScoreboard().getScore(this.getName(), var4).increase(var2);
            }

            if (this.stats.isDirty()) {
                this.stats.sendStats(this);
            }
        }
    }

    @Override
    public void clearStat(Stat var1) {
        if (var1 != null) {
            this.stats.set(this, var1, 0);

            for (ScoreboardObjective var3 : this.getScoreboard().getObjectives(var1.getCriterion())) {
                this.getScoreboard().getScore(this.getName(), var3).set(0);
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
            this.updateVisibility();
        }
    }

    public ServerWorld getServerWorld() {
        return (ServerWorld)this.world;
    }

    @Override
    public void setGameMode(WorldSettings__GameMode var1) {
        this.interactionManager.setGameMode(var1);
        this.networkHandler.sendPacket(new GameEventS2CPacket(3, var1.getId()));
        if (var1 == WorldSettings__GameMode.SPECTATOR) {
            this.startRiding(null);
        } else {
            this.setCamera(this);
        }

        this.syncAbilities();
        this.markEffects();
    }

    @Override
    public boolean isSpectator() {
        return this.interactionManager.getGameMode() == WorldSettings__GameMode.SPECTATOR;
    }

    @Override
    public void sendMessage(Text var1) {
        this.networkHandler.sendPacket(new ChatMessageS2CPacket(var1));
    }

    @Override
    public boolean canUseCommand(int var1, String var2) {
        if ("seed".equals(var2) && !this.server.isDedicated()) {
            return true;
        }

        if (!"tell".equals(var2) && !"help".equals(var2) && !"me".equals(var2) && !"trigger".equals(var2)) {
            if (this.server.getPlayerManager().isOp(this.getGameProfile())) {
                OpEntry var3 = (OpEntry)this.server.getPlayerManager().getOps().get(this.getGameProfile());
                return var3 != null ? var3.getPermissionLevel() >= var1 : this.server.getOpPermissionLevel() >= var1;
            } else {
                return false;
            }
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
        this.chatVisibility = var1.getChatVisibility();
        this.chatColors = var1.getChatColors();
        this.getSyncedData().update(10, (byte)var1.getModelParts());
    }

    public PlayerEntity__ChatVisibility getChatVisibility() {
        return this.chatVisibility;
    }

    public void sendResourcePack(String var1) {
        this.networkHandler.sendPacket(new CustomPayloadS2CPacket("MC|RPack", var1.getBytes(Charsets.UTF_8)));
    }

    @Override
    public BlockPos getCommandSourceBlockPos() {
        return new BlockPos(this.x, this.y + 0.5, this.z);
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

    @Override
    protected void updateVisibility() {
        if (this.isSpectator()) {
            this.clearEffectParticles();
            this.setInvisible(true);
        } else {
            super.updateVisibility();
        }

        this.getServerWorld().getEntityMap().updateVisibility(this);
    }

    public Entity getCamera() {
        return this.camera == null ? this : this.camera;
    }

    public void setCamera(Entity var1) {
        Entity var2 = this.getCamera();
        this.camera = var1 == null ? this : var1;
        if (var2 != this.camera) {
            this.networkHandler.sendPacket(new CameraS2CPacket(this.camera));
            this.teleport(this.camera.x, this.camera.y, this.camera.z);
        }
    }

    @Override
    public void attack(Entity var1) {
        if (this.interactionManager.getGameMode() == WorldSettings__GameMode.SPECTATOR) {
            this.setCamera(var1);
        } else {
            super.attack(var1);
        }
    }

    public long getLastActionTime() {
        return this.lastActionTime;
    }

    public Text getPlayerListName() {
        return null;
    }
}

