package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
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
        if (var2.length < 9) {
            throw new IncorrectUsageException("commands.clone.usage");
        }

        BlockPos var3 = parseBlockPos(var1, var2, 0, false);
        BlockPos var4 = parseBlockPos(var1, var2, 3, false);
        BlockPos var5 = parseBlockPos(var1, var2, 6, false);
        StructureBox var6 = new StructureBox(
            Math.min(var3.getX(), var4.getX()),
            Math.min(var3.getY(), var4.getY()),
            Math.min(var3.getZ(), var4.getZ()),
            Math.max(var3.getX(), var4.getX()),
            Math.max(var3.getY(), var4.getY()),
            Math.max(var3.getZ(), var4.getZ())
        );
        StructureBox var7 = new StructureBox(
            var5.getX(), var5.getY(), var5.getZ(), var5.getX() + var6.getSizeX(), var5.getY() + var6.getSizeY(), var5.getZ() + var6.getSizeZ()
        );
        int var8 = var6.getSpanX() * var6.getSpanY() * var6.getSpanZ();
        if (var8 > 50000) {
            throw new CommandException("commands.clone.tooManyBlocks", var8, 50000);
        }

        if (var6.intersects(var7)) {
            throw new CommandException("commands.clone.noOverlap");
        }

        if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
            World var9 = var1.getCommandSourceWorld();
            if (var9.isAreaLoaded(var6) && var9.isAreaLoaded(var7)) {
                boolean var10 = false;
                if (var2.length >= 10 && var2[9].equals("masked")) {
                    var10 = true;
                }

                BlockPos var11 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);

                for (int var12 = var6.minZ; var12 <= var6.maxZ; var12++) {
                    for (int var13 = var6.minY; var13 <= var6.maxY; var13++) {
                        for (int var14 = var6.minX; var14 <= var6.maxX; var14++) {
                            BlockPos var15 = new BlockPos(var14, var13, var12);
                            BlockPos var16 = var15.add(var11);
                            Block var17 = var9.getBlock(var15);
                            if (!var10 || var17 != Blocks.AIR) {
                                BlockEntity var18 = var9.getBlockEntity(var16);
                                if (var18 != null) {
                                    var9.removeBlockEntity(var16);
                                    var9.setBlockWithMetadata(var16, Blocks.AIR, 0, 4);
                                }

                                int var19 = var9.getBlockMetadata(var15);
                                if (var9.setBlockWithMetadata(var16, var17, var19, 2)) {
                                    var8++;
                                    BlockEntity var20 = var9.getBlockEntity(var15);
                                    BlockEntity var21 = var9.getBlockEntity(var16);
                                    if (var20 != null && var21 != null) {
                                        NbtCompound var22 = new NbtCompound();
                                        var20.writeNbt(var22);
                                        var22.putInt("x", var16.getX());
                                        var22.putInt("y", var16.getY());
                                        var22.putInt("z", var16.getZ());
                                        var21.readNbt(var22);
                                    }
                                }
                            }
                        }
                    }
                }

                for (int var23 = var7.minZ; var23 <= var7.maxZ; var23++) {
                    for (int var25 = var7.minY; var25 <= var7.maxY; var25++) {
                        for (int var27 = var7.minX; var27 <= var7.maxX; var27++) {
                            BlockPos var29 = new BlockPos(var27, var25, var23);
                            Block var31 = var9.getBlock(var29);
                            var9.onBlockChanged(var29, var31);
                        }
                    }
                }

                List var24 = var9.getScheduledTicks(var6, false);
                if (var24 != null) {
                    for (ScheduledTick var28 : var24) {
                        if (var6.contains(var28.pos.getX(), var28.pos.getY(), var28.pos.getZ())) {
                            BlockPos var30 = var28.pos.add(var11);
                            var9.loadScheduledTick(var30, var28.getBlock(), (int)(var28.time - var9.getData().getTime()), var28.priority);
                        }
                    }
                }

                sendSuccess(var1, "commands.clone.success", var8);
            } else {
                throw new CommandException("commands.clone.outOfWorld");
            }
        } else {
            throw new CommandException("commands.clone.outOfWorld");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2) {
        return var2.length == 10 ? suggestMatching(var2, "replace", "masked") : null;
    }
}

