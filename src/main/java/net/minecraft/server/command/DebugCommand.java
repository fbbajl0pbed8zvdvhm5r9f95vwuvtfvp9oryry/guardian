package net.minecraft.server.command;

import com.google.common.collect.ImmutableMap;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.UncheckedIOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.FileSystem;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.spi.FileSystemProvider;
import java.text.SimpleDateFormat;
import java.util.Collection;
import java.util.Date;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.SharedConstants;
import net.minecraft.class_3032$class_6347;
import net.minecraft.command.argument.CommandFunctionArgumentType;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.function.CommandFunction;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.profiler.ProfileResult;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand {
    private static final Logger LOGGER = LogManager.getLogger();
    private static final SimpleCommandExceptionType NOT_RUNNING_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ALREADY_RUNNING_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.debug.alreadyRunning")
    );
    @Nullable
    private static final FileSystemProvider FILE_SYSTEM_PROVIDER = FileSystemProvider.installedProviders()
        .stream()
        .filter(fileSystemProvider -> fileSystemProvider.getScheme().equalsIgnoreCase("jar"))
        .findFirst()
        .orElse(null);

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(
            CommandManager.literal("debug")
                .requires(source -> source.hasPermissionLevel(3))
                .then(CommandManager.literal("start").executes(context -> executeStart(context.getSource())))
                .then(CommandManager.literal("stop").executes(context -> executeStop(context.getSource())))
                .then(CommandManager.literal("report").executes(context -> createDebugReport(context.getSource())))
                .then(
                    CommandManager.literal("function")
                        .then(
                            CommandManager.argument("name", CommandFunctionArgumentType.commandFunction())
                                .suggests(FunctionCommand.SUGGESTION_PROVIDER)
                                .executes(
                                    commandContext -> method_36354(commandContext.getSource(), CommandFunctionArgumentType.getFunctions(commandContext, "name"))
                                )
                        )
                )
        );
    }

    private static int executeStart(ServerCommandSource source) throws CommandSyntaxException {
        MinecraftServer minecraftServer = source.getMinecraftServer();
        if (minecraftServer.isDebugRunning()) {
            throw ALREADY_RUNNING_EXCEPTION.create();
        }

        minecraftServer.enableProfiler();
        source.sendFeedback(new TranslatableText("commands.debug.started", "Started the debug profiler. Type '/debug stop' to stop it."), true);
        return 0;
    }

    private static int executeStop(ServerCommandSource source) throws CommandSyntaxException {
        MinecraftServer minecraftServer = source.getMinecraftServer();
        if (!minecraftServer.isDebugRunning()) {
            throw NOT_RUNNING_EXCEPTION.create();
        }

        ProfileResult profileResult = minecraftServer.stopDebug();
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        profileResult.save(file.toPath());
        float f = (float)profileResult.getTimeSpan() / 1.0E9F;
        float g = profileResult.getTickSpan() / f;
        source.sendFeedback(
            new TranslatableText("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", f), profileResult.getTickSpan(), String.format("%.2f", g)), true
        );
        return MathHelper.floor(g);
    }

    private static int createDebugReport(ServerCommandSource source) {
        MinecraftServer minecraftServer = source.getMinecraftServer();
        String string = "debug-report-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);
            if (!SharedConstants.isDevelopment && FILE_SYSTEM_PROVIDER != null) {
                Path path3 = path.resolve(string + ".zip");

                try (FileSystem fileSystem = FILE_SYSTEM_PROVIDER.newFileSystem(path3, ImmutableMap.of("create", "true"))) {
                    minecraftServer.dump(fileSystem.getPath("/"));
                }
            } else {
                Path path2 = path.resolve(string);
                minecraftServer.dump(path2);
            }

            source.sendFeedback(new TranslatableText("commands.debug.reportSaved", string), false);
            return 1;
        } catch (IOException iOException) {
            LOGGER.error("Failed to save debug dump", iOException);
            source.sendError(new TranslatableText("commands.debug.reportFailed"));
            return 0;
        }
    }

    private static int method_36354(ServerCommandSource serverCommandSource, Collection<CommandFunction> collection) {
        int i = 0;
        MinecraftServer minecraftServer = serverCommandSource.getMinecraftServer();
        String string = "debug-trace-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt";

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);

            try (Writer writer = Files.newBufferedWriter(path.resolve(string), StandardCharsets.UTF_8)) {
                PrintWriter printWriter = new PrintWriter(writer);

                for (CommandFunction commandFunction : collection) {
                    printWriter.println(commandFunction.getId());
                    class_3032$class_6347 commandOutput = new class_3032$class_6347(printWriter);
                    i += serverCommandSource.getMinecraftServer()
                        .getCommandFunctionManager()
                        .method_36341(commandFunction, serverCommandSource.method_36321(commandOutput).withMaxLevel(2), commandOutput);
                }
            }
        } catch (UncheckedIOException | IOException exception) {
            LOGGER.warn("Tracing failed", exception);
            serverCommandSource.sendError(new TranslatableText("commands.debug.function.traceFailed"));
        }

        if (collection.size() == 1) {
            serverCommandSource.sendFeedback(
                new TranslatableText("commands.debug.function.success.single", i, collection.iterator().next().getId(), string), true
            );
        } else {
            serverCommandSource.sendFeedback(new TranslatableText("commands.debug.function.success.multiple", i, collection.size(), string), true);
        }

        return i;
    }
}

