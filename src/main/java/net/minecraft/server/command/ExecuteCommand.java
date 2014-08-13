package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.state.BlockState;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.handler.CommandHandler;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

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
        byte var11 = 4;
        if ("detect".equals(var2[4]) && var2.length > 10) {
            World var12 = var1.getCommandSourceWorld();
            double var13 = parseCoordinate(var4, var2[5], false);
            double var15 = parseCoordinate(var6, var2[6], false);
            double var17 = parseCoordinate(var8, var2[7], false);
            Block var19 = parseBlock(var1, var2[8]);
            int var20 = parseInt(var2[9], -1, 15);
            BlockPos var21 = new BlockPos(var13, var15, var17);
            BlockState var22 = var12.getBlockState(var21);
            if (var22.getBlock() != var19 || var20 >= 0 && var22.getBlock().getMetadataFromState(var22) != var20) {
                throw new CommandException("commands.execute.failed", "detect", var3.getName());
            }

            var11 = 10;
        }

        String var24 = parseString(var2, var11);
        CommandSource var25 = var1;
        ExecuteCommand__42526553 var14 = new ExecuteCommand__42526553(this, var3, var25, var10, var4, var6, var8);
        CommandHandler var26 = MinecraftServer.getInstance().getCommandHandler();

        try {
            int var16 = var26.run(var14, var24);
            if (var16 < 1) {
                throw new CommandException("commands.execute.allInvocationsFailed", var24);
            }
        } catch (Throwable var23) {
            throw new CommandException("commands.execute.failed", var24, var3.getName());
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return suggestMatching(var2, MinecraftServer.getInstance().getPlayerNames());
        } else if (var2.length > 1 && var2.length <= 4) {
            return suggestCoordinate(var2, 1, var3);
        } else if (var2.length > 5 && var2.length <= 8 && "detect".equals(var2[4])) {
            return suggestCoordinate(var2, 5, var3);
        } else {
            return var2.length == 9 && "detect".equals(var2[4]) ? suggestMatching(var2, Block.REGISTRY.keySet()) : null;
        }
    }

    @Override
    public boolean hasTargetSelectorAt(String[] var1, int var2) {
        return var2 == 0;
    }
}

