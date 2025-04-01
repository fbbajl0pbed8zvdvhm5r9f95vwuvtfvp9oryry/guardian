package net.minecraft.client.server;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.Services;
import net.minecraft.server.TheGame;
import net.minecraft.server.WorldStem;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.PlayerList;
import net.minecraft.stats.Stats;
import net.minecraft.util.ModCheck;
import net.minecraft.util.debugchart.LocalSampleLogger;
import net.minecraft.util.profiling.Profiler;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogUtils.getLogger();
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

    public IntegratedServer(Thread thread, Minecraft minecraft, LevelStorageSource.LevelStorageAccess levelStorageAccess, Services services) {
        super(thread, levelStorageAccess, minecraft.getProxy(), minecraft.getFixerUpper(), services);
        this.setSingleplayerProfile(minecraft.getGameProfile());
        this.setDemo(minecraft.isDemo());
        this.minecraft = minecraft;
    }

    @Override
    public boolean initServer() throws IOException {
        LOGGER.info("Starting integrated minecraft server version {}", SharedConstants.getCurrentVersion().getName());
        this.setUsesAuthentication(true);
        this.setPvpAllowed(true);
        this.setFlightAllowed(true);
        this.initializeKeyPair();
        return true;
    }

    @Override
    public TheGame initGame(PackRepository packRepository, WorldStem worldStem, ChunkProgressListenerFactory chunkProgressListenerFactory) {
        TheGame theGame = TheGame.create(
            this,
            packRepository,
            worldStem,
            this.storageSource,
            chunkProgressListenerFactory,
            theGamex -> new IntegratedPlayerList(theGamex, this.playerDataStorage)
        );
        GameProfile gameProfile = this.getSingleplayerProfile();
        String string = theGame.getWorldData().getLevelName();
        this.setMotd(gameProfile != null ? gameProfile.getName() + " - " + string : string);
        this.previousSimulationDistance = 0;
        return theGame;
    }

    @Override
    public boolean isPaused() {
        return this.paused;
    }

    @Override
    public void tickServer(TheGame theGame, BooleanSupplier booleanSupplier) {
        boolean bl = this.paused;
        this.paused = Minecraft.getInstance().isPaused();
        ProfilerFiller profilerFiller = Profiler.get();
        if (!bl && this.paused) {
            profilerFiller.push("autoSave");
            LOGGER.info("Saving and pausing game...");
            this.saveEverything(theGame, false, false, false);
            profilerFiller.pop();
        }

        boolean bl2 = Minecraft.getInstance().getConnection() != null;
        if (bl2 && this.paused) {
            this.tickPaused(theGame);
        } else {
            if (bl && !this.paused) {
                theGame.forceTimeSynchronization();
            }

            super.tickServer(theGame, booleanSupplier);
            int i = Math.max(2, this.minecraft.options.renderDistance().get());
            PlayerList playerList = theGame.playerList();
            if (i != playerList.getViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", i, playerList.getViewDistance());
                playerList.setViewDistance(i);
            }

            int j = Math.max(2, this.minecraft.options.simulationDistance().get());
            if (j != this.previousSimulationDistance) {
                LOGGER.info("Changing simulation distance to {}, from {}", j, this.previousSimulationDistance);
                playerList.setSimulationDistance(j);
                this.previousSimulationDistance = j;
            }
        }
    }

    protected LocalSampleLogger getTickTimeLoggerIfEnabled() {
        return this.minecraft.getDebugOverlay().getTickTimeLogger();
    }

    private void tickPaused(TheGame theGame) {
        for (ServerPlayer serverPlayer : theGame.playerList().getPlayers()) {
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
    public Path getServerDirectory() {
        return this.minecraft.gameDirectory.toPath();
    }

    @Override
    public boolean isDedicatedServer() {
        return false;
    }

    @Override
    public int getRateLimitPacketsPerSecond() {
        return 0;
    }

    @Override
    public boolean isEpollEnabled() {
        return false;
    }

    @Override
    public void onServerCrash(CrashReport crashReport) {
        this.minecraft.delayCrashRaw(crashReport);
    }

    @Override
    public SystemReport fillServerSystemReport(SystemReport systemReport) {
        systemReport.setDetail("Type", "Integrated Server (map_client.txt)");
        systemReport.setDetail("Is Modded", () -> this.getModdedStatus().fullDescription());
        systemReport.setDetail("Launched Version", this.minecraft::getLaunchedVersion);
        return systemReport;
    }

    @Override
    public ModCheck getModdedStatus() {
        return Minecraft.checkModStatus().merge(super.getModdedStatus());
    }

    @Override
    public boolean publishServer(TheGame theGame, @Nullable GameType gameType, boolean bl, int i) {
        try {
            this.minecraft.prepareForMultiplayer();
            this.minecraft.getConnection().prepareKeyPair();
            this.getConnection().startTcpServerListener(null, i);
            LOGGER.info("Started serving on {}", i);
            this.publishedPort = i;
            this.lanPinger = new LanServerPinger(this.getMotd(), i + "");
            this.lanPinger.start();
            this.publishedGameType = gameType;
            PlayerList playerList = theGame.playerList();
            playerList.setAllowCommandsForAllPlayers(bl);
            int j = this.getProfilePermissions(this.minecraft.player.getGameProfile());
            this.minecraft.player.setPermissionLevel(j);

            for (ServerPlayer serverPlayer : playerList.getPlayers()) {
                theGame.getCommands().sendCommands(serverPlayer);
            }

            return true;
        } catch (IOException var9) {
            return false;
        }
    }

    @Override
    public void stopServer(TheGame theGame) {
        super.stopServer(theGame);
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }
    }

    @Override
    public void halt(boolean bl) {
        this.executeBlocking(() -> {
            TheGame theGame = this.theGame();
            if (theGame != null) {
                PlayerList playerList = theGame.playerList();

                for (ServerPlayer serverPlayer : Lists.newArrayList(playerList.getPlayers())) {
                    if (!serverPlayer.getUUID().equals(this.uuid)) {
                        playerList.remove(serverPlayer);
                    }
                }
            }
        });
        super.halt(bl);
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }
    }

    @Override
    public boolean isPublished() {
        return this.publishedPort > -1;
    }

    @Override
    public int getPort() {
        return this.publishedPort;
    }

    @Override
    public void setDefaultGameType(TheGame theGame, GameType gameType) {
        super.setDefaultGameType(theGame, gameType);
        this.publishedGameType = null;
    }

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

    public void setUUID(UUID uUID) {
        this.uuid = uUID;
    }

    @Override
    public boolean isSingleplayerOwner(GameProfile gameProfile) {
        return this.getSingleplayerProfile() != null && gameProfile.getName().equalsIgnoreCase(this.getSingleplayerProfile().getName());
    }

    @Override
    public int getScaledTrackingDistance(int i) {
        return (int)(this.minecraft.options.entityDistanceScaling().get() * i);
    }

    @Override
    public boolean forceSynchronousWrites() {
        return this.minecraft.options.syncWrites;
    }

    @Nullable
    @Override
    public GameType getForcedGameType(TheGame theGame) {
        return this.isPublished() && !this.isHardcore(theGame) ? MoreObjects.firstNonNull(this.publishedGameType, theGame.getWorldData().getGameType()) : null;
    }

    @Override
    public boolean saveEverything(TheGame theGame, boolean bl, boolean bl2, boolean bl3) {
        boolean bl4 = super.saveEverything(theGame, bl, bl2, bl3);
        this.warnOnLowDiskSpace();
        return bl4;
    }

    private void warnOnLowDiskSpace() {
        if (this.storageSource.checkForLowDiskSpace()) {
            this.minecraft.execute(() -> SystemToast.onLowDiskSpace(this.minecraft));
        }
    }

    @Override
    public void reportChunkLoadFailure(Throwable throwable, RegionStorageInfo regionStorageInfo, ChunkPos chunkPos) {
        super.reportChunkLoadFailure(throwable, regionStorageInfo, chunkPos);
        this.warnOnLowDiskSpace();
        this.minecraft.execute(() -> SystemToast.onChunkLoadFailure(this.minecraft, chunkPos));
    }

    @Override
    public void reportChunkSaveFailure(Throwable throwable, RegionStorageInfo regionStorageInfo, ChunkPos chunkPos) {
        super.reportChunkSaveFailure(throwable, regionStorageInfo, chunkPos);
        this.warnOnLowDiskSpace();
        this.minecraft.execute(() -> SystemToast.onChunkSaveFailure(this.minecraft, chunkPos));
    }
}

