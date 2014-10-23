package net.minecraft.util;

import net.minecraft.class_2558;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class class_1763 {
    private final World field_7473;
    private final class_2558 field_9578;
    private final Direction field_9579;
    private final Direction field_9580;
    private int field_7477 = 0;
    private BlockPos field_7478;
    private int field_7479;
    private int field_7480;

    public class_1763(World var1, BlockPos var2, class_2558 var3) {
        this.field_7473 = var1;
        this.field_9578 = var3;
        if (var3 == class_2558.X) {
            this.field_9580 = Direction.EAST;
            this.field_9579 = Direction.WEST;
        } else {
            this.field_9580 = Direction.NORTH;
            this.field_9579 = Direction.SOUTH;
        }

        BlockPos var4 = var2;

        while (var2.getY() > var4.getY() - 21 && var2.getY() > 0 && this.method_6502(var1.getBlockState(var2.down()).getBlock())) {
            var2 = var2.down();
        }

        int var5 = this.method_8850(var2, this.field_9580) - 1;
        if (var5 >= 0) {
            this.field_7478 = var2.offset(this.field_9580, var5);
            this.field_7480 = this.method_8850(this.field_7478, this.field_9579);
            if (this.field_7480 < 2 || this.field_7480 > 21) {
                this.field_7478 = null;
                this.field_7480 = 0;
            }
        }

        if (this.field_7478 != null) {
            this.field_7479 = this.method_6500();
        }
    }

    protected int method_8850(BlockPos var1, Direction var2) {
        int var3;
        for (var3 = 0; var3 < 22; var3++) {
            BlockPos var4 = var1.offset(var2, var3);
            if (!this.method_6502(this.field_7473.getBlockState(var4).getBlock()) || this.field_7473.getBlockState(var4.down()).getBlock() != Blocks.OBSIDIAN) {
                break;
            }
        }

        Block var5 = this.field_7473.getBlockState(var1.offset(var2, var3)).getBlock();
        return var5 == Blocks.OBSIDIAN ? var3 : 0;
    }

    public int method_8849() {
        return this.field_7479;
    }

    public int method_8851() {
        return this.field_7480;
    }

    protected int method_6500() {
        label56:
        for (this.field_7479 = 0; this.field_7479 < 21; this.field_7479++) {
            for (int var1 = 0; var1 < this.field_7480; var1++) {
                BlockPos var2 = this.field_7478.offset(this.field_9579, var1).up(this.field_7479);
                Block var3 = this.field_7473.getBlockState(var2).getBlock();
                if (!this.method_6502(var3)) {
                    break label56;
                }

                if (var3 == Blocks.NETHER_PORTAL) {
                    this.field_7477++;
                }

                if (var1 == 0) {
                    var3 = this.field_7473.getBlockState(var2.offset(this.field_9580)).getBlock();
                    if (var3 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                } else if (var1 == this.field_7480 - 1) {
                    var3 = this.field_7473.getBlockState(var2.offset(this.field_9579)).getBlock();
                    if (var3 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                }
            }
        }

        for (int var4 = 0; var4 < this.field_7480; var4++) {
            if (this.field_7473.getBlockState(this.field_7478.offset(this.field_9579, var4).up(this.field_7479)).getBlock() != Blocks.OBSIDIAN) {
                this.field_7479 = 0;
                break;
            }
        }

        if (this.field_7479 <= 21 && this.field_7479 >= 3) {
            return this.field_7479;
        }

        this.field_7478 = null;
        this.field_7480 = 0;
        this.field_7479 = 0;
        return 0;
    }

    protected boolean method_6502(Block var1) {
        return var1.material == Material.AIR || var1 == Blocks.FIRE || var1 == Blocks.NETHER_PORTAL;
    }

    public boolean method_6504() {
        return this.field_7478 != null && this.field_7480 >= 2 && this.field_7480 <= 21 && this.field_7479 >= 3 && this.field_7479 <= 21;
    }

    public void method_6506() {
        for (int var1 = 0; var1 < this.field_7480; var1++) {
            BlockPos var2 = this.field_7478.offset(this.field_9579, var1);

            for (int var3 = 0; var3 < this.field_7479; var3++) {
                this.field_7473.setBlockState(var2.up(var3), Blocks.NETHER_PORTAL.getDefaultState().with(NetherPortalBlock.AXIS, this.field_9578), 2);
            }
        }
    }
}

