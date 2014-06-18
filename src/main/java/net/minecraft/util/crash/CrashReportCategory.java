package net.minecraft.util.crash;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.util.math.BlockPos;

public class CrashReportCategory {
    private final CrashReport report;
    private final String title;
    private final List entries = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportCategory(CrashReport var1, String var2) {
        this.report = var1;
        this.title = var2;
    }

    public static String formatPosition(double var0, double var2, double var4) {
        return String.format("%.2f,%.2f,%.2f - %s", var0, var2, var4, formatPosition(new BlockPos(var0, var2, var4)));
    }

    public static String formatPosition(BlockPos var0) {
        int var1 = var0.getX();
        int var2 = var0.getY();
        int var3 = var0.getZ();
        StringBuilder var4 = new StringBuilder();

        try {
            var4.append(String.format("World: (%d,%d,%d)", var1, var2, var3));
        } catch (Throwable var17) {
            var4.append("(Error finding world loc)");
        }

        var4.append(", ");

        try {
            int var5 = var1 >> 4;
            int var6 = var3 >> 4;
            int var7 = var1 & 15;
            int var8 = var2 >> 4;
            int var9 = var3 & 15;
            int var10 = var5 << 4;
            int var11 = var6 << 4;
            int var12 = (var5 + 1 << 4) - 1;
            int var13 = (var6 + 1 << 4) - 1;
            var4.append(
                String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", var7, var8, var9, var5, var6, var10, var11, var12, var13)
            );
        } catch (Throwable var16) {
            var4.append("(Error finding chunk loc)");
        }

        var4.append(", ");

        try {
            int var18 = var1 >> 9;
            int var19 = var3 >> 9;
            int var20 = var18 << 5;
            int var21 = var19 << 5;
            int var22 = (var18 + 1 << 5) - 1;
            int var23 = (var19 + 1 << 5) - 1;
            int var24 = var18 << 9;
            int var25 = var19 << 9;
            int var26 = (var18 + 1 << 9) - 1;
            int var14 = (var19 + 1 << 9) - 1;
            var4.append(
                String.format(
                    "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)",
                    var18,
                    var19,
                    var20,
                    var21,
                    var22,
                    var23,
                    var24,
                    var25,
                    var26,
                    var14
                )
            );
        } catch (Throwable var15) {
            var4.append("(Error finding world loc)");
        }

        return var4.toString();
    }

    public void add(String var1, Callable var2) {
        try {
            this.add(var1, var2.call());
        } catch (Throwable var4) {
            this.add(var1, var4);
        }
    }

    public void add(String var1, Object var2) {
        this.entries.add(new CrashReportCategory__Entry(var1, var2));
    }

    public void add(String var1, Throwable var2) {
        this.add(var1, (Object)var2);
    }

    public int getStackTrace(int var1) {
        StackTraceElement[] var2 = Thread.currentThread().getStackTrace();
        if (var2.length <= 0) {
            return 0;
        }

        this.stackTrace = new StackTraceElement[var2.length - 3 - var1];
        System.arraycopy(var2, 3 + var1, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    public boolean validateStackTrace(StackTraceElement var1, StackTraceElement var2) {
        if (this.stackTrace.length != 0 && var1 != null) {
            StackTraceElement var3 = this.stackTrace[0];
            if (var3.isNativeMethod() == var1.isNativeMethod()
                && var3.getClassName().equals(var1.getClassName())
                && var3.getFileName().equals(var1.getFileName())
                && var3.getMethodName().equals(var1.getMethodName())) {
                if (var2 != null != this.stackTrace.length > 1) {
                    return false;
                }

                if (var2 != null && !this.stackTrace[1].equals(var2)) {
                    return false;
                }

                this.stackTrace[0] = var1;
                return true;
            } else {
                return false;
            }
        } else {
            return false;
        }
    }

    public void trimStackTrace(int var1) {
        StackTraceElement[] var2 = new StackTraceElement[this.stackTrace.length - var1];
        System.arraycopy(this.stackTrace, 0, var2, 0, var2.length);
        this.stackTrace = var2;
    }

    public void addDetails(StringBuilder var1) {
        var1.append("-- ").append(this.title).append(" --\n");
        var1.append("Details:");

        for (CrashReportCategory__Entry var3 : this.entries) {
            var1.append("\n\t");
            var1.append(var3.getKey());
            var1.append(": ");
            var1.append(var3.getValue());
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            var1.append("\nStacktrace:");

            for (StackTraceElement var5 : this.stackTrace) {
                var1.append("\n\tat ");
                var1.append(var5.toString());
            }
        }
    }

    public StackTraceElement[] getStackTrace() {
        return this.stackTrace;
    }

    public static void addBlockDetails(CrashReportCategory var0, BlockPos var1, Block var2, int var3) {
        int var4 = Block.getId(var2);
        var0.add("Block type", new CrashReportCategory__08854236(var4, var2));
        var0.add("Block data value", new CrashReportCategory__45879514(var3));
        var0.add("Block location", new CrashReportCategory__76938331(var1));
    }

    @Environment(EnvType.CLIENT)
    public static void addBlockDetails(CrashReportCategory var0, BlockPos var1, Block var2) {
        int var3 = Block.getId(var2);
        var0.add("Block type", new CrashReportCategory__88543491(var3, var2));
        var0.add("Block data value", "Unknown");
        var0.add("Block location", new CrashReportCategory__36313858(var1));
    }

    public static void addBlockDetails(CrashReportCategory var0, BlockPos var1, BlockState var2) {
        var0.add("Block", new CrashReportCategory__56514075(var2));
        var0.add("Block location", new CrashReportCategory__44642056(var1));
    }
}

