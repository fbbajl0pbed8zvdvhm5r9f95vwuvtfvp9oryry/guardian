package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtElement;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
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
            BlockPos var3 = parseBlockPos(var1, var2, 0, false);
            Block var4 = AbstractCommand.parseBlock(var1, var2[3]);
            int var5 = 0;
            if (var2.length >= 5) {
                var5 = parseInt(var2[4], 0, 15);
            }

            World var6 = var1.getCommandSourceWorld();
            if (!var6.isChunkLoaded(var3)) {
                throw new CommandException("commands.setblock.outOfWorld");
            }

            NbtCompound var7 = new NbtCompound();
            boolean var8 = false;
            if (var2.length >= 7 && var4.hasBlockEntity()) {
                String var9 = parseText(var1, var2, 6).getString();

                try {
                    NbtElement var10 = SnbtParser.parse(var9);
                    if (!(var10 instanceof NbtCompound)) {
                        throw new CommandException("commands.setblock.tagError", "Not a valid tag");
                    }

                    var7 = (NbtCompound)var10;
                    var8 = true;
                } catch (NbtException var11) {
                    throw new CommandException("commands.setblock.tagError", var11.getMessage());
                }
            }

            if (var2.length >= 6) {
                if (var2[5].equals("destroy")) {
                    var6.breakBlock(var3, true);
                    if (var4 == Blocks.AIR) {
                        sendSuccess(var1, this, "commands.setblock.success");
                        return;
                    }
                } else if (var2[5].equals("keep") && !var6.isAir(var3)) {
                    throw new CommandException("commands.setblock.noChange");
                }
            }

            BlockEntity var12 = var6.getBlockEntity(var3);
            if (var12 != null) {
                if (var12 instanceof Inventory) {
                    ((Inventory)var12).clear();
                }

                var6.setBlockWithMetadata(var3, Blocks.AIR, 0, var4 == Blocks.AIR ? 2 : 4);
            }

            if (!var6.setBlockWithMetadata(var3, var4, var5, 3)) {
                throw new CommandException("commands.setblock.noChange");
            }

            if (var8) {
                BlockEntity var13 = var6.getBlockEntity(var3);
                if (var13 != null) {
                    var7.putInt("x", var3.getX());
                    var7.putInt("y", var3.getY());
                    var7.putInt("z", var3.getZ());
                    var13.readNbt(var7);
                }
            }

            sendSuccess(var1, this, "commands.setblock.success");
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

