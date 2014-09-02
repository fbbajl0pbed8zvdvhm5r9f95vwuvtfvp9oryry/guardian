package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.GameMode;
import net.minecraft.world.level.LevelInfo;

public class GameModeCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "gamemode";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.gamemode.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length <= 0) {
            throw new IncorrectUsageException("commands.gamemode.usage");
        }

        GameMode var3 = this.method_3540(var1, var2[0]);
        ServerPlayerEntity var4 = var2.length >= 2 ? getPlayer(var1, var2[1]) : getAsPlayer(var1);
        var4.method_3170(var3);
        var4.fallDistance = 0.0F;
        if (var1.getWorld().getGameRules().getBoolean("sendCommandFeedback")) {
            var4.sendMessage(new TranslatableText("gameMode.changed"));
        }

        TranslatableText var5 = new TranslatableText("gameMode." + var3.getGameModeName());
        if (var4 != var1) {
            run(var1, this, 1, "commands.gamemode.success.other", var4.getTranslationKey(), var5);
        } else {
            run(var1, this, 1, "commands.gamemode.success.self", var5);
        }
    }

    protected GameMode method_3540(CommandSource var1, String var2) {
        if (var2.equalsIgnoreCase(GameMode.SURVIVAL.getGameModeName()) || var2.equalsIgnoreCase("s")) {
            return GameMode.SURVIVAL;
        } else if (var2.equalsIgnoreCase(GameMode.CREATIVE.getGameModeName()) || var2.equalsIgnoreCase("c")) {
            return GameMode.CREATIVE;
        } else if (var2.equalsIgnoreCase(GameMode.ADVENTURE.getGameModeName()) || var2.equalsIgnoreCase("a")) {
            return GameMode.ADVENTURE;
        } else {
            return !var2.equalsIgnoreCase(GameMode.SPECTATOR.getGameModeName()) && !var2.equalsIgnoreCase("sp")
                ? LevelInfo.method_3754(parseClampedInt(var2, 0, GameMode.values().length - 2))
                : GameMode.SPECTATOR;
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, "survival", "creative", "adventure", "spectator");
        } else {
            return var2.length == 2 ? method_2894(var2, this.method_3541()) : null;
        }
    }

    protected String[] method_3541() {
        return MinecraftServer.getServer().getPlayerNames();
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 1;
    }
}

