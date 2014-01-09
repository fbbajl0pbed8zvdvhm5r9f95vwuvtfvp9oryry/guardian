package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Facings;
import net.minecraft.world.World;

public class PortalBlock__PortalBuilder {
    private final World world;
    private final int axis;
    private final int right;
    private final int left;
    private int foundPortalBlocks = 0;
    private BlockPos bottomLeft;
    private int height;
    private int width;

    public PortalBlock__PortalBuilder(World var1, BlockPos var2, int var3) {
        this.world = var1;
        this.axis = var3;
        this.left = PortalBlock.CARDINAL_DIRECTIONS[var3][0];
        this.right = PortalBlock.CARDINAL_DIRECTIONS[var3][1];
        BlockPos var4 = var2;

        while (var2.getY() > var4.getY() - 21 && var2.getY() > 0 && this.canBeReplacedByPortal(var1.getBlock(var2.down()))) {
            var2 = var2.down();
        }

        int var5 = this.findWidth(var2, this.left) - 1;
        if (var5 >= 0) {
            this.bottomLeft = var2.add(var5 * Facings.X_OFFSET[this.left], 0, var5 * Facings.Z_OFFSET[this.left]);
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

    protected int findWidth(BlockPos var1, int var2) {
        int var4 = Facings.X_OFFSET[var2];
        int var5 = Facings.Z_OFFSET[var2];

        int var3;
        for (var3 = 0; var3 < 22; var3++) {
            Block var6 = this.world.getBlock(var1.add(var4 * var3, 0, var5 * var3));
            if (!this.canBeReplacedByPortal(var6)) {
                break;
            }

            Block var7 = this.world.getBlock(var1.add(var4 * var3, -1, var5 * var3));
            if (var7 != Blocks.OBSIDIAN) {
                break;
            }
        }

        Block var8 = this.world.getBlock(var1.add(var4 * var3, 0, var5 * var3));
        return var8 == Blocks.OBSIDIAN ? var3 : 0;
    }

    protected int findHeight() {
        label56:
        for (this.height = 0; this.height < 21; this.height++) {
            int var1 = this.bottomLeft.getY() + this.height;

            for (int var2 = 0; var2 < this.width; var2++) {
                int var3 = this.bottomLeft.getX() + var2 * Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
                int var4 = this.bottomLeft.getZ() + var2 * Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
                Block var5 = this.world.getBlock(new BlockPos(var3, var1, var4));
                if (!this.canBeReplacedByPortal(var5)) {
                    break label56;
                }

                if (var5 == Blocks.NETHER_PORTAL) {
                    this.foundPortalBlocks++;
                }

                if (var2 == 0) {
                    var5 = this.world
                        .getBlock(
                            new BlockPos(
                                var3 + Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][0]],
                                var1,
                                var4 + Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][0]]
                            )
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                } else if (var2 == this.width - 1) {
                    var5 = this.world
                        .getBlock(
                            new BlockPos(
                                var3 + Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]],
                                var1,
                                var4 + Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]]
                            )
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                }
            }
        }

        for (int var6 = 0; var6 < this.width; var6++) {
            int var7 = this.bottomLeft.getX() + var6 * Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
            int var8 = this.bottomLeft.getY() + this.height;
            int var9 = this.bottomLeft.getZ() + var6 * Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
            if (this.world.getBlock(new BlockPos(var7, var8, var9)) != Blocks.OBSIDIAN) {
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
            int var2 = this.bottomLeft.getX() + Facings.X_OFFSET[this.right] * var1;
            int var3 = this.bottomLeft.getZ() + Facings.Z_OFFSET[this.right] * var1;

            for (int var4 = 0; var4 < this.height; var4++) {
                int var5 = this.bottomLeft.getY() + var4;
                this.world.setBlockWithMetadata(new BlockPos(var2, var5, var3), Blocks.NETHER_PORTAL, this.axis, 2);
            }
        }
    }
}

