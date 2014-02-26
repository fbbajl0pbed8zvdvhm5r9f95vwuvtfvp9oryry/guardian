package net.minecraft.server.command;

import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;

public class ExecuteCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "execute";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.execute.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 5) {
            throw new IncorrectUsageException("commands.execute.usage");
        }

        Entity var3 = parseEntity(var1, var2[0], Entity.class);
        double var4 = parseCoordinate(var3.x, var2[1], false);
        double var6 = parseCoordinate(var3.y, var2[2], false);
        double var8 = parseCoordinate(var3.z, var2[3], false);
        BlockPos var10 = new BlockPos(var4, var6, var8);
        String var11 = parseString(var2, 4);
        CommandSource var12 = var1;
        ExecuteCommand__42526553 var13 = new ExecuteCommand__42526553(this, var3, var12, var10);
        CommandHandler var14 = MinecraftServer.getInstance().getCommandHandler();

        try {
            int var15 = var14.run(var13, var11);
            if (var15 < 1) {
                throw new CommandException("commands.execute.allInvocationsFailed", var11);
            }
        } catch (Throwable var16) {
            throw new CommandException("commands.execute.failed", var11, var3.getName());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 1 ? suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames()) : null;
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

