package net.minecraft.world.level.storage;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.Maps;
import com.google.common.collect.UnmodifiableIterator;
import com.mojang.datafixers.DataFixer;
import com.mojang.datafixers.util.Pair;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.Lifecycle;
import java.io.BufferedOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import java.util.stream.Collectors;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.Nullable;
import net.minecraft.FileUtil;
import net.minecraft.SharedConstants;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.nbt.visitors.SkipFields;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.DirectoryLock;
import net.minecraft.util.MemoryReserve;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.util.datafix.DataFixers;
import net.minecraft.util.datafix.fixes.References;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import org.slf4j.Logger;
import org.slf4j.Marker;

public class LevelStorageSource {
    static final Logger LOGGER = LogUtils.getLogger();
    static final DateTimeFormatter FORMATTER;
    private static final ImmutableList<String> OLD_SETTINGS_KEYS;
    private static final String TAG_DATA = "Data";
    final Path baseDir;
    private final Path backupDir;
    final DataFixer fixerUpper;

    public LevelStorageSource(Path path, Path path2, DataFixer dataFixer) {
        this.fixerUpper = dataFixer;

        try {
            Files.createDirectories(Files.exists(path, new LinkOption[0]) ? path.toRealPath() : path);
        } catch (IOException var5) {
            throw new RuntimeException(var5);
        }

        this.baseDir = path;
        this.backupDir = path2;
    }

    public static LevelStorageSource createDefault(Path path) {
        return new LevelStorageSource(path, path.resolve("../backups"), DataFixers.getDataFixer());
    }

    private static <T> DataResult<WorldGenSettings> readWorldGenSettings(Dynamic<T> dynamic, DataFixer dataFixer, int i) {
        Dynamic<T> dynamic2 = dynamic.get("WorldGenSettings").orElseEmptyMap();
        UnmodifiableIterator var4 = OLD_SETTINGS_KEYS.iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            Optional<? extends Dynamic<?>> optional = dynamic.get(string).result();
            if (optional.isPresent()) {
                dynamic2 = dynamic2.set(string, (Dynamic)optional.get());
            }
        }

        Dynamic<T> dynamic3 = dataFixer.update(References.WORLD_GEN_SETTINGS, dynamic2, i, SharedConstants.getCurrentVersion().getWorldVersion());
        return WorldGenSettings.CODEC.parse(dynamic3);
    }

    private static WorldDataConfiguration readDataConfig(Dynamic<?> dynamic) {
        DataResult var10000 = WorldDataConfiguration.CODEC.parse(dynamic);
        Logger var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        return (WorldDataConfiguration)var10000.resultOrPartial(var10001::error).orElse(WorldDataConfiguration.DEFAULT);
    }

    public String getName() {
        return "Anvil";
    }

    public LevelCandidates findLevelCandidates() throws LevelStorageException {
        if (!Files.isDirectory(this.baseDir, new LinkOption[0])) {
            throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
        } else {
            try {
                List<LevelDirectory> list = Files.list(this.baseDir).filter((path) -> {
                    return Files.isDirectory(path, new LinkOption[0]);
                }).map(LevelDirectory::new).filter((levelDirectory) -> {
                    return Files.isRegularFile(levelDirectory.dataFile(), new LinkOption[0]) || Files.isRegularFile(levelDirectory.oldDataFile(), new LinkOption[0]);
                }).toList();
                return new LevelCandidates(list);
            } catch (IOException var2) {
                throw new LevelStorageException(Component.translatable("selectWorld.load_folder_access"));
            }
        }
    }

    public CompletableFuture<List<LevelSummary>> loadLevelSummaries(LevelCandidates levelCandidates) {
        List<CompletableFuture<LevelSummary>> list = new ArrayList(levelCandidates.levels.size());
        Iterator var3 = levelCandidates.levels.iterator();

        while(var3.hasNext()) {
            LevelDirectory levelDirectory = (LevelDirectory)var3.next();
            list.add(CompletableFuture.supplyAsync(() -> {
                boolean bl2;
                try {
                    bl2 = DirectoryLock.isLocked(levelDirectory.path());
                } catch (Exception var6) {
                    LOGGER.warn((String)"Failed to read {} lock", (Object)levelDirectory.path(), (Object)var6);
                    return null;
                }

                try {
                    LevelSummary levelSummary = (LevelSummary)this.readLevelData(levelDirectory, this.levelSummaryReader(levelDirectory, bl2));
                    return levelSummary != null ? levelSummary : null;
                } catch (OutOfMemoryError var4) {
                    MemoryReserve.release();
                    System.gc();
                    LOGGER.error((Marker)LogUtils.FATAL_MARKER, (String)"Ran out of memory trying to read summary of {}", (Object)levelDirectory.directoryName());
                    throw var4;
                } catch (StackOverflowError var5) {
                    LOGGER.error((Marker)LogUtils.FATAL_MARKER, (String)"Ran out of stack trying to read summary of {}. Assuming corruption; attempting to restore from from level.dat_old.", (Object)levelDirectory.directoryName());
                    Util.safeReplaceOrMoveFile(levelDirectory.dataFile(), levelDirectory.oldDataFile(), levelDirectory.corruptedDataFile(LocalDateTime.now()), true);
                    throw var5;
                }
            }, Util.backgroundExecutor()));
        }

        return Util.sequenceFailFastAndCancel(list).thenApply((listx) -> {
            return listx.stream().filter(Objects::nonNull).sorted().toList();
        });
    }

    private int getStorageVersion() {
        return 19133;
    }

    @Nullable
    <T> T readLevelData(LevelDirectory levelDirectory, BiFunction<Path, DataFixer, T> biFunction) {
        if (!Files.exists(levelDirectory.path(), new LinkOption[0])) {
            return null;
        } else {
            Path path = levelDirectory.dataFile();
            if (Files.exists(path, new LinkOption[0])) {
                T object = biFunction.apply(path, this.fixerUpper);
                if (object != null) {
                    return object;
                }
            }

            path = levelDirectory.oldDataFile();
            return Files.exists(path, new LinkOption[0]) ? biFunction.apply(path, this.fixerUpper) : null;
        }
    }

    @Nullable
    private static WorldDataConfiguration getDataConfiguration(Path path, DataFixer dataFixer) {
        try {
            Tag tag = readLightweightData(path);
            if (tag instanceof CompoundTag compoundTag) {
                CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                int i = compoundTag2.contains("DataVersion", 99) ? compoundTag2.getInt("DataVersion") : -1;
                Dynamic<Tag> dynamic = dataFixer.update(DataFixTypes.LEVEL.getType(), new Dynamic(NbtOps.INSTANCE, compoundTag2), i, SharedConstants.getCurrentVersion().getWorldVersion());
                return readDataConfig(dynamic);
            }
        } catch (Exception var7) {
            LOGGER.error((String)"Exception reading {}", (Object)path, (Object)var7);
        }

        return null;
    }

    static BiFunction<Path, DataFixer, Pair<WorldData, WorldDimensions.Complete>> getLevelData(DynamicOps<Tag> dynamicOps, WorldDataConfiguration worldDataConfiguration, Registry<LevelStem> registry, Lifecycle lifecycle) {
        return (path, dataFixer) -> {
            CompoundTag compoundTag2;
            try {
                compoundTag2 = NbtIo.readCompressed(path.toFile());
            } catch (IOException var17) {
                throw new UncheckedIOException(var17);
            }

            CompoundTag compoundTag3 = compoundTag2.getCompound("Data");
            CompoundTag compoundTag4 = compoundTag3.contains("Player", 10) ? compoundTag3.getCompound("Player") : null;
            compoundTag3.remove("Player");
            int i = compoundTag3.contains("DataVersion", 99) ? compoundTag3.getInt("DataVersion") : -1;
            Dynamic<Tag> dynamic = dataFixer.update(DataFixTypes.LEVEL.getType(), new Dynamic(dynamicOps, compoundTag3), i, SharedConstants.getCurrentVersion().getWorldVersion());
            DataResult var10000 = readWorldGenSettings(dynamic, dataFixer, i);
            Logger var10003 = LOGGER;
            Objects.requireNonNull(var10003);
            WorldGenSettings worldGenSettings = (WorldGenSettings)var10000.getOrThrow(false, Util.prefix("WorldGenSettings: ", var10003::error));
            LevelVersion levelVersion = LevelVersion.parse(dynamic);
            LevelSettings levelSettings = LevelSettings.parse(dynamic, worldDataConfiguration);
            WorldDimensions.Complete complete = worldGenSettings.dimensions().bake(registry);
            Lifecycle lifecycle2 = complete.lifecycle().add(lifecycle);
            PrimaryLevelData primaryLevelData = PrimaryLevelData.parse(dynamic, dataFixer, i, compoundTag4, levelSettings, levelVersion, complete.specialWorldProperty(), worldGenSettings.options(), lifecycle2);
            return Pair.of(primaryLevelData, complete);
        };
    }

    BiFunction<Path, DataFixer, LevelSummary> levelSummaryReader(LevelDirectory levelDirectory, boolean bl) {
        return (path, dataFixer) -> {
            try {
                Tag tag = readLightweightData(path);
                if (tag instanceof CompoundTag compoundTag) {
                    CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                    int i = compoundTag2.contains("DataVersion", 99) ? compoundTag2.getInt("DataVersion") : -1;
                    Dynamic<Tag> dynamic = dataFixer.update(DataFixTypes.LEVEL.getType(), new Dynamic(NbtOps.INSTANCE, compoundTag2), i, SharedConstants.getCurrentVersion().getWorldVersion());
                    LevelVersion levelVersion = LevelVersion.parse(dynamic);
                    int j = levelVersion.levelDataVersion();
                    if (j == 19132 || j == 19133) {
                        boolean bl2 = j != this.getStorageVersion();
                        Path path2 = levelDirectory.iconFile();
                        WorldDataConfiguration worldDataConfiguration = readDataConfig(dynamic);
                        LevelSettings levelSettings = LevelSettings.parse(dynamic, worldDataConfiguration);
                        FeatureFlagSet featureFlagSet = parseFeatureFlagsFromSummary(dynamic);
                        boolean bl3 = FeatureFlags.isExperimental(featureFlagSet);
                        return new LevelSummary(levelSettings, levelVersion, levelDirectory.directoryName(), bl2, bl, bl3, path2);
                    }
                } else {
                    LOGGER.warn((String)"Invalid root tag in {}", (Object)path);
                }

                return null;
            } catch (Exception var18) {
                LOGGER.error((String)"Exception reading {}", (Object)path, (Object)var18);
                return null;
            }
        };
    }

    private static FeatureFlagSet parseFeatureFlagsFromSummary(Dynamic<Tag> dynamic) {
        Set<ResourceLocation> set = (Set)dynamic.get("enabled_features").asStream().flatMap((dynamicx) -> {
            return dynamicx.asString().result().map(ResourceLocation::tryParse).stream();
        }).collect(Collectors.toSet());
        return FeatureFlags.REGISTRY.fromNames(set, (resourceLocation) -> {
        });
    }

    @Nullable
    private static Tag readLightweightData(Path path) throws IOException {
        SkipFields skipFields = new SkipFields(new FieldSelector[]{new FieldSelector("Data", CompoundTag.TYPE, "Player"), new FieldSelector("Data", CompoundTag.TYPE, "WorldGenSettings")});
        NbtIo.parseCompressed((File)path.toFile(), skipFields);
        return skipFields.getResult();
    }

    public boolean isNewLevelIdAcceptable(String string) {
        try {
            Path path = this.baseDir.resolve(string);
            Files.createDirectory(path);
            Files.deleteIfExists(path);
            return true;
        } catch (IOException var3) {
            return false;
        }
    }

    public boolean levelExists(String string) {
        return Files.isDirectory(this.baseDir.resolve(string), new LinkOption[0]);
    }

    public Path getBaseDir() {
        return this.baseDir;
    }

    public Path getBackupPath() {
        return this.backupDir;
    }

    public LevelStorageAccess createAccess(String string) throws IOException {
        return new LevelStorageAccess(string);
    }

    static {
        FORMATTER = (new DateTimeFormatterBuilder()).appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD).appendLiteral('-').appendValue(ChronoField.MONTH_OF_YEAR, 2).appendLiteral('-').appendValue(ChronoField.DAY_OF_MONTH, 2).appendLiteral('_').appendValue(ChronoField.HOUR_OF_DAY, 2).appendLiteral('-').appendValue(ChronoField.MINUTE_OF_HOUR, 2).appendLiteral('-').appendValue(ChronoField.SECOND_OF_MINUTE, 2).toFormatter();
        OLD_SETTINGS_KEYS = ImmutableList.of("RandomSeed", "generatorName", "generatorOptions", "generatorVersion", "legacy_custom_options", "MapFeatures", "BonusChest");
    }

    public static record LevelCandidates(List<LevelDirectory> levels) implements Iterable<LevelDirectory> {
        public LevelCandidates(List<LevelDirectory> list) {
            this.levels = list;
        }

        public boolean isEmpty() {
            return this.levels.isEmpty();
        }

        public Iterator<LevelDirectory> iterator() {
            return this.levels.iterator();
        }

        public List<LevelDirectory> levels() {
            return this.levels;
        }
    }

    public static record LevelDirectory(Path path) {
        public LevelDirectory(Path path) {
            this.path = path;
        }

        public String directoryName() {
            return this.path.getFileName().toString();
        }

        public Path dataFile() {
            return this.resourcePath(LevelResource.LEVEL_DATA_FILE);
        }

        public Path oldDataFile() {
            return this.resourcePath(LevelResource.OLD_LEVEL_DATA_FILE);
        }

        public Path corruptedDataFile(LocalDateTime localDateTime) {
            Path var10000 = this.path;
            String var10001 = LevelResource.LEVEL_DATA_FILE.getId();
            return var10000.resolve(var10001 + "_corrupted_" + localDateTime.format(LevelStorageSource.FORMATTER));
        }

        public Path iconFile() {
            return this.resourcePath(LevelResource.ICON_FILE);
        }

        public Path lockFile() {
            return this.resourcePath(LevelResource.LOCK_FILE);
        }

        public Path resourcePath(LevelResource levelResource) {
            return this.path.resolve(levelResource.getId());
        }

        public Path path() {
            return this.path;
        }
    }

    public class LevelStorageAccess implements AutoCloseable {
        final DirectoryLock lock;
        final LevelDirectory levelDirectory;
        private final String levelId;
        private final Map<LevelResource, Path> resources = Maps.newHashMap();

        public LevelStorageAccess(String string) throws IOException {
            this.levelId = string;
            this.levelDirectory = new LevelDirectory(LevelStorageSource.this.baseDir.resolve(string));
            this.lock = DirectoryLock.create(this.levelDirectory.path());
        }

        public String getLevelId() {
            return this.levelId;
        }

        public Path getLevelPath(LevelResource levelResource) {
            Map var10000 = this.resources;
            LevelDirectory var10002 = this.levelDirectory;
            Objects.requireNonNull(var10002);
            return (Path)var10000.computeIfAbsent(levelResource, var10002::resourcePath);
        }

        public Path getDimensionPath(ResourceKey<Level> resourceKey) {
            return DimensionType.getStorageFolder(resourceKey, this.levelDirectory.path());
        }

        private void checkLock() {
            if (!this.lock.isValid()) {
                throw new IllegalStateException("Lock is no longer valid");
            }
        }

        public PlayerDataStorage createPlayerStorage() {
            this.checkLock();
            return new PlayerDataStorage(this, LevelStorageSource.this.fixerUpper);
        }

        @Nullable
        public LevelSummary getSummary() {
            this.checkLock();
            return (LevelSummary)LevelStorageSource.this.readLevelData(this.levelDirectory, LevelStorageSource.this.levelSummaryReader(this.levelDirectory, false));
        }

        @Nullable
        public Pair<WorldData, WorldDimensions.Complete> getDataTag(DynamicOps<Tag> dynamicOps, WorldDataConfiguration worldDataConfiguration, Registry<LevelStem> registry, Lifecycle lifecycle) {
            this.checkLock();
            return (Pair)LevelStorageSource.this.readLevelData(this.levelDirectory, LevelStorageSource.getLevelData(dynamicOps, worldDataConfiguration, registry, lifecycle));
        }

        @Nullable
        public WorldDataConfiguration getDataConfiguration() {
            this.checkLock();
            return (WorldDataConfiguration)LevelStorageSource.this.readLevelData(this.levelDirectory, LevelStorageSource::getDataConfiguration);
        }

        public void saveDataTag(RegistryAccess registryAccess, WorldData worldData) {
            this.saveDataTag(registryAccess, worldData, (CompoundTag)null);
        }

        public void saveDataTag(RegistryAccess registryAccess, WorldData worldData, @Nullable CompoundTag compoundTag) {
            File file = this.levelDirectory.path().toFile();
            CompoundTag compoundTag2 = worldData.createTag(registryAccess, compoundTag);
            CompoundTag compoundTag3 = new CompoundTag();
            compoundTag3.put("Data", compoundTag2);

            try {
                File file2 = File.createTempFile("level", ".dat", file);
                NbtIo.writeCompressed(compoundTag3, file2);
                File file3 = this.levelDirectory.oldDataFile().toFile();
                File file4 = this.levelDirectory.dataFile().toFile();
                Util.safeReplaceFile(file4, file2, file3);
            } catch (Exception var10) {
                LevelStorageSource.LOGGER.error((String)"Failed to save level {}", (Object)file, (Object)var10);
            }

        }

        public Optional<Path> getIconFile() {
            return !this.lock.isValid() ? Optional.empty() : Optional.of(this.levelDirectory.iconFile());
        }

        public void deleteLevel() throws IOException {
            this.checkLock();
            final Path path = this.levelDirectory.lockFile();
            LevelStorageSource.LOGGER.info((String)"Deleting level {}", (Object)this.levelId);
            int i = 1;

            while(i <= 5) {
                LevelStorageSource.LOGGER.info((String)"Attempt {}...", (Object)i);

                try {
                    Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>() {
                        public FileVisitResult visitFile(Path pathx, BasicFileAttributes basicFileAttributes) throws IOException {
                            if (!pathx.equals(path)) {
                                LevelStorageSource.LOGGER.debug((String)"Deleting {}", (Object)pathx);
                                Files.delete(pathx);
                            }

                            return FileVisitResult.CONTINUE;
                        }

                        public FileVisitResult postVisitDirectory(Path pathx, IOException iOException) throws IOException {
                            if (iOException != null) {
                                throw iOException;
                            } else {
                                if (pathx.equals(LevelStorageAccess.this.levelDirectory.path())) {
                                    LevelStorageAccess.this.lock.close();
                                    Files.deleteIfExists(path);
                                }

                                Files.delete(pathx);
                                return FileVisitResult.CONTINUE;
                            }
                        }
                    });
                    break;
                } catch (IOException var6) {
                    if (i >= 5) {
                        throw var6;
                    }

                    LevelStorageSource.LOGGER.warn((String)"Failed to delete {}", (Object)this.levelDirectory.path(), (Object)var6);

                    try {
                        Thread.sleep(500L);
                    } catch (InterruptedException var5) {
                    }

                    ++i;
                }
            }

        }

        public void renameLevel(String string) throws IOException {
            this.checkLock();
            Path path = this.levelDirectory.dataFile();
            if (Files.exists(path, new LinkOption[0])) {
                CompoundTag compoundTag = NbtIo.readCompressed(path.toFile());
                CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                compoundTag2.putString("LevelName", string);
                NbtIo.writeCompressed(compoundTag, path.toFile());
            }

        }

        public long makeWorldBackup() throws IOException {
            this.checkLock();
            String var10000 = LocalDateTime.now().format(LevelStorageSource.FORMATTER);
            String string = var10000 + "_" + this.levelId;
            Path path = LevelStorageSource.this.getBackupPath();

            try {
                Files.createDirectories(Files.exists(path, new LinkOption[0]) ? path.toRealPath() : path);
            } catch (IOException var9) {
                throw new RuntimeException(var9);
            }

            Path path2 = path.resolve(FileUtil.findAvailableName(path, string, ".zip"));
            final ZipOutputStream zipOutputStream = new ZipOutputStream(new BufferedOutputStream(Files.newOutputStream(path2)));

            try {
                final Path path3 = Paths.get(this.levelId);
                Files.walkFileTree(this.levelDirectory.path(), new SimpleFileVisitor<Path>() {
                    public FileVisitResult visitFile(Path path, BasicFileAttributes basicFileAttributes) throws IOException {
                        if (path.endsWith("session.lock")) {
                            return FileVisitResult.CONTINUE;
                        } else {
                            String string = path3.resolve(LevelStorageAccess.this.levelDirectory.path().relativize(path)).toString().replace('\\', '/');
                            ZipEntry zipEntry = new ZipEntry(string);
                            zipOutputStream.putNextEntry(zipEntry);
                            com.google.common.io.Files.asByteSource(path.toFile()).copyTo((OutputStream)zipOutputStream);
                            zipOutputStream.closeEntry();
                            return FileVisitResult.CONTINUE;
                        }
                    }
                });
            } catch (Throwable var8) {
                try {
                    zipOutputStream.close();
                } catch (Throwable var7) {
                    var8.addSuppressed(var7);
                }

                throw var8;
            }

            zipOutputStream.close();
            return Files.size(path2);
        }

        public void close() throws IOException {
            this.lock.close();
        }
    }
}

