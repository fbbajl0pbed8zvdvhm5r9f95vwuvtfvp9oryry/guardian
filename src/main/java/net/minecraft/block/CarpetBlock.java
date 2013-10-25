package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CarpetBlock extends Block {
    protected CarpetBlock() {
        super(Material.CARPET);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        this.setTickRandomly(true);
        this.setItemGroup(ItemGroup.DECORATIONS);
        this.setBoundingBoxWithData(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Blocks.WOOL.getTexture(var1, var2);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        byte var5 = 0;
        float var6 = 0.0625F;
        return Box.method_22400()
            .method_22403(
                var2 + this.boundingBoxMinX,
                var3 + this.boundingBoxMinY,
                var4 + this.boundingBoxMinZ,
                var2 + this.boundingBoxMaxX,
                var3 + var5 * var6,
                var4 + this.boundingBoxMaxZ
            );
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
    public void setBlockItemBounds() {
        this.setBoundingBoxWithData(0);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBoxWithData(var1.getBlockData(var2, var3, var4));
    }

    protected void setBoundingBoxWithData(int var1) {
        byte var2 = 0;
        float var3 = 1 * (1 + var2) / 16.0F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && this.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        this.method_5548(var1, var2, var3, var4);
    }

    private boolean method_5548(World var1, int var2, int var3, int var4) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return !var1.isAir(var2, var3 - 1, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }

    @Override
    public int method_431(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

