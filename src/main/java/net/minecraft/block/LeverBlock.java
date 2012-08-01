package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class LeverBlock extends Block {
    protected LeverBlock(int var1, int var2) {
        super(var1, var2, Material.DECORATION);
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
        if (var5 == 0 && var1.isBlockSolid(var2, var3 + 1, var4)) {
            return true;
        } else if (var5 == 1 && var1.isTopSolid(var2, var3 - 1, var4)) {
            return true;
        } else if (var5 == 2 && var1.isBlockSolid(var2, var3, var4 + 1)) {
            return true;
        } else if (var5 == 3 && var1.isBlockSolid(var2, var3, var4 - 1)) {
            return true;
        } else {
            return var5 == 4 && var1.isBlockSolid(var2 + 1, var3, var4) ? true : var5 == 5 && var1.isBlockSolid(var2 - 1, var3, var4);
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        if (var1.isBlockSolid(var2 - 1, var3, var4)) {
            return true;
        } else if (var1.isBlockSolid(var2 + 1, var3, var4)) {
            return true;
        } else if (var1.isBlockSolid(var2, var3, var4 - 1)) {
            return true;
        } else if (var1.isBlockSolid(var2, var3, var4 + 1)) {
            return true;
        } else {
            return var1.isTopSolid(var2, var3 - 1, var4) ? true : var1.isBlockSolid(var2, var3 + 1, var4);
        }
    }

    @Override
    public void method_409(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8) {
        int var9 = var1.getBlockData(var2, var3, var4);
        int var10 = var9 & 8;
        var9 &= 7;
        var9 = -1;
        if (var5 == 0 && var1.isBlockSolid(var2, var3 + 1, var4)) {
            var9 = var1.random.nextBoolean() ? 0 : 7;
        }

        if (var5 == 1 && var1.isTopSolid(var2, var3 - 1, var4)) {
            var9 = 5 + var1.random.nextInt(2);
        }

        if (var5 == 2 && var1.isBlockSolid(var2, var3, var4 + 1)) {
            var9 = 4;
        }

        if (var5 == 3 && var1.isBlockSolid(var2, var3, var4 - 1)) {
            var9 = 3;
        }

        if (var5 == 4 && var1.isBlockSolid(var2 + 1, var3, var4)) {
            var9 = 2;
        }

        if (var5 == 5 && var1.isBlockSolid(var2 - 1, var3, var4)) {
            var9 = 1;
        }

        if (var9 == -1) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
        } else {
            var1.method_3672(var2, var3, var4, var9 + var10);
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
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (this.method_328(var1, var2, var3, var4)) {
            int var6 = var1.getBlockData(var2, var3, var4) & 7;
            boolean var7 = false;
            if (!var1.isBlockSolid(var2 - 1, var3, var4) && var6 == 1) {
                var7 = true;
            }

            if (!var1.isBlockSolid(var2 + 1, var3, var4) && var6 == 2) {
                var7 = true;
            }

            if (!var1.isBlockSolid(var2, var3, var4 - 1) && var6 == 3) {
                var7 = true;
            }

            if (!var1.isBlockSolid(var2, var3, var4 + 1) && var6 == 4) {
                var7 = true;
            }

            if (!var1.isTopSolid(var2, var3 - 1, var4) && var6 == 5) {
                var7 = true;
            }

            if (!var1.isTopSolid(var2, var3 - 1, var4) && var6 == 6) {
                var7 = true;
            }

            if (!var1.isBlockSolid(var2, var3 + 1, var4) && var6 == 0) {
                var7 = true;
            }

            if (!var1.isBlockSolid(var2, var3 + 1, var4) && var6 == 7) {
                var7 = true;
            }

            if (var7) {
                this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
                var1.method_3690(var2, var3, var4, 0);
            }
        }
    }

    private boolean method_328(World var1, int var2, int var3, int var4) {
        if (!this.canPlaceBlockAt(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_3690(var2, var3, var4, 0);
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
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.onActivated(var1, var2, var3, var4, var5, 0, 0.0F, 0.0F, 0.0F);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        int var10 = var1.getBlockData(var2, var3, var4);
        int var11 = var10 & 7;
        int var12 = 8 - (var10 & 8);
        var1.method_3672(var2, var3, var4, var11 + var12);
        var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        var1.playSound(var2 + 0.5, var3 + 0.5, var4 + 0.5, "random.click", 0.3F, var12 > 0 ? 0.6F : 0.5F);
        var1.updateNeighbors(var2, var3, var4, this.id);
        if (var11 == 1) {
            var1.updateNeighbors(var2 - 1, var3, var4, this.id);
        } else if (var11 == 2) {
            var1.updateNeighbors(var2 + 1, var3, var4, this.id);
        } else if (var11 == 3) {
            var1.updateNeighbors(var2, var3, var4 - 1, this.id);
        } else if (var11 == 4) {
            var1.updateNeighbors(var2, var3, var4 + 1, this.id);
        } else if (var11 == 5 || var11 == 6) {
            var1.updateNeighbors(var2, var3 - 1, var4, this.id);
        } else if (var11 == 0 || var11 == 7) {
            var1.updateNeighbors(var2, var3 + 1, var4, this.id);
        }

        return true;
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        if ((var6 & 8) > 0) {
            var1.updateNeighbors(var2, var3, var4, this.id);
            int var7 = var6 & 7;
            if (var7 == 1) {
                var1.updateNeighbors(var2 - 1, var3, var4, this.id);
            } else if (var7 == 2) {
                var1.updateNeighbors(var2 + 1, var3, var4, this.id);
            } else if (var7 == 3) {
                var1.updateNeighbors(var2, var3, var4 - 1, this.id);
            } else if (var7 == 4) {
                var1.updateNeighbors(var2, var3, var4 + 1, this.id);
            } else if (var7 == 5 || var7 == 6) {
                var1.updateNeighbors(var2, var3 - 1, var4, this.id);
            } else if (var7 == 0 || var7 == 7) {
                var1.updateNeighbors(var2, var3 + 1, var4, this.id);
            }
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean method_426(BlockView var1, int var2, int var3, int var4, int var5) {
        return (var1.getBlockData(var2, var3, var4) & 8) > 0;
    }

    @Override
    public boolean method_444(World var1, int var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        if ((var6 & 8) == 0) {
            return false;
        } else {
            int var7 = var6 & 7;
            if (var7 == 0 && var5 == 0) {
                return true;
            } else if (var7 == 7 && var5 == 0) {
                return true;
            } else if (var7 == 6 && var5 == 1) {
                return true;
            } else if (var7 == 5 && var5 == 1) {
                return true;
            } else if (var7 == 4 && var5 == 2) {
                return true;
            } else if (var7 == 3 && var5 == 3) {
                return true;
            } else {
                return var7 == 2 && var5 == 4 ? true : var7 == 1 && var5 == 5;
            }
        }
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }
}

