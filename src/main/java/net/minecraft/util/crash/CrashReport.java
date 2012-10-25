package net.minecraft.util.crash;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;
import java.util.concurrent.Callable;
import java.util.logging.Level;
import java.util.logging.Logger;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

public class CrashReport {
    private final String description;
    private final Throwable exception;
    private final Map details = new LinkedHashMap();
    private File file = null;

    public CrashReport(String var1, Throwable var2) {
        this.description = var1;
        this.exception = var2;
        this.fillSystemDetails();
    }

    private void fillSystemDetails() {
        this.add("Minecraft Version", new CrashReport__14936385(this));
        this.add("Operating System", new CrashReport__08961832(this));
        this.add("Java Version", new CrashReport__55197101(this));
        this.add("Java VM Version", new CrashReport__03000589(this));
        this.add("Memory", new CrashReport__51057851(this));
        this.add("JVM Flags", new CrashReport__29061977(this));
        this.add("AABB Pool Size", new CrashReport__07062836(this));
    }

    public void add(String var1, Callable var2) {
        try {
            this.add(var1, var2.call());
        } catch (Throwable var4) {
            this.add(var1, var4);
        }
    }

    public void add(String var1, Object var2) {
        this.details.put(var1, var2 == null ? "null" : var2.toString());
    }

    public void add(String var1, Throwable var2) {
        this.add(var1, "~ERROR~ " + var2.getClass().getSimpleName() + ": " + var2.getMessage());
    }

    public String getDescription() {
        return this.description;
    }

    public Throwable getException() {
        return this.exception;
    }

    @Environment(EnvType.CLIENT)
    public String buildString() {
        StringBuilder var1 = new StringBuilder();
        this.addDetails(var1);
        return var1.toString();
    }

    public void addDetails(StringBuilder var1) {
        boolean var2 = true;

        for (Entry var4 : this.details.entrySet()) {
            if (!var2) {
                var1.append("\n");
            }

            var1.append("- ");
            var1.append((String)var4.getKey());
            var1.append(": ");
            var1.append((String)var4.getValue());
            var2 = false;
        }
    }

    public String getExceptionMessage() {
        StringWriter var1 = null;
        PrintWriter var2 = null;
        String var3 = this.exception.toString();

        try {
            var1 = new StringWriter();
            var2 = new PrintWriter(var1);
            this.exception.printStackTrace(var2);
            var3 = var1.toString();
        } finally {
            try {
                if (var1 != null) {
                    var1.close();
                }

                if (var2 != null) {
                    var2.close();
                }
            } catch (IOException var10) {
            }
        }

        return var3;
    }

    public String build() {
        StringBuilder var1 = new StringBuilder();
        var1.append("---- Minecraft Crash Report ----\n");
        var1.append("// ");
        var1.append(getWittyComment());
        var1.append("\n\n");
        var1.append("Time: ");
        var1.append(new SimpleDateFormat().format(new Date()));
        var1.append("\n");
        var1.append("Description: ");
        var1.append(this.description);
        var1.append("\n\n");
        var1.append(this.getExceptionMessage());
        var1.append("\n");
        var1.append("Relevant Details:");
        var1.append("\n");
        this.addDetails(var1);
        return var1.toString();
    }

    public boolean save(File var1) {
        if (this.file != null) {
            return false;
        }

        if (var1.getParentFile() != null) {
            var1.getParentFile().mkdirs();
        }

        try {
            FileWriter var2 = new FileWriter(var1);
            var2.write(this.build());
            var2.close();
            this.file = var1;
            return true;
        } catch (Throwable var3) {
            Logger.getLogger("Minecraft").log(Level.SEVERE, "Could not save crash report to " + var1, var3);
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public File getFile() {
        return this.file;
    }

    private static String getWittyComment() {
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
            "Why is it breaking :("
        };

        try {
            return var0[(int)(System.nanoTime() % var0.length)];
        } catch (Throwable var2) {
            return "Witty comment unavailable :(";
        }
    }
}

