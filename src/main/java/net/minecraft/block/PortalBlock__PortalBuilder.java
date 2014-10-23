package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.world.World;

public class PortalBlock__PortalBuilder {
    private final World world;
    private final Direction__Axis axis;
    private final Direction right;
    private final Direction left;
    private int foundPortalBlocks = 0;
    private BlockPos bottomLeft;
    private int height;
    private int width;

    public PortalBlock__PortalBuilder(World var1, BlockPos var2, Direction__Axis var3) {
        this.world = var1;
        this.axis = var3;
        if (var3 == Direction__Axis.X) {
            this.left = Direction.EAST;
            this.right = Direction.WEST;
        } else {
            this.left = Direction.NORTH;
            this.right = Direction.SOUTH;
        }

        BlockPos var4 = var2;

        while (var2.getY() > var4.getY() - 21 && var2.getY() > 0 && this.canBeReplacedByPortal(var1.getBlockState(var2.down()).getBlock())) {
            var2 = var2.down();
        }

        int var5 = this.findWidth(var2, this.left) - 1;
        if (var5 >= 0) {
            this.bottomLeft = var2.offset(this.left, var5);
            this.width = this.findWidth(this.bottomLeft, this.right);
            if (this.width < 2 || this.width > 21) {
                this.bottomLeft = null;
                this.width = 0;
            }
        }

        if (this.bottomLeft != null) {
            this.height = this.findHeight();
        }
    }

    protected int findWidth(BlockPos var1, Direction var2) {
        int var3;
        for (var3 = 0; var3 < 22; var3++) {
            BlockPos var4 = var1.offset(var2, var3);
            if (!this.canBeReplacedByPortal(this.world.getBlockState(var4).getBlock()) || this.world.getBlockState(var4.down()).getBlock() != Blocks.OBSIDIAN) {
                break;
            }
        }

        Block var5 = this.world.getBlockState(var1.offset(var2, var3)).getBlock();
        return var5 == Blocks.OBSIDIAN ? var3 : 0;
    }

    public int getHeight() {
        return this.height;
    }

    public int getWidth() {
        return this.width;
    }

    protected int findHeight() {
        label56:
        for (this.height = 0; this.height < 21; this.height++) {
            for (int var1 = 0; var1 < this.width; var1++) {
                BlockPos var2 = this.bottomLeft.offset(this.right, var1).up(this.height);
                Block var3 = this.world.getBlockState(var2).getBlock();
                if (!this.canBeReplacedByPortal(var3)) {
                    break label56;
                }

                if (var3 == Blocks.NETHER_PORTAL) {
                    this.foundPortalBlocks++;
                }

                if (var1 == 0) {
                    var3 = this.world.getBlockState(var2.offset(this.left)).getBlock();
                    if (var3 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                } else if (var1 == this.width - 1) {
                    var3 = this.world.getBlockState(var2.offset(this.right)).getBlock();
                    if (var3 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                }
            }
        }

        for (int var4 = 0; var4 < this.width; var4++) {
            if (this.world.getBlockState(this.bottomLeft.offset(this.right, var4).up(this.height)).getBlock() != Blocks.OBSIDIAN) {
                this.height = 0;
                break;
            }
        }

        if (this.height <= 21 && this.height >= 3) {
            return this.height;
        }

        this.bottomLeft = null;
        this.width = 0;
        this.height = 0;
        return 0;
    }

    protected boolean canBeReplacedByPortal(Block var1) {
        return var1.material == Material.AIR || var1 == Blocks.FIRE || var1 == Blocks.NETHER_PORTAL;
    }

    public boolean isValid() {
        return this.bottomLeft != null && this.width >= 2 && this.width <= 21 && this.height >= 3 && this.height <= 21;
    }

    public void build() {
        for (int var1 = 0; var1 < this.width; var1++) {
            BlockPos var2 = this.bottomLeft.offset(this.right, var1);

            for (int var3 = 0; var3 < this.height; var3++) {
                this.world.setBlockState(var2.up(var3), Blocks.NETHER_PORTAL.defaultState().set(PortalBlock.AXIS, this.axis), 2);
            }
        }
    }
}

