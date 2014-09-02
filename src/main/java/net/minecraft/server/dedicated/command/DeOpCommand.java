package net.minecraft.server.dedicated.command;

import com.mojang.authlib.GameProfile;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class DeOpCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "deop";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.deop.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getServer();
            GameProfile var4 = var3.getPlayerManager().getOpList().getOperatorPlayer(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.deop.failed", var2[0]);
            }

            var3.getPlayerManager().deop(var4);
            run(var1, this, "commands.deop.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.deop.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length == 1 ? method_2894(var2, MinecraftServer.getServer().getPlayerManager().getOpNames()) : null;
    }
}

