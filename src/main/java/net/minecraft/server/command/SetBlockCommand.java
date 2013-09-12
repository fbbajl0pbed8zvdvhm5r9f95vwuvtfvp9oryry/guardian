package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.exception.InvalidNumberException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.world.World;

public class SetBlockCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "setblock";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.setblock.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 4) {
            int var3 = var1.getCommandSourceBlockPos().x;
            int var4 = var1.getCommandSourceBlockPos().y;
            int var5 = var1.getCommandSourceBlockPos().z;
            var3 = (int)parseCoordinate(var1, var3, var2[0]);
            var4 = (int)parseCoordinate(var1, var4, var2[1]);
            var5 = (int)parseCoordinate(var1, var5, var2[2]);
            Block var6 = Block.byKey(var2[3]);
            if (var6 == null && !"minecraft:air".equalsIgnoreCase(var2[3]) && !"air".equalsIgnoreCase(var2[3]) && !"0".equals(var2[3])) {
                throw new InvalidNumberException("commands.setblock.notFound", var2[3]);
            }

            int var7 = 0;
            if (var2.length >= 5) {
                var7 = parseInt(var1, var2[4], 0, 15);
            }

            World var8 = var1.getCommandSourceWorld();
            if (!var8.isChunkLoaded(var3, var4, var5)) {
                throw new CommandException("commands.setblock.outOfWorld");
            }

            NbtCompound var9 = new NbtCompound();
            boolean var10 = false;
            if (var2.length >= 7 && var6 != null && var6.hasBlockEntity()) {
                String var11 = parseText(var1, var2, 6).getString();

                try {
                    NbtElement var12 = SnbtParser.parse(var11);
                    if (!(var12 instanceof NbtCompound)) {
                        throw new CommandException("commands.setblock.tagError", "Not a valid tag");
                    }

                    var9 = (NbtCompound)var12;
                    var10 = true;
                } catch (NbtException var13) {
                    throw new CommandException("commands.setblock.tagError", var13.getMessage());
                }
            }

            if (var2.length >= 6) {
                if (var2[5].equals("destroy")) {
                    var8.breakBlock(var3, var4, var5, true);
                } else if (var2[5].equals("keep") && !var8.isAir(var3, var4, var5)) {
                    throw new CommandException("commands.setblock.noChange");
                }
            }

            if (!var8.setBlockWithMetadata(var3, var4, var5, var6, var7, 3)) {
                throw new CommandException("commands.setblock.noChange");
            }

            if (var10) {
                BlockEntity var17 = var8.getBlockEntity(var3, var4, var5);
                if (var17 != null) {
                    var9.putInt("x", var3);
                    var9.putInt("y", var4);
                    var9.putInt("z", var5);
                    var17.readNbt(var9);
                }
            }

            sendSuccess(var1, "commands.setblock.success");
        } else {
            throw new IncorrectUsageException("commands.setblock.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 4) {
            return suggestMatching(var2, Block.REGISTRY.keySet());
        } else {
            return var2.length == 6 ? suggestMatching(var2, "replace", "destroy", "keep") : null;
        }
    }
}

