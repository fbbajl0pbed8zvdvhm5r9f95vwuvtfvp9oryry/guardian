package net.minecraft.server;

import java.io.File;
import java.net.SocketAddress;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.PortalTeleporter;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.server.network.DemoServerPlayerInteractionManager;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.PlayerDataHandler;
import net.minecraft.world.World;

public abstract class PlayerManager {
    private static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
    public static final Logger LOGGER = Logger.getLogger("Minecraft");
    private final MinecraftServer server;
    public final List players = new ArrayList();
    private final BannedIpList bannedPlayers = new BannedIpList(new File("banned-players.txt"));
    private final BannedIpList bannedIps = new BannedIpList(new File("banned-ips.txt"));
    private Set ADMINS = new HashSet();
    private Set whitelist = new HashSet();
    private PlayerDataHandler saveHandler;
    private boolean whitelistEnabled;
    protected int maxPlayers;
    protected int viewDistance;
    private GameMode field_2719;
    private boolean cheatsAllowed;
    private int latencyUpdateTimer = 0;

    public PlayerManager(MinecraftServer var1) {
        this.server = var1;
        this.bannedPlayers.setEnabled(false);
        this.bannedIps.setEnabled(false);
        this.maxPlayers = 8;
    }

    public void onPlayerConnect(Connection var1, ServerPlayerEntity var2) {
        this.loadPlayer(var2);
        var2.setWorld(this.server.getWorld(var2.dimension));
        var2.interactionManager.setWorld((ServerWorld)var2.world);
        String var3 = "local";
        if (var1.getAddress() != null) {
            var3 = var1.getAddress().toString();
        }

        LOGGER.info(var2.username + "[" + var3 + "] logged in with entity id " + var2.id + " at (" + var2.x + ", " + var2.y + ", " + var2.z + ")");
        ServerWorld var4 = this.server.getWorld(var2.dimension);
        BlockPos var5 = var4.getWorldSpawnPos();
        this.setGameMode(var2, null, var4);
        ServerPacketListener var6 = new ServerPacketListener(this.server, var1, var2);
        var6.sendPacket(
            new GameJoinS2CPacket(
                var2.id,
                var4.getLevelProperties().getGeneratorType(),
                var2.interactionManager.getGameMode(),
                var4.getLevelProperties().isHardcore(),
                var4.dimension.dimensionType,
                var4.difficulty,
                var4.getMaxBuildHeight(),
                this.getMaxPlayerCount()
            )
        );
        var6.sendPacket(new PlayerSpawnPositionChangeS2CPacket(var5.x, var5.y, var5.z));
        var6.sendPacket(new PlayerAbilitiesS2CPacket(var2.abilities));
        this.sendWorldInfo(var2, var4);
        this.sendToAll(new ChatMessageS2CPacket("§e" + var2.username + " joined the game."));
        this.sendPlayerList(var2);
        var6.requestTeleport(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.server.getLAN().addListener(var6);
        var6.sendPacket(new WorldTimeUpdateS2CPacket(var4.getTimeOfDay()));
        if (this.server.getResourcePackUrl().length() > 0) {
            var2.method_2151(this.server.getResourcePackUrl(), this.server.method_2982());
        }

        for (StatusEffectInstance var8 : var2.getEffects()) {
            var6.sendPacket(new EntityStatusEffectS2CPacket(var2.id, var8));
        }

        var2.listenToScreenHandler();
    }

    public void setMainWorld(ServerWorld[] var1) {
        this.saveHandler = var1[0].getSaveHandler().getInstance();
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

    public void loadPlayer(ServerPlayerEntity var1) {
        NbtCompound var2 = this.server.worlds[0].getLevelProperties().getNbt();
        if (var1.getUsername().equals(this.server.getUserName()) && var2 != null) {
            var1.fromNbt(var2);
        } else {
            this.saveHandler.loadPlayerData(var1);
        }
    }

    protected void savePlayerData(ServerPlayerEntity var1) {
        this.saveHandler.savePlayerData(var1);
    }

    public void sendPlayerList(ServerPlayerEntity var1) {
        this.sendToAll(new PlayerListS2CPacket(var1.username, true, 1000));
        this.players.add(var1);
        ServerWorld var2 = this.server.getWorld(var1.dimension);

        while (!var2.doesBoxCollide(var1, var1.boundingBox).isEmpty()) {
            var1.updatePosition(var1.x, var1.y + 1.0, var1.z);
        }

        var2.spawnEntity(var1);
        this.method_1986(var1, null);

        for (ServerPlayerEntity var4 : this.players) {
            var1.field_2823.sendPacket(new PlayerListS2CPacket(var4.username, true, var4.ping));
        }
    }

    public void method_2003(ServerPlayerEntity var1) {
        var1.getServerWorld().getPlayerWorldManager().method_2116(var1);
    }

    public void remove(ServerPlayerEntity var1) {
        this.savePlayerData(var1);
        ServerWorld var2 = var1.getServerWorld();
        var2.removeEntity(var1);
        var2.getPlayerWorldManager().method_2115(var1);
        this.players.remove(var1);
        this.sendToAll(new PlayerListS2CPacket(var1.username, false, 9999));
    }

    public String checkCanJoin(SocketAddress var1, String var2) {
        if (this.bannedPlayers.contains(var2)) {
            BanEntry var8 = (BanEntry)this.bannedPlayers.getEntries().get(var2);
            String var9 = "You are banned from this server!\nReason: " + var8.getReason();
            if (var8.getExpiryDate() != null) {
                var9 = var9 + "\nYour ban will be removed on " + DATE_FORMATTER.format(var8.getExpiryDate());
            }

            return var9;
        } else {
            if (!this.isWhitelisted(var2)) {
                return "You are not white-listed on this server!";
            }

            String var3 = var1.toString();
            var3 = var3.substring(var3.indexOf("/") + 1);
            var3 = var3.substring(0, var3.indexOf(":"));
            if (this.bannedIps.contains(var3)) {
                BanEntry var4 = (BanEntry)this.bannedIps.getEntries().get(var3);
                String var5 = "Your IP address is banned from this server!\nReason: " + var4.getReason();
                if (var4.getExpiryDate() != null) {
                    var5 = var5 + "\nYour ban will be removed on " + DATE_FORMATTER.format(var4.getExpiryDate());
                }

                return var5;
            } else {
                return this.players.size() >= this.maxPlayers ? "The server is full!" : null;
            }
        }
    }

    public ServerPlayerEntity createPlayer(String var1) {
        ArrayList var2 = new ArrayList();

        for (ServerPlayerEntity var4 : this.players) {
            if (var4.username.equalsIgnoreCase(var1)) {
                var2.add(var4);
            }
        }

        for (ServerPlayerEntity var7 : var2) {
            var7.field_2823.disconnect("You logged in from another location");
        }

        ServerPlayerInteractionManager var6;
        if (this.server.isDemo()) {
            var6 = new DemoServerPlayerInteractionManager(this.server.getWorld(0));
        } else {
            var6 = new ServerPlayerInteractionManager(this.server.getWorld(0));
        }

        return new ServerPlayerEntity(this.server, this.server.getWorld(0), var1, var6);
    }

    public ServerPlayerEntity respawnPlayer(ServerPlayerEntity var1, int var2, boolean var3) {
        var1.getServerWorld().getEntityTracker().method_2096(var1);
        var1.getServerWorld().getEntityTracker().method_2101(var1);
        var1.getServerWorld().getPlayerWorldManager().method_2115(var1);
        this.players.remove(var1);
        this.server.getWorld(var1.dimension).method_3700(var1);
        BlockPos var4 = var1.method_3186();
        var1.dimension = var2;
        ServerPlayerInteractionManager var5;
        if (this.server.isDemo()) {
            var5 = new DemoServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        } else {
            var5 = new ServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        }

        ServerPlayerEntity var6 = new ServerPlayerEntity(this.server, this.server.getWorld(var1.dimension), var1.username, var5);
        var6.copyFrom(var1, var3);
        var6.id = var1.id;
        var6.field_2823 = var1.field_2823;
        ServerWorld var7 = this.server.getWorld(var1.dimension);
        this.setGameMode(var6, var1, var7);
        if (var4 != null) {
            BlockPos var8 = PlayerEntity.method_3169(this.server.getWorld(var1.dimension), var4);
            if (var8 != null) {
                var6.refreshPositionAndAngles(var8.x + 0.5F, var8.y + 0.1F, var8.z + 0.5F, 0.0F, 0.0F);
                var6.method_3161(var4);
            } else {
                var6.field_2823.sendPacket(new GameStateChangeS2CPacket(0, 0));
            }
        }

        var7.chunkCache.getOrGenerateChunk((int)var6.x >> 4, (int)var6.z >> 4);

        while (!var7.doesBoxCollide(var6, var6.boundingBox).isEmpty()) {
            var6.updatePosition(var6.x, var6.y + 1.0, var6.z);
        }

        var6.field_2823
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var6.dimension,
                    (byte)var6.world.difficulty,
                    var6.world.getLevelProperties().getGeneratorType(),
                    var6.world.getMaxBuildHeight(),
                    var6.interactionManager.getGameMode()
                )
            );
        BlockPos var9 = var7.getWorldSpawnPos();
        var6.field_2823.requestTeleport(var6.x, var6.y, var6.z, var6.yaw, var6.pitch);
        var6.field_2823.sendPacket(new PlayerSpawnPositionChangeS2CPacket(var9.x, var9.y, var9.z));
        this.sendWorldInfo(var6, var7);
        var7.getPlayerWorldManager().method_2109(var6);
        var7.spawnEntity(var6);
        this.players.add(var6);
        var6.listenToScreenHandler();
        return var6;
    }

    public void teleportToDimension(ServerPlayerEntity var1, int var2) {
        int var3 = var1.dimension;
        ServerWorld var4 = this.server.getWorld(var1.dimension);
        var1.dimension = var2;
        ServerWorld var5 = this.server.getWorld(var1.dimension);
        var1.field_2823
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var1.dimension,
                    (byte)var1.world.difficulty,
                    var5.getLevelProperties().getGeneratorType(),
                    var5.getMaxBuildHeight(),
                    var1.interactionManager.getGameMode()
                )
            );
        var4.method_3700(var1);
        var1.removed = false;
        double var6 = var1.x;
        double var8 = var1.z;
        double var10 = 8.0;
        if (var1.dimension == -1) {
            var6 /= var10;
            var8 /= var10;
            var1.refreshPositionAndAngles(var6, var1.y, var8, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var4.checkChunk(var1, false);
            }
        } else if (var1.dimension == 0) {
            var6 *= var10;
            var8 *= var10;
            var1.refreshPositionAndAngles(var6, var1.y, var8, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var4.checkChunk(var1, false);
            }
        } else {
            BlockPos var12 = var5.getWorldSpawn();
            var6 = var12.x;
            var1.y = var12.y;
            var8 = var12.z;
            var1.refreshPositionAndAngles(var6, var1.y, var8, 90.0F, 0.0F);
            if (var1.isAlive()) {
                var4.checkChunk(var1, false);
            }
        }

        if (var3 != 1) {
            var6 = MathHelper.clamp((int)var6, -29999872, 29999872);
            var8 = MathHelper.clamp((int)var8, -29999872, 29999872);
            if (var1.isAlive()) {
                var5.spawnEntity(var1);
                var1.refreshPositionAndAngles(var6, var1.y, var8, var1.yaw, var1.pitch);
                var5.checkChunk(var1, false);
                new PortalTeleporter().method_3801(var5, var1);
            }
        }

        var1.setWorld(var5);
        this.method_1986(var1, var4);
        var1.field_2823.requestTeleport(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
        var1.interactionManager.setWorld(var5);
        this.sendWorldInfo(var1, var5);
        this.method_2009(var1);

        for (StatusEffectInstance var13 : var1.getEffects()) {
            var1.field_2823.sendPacket(new EntityStatusEffectS2CPacket(var1.id, var13));
        }
    }

    public void updatePlayerLatency() {
        if (++this.latencyUpdateTimer > 600) {
            this.latencyUpdateTimer = 0;
        }

        if (this.latencyUpdateTimer < this.players.size()) {
            ServerPlayerEntity var1 = (ServerPlayerEntity)this.players.get(this.latencyUpdateTimer);
            this.sendToAll(new PlayerListS2CPacket(var1.username, true, var1.ping));
        }
    }

    public void sendToAll(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ((ServerPlayerEntity)this.players.get(var2)).field_2823.sendPacket(var1);
        }
    }

    public void sendToDimension(Packet var1, int var2) {
        for (ServerPlayerEntity var4 : this.players) {
            if (var4.dimension == var2) {
                var4.field_2823.sendPacket(var1);
            }
        }
    }

    public String method_1999() {
        String var1 = "";

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            if (var2 > 0) {
                var1 = var1 + ", ";
            }

            var1 = var1 + ((ServerPlayerEntity)this.players.get(var2)).username;
        }

        return var1;
    }

    public String[] getPlayerNames() {
        String[] var1 = new String[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).username;
        }

        return var1;
    }

    public BannedIpList getBannedIps() {
        return this.bannedPlayers;
    }

    public BannedIpList getIpBanList() {
        return this.bannedIps;
    }

    public void addAdmin(String var1) {
        this.ADMINS.add(var1.toLowerCase());
    }

    public void removeAdmin(String var1) {
        this.ADMINS.remove(var1.toLowerCase());
    }

    public boolean isWhitelisted(String var1) {
        var1 = var1.trim().toLowerCase();
        return !this.whitelistEnabled || this.ADMINS.contains(var1) || this.whitelist.contains(var1);
    }

    public boolean canCheat(String var1) {
        return this.ADMINS.contains(var1.trim().toLowerCase())
            || this.server.isSinglePlayer()
                && this.server.worlds[0].getLevelProperties().areCheatsEnabled()
                && this.server.getUserName().equalsIgnoreCase(var1)
            || this.cheatsAllowed;
    }

    public ServerPlayerEntity getPlayer(String var1) {
        for (ServerPlayerEntity var3 : this.players) {
            if (var3.username.equalsIgnoreCase(var1)) {
                return var3;
            }
        }

        return null;
    }

    public void sendToAround(double var1, double var3, double var5, double var7, int var9, Packet var10) {
        this.sendToAround(null, var1, var3, var5, var7, var9, var10);
    }

    public void sendToAround(PlayerEntity var1, double var2, double var4, double var6, double var8, int var10, Packet var11) {
        for (ServerPlayerEntity var13 : this.players) {
            if (var13 != var1 && var13.dimension == var10) {
                double var14 = var2 - var13.x;
                double var16 = var4 - var13.y;
                double var18 = var6 - var13.z;
                if (var14 * var14 + var16 * var16 + var18 * var18 < var8 * var8) {
                    var13.field_2823.sendPacket(var11);
                }
            }
        }
    }

    public void saveAllPlayerData() {
        for (ServerPlayerEntity var2 : this.players) {
            this.savePlayerData(var2);
        }
    }

    public void addWhitelisted(String var1) {
        this.whitelist.add(var1);
    }

    public void removeWhitelisted(String var1) {
        this.whitelist.remove(var1);
    }

    public Set getWhitelist() {
        return this.whitelist;
    }

    public Set getAdmins() {
        return this.ADMINS;
    }

    public void reloadWhitelist() {
    }

    public void sendWorldInfo(ServerPlayerEntity var1, ServerWorld var2) {
        var1.field_2823.sendPacket(new WorldTimeUpdateS2CPacket(var2.getTimeOfDay()));
        if (var2.isRaining()) {
            var1.field_2823.sendPacket(new GameStateChangeS2CPacket(1, 0));
        }
    }

    public void method_2009(ServerPlayerEntity var1) {
        var1.refreshScreenHandler(var1.playerScreenHandler);
        var1.markHealthDirty();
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

    public boolean isWhitelistEnabled() {
        return this.whitelistEnabled;
    }

    public void setWhitelistEnabled(boolean var1) {
        this.whitelistEnabled = var1;
    }

    public List getPlayersByIp(String var1) {
        ArrayList var2 = new ArrayList();

        for (ServerPlayerEntity var4 : this.players) {
            if (var4.getIp().equals(var1)) {
                var2.add(var4);
            }
        }

        return var2;
    }

    public int getViewDistance() {
        return this.viewDistance;
    }

    public MinecraftServer getServer() {
        return this.server;
    }

    public NbtCompound getUserData() {
        return null;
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

    public void disconnectAllPlayers() {
        while (!this.players.isEmpty()) {
            ((ServerPlayerEntity)this.players.get(0)).field_2823.disconnect("Server closed");
        }
    }

    @Environment(EnvType.CLIENT)
    public void setCheatsAllowed(boolean var1) {
        this.cheatsAllowed = var1;
    }
}

