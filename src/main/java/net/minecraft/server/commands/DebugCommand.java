package net.minecraft.server.commands;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.GameProfiler;
import net.minecraft.util.profiling.ProfileResults;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleCommandExceptionType ERROR_NOT_RUNNING = new SimpleCommandExceptionType(new TranslatableComponent("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ERROR_ALREADY_RUNNING = new SimpleCommandExceptionType(
        new TranslatableComponent("commands.debug.alreadyRunning")
    );
    @Nullable
    private static final FileSystemProvider ZIP_FS_PROVIDER = FileSystemProvider.installedProviders()
        .stream()
        .filter(fileSystemProvider -> fileSystemProvider.getScheme().equalsIgnoreCase("jar"))
        .findFirst()
        .orElse(null);

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            Commands.literal("debug")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(3))
                .then(Commands.literal("start").executes(commandContext -> start(commandContext.getSource())))
                .then(Commands.literal("stop").executes(commandContext -> stop(commandContext.getSource())))
                .then(Commands.literal("report").executes(commandContext -> report(commandContext.getSource())))
        );
    }

    private static int start(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        GameProfiler gameProfiler = minecraftServer.getProfiler();
        if (gameProfiler.continuous().isEnabled()) {
            throw ERROR_ALREADY_RUNNING.create();
        }

        minecraftServer.delayStartProfiler();
        commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.started", "Started the debug profiler. Type '/debug stop' to stop it."), true);
        return 0;
    }

    private static int stop(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        GameProfiler gameProfiler = minecraftServer.getProfiler();
        if (!gameProfiler.continuous().isEnabled()) {
            throw ERROR_NOT_RUNNING.create();
        }

        ProfileResults profileResults = gameProfiler.continuous().disable();
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        profileResults.saveResults(file);
        float f = (float)profileResults.getNanoDuration() / 1.0E9F;
        float g = profileResults.getTickDuration() / f;
        commandSourceStack.sendSuccess(
            new TranslatableComponent(
                "commands.debug.stopped", String.format(Locale.ROOT, "%.2f", f), profileResults.getTickDuration(), String.format("%.2f", g)
            ),
            true
        );
        return Mth.floor(g);
    }

    private static int report(CommandSourceStack commandSourceStack) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        String string = "debug-report-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);
            if (!SharedConstants.IS_RUNNING_IN_IDE && ZIP_FS_PROVIDER != null) {
                Path path3 = path.resolve(string + ".zip");

                try (FileSystem fileSystem = ZIP_FS_PROVIDER.newFileSystem(path3, ImmutableMap.of("create", "true"))) {
                    minecraftServer.saveDebugReport(fileSystem.getPath("/"));
                }
            } else {
                Path path2 = path.resolve(string);
                minecraftServer.saveDebugReport(path2);
            }

            commandSourceStack.sendSuccess(new TranslatableComponent("commands.debug.reportSaved", string), false);
            return 1;
        } catch (IOException iOException) {
            LOGGER.error("Failed to save debug dump", iOException);
            commandSourceStack.sendFailure(new TranslatableComponent("commands.debug.reportFailed"));
            return 0;
        }
    }
}

