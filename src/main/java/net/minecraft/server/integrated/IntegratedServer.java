package net.minecraft.server.integrated;

import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.LanServerPinger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldManager;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.provider.server.IntegratedServerTypeProvider;
import net.minecraft.util.crash.provider.server.IsIntegratedServerModdedProvider;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.DemoServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.MultiServerWorld;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final MinecraftClient client;
    private final LevelInfo levelInfo;
    private boolean paused;
    private boolean published;
    private LanServerPinger pinger;

    public IntegratedServer(MinecraftClient var1, String var2, String var3, LevelInfo var4) {
        super(new File(var1.runDirectory, "saves"), var1.getNetworkProxy());
        this.setUserName(var1.getSession().getUsername());
        this.setLevelName(var2);
        this.setServerName(var3);
        this.setDemo(var1.isDemo());
        this.setForceWorldUpgrade(var4.hasBonusChest());
        this.setWorldHeight(256);
        this.setPlayerManager(new IntegratedPlayerManager(this));
        this.client = var1;
        this.levelInfo = var4;
    }

    @Override
    protected void setupWorld(String var1, String var2, long var3, LevelGeneratorType var5, String var6) {
        this.upgradeWorld(var1);
        this.worlds = new ServerWorld[3];
        this.field_3858 = new long[this.worlds.length][100];
        SaveHandler var7 = this.getSaveStorage().createSaveHandler(var1, true);

        for (int var8 = 0; var8 < this.worlds.length; var8++) {
            byte var9 = 0;
            if (var8 == 1) {
                var9 = -1;
            }

            if (var8 == 2) {
                var9 = 1;
            }

            if (var8 == 0) {
                if (this.isDemo()) {
                    this.worlds[var8] = new DemoServerWorld(this, var7, var2, var9, this.profiler);
                } else {
                    this.worlds[var8] = new ServerWorld(this, var7, var2, var9, this.levelInfo, this.profiler);
                }
            } else {
                this.worlds[var8] = new MultiServerWorld(this, var7, var2, var9, this.levelInfo, this.worlds[0], this.profiler);
            }

            this.worlds[var8].addListener(new ServerWorldManager(this, this.worlds[var8]));
            this.getPlayerManager().setMainWorld(this.worlds);
        }

        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    @Override
    protected boolean setupServer() {
        LOGGER.info("Starting integrated minecraft server version 1.7.10-pre4");
        this.setOnlineMode(true);
        this.setSpawnAnimals(true);
        this.setSpawnNpcs(true);
        this.setPvpEnabled(true);
        this.setFlightEnabled(true);
        LOGGER.info("Generating keypair");
        this.setKeyPair(NetworkEncryptionUtils.generateServerKeyPair());
        this.setupWorld(
            this.getLevelName(), this.getServerName(), this.levelInfo.getSeed(), this.levelInfo.getGeneratorType(), this.levelInfo.getGeneratorOptions()
        );
        this.setMotd(this.getUserName() + " - " + this.worlds[0].getLevelProperties().getLevelName());
        return true;
    }

    @Override
    protected void setupWorld() {
        boolean var1 = this.paused;
        this.paused = MinecraftClient.getInstance().getNetworkHandler() != null && MinecraftClient.getInstance().isPaused();
        if (!var1 && this.paused) {
            LOGGER.info("Saving and pausing game...");
            this.getPlayerManager().saveAllPlayerData();
            this.saveWorlds(false);
        }

        if (!this.paused) {
            super.setupWorld();
            if (this.client.options.viewDistance != this.getPlayerManager().getViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", this.client.options.viewDistance, this.getPlayerManager().getViewDistance());
                this.getPlayerManager().setViewDistance(this.client.options.viewDistance);
            }
        }
    }

    @Override
    public boolean shouldGenerateStructures() {
        return false;
    }

    @Override
    public GameMode method_3026() {
        return this.levelInfo.method_3758();
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return this.client.options.difficulty;
    }

    @Override
    public boolean isHardcore() {
        return this.levelInfo.isHardcore();
    }

    @Override
    public boolean shouldBroadcastRconToOps() {
        return false;
    }

    @Override
    protected File getRunDirectory() {
        return this.client.runDirectory;
    }

    @Override
    public boolean isDedicated() {
        return false;
    }

    @Override
    protected void setCrashReport(CrashReport var1) {
        this.client.crash(var1);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetailsSection().add("Type", new IntegratedServerTypeProvider(this));
        var1.getSystemDetailsSection().add("Is Modded", new IsIntegratedServerModdedProvider(this));
        return var1;
    }

    @Override
    public void addSnooperInfo(Snooper var1) {
        super.addSnooperInfo(var1);
        var1.addGameInfo("snooper_partner", this.client.getSnooper().getSnooperToken());
    }

    @Override
    public boolean isSnooperEnabled() {
        return MinecraftClient.getInstance().isSnooperEnabled();
    }

    @Override
    public String openToLAN(GameMode var1, boolean var2) {
        try {
            int var3 = -1;

            try {
                var3 = NetworkUtils.getFreePort();
            } catch (IOException var5) {
            }

            if (var3 <= 0) {
                var3 = 25564;
            }

            this.getNetworkIo().bind(null, var3);
            LOGGER.info("Started on " + var3);
            this.published = true;
            this.pinger = new LanServerPinger(this.getServerMotd(), var3 + "");
            this.pinger.start();
            this.getPlayerManager().setGameMode(var1);
            this.getPlayerManager().setCheatsAllowed(var2);
            return var3 + "";
        } catch (IOException var6) {
            return null;
        }
    }

    @Override
    public void stopServer() {
        super.stopServer();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    @Override
    public void stopRunning() {
        super.stopRunning();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    public boolean isPublished() {
        return this.published;
    }

    @Override
    public void method_2999(GameMode var1) {
        this.getPlayerManager().setGameMode(var1);
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return true;
    }

    @Override
    public int getOpPermissionLevel() {
        return 4;
    }
}

