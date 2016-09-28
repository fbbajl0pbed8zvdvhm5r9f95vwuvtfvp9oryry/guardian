package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.text.TranslatableText;
import net.minecraft.util.math.BlockPos;

public class LocateCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "locate";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.locate.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length != 1) {
            throw new IncorrectUsageException("commands.locate.usage");
        }

        String string = strings[0];
        BlockPos blockPos = commandSource.getCommandSourceWorld().findNearestStructure(string, commandSource.getCommandSourceBlockPos(), false);
        if (blockPos != null) {
            commandSource.sendMessage(new TranslatableText("commands.locate.success", string, blockPos.getX(), blockPos.getZ()));
        } else {
            throw new CommandException("commands.locate.failure", string);
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1
            ? suggestMatching(strings, "Stronghold", "Monument", "Village", "Mansion", "EndCity", "Fortress", "Temple", "Mineshaft")
            : Collections.emptyList();
    }
}

