package net.minecraft.data;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.server.Bootstrap;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DataGenerator {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Collection<Path> inputFolders;
    private final Path outputFolder;
    private final List<DataProvider> providers = Lists.newArrayList();

    public DataGenerator(Path outputFolder, Collection<Path> inputFolders) {
        this.outputFolder = outputFolder;
        this.inputFolders = inputFolders;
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

    /**
     * Runs all the previously registered data providors.
     */
    public void run() throws IOException {
        HashCache hashCache = new HashCache(this.outputFolder, "cache");
        hashCache.keep(this.getOutputFolder().resolve("version.json"));
        Stopwatch stopwatch = Stopwatch.createStarted();
        Stopwatch stopwatch2 = Stopwatch.createUnstarted();

        for (DataProvider dataProvider : this.providers) {
            LOGGER.info("Starting provider: {}", dataProvider.getName());
            stopwatch2.start();
            dataProvider.run(hashCache);
            stopwatch2.stop();
            LOGGER.info("{} finished after {} ms", dataProvider.getName(), stopwatch2.elapsed(TimeUnit.MILLISECONDS));
            stopwatch2.reset();
        }

        LOGGER.info("All providers took: {} ms", stopwatch.elapsed(TimeUnit.MILLISECONDS));
        hashCache.purgeStaleAndWrite();
    }

    /**
     * Adds a data provider to the list of providers to run
     */
    public void addProvider(DataProvider provider) {
        this.providers.add(provider);
    }

    static {
        Bootstrap.bootStrap();
    }
}

