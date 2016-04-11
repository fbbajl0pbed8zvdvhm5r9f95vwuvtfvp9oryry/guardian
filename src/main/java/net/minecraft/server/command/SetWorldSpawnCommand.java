package net.minecraft.server.command;

import java.util.Collections;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class SetWorldSpawnCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setworldspawn";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource commandSource) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void run(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings) throws CommandException {
        BlockPos blockPos;
        if (strings.length == 0) {
            blockPos = asPlayer(commandSource).getCommandSourceBlockPos();
        } else {
            if (strings.length != 3 || commandSource.getCommandSourceWorld() == null) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            blockPos = parseBlockPos(commandSource, strings, 0, true);
        }

        commandSource.getCommandSourceWorld().setSpawnPoint(blockPos);
        minecraftServer.getPlayerManager().sendPacket(new SpawnPointS2CPacket(blockPos));
        sendSuccess(commandSource, this, "commands.setworldspawn.success", blockPos.getX(), blockPos.getY(), blockPos.getZ());
    }

    @Override
    public List<String> getSuggestions(MinecraftServer minecraftServer, CommandSource commandSource, String[] strings, @Nullable BlockPos blockPos) {
        return strings.length > 0 && strings.length <= 3 ? suggestCoordinate(strings, 0, blockPos) : Collections.emptyList();
    }
}

