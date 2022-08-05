package net.minecraft.data;

import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import net.minecraft.WorldVersion;
import org.apache.commons.lang3.mutable.MutableInt;
import org.slf4j.Logger;

public class HashCache {
    static final Logger LOGGER = LogUtils.getLogger();
    private static final String HEADER_MARKER = "// ";
    private final Path rootDir;
    private final Path cacheDir;
    private final String versionId;
    private final Map<DataProvider, HashCache.ProviderCache> existingCaches;
    private final Map<DataProvider, HashCache.CacheUpdater> cachesToWrite = new HashMap<>();
    private final Set<Path> cachePaths = new HashSet<>();
    private final int initialCount;

    private Path getProviderCachePath(DataProvider provider) {
        return this.cacheDir.resolve(Hashing.sha1().hashString(provider.getName(), StandardCharsets.UTF_8).toString());
    }

    public HashCache(Path rootDir, List<DataProvider> providers, WorldVersion version) throws IOException {
        this.versionId = version.getName();
        this.rootDir = rootDir;
        this.cacheDir = rootDir.resolve(".cache");
        Files.createDirectories(this.cacheDir);
        Map<DataProvider, HashCache.ProviderCache> map = new HashMap<>();
        int i = 0;

        for (DataProvider dataProvider : providers) {
            Path path = this.getProviderCachePath(dataProvider);
            this.cachePaths.add(path);
            HashCache.ProviderCache providerCache = readCache(rootDir, path);
            map.put(dataProvider, providerCache);
            i += providerCache.count();
        }

        this.existingCaches = map;
        this.initialCount = i;
    }

    private static HashCache.ProviderCache readCache(Path path, Path path2) {
        if (Files.isReadable(path2)) {
            try {
                return HashCache.ProviderCache.load(path, path2);
            } catch (Exception exception) {
                LOGGER.warn("Failed to parse cache {}, discarding", path2, exception);
            }
        }

        return new HashCache.ProviderCache("unknown");
    }

    public boolean shouldRunInThisVersion(DataProvider provider) {
        HashCache.ProviderCache providerCache = this.existingCaches.get(provider);
        return providerCache == null || !providerCache.version.equals(this.versionId);
    }

    public CachedOutput getUpdater(DataProvider provider) {
        return this.cachesToWrite.computeIfAbsent(provider, dataProvider -> {
            HashCache.ProviderCache providerCache = this.existingCaches.get(dataProvider);
            if (providerCache == null) {
                throw new IllegalStateException("Provider not registered: " + dataProvider.getName());
            }

            HashCache.CacheUpdater cacheUpdater = new HashCache.CacheUpdater(this.versionId, providerCache);
            this.existingCaches.put(dataProvider, cacheUpdater.newCache);
            return cacheUpdater;
        });
    }

    /**
     * Writes the cache file containing the hashes of newly created files to the disk, and deletes any stale files.
     */
    public void purgeStaleAndWrite() throws IOException {
        MutableInt mutableInt = new MutableInt();
        this.cachesToWrite.forEach((dataProvider, cacheUpdater) -> {
            Path path = this.getProviderCachePath(dataProvider);
            cacheUpdater.newCache.save(this.rootDir, path, DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now()) + "\t" + dataProvider.getName());
            mutableInt.add(cacheUpdater.writes);
        });
        Set<Path> set = new HashSet<>();
        this.existingCaches.values().forEach(providerCache -> set.addAll(providerCache.data().keySet()));
        set.add(this.rootDir.resolve("version.json"));
        MutableInt mutableInt2 = new MutableInt();
        MutableInt mutableInt3 = new MutableInt();

        try (Stream<Path> stream = Files.walk(this.rootDir)) {
            stream.forEach(path -> {
                if (!Files.isDirectory(path)) {
                    if (!this.cachePaths.contains(path)) {
                        mutableInt2.increment();
                        if (!set.contains(path)) {
                            try {
                                Files.delete(path);
                            } catch (IOException iOException) {
                                LOGGER.warn("Failed to delete file {}", path, iOException);
                            }

                            mutableInt3.increment();
                        }
                    }
                }
            });
        }

        LOGGER.info(
            "Caching: total files: {}, old count: {}, new count: {}, removed stale: {}, written: {}",
            mutableInt2,
            this.initialCount,
            set.size(),
            mutableInt3,
            mutableInt
        );
    }

    static class CacheUpdater implements CachedOutput {
        private final HashCache.ProviderCache oldCache;
        final HashCache.ProviderCache newCache;
        int writes;

        CacheUpdater(String version, HashCache.ProviderCache oldCache) {
            this.oldCache = oldCache;
            this.newCache = new HashCache.ProviderCache(version);
        }

        private boolean shouldWrite(Path path, HashCode hashCode) {
            return !Objects.equals(this.oldCache.get(path), hashCode) || !Files.exists(path);
        }

        @Override
        public void writeIfNeeded(Path filePath, byte[] data, HashCode hashCode) throws IOException {
            if (this.shouldWrite(filePath, hashCode)) {
                this.writes++;
                Files.createDirectories(filePath.getParent());
                Files.write(filePath, data);
            }

            this.newCache.put(filePath, hashCode);
        }
    }

    record ProviderCache(String version, Map<Path, HashCode> data) {
        ProviderCache(String version) {
            this(version, new HashMap<>());
        }

        @Nullable
        public HashCode get(Path path) {
            return this.data.get(path);
        }

        public void put(Path path, HashCode hashCode) {
            this.data.put(path, hashCode);
        }

        public int count() {
            return this.data.size();
        }

        public static HashCache.ProviderCache load(Path path, Path path2) throws IOException {
            try (BufferedReader bufferedReader = Files.newBufferedReader(path2, StandardCharsets.UTF_8)) {
                String string = bufferedReader.readLine();
                if (!string.startsWith("// ")) {
                    throw new IllegalStateException("Missing cache file header");
                }

                String[] strings = string.substring("// ".length()).split("\t", 2);
                String string2 = strings[0];
                Map<Path, HashCode> map = new HashMap<>();
                bufferedReader.lines().forEach(stringx -> {
                    int i = stringx.indexOf(32);
                    map.put(path.resolve(stringx.substring(i + 1)), HashCode.fromString(stringx.substring(0, i)));
                });
                return new HashCache.ProviderCache(string2, Map.copyOf(map));
            }
        }

        public void save(Path path, Path path2, String string) {
            try (BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, StandardCharsets.UTF_8)) {
                bufferedWriter.write("// ");
                bufferedWriter.write(this.version);
                bufferedWriter.write(9);
                bufferedWriter.write(string);
                bufferedWriter.newLine();

                for (Entry<Path, HashCode> entry : this.data.entrySet()) {
                    bufferedWriter.write(entry.getValue().toString());
                    bufferedWriter.write(32);
                    bufferedWriter.write(path.relativize(entry.getKey()).toString());
                    bufferedWriter.newLine();
                }
            } catch (IOException iOException) {
                HashCache.LOGGER.warn("Unable write cachefile {}: {}", path2, iOException);
            }
        }
    }
}

