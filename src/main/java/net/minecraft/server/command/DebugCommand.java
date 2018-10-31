package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.SimpleCommandExceptionType;
import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_8039257;
import net.minecraft.unmapped.C_8440064;
import net.minecraft.util.math.MathHelper;

public class DebugCommand {
    private static final SimpleCommandExceptionType NOT_RUNNING_EXCEPTION = new SimpleCommandExceptionType(new TranslatableText("commands.debug.notRunning"));
    private static final SimpleCommandExceptionType ALREADY_RUNNING_EXCEPTION = new SimpleCommandExceptionType(
        new TranslatableText("commands.debug.alreadyRunning")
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
        C_8039257 c_8039257 = minecraftServer.m_4376266();
        if (c_8039257.m_0552333().m_8879437()) {
            throw ALREADY_RUNNING_EXCEPTION.create();
        }

        minecraftServer.enableProfiling();
        commandSourceStack.sendSuccess(new TranslatableText("commands.debug.started", "Started the debug profiler. Type '/debug stop' to stop it."), true);
        return 0;
    }

    private static int stop(CommandSourceStack commandSourceStack) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        C_8039257 c_8039257 = minecraftServer.m_4376266();
        if (!c_8039257.m_0552333().m_8879437()) {
            throw NOT_RUNNING_EXCEPTION.create();
        }

        C_8440064 c_8440064 = c_8039257.m_0552333().m_6977735();
        File file = new File(minecraftServer.getFile("debug"), "profile-results-" + new SimpleDateFormat("yyyy-MM-dd_HH.mm.ss").format(new Date()) + ".txt");
        c_8440064.m_7482084(file);
        float f = (float)c_8440064.m_8573415() / 1.0E9F;
        float g = c_8440064.m_5516881() / f;
        commandSourceStack.sendSuccess(
            new TranslatableText("commands.debug.stopped", String.format(Locale.ROOT, "%.2f", f), c_8440064.m_5516881(), String.format("%.2f", g)), true
        );
        return MathHelper.floor(g);
    }
}

