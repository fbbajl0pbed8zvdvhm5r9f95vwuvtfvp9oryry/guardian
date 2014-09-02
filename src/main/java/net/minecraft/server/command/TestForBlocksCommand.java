package net.minecraft.server.command;

import java.util.List;
import net.minecraft.class_2599;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.command.AbstractCommand;
import net.minecraft.command.CommandException;
import net.minecraft.command.CommandSource;
import net.minecraft.command.IncorrectUsageException;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockBox;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class TestForBlocksCommand extends AbstractCommand {
    @Override
    public String getCommandName() {
        return "testforblocks";
    }

    @Override
    public int getPermissionLevel() {
        return 2;
    }

    @Override
    public String getUsageTranslationKey(CommandSource var1) {
        return "commands.compare.usage";
    }

    @Override
    public void execute(CommandSource var1, String[] var2) {
        if (var2.length < 9) {
            throw new IncorrectUsageException("commands.compare.usage");
        }

        var1.method_10786(class_2599.AFFECTED_BLOCKS, 0);
        BlockPos var3 = getBlockPos(var1, var2, 0, false);
        BlockPos var4 = getBlockPos(var1, var2, 3, false);
        BlockPos var5 = getBlockPos(var1, var2, 6, false);
        BlockBox var6 = new BlockBox(var3, var4);
        BlockBox var7 = new BlockBox(var5, var5.add(var6.getDimensions()));
        int var8 = var6.getBlockCountX() * var6.getBlockCountY() * var6.getBlockCountZ();
        if (var8 > 524288) {
            throw new CommandException("commands.compare.tooManyBlocks", var8, 524288);
        }

        if (var6.minY >= 0 && var6.maxY < 256 && var7.minY >= 0 && var7.maxY < 256) {
            World var9 = var1.getWorld();
            if (var9.isRegionLoaded(var6) && var9.isRegionLoaded(var7)) {
                boolean var10 = false;
                if (var2.length > 9 && var2[9].equals("masked")) {
                    var10 = true;
                }

                var8 = 0;
                BlockPos var11 = new BlockPos(var7.minX - var6.minX, var7.minY - var6.minY, var7.minZ - var6.minZ);

                for (int var12 = var6.minZ; var12 <= var6.maxZ; var12++) {
                    for (int var13 = var6.minY; var13 <= var6.maxY; var13++) {
                        for (int var14 = var6.minX; var14 <= var6.maxX; var14++) {
                            BlockPos var15 = new BlockPos(var14, var13, var12);
                            BlockPos var16 = var15.add(var11);
                            boolean var17 = false;
                            BlockState var18 = var9.getBlockState(var15);
                            if (!var10 || var18.getBlock() != Blocks.AIR) {
                                if (var18 == var9.getBlockState(var16)) {
                                    BlockEntity var19 = var9.getBlockEntity(var15);
                                    BlockEntity var20 = var9.getBlockEntity(var16);
                                    if (var19 != null && var20 != null) {
                                        NbtCompound var21 = new NbtCompound();
                                        var19.toNbt(var21);
                                        var21.remove("x");
                                        var21.remove("y");
                                        var21.remove("z");
                                        NbtCompound var22 = new NbtCompound();
                                        var20.toNbt(var22);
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

                var1.method_10786(class_2599.AFFECTED_BLOCKS, var8);
                run(var1, this, "commands.compare.success", var8);
            } else {
                throw new CommandException("commands.compare.outOfWorld");
            }
        } else {
            throw new CommandException("commands.compare.outOfWorld");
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
        } else {
            return var2.length == 10 ? method_2894(var2, "masked", "all") : null;
        }
    }
}

