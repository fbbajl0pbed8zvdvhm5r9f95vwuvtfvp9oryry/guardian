package net.minecraft.server.command;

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
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_63290426;
import net.minecraft.unmapped.C_78821150;
import net.minecraft.util.math.MathHelper;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class DebugCommand {
    private static final Logger f_39911045 = LogManager.getLogger();
    private static final SimpleCommandExceptionType NOT_RUNNING_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ALREADY_RUNNING_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.debug.alreadyRunning")
    );
    @Nullable
    private static final FileSystemProvider f_08537210 = FileSystemProvider.installedProviders()
        .stream()
        .filter(fileSystemProvider -> fileSystemProvider.getScheme().equalsIgnoreCase("jar"))
        .findFirst()
        .orElse(null);

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("debug")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(3))
                .then(CommandManager.literal("start").executes(commandContext -> start(commandContext.getSource())))
                .then(CommandManager.literal("stop").executes(commandContext -> stop(commandContext.getSource())))
                .then(CommandManager.literal("report").executes(commandContext -> m_13687267(commandContext.getSource())))
        );
    }

    private static int start(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        C_78821150 c_78821150 = minecraftServer.m_87981447();
        if (c_78821150.m_84934006().m_65203176()) {
            throw ALREADY_RUNNING_EXCEPTION.create();
        }

        minecraftServer.enableProfiling();
        commandSourceStack.sendSuccess(new TranslatableText("commands.debug.started", "Started the debug profiler. Type '/debug stop' to stop it."), true);
        return 0;
    }

    private static int stop(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        C_78821150 c_78821150 = minecraftServer.m_87981447();
        if (!c_78821150.m_84934006().m_65203176()) {
            throw NOT_RUNNING_EXCEPTION.create();
        }

        C_63290426 c_63290426 = c_78821150.m_84934006().m_56379009();
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        c_63290426.m_78896463(file);
        float f = (float)c_63290426.m_63357556() / 1.0E9F;
        float g = c_63290426.m_99509726() / f;
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", f), c_63290426.m_99509726(), String.format("%.2f", g)), true
        );
        return MathHelper.floor(g);
    }

    private static int m_13687267(CommandSourceStack commandSourceStack) {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        String string = "debug-report-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date());

        try {
            Path path = minecraftServer.getFile("debug").toPath();
            Files.createDirectories(path);
            if (!SharedConstants.isDevelopment && f_08537210 != null) {
                Path path3 = path.resolve(string + ".zip");

                try (FileSystem fileSystem = f_08537210.newFileSystem(path3, ImmutableMap.of("create", "true"))) {
                    minecraftServer.m_26911041(fileSystem.getPath("/"));
                }
            } else {
                Path path2 = path.resolve(string);
                minecraftServer.m_26911041(path2);
            }

            commandSourceStack.sendSuccess(new TranslatableText("commands.debug.reportSaved", string), false);
            return 1;
        } catch (IOException iOException) {
            f_39911045.error("Failed to save debug dump", iOException);
            commandSourceStack.sendFailure(new TranslatableText("commands.debug.reportFailed"));
            return 0;
        }
    }
}

