package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class DeOpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "deop";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.deop.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        if (strings.length == 1 && strings[0].length() > 0) {
            GameProfile gameProfile = minecraftServer.getPlayerManager().getOps().getProfile(strings[0]);
            if (gameProfile == null) {
                throw new CommandException("commands.deop.failed", strings[0]);
            }

            minecraftServer.getPlayerManager().removeOp(gameProfile);
            sendSuccess(commandSource, this, "commands.deop.success", strings[0]);
        } else {
            throw new IncorrectUsageException("commands.deop.usage");
        }
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length == 1 ? suggestMatching(strings, minecraftServer.getPlayerManager().getOpNames()) : Collections.emptyList();
    }
}

