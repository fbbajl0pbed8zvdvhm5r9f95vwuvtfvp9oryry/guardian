package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;

public class SayCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "say";
    }

    @Override
    public int getPermissionLevel() {
        return 1;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.say.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 0) {
            String var3 = method_4636(var1, var2, 0, true);
            MinecraftServer.getServer().getPlayerManager().method_6061(ChatMessage.createTranslateMessage("chat.type.announcement", var1.getUsername(), var3));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

