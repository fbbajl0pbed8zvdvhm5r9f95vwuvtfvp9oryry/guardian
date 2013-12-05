package net.minecraft.server.integrated;

import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.world.Difficulty;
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

    public IntegratedServer(Minecraft var1, String var2, String var3, WorldSettings var4) {
        super(new File(var1.gameDir, "saves"), var1.getNetworkProxy());
        this.setUsername(var1.getSession().getUsername());
        this.setWorldSaveName(var2);
        this.setWorldName(var3);
        this.setDemo(var1.isDemo());
        this.enableBonusChest(var4.generateBonusChest());
        this.setWorldHeight(256);
        this.setPlayerManager(new IntegratedPlayerManager(this));
        this.minecraft = var1;
        this.settings = var4;
    }

    @Override
    protected void loadWorld(String var1, String var2, long var3, WorldGeneratorType var5, String var6) {
        this.convertWorld(var1);
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage var7 = this.getWorldStorageSource().get(var1, true);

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
                    this.worlds[var8] = new ServerWorld(this, var7, var2, var9, this.settings, this.profiler);
                }
            } else {
                this.worlds[var8] = new ReadOnlyServerWorld(this, var7, var2, var9, this.settings, this.worlds[0], this.profiler);
            }

            this.worlds[var8].addEventListener(new ServerWorldEventListener(this, this.worlds[var8]));
            this.getPlayerManager().setWorld(this.worlds);
        }

        this.setDifficulty(this.getDefaultDifficulty());
        this.prepareWorlds();
    }

    @Override
    protected boolean init() {
        LOGGER.info("Starting integrated minecraft server version 13w49a");
        this.setOnlineMode(false);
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

        if (!this.paused) {
            super.tick();
            if (this.minecraft.options.viewDistance != this.getPlayerManager().getChunkViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", this.minecraft.options.viewDistance, this.getPlayerManager().getChunkViewDistance());
                this.getPlayerManager().updateViewDistance(this.minecraft.options.viewDistance);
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
        return this.minecraft.options.difficulty;
    }

    @Override
    public boolean isHardcore() {
        return this.settings.isHardcore();
    }

    @Override
    protected File getRunDir() {
        return this.minecraft.gameDir;
    }

    @Override
    public boolean isDedicated() {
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
        super.stop();
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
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

