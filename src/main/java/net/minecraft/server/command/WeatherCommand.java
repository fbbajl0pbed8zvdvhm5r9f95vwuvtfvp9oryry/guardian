package net.minecraft.server.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.server.command.handler.CommandManager;
import net.minecraft.server.command.source.CommandSourceStack;
import net.minecraft.text.TranslatableText;

public class WeatherCommand {
    public static void register(CommandDispatcher<CommandSourceStack> commandDispatcher) {
        commandDispatcher.register(
            CommandManager.literal("weather")
                .requires(commandSourceStack -> commandSourceStack.hasPermissions(2))
                .then(
                    CommandManager.literal("clear")
                        .executes(commandContext -> clear(commandContext.getSource(), 6000))
                        .then(
                            CommandManager.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(commandContext -> clear(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20))
                        )
                )
                .then(
                    CommandManager.literal("rain")
                        .executes(commandContext -> rain(commandContext.getSource(), 6000))
                        .then(
                            CommandManager.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(commandContext -> rain(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20))
                        )
                )
                .then(
                    CommandManager.literal("thunder")
                        .executes(commandContext -> thunder(commandContext.getSource(), 6000))
                        .then(
                            CommandManager.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(
                                    commandContext -> thunder(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20)
                                )
                        )
                )
        );
    }

    private static int clear(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.getWorld().getData().setClearWeatherTime(i);
        commandSourceStack.getWorld().getData().setRainTime(0);
        commandSourceStack.getWorld().getData().setThunderTime(0);
        commandSourceStack.getWorld().getData().setRaining(false);
        commandSourceStack.getWorld().getData().setThundering(false);
        commandSourceStack.sendSuccess(new TranslatableText("commands.weather.set.clear"), true);
        return i;
    }

    private static int rain(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.getWorld().getData().setClearWeatherTime(0);
        commandSourceStack.getWorld().getData().setRainTime(i);
        commandSourceStack.getWorld().getData().setThunderTime(i);
        commandSourceStack.getWorld().getData().setRaining(true);
        commandSourceStack.getWorld().getData().setThundering(false);
        commandSourceStack.sendSuccess(new TranslatableText("commands.weather.set.rain"), true);
        return i;
    }

    private static int thunder(CommandSourceStack commandSourceStack, int i) {
        commandSourceStack.getWorld().getData().setClearWeatherTime(0);
        commandSourceStack.getWorld().getData().setRainTime(i);
        commandSourceStack.getWorld().getData().setThunderTime(i);
        commandSourceStack.getWorld().getData().setRaining(true);
        commandSourceStack.getWorld().getData().setThundering(true);
        commandSourceStack.sendSuccess(new TranslatableText("commands.weather.set.thunder"), true);
        return i;
    }
}

