package net.minecraft.server.command;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.profiler.Profiler;
import org.apache.commons.io.IOUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand extends AbstractCommand {
    private static final Logger LOGGER = LogManager.getLogger();
    private long startMillis;
    private int startTicks;

    @Override
    public String getName() {
        return "debug";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.debug.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length < 1) {
            throw new IncorrectUsageException("commands.debug.usage");
        }

        if ("start".equals(strings[0])) {
            if (strings.length != 1) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            sendSuccess(commandSource, this, "commands.debug.start");
            minecraftServer.enableProfiling();
            this.startMillis = MinecraftServer.getTimeMillis();
            this.startTicks = minecraftServer.getTicks();
        } else {
            if (!"stop".equals(strings[0])) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            if (strings.length != 1) {
                throw new IncorrectUsageException("commands.debug.usage");
            }

            if (!minecraftServer.profiler.profiling) {
                throw new CommandException("commands.debug.notStarted");
            }

            long l = MinecraftServer.getTimeMillis();
            int i = minecraftServer.getTicks();
            long m = l - this.startMillis;
            int j = i - this.startTicks;
            this.stop(m, j, minecraftServer);
            minecraftServer.profiler.profiling = false;
            sendSuccess(commandSource, this, "commands.debug.stop", String.format("%.2f", (float)m / 1000.0F), j);
        }
    }

    private void stop(long l, int i, MinecraftServer minecraftServer) {
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        file.getParentFile().mkdirs();
        Writer writer = null;

        try {
            writer = new OutputStreamWriter(new FileOutputStream(file), StandardCharsets.UTF_8);
            writer.write(this.buildReport(l, i, minecraftServer));
        } catch (Throwable throwable) {
            LOGGER.error("Could not save profiler results to {}", file, throwable);
        } finally {
            IOUtils.closeQuietly(writer);
        }
    }

    private String buildReport(long l, int i, MinecraftServer minecraftServer) {
        StringBuilder stringBuilder = new StringBuilder();
        stringBuilder.append("---- Minecraft Profiler Results ----\n");
        stringBuilder.append("// ");
        stringBuilder.append(getWittyComment());
        stringBuilder.append("\n\n");
        stringBuilder.append("Time span: ").append(l).append(" ms\n");
        stringBuilder.append("Tick span: ").append(i).append(" ticks\n");
        stringBuilder.append("// This is approximately ")
            .append(String.format("%.2f", i / ((float)l / 1000.0F)))
            .append(" ticks per second. It should be ")
            .append(20)
            .append(" ticks per second\n\n");
        stringBuilder.append("--- BEGIN PROFILE DUMP ---\n\n");
        this.addResults(0, "root", stringBuilder, minecraftServer);
        stringBuilder.append("--- END PROFILE DUMP ---\n\n");
        return stringBuilder.toString();
    }

    private void addResults(int i, String string, StringBuilder stringBuilder, MinecraftServer minecraftServer) {
        List<Profiler.Result> list = minecraftServer.profiler.getResults(string);
        if (list != null && list.size() >= 3) {
            for (int j = 1; j < list.size(); j++) {
                Profiler.Result result = list.get(j);
                stringBuilder.append(String.format("[%02d] ", i));

                for (int k = 0; k < i; k++) {
                    stringBuilder.append("|   ");
                }

                stringBuilder.append(result.location)
                    .append(" - ")
                    .append(String.format("%.2f", result.percentageOfParent))
                    .append("%/")
                    .append(String.format("%.2f", result.percentageOfTotal))
                    .append("%\n");
                if (!"unspecified".equals(result.location)) {
                    try {
                        this.addResults(i + 1, string + "." + result.location, stringBuilder, minecraftServer);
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

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "start", "stop") : Collections.emptyList();
    }
}

