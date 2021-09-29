package net.minecraft.client.server;

import com.google.common.base.MoreObjects;
import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import java.io.File;
import java.io.IOException;
import java.net.InetAddress;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.CrashReport;
import net.minecraft.SharedConstants;
import net.minecraft.SystemReport;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.ServerResources;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.progress.ChunkProgressListenerFactory;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.players.GameProfileCache;
import net.minecraft.stats.Stats;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.Snooper;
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
    private boolean paused;
    private int publishedPort = -1;
    @Nullable
    private GameType publishedGameType;
    @Nullable
    private LanServerPinger lanPinger;
    @Nullable
    private UUID uuid;
    private int previousSimulationDistance = 0;

    public IntegratedServer(Thread thread, Minecraft minecraft, RegistryAccess.RegistryHolder registryHolder, LevelStorageSource.LevelStorageAccess levelStorageAccess, PackRepository packRepository, ServerResources serverResources, WorldData worldData, MinecraftSessionService minecraftSessionService, GameProfileRepository gameProfileRepository, GameProfileCache gameProfileCache, ChunkProgressListenerFactory chunkProgressListenerFactory) {
        super(thread, registryHolder, levelStorageAccess, worldData, packRepository, minecraft.getProxy(), minecraft.getFixerUpper(), serverResources, minecraftSessionService, gameProfileRepository, gameProfileCache, chunkProgressListenerFactory);
        this.setSingleplayerName(minecraft.getUser().getName());
        this.setDemo(minecraft.isDemo());
        this.setPlayerList(new IntegratedPlayerList(this, this.registryHolder, this.playerDataStorage));
        this.minecraft = minecraft;
    }

    public boolean initServer() {
        LOGGER.info((String)"Starting integrated minecraft server version {}", (Object)SharedConstants.getCurrentVersion().getName());
        this.setUsesAuthentication(true);
        this.setPvpAllowed(true);
        this.setFlightAllowed(true);
        this.initializeKeyPair();
        this.loadLevel();
        String var10001 = this.getSingleplayerName();
        this.setMotd(var10001 + " - " + this.getWorldData().getLevelName());
        return true;
    }

    public void tickServer(BooleanSupplier booleanSupplier) {
        boolean bl = this.paused;
        this.paused = Minecraft.getInstance().getConnection() != null && Minecraft.getInstance().isPaused();
        ProfilerFiller profilerFiller = this.getProfiler();
        if (!bl && this.paused) {
            profilerFiller.push("autoSave");
            LOGGER.info("Saving and pausing game...");
            this.getPlayerList().saveAll();
            this.saveAllChunks(false, false, false);
            profilerFiller.pop();
        }

        if (this.paused) {
            this.tickPaused();
        } else {
            super.tickServer(booleanSupplier);
            int i = Math.max(2, this.minecraft.options.renderDistance);
            if (i != this.getPlayerList().getViewDistance()) {
                LOGGER.info((String)"Changing view distance to {}, from {}", (Object)i, (Object)this.getPlayerList().getViewDistance());
                this.getPlayerList().setViewDistance(i);
            }

            int j = Math.max(2, this.minecraft.options.simulationDistance);
            if (j != this.previousSimulationDistance) {
                LOGGER.info((String)"Changing simulation distance to {}, from {}", (Object)j, (Object)this.previousSimulationDistance);
                this.getPlayerList().setSimulationDistance(j);
                this.previousSimulationDistance = j;
            }

        }
    }

    private void tickPaused() {
        Iterator var1 = this.getPlayerList().getPlayers().iterator();

        while(var1.hasNext()) {
            ServerPlayer serverPlayer = (ServerPlayer)var1.next();
            serverPlayer.awardStat(Stats.TOTAL_WORLD_TIME);
        }

    }

    public boolean shouldRconBroadcast() {
        return true;
    }

    public boolean shouldInformAdmins() {
        return true;
    }

    public File getServerDirectory() {
        return this.minecraft.gameDirectory;
    }

    public boolean isDedicatedServer() {
        return false;
    }

    public int getRateLimitPacketsPerSecond() {
        return 0;
    }

    public boolean isEpollEnabled() {
        return false;
    }

    public void onServerCrash(CrashReport crashReport) {
        this.minecraft.delayCrash(crashReport);
    }

    public SystemReport fillServerSystemReport(SystemReport systemReport) {
        systemReport.setDetail("Type", "Integrated Server (map_client.txt)");
        systemReport.setDetail("Is Modded", () -> {
            return (String)this.getModdedStatus().orElse("Probably not. Jar signature remains and both client + server brands are untouched.");
        });
        return systemReport;
    }

    public Optional<String> getModdedStatus() {
        String string = ClientBrandRetriever.getClientModName();
        if (!string.equals("vanilla")) {
            return Optional.of("Definitely; Client brand changed to '" + string + "'");
        } else {
            string = this.getServerModName();
            if (!"vanilla".equals(string)) {
                return Optional.of("Definitely; Server brand changed to '" + string + "'");
            } else {
                return Minecraft.class.getSigners() == null ? Optional.of("Very likely; Jar signature invalidated") : Optional.empty();
            }
        }
    }

    public void populateSnooper(Snooper snooper) {
        super.populateSnooper(snooper);
        snooper.setDynamicData("snooper_partner", this.minecraft.getSnooper().getToken());
    }

    public boolean isSnooperEnabled() {
        return Minecraft.getInstance().isSnooperEnabled();
    }

    public boolean publishServer(@Nullable GameType gameType, boolean bl, int i) {
        try {
            this.minecraft.prepareForMultiplayer();
            this.getConnection().startTcpServerListener((InetAddress)null, i);
            LOGGER.info((String)"Started serving on {}", (Object)i);
            this.publishedPort = i;
            this.lanPinger = new LanServerPinger(this.getMotd(), "" + i);
            this.lanPinger.start();
            this.publishedGameType = gameType;
            this.getPlayerList().setAllowCheatsForAllPlayers(bl);
            int j = this.getProfilePermissions(this.minecraft.player.getGameProfile());
            this.minecraft.player.setPermissionLevel(j);
            Iterator var5 = this.getPlayerList().getPlayers().iterator();

            while(var5.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var5.next();
                this.getCommands().sendCommands(serverPlayer);
            }

            return true;
        } catch (IOException var7) {
            return false;
        }
    }

    public void stopServer() {
        super.stopServer();
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }

    }

    public void halt(boolean bl) {
        this.executeBlocking(() -> {
            List<ServerPlayer> list = Lists.newArrayList((Iterable)this.getPlayerList().getPlayers());
            Iterator var2 = list.iterator();

            while(var2.hasNext()) {
                ServerPlayer serverPlayer = (ServerPlayer)var2.next();
                if (!serverPlayer.getUUID().equals(this.uuid)) {
                    this.getPlayerList().remove(serverPlayer);
                }
            }

        });
        super.halt(bl);
        if (this.lanPinger != null) {
            this.lanPinger.interrupt();
            this.lanPinger = null;
        }

    }

    public boolean isPublished() {
        return this.publishedPort > -1;
    }

    public int getPort() {
        return this.publishedPort;
    }

    public void setDefaultGameType(GameType gameType) {
        super.setDefaultGameType(gameType);
        this.publishedGameType = null;
    }

    public boolean isCommandBlockEnabled() {
        return true;
    }

    public int getOperatorUserPermissionLevel() {
        return 2;
    }

    public int getFunctionCompilationLevel() {
        return 2;
    }

    public void setUUID(UUID uUID) {
        this.uuid = uUID;
    }

    public boolean isSingleplayerOwner(GameProfile gameProfile) {
        return gameProfile.getName().equalsIgnoreCase(this.getSingleplayerName());
    }

    public int getScaledTrackingDistance(int i) {
        return (int)(this.minecraft.options.entityDistanceScaling * (float)i);
    }

    public boolean forceSynchronousWrites() {
        return this.minecraft.options.syncWrites;
    }

    @Nullable
    public GameType getForcedGameType() {
        return this.isPublished() ? (GameType)MoreObjects.firstNonNull(this.publishedGameType, this.worldData.getGameType()) : null;
    }
}

