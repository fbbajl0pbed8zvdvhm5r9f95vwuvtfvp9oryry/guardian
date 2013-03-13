package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class AbstractSignBlock extends BlockWithEntity {
    private Class blockEntityClass;
    private boolean field_321;

    protected AbstractSignBlock(int var1, Class var2, boolean var3) {
        super(var1, Material.WOOD);
        this.field_321 = var3;
        this.blockEntityClass = var2;
        float var4 = 0.25F;
        float var5 = 1.0F;
        this.setBoundingBox(0.5F - var4, 0.0F, 0.5F - var4, 0.5F + var4, var5, 0.5F + var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return Block.PLANKS.getSideTexture(var1);
    }

    @Override
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        return null;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        if (!this.field_321) {
            int var5 = var1.getBlockData(var2, var3, var4);
            float var6 = 0.28125F;
            float var7 = 0.78125F;
            float var8 = 0.0F;
            float var9 = 1.0F;
            float var10 = 0.125F;
            this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
            if (var5 == 2) {
                this.setBoundingBox(var8, var6, 1.0F - var10, var9, var7, 1.0F);
            }

            if (var5 == 3) {
                this.setBoundingBox(var8, var6, 0.0F, var9, var7, var10);
            }

            if (var5 == 4) {
                this.setBoundingBox(1.0F - var10, var6, var8, 1.0F, var7, var9);
            }

            if (var5 == 5) {
                this.setBoundingBox(0.0F, var6, var8, var10, var7, var9);
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public int getBlockType() {
        return -1;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        try {
            return (BlockEntity)this.blockEntityClass.newInstance();
        } catch (Exception var3) {
            throw new RuntimeException(var3);
        }
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Item.SIGN.id;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = false;
        if (this.field_321) {
            if (!var1.getMaterial(var2, var3 - 1, var4).isSolid()) {
                var6 = true;
            }
        } else {
            int var7 = var1.getBlockData(var2, var3, var4);
            var6 = true;
            if (var7 == 2 && var1.getMaterial(var2, var3, var4 + 1).isSolid()) {
                var6 = false;
            }

            if (var7 == 3 && var1.getMaterial(var2, var3, var4 - 1).isSolid()) {
                var6 = false;
            }

            if (var7 == 4 && var1.getMaterial(var2 + 1, var3, var4).isSolid()) {
                var6 = false;
            }

            if (var7 == 5 && var1.getMaterial(var2 - 1, var3, var4).isSolid()) {
                var6 = false;
            }
        }

        if (var6) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
        }

        super.onNeighborUpdate(var1, var2, var3, var4, var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_407(World var1, int var2, int var3, int var4) {
        return Item.SIGN.id;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
    }
}

