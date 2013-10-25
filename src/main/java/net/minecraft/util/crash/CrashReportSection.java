package net.minecraft.util.crash;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.util.crash.provider.world.BlockDataValueProvider;
import net.minecraft.util.crash.provider.world.BlockLocationProvider;
import net.minecraft.util.crash.provider.world.BlockTypeProvider;
import net.minecraft.util.math.MathHelper;

public class CrashReportSection {
    private final CrashReport report;
    private final String title;
    private final List elements = new ArrayList();
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReportSection(CrashReport var1, String var2) {
        this.report = var1;
        this.title = var2;
    }

    @Environment(EnvType.CLIENT)
    public static String createPositionString(double var0, double var2, double var4) {
        return String.format(
            "%.2f,%.2f,%.2f - %s", var0, var2, var4, createPositionStringInt(MathHelper.floor(var0), MathHelper.floor(var2), MathHelper.floor(var4))
        );
    }

    public static String createPositionStringInt(int var0, int var1, int var2) {
        StringBuilder var3 = new StringBuilder();

        try {
            var3.append(String.format("World: (%d,%d,%d)", var0, var1, var2));
        } catch (Throwable var16) {
            var3.append("(Error finding world loc)");
        }

        var3.append(", ");

        try {
            int var4 = var0 >> 4;
            int var5 = var2 >> 4;
            int var6 = var0 & 15;
            int var7 = var1 >> 4;
            int var8 = var2 & 15;
            int var9 = var4 << 4;
            int var10 = var5 << 4;
            int var11 = (var4 + 1 << 4) - 1;
            int var12 = (var5 + 1 << 4) - 1;
            var3.append(
                String.format("Chunk: (at %d,%d,%d in %d,%d; contains blocks %d,0,%d to %d,255,%d)", var6, var7, var8, var4, var5, var9, var10, var11, var12)
            );
        } catch (Throwable var15) {
            var3.append("(Error finding chunk loc)");
        }

        var3.append(", ");

        try {
            int var17 = var0 >> 9;
            int var18 = var2 >> 9;
            int var19 = var17 << 5;
            int var20 = var18 << 5;
            int var21 = (var17 + 1 << 5) - 1;
            int var22 = (var18 + 1 << 5) - 1;
            int var23 = var17 << 9;
            int var24 = var18 << 9;
            int var25 = (var17 + 1 << 9) - 1;
            int var13 = (var18 + 1 << 9) - 1;
            var3.append(
                String.format(
                    "Region: (%d,%d; contains chunks %d,%d to %d,%d, blocks %d,0,%d to %d,255,%d)",
                    var17,
                    var18,
                    var19,
                    var20,
                    var21,
                    var22,
                    var23,
                    var24,
                    var25,
                    var13
                )
            );
        } catch (Throwable var14) {
            var3.append("(Error finding world loc)");
        }

        return var3.toString();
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

    public static void method_4431(CrashReportSection var0, int var1, int var2, int var3, Block var4, int var5) {
        int var6 = Block.getIdByBlock(var4);
        var0.add("Block type", new BlockTypeProvider(var6, var4));
        var0.add("Block data value", new BlockDataValueProvider(var5));
        var0.add("Block location", new BlockLocationProvider(var1, var2, var3));
    }
}

