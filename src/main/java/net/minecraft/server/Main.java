package net.minecraft.server;

import com.mojang.authlib.yggdrasil.YggdrasilAuthenticationService;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.Lifecycle;
import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.net.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import javax.annotation.Nullable;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpec;
import joptsimple.util.PathConverter;
import joptsimple.util.PathProperties;
import net.minecraft.CrashReport;
import net.minecraft.DefaultUncaughtExceptionHandler;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.commands.Commands;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.ReportedNbtException;
import net.minecraft.network.chat.Component;
import net.minecraft.obfuscate.DontObfuscate;
import net.minecraft.server.dedicated.DedicatedServer;
import net.minecraft.server.dedicated.DedicatedServerProperties;
import net.minecraft.server.dedicated.DedicatedServerSettings;
import net.minecraft.server.level.progress.LoggerChunkProgressListener;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.ServerPacksSource;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.profiling.jfr.Environment;
import net.minecraft.util.profiling.jfr.JvmProfiler;
import net.minecraft.util.worldupdate.WorldUpgrader;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraft.world.level.storage.LevelDataAndDimensions;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.WorldData;
import org.slf4j.Logger;
import org.slf4j.Marker;

public class Main {
    private static final Logger LOGGER = LogUtils.getLogger();

    @DontObfuscate
    public static void main(String[] strings) {
        SharedConstants.tryDetectVersion();
        OptionParser optionParser = new OptionParser();
        OptionSpec<Void> optionSpec = optionParser.accepts("nogui");
        OptionSpec<Void> optionSpec2 = optionParser.accepts("initSettings", "Initializes 'server.properties' and 'eula.txt', then quits");
        OptionSpec<Void> optionSpec3 = optionParser.accepts("demo");
        OptionSpec<Void> optionSpec4 = optionParser.accepts("bonusChest");
        OptionSpec<Void> optionSpec5 = optionParser.accepts("forceUpgrade");
        OptionSpec<Void> optionSpec6 = optionParser.accepts("eraseCache");
        OptionSpec<Void> optionSpec7 = optionParser.accepts("safeMode", "Loads level with vanilla datapack only");
        OptionSpec<Void> optionSpec8 = optionParser.accepts("help").forHelp();
        OptionSpec<String> optionSpec9 = optionParser.accepts("universe").withRequiredArg().defaultsTo(".");
        OptionSpec<String> optionSpec10 = optionParser.accepts("world").withRequiredArg();
        OptionSpec<Integer> optionSpec11 = optionParser.accepts("port").withRequiredArg().ofType(Integer.class).defaultsTo(-1);
        OptionSpec<String> optionSpec12 = optionParser.accepts("serverId").withRequiredArg();
        OptionSpec<Void> optionSpec13 = optionParser.accepts("jfrProfile");
        OptionSpec<Path> optionSpec14 = optionParser.accepts("pidFile").withRequiredArg().withValuesConvertedBy(new PathConverter(new PathProperties[0]));
        OptionSpec<String> optionSpec15 = optionParser.nonOptions();

        try {
            OptionSet optionSet = optionParser.parse(strings);
            if (optionSet.has((OptionSpec)optionSpec8)) {
                optionParser.printHelpOn((OutputStream)System.err);
                return;
            }

            Path path = (Path)optionSet.valueOf((OptionSpec)optionSpec14);
            if (path != null) {
                writePidFile(path);
            }

            CrashReport.preload();
            if (optionSet.has((OptionSpec)optionSpec13)) {
                JvmProfiler.INSTANCE.start(Environment.SERVER);
            }

            Bootstrap.bootStrap();
            Bootstrap.validate();
            Util.startTimerHackThread();
            Path path2 = Paths.get("server.properties");
            DedicatedServerSettings dedicatedServerSettings = new DedicatedServerSettings(path2);
            dedicatedServerSettings.forceSave();
            Path path3 = Paths.get("eula.txt");
            Eula eula = new Eula(path3);
            if (optionSet.has((OptionSpec)optionSpec2)) {
                LOGGER.info((String)"Initialized '{}' and '{}'", (Object)path2.toAbsolutePath(), (Object)path3.toAbsolutePath());
                return;
            }

            if (!eula.hasAgreedToEULA()) {
                LOGGER.info("You need to agree to the EULA in order to run the server. Go to eula.txt for more info.");
                return;
            }

            File file = new File((String)optionSet.valueOf((OptionSpec)optionSpec9));
            Services services = Services.create(new YggdrasilAuthenticationService(Proxy.NO_PROXY), file);
            String string = (String)Optional.ofNullable((String)optionSet.valueOf((OptionSpec)optionSpec10)).orElse(dedicatedServerSettings.getProperties().levelName);
            LevelStorageSource levelStorageSource = LevelStorageSource.createDefault(file.toPath());
            LevelStorageSource.LevelStorageAccess levelStorageAccess = levelStorageSource.validateAndCreateAccess(string);
            Dynamic dynamic2;
            if (levelStorageAccess.hasWorldData()) {
                LevelSummary levelSummary3;
                try {
                    dynamic2 = levelStorageAccess.getDataTag();
                    levelSummary3 = levelStorageAccess.getSummary(dynamic2);
                } catch (NbtException | ReportedNbtException | IOException var39) {
                    LevelStorageSource.LevelDirectory levelDirectory = levelStorageAccess.getLevelDirectory();
                    LOGGER.warn((String)"Failed to load world data from {}", (Object)levelDirectory.dataFile(), (Object)var39);
                    LOGGER.info("Attempting to use fallback");

                    try {
                        dynamic2 = levelStorageAccess.getDataTagFallback();
                        levelSummary3 = levelStorageAccess.getSummary(dynamic2);
                    } catch (NbtException | ReportedNbtException | IOException var38) {
                        LOGGER.error((String)"Failed to load world data from {}", (Object)levelDirectory.oldDataFile(), (Object)var38);
                        LOGGER.error((String)"Failed to load world data from {} and {}. World files may be corrupted. Shutting down.", (Object)levelDirectory.dataFile(), (Object)levelDirectory.oldDataFile());
                        return;
                    }

                    levelStorageAccess.restoreLevelDataFromOld();
                }

                if (levelSummary3.requiresManualConversion()) {
                    LOGGER.info("This world must be opened in an older version (like 1.6.4) to be safely converted");
                    return;
                }

                if (!levelSummary3.isCompatible()) {
                    LOGGER.info("This world was created by an incompatible version.");
                    return;
                }
            } else {
                dynamic2 = null;
            }

            Dynamic<?> dynamic5 = dynamic2;
            boolean bl = optionSet.has((OptionSpec)optionSpec7);
            if (bl) {
                LOGGER.warn("Safe mode active, only vanilla datapack will be loaded");
            }

            PackRepository packRepository = ServerPacksSource.createPackRepository(levelStorageAccess);

            WorldStem worldStem2;
            try {
                WorldLoader.InitConfig initConfig = loadOrCreateConfig(dedicatedServerSettings.getProperties(), dynamic5, bl, packRepository);
                worldStem2 = (WorldStem)Util.blockUntilDone((executor) -> {
                    return WorldLoader.load(initConfig, (dataLoadContext) -> {
                        Registry<LevelStem> registry = dataLoadContext.datapackDimensions().registryOrThrow(Registries.LEVEL_STEM);
                        if (dynamic5 != null) {
                            LevelDataAndDimensions levelDataAndDimensions = LevelStorageSource.getLevelDataAndDimensions(dynamic5, dataLoadContext.dataConfiguration(), registry, dataLoadContext.datapackWorldgen());
                            return new WorldLoader.DataLoadOutput(levelDataAndDimensions.worldData(), levelDataAndDimensions.dimensions().dimensionsRegistryAccess());
                        } else {
                            LOGGER.info("No existing world data, creating new world");
                            LevelSettings levelSettings2;
                            WorldOptions worldOptions2;
                            WorldDimensions worldDimensions2;
                            if (optionSet.has(optionSpec3)) {
                                levelSettings2 = MinecraftServer.DEMO_SETTINGS;
                                worldOptions2 = WorldOptions.DEMO_OPTIONS;
                                worldDimensions2 = WorldPresets.createNormalWorldDimensions(dataLoadContext.datapackWorldgen());
                            } else {
                                DedicatedServerProperties dedicatedServerProperties = dedicatedServerSettings.getProperties();
                                levelSettings2 = new LevelSettings(dedicatedServerProperties.levelName, dedicatedServerProperties.gamemode, dedicatedServerProperties.hardcore, dedicatedServerProperties.difficulty, false, new GameRules(), dataLoadContext.dataConfiguration());
                                worldOptions2 = optionSet.has(optionSpec4) ? dedicatedServerProperties.worldOptions.withBonusChest(true) : dedicatedServerProperties.worldOptions;
                                worldDimensions2 = dedicatedServerProperties.createDimensions(dataLoadContext.datapackWorldgen());
                            }

                            WorldDimensions.Complete complete = worldDimensions2.bake(registry);
                            Lifecycle lifecycle = complete.lifecycle().add(dataLoadContext.datapackWorldgen().allRegistriesLifecycle());
                            return new WorldLoader.DataLoadOutput(new PrimaryLevelData(levelSettings2, worldOptions2, complete.specialWorldProperty(), lifecycle), complete.dimensionsRegistryAccess());
                        }
                    }, WorldStem::new, Util.backgroundExecutor(), executor);
                }).get();
            } catch (Exception var37) {
                LOGGER.warn((String)"Failed to load datapacks, can't proceed with server load. You can either fix your datapacks or reset to vanilla with --safeMode", (Throwable)var37);
                return;
            }

            RegistryAccess.Frozen frozen = worldStem2.registries().compositeAccess();
            if (optionSet.has((OptionSpec)optionSpec5)) {
                forceUpgrade(levelStorageAccess, DataFixers.getDataFixer(), optionSet.has((OptionSpec)optionSpec6), () -> {
                    return true;
                }, frozen.registryOrThrow(Registries.LEVEL_STEM));
            }

            WorldData worldData = worldStem2.worldData();
            levelStorageAccess.saveDataTag(frozen, worldData);
            final DedicatedServer dedicatedServer = (DedicatedServer)MinecraftServer.spin((threadx) -> {
                DedicatedServer dedicatedServer = new DedicatedServer(threadx, levelStorageAccess, packRepository, worldStem2, dedicatedServerSettings, DataFixers.getDataFixer(), services, LoggerChunkProgressListener::new);
                dedicatedServer.setPort((Integer)optionSet.valueOf(optionSpec11));
                dedicatedServer.setDemo(optionSet.has(optionSpec3));
                dedicatedServer.setId((String)optionSet.valueOf(optionSpec12));
                boolean bl = !optionSet.has(optionSpec) && !optionSet.valuesOf(optionSpec15).contains("nogui");
                if (bl && !GraphicsEnvironment.isHeadless()) {
                    dedicatedServer.showGui();
                }

                return dedicatedServer;
            });
            Thread thread = new Thread("Server Shutdown Thread") {
                public void run() {
                    dedicatedServer.halt(true);
                }
            };
            thread.setUncaughtExceptionHandler(new DefaultUncaughtExceptionHandler(LOGGER));
            Runtime.getRuntime().addShutdownHook(thread);
        } catch (Exception var40) {
            LOGGER.error((Marker)LogUtils.FATAL_MARKER, (String)"Failed to start the minecraft server", (Throwable)var40);
        }

    }

    private static void writePidFile(Path path) {
        try {
            long l = ProcessHandle.current().pid();
            Files.writeString(path, Long.toString(l));
        } catch (IOException var3) {
            throw new UncheckedIOException(var3);
        }
    }

    private static WorldLoader.InitConfig loadOrCreateConfig(DedicatedServerProperties dedicatedServerProperties, @Nullable Dynamic<?> dynamic, boolean bl, PackRepository packRepository) {
        boolean bl3;
        WorldDataConfiguration worldDataConfiguration3;
        if (dynamic != null) {
            WorldDataConfiguration worldDataConfiguration = LevelStorageSource.readDataConfig(dynamic);
            bl3 = false;
            worldDataConfiguration3 = worldDataConfiguration;
        } else {
            bl3 = true;
            worldDataConfiguration3 = new WorldDataConfiguration(dedicatedServerProperties.initialDataPackConfiguration, FeatureFlags.DEFAULT_FLAGS);
        }

        WorldLoader.PackConfig packConfig = new WorldLoader.PackConfig(packRepository, worldDataConfiguration3, bl, bl3);
        return new WorldLoader.InitConfig(packConfig, Commands.CommandSelection.DEDICATED, dedicatedServerProperties.functionPermissionLevel);
    }

    private static void forceUpgrade(LevelStorageSource.LevelStorageAccess levelStorageAccess, DataFixer dataFixer, boolean bl, BooleanSupplier booleanSupplier, Registry<LevelStem> registry) {
        LOGGER.info("Forcing world upgrade!");
        WorldUpgrader worldUpgrader = new WorldUpgrader(levelStorageAccess, dataFixer, registry, bl);
        Component component = null;

        while(!worldUpgrader.isFinished()) {
            Component component2 = worldUpgrader.getStatus();
            if (component != component2) {
                component = component2;
                LOGGER.info(worldUpgrader.getStatus().getString());
            }

            int i = worldUpgrader.getTotalChunks();
            if (i > 0) {
                int j = worldUpgrader.getConverted() + worldUpgrader.getSkipped();
                LOGGER.info("{}% completed ({} / {} chunks)...", Mth.floor((float)j / (float)i * 100.0F), j, i);
            }

            if (!booleanSupplier.getAsBoolean()) {
                worldUpgrader.cancel();
            } else {
                try {
                    Thread.sleep(1000L);
                } catch (InterruptedException var10) {
                }
            }
        }

    }
}

