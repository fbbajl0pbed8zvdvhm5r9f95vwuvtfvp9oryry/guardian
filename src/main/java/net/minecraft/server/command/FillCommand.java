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

public class FillCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "fill";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.fill.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 7) {
            throw new IncorrectUsageException("commands.fill.usage");
        }

        BlockPos var3 = parseBlockPos(var1, var2, 0, false);
        BlockPos var4 = parseBlockPos(var1, var2, 3, false);
        Block var5 = AbstractCommand.parseBlock(var1, var2[6]);
        int var6 = 0;
        if (var2.length >= 8) {
            var6 = parseInt(var2[7], 0, 15);
        }

        BlockPos var7 = new BlockPos(Math.min(var3.getX(), var4.getX()), Math.min(var3.getY(), var4.getY()), Math.min(var3.getZ(), var4.getZ()));
        BlockPos var8 = new BlockPos(Math.max(var3.getX(), var4.getX()), Math.max(var3.getY(), var4.getY()), Math.max(var3.getZ(), var4.getZ()));
        int var9 = (var8.getX() - var7.getX() + 1) * (var8.getY() - var7.getY() + 1) * (var8.getZ() - var7.getZ() + 1);
        if (var9 > 4096) {
            throw new CommandException("commands.fill.tooManyBlocks", var9, 4096);
        }

        if (var7.getY() >= 0 && var8.getY() < 256) {
            World var10 = var1.getCommandSourceWorld();

            for (int var11 = var7.getZ(); var11 < var8.getZ() + 16; var11 += 16) {
                for (int var12 = var7.getX(); var12 < var8.getX() + 16; var12 += 16) {
                    if (!var10.isChunkLoaded(new BlockPos(var12, var8.getY() - var7.getY(), var11))) {
                        throw new CommandException("commands.fill.outOfWorld");
                    }
                }
            }

            NbtCompound var21 = new NbtCompound();
            boolean var22 = false;
            if (var2.length >= 10 && var5.hasBlockEntity()) {
                String var13 = parseText(var1, var2, 9).getString();

                try {
                    NbtElement var14 = SnbtParser.parse(var13);
                    if (!(var14 instanceof NbtCompound)) {
                        throw new CommandException("commands.fill.tagError", "Not a valid tag");
                    }

                    var21 = (NbtCompound)var14;
                    var22 = true;
                } catch (NbtException var19) {
                    throw new CommandException("commands.fill.tagError", var19.getMessage());
                }
            }

            var9 = 0;

            for (int var23 = var7.getZ(); var23 <= var8.getZ(); var23++) {
                for (int var25 = var7.getY(); var25 <= var8.getY(); var25++) {
                    for (int var15 = var7.getX(); var15 <= var8.getX(); var15++) {
                        BlockPos var16 = new BlockPos(var15, var25, var23);
                        if (var2.length >= 9) {
                            if (!var2[8].equals("outline") && !var2[8].equals("hollow")) {
                                if (var2[8].equals("destroy")) {
                                    var10.breakBlock(var16, true);
                                } else if (var2[8].equals("keep")) {
                                    if (!var10.isAir(var16)) {
                                        continue;
                                    }
                                } else if (var2[8].equals("replace") && !var5.hasBlockEntity()) {
                                    if (var2.length > 9) {
                                        Block var17 = AbstractCommand.parseBlock(var1, var2[9]);
                                        if (var10.getBlock(var16) != var17) {
                                            continue;
                                        }
                                    }

                                    if (var2.length > 10) {
                                        int var29 = AbstractCommand.parseInt(var2[10]);
                                        if (var10.getBlockMetadata(var16) != var29) {
                                            continue;
                                        }
                                    }
                                }
                            } else if (var15 != var7.getX()
                                && var15 != var8.getX()
                                && var25 != var7.getY()
                                && var25 != var8.getY()
                                && var23 != var7.getZ()
                                && var23 != var8.getZ()) {
                                if (var2[8].equals("hollow")) {
                                    var10.setBlockWithMetadata(var16, Blocks.AIR, 0, 2);
                                }
                                continue;
                            }
                        }

                        BlockEntity var30 = var10.getBlockEntity(var16);
                        if (var30 != null) {
                            if (var30 instanceof Inventory) {
                                ((Inventory)var30).clear();
                            }

                            var10.setBlockWithMetadata(var16, Blocks.BARRIER, 0, var5 == Blocks.BARRIER ? 2 : 4);
                        }

                        if (var10.setBlockWithMetadata(var16, var5, var6, 2)) {
                            var9++;
                            if (var22) {
                                BlockEntity var18 = var10.getBlockEntity(var16);
                                if (var18 != null) {
                                    var21.putInt("x", var16.getX());
                                    var21.putInt("y", var16.getY());
                                    var21.putInt("z", var16.getZ());
                                    var18.readNbt(var21);
                                }
                            }
                        }
                    }
                }
            }

            for (int var24 = var7.getZ(); var24 <= var8.getZ(); var24++) {
                for (int var26 = var7.getY(); var26 <= var8.getY(); var26++) {
                    for (int var27 = var7.getX(); var27 <= var8.getX(); var27++) {
                        if (var27 == var7.getX()
                            || var27 == var8.getX()
                            || var26 == var7.getY()
                            || var26 == var8.getY()
                            || var24 == var7.getZ()
                            || var24 == var8.getZ()) {
                            BlockPos var28 = new BlockPos(var27, var26, var24);
                            Block var31 = var10.getBlock(var28);
                            var10.onBlockChanged(var28, var31);
                        }
                    }
                }
            }

            if (var9 <= 0) {
                throw new CommandException("commands.fill.failed");
            }

            sendSuccess(var1, this, "commands.fill.success", var9);
        } else {
            throw new CommandException("commands.fill.outOfWorld");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        if (var2.length == 7) {
            return suggestMatching(var2, Block.REGISTRY.keySet());
        } else {
            return var2.length == 9 ? suggestMatching(var2, "replace", "destroy", "keep", "hollow", "outline") : null;
        }
    }
}

