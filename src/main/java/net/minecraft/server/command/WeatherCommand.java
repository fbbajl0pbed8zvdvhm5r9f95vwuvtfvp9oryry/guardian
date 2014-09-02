package net.minecraft.server.command;

import java.util.List;
import java.util.Random;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.level.LevelProperties;

public class WeatherCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "weather";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.weather.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length >= 1 && var2.length <= 2) {
            int var3 = (300 + new Random().nextInt(600)) * 20;
            if (var2.length >= 2) {
                var3 = parseClampedInt(var2[1], 1, 1000000) * 20;
            }

            ServerWorld var4 = MinecraftServer.getServer().worlds[0];
            LevelProperties var5 = var4.getLevelProperties();
            if ("clear".equalsIgnoreCase(var2[0])) {
                var5.setClearWeatherTime(var3);
                var5.setRainTime(0);
                var5.setThunderTime(0);
                var5.setRaining(false);
                var5.setThundering(false);
                run(var1, this, "commands.weather.clear");
            } else if ("rain".equalsIgnoreCase(var2[0])) {
                var5.setClearWeatherTime(0);
                var5.setRainTime(var3);
                var5.setThunderTime(var3);
                var5.setRaining(true);
                var5.setThundering(false);
                run(var1, this, "commands.weather.rain");
            } else {
                if (!"thunder".equalsIgnoreCase(var2[0])) {
                    throw new IncorrectUsageException("commands.weather.usage");
                }

                var5.setClearWeatherTime(0);
                var5.setRainTime(var3);
                var5.setThunderTime(var3);
                var5.setRaining(true);
                var5.setThundering(true);
                run(var1, this, "commands.weather.thunder");
            }
        } else {
            throw new IncorrectUsageException("commands.weather.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, "clear", "rain", "thunder") : null;
    }
}

