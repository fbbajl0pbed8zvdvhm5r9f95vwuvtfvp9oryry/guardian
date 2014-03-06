package net.minecraft.server.command;

import com.google.common.collect.Lists;
import java.util.ArrayList;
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

            if ((var2.length < 11 || !var2[10].equals("force")) && var6.intersects(var7)) {
                throw new CommandException("commands.clone.noOverlap");
            }

            if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
                World var9 = var1.getCommandSourceWorld();
                if (var9.isAreaLoaded(var6) && var9.isAreaLoaded(var7)) {
                    boolean var10 = false;
                    if (var2.length >= 10 && var2[9].equals("masked")) {
                        var10 = true;
                    }

                    ArrayList var11 = Lists.newArrayList();
                    ArrayList var12 = Lists.newArrayList();
                    ArrayList var13 = Lists.newArrayList();
                    BlockPos var14 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);

                    for (int var15 = var6.minZ; var15 <= var6.maxZ; var15++) {
                        for (int var16 = var6.minY; var16 <= var6.maxY; var16++) {
                            for (int var17 = var6.minX; var17 <= var6.maxX; var17++) {
                                BlockPos var18 = new BlockPos(var17, var16, var15);
                                BlockPos var19 = var18.add(var14);
                                Block var20 = var9.getBlock(var18);
                                if ((!var10 || var20 != Blocks.AIR) && var20 != null) {
                                    BlockEntity var21 = var9.getBlockEntity(var19);
                                    if (var21 != null) {
                                        if (var21 instanceof Inventory) {
                                            ((Inventory)var21).clear();
                                        }

                                        var9.setBlockWithMetadata(var19, Blocks.BARRIER, 0, var20 == Blocks.BARRIER ? 2 : 4);
                                    }

                                    int var22 = var9.getBlockMetadata(var18);
                                    BlockEntity var23 = var9.getBlockEntity(var18);
                                    if (var23 != null) {
                                        NbtCompound var24 = new NbtCompound();
                                        var23.writeNbt(var24);
                                        var12.add(new CloneCommand__ClonedBlock(var19, var20, var22, var24));
                                    } else if (!var20.isOpaque() && !var20.isCube()) {
                                        var13.add(new CloneCommand__ClonedBlock(var19, var20, var22, null));
                                    } else {
                                        var11.add(new CloneCommand__ClonedBlock(var19, var20, var22, null));
                                    }
                                }
                            }
                        }
                    }

                    ArrayList var26 = Lists.newArrayList();
                    var26.addAll(var11);
                    var26.addAll(var13);
                    var26.addAll(var12);

                    for (CloneCommand__ClonedBlock var32 : var12) {
                        var9.setBlockWithMetadata(var32.dstPos, Blocks.BARRIER, 0, var32.block == Blocks.BARRIER ? 2 : 4);
                    }

                    var8 = 0;

                    for (CloneCommand__ClonedBlock var33 : var26) {
                        if (setClonedBlock(var9, var33)) {
                            var8++;
                        }
                    }

                    for (CloneCommand__ClonedBlock var34 : var12) {
                        BlockEntity var37 = var9.getBlockEntity(var34.dstPos);
                        if (var34.nbt != null && var37 != null) {
                            var34.nbt.putInt("x", var34.dstPos.getX());
                            var34.nbt.putInt("y", var34.dstPos.getY());
                            var34.nbt.putInt("z", var34.dstPos.getZ());
                            var37.readNbt(var34.nbt);
                            var37.markDirty();
                            var9.notifyBlockChanged(var34.dstPos);
                        }

                        var9.setBlockMetadata(var34.dstPos, var34.metadata, 2);
                    }

                    for (CloneCommand__ClonedBlock var35 : var26) {
                        var9.onBlockChanged(var35.dstPos, var35.block);
                    }

                    List var31 = var9.getScheduledTicks(var6, false);
                    if (var31 != null) {
                        for (ScheduledTick var38 : var31) {
                            if (var6.contains(var38.pos)) {
                                BlockPos var39 = var38.pos.add(var14);
                                var9.loadScheduledTick(var39, var38.getBlock(), (int)(var38.time - var9.getData().getTime()), var38.priority);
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

    private static boolean setClonedBlock(World var0, CloneCommand__ClonedBlock var1) {
        return var0.setBlockWithMetadata(var1.dstPos, var1.block, var1.metadata, 2);
    }
}

