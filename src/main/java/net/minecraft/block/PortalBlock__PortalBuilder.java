package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.Vec3i;
import net.minecraft.world.World;

public class PortalBlock__PortalBuilder {
    private final World world;
    private final int axis;
    private final int right;
    private final int left;
    private int foundPortalBlocks = 0;
    private Vec3i bottomLeft;
    private int height;
    private int width;

    public PortalBlock__PortalBuilder(World var1, int var2, int var3, int var4, int var5) {
        this.world = var1;
        this.axis = var5;
        this.left = PortalBlock.CARDINAL_DIRECTIONS[var5][0];
        this.right = PortalBlock.CARDINAL_DIRECTIONS[var5][1];
        int var6 = var3;

        while (var3 > var6 - 21 && var3 > 0 && this.canBeReplacedByPortal(var1.getBlock(var2, var3 - 1, var4))) {
            var3--;
        }

        int var7 = this.findWidth(var2, var3, var4, this.left) - 1;
        if (var7 >= 0) {
            this.bottomLeft = new Vec3i(var2 + var7 * Facings.X_OFFSET[this.left], var3, var4 + var7 * Facings.Z_OFFSET[this.left]);
            this.width = this.findWidth(this.bottomLeft.x, this.bottomLeft.y, this.bottomLeft.z, this.right);
            if (this.width < 2 || this.width > 21) {
                this.bottomLeft = null;
                this.width = 0;
            }
        }

        if (this.bottomLeft != null) {
            this.height = this.findHeight();
        }
    }

    protected int findWidth(int var1, int var2, int var3, int var4) {
        int var6 = Facings.X_OFFSET[var4];
        int var7 = Facings.Z_OFFSET[var4];

        int var5;
        for (var5 = 0; var5 < 22; var5++) {
            Block var8 = this.world.getBlock(var1 + var6 * var5, var2, var3 + var7 * var5);
            if (!this.canBeReplacedByPortal(var8)) {
                break;
            }

            Block var9 = this.world.getBlock(var1 + var6 * var5, var2 - 1, var3 + var7 * var5);
            if (var9 != Blocks.OBSIDIAN) {
                break;
            }
        }

        Block var10 = this.world.getBlock(var1 + var6 * var5, var2, var3 + var7 * var5);
        return var10 == Blocks.OBSIDIAN ? var5 : 0;
    }

    protected int findHeight() {
        label56:
        for (this.height = 0; this.height < 21; this.height++) {
            int var1 = this.bottomLeft.y + this.height;

            for (int var2 = 0; var2 < this.width; var2++) {
                int var3 = this.bottomLeft.x + var2 * Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
                int var4 = this.bottomLeft.z + var2 * Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
                Block var5 = this.world.getBlock(var3, var1, var4);
                if (!this.canBeReplacedByPortal(var5)) {
                    break label56;
                }

                if (var5 == Blocks.NETHER_PORTAL) {
                    this.foundPortalBlocks++;
                }

                if (var2 == 0) {
                    var5 = this.world
                        .getBlock(
                            var3 + Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][0]],
                            var1,
                            var4 + Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][0]]
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                } else if (var2 == this.width - 1) {
                    var5 = this.world
                        .getBlock(
                            var3 + Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]],
                            var1,
                            var4 + Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]]
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                }
            }
        }

        for (int var6 = 0; var6 < this.width; var6++) {
            int var7 = this.bottomLeft.x + var6 * Facings.X_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
            int var8 = this.bottomLeft.y + this.height;
            int var9 = this.bottomLeft.z + var6 * Facings.Z_OFFSET[PortalBlock.CARDINAL_DIRECTIONS[this.axis][1]];
            if (this.world.getBlock(var7, var8, var9) != Blocks.OBSIDIAN) {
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
            int var2 = this.bottomLeft.x + Facings.X_OFFSET[this.right] * var1;
            int var3 = this.bottomLeft.z + Facings.Z_OFFSET[this.right] * var1;

            for (int var4 = 0; var4 < this.height; var4++) {
                int var5 = this.bottomLeft.y + var4;
                this.world.setBlockWithMetadata(var2, var5, var3, Blocks.NETHER_PORTAL, this.axis, 2);
            }
        }
    }
}

