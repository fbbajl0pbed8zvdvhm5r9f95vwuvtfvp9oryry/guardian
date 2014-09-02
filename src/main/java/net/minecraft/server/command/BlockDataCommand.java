package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.StringNbtReader;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockDataCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "blockdata";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.blockdata.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 4) {
            throw new IncorrectUsageException("commands.blockdata.usage");
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 0);
        BlockPos var3 = getBlockPos(var1, var2, 0, false);
        World var4 = var1.getWorld();
        if (!var4.blockExists(var3)) {
            throw new CommandException("commands.blockdata.outOfWorld");
        }

        BlockEntity var5 = var4.getBlockEntity(var3);
        if (var5 == null) {
            throw new CommandException("commands.blockdata.notValid");
        }

        NbtCompound var6 = new NbtCompound();
        var5.toNbt(var6);
        NbtCompound var7 = (NbtCompound)var6.copy();

        NbtCompound var8;
        try {
            var8 = StringNbtReader.parse(method_4635(var1, var2, 3).asUnformattedString());
        } catch (NbtException var10) {
            throw new CommandException("commands.blockdata.tagError", var10.getMessage());
        }

        var6.copyFrom(var8);
        var6.putInt("x", var3.getX());
        var6.putInt("y", var3.getY());
        var6.putInt("z", var3.getZ());
        if (var6.equals(var7)) {
            throw new CommandException("commands.blockdata.failed", var6.toString());
        }

        var5.fromNbt(var6);
        var5.markDirty();
        var4.onBlockUpdate(var3);
        var1.method_10786(class_2599.AFFECTED_BLOCKS, 1);
        run(var1, this, "commands.blockdata.success", var6.toString());
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length > 0 && var2.length <= 3 ? method_10707(var2, 0, var3) : null;
    }
}

