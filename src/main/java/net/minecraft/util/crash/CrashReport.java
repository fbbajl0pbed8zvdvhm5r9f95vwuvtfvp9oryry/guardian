package net.minecraft.util.crash;

import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.util.crash.provider.BoxPoolSizeProvider;
import net.minecraft.util.crash.provider.IntCacheProvider;
import net.minecraft.util.crash.provider.JVMFlagsProvider;
import net.minecraft.util.crash.provider.JavaVMVersionProvider;
import net.minecraft.util.crash.provider.JavaVersionProvider;
import net.minecraft.util.crash.provider.MemoryProvider;
import net.minecraft.util.crash.provider.MinecraftVersionProvider;
import net.minecraft.util.crash.provider.OperatingSystemProvider;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String message;
    private final Throwable cause;
    private final CrashReportSection systemDetailsSection = new CrashReportSection(this, "System Details");
    private final List otherSections = new ArrayList();
    private File file;
    private boolean hasStackTrace = true;
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReport(String var1, Throwable var2) {
        this.message = var1;
        this.cause = var2;
        this.fillSystemDetails();
    }

    private void fillSystemDetails() {
        this.systemDetailsSection.add("Minecraft Version", new MinecraftVersionProvider(this));
        this.systemDetailsSection.add("Operating System", new OperatingSystemProvider(this));
        this.systemDetailsSection.add("Java Version", new JavaVersionProvider(this));
        this.systemDetailsSection.add("Java VM Version", new JavaVMVersionProvider(this));
        this.systemDetailsSection.add("Memory", new MemoryProvider(this));
        this.systemDetailsSection.add("JVM Flags", new JVMFlagsProvider(this));
        this.systemDetailsSection.add("AABB Pool Size", new BoxPoolSizeProvider(this));
        this.systemDetailsSection.add("IntCache", new IntCacheProvider(this));
    }

    public String getMessage() {
        return this.message;
    }

    public Throwable getCause() {
        return this.cause;
    }

    public void addStackTrace(StringBuilder var1) {
        if ((this.stackTrace == null || this.stackTrace.length <= 0) && this.otherSections.size() > 0) {
            this.stackTrace = ArrayUtils.subarray(((CrashReportSection)this.otherSections.get(0)).getStackTrace(), 0, 1);
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            var1.append("-- Head --\n");
            var1.append("Stacktrace:\n");

            for (StackTraceElement var5 : this.stackTrace) {
                var1.append("\t").append("at ").append(var5.toString());
                var1.append("\n");
            }

            var1.append("\n");
        }

        for (CrashReportSection var7 : this.otherSections) {
            var7.addStackTrace(var1);
            var1.append("\n\n");
        }

        this.systemDetailsSection.addStackTrace(var1);
    }

    public String getCauseAsString() {
        StringWriter var1 = null;
        PrintWriter var2 = null;
        Throwable var3 = this.cause;
        if (var3.getMessage() == null) {
            if (var3 instanceof NullPointerException) {
                var3 = new NullPointerException(this.message);
            } else if (var3 instanceof StackOverflowError) {
                var3 = new StackOverflowError(this.message);
            } else if (var3 instanceof OutOfMemoryError) {
                var3 = new OutOfMemoryError(this.message);
            }

            var3.setStackTrace(this.cause.getStackTrace());
        }

        String var4 = var3.toString();

        try {
            var1 = new StringWriter();
            var2 = new PrintWriter(var1);
            var3.printStackTrace(var2);
            var4 = var1.toString();
        } finally {
            IOUtils.closeQuietly(var1);
            IOUtils.closeQuietly(var2);
        }

        return var4;
    }

    public String asString() {
        StringBuilder var1 = new StringBuilder();
        var1.append("---- Minecraft Crash Report ----\n");
        var1.append("// ");
        var1.append(generateWittyComment());
        var1.append("\n\n");
        var1.append("Time: ");
        var1.append(new SimpleDateFormat().format(new Date()));
        var1.append("\n");
        var1.append("Description: ");
        var1.append(this.message);
        var1.append("\n\n");
        var1.append(this.getCauseAsString());
        var1.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

        for (int var2 = 0; var2 < 87; var2++) {
            var1.append("-");
        }

        var1.append("\n\n");
        this.addStackTrace(var1);
        return var1.toString();
    }

    @Environment(EnvType.CLIENT)
    public File getFile() {
        return this.file;
    }

    public boolean writeToFile(File var1) {
        if (this.file != null) {
            return false;
        }

        if (var1.getParentFile() != null) {
            var1.getParentFile().mkdirs();
        }

        try {
            FileWriter var2 = new FileWriter(var1);
            var2.write(this.asString());
            var2.close();
            this.file = var1;
            return true;
        } catch (Throwable var3) {
            LOGGER.error("Could not save crash report to " + var1, var3);
            return false;
        }
    }

    public CrashReportSection getSystemDetailsSection() {
        return this.systemDetailsSection;
    }

    public CrashReportSection addElement(String var1) {
        return this.addElement(var1, 1);
    }

    public CrashReportSection addElement(String var1, int var2) {
        CrashReportSection var3 = new CrashReportSection(this, var1);
        if (this.hasStackTrace) {
            int var4 = var3.initStackTrace(var2);
            StackTraceElement[] var5 = this.cause.getStackTrace();
            StackTraceElement var6 = null;
            StackTraceElement var7 = null;
            int var8 = var5.length - var4;
            if (var8 < 0) {
                System.out.println("Negative index in crash report handler (" + var5.length + "/" + var4 + ")");
            }

            if (var5 != null && 0 <= var8 && var8 < var5.length) {
                var6 = var5[var8];
                if (var5.length + 1 - var4 < var5.length) {
                    var7 = var5[var5.length + 1 - var4];
                }
            }

            this.hasStackTrace = var3.method_4426(var6, var7);
            if (var4 > 0 && !this.otherSections.isEmpty()) {
                CrashReportSection var9 = (CrashReportSection)this.otherSections.get(this.otherSections.size() - 1);
                var9.trimStackTraceEnd(var4);
            } else if (var5 != null && var5.length >= var4 && 0 <= var8 && var8 < var5.length) {
                this.stackTrace = new StackTraceElement[var8];
                System.arraycopy(var5, 0, this.stackTrace, 0, this.stackTrace.length);
            } else {
                this.hasStackTrace = false;
            }
        }

        this.otherSections.add(var3);
        return var3;
    }

    private static String generateWittyComment() {
        String[] var0 = new String[]{
            "Who set us up the TNT?",
            "Everything's going to plan. No, really, that was supposed to happen.",
            "Uh... Did I do that?",
            "Oops.",
            "Why did you do that?",
            "I feel sad now :(",
            "My bad.",
            "I'm sorry, Dave.",
            "I let you down. Sorry :(",
            "On the bright side, I bought you a teddy bear!",
            "Daisy, daisy...",
            "Oh - I know what I did wrong!",
            "Hey, that tickles! Hehehe!",
            "I blame Dinnerbone.",
            "You should try our sister game, Minceraft!",
            "Don't be sad. I'll do better next time, I promise!",
            "Don't be sad, have a hug! <3",
            "I just don't know what went wrong :(",
            "Shall we play a game?",
            "Quite honestly, I wouldn't worry myself about that.",
            "I bet Cylons wouldn't have this problem.",
            "Sorry :(",
            "Surprise! Haha. Well, this is awkward.",
            "Would you like a cupcake?",
            "Hi. I'm Minecraft, and I'm a crashaholic.",
            "Ooh. Shiny.",
            "This doesn't make any sense!",
            "Why is it breaking :(",
            "Don't do that.",
            "Ouch. That hurt :(",
            "You're mean.",
            "This is a token for 1 free hug. Redeem at your nearest Mojangsta: [~~HUG~~]",
            "There are four lights!",
            "But it works on my machine."
        };

        try {
            return var0[(int)(System.nanoTime() % var0.length)];
        } catch (Throwable var2) {
            return "Witty comment unavailable :(";
        }
    }

    public static CrashReport create(Throwable var0, String var1) {
        CrashReport var2;
        if (var0 instanceof CrashException) {
            var2 = ((CrashException)var0).getReport();
        } else {
            var2 = new CrashReport(var1, var0);
        }

        return var2;
    }
}

