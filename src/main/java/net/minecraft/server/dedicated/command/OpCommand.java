package net.minecraft.server.dedicated.command;

import com.google.common.collect.Lists;
import com.mojang.authlib.GameProfile;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.AbstractCommand;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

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
            MinecraftServer var3 = MinecraftServer.getInstance();
            GameProfile var4 = var3.getGameProfileCache().get(var2[0]);
            if (var4 == null) {
                throw new CommandException("commands.op.failed", var2[0]);
            }

            var3.getPlayerManager().addOp(var4);
            sendSuccess(var1, this, "commands.op.success", var2[0]);
        } else {
            throw new IncorrectUsageException("commands.op.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            String var4 = var2[var2.length - 1];
            ArrayList var5 = Lists.newArrayList();

            for (GameProfile var9 : MinecraftServer.getInstance().getGameProfiles()) {
                if (!MinecraftServer.getInstance().getPlayerManager().isOp(var9) && doesStringStartWith(var4, var9.getName())) {
                    var5.add(var9.getName());
                }
            }

            return var5;
        } else {
            return null;
        }
    }
}

