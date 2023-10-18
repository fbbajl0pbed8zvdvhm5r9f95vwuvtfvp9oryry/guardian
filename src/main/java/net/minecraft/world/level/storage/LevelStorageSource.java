package net.minecraft.world.level.storage;

import com.google.common.collect.Maps;
import com.mojang.datafixers.DataFixer;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Dynamic;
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
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.Paths;
import java.nio.file.SimpleFileVisitor;
import java.nio.file.attribute.BasicFileAttributes;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeFormatterBuilder;
import java.time.format.SignStyle;
import java.time.temporal.ChronoField;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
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
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.NbtFormatException;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.visitors.FieldSelector;
import net.minecraft.nbt.visitors.SkipFields;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.WorldLoader;
import net.minecraft.server.packs.repository.PackRepository;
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
    private static final String TAG_DATA = "Data";
    private static final PathMatcher NO_SYMLINKS_ALLOWED;
    public static final String ALLOWED_SYMLINKS_CONFIG_NAME = "allowed_symlinks.txt";
    private static final int UNCOMPRESSED_NBT_QUOTA = 104857600;
    private final Path baseDir;
    private final Path backupDir;
    final DataFixer fixerUpper;
    private final DirectoryValidator worldDirValidator;
    boolean crashedWhileSaving;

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

    public static WorldDataConfiguration readDataConfig(Dynamic<?> dynamic) {
        DataResult var10000 = WorldDataConfiguration.CODEC.parse(dynamic);
        Logger var10001 = LOGGER;
        Objects.requireNonNull(var10001);
        return (WorldDataConfiguration)var10000.resultOrPartial(var10001::error).orElse(WorldDataConfiguration.DEFAULT);
    }

    public static WorldLoader.PackConfig getPackConfig(Dynamic<?> dynamic, PackRepository packRepository, boolean bl) {
        return new WorldLoader.PackConfig(packRepository, readDataConfig(dynamic), bl, false);
    }

    public static LevelDataAndDimensions getLevelDataAndDimensions(Dynamic<?> dynamic, WorldDataConfiguration worldDataConfiguration, Registry<LevelStem> registry, RegistryAccess.Frozen frozen) {
        Dynamic<?> dynamic2 = wrapWithRegistryOps(dynamic, frozen);
        Dynamic<?> dynamic3 = dynamic2.get("WorldGenSettings").orElseEmptyMap();
        DataResult var10000 = WorldGenSettings.CODEC.parse(dynamic3);
        Logger var10003 = LOGGER;
        Objects.requireNonNull(var10003);
        WorldGenSettings worldGenSettings = (WorldGenSettings)var10000.getOrThrow(false, Util.prefix("WorldGenSettings: ", var10003::error));
        LevelSettings levelSettings = LevelSettings.parse(dynamic2, worldDataConfiguration);
        WorldDimensions.Complete complete = worldGenSettings.dimensions().bake(registry);
        Lifecycle lifecycle = complete.lifecycle().add(frozen.allRegistriesLifecycle());
        PrimaryLevelData primaryLevelData = PrimaryLevelData.parse(dynamic2, levelSettings, complete.specialWorldProperty(), worldGenSettings.options(), lifecycle);
        return new LevelDataAndDimensions(primaryLevelData, complete);
    }

    private static <T> Dynamic<T> wrapWithRegistryOps(Dynamic<T> dynamic, RegistryAccess.Frozen frozen) {
        RegistryOps<T> registryOps = RegistryOps.create(dynamic.getOps(), (HolderLookup.Provider)frozen);
        return new Dynamic(registryOps, dynamic.getValue());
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
                } catch (Exception var13) {
                    LOGGER.warn((String)"Failed to read {} lock", (Object)levelDirectory.path(), (Object)var13);
                    return null;
                }

                try {
                    return this.readLevelSummary(levelDirectory, bl2);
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

    static CompoundTag readLevelDataTagRaw(Path path) throws IOException {
        return NbtIo.readCompressed(path.toFile(), NbtAccounter.create(104857600L));
    }

    static Dynamic<?> readLevelDataTagFixed(Path path, DataFixer dataFixer) throws IOException {
        CompoundTag compoundTag = readLevelDataTagRaw(path);
        CompoundTag compoundTag2 = compoundTag.getCompound("Data");
        int i = NbtUtils.getDataVersion(compoundTag2, -1);
        Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(dataFixer, new Dynamic(NbtOps.INSTANCE, compoundTag2), i);
        Dynamic<?> dynamic2 = dynamic.get("Player").orElseEmptyMap();
        Dynamic<?> dynamic3 = DataFixTypes.PLAYER.updateToCurrentVersion(dataFixer, dynamic2, i);
        dynamic = dynamic.set("Player", dynamic3);
        Dynamic<?> dynamic4 = dynamic.get("WorldGenSettings").orElseEmptyMap();
        Dynamic<?> dynamic5 = DataFixTypes.WORLD_GEN_SETTINGS.updateToCurrentVersion(dataFixer, dynamic4, i);
        dynamic = dynamic.set("WorldGenSettings", dynamic5);
        return dynamic;
    }

    private LevelSummary readLevelSummary(LevelDirectory levelDirectory, boolean bl) {
        Path path = levelDirectory.dataFile();
        if (Files.exists(path, new LinkOption[0])) {
            try {
                if (Files.isSymbolicLink(path)) {
                    List<ForbiddenSymlinkInfo> list = this.worldDirValidator.validateSymlink(path);
                    if (!list.isEmpty()) {
                        LOGGER.warn((String)"{}", (Object)ContentValidationException.getMessage(path, list));
                        return new LevelSummary.SymlinkLevelSummary(levelDirectory.directoryName(), levelDirectory.iconFile());
                    }
                }

                Tag tag = readLightweightData(path);
                if (tag instanceof CompoundTag) {
                    CompoundTag compoundTag = (CompoundTag)tag;
                    CompoundTag compoundTag2 = compoundTag.getCompound("Data");
                    int i = NbtUtils.getDataVersion(compoundTag2, -1);
                    Dynamic<?> dynamic = DataFixTypes.LEVEL.updateToCurrentVersion(this.fixerUpper, new Dynamic(NbtOps.INSTANCE, compoundTag2), i);
                    return this.makeLevelSummary(dynamic, levelDirectory, bl);
                }

                LOGGER.warn((String)"Invalid root tag in {}", (Object)path);
            } catch (Exception var9) {
                LOGGER.error((String)"Exception reading {}", (Object)path, (Object)var9);
            }
        }

        return new LevelSummary.CorruptedLevelSummary(levelDirectory.directoryName(), levelDirectory.iconFile(), getFileModificationTime(levelDirectory));
    }

    private static long getFileModificationTime(LevelDirectory levelDirectory) {
        Instant instant = getFileModificationTime(levelDirectory.dataFile());
        if (instant == null) {
            instant = getFileModificationTime(levelDirectory.oldDataFile());
        }

        return instant == null ? -1L : instant.toEpochMilli();
    }

    @Nullable
    static Instant getFileModificationTime(Path path) {
        try {
            return Files.getLastModifiedTime(path).toInstant();
        } catch (IOException var2) {
            return null;
        }
    }

    LevelSummary makeLevelSummary(Dynamic<?> dynamic, LevelDirectory levelDirectory, boolean bl) {
        LevelVersion levelVersion = LevelVersion.parse(dynamic);
        int i = levelVersion.levelDataVersion();
        if (i != 19132 && i != 19133) {
            throw new NbtFormatException("Unknown data version: " + Integer.toHexString(i));
        } else {
            boolean bl2 = i != this.getStorageVersion();
            Path path = levelDirectory.iconFile();
            WorldDataConfiguration worldDataConfiguration = readDataConfig(dynamic);
            LevelSettings levelSettings = LevelSettings.parse(dynamic, worldDataConfiguration);
            FeatureFlagSet featureFlagSet = parseFeatureFlagsFromSummary(dynamic);
            boolean bl3 = FeatureFlags.isExperimental(featureFlagSet);
            return new LevelSummary(levelSettings, levelVersion, levelDirectory.directoryName(), bl2, bl, bl3, path);
        }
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
        NbtIo.parseCompressed((File)path.toFile(), skipFields, NbtAccounter.create(104857600L));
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

    public Path getLevelPath(String string) {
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

        public Path rawDataFile(LocalDateTime localDateTime) {
            Path var10000 = this.path;
            String var10001 = LevelResource.LEVEL_DATA_FILE.getId();
            return var10000.resolve(var10001 + "_raw_" + localDateTime.format(LevelStorageSource.FORMATTER));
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

        public void safeClose() {
            try {
                this.close();
            } catch (IOException var2) {
                LevelStorageSource.LOGGER.warn((String)"Failed to unlock access to level {}", (Object)this.getLevelId(), (Object)var2);
            }

        }

        public LevelStorageSource parent() {
            return LevelStorageSource.this;
        }

        public LevelDirectory getLevelDirectory() {
            return this.levelDirectory;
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

        public LevelSummary getSummary(Dynamic<?> dynamic) {
            this.checkLock();
            return LevelStorageSource.this.makeLevelSummary(dynamic, this.levelDirectory, false);
        }

        public Dynamic<?> getDataTag() throws IOException {
            return this.getDataTag(false);
        }

        public Dynamic<?> getDataTagFallback() throws IOException {
            return this.getDataTag(true);
        }

        private Dynamic<?> getDataTag(boolean bl) throws IOException {
            this.checkLock();
            return LevelStorageSource.readLevelDataTagFixed(bl ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile(), LevelStorageSource.this.fixerUpper);
        }

        public void saveDataTag(RegistryAccess registryAccess, WorldData worldData) {
            this.saveDataTag(registryAccess, worldData, (CompoundTag)null);
        }

        public void saveDataTag(RegistryAccess registryAccess, WorldData worldData, @Nullable CompoundTag compoundTag) {
            CompoundTag compoundTag2 = worldData.createTag(registryAccess, compoundTag);
            CompoundTag compoundTag3 = new CompoundTag();
            compoundTag3.put("Data", compoundTag2);
            this.saveLevelData(compoundTag3);
        }

        private void saveLevelData(CompoundTag compoundTag) {
            File file = this.levelDirectory.path().toFile();
            Exception exception = null;

            File file5;
            try {
                file5 = File.createTempFile("level", ".dat", file);
                NbtIo.writeCompressed(compoundTag, file5);
                File file3 = this.levelDirectory.oldDataFile().toFile();
                File file4 = this.levelDirectory.dataFile().toFile();
                Util.safeReplaceFile(file4, file5, file3);
            } catch (Exception var9) {
                LevelStorageSource.LOGGER.error((String)"Failed to save level {}", (Object)file, (Object)var9);
                exception = var9;
            }

            file5 = this.levelDirectory.dataFile().toFile();

            try {
                NbtIo.readCompressed(file5, NbtAccounter.create(104857600L));
            } catch (Exception var10) {
                if (LevelStorageSource.this.crashedWhileSaving) {
                    LevelStorageSource.LOGGER.error((String)"Failed to save level {}. Skipping further handling, reported errors earlier already.", (Object)file, (Object)var10);
                } else {
                    LevelStorageSource.this.crashedWhileSaving = true;
                    CrashReport crashReport = new CrashReport("Won the zlib-lottery?", new IllegalStateException("Failed to read back written world data", exception));
                    CrashReportCategory crashReportCategory = crashReport.addCategory("level.dat");
                    crashReportCategory.setDetail("World folder", (Object)this.levelDirectory.directoryName());
                    Object var10002;
                    if (var10 instanceof ReportedException) {
                        ReportedException reportedException = (ReportedException)var10;
                        var10002 = reportedException.getCause();
                    } else {
                        var10002 = var10;
                    }

                    crashReportCategory.setDetail("Reading Exception", (Object)((Throwable)var10002).toString());
                    crashReportCategory.setDetail("Uncompressed", () -> {
                        return Base64.getEncoder().encodeToString(NbtIo.writeToByteArray(compoundTag));
                    });
                    crashReportCategory.setDetail("Compressed saved", () -> {
                        return Base64.getEncoder().encodeToString(Files.readAllBytes(file5.toPath()));
                    });
                    crashReportCategory.setDetail("Compressed array", () -> {
                        return Base64.getEncoder().encodeToString(NbtIo.writeToByteArrayCompressed(compoundTag));
                    });
                    LocalDateTime localDateTime = LocalDateTime.now();
                    crashReportCategory.setDetail("Corrupted file", () -> {
                        Path path = this.levelDirectory.corruptedDataFile(localDateTime);
                        Files.move(file5.toPath(), path);
                        return path.getFileName().toString();
                    });
                    crashReportCategory.setDetail("Raw file", () -> {
                        Path path = this.levelDirectory.rawDataFile(localDateTime);
                        Files.write(path, NbtIo.writeToByteArray(compoundTag), new OpenOption[0]);
                        return path.getFileName().toString();
                    });
                    throw new ReportedException(crashReport);
                }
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
            this.modifyLevelDataWithoutDatafix((compoundTag) -> {
                compoundTag.putString("LevelName", string.trim());
            });
        }

        public void renameAndDropPlayer(String string) throws IOException {
            this.modifyLevelDataWithoutDatafix((compoundTag) -> {
                compoundTag.putString("LevelName", string.trim());
                compoundTag.remove("Player");
            });
        }

        private void modifyLevelDataWithoutDatafix(Consumer<CompoundTag> consumer) throws IOException {
            this.checkLock();
            CompoundTag compoundTag = LevelStorageSource.readLevelDataTagRaw(this.levelDirectory.dataFile());
            consumer.accept(compoundTag.getCompound("Data"));
            this.saveLevelData(compoundTag);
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

        public boolean hasWorldData() {
            return Files.exists(this.levelDirectory.dataFile(), new LinkOption[0]) || Files.exists(this.levelDirectory.oldDataFile(), new LinkOption[0]);
        }

        public void close() throws IOException {
            this.lock.close();
        }

        public boolean restoreLevelDataFromOld() {
            return Util.safeReplaceOrMoveFile(this.levelDirectory.dataFile(), this.levelDirectory.oldDataFile(), this.levelDirectory.corruptedDataFile(LocalDateTime.now()), true);
        }

        @Nullable
        public Instant getFileModificationTime(boolean bl) {
            return LevelStorageSource.getFileModificationTime(bl ? this.levelDirectory.oldDataFile() : this.levelDirectory.dataFile());
        }
    }
}

