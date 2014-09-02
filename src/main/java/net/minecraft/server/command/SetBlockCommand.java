package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class SetBlockCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "setblock";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.setblock.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 4) {
            throw new IncorrectUsageException("commands.setblock.usage");
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 0);
        BlockPos var3 = getBlockPos(var1, var2, 0, false);
        Block var4 = AbstractCommand.getBlock(var1, var2[3]);
        int var5 = 0;
        if (var2.length >= 5) {
            var5 = parseClampedInt(var2[4], 0, 15);
        }

        World var6 = var1.getWorld();
        if (!var6.blockExists(var3)) {
            throw new CommandException("commands.setblock.outOfWorld");
        }

        NbtCompound var7 = new NbtCompound();
        boolean var8 = false;
        if (var2.length >= 7 && var4.hasBlockEntity()) {
            String var9 = method_4635(var1, var2, 6).asUnformattedString();

            try {
                var7 = StringNbtReader.parse(var9);
                var8 = true;
            } catch (NbtException var12) {
                throw new CommandException("commands.setblock.tagError", var12.getMessage());
            }
        }

        if (var2.length >= 6) {
            if (var2[5].equals("destroy")) {
                var6.removeBlock(var3, true);
                if (var4 == Blocks.AIR) {
                    run(var1, this, "commands.setblock.success");
                    return;
                }
            } else if (var2[5].equals("keep") && !var6.isAir(var3)) {
                throw new CommandException("commands.setblock.noChange");
            }
        }

        BlockEntity var13 = var6.getBlockEntity(var3);
        if (var13 != null) {
            if (var13 instanceof Inventory) {
                ((Inventory)var13).clear();
            }

            var6.setBlockState(var3, Blocks.AIR.getDefaultState(), var4 == Blocks.AIR ? 2 : 4);
        }

        BlockState var10 = var4.stateFromData(var5);
        if (!var6.setBlockState(var3, var10, 2)) {
            throw new CommandException("commands.setblock.noChange");
        }

        if (var8) {
            BlockEntity var11 = var6.getBlockEntity(var3);
            if (var11 != null) {
                var7.putInt("x", var3.getX());
                var7.putInt("y", var3.getY());
                var7.putInt("z", var3.getZ());
                var11.fromNbt(var7);
            }
        }

        var6.updateNeighbors(var3, var10.getBlock());
        var1.method_10786(class_2599.AFFECTED_BLOCKS, 1);
        run(var1, this, "commands.setblock.success");
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length > 0 && var2.length <= 3) {
            return method_10707(var2, 0, var3);
        } else if (var2.length == 4) {
            return method_10708(var2, Block.REGISTRY.keySet());
        } else {
            return var2.length == 6 ? method_2894(var2, "replace", "destroy", "keep") : null;
        }
    }
}

