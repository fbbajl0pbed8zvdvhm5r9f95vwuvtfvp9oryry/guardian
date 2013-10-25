package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CakeBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Texture field_5525;
    @Environment(EnvType.CLIENT)
    private Texture field_5526;
    @Environment(EnvType.CLIENT)
    private Texture field_5527;

    protected CakeBlock() {
        super(Material.CAKE);
        this.setTickRandomly(true);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        this.setBoundingBox(var7, 0.0F, var6, 1.0F - var6, var8, 1.0F - var6);
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.setBoundingBox(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        return Box.method_22400().method_22403(var2 + var7, var3, var4 + var6, var2 + 1 - var6, var3 + var8 - var6, var4 + 1 - var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        return Box.method_22400().method_22403(var2 + var7, var3, var4 + var6, var2 + 1 - var6, var3 + var8, var4 + 1 - var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5525;
        } else if (var1 == 0) {
            return this.field_5526;
        } else {
            return var2 > 0 && var1 == 4 ? this.field_5527 : this.side;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.getTextureName() + "_side");
        this.field_5527 = var1.registerTexture(this.getTextureName() + "_inner");
        this.field_5525 = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5526 = var1.registerTexture(this.getTextureName() + "_bottom");
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        this.method_286(var1, var2, var3, var4, var5);
        return true;
    }

    @Override
    public void onBlockBreakStart(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.method_286(var1, var2, var3, var4, var5);
    }

    private void method_286(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (var5.canConsume(false)) {
            var5.getHungerManager().add(2, 0.1F);
            int var6 = var1.getBlockData(var2, var3, var4) + 1;
            if (var6 >= 6) {
                var1.method_4722(var2, var3, var4);
            } else {
                var1.method_4718(var2, var3, var4, var6, 2);
            }
        }
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return !super.canPlaceBlockAt(var1, var2, var3, var4) ? false : this.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        return var1.getBlock(var2, var3 - 1, var4).getMaterial().isSolid();
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.CAKE;
    }
}

