package net.minecraft.data;

import com.google.common.base.Stopwatch;
import com.google.common.collect.Lists;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.nio.file.Path;
import java.util.Iterator;
import java.util.List;
import java.util.concurrent.TimeUnit;
import net.minecraft.WorldVersion;
import net.minecraft.server.Bootstrap;
import org.slf4j.Logger;

public class DataGenerator {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path rootOutputFolder;
    private final PackOutput vanillaPackOutput;
    private final List<DataProvider> allProviders = Lists.newArrayList();
    private final List<DataProvider> providersToRun = Lists.newArrayList();
    private final WorldVersion version;
    private final boolean alwaysGenerate;

    public DataGenerator(Path path, WorldVersion worldVersion, boolean bl) {
        this.rootOutputFolder = path;
        this.vanillaPackOutput = new PackOutput(this.rootOutputFolder);
        this.version = worldVersion;
        this.alwaysGenerate = bl;
    }

    public void run() throws IOException {
        HashCache hashCache = new HashCache(this.rootOutputFolder, this.allProviders, this.version);
        Stopwatch stopwatch = Stopwatch.createStarted();
        Stopwatch stopwatch2 = Stopwatch.createUnstarted();
        Iterator var4 = this.providersToRun.iterator();

        while(true) {
            while(var4.hasNext()) {
                DataProvider dataProvider = (DataProvider)var4.next();
                if (!this.alwaysGenerate && !hashCache.shouldRunInThisVersion(dataProvider)) {
                    LOGGER.debug((String)"Generator {} already run for version {}", (Object)dataProvider.getName(), (Object)this.version.getName());
                } else {
                    LOGGER.info((String)"Starting provider: {}", (Object)dataProvider.getName());
                    stopwatch2.start();
                    dataProvider.run(hashCache.getUpdater(dataProvider));
                    stopwatch2.stop();
                    LOGGER.info((String)"{} finished after {} ms", (Object)dataProvider.getName(), (Object)stopwatch2.elapsed(TimeUnit.MILLISECONDS));
                    stopwatch2.reset();
                }
            }

            LOGGER.info((String)"All providers took: {} ms", (Object)stopwatch.elapsed(TimeUnit.MILLISECONDS));
            hashCache.purgeStaleAndWrite();
            return;
        }
    }

    public void addProvider(boolean bl, DataProvider dataProvider) {
        if (bl) {
            this.providersToRun.add(dataProvider);
        }

        this.allProviders.add(dataProvider);
    }

    public PackOutput getVanillaPackOutput() {
        return this.vanillaPackOutput;
    }

    public PackOutput createBuiltinDatapackOutput(String string) {
        Path path = this.vanillaPackOutput.getOutputFolder(PackOutput.Target.DATA_PACK).resolve("minecraft").resolve("datapacks").resolve(string);
        return new PackOutput(path);
    }

    static {
        Bootstrap.bootStrap();
    }
}

