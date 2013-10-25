package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LeverBlock extends Block {
    protected LeverBlock() {
        super(Material.DECORATION);
        this.setItemGroup(ItemGroup.REDSTONE);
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
        return 12;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0 && var1.getBlock(var2, var3 + 1, var4).isFullCube()) {
            return true;
        } else if (var5 == 1 && World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4)) {
            return true;
        } else if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            return true;
        } else if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            return true;
        } else {
            return var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isFullCube() ? true : var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isFullCube();
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            return true;
        } else if (var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            return true;
        } else if (var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            return true;
        } else if (var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            return true;
        } else {
            return World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) ? true : var1.getBlock(var2, var3 + 1, var4).isFullCube();
        }
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = var9;
        int var11 = var10 & 8;
        var10 &= 7;
        byte var13 = -1;
        if (var5 == 0 && var1.getBlock(var2, var3 + 1, var4).isFullCube()) {
            var13 = 0;
        }

        if (var5 == 1 && World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4)) {
            var13 = 5;
        }

        if (var5 == 2 && var1.getBlock(var2, var3, var4 + 1).isFullCube()) {
            var13 = 4;
        }

        if (var5 == 3 && var1.getBlock(var2, var3, var4 - 1).isFullCube()) {
            var13 = 3;
        }

        if (var5 == 4 && var1.getBlock(var2 + 1, var3, var4).isFullCube()) {
            var13 = 2;
        }

        if (var5 == 5 && var1.getBlock(var2 - 1, var3, var4).isFullCube()) {
            var13 = 1;
        }

        return var13 + var11;
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = var1.getBlockData(var2, var3, var4);
        int var8 = var7 & 7;
        int var9 = var7 & 8;
        if (var8 == method_327(1)) {
            if ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.method_4718(var2, var3, var4, 5 | var9, 2);
            } else {
                var1.method_4718(var2, var3, var4, 6 | var9, 2);
            }
        } else if (var8 == method_327(0)) {
            if ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 1) == 0) {
                var1.method_4718(var2, var3, var4, 7 | var9, 2);
            } else {
                var1.method_4718(var2, var3, var4, 0 | var9, 2);
            }
        }
    }

    public static int method_327(int var0) {
        switch (var0) {
            case 0:
                return 0;
            case 1:
                return 5;
            case 2:
                return 4;
            case 3:
                return 3;
            case 4:
                return 2;
            case 5:
                return 1;
            default:
                return -1;
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (this.method_328(var1, var2, var3, var4)) {
            int var6 = var1.getBlockData(var2, var3, var4) & 7;
            boolean var7 = false;
            if (!var1.getBlock(var2 - 1, var3, var4).isFullCube() && var6 == 1) {
                var7 = true;
            }

            if (!var1.getBlock(var2 + 1, var3, var4).isFullCube() && var6 == 2) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 - 1).isFullCube() && var6 == 3) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3, var4 + 1).isFullCube() && var6 == 4) {
                var7 = true;
            }

            if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && var6 == 5) {
                var7 = true;
            }

            if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && var6 == 6) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3 + 1, var4).isFullCube() && var6 == 0) {
                var7 = true;
            }

            if (!var1.getBlock(var2, var3 + 1, var4).isFullCube() && var6 == 7) {
                var7 = true;
            }

            if (var7) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_4722(var2, var3, var4);
            }
        }
    }

    private boolean method_328(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4) & 7;
        float var6 = 0.1875F;
        if (var5 == 1) {
            this.setBoundingBox(0.0F, 0.2F, 0.5F - var6, var6 * 2.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 2) {
            this.setBoundingBox(1.0F - var6 * 2.0F, 0.2F, 0.5F - var6, 1.0F, 0.8F, 0.5F + var6);
        } else if (var5 == 3) {
            this.setBoundingBox(0.5F - var6, 0.2F, 0.0F, 0.5F + var6, 0.8F, var6 * 2.0F);
        } else if (var5 == 4) {
            this.setBoundingBox(0.5F - var6, 0.2F, 1.0F - var6 * 2.0F, 0.5F + var6, 0.8F, 1.0F);
        } else if (var5 == 5 || var5 == 6) {
            var6 = 0.25F;
            this.setBoundingBox(0.5F - var6, 0.0F, 0.5F - var6, 0.5F + var6, 0.6F, 0.5F + var6);
        } else if (var5 == 0 || var5 == 7) {
            var6 = 0.25F;
            this.setBoundingBox(0.5F - var6, 0.4F, 0.5F - var6, 0.5F + var6, 1.0F, 0.5F + var6);
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = var10 & 7;
        int var12 = 8 - (var10 & 8);
        var1.method_4718(var2, var3, var4, var11 + var12, 3);
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var12 > 0 ? 0.6F : 0.5F);
        var1.notifyOfNeighborChange(var2, var3, var4, this);
        if (var11 == 1) {
            var1.notifyOfNeighborChange(var2 - 1, var3, var4, this);
        } else if (var11 == 2) {
            var1.notifyOfNeighborChange(var2 + 1, var3, var4, this);
        } else if (var11 == 3) {
            var1.notifyOfNeighborChange(var2, var3, var4 - 1, this);
        } else if (var11 == 4) {
            var1.notifyOfNeighborChange(var2, var3, var4 + 1, this);
        } else if (var11 == 5 || var11 == 6) {
            var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
        } else if (var11 == 0 || var11 == 7) {
            var1.notifyOfNeighborChange(var2, var3 + 1, var4, this);
        }

        return true;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if ((var6 & 8) > 0) {
            var1.notifyOfNeighborChange(var2, var3, var4, this);
            int var7 = var6 & 7;
            if (var7 == 1) {
                var1.notifyOfNeighborChange(var2 - 1, var3, var4, this);
            } else if (var7 == 2) {
                var1.notifyOfNeighborChange(var2 + 1, var3, var4, this);
            } else if (var7 == 3) {
                var1.notifyOfNeighborChange(var2, var3, var4 - 1, this);
            } else if (var7 == 4) {
                var1.notifyOfNeighborChange(var2, var3, var4 + 1, this);
            } else if (var7 == 5 || var7 == 6) {
                var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
            } else if (var7 == 0 || var7 == 7) {
                var1.notifyOfNeighborChange(var2, var3 + 1, var4, this);
            }
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) > 0 ? 15 : 0;
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            return 0;
        } else {
            int var7 = var6 & 7;
            if (var7 == 0 && var5 == 0) {
                return 15;
            } else if (var7 == 7 && var5 == 0) {
                return 15;
            } else if (var7 == 6 && var5 == 1) {
                return 15;
            } else if (var7 == 5 && var5 == 1) {
                return 15;
            } else if (var7 == 4 && var5 == 2) {
                return 15;
            } else if (var7 == 3 && var5 == 3) {
                return 15;
            } else if (var7 == 2 && var5 == 4) {
                return 15;
            } else {
                return var7 == 1 && var5 == 5 ? 15 : 0;
            }
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }
}

