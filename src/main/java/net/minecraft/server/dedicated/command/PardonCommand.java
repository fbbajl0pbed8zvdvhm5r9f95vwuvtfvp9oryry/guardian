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
        return var1.translate("commands.unban.usage");
    }

    @Override
    public boolean isAccessible(CommandSource var1) {
        return MinecraftServer.getServer().getPlayerManager().getBannedIps().isEnabled() && super.isAccessible(var1);
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.getServer().getPlayerManager().getBannedIps().remove(var2[0]);
            method_2890(var1, "commands.unban.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.unban.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length == 1 ? method_2893(var2, MinecraftServer.getServer().getPlayerManager().getBannedIps().getEntries().keySet()) : null;
    }
}

