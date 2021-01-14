package net.minecraft.data;

import com.google.common.base.Charsets;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import java.io.IOException;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nullable;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class HashCache {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Path path;
    private final Path cachePath;
    private int hits;
    private final Map<Path, String> oldCache = Maps.newHashMap();
    private final Map<Path, String> newCache = Maps.newHashMap();
    private final Set<Path> keep = Sets.newHashSet();

    public HashCache(Path path, String cacheFileName) throws IOException {
        this.path = path;
        Path path2 = path.resolve(".cache");
        Files.createDirectories(path2);
        this.cachePath = path2.resolve(cacheFileName);
        this.walkOutputFiles().forEach(pathx -> {
            String var10000 = this.oldCache.put(pathx, "");
        });
        if (Files.isReadable(this.cachePath)) {
            IOUtils.readLines(Files.newInputStream(this.cachePath), Charsets.UTF_8).forEach(string -> {
                int i = string.indexOf(32);
                this.oldCache.put(path.resolve(string.substring(i + 1)), string.substring(0, i));
            });
        }
    }

    /**
     * Writes the cache file containing the hashes of newly created files to the disk, and deletes any stale files.
     */
    public void purgeStaleAndWrite() throws IOException {
        this.removeStale();

        Writer writer;
        try {
            writer = Files.newBufferedWriter(this.cachePath);
        } catch (IOException iOException) {
            LOGGER.warn("Unable write cachefile {}: {}", this.cachePath, iOException.toString());
            return;
        }

        IOUtils.writeLines(
            this.newCache.entrySet().stream().map(entry -> entry.getValue() + ' ' + this.path.relativize(entry.getKey())).collect(Collectors.toList()),
            System.lineSeparator(),
            writer
        );
        writer.close();
        LOGGER.debug("Caching: cache hits: {}, created: {} removed: {}", this.hits, this.newCache.size() - this.hits, this.oldCache.size());
    }

    /**
     * Gets the previous hash of a file, so that it doesn't need to be written to disk. Only meaningful before {@link recordHash} has been called.
     * 
     * @return The hash that was recorded when {@link recordHash} was called on the previous run, or <code>null</code> if the file does not exist, or an empty string if the file exists but was not recorded. Note that the hash is <em>not</em> based on the current bytes on disk.
     */
    @Nullable
    public String getHash(Path filePath) {
        return this.oldCache.get(filePath);
    }

    /**
     * Inform the cache that a file has been written to {@code fileIn} with contents hashing to {@code hash}.
     */
    public void putNew(Path filePath, String hash) {
        this.newCache.put(filePath, hash);
        if (Objects.equals(this.oldCache.remove(filePath), hash)) {
            this.hits++;
        }
    }

    public boolean had(Path filePath) {
        return this.oldCache.containsKey(filePath);
    }

    public void keep(Path filePath) {
        this.keep.add(filePath);
    }

    private void removeStale() throws IOException {
        this.walkOutputFiles().forEach(path -> {
            if (this.had(path) && !this.keep.contains(path)) {
                try {
                    Files.delete(path);
                } catch (IOException iOException) {
                    LOGGER.debug("Unable to delete: {} ({})", path, iOException.toString());
                }
            }
        });
    }

    /**
     * Gets all files in the directory, other than the cache file itself.
     */
    private Stream<Path> walkOutputFiles() throws IOException {
        return Files.walk(this.path).filter(path -> !Objects.equals(this.cachePath, path) && !Files.isDirectory(path));
    }
}

