package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.ChatMessage;

public class MeCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "me";
    }

    @Override
    public int getPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.me.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length > 0) {
            String var3 = method_4636(var1, var2, 0, var1.canUseCommand(1, "me"));
            MinecraftServer.getServer().getPlayerManager().method_6061(ChatMessage.createTranslateMessage("chat.type.emote", var1.getUsername(), var3));
        } else {
            throw new IncorrectUsageException("commands.me.usage");
        }
    }

    @Override
    public List method_3276(CommandSource var1, String[] var2) {
        return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
    }
}

