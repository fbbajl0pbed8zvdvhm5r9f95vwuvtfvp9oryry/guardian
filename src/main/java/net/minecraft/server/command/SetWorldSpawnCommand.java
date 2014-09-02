package net.minecraft.server.command;

import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.network.packet.s2c.play.PlayerSpawnPositionS2CPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class SetWorldSpawnCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "setworldspawn";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.setworldspawn.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        BlockPos var3;
        if (var2.length == 0) {
            var3 = getAsPlayer(var1).getBlockPos();
        } else {
            if (var2.length != 3 || var1.getWorld() == null) {
                throw new IncorrectUsageException("commands.setworldspawn.usage");
            }

            var3 = getBlockPos(var1, var2, 0, true);
        }

        var1.getWorld().setSpawnPos(var3);
        MinecraftServer.getServer().getPlayerManager().sendToAll(new PlayerSpawnPositionS2CPacket(var3));
        run(var1, this, "commands.setworldspawn.success", var3.getX(), var3.getY(), var3.getZ());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length > 0 && var2.length <= 3 ? method_10707(var2, 0, var3) : null;
    }
}

