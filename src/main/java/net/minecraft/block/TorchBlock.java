package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

public class TorchBlock extends Block {
    protected TorchBlock(int var1) {
        super(var1, Material.DECORATION);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 2;
    }

    private boolean method_489(World var1, int var2, int var3, int var4) {
        if (var1.isTopSolid(var2, var3, var4)) {
            return true;
        }

        int var5 = var1.getBlock(var2, var3, var4);
        return var5 == Block.WOODEN_FENCE.id || var5 == Block.NETHER_BRICK_FENCE.id || var5 == Block.GLASS_BLOCK.id || var5 == Block.COBBLESTONE_WALL.id;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        if (var1.method_3656(var2 - 1, var3, var4, true)) {
            return true;
        } else if (var1.method_3656(var2 + 1, var3, var4, true)) {
            return true;
        } else if (var1.method_3656(var2, var3, var4 - 1, true)) {
            return true;
        } else {
            return var1.method_3656(var2, var3, var4 + 1, true) ? true : this.method_489(var1, var2, var3 - 1, var4);
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9;
        if (var5 == 1 && this.method_489(var1, var2, var3 - 1, var4)) {
            var10 = 5;
        }

        if (var5 == 2 && var1.method_3656(var2, var3, var4 + 1, true)) {
            var10 = 4;
        }

        if (var5 == 3 && var1.method_3656(var2, var3, var4 - 1, true)) {
            var10 = 3;
        }

        if (var5 == 4 && var1.method_3656(var2 + 1, var3, var4, true)) {
            var10 = 2;
        }

        if (var5 == 5 && var1.method_3656(var2 - 1, var3, var4, true)) {
            var10 = 1;
        }

        return var10;
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        super.onTick(var1, var2, var3, var4, var5);
        if (var1.getBlockData(var2, var3, var4) == 0) {
            this.breakNaturally(var1, var2, var3, var4);
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        if (var1.getBlockData(var2, var3, var4) == 0) {
            if (var1.method_3656(var2 - 1, var3, var4, true)) {
                var1.method_4718(var2, var3, var4, 1, 2);
            } else if (var1.method_3656(var2 + 1, var3, var4, true)) {
                var1.method_4718(var2, var3, var4, 2, 2);
            } else if (var1.method_3656(var2, var3, var4 - 1, true)) {
                var1.method_4718(var2, var3, var4, 3, 2);
            } else if (var1.method_3656(var2, var3, var4 + 1, true)) {
                var1.method_4718(var2, var3, var4, 4, 2);
            } else if (this.method_489(var1, var2, var3 - 1, var4)) {
                var1.method_4718(var2, var3, var4, 5, 2);
            }
        }

        this.method_490(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        this.method_4801(var1, var2, var3, var4, var5);
    }

    protected boolean method_4801(World var1, int var2, int var3, int var4, int var5) {
        if (this.method_490(var1, var2, var3, var4)) {
            int var6 = var1.getBlockData(var2, var3, var4);
            boolean var7 = false;
            if (!var1.method_3656(var2 - 1, var3, var4, true) && var6 == 1) {
                var7 = true;
            }

            if (!var1.method_3656(var2 + 1, var3, var4, true) && var6 == 2) {
                var7 = true;
            }

            if (!var1.method_3656(var2, var3, var4 - 1, true) && var6 == 3) {
                var7 = true;
            }

            if (!var1.method_3656(var2, var3, var4 + 1, true) && var6 == 4) {
                var7 = true;
            }

            if (!this.method_489(var1, var2, var3 - 1, var4) && var6 == 5) {
                var7 = true;
            }

            if (var7) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_4722(var2, var3, var4);
                return true;
            } else {
                return false;
            }
        } else {
            return true;
        }
    }

    protected boolean method_490(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            if (var1.getBlock(var2, var3, var4) == this.id) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_4722(var2, var3, var4);
            }

            return false;
        } else {
            return true;
        }
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        int var7 = var1.getBlockData(var2, var3, var4) & 7;
        float var8 = 0.15F;
        if (var7 == 1) {
            this.setBoundingBox(0.0F, 0.2F, 0.5F - var8, var8 * 2.0F, 0.8F, 0.5F + var8);
        } else if (var7 == 2) {
            this.setBoundingBox(1.0F - var8 * 2.0F, 0.2F, 0.5F - var8, 1.0F, 0.8F, 0.5F + var8);
        } else if (var7 == 3) {
            this.setBoundingBox(0.5F - var8, 0.2F, 0.0F, 0.5F + var8, 0.8F, var8 * 2.0F);
        } else if (var7 == 4) {
            this.setBoundingBox(0.5F - var8, 0.2F, 1.0F - var8 * 2.0F, 0.5F + var8, 0.8F, 1.0F);
        } else {
            var8 = 0.1F;
            this.setBoundingBox(0.5F - var8, 0.0F, 0.5F - var8, 0.5F + var8, 0.6F, 0.5F + var8);
        }

        return super.method_414(var1, var2, var3, var4, var5, var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        double var7 = var2 + 0.5F;
        double var9 = var3 + 0.7F;
        double var11 = var4 + 0.5F;
        double var13 = 0.22F;
        double var15 = 0.27F;
        if (var6 == 1) {
            var1.spawnParticle("smoke", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            var1.spawnParticle("flame", var7 - var15, var9 + var13, var11, 0.0, 0.0, 0.0);
        } else if (var6 == 2) {
            var1.spawnParticle("smoke", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
            var1.spawnParticle("flame", var7 + var15, var9 + var13, var11, 0.0, 0.0, 0.0);
        } else if (var6 == 3) {
            var1.spawnParticle("smoke", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
            var1.spawnParticle("flame", var7, var9 + var13, var11 - var15, 0.0, 0.0, 0.0);
        } else if (var6 == 4) {
            var1.spawnParticle("smoke", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
            var1.spawnParticle("flame", var7, var9 + var13, var11 + var15, 0.0, 0.0, 0.0);
        } else {
            var1.spawnParticle("smoke", var7, var9, var11, 0.0, 0.0, 0.0);
            var1.spawnParticle("flame", var7, var9, var11, 0.0, 0.0, 0.0);
        }
    }
}

