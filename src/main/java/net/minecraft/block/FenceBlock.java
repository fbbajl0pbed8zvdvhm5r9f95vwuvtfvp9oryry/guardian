package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class FenceBlock extends Block {
    public FenceBlock(int var1, int var2) {
        super(var1, var2, Material.WOOD);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    public FenceBlock(int var1, int var2, Material var3) {
        super(var1, var2, var3);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        boolean var5 = this.method_314(var1, var2, var3, var4 - 1);
        boolean var6 = this.method_314(var1, var2, var3, var4 + 1);
        boolean var7 = this.method_314(var1, var2 - 1, var3, var4);
        boolean var8 = this.method_314(var1, var2 + 1, var3, var4);
        float var9 = 0.375F;
        float var10 = 0.625F;
        float var11 = 0.375F;
        float var12 = 0.625F;
        if (var5) {
            var11 = 0.0F;
        }

        if (var6) {
            var12 = 1.0F;
        }

        if (var7) {
            var9 = 0.0F;
        }

        if (var8) {
            var10 = 1.0F;
        }

        return Box.getLocalPool().getOrCreate(var2 + var9, var3, var4 + var11, var2 + var10, var3 + 1.5F, var4 + var12);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        boolean var5 = this.method_314(var1, var2, var3, var4 - 1);
        boolean var6 = this.method_314(var1, var2, var3, var4 + 1);
        boolean var7 = this.method_314(var1, var2 - 1, var3, var4);
        boolean var8 = this.method_314(var1, var2 + 1, var3, var4);
        float var9 = 0.375F;
        float var10 = 0.625F;
        float var11 = 0.375F;
        float var12 = 0.625F;
        if (var5) {
            var11 = 0.0F;
        }

        if (var6) {
            var12 = 1.0F;
        }

        if (var7) {
            var9 = 0.0F;
        }

        if (var8) {
            var10 = 1.0F;
        }

        this.setBoundingBox(var9, 0.0F, var11, var10, 1.0F, var12);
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
        return false;
    }

    @Override
    public int getBlockType() {
        return 11;
    }

    public boolean method_314(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 != this.id && var5 != Block.FENCE_GATE.id) {
            Block var6 = Block.BLOCKS[var5];
            return var6 != null && var6.material.isOpaque() && var6.renderAsNormalBlock() ? var6.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    public static boolean method_313(int var0) {
        return var0 == Block.WOODEN_FENCE.id || var0 == Block.NETHER_BRICK_FENCE.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 != 1 && var5 != 0 ? true : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }
}

