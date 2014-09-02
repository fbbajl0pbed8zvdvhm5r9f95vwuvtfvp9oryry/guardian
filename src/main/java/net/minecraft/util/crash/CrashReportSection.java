package net.minecraft.util.crash;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.concurrent.Callable;
import net.minecraft.class_4899;
import net.minecraft.class_4903;
import net.minecraft.class_4904;
import net.minecraft.class_4924;
import net.minecraft.class_4936;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.util.math.BlockPos;

public class CrashReportSection {
    private final CrashReport report;
    private final String title;
    private final List elements = Lists.newArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportSection(CrashReport var1, String var2) {
        this.report = var1;
        this.title = var2;
    }

    public static String createPositionString(double var0, double var2, double var4) {
        return String.format("%.2f,%.2f,%.2f - %s", var0, var2, var4, addBlockData(new BlockPos(var0, var2, var4)));
    }

    public static String addBlockData(BlockPos var0) {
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
        this.elements.add(new class_1403(var1, var2));
    }

    public void add(String var1, Throwable var2) {
        this.add(var1, (Object)var2);
    }

    public int initStackTrace(int var1) {
        StackTraceElement[] var2 = Thread.currentThread().getStackTrace();
        if (var2.length <= 0) {
            return 0;
        }

        this.stackTrace = new StackTraceElement[var2.length - 3 - var1];
        System.arraycopy(var2, 3 + var1, this.stackTrace, 0, this.stackTrace.length);
        return this.stackTrace.length;
    }

    public boolean method_4426(StackTraceElement var1, StackTraceElement var2) {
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

    public void trimStackTraceEnd(int var1) {
        StackTraceElement[] var2 = new StackTraceElement[this.stackTrace.length - var1];
        System.arraycopy(this.stackTrace, 0, var2, 0, var2.length);
        this.stackTrace = var2;
    }

    public void addStackTrace(StringBuilder var1) {
        var1.append("-- ").append(this.title).append(" --\n");
        var1.append("Details:");

        for (class_1403 var3 : this.elements) {
            var1.append("\n\t");
            var1.append(var3.method_4518());
            var1.append(": ");
            var1.append(var3.method_4519());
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

    public static void addBlockData(CrashReportSection var0, BlockPos var1, Block var2, int var3) {
        int var4 = Block.getIdByBlock(var2);
        var0.add("Block type", new class_4899(var4, var2));
        var0.add("Block data value", new class_4903(var3));
        var0.add("Block location", new class_4904(var1));
    }

    public static void addBlockInfo(CrashReportSection var0, BlockPos var1, BlockState var2) {
        var0.add("Block", new class_4924(var2));
        var0.add("Block location", new class_4936(var1));
    }
}

