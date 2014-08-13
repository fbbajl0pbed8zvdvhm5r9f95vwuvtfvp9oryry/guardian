package net.minecraft.server.command;

import java.util.List;
import net.minecraft.network.packet.s2c.play.SpawnPointS2CPacket;
import net.minecraft.server.MinecraftServer;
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
    public String getUsage(CommandSource var1) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        BlockPos var3;
        if (var2.length == 0) {
            var3 = asPlayer(var1).getCommandSourceBlockPos();
        } else {
            if (var2.length != 3 || var1.getCommandSourceWorld() == null) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            var3 = parseBlockPos(var1, var2, 0, true);
        }

        var1.getCommandSourceWorld().setSpawnPoint(var3);
        MinecraftServer.getInstance().getPlayerManager().sendPacket(new SpawnPointS2CPacket(var3));
        sendSuccess(var1, this, "commands.setworldspawn.success", var3.getX(), var3.getY(), var3.getZ());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length > 0 && var2.length <= 3 ? suggestCoordinate(var2, 0, var3) : null;
    }
}

