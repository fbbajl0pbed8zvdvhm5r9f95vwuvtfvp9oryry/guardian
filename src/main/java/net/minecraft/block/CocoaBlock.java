package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Axis;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class CocoaBlock extends FacingBlock implements Growable {
    @Environment(EnvType.CLIENT)
    private Texture[] field_5535;

    public CocoaBlock() {
        super(Material.PLANT);
        this.setTickRandomly(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return this.field_5535[2];
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4747(int var1) {
        if (var1 < 0 || var1 >= this.field_5535.length) {
            var1 = this.field_5535.length - 1;
        }

        return this.field_5535[var1];
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, getById(0), 0, 2);
        } else if (var1.random.nextInt(5) == 0) {
            int var6 = var1.getBlockData(var2, var3, var4);
            int var7 = method_292(var6);
            if (var7 < 2) {
                var1.method_4718(var2, var3, var4, ++var7 << 2 | getRotation(var6), 2);
            }
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        int var5 = getRotation(var1.getBlockData(var2, var3, var4));
        var2 += Axis.OFFSET_X[var5];
        var4 += Axis.OFFSET_Z[var5];
        Block var6 = var1.getBlock(var2, var3, var4);
        return var6 == Blocks.LOG && LogBlock.method_495(var1.getBlockData(var2, var3, var4)) == 3;
    }

    @Override
    public int getBlockType() {
        return 28;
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
    public Box getBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getBoundingBox(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getRenderBoundingBox(World var1, int var2, int var3, int var4) {
        this.onRender(var1, var2, var3, var4);
        return super.getRenderBoundingBox(var1, var2, var3, var4);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = getRotation(var5);
        int var7 = method_292(var5);
        int var8 = 4 + var7 * 2;
        int var9 = 5 + var7 * 2;
        float var10 = var8 / 2.0F;
        switch (var6) {
            case 0:
                this.setBoundingBox((8.0F - var10) / 16.0F, (12.0F - var9) / 16.0F, (15.0F - var8) / 16.0F, (8.0F + var10) / 16.0F, 0.75F, 0.9375F);
                break;
            case 1:
                this.setBoundingBox(0.0625F, (12.0F - var9) / 16.0F, (8.0F - var10) / 16.0F, (1.0F + var8) / 16.0F, 0.75F, (8.0F + var10) / 16.0F);
                break;
            case 2:
                this.setBoundingBox((8.0F - var10) / 16.0F, (12.0F - var9) / 16.0F, 0.0625F, (8.0F + var10) / 16.0F, 0.75F, (1.0F + var8) / 16.0F);
                break;
            case 3:
                this.setBoundingBox((15.0F - var8) / 16.0F, (12.0F - var9) / 16.0F, (8.0F - var10) / 16.0F, 0.9375F, 0.75F, (8.0F + var10) / 16.0F);
        }
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 0) % 4;
        var1.method_4718(var2, var3, var4, var7, 2);
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (var5 == 1 || var5 == 0) {
            var5 = 2;
        }

        return Axis.OPPOSITE[Axis.DIRECTION_TO_AXIS[var5]];
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.setBlock(var2, var3, var4, getById(0), 0, 2);
        }
    }

    public static int method_292(int var0) {
        return (var0 & 12) >> 2;
    }

    @Override
    public void method_410(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        int var8 = method_292(var5);
        byte var9 = 1;
        if (var8 >= 2) {
            var9 = 3;
        }

        for (int var10 = 0; var10 < var9; var10++) {
            this.method_422(var1, var2, var3, var4, new ItemStack(Items.DYE, 1, 3));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Items.DYE;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        return 3;
    }

    @Override
    public boolean method_6460(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        int var7 = method_292(var6);
        return var7 < 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5535 = new Texture[3];

        for (int var2 = 0; var2 < this.field_5535.length; var2++) {
            this.field_5535[var2] = var1.registerTexture(this.getTextureName() + "_stage_" + var2);
        }
    }

    @Override
    public boolean method_6461(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void method_6462(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockData(var3, var4, var5);
        int var7 = FacingBlock.getRotation(var6);
        int var8 = method_292(var6);
        var1.method_4718(var3, var4, var5, ++var8 << 2 | var7, 2);
    }
}

