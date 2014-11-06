package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.command.InvalidNumberException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TestForBlockCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "testforblock";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.testforblock.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 4) {
            throw new IncorrectUsageException("commands.testforblock.usage");
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 0);
        BlockPos var3 = getBlockPos(var1, var2, 0, false);
        Block var4 = Block.get(var2[3]);
        if (var4 == null) {
            throw new InvalidNumberException("commands.setblock.notFound", var2[3]);
        }

        int var5 = -1;
        if (var2.length >= 5) {
            var5 = parseClampedInt(var2[4], -1, 15);
        }

        World var6 = var1.getWorld();
        if (!var6.blockExists(var3)) {
            throw new CommandException("commands.testforblock.outOfWorld");
        }

        NbtCompound var7 = new NbtCompound();
        boolean var8 = false;
        if (var2.length >= 6 && var4.hasBlockEntity()) {
            String var9 = method_4635(var1, var2, 5).asUnformattedString();

            try {
                var7 = StringNbtReader.parse(var9);
                var8 = true;
            } catch (NbtException var13) {
                throw new CommandException("commands.setblock.tagError", var13.getMessage());
            }
        }

        BlockState var14 = var6.getBlockState(var3);
        Block var10 = var14.getBlock();
        if (var10 != var4) {
            throw new CommandException(
                "commands.testforblock.failed.tile", var3.getX(), var3.getY(), var3.getZ(), var10.getTranslatedName(), var4.getTranslatedName()
            );
        }

        if (var5 > -1) {
            int var11 = var14.getBlock().getData(var14);
            if (var11 != var5) {
                throw new CommandException("commands.testforblock.failed.data", var3.getX(), var3.getY(), var3.getZ(), var11, var5);
            }
        }

        if (var8) {
            BlockEntity var15 = var6.getBlockEntity(var3);
            if (var15 == null) {
                throw new CommandException("commands.testforblock.failed.tileEntity", var3.getX(), var3.getY(), var3.getZ());
            }

            NbtCompound var12 = new NbtCompound();
            var15.toNbt(var12);
            if (!NbtHelper.matches(var7, var12, true)) {
                throw new CommandException("commands.testforblock.failed.nbt", var3.getX(), var3.getY(), var3.getZ());
            }
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 1);
        run(var1, this, "commands.testforblock.success", var3.getX(), var3.getY(), var3.getZ());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length > 0 && var2.length <= 3) {
            return method_10707(var2, 0, var3);
        } else {
            return var2.length == 4 ? method_10708(var2, Block.REGISTRY.keySet()) : null;
        }
    }
}

