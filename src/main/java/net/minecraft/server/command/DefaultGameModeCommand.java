package net.minecraft.server.command;

import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.CommonI18n;
import net.minecraft.world.GameMode;

public class DefaultGameModeCommand extends GameModeCommand {
    @Override
    public String getCommandName() {
        return "defaultgamemode";
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return var1.translate("commands.defaultgamemode.usage");
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            GameMode var3 = this.method_3540(var1, var2[0]);
            this.method_3461(var3);
            String var4 = CommonI18n.translate("gameMode." + var3.getGameModeName());
            method_2890(var1, "commands.defaultgamemode.success", var4);
        } else {
            throw new IncorrectUsageException("commands.defaultgamemode.usage");
        }
    }

    protected void method_3461(GameMode var1) {
        MinecraftServer.getServer().method_2999(var1);
    }
}

