package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class BlockDataCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "blockdata";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.blockdata.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 4) {
            throw new IncorrectUsageException("commands.blockdata.usage");
        }

        var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, 0);
        BlockPos var3 = parseBlockPos(var1, var2, 0, false);
        World var4 = var1.getCommandSourceWorld();
        if (!var4.isChunkLoaded(var3)) {
            throw new CommandException("commands.blockdata.outOfWorld");
        }

        BlockEntity var5 = var4.getBlockEntity(var3);
        if (var5 == null) {
            throw new CommandException("commands.blockdata.notValid");
        }

        NbtCompound var6 = new NbtCompound();
        var5.writeNbt(var6);
        NbtCompound var7 = (NbtCompound)var6.copy();

        NbtCompound var8;
        try {
            var8 = SnbtParser.parse(parseText(var1, var2, 3).getString());
        } catch (NbtException var10) {
            throw new CommandException("commands.blockdata.tagError", var10.getMessage());
        }

        var6.merge(var8);
        var6.putInt("x", var3.getX());
        var6.putInt("y", var3.getY());
        var6.putInt("z", var3.getZ());
        if (var6.equals(var7)) {
            throw new CommandException("commands.blockdata.failed", var6.toString());
        }

        var5.readNbt(var6);
        var5.markDirty();
        var4.notifyBlockChanged(var3);
        var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, 1);
        sendSuccess(var1, this, "commands.blockdata.success", var6.toString());
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        return var2.length > 0 && var2.length <= 3 ? suggestCoordinate(var2, 0, var3) : null;
    }
}

