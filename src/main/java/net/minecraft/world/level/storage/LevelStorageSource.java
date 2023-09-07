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
import java.io.BufferedReader;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.UncheckedIOException;
import java.nio.file.FileVisitResult;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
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
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.FileUtil;
import net.minecraft.ReportedException;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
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
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldGenSettings;
import net.minecraft.world.level.validation.ContentValidationException;
import net.minecraft.world.level.validation.DirectoryValidator;
import net.minecraft.world.level.validation.ForbiddenSymlinkInfo;
import net.minecraft.world.level.validation.PathAllowList;
import org.slf4j.Logger;

public class LevelStorageSource {
    static final Logger LOGGER = LogUtils.getLogger();
    static final DateTimeFormatter FORMATTER;
    private static final ImmutableList<String> OLD_SETTINGS_KEYS;
    private static final String TAG_DATA = "Data";
    private static final PathMatcher NO_SYMLINKS_ALLOWED;
    public static final String ALLOWED_SYMLINKS_CONFIG_NAME = "allowed_symlinks.txt";
    private final Path baseDir;
    private final Path backupDir;
    final DataFixer fixerUpper;
    private final DirectoryValidator worldDirValidator;

    public LevelStorageSource(Path path, Path path2, DirectoryValidator directoryValidator, DataFixer dataFixer) {
        this.fixerUpper = dataFixer;

        try {
            FileUtil.createDirectoriesSafe(path);
        } catch (IOException var6) {
            throw new UncheckedIOException(var6);
        }

        this.baseDir = path;
        this.backupDir = path2;
        this.worldDirValidator = directoryValidator;
    }

    public static DirectoryValidator parseValidator(Path path) {
        if (Files.exists(path, new LinkOption[0])) {
            try {
                BufferedReader bufferedReader = Files.newBufferedReader(path);

                DirectoryValidator var2;
                try {
                    var2 = new DirectoryValidator(PathAllowList.readPlain(bufferedReader));
                } catch (Throwable var5) {
                    if (bufferedReader != null) {
                        try {
                            bufferedReader.close();
                        } catch (Throwable var4) {
                            var5.addSuppressed(var4);
                        }
                    }

                    throw var5;
                }

                if (bufferedReader != null) {
                    bufferedReader.close();
                }

                return var2;
            } catch (Exception var6) {
                LOGGER.error((String)"Failed to parse {}, disallowing all symbolic links", (Object)"allowed_symlinks.txt", (Object)var6);
            }
        }

        return new DirectoryValidator(NO_SYMLINKS_ALLOWED);
    }

    public static LevelStorageSource createDefault(Path path) {
        DirectoryValidator directoryValidator = parseValidator(path.resolve("allowed_symlinks.txt"));
        return new LevelStorageSource(path, path.resolve("../backups"), directoryValidator, DataFixers.getDataFixer());
    }

    private static <T> DataResult<WorldGenSettings> readWorldGenSettings(Dynamic<T> dynamic, DataFixer dataFixer, int i) {
        Dynamic<T> dynamic2 = dynamic.get("WorldGenSettings").orElseEmptyMap();
        UnmodifiableIterator var4 = OLD_SETTINGS_KEYS.iterator();

        while(var4.hasNext()) {
            String string = (String)var4.next();
            Optional<Dynamic<T>> optional = dynamic.get(string).result();
            if (optional.isPresent()) {
                dynamic2 = dynamic2.set(string, (Dynamic)optional.get());
            }
        }

        Dynamic<T> dynamic3 = DataFixTypes.WORLD_GEN_SETTINGS.updateToCurrentVersion(dataFixer, dynamic2, i);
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
                Stream<Path> stream = Files.list(this.baseDir);

                LevelCandidates var3;
                try {
                    List<LevelDirectory> list = stream.filter((path) -> {
                        return Files.isDirectory(path, new LinkOption[0]);
                    }).map(LevelDirectory::new).filter((levelDirectory) -> {
                        return Files.isRegularFile(levelDirectory.dataFile(), new LinkOption[0]) || Files.isRegularFile(levelDirectory.oldDataFile(), new LinkOption[0]);
                    }).toList();
                    var3 = new LevelCandidates(list);
                } catch (Throwable var5) {
                    if (stream != null) {
                        try {
                            stream.close();
                        } catch (Throwable var4) {
                            var5.addSuppressed(var4);
                        }
                    }

                    throw var5;
                }

                if (stream != null) {
                    stream.close();
                }

                return var3;
            } catch (IOException var6) {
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
                } catch (Exception var14) {
                    LOGGER.warn((String)"Failed to read {} lock", (Object)levelDirectory.path(), (Object)var14);
                    return null;
                }

                try {
                    LevelSummary levelSummary = (LevelSummary)this.readLevelData(levelDirectory, this.levelSummaryReader(levelDirectory, bl2));
                    return levelSummary != null ? levelSummary : null;
                } catch (OutOfMemoryError var12) {
                    MemoryReserve.release();
                    System.gc();
                    String string = "Ran out of memory trying to read summary of world folder \"" + levelDirectory.directoryName() + "\"";
                    LOGGER.error(LogUtils.FATAL_MARKER, string);
                    OutOfMemoryError outOfMemoryError2 = new OutOfMemoryError("Ran out of memory reading level data");
                    outOfMemoryError2.initCause(var12);
                    CrashReport crashReport = CrashReport.forThrowable(outOfMemoryError2, string);
                    CrashReportCategory crashReportCategory = crashReport.addCategory("World details");
                    crashReportCategory.setDetail("Folder Name", (Object)levelDirectory.directoryName());

                    try {
                        long l = Files.size(levelDirectory.dataFile());
                        crashReportCategory.setDetail("level.dat size", (Object)l);
                    } catch (IOException var11) {
                        crashReportCategory.setDetailError("level.dat size", var11);
                    }

                    throw new ReportedException(crashReport);
                } catch (StackOverflowError var13) {
                    LOGGER.error(LogUtils.FATAL_MARKER, "Ran out of stack trying to read summary of world folder \"{}\". Assuming corruption; attempting to restore from from {}.", levelDirectory.directoryName(), levelDirectory.oldDataFile());
                    Util.safeReplaceOrMoveFile(levelDirectory.dataFile(), levelDirectory.oldDataFile(), levelDirectory.corruptedDataFile(LocalDateTime.now()), true);
                    throw var13;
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
                int i = NbtUtils.getDataVersion(compoundTag2, -1);
                Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(dataFixer, new Dynamic(NbtOps.INSTANCE, compoundTag2), i);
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
            int i = NbtUtils.getDataVersion(compoundTag3, -1);
            Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(dataFixer, new Dynamic(dynamicOps, compoundTag3), i);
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
                if (Files.isSymbolicLink(path)) {
                    List<ForbiddenSymlinkInfo> list = this.worldDirValidator.validateSymlink(path);
                    if (!list.isEmpty()) {
                        LOGGER.warn((String)"{}", (Object)ContentValidationException.getMessage(path, list));
                        return new LevelSummary.SymlinkLevelSummary(levelDirectory.directoryName(), levelDirectory.iconFile());
                    }
                }

                Tag tag = readLightweightData(path);
                if (tag instanceof CompoundTag compoundTag) {
                    CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                    int i = NbtUtils.getDataVersion(compoundTag2, -1);
                    Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(dataFixer, new Dynamic(NbtOps.INSTANCE, compoundTag2), i);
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

    private static FeatureFlagSet parseFeatureFlagsFromSummary(Dynamic<?> dynamic) {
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
            Path path = this.getLevelPath(string);
            Files.createDirectory(path);
            Files.deleteIfExists(path);
            return true;
        } catch (IOException var3) {
            return false;
        }
    }

    public boolean levelExists(String string) {
        try {
            return Files.isDirectory(this.getLevelPath(string), new LinkOption[0]);
        } catch (InvalidPathException var3) {
            return false;
        }
    }

    private Path getLevelPath(String string) {
        return this.baseDir.resolve(string);
    }

    public Path getBaseDir() {
        return this.baseDir;
    }

    public Path getBackupPath() {
        return this.backupDir;
    }

    public LevelStorageAccess validateAndCreateAccess(String string) throws IOException, ContentValidationException {
        Path path = this.getLevelPath(string);
        List<ForbiddenSymlinkInfo> list = this.worldDirValidator.validateDirectory(path, true);
        if (!list.isEmpty()) {
            throw new ContentValidationException(path, list);
        } else {
            return new LevelStorageAccess(string, path);
        }
    }

    public LevelStorageAccess createAccess(String string) throws IOException {
        Path path = this.getLevelPath(string);
        return new LevelStorageAccess(string, path);
    }

    public DirectoryValidator getWorldDirValidator() {
        return this.worldDirValidator;
    }

    static {
        FORMATTER = (new DateTimeFormatterBuilder()).appendValue(ChronoField.YEAR, 4, 10, SignStyle.EXCEEDS_PAD).appendLiteral('-').appendValue(ChronoField.MONTH_OF_YEAR, 2).appendLiteral('-').appendValue(ChronoField.DAY_OF_MONTH, 2).appendLiteral('_').appendValue(ChronoField.HOUR_OF_DAY, 2).appendLiteral('-').appendValue(ChronoField.MINUTE_OF_HOUR, 2).appendLiteral('-').appendValue(ChronoField.SECOND_OF_MINUTE, 2).toFormatter();
        OLD_SETTINGS_KEYS = ImmutableList.of("RandomSeed", "generatorName", "generatorOptions", "generatorVersion", "legacy_custom_options", "MapFeatures", "BonusChest");
        NO_SYMLINKS_ALLOWED = (path) -> {
            return false;
        };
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

        LevelStorageAccess(String string, Path path) throws IOException {
            this.levelId = string;
            this.levelDirectory = new LevelDirectory(path);
            this.lock = DirectoryLock.create(path);
        }

        public LevelStorageSource parent() {
            return LevelStorageSource.this;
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

                        public FileVisitResult postVisitDirectory(Path pathx, @Nullable IOException iOException) throws IOException {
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
                FileUtil.createDirectoriesSafe(path);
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

