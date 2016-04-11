package net.minecraft.server.command;

import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.Text;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class MeCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "me";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 0;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.me.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length <= 0) {
            throw new IncorrectUsageException("commands.me.usage");
        }

        Text text = parseText(commandSource, strings, 0, !(commandSource instanceof PlayerEntity));
        minecraftServer.getPlayerManager().sendSystemMessage(new TranslatableText("chat.type.emote", commandSource.getDisplayName(), text));
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return suggestMatching(strings, minecraftServer.getPlayerNames());
    }
}

