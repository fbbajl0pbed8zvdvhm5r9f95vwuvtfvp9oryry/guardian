package net.minecraft.server.command;

import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class SayCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "say";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 1;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.say.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length > 0 && var2[0].length() > 0) {
            Text var3 = parseText(var1, var2, 0, true);
            MinecraftServer.getInstance().getPlayerManager().sendSystemMessage(new TranslatableText("chat.type.announcement", var1.getDisplayName(), var3));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length >= 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }
}

