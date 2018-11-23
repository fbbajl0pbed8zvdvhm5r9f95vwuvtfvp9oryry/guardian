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
    private final Set<Path> f_38226364 = Sets.newHashSet();

    public HashCache(Path path, String string) throws IOException {
        this.path = path;
        Path path2 = path.resolve(".cache");
        Files.createDirectories(path2);
        this.cachePath = path2.resolve(string);
        this.output().forEach(pathx -> {
            String var10000 = this.oldCache.put(pathx, "");
        });
        if (Files.isReadable(this.cachePath)) {
            IOUtils.readLines(Files.newInputStream(this.cachePath), Charsets.UTF_8).forEach(stringx -> {
                int i = stringx.indexOf(32);
                this.oldCache.put(path.resolve(stringx.substring(i + 1)), stringx.substring(0, i));
            });
        }
    }

    public void write() throws IOException {
        this.clean();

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

    @Nullable
    public String get(Path path) {
        return this.oldCache.get(path);
    }

    public void put(Path path, String string) {
        this.newCache.put(path, string);
        if (Objects.equals(this.oldCache.remove(path), string)) {
            this.hits++;
        }
    }

    public boolean containsKey(Path path) {
        return this.oldCache.containsKey(path);
    }

    public void m_82104174(Path path) {
        this.f_38226364.add(path);
    }

    private void clean() throws IOException {
        this.output().forEach(path -> {
            if (this.containsKey(path) && !this.f_38226364.contains(path)) {
                try {
                    Files.delete(path);
                } catch (IOException iOException) {
                    LOGGER.debug("Unable to delete: {} ({})", path, iOException.toString());
                }
            }
        });
    }

    private Stream<Path> output() throws IOException {
        return Files.walk(this.path).filter(path -> !Objects.equals(this.cachePath, path) && !Files.isDirectory(path));
    }
}

