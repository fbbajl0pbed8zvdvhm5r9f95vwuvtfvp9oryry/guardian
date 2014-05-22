package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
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
                                Block var22 = var10.getBlock(var20);
                                if ((!var11 || var22 != Blocks.AIR) && var22 != null) {
                                    BlockEntity var23 = var10.getBlockEntity(var21);
                                    if (var23 != null && var23 instanceof Inventory) {
                                        ((Inventory)var23).clear();
                                    }

                                    int var24 = var10.getBlockMetadata(var20);
                                    BlockEntity var25 = var10.getBlockEntity(var20);
                                    if (var25 != null) {
                                        NbtCompound var26 = new NbtCompound();
                                        var25.writeNbt(var26);
                                        var13.add(new CloneCommand__ClonedBlock(var21, var22, var24, var26));
                                        var15.addLast(var20);
                                    } else if (!var22.isOpaque() && !var22.isCube()) {
                                        var14.add(new CloneCommand__ClonedBlock(var21, var22, var24, null));
                                        var15.addFirst(var20);
                                    } else {
                                        var12.add(new CloneCommand__ClonedBlock(var21, var22, var24, null));
                                        var15.addLast(var20);
                                    }
                                }
                            }
                        }
                    }

                    if (var9) {
                        for (BlockPos var31 : var15) {
                            var10.setBlockWithMetadata(var31, Blocks.BARRIER, 0, 2);
                        }

                        for (BlockPos var32 : var15) {
                            var10.setBlockWithMetadata(var32, Blocks.AIR, 0, 2);
                        }
                    }

                    ArrayList var30 = Lists.newArrayList();
                    var30.addAll(var12);
                    var30.addAll(var13);
                    var30.addAll(var14);
                    List var33 = Lists.reverse(var30);

                    for (CloneCommand__ClonedBlock var39 : var33) {
                        var10.setBlockWithMetadata(var39.dstPos, Blocks.BARRIER, 0, 2);
                    }

                    var8 = 0;

                    for (CloneCommand__ClonedBlock var40 : var30) {
                        if (var10.setBlockWithMetadata(var40.dstPos, var40.block, var40.metadata, 2)) {
                            var8++;
                        }
                    }

                    for (CloneCommand__ClonedBlock var41 : var13) {
                        BlockEntity var44 = var10.getBlockEntity(var41.dstPos);
                        if (var41.nbt != null && var44 != null) {
                            var41.nbt.putInt("x", var41.dstPos.getX());
                            var41.nbt.putInt("y", var41.dstPos.getY());
                            var41.nbt.putInt("z", var41.dstPos.getZ());
                            var44.readNbt(var41.nbt);
                            var44.markDirty();
                        }

                        var10.setBlockMetadata(var41.dstPos, var41.metadata, 2);
                    }

                    for (CloneCommand__ClonedBlock var42 : var33) {
                        var10.onBlockChanged(var42.dstPos, var42.block);
                    }

                    List var38 = var10.getScheduledTicks(var6, false);
                    if (var38 != null) {
                        for (ScheduledTick var45 : var38) {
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

