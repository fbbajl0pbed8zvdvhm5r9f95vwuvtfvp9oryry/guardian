package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class TrapdoorBlock extends Block {
    protected TrapdoorBlock(int var1, Material var2) {
        super(var1, var2);
        this.field_439 = 84;
        if (var2 == Material.IRON) {
            this.field_439++;
        }

        float var3 = 0.5F;
        float var4 = 1.0F;
        this.setBoundingBox(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, var4, 0.5F + var3);
        this.setItemGroup(ItemGroup.REDSTONE);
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
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return !method_493(var1.getBlockData(var2, var3, var4));
    }

    @Override
    public int getBlockType() {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.method_492(var1.getBlockData(var2, var3, var4));
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.1875F;
        this.setBoundingBox(0.0F, 0.5F - var1 / 2.0F, 0.0F, 1.0F, 0.5F + var1 / 2.0F, 1.0F);
    }

    public void method_492(int var1) {
        float var2 = 0.1875F;
        if ((var1 & 8) != 0) {
            this.setBoundingBox(0.0F, 1.0F - var2, 0.0F, 1.0F, 1.0F, 1.0F);
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var2, 1.0F);
        }

        if (method_493(var1)) {
            if ((var1 & 3) == 0) {
                this.setBoundingBox(0.0F, 0.0F, 1.0F - var2, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 1) {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var2);
            }

            if ((var1 & 3) == 2) {
                this.setBoundingBox(1.0F - var2, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            }

            if ((var1 & 3) == 3) {
                this.setBoundingBox(0.0F, 0.0F, 0.0F, var2, 1.0F, 1.0F);
            }
        }
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (this.material == Material.IRON) {
            return true;
        }

        int var10 = var1.getBlockData(var2, var3, var4);
        var1.method_3672(var2, var3, var4, var10 ^ 4);
        var1.dispatchEvent(var5, 1003, var2, var3, var4, 0);
        return true;
    }

    public void method_491(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        boolean var7 = (var6 & 4) > 0;
        if (var7 != var5) {
            var1.method_3672(var2, var3, var4, var6 ^ 4);
            var1.dispatchEvent(null, 1003, var2, var3, var4, 0);
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (!var1.isClient) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = var2;
            int var8 = var4;
            if ((var6 & 3) == 0) {
                var8++;
            }

            if ((var6 & 3) == 1) {
                var8--;
            }

            if ((var6 & 3) == 2) {
                var7++;
            }

            if ((var6 & 3) == 3) {
                var7--;
            }

            if (!method_494(var1.getBlock(var7, var3, var8))) {
                var1.method_3690(var2, var3, var4, 0);
                this.canStayPlaced(var1, var2, var3, var4, var6, 0);
            }

            boolean var9 = var1.isAnyFacePowered(var2, var3, var4);
            if (var9 || var5 > 0 && Block.BLOCKS[var5].emitsRedstonePower()) {
                this.method_491(var1, var2, var3, var4, var9);
            }
        }
    }

    @Override
    public BlockHitResult method_414(World var1, int var2, int var3, int var4, Vec3d var5, Vec3d var6) {
        this.onRender(var1, var2, var3, var4);
        return super.method_414(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        byte var10 = 0;
        if (var5 == 2) {
            var10 = 0;
        }

        if (var5 == 3) {
            var10 = 1;
        }

        if (var5 == 4) {
            var10 = 2;
        }

        if (var5 == 5) {
            var10 = 3;
        }

        if (var5 != 1 && var5 != 0 && var7 > 0.5F) {
            var10 |= 8;
        }

        return var10;
    }

    @Override
    public boolean method_428(World var1, int var2, int var3, int var4, int var5) {
        if (var5 == 0) {
            return false;
        }

        if (var5 == 1) {
            return false;
        }

        if (var5 == 2) {
            var4++;
        }

        if (var5 == 3) {
            var4--;
        }

        if (var5 == 4) {
            var2++;
        }

        if (var5 == 5) {
            var2--;
        }

        return method_494(var1.getBlock(var2, var3, var4));
    }

    public static boolean method_493(int var0) {
        return (var0 & 4) != 0;
    }

    private static boolean method_494(int var0) {
        if (var0 <= 0) {
            return false;
        }

        Block var1 = Block.BLOCKS[var0];
        return var1 != null && var1.material.isOpaque() && var1.renderAsNormalBlock()
            || var1 == Block.GLOWSTONE
            || var1 instanceof SlabBlock
            || var1 instanceof StairsBlock;
    }
}

