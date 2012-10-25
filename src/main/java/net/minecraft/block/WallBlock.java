package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class WallBlock extends Block {
    public static final String[] field_5016 = new String[]{"normal", "mossy"};

    public WallBlock(int var1, Block var2) {
        super(var1, var2.field_439, var2.material);
        this.setStrength(var2.hardness);
        this.setResistance(var2.blastResistance / 3.0F);
        this.setBlockSoundGroup(var2.soundGroup);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int method_396(int var1, int var2) {
        return var2 == 1 ? Block.MOSSY_COBBLESTONE.field_439 : super.method_395(var1);
    }

    @Override
    public int getBlockType() {
        return 32;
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
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        boolean var5 = this.method_4195(var1, var2, var3, var4 - 1);
        boolean var6 = this.method_4195(var1, var2, var3, var4 + 1);
        boolean var7 = this.method_4195(var1, var2 - 1, var3, var4);
        boolean var8 = this.method_4195(var1, var2 + 1, var3, var4);
        float var9 = 0.25F;
        float var10 = 0.75F;
        float var11 = 0.25F;
        float var12 = 0.75F;
        float var13 = 1.0F;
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

        if (var5 && var6 && !var7 && !var8) {
            var13 = 0.8125F;
            var9 = 0.3125F;
            var10 = 0.6875F;
        } else if (!var5 && !var6 && var7 && var8) {
            var13 = 0.8125F;
            var11 = 0.3125F;
            var12 = 0.6875F;
        }

        this.setBoundingBox(var9, 0.0F, var11, var10, var13, var12);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        boolean var5 = this.method_4195(var1, var2, var3, var4 - 1);
        boolean var6 = this.method_4195(var1, var2, var3, var4 + 1);
        boolean var7 = this.method_4195(var1, var2 - 1, var3, var4);
        boolean var8 = this.method_4195(var1, var2 + 1, var3, var4);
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

    public boolean method_4195(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlock(var2, var3, var4);
        if (var5 != this.id && var5 != Block.FENCE_GATE.id) {
            Block var6 = Block.BLOCKS[var5];
            return var6 != null && var6.material.isOpaque() && var6.renderAsNormalBlock() ? var6.material != Material.PUMPKIN : false;
        } else {
            return true;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(int var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 0 ? super.shouldRenderSide(var1, var2, var3, var4, var5) : true;
    }
}

