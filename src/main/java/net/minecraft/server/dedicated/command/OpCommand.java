package net.minecraft.server.dedicated.command;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;

public class OpCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "op";
    }

    @Override
    public int getPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.op.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer var3 = MinecraftServer.getServer();
            GameProfile var4 = var3.getUserCache().findByName(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.op.failed", var2[0]);
            }

            var3.getPlayerManager().op(var4);
            run(var1, this, "commands.op.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.op.usage");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            String var4 = var2[var2.length - 1];
            ArrayList var5 = Lists.newArrayList();

            for (GameProfile var9 : MinecraftServer.getServer().getProfiles()) {
                if (!MinecraftServer.getServer().getPlayerManager().isOperator(var9) && method_2883(var4, var9.getName())) {
                    var5.add(var9.getName());
                }
            }

            return var5;
        } else {
            return null;
        }
    }
}

