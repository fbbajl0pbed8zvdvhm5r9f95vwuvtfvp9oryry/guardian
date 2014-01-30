package net.minecraft.server.dedicated.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;

public class OpCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "op";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 3;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.op.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length == 1 && var2[0].length() > 0) {
            MinecraftServer.getInstance().getPlayerManager().addOp(var2[0]);
            sendSuccess(var1, this, "commands.op.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.op.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 1) {
            String var3 = var2[var2.length - 1];
            ArrayList var4 = Lists.newArrayList();

            for (String var8 : MinecraftServer.getInstance().getPlayerNames()) {
                if (!MinecraftServer.getInstance().getPlayerManager().isOp(var8) && doesStringStartWith(var3, var8)) {
                    var4.add(var8);
                }
            }

            return var4;
        } else {
            return null;
        }
    }
}

