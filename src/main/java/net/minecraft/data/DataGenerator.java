package net.minecraft.data;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.WorldVersion;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.Bootstrap;
import org.slf4j.Logger;

public class DataGenerator {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Collection<Path> inputFolders;
    private final Path outputFolder;
    private final List<DataProvider> allProviders = Lists.newArrayList();
    private final List<DataProvider> providersToRun = Lists.newArrayList();
    private final WorldVersion version;
    private final boolean alwaysGenerate;

    public DataGenerator(Path outputFolder, Collection<Path> inputFolders, WorldVersion version, boolean alwaysGenerate) {
        this.outputFolder = outputFolder;
        this.inputFolders = inputFolders;
        this.version = version;
        this.alwaysGenerate = alwaysGenerate;
    }

    /**
     * Gets a collection of folders to look for data to convert in
     */
    public Collection<Path> getInputFolders() {
        return this.inputFolders;
    }

    /**
     * Gets the location to put generated data into
     */
    public Path getOutputFolder() {
        return this.outputFolder;
    }

    public Path getOutputFolder(DataGenerator.Target target) {
        return this.getOutputFolder().resolve(target.directory);
    }

    /**
     * Runs all the previously registered data providers.
     */
    public void run() throws IOException {
        HashCache hashCache = new HashCache(this.outputFolder, this.allProviders, this.version);
        Stopwatch stopwatch = Stopwatch.createStarted();
        Stopwatch stopwatch2 = Stopwatch.createUnstarted();

        for (DataProvider dataProvider : this.providersToRun) {
            if (!this.alwaysGenerate && !hashCache.shouldRunInThisVersion(dataProvider)) {
                LOGGER.debug("Generator {} already run for version {}", dataProvider.getName(), this.version.getName());
            } else {
                LOGGER.info("Starting provider: {}", dataProvider.getName());
                stopwatch2.start();
                dataProvider.run(hashCache.getUpdater(dataProvider));
                stopwatch2.stop();
                LOGGER.info("{} finished after {} ms", dataProvider.getName(), stopwatch2.elapsed(TimeUnit.MILLISECONDS));
                stopwatch2.reset();
            }
        }

        LOGGER.info("All providers took: {} ms", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        hashCache.purgeStaleAndWrite();
    }

    public void addProvider(boolean run, DataProvider provider) {
        if (run) {
            this.providersToRun.add(provider);
        }

        this.allProviders.add(provider);
    }

    public DataGenerator.PathProvider createPathProvider(DataGenerator.Target target, String kind) {
        return new DataGenerator.PathProvider(this, target, kind);
    }

    static {
        Bootstrap.bootStrap();
    }

    public static class PathProvider {
        private final Path root;
        private final String kind;

        PathProvider(DataGenerator generator, DataGenerator.Target target, String kind) {
            this.root = generator.getOutputFolder(target);
            this.kind = kind;
        }

        public Path file(ResourceLocation location, String extension) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + "." + extension);
        }

        public Path json(ResourceLocation location) {
            return this.root.resolve(location.getNamespace()).resolve(this.kind).resolve(location.getPath() + ".json");
        }
    }

    public enum Target {
        DATA_PACK("data"),
        RESOURCE_PACK("assets"),
        REPORTS("reports");

        final String directory;

        Target(String directory) {
            this.directory = directory;
        }
    }
}

