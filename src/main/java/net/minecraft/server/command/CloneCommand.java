package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.inventory.Inventory;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.server.world.ScheduledTick;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBox;

public class CloneCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "clone";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.clone.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length >= 9) {
            BlockPos var3 = parseBlockPos(var1, var2, 0, false);
            BlockPos var4 = parseBlockPos(var1, var2, 3, false);
            BlockPos var5 = parseBlockPos(var1, var2, 6, false);
            StructureBox var6 = new StructureBox(var3, var4);
            StructureBox var7 = new StructureBox(var5, var5.add(var6.getDiagonal()));
            int var8 = var6.getSpanX() * var6.getSpanY() * var6.getSpanZ();
            if (var8 > 4096) {
                throw new CommandException("commands.clone.tooManyBlocks", var8, 4096);
            }

            boolean var9 = false;
            if ((var2.length < 11 || !var2[10].equals("force") && !var2[10].equals("move")) && var6.intersects(var7)) {
                throw new CommandException("commands.clone.noOverlap");
            }

            if (var2.length >= 11 && var2[10].equals("move")) {
                var9 = true;
            }

            if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
                World var10 = var1.getCommandSourceWorld();
                if (var10.isAreaLoaded(var6) && var10.isAreaLoaded(var7)) {
                    boolean var11 = false;
                    if (var2.length >= 10 && var2[9].equals("masked")) {
                        var11 = true;
                    }

                    ArrayList var12 = Lists.newArrayList();
                    ArrayList var13 = Lists.newArrayList();
                    ArrayList var14 = Lists.newArrayList();
                    LinkedList var15 = Lists.newLinkedList();
                    BlockPos var16 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);

                    for (int var17 = var6.minZ; var17 <= var6.maxZ; var17++) {
                        for (int var18 = var6.minY; var18 <= var6.maxY; var18++) {
                            for (int var19 = var6.minX; var19 <= var6.maxX; var19++) {
                                BlockPos var20 = new BlockPos(var19, var18, var17);
                                BlockPos var21 = var20.add(var16);
                                BlockState var22 = var10.getBlockState(var20);
                                if (!var11 || var22.getBlock() != Blocks.AIR) {
                                    BlockEntity var23 = var10.getBlockEntity(var20);
                                    if (var23 != null) {
                                        NbtCompound var24 = new NbtCompound();
                                        var23.writeNbt(var24);
                                        var13.add(new CloneCommand__ClonedBlock(var21, var22, var24));
                                        var15.addLast(var20);
                                    } else if (!var22.getBlock().isOpaque() && !var22.getBlock().isCube()) {
                                        var14.add(new CloneCommand__ClonedBlock(var21, var22, null));
                                        var15.addFirst(var20);
                                    } else {
                                        var12.add(new CloneCommand__ClonedBlock(var21, var22, null));
                                        var15.addLast(var20);
                                    }
                                }
                            }
                        }
                    }

                    if (var9) {
                        for (BlockPos var29 : var15) {
                            BlockEntity var32 = var10.getBlockEntity(var29);
                            if (var32 != null && var32 instanceof Inventory) {
                                ((Inventory)var32).clear();
                            }

                            var10.setBlockState(var29, Blocks.BARRIER.defaultState(), 2);
                        }

                        for (BlockPos var30 : var15) {
                            var10.setBlockState(var30, Blocks.AIR.defaultState(), 2);
                        }
                    }

                    ArrayList var28 = Lists.newArrayList();
                    var28.addAll(var12);
                    var28.addAll(var13);
                    var28.addAll(var14);
                    List var31 = Lists.reverse(var28);

                    for (CloneCommand__ClonedBlock var38 : var31) {
                        BlockEntity var43 = var10.getBlockEntity(var38.dstPos);
                        if (var43 != null && var43 instanceof Inventory) {
                            ((Inventory)var43).clear();
                        }

                        var10.setBlockState(var38.dstPos, Blocks.BARRIER.defaultState(), 2);
                    }

                    var8 = 0;

                    for (CloneCommand__ClonedBlock var39 : var28) {
                        if (var10.setBlockState(var39.dstPos, var39.state, 2)) {
                            var8++;
                        }
                    }

                    for (CloneCommand__ClonedBlock var40 : var13) {
                        BlockEntity var44 = var10.getBlockEntity(var40.dstPos);
                        if (var40.nbt != null && var44 != null) {
                            var40.nbt.putInt("x", var40.dstPos.getX());
                            var40.nbt.putInt("y", var40.dstPos.getY());
                            var40.nbt.putInt("z", var40.dstPos.getZ());
                            var44.readNbt(var40.nbt);
                            var44.markDirty();
                        }

                        var10.setBlockState(var40.dstPos, var40.state, 2);
                    }

                    for (CloneCommand__ClonedBlock var41 : var31) {
                        var10.onBlockChanged(var41.dstPos, var41.state.getBlock());
                    }

                    List var37 = var10.getScheduledTicks(var6, false);
                    if (var37 != null) {
                        for (ScheduledTick var45 : var37) {
                            if (var6.contains(var45.pos)) {
                                BlockPos var46 = var45.pos.add(var16);
                                var10.loadScheduledTick(var46, var45.getBlock(), (int)(var45.time - var10.getData().getTime()), var45.priority);
                            }
                        }
                    }

                    if (var8 <= 0) {
                        throw new CommandException("commands.clone.failed");
                    }

                    sendSuccess(var1, this, "commands.clone.success", var8);
                } else {
                    throw new CommandException("commands.clone.outOfWorld");
                }
            } else {
                throw new CommandException("commands.clone.outOfWorld");
            }
        } else {
            throw new IncorrectUsageException("commands.clone.usage");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 10 ? suggestMatching(var2, "replace", "masked") : null;
    }
}

