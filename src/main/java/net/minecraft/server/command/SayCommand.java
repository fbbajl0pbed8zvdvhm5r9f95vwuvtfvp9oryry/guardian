package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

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
            Text var3 = method_8406(var1, var2, 0, true);
            MinecraftServer.getServer().getPlayerManager().sendToAll(new TranslatableText("chat.type.announcement", var1.getName(), var3));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerNames()) : null;
    }
}

