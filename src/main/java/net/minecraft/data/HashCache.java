package net.minecraft.data;

import com.google.common.collect.ImmutableMap;
import com.google.common.collect.UnmodifiableIterator;
import com.google.common.hash.HashCode;
import com.google.common.hash.Hashing;
import com.mojang.logging.LogUtils;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicInteger;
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
    private final Map<String, ProviderCache> caches;
    private final Set<String> cachesToWrite = new HashSet();
    private final Set<Path> cachePaths = new HashSet();
    private final int initialCount;
    private int writes;

    private Path getProviderCachePath(String string) {
        return this.cacheDir.resolve(Hashing.sha1().hashString(string, StandardCharsets.UTF_8).toString());
    }

    public HashCache(Path path, Collection<String> collection, WorldVersion worldVersion) throws IOException {
        this.versionId = worldVersion.getName();
        this.rootDir = path;
        this.cacheDir = path.resolve(".cache");
        Files.createDirectories(this.cacheDir);
        Map<String, ProviderCache> map = new HashMap();
        int i = 0;

        ProviderCache providerCache;
        for(Iterator var6 = collection.iterator(); var6.hasNext(); i += providerCache.count()) {
            String string = (String)var6.next();
            Path path2 = this.getProviderCachePath(string);
            this.cachePaths.add(path2);
            providerCache = readCache(path, path2);
            map.put(string, providerCache);
        }

        this.caches = map;
        this.initialCount = i;
    }

    private static ProviderCache readCache(Path path, Path path2) {
        if (Files.isReadable(path2)) {
            try {
                return HashCache.ProviderCache.load(path, path2);
            } catch (Exception var3) {
                LOGGER.warn((String)"Failed to parse cache {}, discarding", (Object)path2, (Object)var3);
            }
        }

        return new ProviderCache("unknown", ImmutableMap.of());
    }

    public boolean shouldRunInThisVersion(String string) {
        ProviderCache providerCache = (ProviderCache)this.caches.get(string);
        return providerCache == null || !providerCache.version.equals(this.versionId);
    }

    public CompletableFuture<UpdateResult> generateUpdate(String string, UpdateFunction updateFunction) {
        ProviderCache providerCache = (ProviderCache)this.caches.get(string);
        if (providerCache == null) {
            throw new IllegalStateException("Provider not registered: " + string);
        } else {
            CacheUpdater cacheUpdater = new CacheUpdater(string, this.versionId, providerCache);
            return updateFunction.update(cacheUpdater).thenApply((object) -> {
                return cacheUpdater.close();
            });
        }
    }

    public void applyUpdate(UpdateResult updateResult) {
        this.caches.put(updateResult.providerId(), updateResult.cache());
        this.cachesToWrite.add(updateResult.providerId());
        this.writes += updateResult.writes();
    }

    public void purgeStaleAndWrite() throws IOException {
        Set<Path> set = new HashSet();
        this.caches.forEach((string, providerCache) -> {
            if (this.cachesToWrite.contains(string)) {
                Path path = this.getProviderCachePath(string);
                Path var10001 = this.rootDir;
                String var10003 = DateTimeFormatter.ISO_LOCAL_DATE_TIME.format(LocalDateTime.now());
                providerCache.save(var10001, path, var10003 + "\t" + string);
            }

            set.addAll(providerCache.data().keySet());
        });
        set.add(this.rootDir.resolve("version.json"));
        MutableInt mutableInt = new MutableInt();
        MutableInt mutableInt2 = new MutableInt();
        Stream<Path> stream = Files.walk(this.rootDir);

        try {
            stream.forEach((path) -> {
                if (!Files.isDirectory(path, new LinkOption[0])) {
                    if (!this.cachePaths.contains(path)) {
                        mutableInt.increment();
                        if (!set.contains(path)) {
                            try {
                                Files.delete(path);
                            } catch (IOException var6) {
                                LOGGER.warn((String)"Failed to delete file {}", (Object)path, (Object)var6);
                            }

                            mutableInt2.increment();
                        }
                    }
                }
            });
        } catch (Throwable var8) {
            if (stream != null) {
                try {
                    stream.close();
                } catch (Throwable var7) {
                    var8.addSuppressed(var7);
                }
            }

            throw var8;
        }

        if (stream != null) {
            stream.close();
        }

        LOGGER.info("Caching: total files: {}, old count: {}, new count: {}, removed stale: {}, written: {}", mutableInt, this.initialCount, set.size(), mutableInt2, this.writes);
    }

    private static record ProviderCache(String version, ImmutableMap<Path, HashCode> data) {
        ProviderCache(String string, ImmutableMap<Path, HashCode> immutableMap) {
            this.version = string;
            this.data = immutableMap;
        }

        @Nullable
        public HashCode get(Path path) {
            return (HashCode)this.data.get(path);
        }

        public int count() {
            return this.data.size();
        }

        public static ProviderCache load(Path path, Path path2) throws IOException {
            BufferedReader bufferedReader = Files.newBufferedReader(path2, StandardCharsets.UTF_8);

            ProviderCache var7;
            try {
                String string = bufferedReader.readLine();
                if (!string.startsWith("// ")) {
                    throw new IllegalStateException("Missing cache file header");
                }

                String[] strings = string.substring("// ".length()).split("\t", 2);
                String string2 = strings[0];
                ImmutableMap.Builder<Path, HashCode> builder = ImmutableMap.builder();
                bufferedReader.lines().forEach((stringx) -> {
                    int i = stringx.indexOf(32);
                    builder.put(path.resolve(stringx.substring(i + 1)), HashCode.fromString(stringx.substring(0, i)));
                });
                var7 = new ProviderCache(string2, builder.build());
            } catch (Throwable var9) {
                if (bufferedReader != null) {
                    try {
                        bufferedReader.close();
                    } catch (Throwable var8) {
                        var9.addSuppressed(var8);
                    }
                }

                throw var9;
            }

            if (bufferedReader != null) {
                bufferedReader.close();
            }

            return var7;
        }

        public void save(Path path, Path path2, String string) {
            try {
                BufferedWriter bufferedWriter = Files.newBufferedWriter(path2, StandardCharsets.UTF_8);

                try {
                    bufferedWriter.write("// ");
                    bufferedWriter.write(this.version);
                    bufferedWriter.write(9);
                    bufferedWriter.write(string);
                    bufferedWriter.newLine();
                    UnmodifiableIterator var5 = this.data.entrySet().iterator();

                    while(var5.hasNext()) {
                        Map.Entry<Path, HashCode> entry = (Map.Entry)var5.next();
                        bufferedWriter.write(((HashCode)entry.getValue()).toString());
                        bufferedWriter.write(32);
                        bufferedWriter.write(path.relativize((Path)entry.getKey()).toString());
                        bufferedWriter.newLine();
                    }
                } catch (Throwable var8) {
                    if (bufferedWriter != null) {
                        try {
                            bufferedWriter.close();
                        } catch (Throwable var7) {
                            var8.addSuppressed(var7);
                        }
                    }

                    throw var8;
                }

                if (bufferedWriter != null) {
                    bufferedWriter.close();
                }
            } catch (IOException var9) {
                HashCache.LOGGER.warn((String)"Unable write cachefile {}: {}", (Object)path2, (Object)var9);
            }

        }

        public String version() {
            return this.version;
        }

        public ImmutableMap<Path, HashCode> data() {
            return this.data;
        }
    }

    private class CacheUpdater implements CachedOutput {
        private final String provider;
        private final ProviderCache oldCache;
        private final ProviderCacheBuilder newCache;
        private final AtomicInteger writes = new AtomicInteger();
        private volatile boolean closed;

        CacheUpdater(String string, String string2, ProviderCache providerCache) {
            this.provider = string;
            this.oldCache = providerCache;
            this.newCache = new ProviderCacheBuilder(string2);
        }

        private boolean shouldWrite(Path path, HashCode hashCode) {
            return !Objects.equals(this.oldCache.get(path), hashCode) || !Files.exists(path, new LinkOption[0]);
        }

        public void writeIfNeeded(Path path, byte[] bs, HashCode hashCode) throws IOException {
            if (this.closed) {
                throw new IllegalStateException("Cannot write to cache as it has already been closed");
            } else {
                if (this.shouldWrite(path, hashCode)) {
                    this.writes.incrementAndGet();
                    Files.createDirectories(path.getParent());
                    Files.write(path, bs, new OpenOption[0]);
                }

                this.newCache.put(path, hashCode);
            }
        }

        public UpdateResult close() {
            this.closed = true;
            return new UpdateResult(this.provider, this.newCache.build(), this.writes.get());
        }
    }

    @FunctionalInterface
    public interface UpdateFunction {
        CompletableFuture<?> update(CachedOutput var1);
    }

    public static record UpdateResult(String providerId, ProviderCache cache, int writes) {
        public UpdateResult(String string, ProviderCache providerCache, int i) {
            this.providerId = string;
            this.cache = providerCache;
            this.writes = i;
        }

        public String providerId() {
            return this.providerId;
        }

        public ProviderCache cache() {
            return this.cache;
        }

        public int writes() {
            return this.writes;
        }
    }

    private static record ProviderCacheBuilder(String version, ConcurrentMap<Path, HashCode> data) {
        ProviderCacheBuilder(String string) {
            this(string, new ConcurrentHashMap());
        }

        private ProviderCacheBuilder(String string, ConcurrentMap<Path, HashCode> concurrentMap) {
            this.version = string;
            this.data = concurrentMap;
        }

        public void put(Path path, HashCode hashCode) {
            this.data.put(path, hashCode);
        }

        public ProviderCache build() {
            return new ProviderCache(this.version, ImmutableMap.copyOf((Map)this.data));
        }

        public String version() {
            return this.version;
        }

        public ConcurrentMap<Path, HashCode> data() {
            return this.data;
        }
    }
}

