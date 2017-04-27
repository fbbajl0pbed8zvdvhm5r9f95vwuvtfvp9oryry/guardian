package net.minecraft.server.integrated;

import com.google.common.collect.Lists;
import com.google.common.util.concurrent.Futures;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.File;
import java.io.IOException;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ReadOnlyServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.server.world.ServerWorldEventListener;
import net.minecraft.snooper.Snooper;
import net.minecraft.util.HttpUtil;
import net.minecraft.util.Utils;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.util.crash.CrashReportDetail;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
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

    public IntegratedServer(
        Minecraft minecraft,
        String string,
        String string2,
        WorldSettings worldSettings,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache
    ) {
        super(
            new File(minecraft.gameDir, "saves"),
            minecraft.getNetworkProxy(),
            minecraft.getDataFixerUpper(),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache
        );
        this.setUsername(minecraft.getSession().getUsername());
        this.setWorldSaveName(string);
        this.setWorldName(string2);
        this.setDemo(minecraft.isDemo());
        this.enableBonusChest(worldSettings.generateBonusChest());
        this.setWorldHeight(256);
        this.setPlayerManager(new IntegratedPlayerManager(this));
        this.minecraft = minecraft;
        this.settings = this.isDemo() ? DemoServerWorld.SETTINGS : worldSettings;
    }

    @Override
    protected CommandManager createCommandHandler() {
        return new IntegratedCommandManager(this);
    }

    @Override
    protected void loadWorld(String string, String string2, long l, WorldGeneratorType worldGeneratorType, String string3) {
        this.convertWorld(string);
        this.worlds = new ServerWorld[3];
        this.worldTickTimes = new long[this.worlds.length][100];
        WorldStorage worldStorage = this.getWorldStorageSource().get(string, true);
        this.findResourcePack(this.getWorldSaveName(), worldStorage);
        WorldData worldData = worldStorage.loadData();
        if (worldData == null) {
            worldData = new WorldData(this.settings, string2);
        } else {
            worldData.setName(string2);
        }

        for (int i = 0; i < this.worlds.length; i++) {
            int j = 0;
            if (i == 1) {
                j = -1;
            }

            if (i == 2) {
                j = 1;
            }

            if (i == 0) {
                if (this.isDemo()) {
                    this.worlds[i] = (ServerWorld)new DemoServerWorld(this, worldStorage, worldData, j, this.profiler).load();
                } else {
                    this.worlds[i] = (ServerWorld)new ServerWorld(this, worldStorage, worldData, j, this.profiler).load();
                }

                this.worlds[i].init(this.settings);
            } else {
                this.worlds[i] = (ServerWorld)new ReadOnlyServerWorld(this, worldStorage, j, this.worlds[0], this.profiler).load();
            }

            this.worlds[i].addEventListener(new ServerWorldEventListener(this, this.worlds[i]));
        }

        this.getPlayerManager().setWorld(this.worlds);
        if (this.worlds[0].getData().getDifficulty() == null) {
            this.setDifficulty(this.minecraft.options.difficulty);
        }

        this.prepareWorlds();
    }

    @Override
    protected boolean init() throws IOException {
        LOGGER.info("Starting integrated minecraft server version 17w17b");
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
        boolean bl = this.paused;
        this.paused = Minecraft.getInstance().getNetworkHandler() != null && Minecraft.getInstance().isPaused();
        if (!bl && this.paused) {
            LOGGER.info("Saving and pausing game...");
            this.getPlayerManager().saveAll();
            this.saveWorlds(false);
        }

        if (this.paused) {
            synchronized (this.pendingEvents) {
                while (!this.pendingEvents.isEmpty()) {
                    Utils.run(this.pendingEvents.poll(), LOGGER);
                }
            }
        } else {
            super.tick();
            if (this.minecraft.options.viewDistance != this.getPlayerManager().getChunkViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", this.minecraft.options.viewDistance, this.getPlayerManager().getChunkViewDistance());
                this.getPlayerManager().updateViewDistance(this.minecraft.options.viewDistance);
            }

            if (this.minecraft.world != null) {
                WorldData worldData = this.worlds[0].getData();
                WorldData worldData2 = this.minecraft.world.getData();
                if (!worldData.isDifficultyLocked() && worldData2.getDifficulty() != worldData.getDifficulty()) {
                    LOGGER.info("Changing difficulty to {}, from {}", worldData2.getDifficulty(), worldData.getDifficulty());
                    this.setDifficulty(worldData2.getDifficulty());
                } else if (worldData2.isDifficultyLocked() && !worldData.isDifficultyLocked()) {
                    LOGGER.info("Locking difficulty to {}", worldData2.getDifficulty());

                    for (ServerWorld serverWorld : this.worlds) {
                        if (serverWorld != null) {
                            serverWorld.getData().setDifficultyLocked(true);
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
    public GameMode getDefaultGameMode() {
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
        return true;
    }

    @Override
    public boolean broacastConsoleToOps() {
        return true;
    }

    @Override
    protected void saveWorlds(boolean bl) {
        super.saveWorlds(bl);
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
    protected void onServerCrashed(CrashReport crashReport) {
        this.minecraft.integratedServerCrashed(crashReport);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport = super.populateCrashReport(crashReport);
        crashReport.getSystemDetails().add("Type", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return "Integrated Server (map_client.txt)";
            }
        });
        crashReport.getSystemDetails()
            .add(
                "Is Modded",
                new CrashReportDetail<String>() {
                    public String call() throws Exception {
                        String string = ClientBrandRetriever.getClientModName();
                        if (!string.equals("vanilla")) {
                            return "Definitely; Client brand changed to '" + string + "'";
                        } else {
                            string = IntegratedServer.this.getServerModName();
                            if (!"vanilla".equals(string)) {
                                return "Definitely; Server brand changed to '" + string + "'";
                            } else {
                                return Minecraft.class.getSigners() == null
                                    ? "Very likely; Jar signature invalidated"
                                    : "Probably not. Jar signature remains and both client + server brands are untouched.";
                            }
                        }
                    }
                }
            );
        return crashReport;
    }

    @Override
    public void setDifficulty(Difficulty difficulty) {
        super.setDifficulty(difficulty);
        if (this.minecraft.world != null) {
            this.minecraft.world.getData().setDifficulty(difficulty);
        }
    }

    @Override
    public void populateSnooper(Snooper snooper) {
        super.populateSnooper(snooper);
        snooper.putDynamic("snooper_partner", this.minecraft.getSnooper().getToken());
    }

    @Override
    public boolean isSnooperEnabled() {
        return Minecraft.getInstance().isSnooperEnabled();
    }

    @Override
    public String publish(GameMode gameMode, boolean bl) {
        try {
            int i = -1;

            try {
                i = HttpUtil.getLocalPort();
            } catch (IOException var5) {
            }

            if (i <= 0) {
                i = 25564;
            }

            this.getConnection().bind(null, i);
            LOGGER.info("Started on {}", i);
            this.published = true;
            this.pinger = new LanServerPinger(this.getServerMotd(), i + "");
            this.pinger.start();
            this.getPlayerManager().setDefaultGameMode(gameMode);
            this.getPlayerManager().setAllowCommands(bl);
            this.minecraft.player.setClientPermissionLevel(bl ? 4 : 0);
            return i + "";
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
        Futures.getUnchecked(this.executeTask(new Runnable() {
            @Override
            public void run() {
                for (ServerPlayerEntity serverPlayerEntity : Lists.newArrayList(IntegratedServer.this.getPlayerManager().getAll())) {
                    if (!serverPlayerEntity.getUuid().equals(IntegratedServer.this.minecraft.player.getUuid())) {
                        IntegratedServer.this.getPlayerManager().remove(serverPlayerEntity);
                    }
                }
            }
        }));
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
    public void setDefaultGameMode(GameMode gameMode) {
        super.setDefaultGameMode(gameMode);
        this.getPlayerManager().setDefaultGameMode(gameMode);
    }

    @Override
    public boolean areCommandBlocksEnabled() {
        return true;
    }

    @Override
    public int getOpPermissionLevel() {
        return 4;
    }

    public void reloadResources() {
        if (this.isOnSameThread()) {
            this.worlds[0].getLootTables().reload();
            this.getAdvancements().reload();
            this.getPlayerManager().reloadResources();
        } else {
            this.executeTask(new Runnable() {
                @Override
                public void run() {
                    IntegratedServer.this.reloadResources();
                }
            });
        }
    }
}

