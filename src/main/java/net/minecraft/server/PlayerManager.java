package net.minecraft.server;

import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import com.mojang.authlib.GameProfile;
import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.Entities;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameEventS2CPacket;
import net.minecraft.network.packet.s2c.play.LoginS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerInfoS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerXpS2CPacket;
import net.minecraft.network.packet.s2c.play.SelectSlotS2CPacket;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardScore;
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
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.storage.PlayerDataStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PlayerManager {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer server;
    public final List players = new ArrayList();
    private final BanList bans = new BanList(new File("banned-players.txt"));
    private final BanList ipBans = new BanList(new File("banned-ips.txt"));
    private final Set ops = new HashSet();
    private final Set whitelist = new HashSet();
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
        NbtCompound var3 = this.load(var2);
        var2.setWorld(this.server.getWorld(var2.dimension));
        var2.interactionManager.setWorld((ServerWorld)var2.world);
        String var4 = "local";
        if (var1.getAddress() != null) {
            var4 = var1.getAddress().toString();
        }

        LOGGER.info(var2.getName() + "[" + var4 + "] logged in with entity id " + var2.getNetworkId() + " at (" + var2.x + ", " + var2.y + ", " + var2.z + ")");
        ServerWorld var5 = this.server.getWorld(var2.dimension);
        Vec3i var6 = var5.getSpawnPoint();
        this.copyGameMode(var2, null, var5);
        ServerPlayNetworkHandler var7 = new ServerPlayNetworkHandler(this.server, var1, var2);
        var7.sendPacket(
            new LoginS2CPacket(
                var2.getNetworkId(),
                var2.interactionManager.getGameMode(),
                var5.getData().isHardcore(),
                var5.dimension.id,
                var5.difficulty,
                this.getMaxCount(),
                var5.getData().getGeneratorType()
            )
        );
        var7.sendPacket(new CustomPayloadS2CPacket("MC|Brand", this.getServer().getServerModName().getBytes(Charsets.UTF_8)));
        var7.sendPacket(new SpawnPointS2CPacket(var6.x, var6.y, var6.z));
        var7.sendPacket(new PlayerAbilitiesS2CPacket(var2.abilities));
        var7.sendPacket(new SelectSlotS2CPacket(var2.inventory.selectedSlot));
        var2.getStats().markAllDirty();
        var2.getStats().sendAchievements(var2);
        this.updateScoreboard((ServerScoreboard)var5.getScoreboard(), var2);
        this.server.forcePlayerSampleUpdate();
        TranslatableText var8 = new TranslatableText("multiplayer.player.joined", var2.getDisplayName());
        var8.getStyle().setColor(Formatting.YELLOW);
        this.sendSystemMessage(var8);
        this.add(var2);
        var7.teleport(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.sendWorldInfo(var2, var5);
        if (this.server.getResourcePackUrl().length() > 0) {
            var2.sendResourcePack(this.server.getResourcePackUrl());
        }

        for (StatusEffectInstance var10 : var2.getStatusEffects()) {
            var7.sendPacket(new EntityStatusEffectS2CPacket(var2.getNetworkId(), var10));
        }

        var2.initMenu();
        if (var3 != null && var3.contains("Riding", 10)) {
            Entity var11 = Entities.create(var3.getCompound("Riding"), var5);
            if (var11 != null) {
                var11.teleporting = true;
                var5.addEntity(var11);
                var2.startRiding(var11);
                var11.teleporting = false;
            }
        }
    }

    protected void updateScoreboard(ServerScoreboard var1, ServerPlayerEntity var2) {
        HashSet var3 = new HashSet();

        for (Team var5 : var1.getTeams()) {
            var2.networkHandler.sendPacket(new TeamS2CPacket(var5, 0));
        }

        for (int var9 = 0; var9 < 3; var9++) {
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
        ServerPlayerStats var2 = (ServerPlayerStats)this.stats.get(var1.getName());
        if (var2 != null) {
            var2.save();
        }
    }

    public void add(ServerPlayerEntity var1) {
        this.sendPacket(new PlayerInfoS2CPacket(var1.getName(), true, 1000));
        this.players.add(var1);
        ServerWorld var2 = this.server.getWorld(var1.dimension);
        var2.addEntity(var1);
        this.onChangedDimension(var1, null);

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            var1.networkHandler.sendPacket(new PlayerInfoS2CPacket(var4.getName(), true, var4.ping));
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
        this.stats.remove(var1.getName());
        this.sendPacket(new PlayerInfoS2CPacket(var1.getName(), false, 9999));
    }

    public String canLogin(SocketAddress var1, GameProfile var2) {
        if (this.bans.isBanned(var2.getName())) {
            BanEntry var8 = (BanEntry)this.bans.getBans().get(var2.getName());
            String var9 = "You are banned from this server!\nReason: " + var8.getReason();
            if (var8.getExpirationDate() != null) {
                var9 = var9 + "\nYour ban will be removed on " + DATE_FORMAT.format(var8.getExpirationDate());
            }

            return var9;
        } else {
            if (!this.isWhitelisted(var2.getName())) {
                return "You are not white-listed on this server!";
            }

            String var3 = var1.toString();
            var3 = var3.substring(var3.indexOf("/") + 1);
            var3 = var3.substring(0, var3.indexOf(":"));
            if (this.ipBans.isBanned(var3)) {
                BanEntry var4 = (BanEntry)this.ipBans.getBans().get(var3);
                String var5 = "Your IP address is banned from this server!\nReason: " + var4.getReason();
                if (var4.getExpirationDate() != null) {
                    var5 = var5 + "\nYour ban will be removed on " + DATE_FORMAT.format(var4.getExpirationDate());
                }

                return var5;
            } else {
                return this.players.size() >= this.maxPlayerCount ? "The server is full!" : null;
            }
        }
    }

    public ServerPlayerEntity createForLogin(GameProfile var1) {
        ArrayList var2 = new ArrayList();

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            if (var4.getName().equalsIgnoreCase(var1.getName())) {
                var2.add(var4);
            }
        }

        for (ServerPlayerEntity var7 : var2) {
            var7.networkHandler.disconnect("You logged in from another location");
        }

        ServerPlayerInteractionManager var6;
        if (this.server.isDemo()) {
            var6 = new DemoServerPlayerInteractionManager(this.server.getWorld(0));
        } else {
            var6 = new ServerPlayerInteractionManager(this.server.getWorld(0));
        }

        return new ServerPlayerEntity(this.server, this.server.getWorld(0), var1, var6);
    }

    public ServerPlayerEntity respawn(ServerPlayerEntity var1, int var2, boolean var3) {
        var1.getServerWorld().getEntityMap().onPlayerRespawn(var1);
        var1.getServerWorld().getEntityMap().onEntityRemoved(var1);
        var1.getServerWorld().getChunkMap().removePlayer(var1);
        this.players.remove(var1);
        this.server.getWorld(var1.dimension).removeEntityNow(var1);
        Vec3i var4 = var1.getSpawnPoint();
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
        ServerWorld var8 = this.server.getWorld(var1.dimension);
        this.copyGameMode(var7, var1, var8);
        if (var4 != null) {
            Vec3i var9 = PlayerEntity.loadSpawnPoint(this.server.getWorld(var1.dimension), var4, var5);
            if (var9 != null) {
                var7.setPositionAndAngles(var9.x + 0.5F, var9.y + 0.1F, var9.z + 0.5F, 0.0F, 0.0F);
                var7.setSpawnPoint(var4, var5);
            } else {
                var7.networkHandler.sendPacket(new GameEventS2CPacket(0, 0.0F));
            }
        }

        var8.chunkCache.loadChunk((int)var7.x >> 4, (int)var7.z >> 4);

        while (!var8.getCollisions(var7, var7.shape).isEmpty()) {
            var7.setPosition(var7.x, var7.y + 1.0, var7.z);
        }

        var7.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var7.dimension, var7.world.difficulty, var7.world.getData().getGeneratorType(), var7.interactionManager.getGameMode()
                )
            );
        Vec3i var10 = var8.getSpawnPoint();
        var7.networkHandler.teleport(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
        var7.networkHandler.sendPacket(new SpawnPointS2CPacket(var10.x, var10.y, var10.z));
        var7.networkHandler.sendPacket(new PlayerXpS2CPacket(var7.xpProgress, var7.xp, var7.xpLevel));
        this.sendWorldInfo(var7, var8);
        var8.getChunkMap().addPlayer(var7);
        var8.addEntity(var7);
        this.players.add(var7);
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
                    var1.dimension, var1.world.difficulty, var1.world.getData().getGeneratorType(), var1.interactionManager.getGameMode()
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
        double var11 = var1.x;
        double var13 = var1.y;
        double var15 = var1.z;
        float var17 = var1.yaw;
        var3.profiler.push("moving");
        if (var1.dimension == -1) {
            var5 /= var9;
            var7 /= var9;
            var1.setPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.tickEntity(var1, false);
            }
        } else if (var1.dimension == 0) {
            var5 *= var9;
            var7 *= var9;
            var1.setPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.tickEntity(var1, false);
            }
        } else {
            Vec3i var18;
            if (var2 == 1) {
                var18 = var4.getSpawnPoint();
            } else {
                var18 = var4.getForcedSpawnPoint();
            }

            var5 = var18.x;
            var1.y = var18.y;
            var7 = var18.z;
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
                var4.getPortalForcer().onDimensionChanged(var1, var11, var13, var15, var17);
                var4.addEntity(var1);
                var4.tickEntity(var1, false);
            }

            var3.profiler.pop();
        }

        var1.setWorld(var4);
    }

    public void tick() {
        if (++this.pingUpdateTime > 600) {
            this.pingUpdateTime = 0;
        }

        if (this.pingUpdateTime < this.players.size()) {
            ServerPlayerEntity var1 = (ServerPlayerEntity)this.players.get(this.pingUpdateTime);
            this.sendPacket(new PlayerInfoS2CPacket(var1.getName(), true, var1.ping));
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

    public String listNames() {
        String var1 = "";

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            if (var2 > 0) {
                var1 = var1 + ", ";
            }

            var1 = var1 + ((ServerPlayerEntity)this.players.get(var2)).getName();
        }

        return var1;
    }

    public String[] getNames() {
        String[] var1 = new String[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).getName();
        }

        return var1;
    }

    public BanList getBans() {
        return this.bans;
    }

    public BanList getIpBans() {
        return this.ipBans;
    }

    public void addOp(String var1) {
        this.ops.add(var1.toLowerCase());
    }

    public void removeOp(String var1) {
        this.ops.remove(var1.toLowerCase());
    }

    public boolean isWhitelisted(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.enforceWhitelist || this.ops.contains(var1) || this.whitelist.contains(var1);
    }

    public boolean isOp(String var1) {
        return this.ops.contains(var1.trim().toLowerCase())
            || this.server.isSingleplayer() && this.server.worlds[0].getData().allowCommands() && this.server.getUsername().equalsIgnoreCase(var1)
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

    public List getMatching(Vec3i var1, int var2, int var3, int var4, int var5, int var6, int var7, Map var8, String var9, String var10, World var11) {
        if (this.players.isEmpty()) {
            return null;
        }

        List var12 = new ArrayList();
        boolean var13 = var4 < 0;
        boolean var14 = var9 != null && var9.startsWith("!");
        boolean var15 = var10 != null && var10.startsWith("!");
        int var16 = var2 * var2;
        int var17 = var3 * var3;
        var4 = MathHelper.abs(var4);
        if (var14) {
            var9 = var9.substring(1);
        }

        if (var15) {
            var10 = var10.substring(1);
        }

        for (int var18 = 0; var18 < this.players.size(); var18++) {
            ServerPlayerEntity var19 = (ServerPlayerEntity)this.players.get(var18);
            if ((var11 == null || var19.world == var11) && (var9 == null || var14 != var9.equalsIgnoreCase(var19.getName()))) {
                if (var10 != null) {
                    AbstractTeam var20 = var19.getScoreboardTeam();
                    String var21 = var20 == null ? "" : var20.getName();
                    if (var15 == var10.equalsIgnoreCase(var21)) {
                        continue;
                    }
                }

                if (var1 != null && (var2 > 0 || var3 > 0)) {
                    float var23 = var1.squaredDistanceTo(var19.getCommandSourceBlockPos());
                    if (var2 > 0 && var23 < var16 || var3 > 0 && var23 > var17) {
                        continue;
                    }
                }

                if (this.doesPlayerMatchScores(var19, var8)
                    && (var5 == WorldSettings__GameMode.NOT_SET.getId() || var5 == var19.interactionManager.getGameMode().getId())
                    && (var6 <= 0 || var19.xpLevel >= var6)
                    && var19.xpLevel <= var7) {
                    var12.add(var19);
                }
            }
        }

        if (var1 != null) {
            Collections.sort(var12, new DistancePlayerSorter(var1));
        }

        if (var13) {
            Collections.reverse(var12);
        }

        if (var4 > 0) {
            var12 = var12.subList(0, Math.min(var4, var12.size()));
        }

        return var12;
    }

    private boolean doesPlayerMatchScores(PlayerEntity var1, Map var2) {
        if (var2 != null && var2.size() != 0) {
            for (Entry var4 : var2.entrySet()) {
                String var5 = (String)var4.getKey();
                boolean var6 = false;
                if (var5.endsWith("_min") && var5.length() > 4) {
                    var6 = true;
                    var5 = var5.substring(0, var5.length() - 4);
                }

                Scoreboard var7 = var1.getScoreboard();
                ScoreboardObjective var8 = var7.getObjective(var5);
                if (var8 == null) {
                    return false;
                }

                ScoreboardScore var9 = var1.getScoreboard().getScore(var1.getName(), var8);
                int var10 = var9.get();
                if (var10 < (Integer)var4.getValue() && var6) {
                    return false;
                }

                if (var10 > (Integer)var4.getValue() && !var6) {
                    return false;
                }
            }

            return true;
        } else {
            return true;
        }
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

    public void addToWhitelist(String var1) {
        this.whitelist.add(var1);
    }

    public void removeFromWhitelist(String var1) {
        this.whitelist.remove(var1);
    }

    public Set getWhitelist() {
        return this.whitelist;
    }

    public Set getOps() {
        return this.ops;
    }

    public void reloadWhitelist() {
    }

    public void sendWorldInfo(ServerPlayerEntity var1, ServerWorld var2) {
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
        ArrayList var2 = new ArrayList();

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
        this.sendPacket(new ChatMessageS2CPacket(var1, var2));
    }

    public void sendSystemMessage(Text var1) {
        this.sendMessage(var1, true);
    }

    public ServerPlayerStats getStats(String var1) {
        ServerPlayerStats var2 = (ServerPlayerStats)this.stats.get(var1);
        if (var2 == null) {
            var2 = new ServerPlayerStats(this.server, new File(this.server.getWorld(0).getStorage().getDirectory(), "stats/" + var1 + ".json"));
            var2.load();
            this.stats.put(var1, var2);
        }

        return var2;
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
}

