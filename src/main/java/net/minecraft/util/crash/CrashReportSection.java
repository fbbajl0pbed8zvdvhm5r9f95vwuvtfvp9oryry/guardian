package net.minecraft.util.crash;

import com.google.common.collect.Lists;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class CrashReportSection {
    private final CrashReport report;
    private final String title;
    private final List<CrashReportSection.Element> elements = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportSection(CrashReport crashReport, String string) {
        this.report = crashReport;
        this.title = string;
    }

    @Environment(EnvType.CLIENT)
    public static String createPositionString(double x, double y, double z) {
        return String.format("%.2f,%.2f,%.2f - %s", x, y, z, createPositionString(new BlockPos(x, y, z)));
    }

    public static String createPositionString(BlockPos pos) {
        return createPositionString(pos.getX(), pos.getY(), pos.getZ());
    }

    public static String createPositionString(int x, int y, int z) {
        StringBuilder stringBuilder = new StringBuilder();

        try {
            stringBuilder.append(String.format("World: (%d,%d,%d)", x, y, z));
        } catch (Throwable throwable) {
            stringBuilder.append("(Error finding world loc)");
        }

        stringBuilder.append(", ");

        try {
            int i = x >> 4;
            int j = z >> 4;
            int k = x & 15;
            int l = y >> 4;
            int m = z & 15;
            int n = i << 4;
            int o = j << 4;
            int p = (i + 1 << 4) - 1;
            int q = (j + 1 << 4) - 1;
            stringBuilder.append(String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", k, l, m, i, j, n, o, p, q));
        } catch (Throwable throwable2) {
            stringBuilder.append("(Error finding chunk loc)");
        }

        stringBuilder.append(", ");

        try {
            int r = x >> 9;
            int s = z >> 9;
            int t = r << 5;
            int u = s << 5;
            int v = (r + 1 << 5) - 1;
            int w = (s + 1 << 5) - 1;
            int ab = r << 9;
            int bb = s << 9;
            int cb = (r + 1 << 9) - 1;
            int db = (s + 1 << 9) - 1;
            stringBuilder.append(
                String.format("Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)", r, s, t, u, v, w, ab, bb, cb, db)
            );
        } catch (Throwable throwable3) {
            stringBuilder.append("(Error finding world loc)");
        }

        return stringBuilder.toString();
    }

    public void add(String name, CrashCallable<String> crashCallable) {
        try {
            this.add(name, crashCallable.call());
        } catch (Throwable throwable) {
            this.add(name, throwable);
        }
    }

    public void add(String name, Object detail) {
        this.elements.add(new CrashReportSection.Element(name, detail));
    }

    public void add(String name, Throwable throwable) {
        this.add(name, (Object)throwable);
    }

    public int initStackTrace(int ignoredCallCount) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        if (stackTraceElements.length <= 0) {
            return 0;
        }

        this.stackTrace = new StackTraceElement[stackTraceElements.length - 3 - ignoredCallCount];
        System.arraycopy(stackTraceElements, 3 + ignoredCallCount, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    public boolean method_4426(StackTraceElement stackTraceElement, StackTraceElement stackTraceElement2) {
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

    public void trimStackTraceEnd(int callCount) {
        StackTraceElement[] stackTraceElements = new StackTraceElement[this.stackTrace.length - callCount];
        System.arraycopy(this.stackTrace, 0, stackTraceElements, 0, stackTraceElements.length);
        this.stackTrace = stackTraceElements;
    }

    public void addStackTrace(StringBuilder stringBuilder) {
        stringBuilder.append("-- ").append(this.title).append(" --\n");
        stringBuilder.append("Details:");

        for (CrashReportSection.Element element : this.elements) {
            stringBuilder.append("\n\t");
            stringBuilder.append(element.getName());
            stringBuilder.append(": ");
            stringBuilder.append(element.getDetail());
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

    public static void addBlockData(CrashReportSection section, final BlockPos pos, final Block block, final int i) {
        final int j = Block.getIdByBlock(block);
        section.add("Block type", new CrashCallable<String>() {
            public String call() throws Exception {
                try {
                    return String.format("ID #%d (%s // %s)", j, block.getTranslationKey(), block.getClass().getCanonicalName());
                } catch (Throwable throwable) {
                    return "ID #" + j;
                }
            }
        });
        section.add("Block data value", new CrashCallable<String>() {
            public String call() throws Exception {
                if (i < 0) {
                    return "Unknown? (Got " + i + ")";
                }

                String string = String.format("%4s", Integer.toBinaryString(i)).replace(" ", "0");
                return String.format("%1$d / 0x%1$X / 0b%2$s", i, string);
            }
        });
        section.add("Block location", new CrashCallable<String>() {
            public String call() throws Exception {
                return CrashReportSection.createPositionString(pos);
            }
        });
    }

    public static void addBlockInfo(CrashReportSection element, final BlockPos pos, final BlockState state) {
        element.add("Block", new CrashCallable<String>() {
            public String call() throws Exception {
                return state.toString();
            }
        });
        element.add("Block location", new CrashCallable<String>() {
            public String call() throws Exception {
                return CrashReportSection.createPositionString(pos);
            }
        });
    }

    static class Element {
        private final String name;
        private final String detail;

        public Element(String string, Object object) {
            this.name = string;
            if (object == null) {
                this.detail = "~~NULL~~";
            } else if (object instanceof Throwable) {
                Throwable throwable = (Throwable)object;
                this.detail = "~~ERROR~~ " + throwable.getClass().getSimpleName() + ": " + throwable.getMessage();
            } else {
                this.detail = object.toString();
            }
        }

        public String getName() {
            return this.name;
        }

        public String getDetail() {
            return this.detail;
        }
    }
}

