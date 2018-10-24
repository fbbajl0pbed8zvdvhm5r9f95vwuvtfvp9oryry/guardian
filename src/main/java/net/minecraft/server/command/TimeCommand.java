package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.TranslatableText;
import net.minecraft.unmapped.C_42034298;

public class TimeCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("time")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("set")
                        .then(CommandManager.literal("day").executes(commandContext -> setTimeOfDay(commandContext.getSource(), 1000)))
                        .then(CommandManager.literal("noon").executes(commandContext -> setTimeOfDay(commandContext.getSource(), 6000)))
                        .then(CommandManager.literal("night").executes(commandContext -> setTimeOfDay(commandContext.getSource(), 13000)))
                        .then(CommandManager.literal("midnight").executes(commandContext -> setTimeOfDay(commandContext.getSource(), 18000)))
                        .then(
                            CommandManager.argument("time", C_42034298.m_29777087())
                                .executes(commandContext -> setTimeOfDay(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "time")))
                        )
                )
                .then(
                    CommandManager.literal("add")
                        .then(
                            CommandManager.argument("time", C_42034298.m_29777087())
                                .executes(commandContext -> addToTimeOfDay(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "time")))
                        )
                )
                .then(
                    CommandManager.literal("query")
                        .then(
                            CommandManager.literal("daytime")
                                .executes(commandContext -> queryTime(commandContext.getSource(), getTimeOfDay(commandContext.getSource().getWorld())))
                        )
                        .then(
                            CommandManager.literal("gametime")
                                .executes(
                                    commandContext -> queryTime(
                                        commandContext.getSource(), (int)(commandContext.getSource().getWorld().getTime() % 2147483647L)
                                    )
                                )
                        )
                        .then(
                            CommandManager.literal("day")
                                .executes(
                                    commandContext -> queryTime(
                                        commandContext.getSource(), (int)(commandContext.getSource().getWorld().getTimeOfDay() / 24000L % 2147483647L)
                                    )
                                )
                        )
                )
        );
    }

    private static int getTimeOfDay(ServerWorld serverWorld) {
        return (int)(serverWorld.getTimeOfDay() % 24000L);
    }

    private static int queryTime(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.sendSuccess(new TranslatableText("commands.time.query", i), false);
        return i;
    }

    public static int setTimeOfDay(CommandSourceStack commandSourceStack, int i) {
        for (ServerWorld serverWorld : commandSourceStack.getServer().getWorlds()) {
            serverWorld.setTimeOfDay(i);
        }

        commandSourceStack.sendSuccess(new TranslatableText("commands.time.set", i), true);
        return getTimeOfDay(commandSourceStack.getWorld());
    }

    public static int addToTimeOfDay(CommandSourceStack commandSourceStack, int i) {
        for (ServerWorld serverWorld : commandSourceStack.getServer().getWorlds()) {
            serverWorld.setTimeOfDay(serverWorld.getTimeOfDay() + i);
        }

        int j = getTimeOfDay(commandSourceStack.getWorld());
        commandSourceStack.sendSuccess(new TranslatableText("commands.time.set", j), true);
        return j;
    }
}

