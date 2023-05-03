package net.minecraft.client.telemetry.events;

import com.google.common.base.Stopwatch;
import com.google.common.base.Ticker;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import java.util.HashMap;
import java.util.Map;
import java.util.OptionalLong;
import java.util.concurrent.TimeUnit;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.telemetry.TelemetryEventSender;
import net.minecraft.client.telemetry.TelemetryEventType;
import net.minecraft.client.telemetry.TelemetryProperty;
import org.slf4j.Logger;

@Environment(EnvType.CLIENT)
public class GameLoadTimesEvent {
    public static final GameLoadTimesEvent INSTANCE = new GameLoadTimesEvent(Ticker.systemTicker());
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Ticker timeSource;
    private final Map<TelemetryProperty<Measurement>, Stopwatch> measurements = new HashMap();
    private OptionalLong bootstrapTime = OptionalLong.empty();

    protected GameLoadTimesEvent(Ticker ticker) {
        this.timeSource = ticker;
    }

    public synchronized void beginStep(TelemetryProperty<Measurement> telemetryProperty) {
        this.beginStep(telemetryProperty, (telemetryPropertyx) -> {
            return Stopwatch.createStarted(this.timeSource);
        });
    }

    public synchronized void beginStep(TelemetryProperty<Measurement> telemetryProperty, Stopwatch stopwatch) {
        this.beginStep(telemetryProperty, (telemetryPropertyx) -> {
            return stopwatch;
        });
    }

    private synchronized void beginStep(TelemetryProperty<Measurement> telemetryProperty, Function<TelemetryProperty<Measurement>, Stopwatch> function) {
        this.measurements.computeIfAbsent(telemetryProperty, function);
    }

    public synchronized void endStep(TelemetryProperty<Measurement> telemetryProperty) {
        Stopwatch stopwatch = (Stopwatch)this.measurements.get(telemetryProperty);
        if (stopwatch == null) {
            LOGGER.warn((String)"Attempted to end step for {} before starting it", (Object)telemetryProperty.id());
        } else {
            if (stopwatch.isRunning()) {
                stopwatch.stop();
            }

        }
    }

    public void send(TelemetryEventSender telemetryEventSender) {
        telemetryEventSender.send(TelemetryEventType.GAME_LOAD_TIMES, (builder) -> {
            synchronized(this) {
                this.measurements.forEach((telemetryProperty, stopwatch) -> {
                    if (!stopwatch.isRunning()) {
                        long l = stopwatch.elapsed(TimeUnit.MILLISECONDS);
                        builder.put(telemetryProperty, new Measurement((int)l));
                    } else {
                        LOGGER.warn((String)"Measurement {} was discarded since it was still ongoing when the event {} was sent.", (Object)telemetryProperty.id(), (Object)TelemetryEventType.GAME_LOAD_TIMES.id());
                    }

                });
                this.bootstrapTime.ifPresent((l) -> {
                    builder.put(TelemetryProperty.LOAD_TIME_BOOTSTRAP_MS, new Measurement((int)l));
                });
                this.measurements.clear();
            }
        });
    }

    public synchronized void setBootstrapTime(long l) {
        this.bootstrapTime = OptionalLong.of(l);
    }

    @Environment(EnvType.CLIENT)
    public static record Measurement(int millis) {
        public static final Codec<Measurement> CODEC;

        public Measurement(int i) {
            this.millis = i;
        }

        public int millis() {
            return this.millis;
        }

        static {
            CODEC = Codec.INT.xmap(Measurement::new, (measurement) -> {
                return measurement.millis;
            });
        }
    }
}

