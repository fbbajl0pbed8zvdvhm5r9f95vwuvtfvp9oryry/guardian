package net.minecraft.util;

import com.mojang.datafixers.util.Pair;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.Semaphore;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;

public class ThreadingDetector {
    public static void checkAndLock(Semaphore semaphore, @Nullable DebugBuffer<Pair<Thread, StackTraceElement[]>> debugBuffer, String string) {
        boolean bl = semaphore.tryAcquire();
        if (!bl) {
            throw makeThreadingException(string, debugBuffer);
        }
    }

    public static ReportedException makeThreadingException(String string, @Nullable DebugBuffer<Pair<Thread, StackTraceElement[]>> debugBuffer) {
        String string2 = (String)Thread.getAllStackTraces().keySet().stream().filter(Objects::nonNull).map((thread) -> {
            String var10000 = thread.getName();
            return var10000 + ": \n\tat " + (String)Arrays.stream(thread.getStackTrace()).map(Object::toString).collect(Collectors.joining("\n\tat "));
        }).collect(Collectors.joining("\n"));
        CrashReport crashReport = new CrashReport("Accessing " + string + " from multiple threads", new IllegalStateException());
        CrashReportCategory crashReportCategory = crashReport.addCategory("Thread dumps");
        crashReportCategory.setDetail("Thread dumps", (Object)string2);
        if (debugBuffer != null) {
            StringBuilder stringBuilder = new StringBuilder();
            List<Pair<Thread, StackTraceElement[]>> list = debugBuffer.dump();
            Iterator var7 = list.iterator();

            while(var7.hasNext()) {
                Pair<Thread, StackTraceElement[]> pair = (Pair)var7.next();
                stringBuilder.append("Thread ").append(((Thread)pair.getFirst()).getName()).append(": \n\tat ").append((String)Arrays.stream((StackTraceElement[])pair.getSecond()).map(Object::toString).collect(Collectors.joining("\n\tat "))).append("\n");
            }

            crashReportCategory.setDetail("Last threads", (Object)stringBuilder.toString());
        }

        return new ReportedException(crashReport);
    }
}

