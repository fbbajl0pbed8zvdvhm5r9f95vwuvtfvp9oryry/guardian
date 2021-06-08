package net.minecraft.server.commands;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.TranslatableComponent;

public class WeatherCommand {
    private static final int DEFAULT_TIME = 6000;

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
            Commands.literal("weather")
                .requires(commandSourceStack -> commandSourceStack.hasPermission(2))
                .then(
                    Commands.literal("clear")
                        .executes(commandContext -> setClear(commandContext.getSource(), 6000))
                        .then(
                            Commands.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(
                                    commandContext -> setClear(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20)
                                )
                        )
                )
                .then(
                    Commands.literal("rain")
                        .executes(commandContext -> setRain(commandContext.getSource(), 6000))
                        .then(
                            Commands.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(
                                    commandContext -> setRain(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20)
                                )
                        )
                )
                .then(
                    Commands.literal("thunder")
                        .executes(commandContext -> setThunder(commandContext.getSource(), 6000))
                        .then(
                            Commands.argument("duration", IntegerArgumentType.integer(0, 1000000))
                                .executes(
                                    commandContext -> setThunder(commandContext.getSource(), IntegerArgumentType.getInteger(commandContext, "duration") * 20)
                                )
                        )
                )
        );
    }

    private static int setClear(CommandSourceStack source, int time) {
        source.getLevel().setWeatherParameters(time, 0, false, false);
        source.sendSuccess(new TranslatableComponent("commands.weather.set.clear"), true);
        return time;
    }

    private static int setRain(CommandSourceStack source, int time) {
        source.getLevel().setWeatherParameters(0, time, true, false);
        source.sendSuccess(new TranslatableComponent("commands.weather.set.rain"), true);
        return time;
    }

    private static int setThunder(CommandSourceStack source, int time) {
        source.getLevel().setWeatherParameters(0, time, true, true);
        source.sendSuccess(new TranslatableComponent("commands.weather.set.thunder"), true);
        return time;
    }
}

