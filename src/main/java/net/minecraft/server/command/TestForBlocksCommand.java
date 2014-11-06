package net.minecraft.server.command;

import java.util.List;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.server.command.exception.CommandException;
import net.minecraft.server.command.exception.IncorrectUsageException;
import net.minecraft.server.command.source.CommandResults__Type;
import net.minecraft.server.command.source.CommandSource;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockPos__Mutable;
import net.minecraft.world.World;
import net.minecraft.world.gen.structure.StructureBox;

public class TestForBlocksCommand extends AbstractCommand {
    @Override
    public String getName() {
        return "testforblocks";
    }

    @Override
    public int getRequiredPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsage(CommandSource var1) {
        return "commands.compare.usage";
    }

    @Override
    public void run(CommandSource var1, String[] var2) {
        if (var2.length < 9) {
            throw new IncorrectUsageException("commands.compare.usage");
        }

        var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, 0);
        BlockPos var3 = parseBlockPos(var1, var2, 0, false);
        BlockPos var4 = parseBlockPos(var1, var2, 3, false);
        BlockPos var5 = parseBlockPos(var1, var2, 6, false);
        StructureBox var6 = new StructureBox(var3, var4);
        StructureBox var7 = new StructureBox(var5, var5.add(var6.getDiagonal()));
        int var8 = var6.getSpanX() * var6.getSpanY() * var6.getSpanZ();
        if (var8 > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", var8, 524288);
        }

        if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
            World var9 = var1.getCommandSourceWorld();
            if (var9.isAreaLoaded(var6) && var9.isAreaLoaded(var7)) {
                boolean var10 = false;
                if (var2.length > 9 && var2[9].equals("masked")) {
                    var10 = true;
                }

                var8 = 0;
                BlockPos var11 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);
                BlockPos__Mutable var12 = new BlockPos__Mutable();
                BlockPos__Mutable var13 = new BlockPos__Mutable();

                for (int var14 = var6.minZ; var14 <= var6.maxZ; var14++) {
                    for (int var15 = var6.minY; var15 <= var6.maxY; var15++) {
                        for (int var16 = var6.minX; var16 <= var6.maxX; var16++) {
                            var12.set(var16, var15, var14);
                            var13.set(var16 + var11.getX(), var15 + var11.getY(), var14 + var11.getZ());
                            boolean var17 = false;
                            BlockState var18 = var9.getBlockState(var12);
                            if (!var10 || var18.getBlock() != Blocks.AIR) {
                                if (var18 == var9.getBlockState(var13)) {
                                    BlockEntity var19 = var9.getBlockEntity(var12);
                                    BlockEntity var20 = var9.getBlockEntity(var13);
                                    if (var19 != null && var20 != null) {
                                        NbtCompound var21 = new NbtCompound();
                                        var19.writeNbt(var21);
                                        var21.remove("x");
                                        var21.remove("y");
                                        var21.remove("z");
                                        NbtCompound var22 = new NbtCompound();
                                        var20.writeNbt(var22);
                                        var22.remove("x");
                                        var22.remove("y");
                                        var22.remove("z");
                                        if (!var21.equals(var22)) {
                                            var17 = true;
                                        }
                                    } else if (var19 != null) {
                                        var17 = true;
                                    }
                                } else {
                                    var17 = true;
                                }

                                var8++;
                                if (var17) {
                                    throw new CommandException("commands.compare.failed");
                                }
                            }
                        }
                    }
                }

                var1.addResult(CommandResults__Type.AFFECTED_BLOCKS, var8);
                sendSuccess(var1, this, "commands.compare.success", var8);
            } else {
                throw new CommandException("commands.compare.outOfWorld");
            }
        } else {
            throw new CommandException("commands.compare.outOfWorld");
        }
    }

    @Override
    public List getSuggestions(CommandSource var1, String[] var2, BlockPos var3) {
        if (var2.length > 0 && var2.length <= 3) {
            return suggestCoordinate(var2, 0, var3);
        } else if (var2.length > 3 && var2.length <= 6) {
            return suggestCoordinate(var2, 3, var3);
        } else if (var2.length > 6 && var2.length <= 9) {
            return suggestCoordinate(var2, 6, var3);
        } else {
            return var2.length == 10 ? suggestMatching(var2, "masked", "all") : null;
        }
    }
}

