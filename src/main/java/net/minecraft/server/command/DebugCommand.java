package net.minecraft.server.command;

import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.profiler.class_840;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand extends AbstractCommand {
    private static final Logger field_7445 = LogManager.getLogger();
    private long field_2727;
    private int field_2728;

    @Override
    public String getCommandName() {
        return "debug";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.debug.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 1) {
            throw new IncorrectUsageException("commands.debug.usage");
        }

        if (var2[0].equals("start")) {
            if (var2.length != 1) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            run(var1, this, "commands.debug.start");
            MinecraftServer.getServer().enableProfiler();
            this.field_2727 = MinecraftServer.getTimeMillis();
            this.field_2728 = MinecraftServer.getServer().getTicks();
        } else if (var2[0].equals("stop")) {
            if (var2.length != 1) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            if (!MinecraftServer.getServer().profiler.enabled) {
                throw new CommandException("commands.debug.notStarted");
            }

            long var3 = MinecraftServer.getTimeMillis();
            int var5 = MinecraftServer.getServer().getTicks();
            long var6 = var3 - this.field_2727;
            int var8 = var5 - this.field_2728;
            this.method_2057(var6, var8);
            MinecraftServer.getServer().profiler.enabled = false;
            run(var1, this, "commands.debug.stop", (float)var6 / 1000.0F, var8);
        } else if (var2[0].equals("chunk")) {
            if (var2.length != 4) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            BlockPos var9 = getBlockPos(var1, var2, 1, true);
        }
    }

    private void method_2057(long var1, int var3) {
        File var4 = new File(
            MinecraftServer.getServer().getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt"
        );
        var4.getParentFile().mkdirs();

        try {
            FileWriter var5 = new FileWriter(var4);
            var5.write(this.method_2058(var1, var3));
            var5.close();
        } catch (Throwable var6) {
            field_7445.error("Could not save profiler results to " + var4, var6);
        }
    }

    private String method_2058(long var1, int var3) {
        StringBuilder var4 = new StringBuilder();
        var4.append("---- Minecraft Profiler Results ----\n");
        var4.append("// ");
        var4.append(method_2059());
        var4.append("\n\n");
        var4.append("Time span: ").append(var1).append(" ms\n");
        var4.append("Tick span: ").append(var3).append(" ticks\n");
        var4.append("// This is approximately ")
            .append(String.format("%.2f", var3 / ((float)var1 / 1000.0F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        var4.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.method_2056(0, "root", var4);
        var4.append("--- END PROFILE DUMP ---\n\n");
        return var4.toString();
    }

    private void method_2056(int var1, String var2, StringBuilder var3) {
        List var4 = MinecraftServer.getServer().profiler.getData(var2);
        if (var4 != null && var4.size() >= 3) {
            for (int var5 = 1; var5 < var4.size(); var5++) {
                class_840 var6 = (class_840)var4.get(var5);
                var3.append(String.format("[%02d] ", var1));

                for (int var7 = 0; var7 < var1; var7++) {
                    var3.append(" ");
                }

                var3.append(var6.field_3097)
                    .append(" - ")
                    .append(String.format("%.2f", var6.field_3095))
                    .append("%/")
                    .append(String.format("%.2f", var6.field_3096))
                    .append("%\n");
                if (!var6.field_3097.equals("unspecified")) {
                    try {
                        this.method_2056(var1 + 1, var2 + "." + var6.field_3097, var3);
                    } catch (Exception var8) {
                        var3.append("[[ EXCEPTION ").append(var8).append(" ]]");
                    }
                }
            }
        }
    }

    private static String method_2059() {
        String[] var0 = new String[]{
            "Shiny numbers!",
            "Am I not running fast enough? :(",
            "I'm working as hard as I can!",
            "Will I ever be good enough for you? :(",
            "Speedy. Zoooooom!",
            "Hello world",
            "40% better than a crash report.",
            "Now with extra numbers",
            "Now with less numbers",
            "Now with the same numbers",
            "You should add flames to things, it makes them go faster!",
            "Do you feel the need for... optimization?",
            "*cracks redstone whip*",
            "Maybe if you treated it better then it'll have more motivation to work faster! Poor server."
        };

        try {
            return var0[(int)(System.nanoTime() % var0.length)];
        } catch (Throwable var2) {
            return "Witty comment unavailable :(";
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, "start", "stop") : null;
    }
}

