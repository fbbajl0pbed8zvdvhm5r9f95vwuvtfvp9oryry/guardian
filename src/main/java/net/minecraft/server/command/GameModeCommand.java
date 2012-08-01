package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.PlayerNotFoundException;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.CommonI18n;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelInfo;

public class GameModeCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "gamemode";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.gamemode.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            GameMode var3 = this.method_3540(var1, var2[0]);
            PlayerEntity var4 = var2.length >= 2 ? this.method_3539(var2[1]) : method_2895(var1);
            var4.method_3170(var3);
            String var5 = CommonI18n.translate("gameMode." + var3.getGameModeName());
            if (var4 != var1) {
                method_2886(var1, 1, "commands.gamemode.success.other", var4.getTranslationKey(), var5);
            } else {
                method_2886(var1, 1, "commands.gamemode.success.self", var5);
            }
        } else {
            throw new IncorrectUsageException("commands.gamemode.usage");
        }
    }

    protected GameMode method_3540(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase(GameMode.SURVIVAL.getGameModeName()) || var2.equalsIgnoreCase("s")) {
            return GameMode.SURVIVAL;
        } else if (var2.equalsIgnoreCase(GameMode.CREATIVE.getGameModeName()) || var2.equalsIgnoreCase("c")) {
            return GameMode.CREATIVE;
        } else {
            return !var2.equalsIgnoreCase(GameMode.ADVENTURE.getGameModeName()) && !var2.equalsIgnoreCase("a")
                ? LevelInfo.method_3754(getClampedInt(var1, var2, 0, GameMode.values().length - 2))
                : GameMode.ADVENTURE;
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            return method_2894(var2, "survival", "creative", "adventure");
        } else {
            return var2.length == 2 ? method_2894(var2, this.method_3541()) : null;
        }
    }

    protected PlayerEntity method_3539(String var1) {
        ServerPlayerEntity var2 = MinecraftServer.getServer().getPlayerManager().getPlayer(var1);
        if (var2 == null) {
            throw new PlayerNotFoundException();
        } else {
            return var2;
        }
    }

    protected String[] method_3541() {
        return MinecraftServer.getServer().getPlayerNames();
    }
}

