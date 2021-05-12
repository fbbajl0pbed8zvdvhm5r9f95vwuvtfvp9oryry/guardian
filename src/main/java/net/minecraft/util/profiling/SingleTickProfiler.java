package net.minecraft.util.profiling;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.function.LongSupplier;
import javax.annotation.Nullable;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class SingleTickProfiler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final LongSupplier realTime;
    private final long saveThreshold;
    private int tick;
    private final File location;
    private ProfileCollector profiler;

    public SingleTickProfiler(LongSupplier longSupplier, String string, long l) {
        this.profiler = InactiveProfiler.INSTANCE;
        this.realTime = longSupplier;
        this.location = new File("debug", string);
        this.saveThreshold = l;
    }

    public ProfilerFiller startTick() {
        this.profiler = new ActiveProfiler(this.realTime, () -> {
            return this.tick;
        }, false);
        ++this.tick;
        return this.profiler;
    }

    public void endTick() {
        if (this.profiler != InactiveProfiler.INSTANCE) {
            ProfileResults profileResults = this.profiler.getResults();
            this.profiler = InactiveProfiler.INSTANCE;
            if (profileResults.getNanoDuration() >= this.saveThreshold) {
                File var10002 = this.location;
                SimpleDateFormat var10003 = new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss");
                Date var10004 = new Date();
                File file = new File(var10002, "tick-results-" + var10003.format(var10004) + ".txt");
                profileResults.saveResults(file.toPath());
                LOGGER.info((String)"Recorded long tick -- wrote info to: {}", (Object)file.getAbsolutePath());
            }

        }
    }

    @Nullable
    public static SingleTickProfiler createTickProfiler(String string) {
        return null;
    }

    public static ProfilerFiller decorateFiller(ProfilerFiller profilerFiller, @Nullable SingleTickProfiler singleTickProfiler) {
        return singleTickProfiler != null ? ProfilerFiller.tee(singleTickProfiler.startTick(), profilerFiller) : profilerFiller;
    }
}

