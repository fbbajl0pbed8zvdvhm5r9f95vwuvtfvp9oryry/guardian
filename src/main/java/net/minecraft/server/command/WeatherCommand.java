package net.minecraft.server.command;

import java.util.List;
import java.util.Random;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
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
    public String getUsage(CommandSource var1) {
        return "commands.weather.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2.length <= 2) {
            int var3 = (300 + new Random().nextInt(600)) * 20;
            if (var2.length >= 2) {
                var3 = parseInt(var2[1], 1, 1000000) * 20;
            }

            ServerWorld var4 = MinecraftServer.getInstance().worlds[0];
            WorldData var5 = var4.getData();
            if ("clear".equalsIgnoreCase(var2[0])) {
                var5.setClearWeatherTime(var3);
                var5.setRainTime(0);
                var5.setThunderTime(0);
                var5.setRaining(false);
                var5.setThundering(false);
                sendSuccess(var1, this, "commands.weather.clear");
            } else if ("rain".equalsIgnoreCase(var2[0])) {
                var5.setClearWeatherTime(0);
                var5.setRainTime(var3);
                var5.setThunderTime(var3);
                var5.setRaining(true);
                var5.setThundering(false);
                sendSuccess(var1, this, "commands.weather.rain");
            } else {
                if (!"thunder".equalsIgnoreCase(var2[0])) {
                    throw new IncorrectUsageException("commands.weather.usage");
                }

                var5.setClearWeatherTime(0);
                var5.setRainTime(var3);
                var5.setThunderTime(var3);
                var5.setRaining(true);
                var5.setThundering(true);
                sendSuccess(var1, this, "commands.weather.thunder");
            }
        } else {
            throw new IncorrectUsageException("commands.weather.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? suggestMatching(var2, "clear", "rain", "thunder") : null;
    }
}

