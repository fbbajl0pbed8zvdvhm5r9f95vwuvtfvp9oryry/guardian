package net.minecraft.util;

import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.NetherPortalBlock;
import net.minecraft.block.material.Material;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class class_1763 {
    private final World field_7473;
    private final int field_7474;
    private final int field_7475;
    private final int field_7476;
    private int field_7477 = 0;
    private BlockPos field_7478;
    private int field_7479;
    private int field_7480;

    public class_1763(World var1, int var2, int var3, int var4, int var5) {
        this.field_7473 = var1;
        this.field_7474 = var5;
        this.field_7476 = NetherPortalBlock.field_7472[var5][0];
        this.field_7475 = NetherPortalBlock.field_7472[var5][1];
        int var6 = var3;

        while (var3 > var6 - 21 && var3 > 0 && this.method_6502(var1.getBlock(var2, var3 - 1, var4))) {
            var3--;
        }

        int var7 = this.method_6501(var2, var3, var4, this.field_7476) - 1;
        if (var7 >= 0) {
            this.field_7478 = new BlockPos(var2 + var7 * Axis.OFFSET_X[this.field_7476], var3, var4 + var7 * Axis.OFFSET_Z[this.field_7476]);
            this.field_7480 = this.method_6501(this.field_7478.x, this.field_7478.y, this.field_7478.z, this.field_7475);
            if (this.field_7480 < 2 || this.field_7480 > 21) {
                this.field_7478 = null;
                this.field_7480 = 0;
            }
        }

        if (this.field_7478 != null) {
            this.field_7479 = this.method_6500();
        }
    }

    protected int method_6501(int var1, int var2, int var3, int var4) {
        int var6 = Axis.OFFSET_X[var4];
        int var7 = Axis.OFFSET_Z[var4];

        int var5;
        for (var5 = 0; var5 < 22; var5++) {
            Block var8 = this.field_7473.getBlock(var1 + var6 * var5, var2, var3 + var7 * var5);
            if (!this.method_6502(var8)) {
                break;
            }

            Block var9 = this.field_7473.getBlock(var1 + var6 * var5, var2 - 1, var3 + var7 * var5);
            if (var9 != Blocks.OBSIDIAN) {
                break;
            }
        }

        Block var10 = this.field_7473.getBlock(var1 + var6 * var5, var2, var3 + var7 * var5);
        return var10 == Blocks.OBSIDIAN ? var5 : 0;
    }

    protected int method_6500() {
        label56:
        for (this.field_7479 = 0; this.field_7479 < 21; this.field_7479++) {
            int var1 = this.field_7478.y + this.field_7479;

            for (int var2 = 0; var2 < this.field_7480; var2++) {
                int var3 = this.field_7478.x + var2 * Axis.OFFSET_X[NetherPortalBlock.field_7472[this.field_7474][1]];
                int var4 = this.field_7478.z + var2 * Axis.OFFSET_Z[NetherPortalBlock.field_7472[this.field_7474][1]];
                Block var5 = this.field_7473.getBlock(var3, var1, var4);
                if (!this.method_6502(var5)) {
                    break label56;
                }

                if (var5 == Blocks.NETHER_PORTAL) {
                    this.field_7477++;
                }

                if (var2 == 0) {
                    var5 = this.field_7473
                        .getBlock(
                            var3 + Axis.OFFSET_X[NetherPortalBlock.field_7472[this.field_7474][0]],
                            var1,
                            var4 + Axis.OFFSET_Z[NetherPortalBlock.field_7472[this.field_7474][0]]
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                } else if (var2 == this.field_7480 - 1) {
                    var5 = this.field_7473
                        .getBlock(
                            var3 + Axis.OFFSET_X[NetherPortalBlock.field_7472[this.field_7474][1]],
                            var1,
                            var4 + Axis.OFFSET_Z[NetherPortalBlock.field_7472[this.field_7474][1]]
                        );
                    if (var5 != Blocks.OBSIDIAN) {
                        break label56;
                    }
                }
            }
        }

        for (int var6 = 0; var6 < this.field_7480; var6++) {
            int var7 = this.field_7478.x + var6 * Axis.OFFSET_X[NetherPortalBlock.field_7472[this.field_7474][1]];
            int var8 = this.field_7478.y + this.field_7479;
            int var9 = this.field_7478.z + var6 * Axis.OFFSET_Z[NetherPortalBlock.field_7472[this.field_7474][1]];
            if (this.field_7473.getBlock(var7, var8, var9) != Blocks.OBSIDIAN) {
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
            int var2 = this.field_7478.x + Axis.OFFSET_X[this.field_7475] * var1;
            int var3 = this.field_7478.z + Axis.OFFSET_Z[this.field_7475] * var1;

            for (int var4 = 0; var4 < this.field_7479; var4++) {
                int var5 = this.field_7478.y + var4;
                this.field_7473.setBlock(var2, var5, var3, Blocks.NETHER_PORTAL, this.field_7474, 2);
            }
        }
    }
}

