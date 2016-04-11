package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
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
    public String getUsage(CommandSource commandSource) {
        return "commands.say.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length > 0 && strings[0].length() > 0) {
            Text text = parseText(commandSource, strings, 0, true);
            minecraftServer.getPlayerManager().sendSystemMessage(new TranslatableText("chat.type.announcement", commandSource.getDisplayName(), text));
        } else {
            throw new IncorrectUsageException("commands.say.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length >= 1 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }
}

