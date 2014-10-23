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
import net.minecraft.class_2578;
import net.minecraft.class_2582;
import net.minecraft.class_4966;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.play.DifficultyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.ExperienceBarUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.HeldItemChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.TeamS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldBorderS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.scoreboard.AbstractTeam;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.DemoServerPlayerInteractionManager;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.stat.ServerStatHandler;
import net.minecraft.stat.Stats;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.Formatting;
import net.minecraft.util.PacketByteBuf;
import net.minecraft.util.UserCache;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.PlayerDataHandler;
import net.minecraft.world.World;
import net.minecraft.world.border.WorldBorder;
import net.minecraft.world.level.LevelProperties;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public abstract class PlayerManager {
    public static final File BANNED_PLAYERS_FILE = new File("banned-players.json");
    public static final File BANNED_IPS_FILE = new File("banned-ips.json");
    public static final File OPERATORS_FILE = new File("ops.json");
    public static final File WHITELIST_FILE = new File("whitelist.json");
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    private final MinecraftServer server;
    private final List players = Lists.newArrayList();
    private final Map playerMap = Maps.newHashMap();
    private final BannedPlayerList bannedProfiles = new BannedPlayerList(BANNED_PLAYERS_FILE);
    private final BannedIpList bannedIps = new BannedIpList(BANNED_IPS_FILE);
    private final OperatorList ops = new OperatorList(OPERATORS_FILE);
    private final Whitelist whitelist = new Whitelist(WHITELIST_FILE);
    private final Map advancementTrackers = Maps.newHashMap();
    private PlayerDataHandler saveHandler;
    private boolean whitelistEnabled;
    protected int maxPlayers;
    private int viewDistance;
    private GameMode field_2719;
    private boolean cheatsAllowed;
    private int latencyUpdateTimer;

    public PlayerManager(MinecraftServer var1) {
        this.server = var1;
        this.bannedProfiles.setEnabled(false);
        this.bannedIps.setEnabled(false);
        this.maxPlayers = 8;
    }

    public void onPlayerConnect(ClientConnection var1, ServerPlayerEntity var2) {
        GameProfile var3 = var2.getGameProfile();
        UserCache var4 = this.server.getUserCache();
        GameProfile var5 = var4.getByUuid(var3.getId());
        String var6 = var5 == null ? var3.getName() : var5.getName();
        var4.add(var3);
        NbtCompound var7 = this.loadPlayerData(var2);
        var2.setWorld(this.server.getWorld(var2.dimension));
        var2.interactionManager.setWorld((ServerWorld)var2.world);
        String var8 = "local";
        if (var1.getAddress() != null) {
            var8 = var1.getAddress().toString();
        }

        LOGGER.info(
            var2.getTranslationKey() + "[" + var8 + "] logged in with entity id " + var2.getEntityId() + " at (" + var2.x + ", " + var2.y + ", " + var2.z + ")"
        );
        ServerWorld var9 = this.server.getWorld(var2.dimension);
        LevelProperties var10 = var9.getLevelProperties();
        BlockPos var11 = var9.getSpawnPos();
        this.setGameMode(var2, null, var9);
        ServerPlayNetworkHandler var12 = new ServerPlayNetworkHandler(this.server, var1, var2);
        var12.sendPacket(
            new GameJoinS2CPacket(
                var2.getEntityId(),
                var2.interactionManager.getGameMode(),
                var10.isHardcore(),
                var9.dimension.getType(),
                var9.getGlobalDifficulty(),
                this.getMaxPlayerCount(),
                var10.getGeneratorType(),
                var9.getGameRules().getBoolean("reducedDebugInfo")
            )
        );
        var12.sendPacket(new CustomPayloadS2CPacket("MC|Brand", new PacketByteBuf(Unpooled.buffer()).writeString(this.getServer().getServerModName())));
        var12.sendPacket(new DifficultyS2CPacket(var10.getDifficulty(), var10.isDifficultyLocked()));
        var12.sendPacket(new PlayerSpawnPositionS2CPacket(var11));
        var12.sendPacket(new PlayerAbilitiesS2CPacket(var2.abilities));
        var12.sendPacket(new HeldItemChangeS2CPacket(var2.inventory.selectedSlot));
        var2.getStatHandler().updateStatSet();
        var2.getStatHandler().method_8275(var2);
        this.sendScoreboard((ServerScoreboard)var9.getScoreboard(), var2);
        this.server.forcePlayerSampleUpdate();
        TranslatableText var13;
        if (!var2.getTranslationKey().equalsIgnoreCase(var6)) {
            var13 = new TranslatableText("multiplayer.player.joined.renamed", var2.getName(), var6);
        } else {
            var13 = new TranslatableText("multiplayer.player.joined", var2.getName());
        }

        var13.getStyle().setFormatting(Formatting.YELLOW);
        this.sendToAll(var13);
        this.sendPlayerList(var2);
        var12.requestTeleport(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.sendWorldInfo(var2, var9);
        if (this.server.getResourcePackUrl().length() > 0) {
            var2.sendResourcePackUrl(this.server.getResourcePackUrl(), this.server.getResourcePackHash());
        }

        for (StatusEffectInstance var15 : var2.getStatusEffectInstances()) {
            var12.sendPacket(new EntityStatusEffectS2CPacket(var2.getEntityId(), var15));
        }

        var2.listenToScreenHandler();
        if (var7 != null && var7.contains("Riding", 10)) {
            Entity var16 = EntityType.createInstanceFromNbt(var7.getCompound("Riding"), var9);
            if (var16 != null) {
                var16.teleporting = true;
                var9.spawnEntity(var16);
                var2.startRiding(var16);
                var16.teleporting = false;
            }
        }
    }

    protected void sendScoreboard(ServerScoreboard var1, ServerPlayerEntity var2) {
        HashSet var3 = Sets.newHashSet();

        for (Team var5 : var1.getTeams()) {
            var2.networkHandler.sendPacket(new TeamS2CPacket(var5, 0));
        }

        for (int var9 = 0; var9 < 19; var9++) {
            ScoreboardObjective var10 = var1.getObjectiveForSlot(var9);
            if (var10 != null && !var3.contains(var10)) {
                for (Packet var8 : var1.createChangePackets(var10)) {
                    var2.networkHandler.sendPacket(var8);
                }

                var3.add(var10);
            }
        }
    }

    public void setMainWorld(ServerWorld[] var1) {
        this.saveHandler = var1[0].getSaveHandler().getInstance();
        var1[0].getWorldBorder().addListener(new class_4966(this));
    }

    public void method_1986(ServerPlayerEntity var1, ServerWorld var2) {
        ServerWorld var3 = var1.getServerWorld();
        if (var2 != null) {
            var2.getPlayerWorldManager().method_2115(var1);
        }

        var3.getPlayerWorldManager().method_2109(var1);
        var3.chunkCache.getOrGenerateChunk((int)var1.x >> 4, (int)var1.z >> 4);
    }

    public int method_1978() {
        return PlayerWorldManager.method_2104(this.getViewDistance());
    }

    public NbtCompound loadPlayerData(ServerPlayerEntity var1) {
        NbtCompound var2 = this.server.worlds[0].getLevelProperties().getNbt();
        NbtCompound var3;
        if (var1.getTranslationKey().equals(this.server.getUserName()) && var2 != null) {
            var1.fromNbt(var2);
            var3 = var2;
            LOGGER.debug("loading single player");
        } else {
            var3 = this.saveHandler.getPlayerData(var1);
        }

        return var3;
    }

    protected void savePlayerData(ServerPlayerEntity var1) {
        this.saveHandler.savePlayerData(var1);
        ServerStatHandler var2 = (ServerStatHandler)this.advancementTrackers.get(var1.getUuid());
        if (var2 != null) {
            var2.save();
        }
    }

    public void sendPlayerList(ServerPlayerEntity var1) {
        this.players.add(var1);
        this.playerMap.put(var1.getUuid(), var1);
        this.sendToAll(new PlayerListS2CPacket(class_2578.ADD_PLAYER, var1));
        ServerWorld var2 = this.server.getWorld(var1.dimension);
        var2.spawnEntity(var1);
        this.method_1986(var1, null);

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            var1.networkHandler.sendPacket(new PlayerListS2CPacket(class_2578.ADD_PLAYER, var4));
        }
    }

    public void method_2003(ServerPlayerEntity var1) {
        var1.getServerWorld().getPlayerWorldManager().method_2116(var1);
    }

    public void remove(ServerPlayerEntity var1) {
        var1.incrementStat(Stats.GAMES_LEFT);
        this.savePlayerData(var1);
        ServerWorld var2 = var1.getServerWorld();
        if (var1.vehicle != null) {
            var2.method_3700(var1.vehicle);
            LOGGER.debug("removing player mount");
        }

        var2.removeEntity(var1);
        var2.getPlayerWorldManager().method_2115(var1);
        this.players.remove(var1);
        UUID var3 = var1.getUuid();
        ServerPlayerEntity var4 = (ServerPlayerEntity)this.playerMap.get(var3);
        if (var4 == var1) {
            this.playerMap.remove(var3);
            this.advancementTrackers.remove(var3);
        } else {
            this.playerMap.put(var3, var1);
        }

        this.sendToAll(new PlayerListS2CPacket(class_2578.REMOVE_PLAYER, var1));
    }

    public String checkCanJoin(SocketAddress var1, GameProfile var2) {
        if (this.bannedProfiles.contains(var2)) {
            BannedPlayerEntry var5 = (BannedPlayerEntry)this.bannedProfiles.get(var2);
            String var6 = "You are banned from this server!\nReason: " + var5.getReason();
            if (var5.getExpiryDate() != null) {
                var6 = var6 + "\nYour ban will be removed on " + DATE_FORMATTER.format(var5.getExpiryDate());
            }

            return var6;
        } else {
            if (!this.isWhitelisted(var2)) {
                return "You are not white-listed on this server!";
            }

            if (this.bannedIps.isBanned(var1)) {
                BannedIpEntry var3 = this.bannedIps.get(var1);
                String var4 = "Your IP address is banned from this server!\nReason: " + var3.getReason();
                if (var3.getExpiryDate() != null) {
                    var4 = var4 + "\nYour ban will be removed on " + DATE_FORMATTER.format(var3.getExpiryDate());
                }

                return var4;
            } else {
                return this.players.size() >= this.maxPlayers ? "The server is full!" : null;
            }
        }
    }

    public ServerPlayerEntity createPlayer(GameProfile var1) {
        UUID var2 = PlayerEntity.getUuidFromProfile(var1);
        ArrayList var3 = Lists.newArrayList();

        for (int var4 = 0; var4 < this.players.size(); var4++) {
            ServerPlayerEntity var5 = (ServerPlayerEntity)this.players.get(var4);
            if (var5.getUuid().equals(var2)) {
                var3.add(var5);
            }
        }

        ServerPlayerEntity var7 = (ServerPlayerEntity)this.playerMap.get(var1.getId());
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

    public ServerPlayerEntity respawnPlayer(ServerPlayerEntity var1, int var2, boolean var3) {
        var1.getServerWorld().getEntityTracker().method_2096(var1);
        var1.getServerWorld().getEntityTracker().method_2101(var1);
        var1.getServerWorld().getPlayerWorldManager().method_2115(var1);
        this.players.remove(var1);
        this.server.getWorld(var1.dimension).method_3700(var1);
        BlockPos var4 = var1.getSpawnPosition();
        boolean var5 = var1.isSpawnForced();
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
        var7.setEntityId(var1.getEntityId());
        var7.method_10965(var1);
        ServerWorld var8 = this.server.getWorld(var1.dimension);
        this.setGameMode(var7, var1, var8);
        if (var4 != null) {
            BlockPos var9 = PlayerEntity.findRespawnPosition(this.server.getWorld(var1.dimension), var4, var5);
            if (var9 != null) {
                var7.refreshPositionAndAngles(var9.getX() + 0.5F, var9.getY() + 0.1F, var9.getZ() + 0.5F, 0.0F, 0.0F);
                var7.setPlayerSpawn(var4, var5);
            } else {
                var7.networkHandler.sendPacket(new GameStateChangeS2CPacket(0, 0.0F));
            }
        }

        var8.chunkCache.getOrGenerateChunk((int)var7.x >> 4, (int)var7.z >> 4);

        while (!var8.doesBoxCollide(var7, var7.getBoundingBox()).isEmpty() && var7.y < 256.0) {
            var7.updatePosition(var7.x, var7.y + 1.0, var7.z);
        }

        var7.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var7.dimension, var7.world.getGlobalDifficulty(), var7.world.getLevelProperties().getGeneratorType(), var7.interactionManager.getGameMode()
                )
            );
        BlockPos var10 = var8.getSpawnPos();
        var7.networkHandler.requestTeleport(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
        var7.networkHandler.sendPacket(new PlayerSpawnPositionS2CPacket(var10));
        var7.networkHandler.sendPacket(new ExperienceBarUpdateS2CPacket(var7.experienceProgress, var7.totalExperience, var7.experienceLevel));
        this.sendWorldInfo(var7, var8);
        var8.getPlayerWorldManager().method_2109(var7);
        var8.spawnEntity(var7);
        this.players.add(var7);
        this.playerMap.put(var7.getUuid(), var7);
        var7.listenToScreenHandler();
        var7.setHealth(var7.getHealth());
        return var7;
    }

    public void teleportToDimension(ServerPlayerEntity var1, int var2) {
        int var3 = var1.dimension;
        ServerWorld var4 = this.server.getWorld(var1.dimension);
        var1.dimension = var2;
        ServerWorld var5 = this.server.getWorld(var1.dimension);
        var1.networkHandler
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var1.dimension, var1.world.getGlobalDifficulty(), var1.world.getLevelProperties().getGeneratorType(), var1.interactionManager.getGameMode()
                )
            );
        var4.method_3700(var1);
        var1.removed = false;
        this.method_4399(var1, var3, var4, var5);
        this.method_1986(var1, var4);
        var1.networkHandler.requestTeleport(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
        var1.interactionManager.setWorld(var5);
        this.sendWorldInfo(var1, var5);
        this.method_2009(var1);

        for (StatusEffectInstance var7 : var1.getStatusEffectInstances()) {
            var1.networkHandler.sendPacket(new EntityStatusEffectS2CPacket(var1.getEntityId(), var7));
        }
    }

    public void method_4399(Entity var1, int var2, ServerWorld var3, ServerWorld var4) {
        double var5 = var1.x;
        double var7 = var1.z;
        double var9 = 8.0;
        float var11 = var1.yaw;
        var3.profiler.push("moving");
        if (var1.dimension == -1) {
            var5 = MathHelper.clamp(var5 / var9, var4.getWorldBorder().getBoundWest() + 16.0, var4.getWorldBorder().getBoundEast() - 16.0);
            var7 = MathHelper.clamp(var7 / var9, var4.getWorldBorder().getBoundNorth() + 16.0, var4.getWorldBorder().getBoundSouth() - 16.0);
            var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.checkChunk(var1, false);
            }
        } else if (var1.dimension == 0) {
            var5 = MathHelper.clamp(var5 * var9, var4.getWorldBorder().getBoundWest() + 16.0, var4.getWorldBorder().getBoundEast() - 16.0);
            var7 = MathHelper.clamp(var7 * var9, var4.getWorldBorder().getBoundNorth() + 16.0, var4.getWorldBorder().getBoundSouth() - 16.0);
            var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.checkChunk(var1, false);
            }
        } else {
            BlockPos var12;
            if (var2 == 1) {
                var12 = var4.getSpawnPos();
            } else {
                var12 = var4.getForcedSpawnPoint();
            }

            var5 = var12.getX();
            var1.y = var12.getY();
            var7 = var12.getZ();
            var1.refreshPositionAndAngles(var5, var1.y, var7, 90.0F, 0.0F);
            if (var1.isAlive()) {
                var3.checkChunk(var1, false);
            }
        }

        var3.profiler.pop();
        if (var2 != 1) {
            var3.profiler.push("placing");
            var5 = MathHelper.clamp((int)var5, -29999872, 29999872);
            var7 = MathHelper.clamp((int)var7, -29999872, 29999872);
            if (var1.isAlive()) {
                var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
                var4.getPortalTeleporter().method_8583(var1, var11);
                var4.spawnEntity(var1);
                var4.checkChunk(var1, false);
            }

            var3.profiler.pop();
        }

        var1.setWorld(var4);
    }

    public void updatePlayerLatency() {
        if (++this.latencyUpdateTimer > 600) {
            this.sendToAll(new PlayerListS2CPacket(class_2578.UPDATE_LATENCY, this.players));
            this.latencyUpdateTimer = 0;
        }
    }

    public void sendToAll(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ((ServerPlayerEntity)this.players.get(var2)).networkHandler.sendPacket(var1);
        }
    }

    public void sendToDimension(Packet var1, int var2) {
        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            if (var4.dimension == var2) {
                var4.networkHandler.sendPacket(var1);
            }
        }
    }

    public void sendMessageToTeam(PlayerEntity var1, Text var2) {
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var3 != null) {
            for (String var6 : var3.getPlayerList()) {
                ServerPlayerEntity var7 = this.getPlayer(var6);
                if (var7 != null && var7 != var1) {
                    var7.sendMessage(var2);
                }
            }
        }
    }

    public void sendMessageToOtherTeams(PlayerEntity var1, Text var2) {
        AbstractTeam var3 = var1.getScoreboardTeam();
        if (var3 == null) {
            this.sendToAll(var2);
        } else {
            for (int var4 = 0; var4 < this.players.size(); var4++) {
                ServerPlayerEntity var5 = (ServerPlayerEntity)this.players.get(var4);
                if (var5.getScoreboardTeam() != var3) {
                    var5.sendMessage(var2);
                }
            }
        }
    }

    public String method_8226(boolean var1) {
        String var2 = "";
        ArrayList var3 = Lists.newArrayList(this.players);

        for (int var4 = 0; var4 < var3.size(); var4++) {
            if (var4 > 0) {
                var2 = var2 + ", ";
            }

            var2 = var2 + ((ServerPlayerEntity)var3.get(var4)).getTranslationKey();
            if (var1) {
                var2 = var2 + " (" + ((ServerPlayerEntity)var3.get(var4)).getUuid().toString() + ")";
            }
        }

        return var2;
    }

    public String[] getPlayerNames() {
        String[] var1 = new String[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).getTranslationKey();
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

    public BannedPlayerList getUserBanList() {
        return this.bannedProfiles;
    }

    public BannedIpList getIpBanList() {
        return this.bannedIps;
    }

    public void op(GameProfile var1) {
        this.ops.add(new OperatorEntry(var1, this.server.getOpPermissionLevel()));
    }

    public void deop(GameProfile var1) {
        this.ops.remove(var1);
    }

    public boolean isWhitelisted(GameProfile var1) {
        return !this.whitelistEnabled || this.ops.contains(var1) || this.whitelist.contains(var1);
    }

    public boolean isOperator(GameProfile var1) {
        return this.ops.contains(var1)
            || this.server.isSinglePlayer()
                && this.server.worlds[0].getLevelProperties().areCheatsEnabled()
                && this.server.getUserName().equalsIgnoreCase(var1.getName())
            || this.cheatsAllowed;
    }

    public ServerPlayerEntity getPlayer(String var1) {
        for (ServerPlayerEntity var3 : this.players) {
            if (var3.getTranslationKey().equalsIgnoreCase(var1)) {
                return var3;
            }
        }

        return null;
    }

    public void sendToAround(double var1, double var3, double var5, double var7, int var9, Packet var10) {
        this.sendToAround(null, var1, var3, var5, var7, var9, var10);
    }

    public void sendToAround(PlayerEntity var1, double var2, double var4, double var6, double var8, int var10, Packet var11) {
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

    public void saveAllPlayerData() {
        for (int var1 = 0; var1 < this.players.size(); var1++) {
            this.savePlayerData((ServerPlayerEntity)this.players.get(var1));
        }
    }

    public void whitelist(GameProfile var1) {
        this.whitelist.add(new WhitelistEntry(var1));
    }

    public void unWhitelist(GameProfile var1) {
        this.whitelist.remove(var1);
    }

    public Whitelist getWhitelist() {
        return this.whitelist;
    }

    public String[] getWhitelistedNames() {
        return this.whitelist.getNames();
    }

    public OperatorList getOpList() {
        return this.ops;
    }

    public String[] getOpNames() {
        return this.ops.getNames();
    }

    public void reloadWhitelist() {
    }

    public void sendWorldInfo(ServerPlayerEntity var1, ServerWorld var2) {
        WorldBorder var3 = this.server.worlds[0].getWorldBorder();
        var1.networkHandler.sendPacket(new WorldBorderS2CPacket(var3, class_2582.INITIALIZE));
        var1.networkHandler
            .sendPacket(new WorldTimeUpdateS2CPacket(var2.getLastUpdateTime(), var2.getTimeOfDay(), var2.getGameRules().getBoolean("doDaylightCycle")));
        if (var2.isRaining()) {
            var1.networkHandler.sendPacket(new GameStateChangeS2CPacket(1, 0.0F));
            var1.networkHandler.sendPacket(new GameStateChangeS2CPacket(7, var2.getRainGradient(1.0F)));
            var1.networkHandler.sendPacket(new GameStateChangeS2CPacket(8, var2.getThunderGradient(1.0F)));
        }
    }

    public void method_2009(ServerPlayerEntity var1) {
        var1.refreshScreenHandler(var1.playerScreenHandler);
        var1.markHealthDirty();
        var1.networkHandler.sendPacket(new HeldItemChangeS2CPacket(var1.inventory.selectedSlot));
    }

    public int getCurrentPlayerCount() {
        return this.players.size();
    }

    public int getMaxPlayerCount() {
        return this.maxPlayers;
    }

    public String[] getSavedPlayerIds() {
        return this.server.worlds[0].getSaveHandler().getInstance().getSavedPlayerIds();
    }

    @Environment(EnvType.SERVER)
    public boolean isWhitelistEnabled() {
        return this.whitelistEnabled;
    }

    public List getPlayersByIp(String var1) {
        ArrayList var2 = Lists.newArrayList();

        for (ServerPlayerEntity var4 : this.players) {
            if (var4.getIp().equals(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    public void setWhitelistEnabled(boolean var1) {
        this.whitelistEnabled = var1;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public int getViewDistance() {
        return this.viewDistance;
    }

    @Environment(EnvType.CLIENT)
    public void setGameMode(GameMode var1) {
        this.field_2719 = var1;
    }

    private void setGameMode(ServerPlayerEntity var1, ServerPlayerEntity var2, World var3) {
        if (var2 != null) {
            var1.interactionManager.setGameMode(var2.interactionManager.getGameMode());
        } else if (this.field_2719 != null) {
            var1.interactionManager.setGameMode(this.field_2719);
        }

        var1.interactionManager.method_2174(var3.getLevelProperties().getGamemode());
    }

    public NbtCompound getUserData() {
        return null;
    }

    @Environment(EnvType.CLIENT)
    public void setCheatsAllowed(boolean var1) {
        this.cheatsAllowed = var1;
    }

    public void disconnectAllPlayers() {
        for (int var1 = 0; var1 < this.players.size(); var1++) {
            ((ServerPlayerEntity)this.players.get(var1)).networkHandler.disconnect("Server closed");
        }
    }

    public void broadcastChatMessage(Text var1, boolean var2) {
        this.server.sendMessage(var1);
        int var3 = var2 ? 1 : 0;
        this.sendToAll(new ChatMessageS2CPacket(var1, (byte)var3));
    }

    public void sendToAll(Text var1) {
        this.broadcastChatMessage(var1, true);
    }

    public ServerStatHandler createStatHandler(PlayerEntity var1) {
        UUID var2 = var1.getUuid();
        ServerStatHandler var3 = var2 == null ? null : (ServerStatHandler)this.advancementTrackers.get(var2);
        if (var3 == null) {
            File var4 = new File(this.server.getWorld(0).getSaveHandler().getWorldFolder(), "stats");
            File var5 = new File(var4, var2.toString() + ".json");
            if (!var5.exists()) {
                File var6 = new File(var4, var1.getTranslationKey() + ".json");
                if (var6.exists() && var6.isFile()) {
                    var6.renameTo(var5);
                }
            }

            var3 = new ServerStatHandler(this.server, var5);
            var3.method_8270();
            this.advancementTrackers.put(var2, var3);
        }

        return var3;
    }

    public void setViewDistance(int var1) {
        this.viewDistance = var1;
        if (this.server.worlds != null) {
            for (ServerWorld var5 : this.server.worlds) {
                if (var5 != null) {
                    var5.getPlayerWorldManager().applyViewDistance(var1);
                }
            }
        }
    }

    public List getPlayers() {
        return this.players;
    }

    public ServerPlayerEntity getPlayer(UUID var1) {
        return (ServerPlayerEntity)this.playerMap.get(var1);
    }
}

