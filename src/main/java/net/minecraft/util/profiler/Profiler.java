package net.minecraft.util.profiler;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class Profiler {
    private static final Logger LOGGER = LogManager.getLogger();
    private final List path = Lists.newArrayList();
    private final List timeList = Lists.newArrayList();
    public boolean enabled;
    private String fullLocation = "";
    private final Map profilingLocationTimes = Maps.newHashMap();

    public void reset() {
        this.profilingLocationTimes.clear();
        this.fullLocation = "";
        this.path.clear();
    }

    public void push(String var1) {
        if (this.enabled) {
            if (this.fullLocation.length() > 0) {
                this.fullLocation = this.fullLocation + ".";
            }

            this.fullLocation = this.fullLocation + var1;
            this.path.add(this.fullLocation);
            this.timeList.add(System.nanoTime());
        }
    }

    public void pop() {
        if (this.enabled) {
            long var1 = System.nanoTime();
            long var3 = (Long)this.timeList.remove(this.timeList.size() - 1);
            this.path.remove(this.path.size() - 1);
            long var5 = var1 - var3;
            if (this.profilingLocationTimes.containsKey(this.fullLocation)) {
                this.profilingLocationTimes.put(this.fullLocation, (Long)this.profilingLocationTimes.get(this.fullLocation) + var5);
            } else {
                this.profilingLocationTimes.put(this.fullLocation, var5);
            }

            if (var5 > 100000000L) {
                LOGGER.warn("Something's taking too long! '" + this.fullLocation + "' took aprox " + var5 / 1000000.0 + " ms");
            }

            this.fullLocation = !this.path.isEmpty() ? (String)this.path.get(this.path.size() - 1) : "";
        }
    }

    public List getData(String var1) {
        if (!this.enabled) {
            return null;
        }

        String var2 = var1;
        long var3 = this.profilingLocationTimes.containsKey("root") ? (Long)this.profilingLocationTimes.get("root") : 0L;
        long var5 = this.profilingLocationTimes.containsKey(var1) ? (Long)this.profilingLocationTimes.get(var1) : -1L;
        ArrayList var7 = Lists.newArrayList();
        if (var1.length() > 0) {
            var1 = var1 + ".";
        }

        long var8 = 0L;

        for (String var11 : this.profilingLocationTimes.keySet()) {
            if (var11.length() > var1.length() && var11.startsWith(var1) && var11.indexOf(".", var1.length() + 1) < 0) {
                var8 += this.profilingLocationTimes.get(var11);
            }
        }

        float var20 = (float)var8;
        if (var8 < var5) {
            var8 = var5;
        }

        if (var3 < var8) {
            var3 = var8;
        }

        for (String var12 : this.profilingLocationTimes.keySet()) {
            if (var12.length() > var1.length() && var12.startsWith(var1) && var12.indexOf(".", var1.length() + 1) < 0) {
                long var13 = (Long)this.profilingLocationTimes.get(var12);
                double var15 = var13 * 100.0 / var8;
                double var17 = var13 * 100.0 / var3;
                String var19 = var12.substring(var1.length());
                var7.add(new class_840(var19, var15, var17));
            }
        }

        for (String var23 : this.profilingLocationTimes.keySet()) {
            this.profilingLocationTimes.put(var23, (Long)this.profilingLocationTimes.get(var23) * 999L / 1000L);
        }

        if ((float)var8 > var20) {
            var7.add(new class_840("unspecified", ((float)var8 - var20) * 100.0 / var8, ((float)var8 - var20) * 100.0 / var3));
        }

        Collections.sort(var7);
        var7.add(0, new class_840(var2, 100.0, var8 * 100.0 / var3));
        return var7;
    }

    public void swap(String var1) {
        this.pop();
        this.push(var1);
    }

    public String getCurrentLocation() {
        return this.path.size() == 0 ? "[UNKNOWN]" : (String)this.path.get(this.path.size() - 1);
    }
}

