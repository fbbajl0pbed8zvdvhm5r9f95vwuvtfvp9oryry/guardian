package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtException;
import net.minecraft.nbt.SnbtParser;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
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

        var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, 0);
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
        if (var9 > 32768) {
            throw new CommandException("commands.fill.tooManyBlocks", var9, 32768);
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

            NbtCompound var23 = new NbtCompound();
            boolean var24 = false;
            if (var2.length >= 10 && var5.hasBlockEntity()) {
                String var13 = parseText(var1, var2, 9).getString();

                try {
                    var23 = SnbtParser.parse(var13);
                    var24 = true;
                } catch (NbtException var21) {
                    throw new CommandException("commands.fill.tagError", var21.getMessage());
                }
            }

            ArrayList var25 = Lists.newArrayList();
            var9 = 0;

            for (int var14 = var7.getZ(); var14 <= var8.getZ(); var14++) {
                for (int var15 = var7.getY(); var15 <= var8.getY(); var15++) {
                    for (int var16 = var7.getX(); var16 <= var8.getX(); var16++) {
                        BlockPos var17 = new BlockPos(var16, var15, var14);
                        if (var2.length >= 9) {
                            if (!var2[8].equals("outline") && !var2[8].equals("hollow")) {
                                if (var2[8].equals("destroy")) {
                                    var10.breakBlock(var17, true);
                                } else if (var2[8].equals("keep")) {
                                    if (!var10.isAir(var17)) {
                                        continue;
                                    }
                                } else if (var2[8].equals("replace") && !var5.hasBlockEntity()) {
                                    if (var2.length > 9) {
                                        Block var18 = AbstractCommand.parseBlock(var1, var2[9]);
                                        if (var10.getBlockState(var17).getBlock() != var18) {
                                            continue;
                                        }
                                    }

                                    if (var2.length > 10) {
                                        int var29 = AbstractCommand.parseInt(var2[10]);
                                        BlockState var19 = var10.getBlockState(var17);
                                        if (var19.getBlock().getMetadataFromState(var19) != var29) {
                                            continue;
                                        }
                                    }
                                }
                            } else if (var16 != var7.getX()
                                && var16 != var8.getX()
                                && var15 != var7.getY()
                                && var15 != var8.getY()
                                && var14 != var7.getZ()
                                && var14 != var8.getZ()) {
                                if (var2[8].equals("hollow")) {
                                    var10.setBlockState(var17, Blocks.AIR.defaultState(), 2);
                                    var25.add(var17);
                                }
                                continue;
                            }
                        }

                        BlockEntity var30 = var10.getBlockEntity(var17);
                        if (var30 != null) {
                            if (var30 instanceof Inventory) {
                                ((Inventory)var30).clear();
                            }

                            var10.setBlockState(var17, Blocks.BARRIER.defaultState(), var5 == Blocks.BARRIER ? 2 : 4);
                        }

                        BlockState var31 = var5.getStateFromMetadata(var6);
                        if (var10.setBlockState(var17, var31, 2)) {
                            var25.add(var17);
                            var9++;
                            if (var24) {
                                BlockEntity var20 = var10.getBlockEntity(var17);
                                if (var20 != null) {
                                    var23.putInt("x", var17.getX());
                                    var23.putInt("y", var17.getY());
                                    var23.putInt("z", var17.getZ());
                                    var20.readNbt(var23);
                                }
                            }
                        }
                    }
                }
            }

            for (BlockPos var27 : var25) {
                Block var28 = var10.getBlockState(var27).getBlock();
                var10.onBlockChanged(var27, var28);
            }

            if (var9 <= 0) {
                throw new CommandException("commands.fill.failed");
            }

            var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, var9);
            sendSuccess(var1, this, "commands.fill.success", var9);
        } else {
            throw new CommandException("commands.fill.outOfWorld");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length > 0 && var2.length <= 3) {
            return suggestCoordinate(var2, 0, var3);
        } else if (var2.length > 3 && var2.length <= 6) {
            return suggestCoordinate(var2, 3, var3);
        } else if (var2.length == 7) {
            return suggestMatching(var2, Block.REGISTRY.keySet());
        } else if (var2.length == 9) {
            return suggestMatching(var2, "replace", "destroy", "keep", "hollow", "outline");
        } else {
            return var2.length == 10 && "replace".equals(var2[8]) ? suggestMatching(var2, Block.REGISTRY.keySet()) : null;
        }
    }
}

