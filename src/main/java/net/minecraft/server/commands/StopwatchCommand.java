package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.exceptions.DynamicCommandExceptionType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Stopwatch;
import net.minecraft.world.Stopwatches;

public class StopwatchCommand {
    private static final DynamicCommandExceptionType ERROR_ALREADY_EXISTS = new DynamicCommandExceptionType(
        object -> Component.translatableEscape("commands.stopwatch.already_exists", object)
    );
    public static final DynamicCommandExceptionType ERROR_DOES_NOT_EXIST = new DynamicCommandExceptionType(
        object -> Component.translatableEscape("commands.stopwatch.does_not_exist", object)
    );
    public static final SuggestionProvider<CommandSourceStack> SUGGEST_STOPWATCHES = (commandContext, suggestionsBuilder) -> SharedSuggestionProvider.suggestResource(
        commandContext.getSource().getServer().getStopwatches().ids(), suggestionsBuilder
    );

    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            Commands.literal("stopwatch")
                .requires(Commands.hasPermission(Commands.LEVEL_GAMEMASTERS))
                .then(
                    Commands.literal("create")
                        .then(
                            Commands.argument("id", ResourceLocationArgument.id())
                                .suggests(SUGGEST_STOPWATCHES)
                                .executes(commandContext -> createStopwatch(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "id")))
                        )
                )
                .then(
                    Commands.literal("query")
                        .then(
                            Commands.argument("id", ResourceLocationArgument.id())
                                .suggests(SUGGEST_STOPWATCHES)
                                .then(
                                    Commands.argument("scale", DoubleArgumentType.doubleArg())
                                        .executes(
                                            commandContext -> queryStopwatch(
                                                commandContext.getSource(),
                                                ResourceLocationArgument.getId(commandContext, "id"),
                                                DoubleArgumentType.getDouble(commandContext, "scale")
                                            )
                                        )
                                )
                                .executes(
                                    commandContext -> queryStopwatch(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "id"), 1.0)
                                )
                        )
                )
                .then(
                    Commands.literal("restart")
                        .then(
                            Commands.argument("id", ResourceLocationArgument.id())
                                .suggests(SUGGEST_STOPWATCHES)
                                .executes(commandContext -> restartStopwatch(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "id")))
                        )
                )
                .then(
                    Commands.literal("remove")
                        .then(
                            Commands.argument("id", ResourceLocationArgument.id())
                                .suggests(SUGGEST_STOPWATCHES)
                                .executes(commandContext -> removeStopwatch(commandContext.getSource(), ResourceLocationArgument.getId(commandContext, "id")))
                        )
                )
        );
    }

    private static int createStopwatch(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Stopwatches stopwatches = minecraftServer.getStopwatches();
        Stopwatch stopwatch = new Stopwatch(Stopwatches.currentTime());
        if (!stopwatches.add(resourceLocation, stopwatch)) {
            throw ERROR_ALREADY_EXISTS.create(resourceLocation);
        }

        commandSourceStack.sendSuccess(() -> Component.translatable("commands.stopwatch.create.success", Component.translationArg(resourceLocation)), true);
        return 1;
    }

    private static int queryStopwatch(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation, double d) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Stopwatches stopwatches = minecraftServer.getStopwatches();
        Stopwatch stopwatch = stopwatches.get(resourceLocation);
        if (stopwatch == null) {
            throw ERROR_DOES_NOT_EXIST.create(resourceLocation);
        }

        long l = Stopwatches.currentTime();
        double e = stopwatch.elapsedSeconds(l);
        commandSourceStack.sendSuccess(() -> Component.translatable("commands.stopwatch.query", Component.translationArg(resourceLocation), e), true);
        return (int)(e * d);
    }

    private static int restartStopwatch(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Stopwatches stopwatches = minecraftServer.getStopwatches();
        if (!stopwatches.update(resourceLocation, stopwatch -> new Stopwatch(Stopwatches.currentTime()))) {
            throw ERROR_DOES_NOT_EXIST.create(resourceLocation);
        }

        commandSourceStack.sendSuccess(() -> Component.translatable("commands.stopwatch.restart.success", Component.translationArg(resourceLocation)), true);
        return 1;
    }

    private static int removeStopwatch(CommandSourceStack commandSourceStack, ResourceLocation resourceLocation) throws CommandSyntaxException {
        MinecraftServer minecraftServer = commandSourceStack.getServer();
        Stopwatches stopwatches = minecraftServer.getStopwatches();
        if (!stopwatches.remove(resourceLocation)) {
            throw ERROR_DOES_NOT_EXIST.create(resourceLocation);
        }

        commandSourceStack.sendSuccess(() -> Component.translatable("commands.stopwatch.remove.success", Component.translationArg(resourceLocation)), true);
        return 1;
    }
}

