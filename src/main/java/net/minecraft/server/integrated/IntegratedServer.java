package net.minecraft.server.integrated;

import com.google.common.util.concurrent.Futures;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4847;
import net.minecraft.class_4848;
import net.minecraft.class_4849;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.NetworkUtils;
import net.minecraft.client.world.IntegratedServerCommandManager;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.LanServerPinger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldManager;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.snooper.Snooper;
import net.minecraft.world.DemoServerWorld;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.MultiServerWorld;
import net.minecraft.world.SaveHandler;
import net.minecraft.world.level.LevelGeneratorType;
import net.minecraft.world.level.LevelInfo;
import net.minecraft.world.level.LevelProperties;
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

    public IntegratedServer(MinecraftClient var1) {
        super(var1.getNetworkProxy(), new File(var1.runDirectory, USER_CACHE_FILE.getName()));
        this.client = var1;
        this.levelInfo = null;
    }

    public IntegratedServer(MinecraftClient var1, String var2, String var3, LevelInfo var4) {
        super(new File(var1.runDirectory, "saves"), var1.getNetworkProxy(), new File(var1.runDirectory, USER_CACHE_FILE.getName()));
        this.setUserName(var1.getSession().getUsername());
        this.setLevelName(var2);
        this.setServerName(var3);
        this.setDemo(var1.isDemo());
        this.setForceWorldUpgrade(var4.hasBonusChest());
        this.setWorldHeight(256);
        this.setPlayerManager(new IntegratedPlayerManager(this));
        this.client = var1;
        this.levelInfo = this.isDemo() ? DemoServerWorld.INFO : var4;
    }

    @Override
    protected CommandManager createCommandManager() {
        return new IntegratedServerCommandManager();
    }

    @Override
    protected void setupWorld(String var1, String var2, long var3, LevelGeneratorType var5, String var6) {
        this.upgradeWorld(var1);
        this.worlds = new ServerWorld[3];
        this.field_3858 = new long[this.worlds.length][100];
        SaveHandler var7 = this.getSaveStorage().createSaveHandler(var1, true);
        this.loadResourcePack(this.getLevelName(), var7);
        LevelProperties var8 = var7.getLevelProperties();
        if (var8 == null) {
            var8 = new LevelProperties(this.levelInfo, var2);
        } else {
            var8.setLevelName(var2);
        }

        for (int var9 = 0; var9 < this.worlds.length; var9++) {
            byte var10 = 0;
            if (var9 == 1) {
                var10 = -1;
            }

            if (var9 == 2) {
                var10 = 1;
            }

            if (var9 == 0) {
                if (this.isDemo()) {
                    this.worlds[var9] = (ServerWorld)new DemoServerWorld(this, var7, var8, var10, this.profiler).getWorld();
                } else {
                    this.worlds[var9] = (ServerWorld)new ServerWorld(this, var7, var8, var10, this.profiler).getWorld();
                }

                this.worlds[var9].setPropertiesInitialized(this.levelInfo);
            } else {
                this.worlds[var9] = (ServerWorld)new MultiServerWorld(this, var7, var10, this.worlds[0], this.profiler).getWorld();
            }

            this.worlds[var9].addListener(new ServerWorldManager(this, this.worlds[var9]));
        }

        this.getPlayerManager().setMainWorld(this.worlds);
        if (this.worlds[0].getLevelProperties().getDifficulty() == null) {
            this.setDifficulty(this.client.options.difficulty);
        }

        this.prepareWorlds();
    }

    @Override
    protected boolean setupServer() {
        LOGGER.info("Starting integrated minecraft server version 1.8.1-pre2");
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

        if (this.paused) {
            synchronized (this.queue) {
                while (!this.queue.isEmpty()) {
                    try {
                        ((FutureTask)this.queue.poll()).run();
                    } catch (Throwable var8) {
                        LOGGER.fatal(var8);
                    }
                }
            }
        } else {
            super.setupWorld();
            if (this.client.options.viewDistance != this.getPlayerManager().getViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", this.client.options.viewDistance, this.getPlayerManager().getViewDistance());
                this.getPlayerManager().setViewDistance(this.client.options.viewDistance);
            }

            if (this.client.world != null) {
                LevelProperties var10 = this.worlds[0].getLevelProperties();
                LevelProperties var3 = this.client.world.getLevelProperties();
                if (!var10.isDifficultyLocked() && var3.getDifficulty() != var10.getDifficulty()) {
                    LOGGER.info("Changing difficulty to {}, from {}", var3.getDifficulty(), var10.getDifficulty());
                    this.setDifficulty(var3.getDifficulty());
                } else if (var3.isDifficultyLocked() && !var10.isDifficultyLocked()) {
                    LOGGER.info("Locking difficulty to {}", new Object[]{var3.getDifficulty()});

                    for (ServerWorld var7 : this.worlds) {
                        if (var7 != null) {
                            var7.getLevelProperties().setDifficultyLocked(true);
                        }
                    }
                }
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
        return this.client.world.getLevelProperties().getDifficulty();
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
    public File getRunDirectory() {
        return this.client.runDirectory;
    }

    @Override
    public boolean isDedicated() {
        return false;
    }

    @Override
    public boolean isUsingNativeTransport() {
        return false;
    }

    @Override
    protected void setCrashReport(CrashReport var1) {
        this.client.crash(var1);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetailsSection().add("Type", new class_4847(this));
        var1.getSystemDetailsSection().add("Is Modded", new class_4848(this));
        return var1;
    }

    @Override
    public void setDifficulty(Difficulty var1) {
        super.setDifficulty(var1);
        if (this.client.world != null) {
            this.client.world.getLevelProperties().setDifficulty(var1);
        }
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
        Futures.getUnchecked(this.submit(new class_4849(this)));
        super.stopRunning();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    public void setIntegratedInstance() {
        this.setInstance();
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

