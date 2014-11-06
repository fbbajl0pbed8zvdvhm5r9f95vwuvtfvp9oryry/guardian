package net.minecraft.server.integrated;

import com.google.common.util.concurrent.Futures;
import java.io.File;
import java.io.IOException;
import java.util.concurrent.FutureTask;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.world.Difficulty;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.WorldSettings__GameMode;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.WorldStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final WorldSettings settings;
    private boolean paused;
    private boolean published;
    private LanServerPinger pinger;

    public IntegratedServer(Minecraft var1) {
        super(var1.getNetworkProxy(), new File(var1.gameDir, USER_CACHE_FILE.getName()));
        this.minecraft = var1;
        this.settings = null;
    }

    public IntegratedServer(Minecraft var1, String var2, String var3, WorldSettings var4) {
        super(new File(var1.gameDir, "saves"), var1.getNetworkProxy(), new File(var1.gameDir, USER_CACHE_FILE.getName()));
        this.setUsername(var1.getSession().getUsername());
        this.setWorldSaveName(var2);
        this.setWorldName(var3);
        this.setDemo(var1.isDemo());
        this.enableBonusChest(var4.generateBonusChest());
        this.setWorldHeight(256);
        this.setPlayerManager(new IntegratedPlayerManager(this));
        this.minecraft = var1;
        this.settings = this.isDemo() ? DemoServerWorld.SETTINGS : var4;
    }

    @Override
    protected CommandManager createCommandHandler() {
        return new IntegratedCommandManager();
    }

    @Override
    protected void loadWorld(String var1, String var2, long var3, WorldGeneratorType var5, String var6) {
        this.convertWorld(var1);
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage var7 = this.getWorldStorageSource().get(var1, true);
        this.findResourcePack(this.getWorldSaveName(), var7);
        WorldData var8 = var7.loadData();
        if (var8 == null) {
            var8 = new WorldData(this.settings, var2);
        } else {
            var8.setName(var2);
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
                    this.worlds[var9] = (ServerWorld)new DemoServerWorld(this, var7, var8, var10, this.profiler).load();
                } else {
                    this.worlds[var9] = (ServerWorld)new ServerWorld(this, var7, var8, var10, this.profiler).load();
                }

                this.worlds[var9].init(this.settings);
            } else {
                this.worlds[var9] = (ServerWorld)new ReadOnlyServerWorld(this, var7, var10, this.worlds[0], this.profiler).load();
            }

            this.worlds[var9].addEventListener(new ServerWorldEventListener(this, this.worlds[var9]));
        }

        this.getPlayerManager().setWorld(this.worlds);
        if (this.worlds[0].getData().getDifficulty() == null) {
            this.setDifficulty(this.minecraft.options.difficulty);
        }

        this.prepareWorlds();
    }

    @Override
    protected boolean init() {
        LOGGER.info("Starting integrated minecraft server version 1.8.1-pre4");
        this.setOnlineMode(true);
        this.setSpawnAnimals(true);
        this.setSpawnNpcs(true);
        this.setPvpEnabled(true);
        this.setFlightEnabled(true);
        LOGGER.info("Generating keypair");
        this.setKeyPair(EncryptionUtils.generateKeyPair());
        this.loadWorld(
            this.getWorldSaveName(), this.getWorldName(), this.settings.getSeed(), this.settings.getGeneratorType(), this.settings.getGeneratorOptions()
        );
        this.setMotd(this.getUsername() + " - " + this.worlds[0].getData().getName());
        return true;
    }

    @Override
    protected void tick() {
        boolean var1 = this.paused;
        this.paused = Minecraft.getInstance().getNetworkHandler() != null && Minecraft.getInstance().isPaused();
        if (!var1 && this.paused) {
            LOGGER.info("Saving and pausing game...");
            this.getPlayerManager().saveAll();
            this.saveWorlds(false);
        }

        if (this.paused) {
            synchronized (this.pendingEvents) {
                while (!this.pendingEvents.isEmpty()) {
                    try {
                        ((FutureTask)this.pendingEvents.poll()).run();
                    } catch (Throwable var8) {
                        LOGGER.fatal(var8);
                    }
                }
            }
        } else {
            super.tick();
            if (this.minecraft.options.viewDistance != this.getPlayerManager().getChunkViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", this.minecraft.options.viewDistance, this.getPlayerManager().getChunkViewDistance());
                this.getPlayerManager().updateViewDistance(this.minecraft.options.viewDistance);
            }

            if (this.minecraft.world != null) {
                WorldData var10 = this.worlds[0].getData();
                WorldData var3 = this.minecraft.world.getData();
                if (!var10.isDifficultyLocked() && var3.getDifficulty() != var10.getDifficulty()) {
                    LOGGER.info("Changing difficulty to {}, from {}", var3.getDifficulty(), var10.getDifficulty());
                    this.setDifficulty(var3.getDifficulty());
                } else if (var3.isDifficultyLocked() && !var10.isDifficultyLocked()) {
                    LOGGER.info("Locking difficulty to {}", new Object[]{var3.getDifficulty()});

                    for (ServerWorld var7 : this.worlds) {
                        if (var7 != null) {
                            var7.getData().setDifficultyLocked(true);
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
    public WorldSettings__GameMode getDefaultGameMode() {
        return this.settings.getGameMode();
    }

    @Override
    public Difficulty getDefaultDifficulty() {
        return this.minecraft.world.getData().getDifficulty();
    }

    @Override
    public boolean isHardcore() {
        return this.settings.isHardcore();
    }

    @Override
    public boolean broadcastRconToOps() {
        return false;
    }

    @Override
    public File getRunDir() {
        return this.minecraft.gameDir;
    }

    @Override
    public boolean isDedicated() {
        return false;
    }

    @Override
    public boolean useNativeTransport() {
        return false;
    }

    @Override
    protected void onServerCrashed(CrashReport var1) {
        this.minecraft.integratedServerCrashed(var1);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport var1) {
        var1 = super.populateCrashReport(var1);
        var1.getSystemDetails().add("Type", new IntegratedServer__13414529(this));
        var1.getSystemDetails().add("Is Modded", new IntegratedServer__32794097(this));
        return var1;
    }

    @Override
    public void setDifficulty(Difficulty var1) {
        super.setDifficulty(var1);
        if (this.minecraft.world != null) {
            this.minecraft.world.getData().setDifficulty(var1);
        }
    }

    @Override
    public void populateSnooper(Snooper var1) {
        super.populateSnooper(var1);
        var1.putDynamic("snooper_partner", this.minecraft.getSnooper().getToken());
    }

    @Override
    public boolean isSnooperEnabled() {
        return Minecraft.getInstance().isSnooperEnabled();
    }

    @Override
    public String publish(WorldSettings__GameMode var1, boolean var2) {
        try {
            int var3 = -1;

            try {
                var3 = HttpUtil.getLocalPort();
            } catch (IOException var5) {
            }

            if (var3 <= 0) {
                var3 = 25564;
            }

            this.getConnection().bind(null, var3);
            LOGGER.info("Started on " + var3);
            this.published = true;
            this.pinger = new LanServerPinger(this.getServerMotd(), var3 + "");
            this.pinger.start();
            this.getPlayerManager().setDefaultGameMode(var1);
            this.getPlayerManager().setAllowCommands(var2);
            return var3 + "";
        } catch (IOException var6) {
            return null;
        }
    }

    @Override
    public void shutdown() {
        super.shutdown();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    @Override
    public void stop() {
        Futures.getUnchecked(this.executeTask(new IntegratedServer__25774920(this)));
        super.stop();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    public void resetInstance() {
        this.setInstance();
    }

    public boolean isPublished() {
        return this.published;
    }

    @Override
    public void setDefaultGameMode(WorldSettings__GameMode var1) {
        this.getPlayerManager().setDefaultGameMode(var1);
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

