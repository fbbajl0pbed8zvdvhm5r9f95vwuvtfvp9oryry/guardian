package net.minecraft.util.crash;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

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
    public static String formatPosition(double d, double e, double f) {
        return String.format("%.2f,%.2f,%.2f - %s", d, e, f, formatPosition(new BlockPos(d, e, f)));
    }

    public static String formatPosition(BlockPos blockPos) {
        return formatPosition(blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static String formatPosition(int i, int j, int k) {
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

    public void add(String string, CrashReportDetail<String> crashReportDetail) {
        try {
            this.add(string, crashReportDetail.call());
        } catch (Throwable throwable) {
            this.add(string, throwable);
        }
    }

    public void add(String string, Object object) {
        this.entries.add(new CrashReportCategory.Entry(string, object));
    }

    public void add(String string, Throwable throwable) {
        this.add(string, (Object)throwable);
    }

    public int getStackTrace(int i) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        if (stackTraceElements.length <= 0) {
            return 0;
        }

        this.stackTrace = new StackTraceElement[stackTraceElements.length - 3 - i];
        System.arraycopy(stackTraceElements, 3 + i, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    public boolean validateStackTrace(StackTraceElement stackTraceElement, StackTraceElement stackTraceElement2) {
        if (this.stackTrace.length != 0 && stackTraceElement != null) {
            StackTraceElement stackTraceElement3 = this.stackTrace[0];
            if (stackTraceElement3.isNativeMethod() == stackTraceElement.isNativeMethod()
                && stackTraceElement3.getClassName().equals(stackTraceElement.getClassName())
                && stackTraceElement3.getFileName().equals(stackTraceElement.getFileName())
                && stackTraceElement3.getMethodName().equals(stackTraceElement.getMethodName())) {
                if (stackTraceElement2 != null != this.stackTrace.length > 1) {
                    return false;
                }

                if (stackTraceElement2 != null && !this.stackTrace[1].equals(stackTraceElement2)) {
                    return false;
                }

                this.stackTrace[0] = stackTraceElement;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void trimStackTrace(int i) {
        StackTraceElement[] stackTraceElements = new StackTraceElement[this.stackTrace.length - i];
        System.arraycopy(this.stackTrace, 0, stackTraceElements, 0, stackTraceElements.length);
        this.stackTrace = stackTraceElements;
    }

    public void addDetails(StringBuilder stringBuilder) {
        stringBuilder.append("-- ").append(this.title).append(" --\n");
        stringBuilder.append("Details:");

        for (CrashReportCategory.Entry entry : this.entries) {
            stringBuilder.append("\n\t");
            stringBuilder.append(entry.getKey());
            stringBuilder.append(": ");
            stringBuilder.append(entry.getValue());
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            stringBuilder.append("\nStacktrace:");

            for (StackTraceElement stackTraceElement : this.stackTrace) {
                stringBuilder.append("\n\tat ");
                stringBuilder.append(stackTraceElement.toString());
            }
        }
    }

    public StackTraceElement[] getStackTrace() {
        return this.stackTrace;
    }

    public static void addBlockDetails(CrashReportCategory crashReportCategory, final BlockPos blockPos, final Block block, final int i) {
        final int j = Block.getId(block);
        crashReportCategory.add("Block type", new CrashReportDetail<String>() {
            public String call() throws Exception {
                try {
                    return String.format("ID #%d (%s // %s)", j, block.getTranslationKey(), block.getClass().getCanonicalName());
                } catch (Throwable throwable) {
                    return "ID #" + j;
                }
            }
        });
        crashReportCategory.add("Block data value", new CrashReportDetail<String>() {
            public String call() throws Exception {
                if (i < 0) {
                    return "Unknown? (Got " + i + ")";
                }

                String string = String.format("%4s", Integer.toBinaryString(i)).replace(" ", "0");
                return String.format("%1$d / 0x%1$X / 0b%2$s", i, string);
            }
        });
        crashReportCategory.add("Block location", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return CrashReportCategory.formatPosition(blockPos);
            }
        });
    }

    public static void addBlockDetails(CrashReportCategory crashReportCategory, final BlockPos blockPos, final BlockState blockState) {
        crashReportCategory.add("Block", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return blockState.toString();
            }
        });
        crashReportCategory.add("Block location", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return CrashReportCategory.formatPosition(blockPos);
            }
        });
    }

    static class Entry {
        private final String key;
        private final String value;

        public Entry(String string, Object object) {
            this.key = string;
            if (object == null) {
                this.value = "~~NULL~~";
            } else if (object instanceof Throwable) {
                Throwable throwable = (Throwable)object;
                this.value = "~~ERROR~~ " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            } else {
                this.value = object.toString();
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

