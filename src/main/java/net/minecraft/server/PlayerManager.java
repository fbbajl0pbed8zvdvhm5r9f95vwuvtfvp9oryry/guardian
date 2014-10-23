package net.minecraft.server;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket__Action;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket__Type;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.team.AbstractTeam;
import net.minecraft.scoreboard.team.Team;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.network.handler.ServerPlayNetworkHandler;
import net.minecraft.server.scoreboard.ServerScoreboard;
import net.minecraft.server.stat.ServerPlayerStats;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.Stats;
import net.minecraft.text.Formatting;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.storage.PlayerDataStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PlayerManager {
    public static final File PLAYER_BANS_FILE = new File("banned-players.json");
    public static final File IP_BANS_FILE = new File("banned-ips.json");
    public static final File OPS_FILE = new File("ops.json");
    public static final File WHITELIST_FILE = new File("whitelist.json");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer server;
    private final List players = Lists.newArrayList();
    private final Map playersByUuid = Maps.newHashMap();
    private final PlayerBans bans = new PlayerBans(PLAYER_BANS_FILE);
    private final IpBans ipBans = new IpBans(IP_BANS_FILE);
    private final Ops ops = new Ops(OPS_FILE);
    private final Whitelist whitelist = new Whitelist(WHITELIST_FILE);
    private final Map stats = Maps.newHashMap();
    private PlayerDataStorage dataStorage;
    private boolean enforceWhitelist;
    protected int maxPlayerCount;
    private int viewDistance;
    private WorldSettings__GameMode defaultGameMode;
    private boolean allowCommands;
    private int pingUpdateTime;

    public PlayerManager(MinecraftServer var1) {
        this.server = var1;
        this.bans.setEnabled(false);
        this.ipBans.setEnabled(false);
        this.maxPlayerCount = 8;
    }

    public void onLogin(Connection var1, ServerPlayerEntity var2) {
        GameProfile var3 = var2.getGameProfile();
        GameProfileCache var4 = this.server.getGameProfileCache();
        GameProfile var5 = var4.get(var3.getId());
        String var6 = var5 == null ? var3.getName() : var5.getName();
        var4.add(var3);
        NbtCompound var7 = this.load(var2);
        var2.setWorld(this.server.getWorld(var2.dimension));
        var2.interactionManager.setWorld((ServerWorld)var2.world);
        String var8 = "local";
        if (var1.getAddress() != null) {
            var8 = var1.getAddress().toString();
        }

        LOGGER.info(var2.getName() + "[" + var8 + "] logged in with entity id " + var2.getNetworkId() + " at (" + var2.x + ", " + var2.y + ", " + var2.z + ")");
        ServerWorld var9 = this.server.getWorld(var2.dimension);
        WorldData var10 = var9.getData();
        BlockPos var11 = var9.getSpawnPoint();
        this.copyGameMode(var2, null, var9);
        ServerPlayNetworkHandler var12 = new ServerPlayNetworkHandler(this.server, var1, var2);
        var12.sendPacket(
            new LoginS2CPacket(
                var2.getNetworkId(),
                var2.interactionManager.getGameMode(),
                var10.isHardcore(),
                var9.dimension.getId(),
                var9.getDifficulty(),
                this.getMaxCount(),
                var10.getGeneratorType(),
                var9.getGameRules().getBoolean("reducedDebugInfo")
            )
        );
        var12.sendPacket(new CustomPayloadS2CPacket("MC|Brand", new PacketByteBuf(Unpooled.buffer()).writeString(this.getServer().getServerModName())));
        var12.sendPacket(new DifficultyS2CPacket(var10.getDifficulty(), var10.isDifficultyLocked()));
        var12.sendPacket(new SpawnPointS2CPacket(var11));
        var12.sendPacket(new PlayerAbilitiesS2CPacket(var2.abilities));
        var12.sendPacket(new SelectSlotS2CPacket(var2.inventory.selectedSlot));
        var2.getStats().markAllDirty();
        var2.getStats().sendAchievements(var2);
        this.updateScoreboard((ServerScoreboard)var9.getScoreboard(), var2);
        this.server.forcePlayerSampleUpdate();
        TranslatableText var13;
        if (!var2.getName().equalsIgnoreCase(var6)) {
            var13 = new TranslatableText("multiplayer.player.joined.renamed", var2.getDisplayName(), var6);
        } else {
            var13 = new TranslatableText("multiplayer.player.joined", var2.getDisplayName());
        }

        var13.getStyle().setColor(Formatting.YELLOW);
        this.sendSystemMessage(var13);
        this.add(var2);
        var12.teleport(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.sendWorldInfo(var2, var9);
        if (this.server.getResourcePackUrl().length() > 0) {
            var2.sendResourcePack(this.server.getResourcePackUrl(), this.server.getResourcePackHash());
        }

        for (StatusEffectInstance var15 : var2.getStatusEffects()) {
            var12.sendPacket(new EntityStatusEffectS2CPacket(var2.getNetworkId(), var15));
        }

        var2.initMenu();
        if (var7 != null && var7.contains("Riding", 10)) {
            Entity var16 = Entities.create(var7.getCompound("Riding"), var9);
            if (var16 != null) {
                var16.teleporting = true;
                var9.addEntity(var16);
                var2.startRiding(var16);
                var16.teleporting = false;
            }
        }
    }

    protected void updateScoreboard(ServerScoreboard var1, ServerPlayerEntity var2) {
        HashSet var3 = Sets.newHashSet();

        for (Team var5 : var1.getTeams()) {
            var2.networkHandler.sendPacket(new TeamS2CPacket(var5, 0));
        }

        for (int var9 = 0; var9 < 19; var9++) {
            ScoreboardObjective var10 = var1.getDisplayObjective(var9);
            if (var10 != null && !var3.contains(var10)) {
                for (Packet var8 : var1.createStartDisplayingObjectivePackets(var10)) {
                    var2.networkHandler.sendPacket(var8);
                }

                var3.add(var10);
            }
        }
    }

    public void setWorld(ServerWorld[] var1) {
        this.dataStorage = var1[0].getStorage().getPlayerDataStorage();
        var1[0].getWorldBorder().addListener(new PlayerManager__79211782(this));
    }

    public void onChangedDimension(ServerPlayerEntity var1, ServerWorld var2) {
        ServerWorld var3 = var1.getServerWorld();
        if (var2 != null) {
            var2.getChunkMap().removePlayer(var1);
        }

        var3.getChunkMap().addPlayer(var1);
        var3.chunkCache.loadChunk((int)var1.x >> 4, (int)var1.z >> 4);
    }

    public int getViewDistance() {
        return ChunkMap.getViewDistance(this.getChunkViewDistance());
    }

    public NbtCompound load(ServerPlayerEntity var1) {
        NbtCompound var2 = this.server.worlds[0].getData().getPlayerData();
        NbtCompound var3;
        if (var1.getName().equals(this.server.getUsername()) && var2 != null) {
            var1.readNbt(var2);
            var3 = var2;
            LOGGER.debug("loading single player");
        } else {
            var3 = this.dataStorage.loadPlayerData(var1);
        }

        return var3;
    }

    protected void save(ServerPlayerEntity var1) {
        this.dataStorage.savePlayerData(var1);
        ServerPlayerStats var2 = (ServerPlayerStats)this.stats.get(var1.getUuid());
        if (var2 != null) {
            var2.save();
        }
    }

    public void add(ServerPlayerEntity var1) {
        this.players.add(var1);
        this.playersByUuid.put(var1.getUuid(), var1);
        this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action.ADD_PLAYER, var1));
        ServerWorld var2 = this.server.getWorld(var1.dimension);
        var2.addEntity(var1);
        this.onChangedDimension(var1, null);

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            var1.networkHandler.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action.ADD_PLAYER, var4));
        }
    }

    public void move(ServerPlayerEntity var1) {
        var1.getServerWorld().getChunkMap().movePlayer(var1);
    }

    public void remove(ServerPlayerEntity var1) {
        var1.incrementStat(Stats.GAMES_LEFT);
        this.save(var1);
        ServerWorld var2 = var1.getServerWorld();
        if (var1.vehicle != null) {
            var2.removeEntityNow(var1.vehicle);
            LOGGER.debug("removing player mount");
        }

        var2.removeEntity(var1);
        var2.getChunkMap().removePlayer(var1);
        this.players.remove(var1);
        UUID var3 = var1.getUuid();
        ServerPlayerEntity var4 = (ServerPlayerEntity)this.playersByUuid.get(var3);
        if (var4 == var1) {
            this.playersByUuid.remove(var3);
            this.stats.remove(var3);
        } else {
            this.playersByUuid.put(var3, var1);
        }

        this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action.REMOVE_PLAYER, var1));
    }

    public String canLogin(SocketAddress var1, GameProfile var2) {
        if (this.bans.isBanned(var2)) {
            PlayerBanEntry var5 = (PlayerBanEntry)this.bans.get(var2);
            String var6 = "You are banned from this server!\nReason: " + var5.getReason();
            if (var5.getExpirationDate() != null) {
                var6 = var6 + "\nYour ban will be removed on " + DATE_FORMAT.format(var5.getExpirationDate());
            }

            return var6;
        } else {
            if (!this.isWhitelisted(var2)) {
                return "You are not white-listed on this server!";
            }

            if (this.ipBans.isBanned(var1)) {
                IpBanEntry var3 = this.ipBans.get(var1);
                String var4 = "Your IP address is banned from this server!\nReason: " + var3.getReason();
                if (var3.getExpirationDate() != null) {
                    var4 = var4 + "\nYour ban will be removed on " + DATE_FORMAT.format(var3.getExpirationDate());
                }

                return var4;
            } else {
                return this.players.size() >= this.maxPlayerCount ? "The server is full!" : null;
            }
        }
    }

    public ServerPlayerEntity createForLogin(GameProfile var1) {
        UUID var2 = PlayerEntity.getUuid(var1);
        ArrayList var3 = Lists.newArrayList();

        for (int var4 = 0; var4 < this.players.size(); var4++) {
            ServerPlayerEntity var5 = (ServerPlayerEntity)this.players.get(var4);
            if (var5.getUuid().equals(var2)) {
                var3.add(var5);
            }
        }

        ServerPlayerEntity var7 = (ServerPlayerEntity)this.playersByUuid.get(var1.getId());
        if (var7 != null && !var3.contains(var7)) {
            var3.add(var7);
        }

        for (ServerPlayerEntity var6 : var3) {
            var6.networkHandler.disconnect("You logged in from another location");
        }

        ServerPlayerInteractionManager var9;
        if (this.server.isDemo()) {
            var9 = new DemoServerPlayerInteractionManager(this.server.getWorld(0));
        } else {
            var9 = new ServerPlayerInteractionManager(this.server.getWorld(0));
        }

        return new ServerPlayerEntity(this.server, this.server.getWorld(0), var1, var9);
    }

    public ServerPlayerEntity respawn(ServerPlayerEntity var1, int var2, boolean var3) {
        var1.getServerWorld().getEntityMap().onPlayerRespawn(var1);
        var1.getServerWorld().getEntityMap().onEntityRemoved(var1);
        var1.getServerWorld().getChunkMap().removePlayer(var1);
        this.players.remove(var1);
        this.server.getWorld(var1.dimension).removeEntityNow(var1);
        BlockPos var4 = var1.getSpawnPoint();
        boolean var5 = var1.isRespawnForced();
        var1.dimension = var2;
        ServerPlayerInteractionManager var6;
        if (this.server.isDemo()) {
            var6 = new DemoServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        } else {
            var6 = new ServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        }

        ServerPlayerEntity var7 = new ServerPlayerEntity(this.server, this.server.getWorld(var1.dimension), var1.getGameProfile(), var6);
        var7.networkHandler = var1.networkHandler;
        var7.copyFrom(var1, var3);
        var7.setNetworkId(var1.getNetworkId());
        var7.copyCommandResults(var1);
        ServerWorld var8 = this.server.getWorld(var1.dimension);
        this.copyGameMode(var7, var1, var8);
        if (var4 != null) {
            BlockPos var9 = PlayerEntity.loadSpawnPoint(this.server.getWorld(var1.dimension), var4, var5);
            if (var9 != null) {
                var7.setPositionAndAngles(var9.getX() + 0.5F, var9.getY() + 0.1F, var9.getZ() + 0.5F, 0.0F, 0.0F);
                var7.setSpawnPoint(var4, var5);
            } else {
                var7.networkHandler.sendPacket(new GameEventS2CPacket(0, 0.0F));
            }
        }

        var8.chunkCache.loadChunk((int)var7.x >> 4, (int)var7.z >> 4);

        while (!var8.getCollisions(var7, var7.getShape()).isEmpty() && var7.y < 256.0) {
            var7.setPosition(var7.x, var7.y + 1.0, var7.z);
        }

        var7.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var7.dimension, var7.world.getDifficulty(), var7.world.getData().getGeneratorType(), var7.interactionManager.getGameMode()
                )
            );
        BlockPos var10 = var8.getSpawnPoint();
        var7.networkHandler.teleport(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
        var7.networkHandler.sendPacket(new SpawnPointS2CPacket(var10));
        var7.networkHandler.sendPacket(new PlayerXpS2CPacket(var7.xpProgress, var7.xp, var7.xpLevel));
        this.sendWorldInfo(var7, var8);
        var8.getChunkMap().addPlayer(var7);
        var8.addEntity(var7);
        this.players.add(var7);
        this.playersByUuid.put(var7.getUuid(), var7);
        var7.initMenu();
        var7.setHealth(var7.getHealth());
        return var7;
    }

    public void changeDimension(ServerPlayerEntity var1, int var2) {
        int var3 = var1.dimension;
        ServerWorld var4 = this.server.getWorld(var1.dimension);
        var1.dimension = var2;
        ServerWorld var5 = this.server.getWorld(var1.dimension);
        var1.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var1.dimension, var1.world.getDifficulty(), var1.world.getData().getGeneratorType(), var1.interactionManager.getGameMode()
                )
            );
        var4.removeEntityNow(var1);
        var1.removed = false;
        this.changeDimension(var1, var3, var4, var5);
        this.onChangedDimension(var1, var4);
        var1.networkHandler.teleport(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
        var1.interactionManager.setWorld(var5);
        this.sendWorldInfo(var1, var5);
        this.sendPlayerInfo(var1);

        for (StatusEffectInstance var7 : var1.getStatusEffects()) {
            var1.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(var1.getNetworkId(), var7));
        }
    }

    public void changeDimension(Entity var1, int var2, ServerWorld var3, ServerWorld var4) {
        double var5 = var1.x;
        double var7 = var1.z;
        double var9 = 8.0;
        float var11 = var1.yaw;
        var3.profiler.push("moving");
        if (var1.dimension == -1) {
            var5 = MathHelper.clamp(var5 / var9, var4.getWorldBorder().getMinX() + 16.0, var4.getWorldBorder().getMaxX() - 16.0);
            var7 = MathHelper.clamp(var7 / var9, var4.getWorldBorder().getMinZ() + 16.0, var4.getWorldBorder().getMaxZ() - 16.0);
            var1.setPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.tickEntity(var1, false);
            }
        } else if (var1.dimension == 0) {
            var5 = MathHelper.clamp(var5 * var9, var4.getWorldBorder().getMinX() + 16.0, var4.getWorldBorder().getMaxX() - 16.0);
            var7 = MathHelper.clamp(var7 * var9, var4.getWorldBorder().getMinZ() + 16.0, var4.getWorldBorder().getMaxZ() - 16.0);
            var1.setPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.tickEntity(var1, false);
            }
        } else {
            BlockPos var12;
            if (var2 == 1) {
                var12 = var4.getSpawnPoint();
            } else {
                var12 = var4.getForcedSpawnPoint();
            }

            var5 = var12.getX();
            var1.y = var12.getY();
            var7 = var12.getZ();
            var1.setPositionAndAngles(var5, var1.y, var7, 90.0F, 0.0F);
            if (var1.isAlive()) {
                var3.tickEntity(var1, false);
            }
        }

        var3.profiler.pop();
        if (var2 != 1) {
            var3.profiler.push("placing");
            var5 = MathHelper.clamp((int)var5, -29999872, 29999872);
            var7 = MathHelper.clamp((int)var7, -29999872, 29999872);
            if (var1.isAlive()) {
                var1.setPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
                var4.getPortalForcer().onDimensionChanged(var1, var11);
                var4.addEntity(var1);
                var4.tickEntity(var1, false);
            }

            var3.profiler.pop();
        }

        var1.setWorld(var4);
    }

    public void tick() {
        if (++this.pingUpdateTime > 600) {
            this.sendPacket(new PlayerInfoS2CPacket(PlayerInfoS2CPacket__Action.UPDATE_PING, this.players));
            this.pingUpdateTime = 0;
        }
    }

    public void sendPacket(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ((ServerPlayerEntity)this.players.get(var2)).networkHandler.sendPacket(var1);
        }
    }

    public void sendPacket(Packet var1, int var2) {
        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            if (var4.dimension == var2) {
                var4.networkHandler.sendPacket(var1);
            }
        }
    }

    public void sendMessageToTeamMembers(PlayerEntity var1, Text var2) {
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var3 != null) {
            for (String var6 : var3.getMembers()) {
                ServerPlayerEntity var7 = this.get(var6);
                if (var7 != null && var7 != var1) {
                    var7.sendMessage(var2);
                }
            }
        }
    }

    public void sendMessageToNonTeamMembers(PlayerEntity var1, Text var2) {
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var3 == null) {
            this.sendSystemMessage(var2);
        } else {
            for (int var4 = 0; var4 < this.players.size(); var4++) {
                ServerPlayerEntity var5 = (ServerPlayerEntity)this.players.get(var4);
                if (var5.getScoreboardTeam() != var3) {
                    var5.sendMessage(var2);
                }
            }
        }
    }

    public String listNames(boolean var1) {
        String var2 = "";
        ArrayList var3 = Lists.newArrayList(this.players);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            if (var4 > 0) {
                var2 = var2 + ", ";
            }

            var2 = var2 + ((ServerPlayerEntity)var3.get(var4)).getName();
            if (var1) {
                var2 = var2 + " (" + ((ServerPlayerEntity)var3.get(var4)).getUuid().toString() + ")";
            }
        }

        return var2;
    }

    public String[] getNames() {
        String[] var1 = new String[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).getName();
        }

        return var1;
    }

    public GameProfile[] getProfiles() {
        GameProfile[] var1 = new GameProfile[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).getGameProfile();
        }

        return var1;
    }

    public PlayerBans getBans() {
        return this.bans;
    }

    public IpBans getIpBans() {
        return this.ipBans;
    }

    public void addOp(GameProfile var1) {
        this.ops.add(new OpEntry(var1, this.server.getOpPermissionLevel()));
    }

    public void removeOp(GameProfile var1) {
        this.ops.remove(var1);
    }

    public boolean isWhitelisted(GameProfile var1) {
        return !this.enforceWhitelist || this.ops.contains(var1) || this.whitelist.contains(var1);
    }

    public boolean isOp(GameProfile var1) {
        return this.ops.contains(var1)
            || this.server.isSingleplayer() && this.server.worlds[0].getData().allowCommands() && this.server.getUsername().equalsIgnoreCase(var1.getName())
            || this.allowCommands;
    }

    public ServerPlayerEntity get(String var1) {
        for (ServerPlayerEntity var3 : this.players) {
            if (var3.getName().equalsIgnoreCase(var1)) {
                return var3;
            }
        }

        return null;
    }

    public void sendPacket(double var1, double var3, double var5, double var7, int var9, Packet var10) {
        this.sendPacket(null, var1, var3, var5, var7, var9, var10);
    }

    public void sendPacket(PlayerEntity var1, double var2, double var4, double var6, double var8, int var10, Packet var11) {
        for (int var12 = 0; var12 < this.players.size(); var12++) {
            ServerPlayerEntity var13 = (ServerPlayerEntity)this.players.get(var12);
            if (var13 != var1 && var13.dimension == var10) {
                double var14 = var2 - var13.x;
                double var16 = var4 - var13.y;
                double var18 = var6 - var13.z;
                if (var14 * var14 + var16 * var16 + var18 * var18 < var8 * var8) {
                    var13.networkHandler.sendPacket(var11);
                }
            }
        }
    }

    public void saveAll() {
        for (int var1 = 0; var1 < this.players.size(); var1++) {
            this.save((ServerPlayerEntity)this.players.get(var1));
        }
    }

    public void addToWhitelist(GameProfile var1) {
        this.whitelist.add(new WhitelistEntry(var1));
    }

    public void removeFromWhitelist(GameProfile var1) {
        this.whitelist.remove(var1);
    }

    public Whitelist getWhitelist() {
        return this.whitelist;
    }

    public String[] getWhitelistNames() {
        return this.whitelist.getNames();
    }

    public Ops getOps() {
        return this.ops;
    }

    public String[] getOpNames() {
        return this.ops.getNames();
    }

    public void reloadWhitelist() {
    }

    public void sendWorldInfo(ServerPlayerEntity var1, ServerWorld var2) {
        WorldBorder var3 = this.server.worlds[0].getWorldBorder();
        var1.networkHandler.sendPacket(new WorldBorderS2CPacket(var3, WorldBorderS2CPacket__Type.INITIALIZE));
        var1.networkHandler.sendPacket(new WorldTimeS2CPacket(var2.getTime(), var2.getTimeOfDay(), var2.getGameRules().getBoolean("doDaylightCycle")));
        if (var2.isRaining()) {
            var1.networkHandler.sendPacket(new GameEventS2CPacket(1, 0.0F));
            var1.networkHandler.sendPacket(new GameEventS2CPacket(7, var2.getRain(1.0F)));
            var1.networkHandler.sendPacket(new GameEventS2CPacket(8, var2.getThunder(1.0F)));
        }
    }

    public void sendPlayerInfo(ServerPlayerEntity var1) {
        var1.setMenu(var1.playerMenu);
        var1.markHealthDirty();
        var1.networkHandler.sendPacket(new SelectSlotS2CPacket(var1.inventory.selectedSlot));
    }

    public int getCount() {
        return this.players.size();
    }

    public int getMaxCount() {
        return this.maxPlayerCount;
    }

    public String[] getSavedIds() {
        return this.server.worlds[0].getStorage().getPlayerDataStorage().getSavedPlayerIds();
    }

    @Environment(EnvType.SERVER)
    public boolean isWhitelistEnforced() {
        return this.enforceWhitelist;
    }

    public List getAtIp(String var1) {
        ArrayList var2 = Lists.newArrayList();

        for (ServerPlayerEntity var4 : this.players) {
            if (var4.getIp().equals(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    public void setEnforceWhitelist(boolean var1) {
        this.enforceWhitelist = var1;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public int getChunkViewDistance() {
        return this.viewDistance;
    }

    @Environment(EnvType.CLIENT)
    public void setDefaultGameMode(WorldSettings__GameMode var1) {
        this.defaultGameMode = var1;
    }

    private void copyGameMode(ServerPlayerEntity var1, ServerPlayerEntity var2, World var3) {
        if (var2 != null) {
            var1.interactionManager.setGameMode(var2.interactionManager.getGameMode());
        } else if (this.defaultGameMode != null) {
            var1.interactionManager.setGameMode(this.defaultGameMode);
        }

        var1.interactionManager.setGameModeIfNotSet(var3.getData().getDefaultGamemode());
    }

    public NbtCompound getSingleplayerData() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void setAllowCommands(boolean var1) {
        this.allowCommands = var1;
    }

    public void onServerClosed() {
        for (int var1 = 0; var1 < this.players.size(); var1++) {
            ((ServerPlayerEntity)this.players.get(var1)).networkHandler.disconnect("Server closed");
        }
    }

    public void sendMessage(Text var1, boolean var2) {
        this.server.sendMessage(var1);
        int var3 = var2 ? 1 : 0;
        this.sendPacket(new ChatMessageS2CPacket(var1, (byte)var3));
    }

    public void sendSystemMessage(Text var1) {
        this.sendMessage(var1, true);
    }

    public ServerPlayerStats getStats(PlayerEntity var1) {
        UUID var2 = var1.getUuid();
        ServerPlayerStats var3 = var2 == null ? null : (ServerPlayerStats)this.stats.get(var2);
        if (var3 == null) {
            File var4 = new File(this.server.getWorld(0).getStorage().getDirectory(), "stats");
            File var5 = new File(var4, var2.toString() + ".json");
            if (!var5.exists()) {
                File var6 = new File(var4, var1.getName() + ".json");
                if (var6.exists() && var6.isFile()) {
                    var6.renameTo(var5);
                }
            }

            var3 = new ServerPlayerStats(this.server, var5);
            var3.load();
            this.stats.put(var2, var3);
        }

        return var3;
    }

    public void updateViewDistance(int var1) {
        this.viewDistance = var1;
        if (this.server.worlds != null) {
            for (ServerWorld var5 : this.server.worlds) {
                if (var5 != null) {
                    var5.getChunkMap().updateViewDistance(var1);
                }
            }
        }
    }

    public List getAll() {
        return this.players;
    }

    public ServerPlayerEntity get(UUID var1) {
        return (ServerPlayerEntity)this.playersByUuid.get(var1);
    }
}

