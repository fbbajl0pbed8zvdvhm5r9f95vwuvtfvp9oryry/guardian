package net.minecraft.server.command;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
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
        if (var2.length >= 4) {
            BlockPos var3 = parseBlockPos(var1, var2, 0);
            World var4 = var1.getCommandSourceWorld();
            if (!var4.isChunkLoaded(var3)) {
                throw new CommandException("commands.blockdata.outOfWorld");
            }

            BlockEntity var5 = var4.getBlockEntity(var3);
            NbtCompound var6 = new NbtCompound();
            if (var5 == null) {
                throw new CommandException("commands.blockdata.notValid");
            }

            var5.writeNbt(var6);

            NbtCompound var7;
            try {
                NbtElement var8 = SnbtParser.parse(parseText(var1, var2, 3).getString());
                if (!(var8 instanceof NbtCompound)) {
                    throw new CommandException("commands.blockdata.tagError", "Not a valid tag");
                }

                var7 = (NbtCompound)var8;
            } catch (NbtException var9) {
                throw new CommandException("commands.blockdata.tagError", var9.getMessage());
            }

            var6.merge(var7);
            var6.putInt("x", var3.getX());
            var6.putInt("y", var3.getY());
            var6.putInt("z", var3.getZ());
            var5.readNbt(var6);
            sendSuccess(var1, "commands.blockdata.success", var6.toString());
        } else {
            throw new IncorrectUsageException("commands.blockdata.usage");
        }
    }
}

