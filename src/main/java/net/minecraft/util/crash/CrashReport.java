package net.minecraft.util.crash;

import com.google.common.collect.Lists;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.io.Writer;
import java.lang.management.ManagementFactory;
import java.lang.management.RuntimeMXBean;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.world.biome.IntCache;
import org.apache.commons.io.IOUtils;
import org.apache.commons.lang3.ArrayUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class CrashReport {
    private static final Logger LOGGER = LogManager.getLogger();
    private final String description;
    private final Throwable exception;
    private final CrashReportCategory systemDetails = new CrashReportCategory(this, "System Details");
    private final List<CrashReportCategory> details = Lists.newArrayList();
    private File file;
    private boolean hasStackTrace = true;
    private StackTraceElement[] stackTrace = new StackTraceElement[0];

    public CrashReport(String string, Throwable throwable) {
        this.description = string;
        this.exception = throwable;
        this.fillSystemDetails();
    }

    private void fillSystemDetails() {
        this.systemDetails.add("Minecraft Version", new CrashReportDetail<String>() {
            public String call() {
                return "1.12.1-pre1";
            }
        });
        this.systemDetails.add("Operating System", new CrashReportDetail<String>() {
            public String call() {
                return System.getProperty("os.name") + " (" + System.getProperty("os.arch") + ") version " + System.getProperty("os.version");
            }
        });
        this.systemDetails.add("Java Version", new CrashReportDetail<String>() {
            public String call() {
                return System.getProperty("java.version") + ", " + System.getProperty("java.vendor");
            }
        });
        this.systemDetails.add("Java VM Version", new CrashReportDetail<String>() {
            public String call() {
                return System.getProperty("java.vm.name") + " (" + System.getProperty("java.vm.info") + "), " + System.getProperty("java.vm.vendor");
            }
        });
        this.systemDetails.add("Memory", new CrashReportDetail<String>() {
            public String call() {
                Runtime runtime = Runtime.getRuntime();
                long l = runtime.maxMemory();
                long m = runtime.totalMemory();
                long n = runtime.freeMemory();
                long o = l / 1024L / 1024L;
                long p = m / 1024L / 1024L;
                long q = n / 1024L / 1024L;
                return n + " bytes (" + q + " MB) / " + m + " bytes (" + p + " MB) up to " + l + " bytes (" + o + " MB)";
            }
        });
        this.systemDetails.add("JVM Flags", new CrashReportDetail<String>() {
            public String call() {
                RuntimeMXBean runtimeMXBean = ManagementFactory.getRuntimeMXBean();
                List<String> list = runtimeMXBean.getInputArguments();
                int i = 0;
                StringBuilder stringBuilder = new StringBuilder();

                for (String string : list) {
                    if (string.startsWith("-X")) {
                        if (i++ > 0) {
                            stringBuilder.append(" ");
                        }

                        stringBuilder.append(string);
                    }
                }

                return String.format("%d total; %s", i, stringBuilder.toString());
            }
        });
        this.systemDetails.add("IntCache", new CrashReportDetail<String>() {
            public String call() throws Exception {
                return IntCache.getDebugInfo();
            }
        });
    }

    public String getDescription() {
        return this.description;
    }

    public Throwable getException() {
        return this.exception;
    }

    public void addDetails(StringBuilder stringBuilder) {
        if ((this.stackTrace == null || this.stackTrace.length <= 0) && !this.details.isEmpty()) {
            this.stackTrace = ArrayUtils.subarray(this.details.get(0).getStackTrace(), 0, 1);
        }

        if (this.stackTrace != null && this.stackTrace.length > 0) {
            stringBuilder.append("-- Head --\n");
            stringBuilder.append("Thread: ").append(Thread.currentThread().getName()).append("\n");
            stringBuilder.append("Stacktrace:\n");

            for (StackTraceElement stackTraceElement : this.stackTrace) {
                stringBuilder.append("\t").append("at ").append(stackTraceElement);
                stringBuilder.append("\n");
            }

            stringBuilder.append("\n");
        }

        for (CrashReportCategory crashReportCategory : this.details) {
            crashReportCategory.addDetails(stringBuilder);
            stringBuilder.append("\n\n");
        }

        this.systemDetails.addDetails(stringBuilder);
    }

    public String getExceptionMessage() {
        StringWriter stringWriter = null;
        PrintWriter printWriter = null;
        Throwable throwable = this.exception;
        if (throwable.getMessage() == null) {
            if (throwable instanceof NullPointerException) {
                throwable = new NullPointerException(this.description);
            } else if (throwable instanceof StackOverflowError) {
                throwable = new StackOverflowError(this.description);
            } else if (throwable instanceof OutOfMemoryError) {
                throwable = new OutOfMemoryError(this.description);
            }

            throwable.setStackTrace(this.exception.getStackTrace());
        }

        String string = throwable.toString();

        try {
            stringWriter = new StringWriter();
            printWriter = new PrintWriter(stringWriter);
            throwable.printStackTrace(printWriter);
            string = stringWriter.toString();
        } finally {
            IOUtils.closeQuietly(stringWriter);
            IOUtils.closeQuietly(printWriter);
        }

        return string;
    }

    public String build() {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Crash Report ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(getWittyComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Time: ");
        stringBuilder.append(new SimpleDateFormat().format(new Date()));
        stringBuilder.append("\n");
        stringBuilder.append("Description: ");
        stringBuilder.append(this.description);
        stringBuilder.append("\n\n");
        stringBuilder.append(this.getExceptionMessage());
        stringBuilder.append("\n\nA detailed walkthrough of the error, its code path and all known details is as follows:\n");

        for (int i = 0; i < 87; i++) {
            stringBuilder.append("-");
        }

        stringBuilder.append("\n\n");
        this.addDetails(stringBuilder);
        return stringBuilder.toString();
    }

    @Environment(EnvType.CLIENT)
    public File getFile() {
        return this.file;
    }

    public boolean writeToFile(File file) {
        if (this.file != null) {
            return false;
        }

        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }

        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(this.build());
            this.file = file;
            return true;
        } catch (Throwable throwable) {
            LOGGER.error("Could not save crash report to {}", file, throwable);
            return false;
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    public CrashReportCategory getSystemDetails() {
        return this.systemDetails;
    }

    public CrashReportCategory addCategory(String string) {
        return this.addCategory(string, 1);
    }

    public CrashReportCategory addCategory(String string, int i) {
        CrashReportCategory crashReportCategory = new CrashReportCategory(this, string);
        if (this.hasStackTrace) {
            int j = crashReportCategory.getStackTrace(i);
            StackTraceElement[] stackTraceElements = this.exception.getStackTrace();
            StackTraceElement stackTraceElement = null;
            StackTraceElement stackTraceElement2 = null;
            int k = stackTraceElements.length - j;
            if (k < 0) {
                System.out.println("Negative index in crash report handler (" + stackTraceElements.length + "/" + j + ")");
            }

            if (stackTraceElements != null && 0 <= k && k < stackTraceElements.length) {
                stackTraceElement = stackTraceElements[k];
                if (stackTraceElements.length + 1 - j < stackTraceElements.length) {
                    stackTraceElement2 = stackTraceElements[stackTraceElements.length + 1 - j];
                }
            }

            this.hasStackTrace = crashReportCategory.validateStackTrace(stackTraceElement, stackTraceElement2);
            if (j > 0 && !this.details.isEmpty()) {
                CrashReportCategory crashReportCategory2 = this.details.get(this.details.size() - 1);
                crashReportCategory2.trimStackTrace(j);
            } else if (stackTraceElements != null && stackTraceElements.length >= j && 0 <= k && k < stackTraceElements.length) {
                this.stackTrace = new StackTraceElement[k];
                System.arraycopy(stackTraceElements, 0, this.stackTrace, 0, this.stackTrace.length);
            } else {
                this.hasStackTrace = false;
            }
        }

        this.details.add(crashReportCategory);
        return crashReportCategory;
    }

    private static String getWittyComment() {
        String[] strings = new String[]{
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
            return strings[(int)(System.nanoTime() % strings.length)];
        } catch (Throwable throwable) {
            return "Witty comment unavailable :(";
        }
    }

    public static CrashReport of(Throwable throwable, String string) {
        CrashReport crashReport;
        if (throwable instanceof CrashException) {
            crashReport = ((CrashException)throwable).getReport();
        } else {
            crashReport = new CrashReport(string, throwable);
        }

        return crashReport;
    }
}

