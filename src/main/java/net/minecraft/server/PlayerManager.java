package net.minecraft.server;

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
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.network.Connection;
import net.minecraft.network.Packet;
import net.minecraft.network.class_1539;
import net.minecraft.network.class_716;
import net.minecraft.network.packet.c2s.play.UpdateSelectedSlotC2SPacket;
import net.minecraft.network.packet.s2c.GameJoinS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityStatusEffectS2CPacket;
import net.minecraft.network.packet.s2c.play.GameStateChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerAbilitiesS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerListS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerRespawnS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionChangeS2CPacket;
import net.minecraft.network.packet.s2c.play.WorldTimeUpdateS2CPacket;
import net.minecraft.scoreboard.Scoreboard;
import net.minecraft.scoreboard.ScoreboardObjective;
import net.minecraft.scoreboard.ScoreboardPlayerScore;
import net.minecraft.scoreboard.ServerScoreboard;
import net.minecraft.scoreboard.Team;
import net.minecraft.server.network.DemoServerPlayerInteractionManager;
import net.minecraft.server.network.ServerPlayerInteractionManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.ChatMessage;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.GameMode;
import net.minecraft.world.PlayerDataHandler;
import net.minecraft.world.World;

public abstract class PlayerManager {
    private static final SimpleDateFormat DATE_FORMATTER = new SimpleDateFormat("yyyy-MM-dd 'at' HH:mm:ss z");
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
    private int latencyUpdateTimer;

    public PlayerManager(MinecraftServer var1) {
        this.server = var1;
        this.bannedPlayers.setEnabled(false);
        this.bannedIps.setEnabled(false);
        this.maxPlayers = 8;
    }

    public void onPlayerConnect(Connection var1, ServerPlayerEntity var2) {
        NbtCompound var3 = this.loadPlayerData(var2);
        var2.setWorld(this.server.getWorld(var2.dimension));
        var2.interactionManager.setWorld((ServerWorld)var2.world);
        String var4 = "local";
        if (var1.getAddress() != null) {
            var4 = var1.getAddress().toString();
        }

        this.server
            .getLogManager()
            .info(var2.getUsername() + "[" + var4 + "] logged in with entity id " + var2.id + " at (" + var2.x + ", " + var2.y + ", " + var2.z + ")");
        ServerWorld var5 = this.server.getWorld(var2.dimension);
        BlockPos var6 = var5.getWorldSpawnPos();
        this.setGameMode(var2, null, var5);
        ServerPacketListener var7 = new ServerPacketListener(this.server, var1, var2);
        var7.sendPacket(
            new GameJoinS2CPacket(
                var2.id,
                var5.getLevelProperties().getGeneratorType(),
                var2.interactionManager.getGameMode(),
                var5.getLevelProperties().isHardcore(),
                var5.dimension.dimensionType,
                var5.difficulty,
                var5.getMaxBuildHeight(),
                this.getMaxPlayerCount()
            )
        );
        var7.sendPacket(new PlayerSpawnPositionChangeS2CPacket(var6.x, var6.y, var6.z));
        var7.sendPacket(new PlayerAbilitiesS2CPacket(var2.abilities));
        var7.sendPacket(new UpdateSelectedSlotC2SPacket(var2.inventory.selectedSlot));
        this.sendScoreboard((ServerScoreboard)var5.getScoreboard(), var2);
        this.sendWorldInfo(var2, var5);
        this.method_6061(ChatMessage.createTranslateMessage("multiplayer.player.joined", var2.getLocalizationKey()).setColor(Formatting.YELLOW));
        this.sendPlayerList(var2);
        var7.requestTeleport(var2.x, var2.y, var2.z, var2.yaw, var2.pitch);
        this.server.getLAN().addListener(var7);
        var7.sendPacket(new WorldTimeUpdateS2CPacket(var5.getLastUpdateTime(), var5.getTimeOfDay(), var5.getGameRules().getBoolean("doDaylightCycle")));
        if (this.server.getResourcePackUrl().length() > 0) {
            var2.method_2151(this.server.getResourcePackUrl(), this.server.method_2982());
        }

        for (StatusEffectInstance var9 : var2.getStatusEffectInstances()) {
            var7.sendPacket(new EntityStatusEffectS2CPacket(var2.id, var9));
        }

        var2.listenToScreenHandler();
        if (var3 != null && var3.contains("Riding")) {
            Entity var10 = EntityType.createInstanceFromNbt(var3.getCompound("Riding"), var5);
            if (var10 != null) {
                var10.teleporting = true;
                var5.spawnEntity(var10);
                var2.startRiding(var10);
                var10.teleporting = false;
            }
        }
    }

    protected void sendScoreboard(ServerScoreboard var1, ServerPlayerEntity var2) {
        HashSet var3 = new HashSet();

        for (Team var5 : var1.getTeams()) {
            var2.field_2823.sendPacket(new class_1539(var5, 0));
        }

        for (int var9 = 0; var9 < 3; var9++) {
            ScoreboardObjective var10 = var1.getObjectiveForSlot(var9);
            if (var10 != null && !var3.contains(var10)) {
                for (Packet var8 : var1.createChangePackets(var10)) {
                    var2.field_2823.sendPacket(var8);
                }

                var3.add(var10);
            }
        }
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

    public NbtCompound loadPlayerData(ServerPlayerEntity var1) {
        NbtCompound var2 = this.server.worlds[0].getLevelProperties().getNbt();
        NbtCompound var3;
        if (var1.getUsername().equals(this.server.getUserName()) && var2 != null) {
            var1.fromNbt(var2);
            var3 = var2;
            System.out.println("loading single player");
        } else {
            var3 = this.saveHandler.getPlayerData(var1);
        }

        return var3;
    }

    protected void savePlayerData(ServerPlayerEntity var1) {
        this.saveHandler.savePlayerData(var1);
    }

    public void sendPlayerList(ServerPlayerEntity var1) {
        this.sendToAll(new PlayerListS2CPacket(var1.getUsername(), true, 1000));
        this.players.add(var1);
        ServerWorld var2 = this.server.getWorld(var1.dimension);
        var2.spawnEntity(var1);
        this.method_1986(var1, null);

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            var1.field_2823.sendPacket(new PlayerListS2CPacket(var4.getUsername(), true, var4.ping));
        }
    }

    public void method_2003(ServerPlayerEntity var1) {
        var1.getServerWorld().getPlayerWorldManager().method_2116(var1);
    }

    public void remove(ServerPlayerEntity var1) {
        this.savePlayerData(var1);
        ServerWorld var2 = var1.getServerWorld();
        if (var1.vehicle != null) {
            var2.method_3700(var1.vehicle);
            System.out.println("removing player mount");
        }

        var2.removeEntity(var1);
        var2.getPlayerWorldManager().method_2115(var1);
        this.players.remove(var1);
        this.sendToAll(new PlayerListS2CPacket(var1.getUsername(), false, 9999));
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

        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
            if (var4.getUsername().equalsIgnoreCase(var1)) {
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
        boolean var5 = var1.isSpawnForced();
        var1.dimension = var2;
        ServerPlayerInteractionManager var6;
        if (this.server.isDemo()) {
            var6 = new DemoServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        } else {
            var6 = new ServerPlayerInteractionManager(this.server.getWorld(var1.dimension));
        }

        ServerPlayerEntity var7 = new ServerPlayerEntity(this.server, this.server.getWorld(var1.dimension), var1.getUsername(), var6);
        var7.field_2823 = var1.field_2823;
        var7.copyFrom(var1, var3);
        var7.id = var1.id;
        ServerWorld var8 = this.server.getWorld(var1.dimension);
        this.setGameMode(var7, var1, var8);
        if (var4 != null) {
            BlockPos var9 = PlayerEntity.method_3169(this.server.getWorld(var1.dimension), var4, var5);
            if (var9 != null) {
                var7.refreshPositionAndAngles(var9.x + 0.5F, var9.y + 0.1F, var9.z + 0.5F, 0.0F, 0.0F);
                var7.method_4573(var4, var5);
            } else {
                var7.field_2823.sendPacket(new GameStateChangeS2CPacket(0, 0));
            }
        }

        var8.chunkCache.getOrGenerateChunk((int)var7.x >> 4, (int)var7.z >> 4);

        while (!var8.doesBoxCollide(var7, var7.boundingBox).isEmpty()) {
            var7.updatePosition(var7.x, var7.y + 1.0, var7.z);
        }

        var7.field_2823
            .sendPacket(
                new PlayerRespawnS2CPacket(
                    var7.dimension,
                    (byte)var7.world.difficulty,
                    var7.world.getLevelProperties().getGeneratorType(),
                    var7.world.getMaxBuildHeight(),
                    var7.interactionManager.getGameMode()
                )
            );
        BlockPos var10 = var8.getWorldSpawnPos();
        var7.field_2823.requestTeleport(var7.x, var7.y, var7.z, var7.yaw, var7.pitch);
        var7.field_2823.sendPacket(new PlayerSpawnPositionChangeS2CPacket(var10.x, var10.y, var10.z));
        var7.field_2823.sendPacket(new class_716(var7.experienceProgress, var7.totalExperience, var7.experienceLevel));
        this.sendWorldInfo(var7, var8);
        var8.getPlayerWorldManager().method_2109(var7);
        var8.spawnEntity(var7);
        this.players.add(var7);
        var7.listenToScreenHandler();
        var7.setHealth(var7.getHealth());
        return var7;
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
        this.method_4399(var1, var3, var4, var5);
        this.method_1986(var1, var4);
        var1.field_2823.requestTeleport(var1.x, var1.y, var1.z, var1.yaw, var1.pitch);
        var1.interactionManager.setWorld(var5);
        this.sendWorldInfo(var1, var5);
        this.method_2009(var1);

        for (StatusEffectInstance var7 : var1.getStatusEffectInstances()) {
            var1.field_2823.sendPacket(new EntityStatusEffectS2CPacket(var1.id, var7));
        }
    }

    public void method_4399(Entity var1, int var2, ServerWorld var3, ServerWorld var4) {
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
            var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.checkChunk(var1, false);
            }
        } else if (var1.dimension == 0) {
            var5 *= var9;
            var7 *= var9;
            var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
            if (var1.isAlive()) {
                var3.checkChunk(var1, false);
            }
        } else {
            BlockPos var18;
            if (var2 == 1) {
                var18 = var4.getWorldSpawnPos();
            } else {
                var18 = var4.getWorldSpawn();
            }

            var5 = var18.x;
            var1.y = var18.y;
            var7 = var18.z;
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
                var4.spawnEntity(var1);
                var1.refreshPositionAndAngles(var5, var1.y, var7, var1.yaw, var1.pitch);
                var4.checkChunk(var1, false);
                var4.getPortalTeleporter().method_4699(var1, var11, var13, var15, var17);
            }

            var3.profiler.pop();
        }

        var1.setWorld(var4);
    }

    public void updatePlayerLatency() {
        if (++this.latencyUpdateTimer > 600) {
            this.latencyUpdateTimer = 0;
        }

        if (this.latencyUpdateTimer < this.players.size()) {
            ServerPlayerEntity var1 = (ServerPlayerEntity)this.players.get(this.latencyUpdateTimer);
            this.sendToAll(new PlayerListS2CPacket(var1.getUsername(), true, var1.ping));
        }
    }

    public void sendToAll(Packet var1) {
        for (int var2 = 0; var2 < this.players.size(); var2++) {
            ((ServerPlayerEntity)this.players.get(var2)).field_2823.sendPacket(var1);
        }
    }

    public void sendToDimension(Packet var1, int var2) {
        for (int var3 = 0; var3 < this.players.size(); var3++) {
            ServerPlayerEntity var4 = (ServerPlayerEntity)this.players.get(var3);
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

            var1 = var1 + ((ServerPlayerEntity)this.players.get(var2)).getUsername();
        }

        return var1;
    }

    public String[] getPlayerNames() {
        String[] var1 = new String[this.players.size()];

        for (int var2 = 0; var2 < this.players.size(); var2++) {
            var1[var2] = ((ServerPlayerEntity)this.players.get(var2)).getUsername();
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
            if (var3.getUsername().equalsIgnoreCase(var1)) {
                return var3;
            }
        }

        return null;
    }

    public List method_5296(BlockPos var1, int var2, int var3, int var4, int var5, int var6, int var7, Map var8, String var9, String var10, World var11) {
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
            if ((var11 == null || var19.world == var11) && (var9 == null || var14 != var9.equalsIgnoreCase(var19.getTranslationKey()))) {
                if (var10 != null) {
                    Team var20 = var19.method_6135();
                    String var21 = var20 == null ? "" : var20.method_4854();
                    if (var15 == var10.equalsIgnoreCase(var21)) {
                        continue;
                    }
                }

                if (var1 != null && (var2 > 0 || var3 > 0)) {
                    float var23 = var1.squaredDistanceTo(var19.getPosition());
                    if (var2 > 0 && var23 < var16 || var3 > 0 && var23 > var17) {
                        continue;
                    }
                }

                if (this.method_5295(var19, var8)
                    && (var5 == GameMode.NOT_SET.getGameModeId() || var5 == var19.interactionManager.getGameMode().getGameModeId())
                    && (var6 <= 0 || var19.experienceLevel >= var6)
                    && var19.experienceLevel <= var7) {
                    var12.add(var19);
                }
            }
        }

        if (var1 != null) {
            Collections.sort(var12, new class_1384(var1));
        }

        if (var13) {
            Collections.reverse(var12);
        }

        if (var4 > 0) {
            var12 = var12.subList(0, Math.min(var4, var12.size()));
        }

        return var12;
    }

    private boolean method_5295(PlayerEntity var1, Map var2) {
        if (var2 != null && var2.size() != 0) {
            for (Entry var4 : var2.entrySet()) {
                String var5 = (String)var4.getKey();
                boolean var6 = false;
                if (var5.endsWith("_min") && var5.length() > 4) {
                    var6 = true;
                    var5 = var5.substring(0, var5.length() - 4);
                }

                Scoreboard var7 = var1.getScoreboard();
                ScoreboardObjective var8 = var7.getNullableObjective(var5);
                if (var8 == null) {
                    return false;
                }

                ScoreboardPlayerScore var9 = var1.getScoreboard().getPlayerScore(var1.getTranslationKey(), var8);
                int var10 = var9.getScore();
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
                    var13.field_2823.sendPacket(var11);
                }
            }
        }
    }

    public void saveAllPlayerData() {
        for (int var1 = 0; var1 < this.players.size(); var1++) {
            this.savePlayerData((ServerPlayerEntity)this.players.get(var1));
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
        var1.field_2823
            .sendPacket(new WorldTimeUpdateS2CPacket(var2.getLastUpdateTime(), var2.getTimeOfDay(), var2.getGameRules().getBoolean("doDaylightCycle")));
        if (var2.isRaining()) {
            var1.field_2823.sendPacket(new GameStateChangeS2CPacket(1, 0));
        }
    }

    public void method_2009(ServerPlayerEntity var1) {
        var1.refreshScreenHandler(var1.playerScreenHandler);
        var1.markHealthDirty();
        var1.field_2823.sendPacket(new UpdateSelectedSlotC2SPacket(var1.inventory.selectedSlot));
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

    public void method_6062(ChatMessage var1, boolean var2) {
        this.server.method_5505(var1);
        this.sendToAll(new ChatMessageS2CPacket(var1, var2));
    }

    public void method_6061(ChatMessage var1) {
        this.method_6062(var1, true);
    }
}

