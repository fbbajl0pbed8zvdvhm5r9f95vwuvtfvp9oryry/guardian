package net.minecraft.client.server;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerResources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.stats.Stats;
import net.minecraft.util.ModCheck;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.WorldData;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final int MIN_SIM_DISTANCE = 2;
    private final Minecraft minecraft;
    private boolean paused = true;
    private int publishedPort = -1;
    @Nullable
    private GameType publishedGameType;
    @Nullable
    private LanServerPinger lanPinger;
    @Nullable
    private UUID uuid;
    private int previousSimulationDistance = 0;

    public IntegratedServer(
        Thread serverThread,
        Minecraft minecraft,
        RegistryAccess.RegistryHolder registryHolder,
        LevelStorageSource.LevelStorageAccess storageSource,
        PackRepository packRepository,
        ServerResources resources,
        WorldData worldData,
        MinecraftSessionService sessionService,
        GameProfileRepository profileRepository,
        GameProfileCache profileCache,
        ChunkProgressListenerFactory progressListenerFactory
    ) {
        super(
            serverThread,
            registryHolder,
            storageSource,
            worldData,
            packRepository,
            minecraft.getProxy(),
            minecraft.getFixerUpper(),
            resources,
            sessionService,
            profileRepository,
            profileCache,
            progressListenerFactory
        );
        this.setSingleplayerName(minecraft.getUser().getName());
        this.setDemo(minecraft.isDemo());
        this.setPlayerList(new IntegratedPlayerList(this, this.registryHolder, this.playerDataStorage));
        this.minecraft = minecraft;
    }

    /**
     * Initialises the server and starts it.
     */
    @Override
    public boolean initServer() {
        LOGGER.info("Starting integrated minecraft server version {}", SharedConstants.getCurrentVersion().getName());
        this.setUsesAuthentication(true);
        this.setPvpAllowed(true);
        this.setFlightAllowed(true);
        this.initializeKeyPair();
        this.loadLevel();
        this.setMotd(this.getSingleplayerName() + " - " + this.getWorldData().getLevelName());
        return true;
    }

    /**
     * Main function called by run() every loop.
     */
    @Override
    public void tickServer(BooleanSupplier hasTimeLeft) {
        boolean bl = this.paused;
        this.paused = Minecraft.getInstance().isPaused();
        ProfilerFiller profilerFiller = this.getProfiler();
        if (!bl && this.paused) {
            profilerFiller.push("autoSave");
            LOGGER.info("Saving and pausing game...");
            this.saveEverything(false, false, false);
            profilerFiller.pop();
        }

        boolean bl2 = Minecraft.getInstance().getConnection() != null;
        if (bl2 && this.paused) {
            this.tickPaused();
        } else {
            super.tickServer(hasTimeLeft);
            int i = Math.max(2, this.minecraft.options.renderDistance);
            if (i != this.getPlayerList().getViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", i, this.getPlayerList().getViewDistance());
                this.getPlayerList().setViewDistance(i);
            }

            int j = Math.max(2, this.minecraft.options.simulationDistance);
            if (j != this.previousSimulationDistance) {
                LOGGER.info("Changing simulation distance to {}, from {}", j, this.previousSimulationDistance);
                this.getPlayerList().setSimulationDistance(j);
                this.previousSimulationDistance = j;
            }
        }
    }

    private void tickPaused() {
        for (ServerPlayer serverPlayer : this.getPlayerList().getPlayers()) {
            serverPlayer.awardStat(Stats.TOTAL_WORLD_TIME);
        }
    }

    @Override
    public boolean shouldRconBroadcast() {
        return true;
    }

    @Override
    public boolean shouldInformAdmins() {
        return true;
    }

    @Override
    public File getServerDirectory() {
        return this.minecraft.gameDirectory;
    }

    @Override
    public boolean isDedicatedServer() {
        return false;
    }

    @Override
    public int getRateLimitPacketsPerSecond() {
        return 0;
    }

    /**
     * Get if native transport should be used. Native transport means linux server performance improvements and optimized packet sending/receiving on linux
     */
    @Override
    public boolean isEpollEnabled() {
        return false;
    }

    /**
     * Called on exit from the main run() loop.
     */
    @Override
    public void onServerCrash(CrashReport report) {
        this.minecraft.delayCrash(() -> report);
    }

    @Override
    public SystemReport fillServerSystemReport(SystemReport report) {
        report.setDetail("Type", "Integrated Server (map_client.txt)");
        report.setDetail("Is Modded", () -> this.getModdedStatus().fullDescription());
        return report;
    }

    @Override
    public ModCheck getModdedStatus() {
        return Minecraft.checkModStatus().merge(super.getModdedStatus());
    }

    @Override
    public boolean publishServer(@Nullable GameType gameMode, boolean cheats, int port) {
        try {
            this.minecraft.prepareForMultiplayer();
            this.getConnection().startTcpServerListener(null, port);
            LOGGER.info("Started serving on {}", port);
            this.publishedPort = port;
            this.lanPinger = new LanServerPinger(this.getMotd(), port + "");
            this.lanPinger.start();
            this.publishedGameType = gameMode;
            this.getPlayerList().setAllowCheatsForAllPlayers(cheats);
            int i = this.getProfilePermissions(this.minecraft.player.getGameProfile());
            this.minecraft.player.setPermissionLevel(i);

            for (ServerPlayer serverPlayer : this.getPlayerList().getPlayers()) {
                this.getCommands().sendCommands(serverPlayer);
            }

            return true;
        } catch (IOException var7) {
            return false;
        }
    }

    /**
     * Saves all necessary data as preparation for stopping the server.
     */
    @Override
    public void stopServer() {
        super.stopServer();
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }
    }

    /**
     * Sets the serverRunning variable to false, in order to get the server to shut down.
     */
    @Override
    public void halt(boolean waitForServer) {
        this.executeBlocking(() -> {
            for (ServerPlayer serverPlayer : Lists.newArrayList(this.getPlayerList().getPlayers())) {
                if (!serverPlayer.getUUID().equals(this.uuid)) {
                    this.getPlayerList().remove(serverPlayer);
                }
            }
        });
        super.halt(waitForServer);
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }
    }

    /**
     * Returns true if this integrated server is open to LAN
     */
    @Override
    public boolean isPublished() {
        return this.publishedPort > -1;
    }

    /**
     * Gets serverPort.
     */
    @Override
    public int getPort() {
        return this.publishedPort;
    }

    /**
     * Sets the game type for all worlds.
     */
    @Override
    public void setDefaultGameType(GameType gameMode) {
        super.setDefaultGameType(gameMode);
        this.publishedGameType = null;
    }

    /**
     * Return whether command blocks are enabled.
     */
    @Override
    public boolean isCommandBlockEnabled() {
        return true;
    }

    @Override
    public int getOperatorUserPermissionLevel() {
        return 2;
    }

    @Override
    public int getFunctionCompilationLevel() {
        return 2;
    }

    public void setUUID(UUID uuid) {
        this.uuid = uuid;
    }

    @Override
    public boolean isSingleplayerOwner(GameProfile profile) {
        return profile.getName().equalsIgnoreCase(this.getSingleplayerName());
    }

    @Override
    public int getScaledTrackingDistance(int i) {
        return (int)(this.minecraft.options.entityDistanceScaling * i);
    }

    @Override
    public boolean forceSynchronousWrites() {
        return this.minecraft.options.syncWrites;
    }

    @Nullable
    @Override
    public GameType getForcedGameType() {
        return this.isPublished() ? MoreObjects.firstNonNull(this.publishedGameType, this.worldData.getGameType()) : null;
    }
}

