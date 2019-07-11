package net.minecraft.util.profiler;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongList;
import it.unimi.dsi.fastutil.objects.Object2LongMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.time.Duration;
import java.util.List;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.unmapped.C_39154336;
import net.minecraft.unmapped.C_63290426;
import net.minecraft.unmapped.C_91661102;
import net.minecraft.util.Utils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler implements C_91661102 {
    private static final long TIME_THRESHOLD = Duration.ofMillis(100L).toNanos();
    private static final Logger LOGGER = LogManager.getLogger();
    private final List<String> locations = Lists.newArrayList();
    private final LongList times = new LongArrayList();
    private final Object2LongMap<String> timesByLocation = new Object2LongOpenHashMap<>();
    private final Object2LongMap<String> f_94718793 = new Object2LongOpenHashMap<>();
    private final IntSupplier lastResetTicksSupplier;
    private final long lastResetTimeNanos;
    private final int lastResetTicks;
    private String currentLocation = "";
    private boolean isProfiling;

    public Profiler(long l, IntSupplier intSupplier) {
        this.lastResetTimeNanos = l;
        this.lastResetTicks = intSupplier.getAsInt();
        this.lastResetTicksSupplier = intSupplier;
    }

    @Override
    public void start() {
        if (this.isProfiling) {
            LOGGER.error("Profiler tick already started - missing endTick()?");
        } else {
            this.isProfiling = true;
            this.currentLocation = "";
            this.locations.clear();
            this.push("root");
        }
    }

    @Override
    public void stop() {
        if (!this.isProfiling) {
            LOGGER.error("Profiler tick already ended - missing startTick()?");
        } else {
            this.pop();
            this.isProfiling = false;
            if (!this.currentLocation.isEmpty()) {
                LOGGER.error(
                    "Profiler tick ended before path was fully popped (remainder: '{}'). Mismatched push/pop?",
                    new org.apache.logging.log4j.util.Supplier[]{() -> C_63290426.m_96267000(this.currentLocation)}
                );
            }
        }
    }

    @Override
    public void push(String string) {
        if (!this.isProfiling) {
            LOGGER.error("Cannot push '{}' to profiler if profiler tick hasn't started - missing startTick()?", string);
        } else {
            if (!this.currentLocation.isEmpty()) {
                this.currentLocation = this.currentLocation + '\u001e';
            }

            this.currentLocation = this.currentLocation + string;
            this.locations.add(this.currentLocation);
            this.times.add(Utils.getTimeNanos());
        }
    }

    @Override
    public void push(Supplier<String> supplier) {
        this.push(supplier.get());
    }

    @Override
    public void pop() {
        if (!this.isProfiling) {
            LOGGER.error("Cannot pop from profiler if profiler tick hasn't started - missing startTick()?");
        } else if (this.times.isEmpty()) {
            LOGGER.error("Tried to pop one too many times! Mismatched push() and pop()?");
        } else {
            long l = Utils.getTimeNanos();
            long m = this.times.removeLong(this.times.size() - 1);
            this.locations.remove(this.locations.size() - 1);
            long n = l - m;
            this.timesByLocation.put(this.currentLocation, this.timesByLocation.getLong(this.currentLocation) + n);
            this.f_94718793.put(this.currentLocation, this.f_94718793.getLong(this.currentLocation) + 1L);
            if (n > TIME_THRESHOLD) {
                LOGGER.warn("Something's taking too long! '{}' took aprox {} ms", () -> C_63290426.m_96267000(this.currentLocation), () -> n / 1000000.0);
            }

            this.currentLocation = this.locations.isEmpty() ? "" : this.locations.get(this.locations.size() - 1);
        }
    }

    @Override
    public void swap(String string) {
        this.pop();
        this.push(string);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void swap(Supplier<String> supplier) {
        this.pop();
        this.push(supplier);
    }

    @Override
    public C_63290426 m_58755692() {
        return new C_39154336(
            this.timesByLocation, this.f_94718793, this.lastResetTimeNanos, this.lastResetTicks, Utils.getTimeNanos(), this.lastResetTicksSupplier.getAsInt()
        );
    }
}

