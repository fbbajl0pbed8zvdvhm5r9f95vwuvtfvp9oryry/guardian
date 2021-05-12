package net.minecraft;

import com.google.common.collect.Lists;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.block.state.BlockState;

public class CrashReportCategory {
    private final CrashReport report;
    private final String title;
    private final List<Entry> entries = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportCategory(CrashReport crashReport, String string) {
        this.report = crashReport;
        this.title = string;
    }

    public static String formatLocation(LevelHeightAccessor levelHeightAccessor, double d, double e, double f) {
        return String.format(Locale.ROOT, "%.2f,%.2f,%.2f - %s", d, e, f, formatLocation(levelHeightAccessor, new BlockPos(d, e, f)));
    }

    public static String formatLocation(LevelHeightAccessor levelHeightAccessor, BlockPos blockPos) {
        return formatLocation(levelHeightAccessor, blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    public static String formatLocation(LevelHeightAccessor levelHeightAccessor, int i, int j, int k) {
        StringBuilder stringBuilder = new StringBuilder();

        try {
            stringBuilder.append(String.format("World: (%d,%d,%d)", i, j, k));
        } catch (Throwable var19) {
            stringBuilder.append("(Error finding world loc)");
        }

        stringBuilder.append(", ");

        int x;
        int y;
        int z;
        int ab;
        int bb;
        int cb;
        int db;
        int eb;
        int fb;
        int gb;
        int hb;
        int ib;
        try {
            x = SectionPos.blockToSectionCoord(i);
            y = SectionPos.blockToSectionCoord(j);
            z = SectionPos.blockToSectionCoord(k);
            ab = i & 15;
            bb = j & 15;
            cb = k & 15;
            db = SectionPos.sectionToBlockCoord(x);
            eb = levelHeightAccessor.getMinBuildHeight();
            fb = SectionPos.sectionToBlockCoord(z);
            gb = SectionPos.sectionToBlockCoord(x + 1) - 1;
            hb = levelHeightAccessor.getMaxBuildHeight() - 1;
            ib = SectionPos.sectionToBlockCoord(z + 1) - 1;
            stringBuilder.append(String.format("Section: (at %d,%d,%d in %d,%d,%d; chunk contains blocks %d,%d,%d to %d,%d,%d)", ab, bb, cb, x, y, z, db, eb, fb, gb, hb, ib));
        } catch (Throwable var18) {
            stringBuilder.append("(Error finding chunk loc)");
        }

        stringBuilder.append(", ");

        try {
            x = i >> 9;
            y = k >> 9;
            z = x << 5;
            ab = y << 5;
            bb = (x + 1 << 5) - 1;
            cb = (y + 1 << 5) - 1;
            db = x << 9;
            eb = levelHeightAccessor.getMinBuildHeight();
            fb = y << 9;
            gb = (x + 1 << 9) - 1;
            hb = levelHeightAccessor.getMaxBuildHeight() - 1;
            ib = (y + 1 << 9) - 1;
            stringBuilder.append(String.format("Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,%d,%d to %d,%d,%d)", x, y, z, ab, bb, cb, db, eb, fb, gb, hb, ib));
        } catch (Throwable var17) {
            stringBuilder.append("(Error finding world loc)");
        }

        return stringBuilder.toString();
    }

    public CrashReportCategory setDetail(String string, CrashReportDetail<String> crashReportDetail) {
        try {
            this.setDetail(string, crashReportDetail.call());
        } catch (Throwable var4) {
            this.setDetailError(string, var4);
        }

        return this;
    }

    public CrashReportCategory setDetail(String string, Object object) {
        this.entries.add(new Entry(string, object));
        return this;
    }

    public void setDetailError(String string, Throwable throwable) {
        this.setDetail(string, (Object)throwable);
    }

    public int fillInStackTrace(int i) {
        StackTraceElement[] stackTraceElements = Thread.currentThread().getStackTrace();
        if (stackTraceElements.length <= 0) {
            return 0;
        } else {
            this.stackTrace = new StackTraceElement[stackTraceElements.length - 3 - i];
            System.arraycopy(stackTraceElements, 3 + i, this.stackTrace, 0, this.stackTrace.length);
            return this.stackTrace.length;
        }
    }

    public boolean validateStackTrace(StackTraceElement stackTraceElement, StackTraceElement stackTraceElement2) {
        if (this.stackTrace.length != 0 && stackTraceElement != null) {
            StackTraceElement stackTraceElement3 = this.stackTrace[0];
            if (stackTraceElement3.isNativeMethod() == stackTraceElement.isNativeMethod() && stackTraceElement3.getClassName().equals(stackTraceElement.getClassName()) && stackTraceElement3.getFileName().equals(stackTraceElement.getFileName()) && stackTraceElement3.getMethodName().equals(stackTraceElement.getMethodName())) {
                if (stackTraceElement2 != null != this.stackTrace.length > 1) {
                    return false;
                } else if (stackTraceElement2 != null && !this.stackTrace[1].equals(stackTraceElement2)) {
                    return false;
                } else {
                    this.stackTrace[0] = stackTraceElement;
                    return true;
                }
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void trimStacktrace(int i) {
        StackTraceElement[] stackTraceElements = new StackTraceElement[this.stackTrace.length - i];
        System.arraycopy(this.stackTrace, 0, stackTraceElements, 0, stackTraceElements.length);
        this.stackTrace = stackTraceElements;
    }

    public void getDetails(StringBuilder stringBuilder) {
        stringBuilder.append("-- ").append(this.title).append(" --\n");
        stringBuilder.append("Details:");
        Iterator var2 = this.entries.iterator();

        while(var2.hasNext()) {
            Entry entry = (Entry)var2.next();
            stringBuilder.append("\n\t");
            stringBuilder.append(entry.getKey());
            stringBuilder.append(": ");
            stringBuilder.append(entry.getValue());
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            stringBuilder.append("\nStacktrace:");
            StackTraceElement[] var6 = this.stackTrace;
            int var7 = var6.length;

            for(int var4 = 0; var4 < var7; ++var4) {
                StackTraceElement stackTraceElement = var6[var4];
                stringBuilder.append("\n\tat ");
                stringBuilder.append(stackTraceElement);
            }
        }

    }

    public StackTraceElement[] getStacktrace() {
        return this.stackTrace;
    }

    public static void populateBlockDetails(CrashReportCategory crashReportCategory, LevelHeightAccessor levelHeightAccessor, BlockPos blockPos, @Nullable BlockState blockState) {
        if (blockState != null) {
            Objects.requireNonNull(blockState);
            crashReportCategory.setDetail("Block", blockState::toString);
        }

        crashReportCategory.setDetail("Block location", () -> {
            return formatLocation(levelHeightAccessor, blockPos);
        });
    }

    private static class Entry {
        private final String key;
        private final String value;

        public Entry(String string, @Nullable Object object) {
            this.key = string;
            if (object == null) {
                this.value = "~~NULL~~";
            } else if (object instanceof Throwable) {
                Throwable throwable = (Throwable)object;
                String var10001 = throwable.getClass().getSimpleName();
                this.value = "~~ERROR~~ " + var10001 + ": " + throwable.getMessage();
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

