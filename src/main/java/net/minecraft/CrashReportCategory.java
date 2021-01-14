package net.minecraft;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class CrashReportCategory {
    private final CrashReport report;
    private final String title;
    private final List<CrashReportCategory.Entry> entries = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportCategory(CrashReport crashReport, String string) {
        this.report = crashReport;
        this.title = string;
    }

    @Environment(EnvType.CLIENT)
    public static String formatLocation(double d, double e, double f) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f - %s", d, e, f, formatLocation(new BlockPos(d, e, f)));
    }

    public static String formatLocation(BlockPos blockPos) {
        return formatLocation(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static String formatLocation(int i, int j, int k) {
        StringBuilder stringBuilder = new StringBuilder();

        try {
            stringBuilder.append(String.format("World: (%d,%d,%d)", i, j, k));
        } catch (Throwable throwable) {
            stringBuilder.append("(Error finding world loc)");
        }

        stringBuilder.append(", ");

        try {
            int l = i >> 4;
            int m = k >> 4;
            int n = i & 15;
            int o = j >> 4;
            int p = k & 15;
            int q = l << 4;
            int r = m << 4;
            int s = (l + 1 << 4) - 1;
            int t = (m + 1 << 4) - 1;
            stringBuilder.append(String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", n, o, p, l, m, q, r, s, t));
        } catch (Throwable throwable2) {
            stringBuilder.append("(Error finding chunk loc)");
        }

        stringBuilder.append(", ");

        try {
            int u = i >> 9;
            int v = k >> 9;
            int w = u << 5;
            int x = v << 5;
            int y = (u + 1 << 5) - 1;
            int z = (v + 1 << 5) - 1;
            int ab = u << 9;
            int bb = v << 9;
            int cb = (u + 1 << 9) - 1;
            int db = (v + 1 << 9) - 1;
            stringBuilder.append(
                String.format("Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)", u, v, w, x, y, z, ab, bb, cb, db)
            );
        } catch (Throwable throwable3) {
            stringBuilder.append("(Error finding world loc)");
        }

        return stringBuilder.toString();
    }

    /**
     * Adds an additional section to this crash report category, resolved by calling the given callable.
     * 
     * If the given callable throws an exception, a detail containing that exception will be created instead.
     */
    public CrashReportCategory setDetail(String name, CrashReportDetail<String> detail) {
        try {
            this.setDetail(name, detail.call());
        } catch (Throwable throwable) {
            this.setDetailError(name, throwable);
        }

        return this;
    }

    /**
     * Adds a Crashreport section with the given name with the given value (convered .toString())
     */
    public CrashReportCategory setDetail(String sectionName, Object value) {
        this.entries.add(new CrashReportCategory.Entry(sectionName, value));
        return this;
    }

    /**
     * Adds a Crashreport section with the given name with the given Throwable
     */
    public void setDetailError(String sectionName, Throwable throwable) {
        this.setDetail(sectionName, throwable);
    }

    /**
     * Resets our stack trace according to the current trace, pruning the deepest 3 entries.  The parameter indicates how many additional deepest entries to prune.  Returns the number of entries in the resulting pruned stack trace.
     */
    public int fillInStackTrace(int size) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        if (stackTraceElements.length <= 0) {
            return 0;
        }

        this.stackTrace = new StackTraceElement[stackTraceElements.length - 3 - size];
        System.arraycopy(stackTraceElements, 3 + size, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    /**
     * Do the deepest two elements of our saved stack trace match the given elements, in order from the deepest?
     */
    public boolean validateStackTrace(StackTraceElement s1, StackTraceElement s2) {
        if (this.stackTrace.length != 0 && s1 != null) {
            StackTraceElement stackTraceElement = this.stackTrace[0];
            if (stackTraceElement.isNativeMethod() == s1.isNativeMethod()
                && stackTraceElement.getClassName().equals(s1.getClassName())
                && stackTraceElement.getFileName().equals(s1.getFileName())
                && stackTraceElement.getMethodName().equals(s1.getMethodName())) {
                if (s2 != null != this.stackTrace.length > 1) {
                    return false;
                }

                if (s2 != null && !this.stackTrace[1].equals(s2)) {
                    return false;
                }

                this.stackTrace[0] = s1;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    /**
     * Removes the given number entries from the bottom of the stack trace.
     */
    public void trimStacktrace(int amount) {
        StackTraceElement[] stackTraceElements = new StackTraceElement[this.stackTrace.length - amount];
        System.arraycopy(this.stackTrace, 0, stackTraceElements, 0, stackTraceElements.length);
        this.stackTrace = stackTraceElements;
    }

    public void getDetails(StringBuilder builder) {
        builder.append("-- ").append(this.title).append(" --\n");
        builder.append("Details:");

        for (CrashReportCategory.Entry entry : this.entries) {
            builder.append("\n\t");
            builder.append(entry.getKey());
            builder.append(": ");
            builder.append(entry.getValue());
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            builder.append("\nStacktrace:");

            for (StackTraceElement stackTraceElement : this.stackTrace) {
                builder.append("\n\tat ");
                builder.append(stackTraceElement);
            }
        }
    }

    public StackTraceElement[] getStacktrace() {
        return this.stackTrace;
    }

    public static void populateBlockDetails(CrashReportCategory crashReportCategory, BlockPos blockPos, @Nullable BlockState blockState) {
        if (blockState != null) {
            crashReportCategory.setDetail("Block", blockState::toString);
        }

        crashReportCategory.setDetail("Block location", () -> formatLocation(blockPos));
    }

    static class Entry {
        private final String key;
        private final String value;

        public Entry(String key, @Nullable Object value) {
            this.key = key;
            if (value == null) {
                this.value = "~~NULL~~";
            } else if (value instanceof Throwable) {
                Throwable throwable = (Throwable)value;
                this.value = "~~ERROR~~ " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            } else {
                this.value = value.toString();
            }
        }

        public String getKey() {
            return this.key;
        }

        public String getValue() {
            return this.value;
        }
    }
}

