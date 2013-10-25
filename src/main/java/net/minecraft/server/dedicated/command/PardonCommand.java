package net.minecraft.server.dedicated.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;

public class PardonCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "pardon";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.unban.usage";
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().getPlayerManager().method_8233().method_22390() && super.isAccessible(var1);
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.getServer().getPlayerManager().method_8233().method_22391(var2[0]);
            method_2890(var1, "commands.unban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.unban.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2893(var2, MinecraftServer.getServer().getPlayerManager().method_8233().method_22393().keySet()) : null;
    }
}

