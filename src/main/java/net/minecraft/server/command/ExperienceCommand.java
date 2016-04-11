package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class ExperienceCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "xp";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.xp.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length <= 0) {
            throw new IncorrectUsageException("commands.xp.usage");
        }

        String string = strings[0];
        boolean bl = string.endsWith("l") || string.endsWith("L");
        if (bl && string.length() > 1) {
            string = string.substring(0, string.length() - 1);
        }

        int i = parseInt(string);
        boolean bl2 = i < 0;
        if (bl2) {
            i *= -1;
        }

        PlayerEntity playerEntity = strings.length > 1 ? parsePlayer(minecraftServer, commandSource, strings[1]) : asPlayer(commandSource);
        if (bl) {
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, playerEntity.xpLevel);
            if (bl2) {
                playerEntity.addXp(-i);
                sendSuccess(commandSource, this, "commands.xp.success.negative.levels", i, playerEntity.getName());
            } else {
                playerEntity.addXp(i);
                sendSuccess(commandSource, this, "commands.xp.success.levels", i, playerEntity.getName());
            }
        } else {
            commandSource.addResult(CommandResults.Type.QUERY_RESULT, playerEntity.xp);
            if (bl2) {
                throw new CommandException("commands.xp.failure.widthdrawXp");
            }

            playerEntity.increaseXp(i);
            sendSuccess(commandSource, this, "commands.xp.success", i, playerEntity.getName());
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 2 ? suggestMatching(strings, minecraftServer.getPlayerNames()) : Collections.emptyList();
    }

    @Override
    public boolean hasTargetSelectorAt(String[] strings, int i) {
        return i == 1;
    }
}

