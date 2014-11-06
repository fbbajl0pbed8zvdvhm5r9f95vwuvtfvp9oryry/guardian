package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_4691;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.entity.Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class ExecuteCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "execute";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.execute.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 5) {
            throw new IncorrectUsageException("commands.execute.usage");
        }

        Entity var3 = getEntity(var1, var2[0], Entity.class);
        double var4 = parseDouble(var3.x, var2[1], false);
        double var6 = parseDouble(var3.y, var2[2], false);
        double var8 = parseDouble(var3.z, var2[3], false);
        BlockPos var10 = new BlockPos(var4, var6, var8);
        byte var11 = 4;
        if ("detect".equals(var2[4]) && var2.length > 10) {
            World var12 = var3.getWorld();
            double var13 = parseDouble(var4, var2[5], false);
            double var15 = parseDouble(var6, var2[6], false);
            double var17 = parseDouble(var8, var2[7], false);
            Block var19 = getBlock(var1, var2[8]);
            int var20 = parseClampedInt(var2[9], -1, 15);
            BlockPos var21 = new BlockPos(var13, var15, var17);
            BlockState var22 = var12.getBlockState(var21);
            if (var22.getBlock() != var19 || var20 >= 0 && var22.getBlock().getData(var22) != var20) {
                throw new CommandException("commands.execute.failed", "detect", var3.getTranslationKey());
            }

            var11 = 10;
        }

        String var24 = method_10706(var2, var11);
        CommandSource var25 = var1;
        class_4691 var14 = new class_4691(this, var3, var25, var10, var4, var6, var8);
        CommandRegistryProvider var26 = MinecraftServer.getServer().getCommandManager();

        try {
            int var16 = var26.execute(var14, var24);
            if (var16 < 1) {
                throw new CommandException("commands.execute.allInvocationsFailed", var24);
            }
        } catch (Throwable var23) {
            throw new CommandException("commands.execute.failed", var24, var3.getTranslationKey());
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length == 1) {
            return method_2894(var2, MinecraftServer.getServer().getPlayerNames());
        } else if (var2.length > 1 && var2.length <= 4) {
            return method_10707(var2, 1, var3);
        } else if (var2.length > 5 && var2.length <= 8 && "detect".equals(var2[4])) {
            return method_10707(var2, 5, var3);
        } else {
            return var2.length == 9 && "detect".equals(var2[4]) ? method_10708(var2, Block.REGISTRY.keySet()) : null;
        }
    }

    @Override
    public boolean isUsernameAtIndex(String[] var1, int var2) {
        return var2 == 0;
    }
}

