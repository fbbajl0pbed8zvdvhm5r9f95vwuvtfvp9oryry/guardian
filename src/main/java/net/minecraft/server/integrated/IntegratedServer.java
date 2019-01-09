package net.minecraft.server.integrated;

import com.google.common.collect.Lists;
import com.google.gson.JsonElement;
import com.mojang.authlib.GameProfileRepository;
import com.mojang.authlib.minecraft.MinecraftSessionService;
import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import java.io.File;
import java.io.IOException;
import java.util.UUID;
import java.util.function.BooleanSupplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.Minecraft;
import net.minecraft.network.encryption.EncryptionUtils;
import net.minecraft.server.GameProfileCache;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.entity.living.player.ServerPlayerEntity;
import net.minecraft.server.world.DemoServerWorld;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.snooper.Snooper;
import net.minecraft.unmapped.C_27121018;
import net.minecraft.unmapped.C_88680675;
import net.minecraft.util.crash.CrashReport;
import net.minecraft.world.Difficulty;
import net.minecraft.world.GameMode;
import net.minecraft.world.WorldData;
import net.minecraft.world.WorldSettings;
import net.minecraft.world.dimension.DimensionType;
import net.minecraft.world.gen.WorldGeneratorType;
import net.minecraft.world.storage.DimensionDataStorage;
import net.minecraft.world.storage.WorldStorage;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class IntegratedServer extends MinecraftServer {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Minecraft minecraft;
    private final WorldSettings settings;
    private boolean paused;
    private int lanPort = -1;
    private LanServerPinger pinger;
    private UUID localPlayerUuid;

    public IntegratedServer(
        Minecraft minecraft,
        String string,
        String string2,
        WorldSettings worldSettings,
        YggdrasilAuthenticationService yggdrasilAuthenticationService,
        MinecraftSessionService minecraftSessionService,
        GameProfileRepository gameProfileRepository,
        GameProfileCache gameProfileCache,
        C_88680675 c_88680675
    ) {
        super(
            new File(minecraft.gameDir, "saves"),
            minecraft.getNetworkProxy(),
            minecraft.getDataFixerUpper(),
            new CommandManager(false),
            yggdrasilAuthenticationService,
            minecraftSessionService,
            gameProfileRepository,
            gameProfileCache,
            c_88680675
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
    public void loadWorld(String string, String string2, long l, WorldGeneratorType worldGeneratorType, JsonElement jsonElement) {
        this.convertWorld(string);
        WorldStorage worldStorage = this.getWorldStorageSource().get(string, this);
        this.findResourcePack(this.getWorldSaveName(), worldStorage);
        WorldData worldData = worldStorage.loadData();
        if (worldData == null) {
            worldData = new WorldData(this.settings, string2);
        } else {
            worldData.setName(string2);
        }

        this.loadDataPacks(worldStorage.getDirectory(), worldData);
        DimensionDataStorage dimensionDataStorage = new DimensionDataStorage(worldStorage);
        C_27121018 c_27121018 = this.f_52740393.m_23126523(11);
        this.initWorlds(worldStorage, dimensionDataStorage, worldData, this.settings, c_27121018);
        if (this.getWorld(DimensionType.OVERWORLD).getData().getDifficulty() == null) {
            this.setDifficulty(this.minecraft.options.difficulty);
        }

        this.prepareWorlds(dimensionDataStorage, c_27121018);
    }

    @Override
    public boolean init() throws IOException {
        LOGGER.info("Starting integrated minecraft server version " + SharedConstants.m_66841122().getName());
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
        this.setMotd(this.getUsername() + " - " + this.getWorld(DimensionType.OVERWORLD).getData().getName());
        return true;
    }

    @Override
    public void tick(BooleanSupplier booleanSupplier) {
        boolean bl = this.paused;
        this.paused = Minecraft.getInstance().getNetworkHandler() != null && Minecraft.getInstance().isPaused();
        if (!bl && this.paused) {
            LOGGER.info("Saving and pausing game...");
            this.getPlayerManager().saveAll();
            this.saveWorlds(false, true);
        }

        if (!this.paused) {
            super.tick(booleanSupplier);
            int i = Math.max(2, this.minecraft.options.viewDistance + -2);
            if (i != this.getPlayerManager().getChunkViewDistance()) {
                LOGGER.info("Changing view distance to {}, from {}", i, this.getPlayerManager().getChunkViewDistance());
                this.getPlayerManager().updateViewDistance(i);
            }

            if (this.minecraft.world != null) {
                WorldData worldData = this.getWorld(DimensionType.OVERWORLD).getData();
                WorldData worldData2 = this.minecraft.world.getData();
                if (!worldData.isDifficultyLocked() && worldData2.getDifficulty() != worldData.getDifficulty()) {
                    LOGGER.info("Changing difficulty to {}, from {}", worldData2.getDifficulty(), worldData.getDifficulty());
                    this.setDifficulty(worldData2.getDifficulty());
                } else if (worldData2.isDifficultyLocked() && !worldData.isDifficultyLocked()) {
                    LOGGER.info("Locking difficulty to {}", worldData2.getDifficulty());

                    for (ServerWorld serverWorld : this.getWorlds()) {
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
    public boolean sendCommandSuccessToOps() {
        return true;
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
    public void onServerCrashed(CrashReport crashReport) {
        this.minecraft.integratedServerCrashed(crashReport);
    }

    @Override
    public CrashReport populateCrashReport(CrashReport crashReport) {
        crashReport = super.populateCrashReport(crashReport);
        crashReport.getSystemDetails().add("Type", "Integrated Server (map_client.txt)");
        crashReport.getSystemDetails()
            .add(
                "Is Modded",
                () -> {
                    String string = ClientBrandRetriever.getClientModName();
                    if (!string.equals("vanilla")) {
                        return "Definitely; Client brand changed to '" + string + "'";
                    } else {
                        string = this.getServerModName();
                        if (!"vanilla".equals(string)) {
                            return "Definitely; Server brand changed to '" + string + "'";
                        } else {
                            return Minecraft.class.getSigners() == null
                                ? "Very likely; Jar signature invalidated"
                                : "Probably not. Jar signature remains and both client + server brands are untouched.";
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
    public boolean publish(GameMode gameMode, boolean bl, int i) {
        try {
            this.getConnection().bind(null, i);
            LOGGER.info("Started serving on {}", i);
            this.lanPort = i;
            this.pinger = new LanServerPinger(this.getServerMotd(), i + "");
            this.pinger.start();
            this.getPlayerManager().setDefaultGameMode(gameMode);
            this.getPlayerManager().setAllowCommands(bl);
            int j = this.getPermissions(this.minecraft.player.getGameProfile());
            this.minecraft.player.setClientPermissionLevel(j);

            for (ServerPlayerEntity serverPlayerEntity : this.getPlayerManager().getAll()) {
                this.getCommandHandler().sendCommands(serverPlayerEntity);
            }

            return true;
        } catch (IOException var7) {
            return false;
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
    public void stop(boolean bl) {
        this.submitAsync(() -> {
            for (ServerPlayerEntity serverPlayerEntity : Lists.newArrayList(this.getPlayerManager().getAll())) {
                if (!serverPlayerEntity.getUuid().equals(this.localPlayerUuid)) {
                    this.getPlayerManager().remove(serverPlayerEntity);
                }
            }
        }).join();
        super.stop(bl);
        if (this.pinger != null) {
            this.pinger.interrupt();
            this.pinger = null;
        }
    }

    @Override
    public boolean isPublished() {
        return this.lanPort > -1;
    }

    @Override
    public int getServerPort() {
        return this.lanPort;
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
        return 2;
    }

    public void setLocalPlayerUuid(UUID uUID) {
        this.localPlayerUuid = uUID;
    }
}

