package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.Profiler;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleCommandExceptionType NOT_RUNNING_EXCEPTION = new SimpleCommandExceptionType(
        "commands.debug.notRunning", "The debug profiler hasn't started"
    );
    private static final SimpleCommandExceptionType ALREADY_RUNNING_EXCEPTION = new SimpleCommandExceptionType(
        "commands.debug.alreadyRunning", "The debug profiler is already started"
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("debug")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(CommandManager.literal("start").executes(commandContext -> start(commandContext.getSource())))
                .then(CommandManager.literal("stop").executes(commandContext -> stop(commandContext.getSource())))
        );
    }

    private static int start(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Profiler profiler = minecraftServer.profiler;
        if (profiler.isProfiling()) {
            throw ALREADY_RUNNING_EXCEPTION.create();
        }

        minecraftServer.enableProfiling();
        commandSourceStack.sendSuccess(new TranslatableText("commands.debug.started", "Started the debug profiler. Type '/debug stop' to stop it."), true);
        return 0;
    }

    private static int stop(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Profiler profiler = minecraftServer.profiler;
        if (!profiler.isProfiling()) {
            throw NOT_RUNNING_EXCEPTION.create();
        }

        long l = System.nanoTime();
        int i = minecraftServer.getTicks();
        long m = l - profiler.getLastResetTimeNanos();
        int j = i - profiler.getLastResetTicks();
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        file.getParentFile().mkdirs();
        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(buildReport(m, j, profiler));
        } catch (Throwable throwable) {
            LOGGER.error("Could not save profiler results to {}", file, throwable);
        } finally {
            IOUtils.closeQuietly(writer);
        }

        profiler.stop();
        float f = (float)m / 1.0E9F;
        float g = j / f;
        commandSourceStack.sendSuccess(new TranslatableText("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", f), j, String.format("%.2f", g)), true);
        return MathHelper.floor(g);
    }

    private static String buildReport(long l, int i, Profiler profiler) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(getWittyComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Time span: ").append(l).append(" ms\n");
        stringBuilder.append("Tick span: ").append(i).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format(Locale.ROOT, "%.2f", i / ((float)l / 1.0E9F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        addResults(0, "root", stringBuilder, profiler);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        return stringBuilder.toString();
    }

    private static void addResults(int i, String string, StringBuilder stringBuilder, Profiler profiler) {
        List<Profiler.Result> list = profiler.getResults(string);
        if (list != null && list.size() >= 3) {
            for (int j = 1; j < list.size(); j++) {
                Profiler.Result result = list.get(j);
                stringBuilder.append(String.format("[%02d] ", i));

                for (int k = 0; k < i; k++) {
                    stringBuilder.append("|   ");
                }

                stringBuilder.append(result.location)
                    .append(" - ")
                    .append(String.format(Locale.ROOT, "%.2f", result.percentageOfParent))
                    .append("%/")
                    .append(String.format(Locale.ROOT, "%.2f", result.percentageOfTotal))
                    .append("%\n");
                if (!"unspecified".equals(result.location)) {
                    try {
                        addResults(i + 1, string + "." + result.location, stringBuilder, profiler);
                    } catch (Exception exception) {
                        stringBuilder.append("[[ EXCEPTION ").append(exception).append(" ]]");
                    }
                }
            }
        }
    }

    private static String getWittyComment() {
        String[] strings = new String[]{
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
            return strings[(int)(System.nanoTime() % strings.length)];
        } catch (Throwable throwable) {
            return "Witty comment unavailable :(";
        }
    }
}

