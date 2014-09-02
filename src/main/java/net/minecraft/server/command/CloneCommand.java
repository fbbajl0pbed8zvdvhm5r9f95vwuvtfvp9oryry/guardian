package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.class_2635;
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
import net.minecraft.util.ScheduledTick;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class CloneCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "clone";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.clone.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 9) {
            throw new IncorrectUsageException("commands.clone.usage");
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 0);
        BlockPos var3 = getBlockPos(var1, var2, 0, false);
        BlockPos var4 = getBlockPos(var1, var2, 3, false);
        BlockPos var5 = getBlockPos(var1, var2, 6, false);
        BlockBox var6 = new BlockBox(var3, var4);
        BlockBox var7 = new BlockBox(var5, var5.add(var6.getDimensions()));
        int var8 = var6.getBlockCountX() * var6.getBlockCountY() * var6.getBlockCountZ();
        if (var8 > 32768) {
            throw new CommandException("commands.clone.tooManyBlocks", var8, 32768);
        }

        boolean var9 = false;
        Block var10 = null;
        int var11 = -1;
        if ((var2.length < 11 || !var2[10].equals("force") && !var2[10].equals("move")) && var6.intersects(var7)) {
            throw new CommandException("commands.clone.noOverlap");
        }

        if (var2.length >= 11 && var2[10].equals("move")) {
            var9 = true;
        }

        if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
            World var12 = var1.getWorld();
            if (var12.isRegionLoaded(var6) && var12.isRegionLoaded(var7)) {
                boolean var13 = false;
                if (var2.length >= 10) {
                    if (var2[9].equals("masked")) {
                        var13 = true;
                    } else if (var2[9].equals("filtered")) {
                        if (var2.length < 12) {
                            throw new IncorrectUsageException("commands.clone.usage");
                        }

                        var10 = getBlock(var1, var2[11]);
                        if (var2.length >= 13) {
                            var11 = parseClampedInt(var2[12], 0, 15);
                        }
                    }
                }

                ArrayList var14 = Lists.newArrayList();
                ArrayList var15 = Lists.newArrayList();
                ArrayList var16 = Lists.newArrayList();
                LinkedList var17 = Lists.newLinkedList();
                BlockPos var18 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);

                for (int var19 = var6.minZ; var19 <= var6.maxZ; var19++) {
                    for (int var20 = var6.minY; var20 <= var6.maxY; var20++) {
                        for (int var21 = var6.minX; var21 <= var6.maxX; var21++) {
                            BlockPos var22 = new BlockPos(var21, var20, var19);
                            BlockPos var23 = var22.add(var18);
                            BlockState var24 = var12.getBlockState(var22);
                            if ((!var13 || var24.getBlock() != Blocks.AIR)
                                && (var10 == null || var24.getBlock() == var10 && (var11 < 0 || var24.getBlock().getData(var24) == var11))) {
                                BlockEntity var25 = var12.getBlockEntity(var22);
                                if (var25 != null) {
                                    NbtCompound var26 = new NbtCompound();
                                    var25.toNbt(var26);
                                    var15.add(new class_2635(var23, var24, var26));
                                    var17.addLast(var22);
                                } else if (!var24.getBlock().isFullBlock() && !var24.getBlock().renderAsNormalBlock()) {
                                    var16.add(new class_2635(var23, var24, null));
                                    var17.addFirst(var22);
                                } else {
                                    var14.add(new class_2635(var23, var24, null));
                                    var17.addLast(var22);
                                }
                            }
                        }
                    }
                }

                if (var9) {
                    for (BlockPos var31 : var17) {
                        BlockEntity var34 = var12.getBlockEntity(var31);
                        if (var34 instanceof Inventory) {
                            ((Inventory)var34).clear();
                        }

                        var12.setBlockState(var31, Blocks.BARRIER.getDefaultState(), 2);
                    }

                    for (BlockPos var32 : var17) {
                        var12.setBlockState(var32, Blocks.AIR.getDefaultState(), 3);
                    }
                }

                ArrayList var30 = Lists.newArrayList();
                var30.addAll(var14);
                var30.addAll(var15);
                var30.addAll(var16);
                List var33 = Lists.reverse(var30);

                for (class_2635 var40 : var33) {
                    BlockEntity var45 = var12.getBlockEntity(var40.field_12011);
                    if (var45 instanceof Inventory) {
                        ((Inventory)var45).clear();
                    }

                    var12.setBlockState(var40.field_12011, Blocks.BARRIER.getDefaultState(), 2);
                }

                var8 = 0;

                for (class_2635 var41 : var30) {
                    if (var12.setBlockState(var41.field_12011, var41.field_12012, 2)) {
                        var8++;
                    }
                }

                for (class_2635 var42 : var15) {
                    BlockEntity var46 = var12.getBlockEntity(var42.field_12011);
                    if (var42.field_12013 != null && var46 != null) {
                        var42.field_12013.putInt("x", var42.field_12011.getX());
                        var42.field_12013.putInt("y", var42.field_12011.getY());
                        var42.field_12013.putInt("z", var42.field_12011.getZ());
                        var46.fromNbt(var42.field_12013);
                        var46.markDirty();
                    }

                    var12.setBlockState(var42.field_12011, var42.field_12012, 2);
                }

                for (class_2635 var43 : var33) {
                    var12.updateNeighbors(var43.field_12011, var43.field_12012.getBlock());
                }

                List var39 = var12.getScheduledTicks(var6, false);
                if (var39 != null) {
                    for (ScheduledTick var47 : var39) {
                        if (var6.contains(var47.pos)) {
                            BlockPos var48 = var47.pos.add(var18);
                            var12.scheduleTick(var48, var47.getBlock(), (int)(var47.time - var12.getLevelProperties().getTime()), var47.priority);
                        }
                    }
                }

                if (var8 <= 0) {
                    throw new CommandException("commands.clone.failed");
                }

                var1.method_10786(class_2599.AFFECTED_BLOCKS, var8);
                run(var1, this, "commands.clone.success", var8);
            } else {
                throw new CommandException("commands.clone.outOfWorld");
            }
        } else {
            throw new CommandException("commands.clone.outOfWorld");
        }
    }

    @Override
    public List getAutoCompleteHints(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length > 0 && var2.length <= 3) {
            return method_10707(var2, 0, var3);
        } else if (var2.length > 3 && var2.length <= 6) {
            return method_10707(var2, 3, var3);
        } else if (var2.length > 6 && var2.length <= 9) {
            return method_10707(var2, 6, var3);
        } else if (var2.length == 10) {
            return method_2894(var2, "replace", "masked", "filtered");
        } else if (var2.length == 11) {
            return method_2894(var2, "normal", "force", "move");
        } else {
            return var2.length == 12 && "filtered".equals(var2[9]) ? method_10708(var2, Block.REGISTRY.keySet()) : null;
        }
    }
}

