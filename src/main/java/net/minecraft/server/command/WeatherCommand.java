package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import java.util.Random;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldData;

public class WeatherCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "weather";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.weather.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length >= 1 && strings.length <= 2) {
            int i = (300 + new Random().nextInt(600)) * 20;
            if (strings.length >= 2) {
                i = parseInt(strings[1], 1, 1000000) * 20;
            }

            World world = minecraftServer.worlds[0];
            WorldData worldData = world.getData();
            if ("clear".equalsIgnoreCase(strings[0])) {
                worldData.setClearWeatherTime(i);
                worldData.setRainTime(0);
                worldData.setThunderTime(0);
                worldData.setRaining(false);
                worldData.setThundering(false);
                sendSuccess(commandSource, this, "commands.weather.clear");
            } else if ("rain".equalsIgnoreCase(strings[0])) {
                worldData.setClearWeatherTime(0);
                worldData.setRainTime(i);
                worldData.setThunderTime(i);
                worldData.setRaining(true);
                worldData.setThundering(false);
                sendSuccess(commandSource, this, "commands.weather.rain");
            } else {
                if (!"thunder".equalsIgnoreCase(strings[0])) {
                    throw new IncorrectUsageException("commands.weather.usage");
                }

                worldData.setClearWeatherTime(0);
                worldData.setRainTime(i);
                worldData.setThunderTime(i);
                worldData.setRaining(true);
                worldData.setThundering(true);
                sendSuccess(commandSource, this, "commands.weather.thunder");
            }
        } else {
            throw new IncorrectUsageException("commands.weather.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, "clear", "rain", "thunder") : Collections.emptyList();
    }
}

