package net.minecraft.util.profiling.jfr;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.profiling.jfr.parse.JfrStatsParser;
import net.minecraft.util.profiling.jfr.parse.JfrStatsResult;
import org.apache.commons.lang3.StringUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.core.LifeCycle;
import org.apache.logging.log4j.spi.LoggerContext;
import org.apache.logging.log4j.util.Supplier;

public class SummaryReporter {
    private static final Logger LOGGER = LogManager.getLogger();
    private final Runnable onDeregistration;

    protected SummaryReporter(Runnable runnable) {
        this.onDeregistration = runnable;
    }

    public void recordingStopped(@Nullable Path path) {
        if (path != null) {
            this.onDeregistration.run();
            infoWithFallback(() -> {
                return "Dumped flight recorder profiling to " + path;
            });

            JfrStatsResult jfrStatsResult2;
            try {
                jfrStatsResult2 = JfrStatsParser.parse(path);
            } catch (Throwable var5) {
                warnWithFallback(() -> {
                    return "Failed to parse JFR recording";
                }, var5);
                return;
            }

            try {
                Objects.requireNonNull(jfrStatsResult2);
                infoWithFallback(jfrStatsResult2::asJson);
                String var10001 = path.getFileName().toString();
                Path path2 = path.resolveSibling("jfr-report-" + StringUtils.substringBefore(var10001, ".jfr") + ".json");
                Files.writeString(path2, jfrStatsResult2.asJson(), StandardOpenOption.CREATE);
                infoWithFallback(() -> {
                    return "Dumped recording summary to " + path2;
                });
            } catch (Throwable var4) {
                warnWithFallback(() -> {
                    return "Failed to output JFR report";
                }, var4);
            }

        }
    }

    private static void infoWithFallback(Supplier<String> supplier) {
        if (log4jIsActive()) {
            LOGGER.info(supplier);
        } else {
            Bootstrap.realStdoutPrintln((String)supplier.get());
        }

    }

    private static void warnWithFallback(Supplier<String> supplier, Throwable throwable) {
        if (log4jIsActive()) {
            LOGGER.warn(supplier, throwable);
        } else {
            Bootstrap.realStdoutPrintln((String)supplier.get());
            throwable.printStackTrace(Bootstrap.STDOUT);
        }

    }

    private static boolean log4jIsActive() {
        LoggerContext loggerContext = LogManager.getContext();
        if (loggerContext instanceof LifeCycle lifeCycle) {
            return !lifeCycle.isStopped();
        } else {
            return true;
        }
    }
}

