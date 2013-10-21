package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Facings;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    @Environment(EnvType.CLIENT)
    private Sprite[] cocoaSprite;

    public CocoaBlock() {
        super(Material.PLANT);
        this.setTicksRandomly(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return this.cocoaSprite[2];
    }

    @Environment(EnvType.CLIENT)
    public Sprite setSprite(int var1) {
        if (var1 < 0 || var1 >= this.cocoaSprite.length) {
            var1 = this.cocoaSprite.length - 1;
        }

        return this.cocoaSprite[var1];
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlockWithMetadata(var2, var3, var4, byId(0), 0, 2);
        } else if (var1.random.nextInt(5) == 0) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            int var7 = getNextGrowthStage(var6);
            if (var7 < 2) {
                var1.setBlockMetadata(var2, var3, var4, ++var7 << 2 | getFacing(var6), 2);
            }
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        int var5 = getFacing(var1.getBlockMetadata(var2, var3, var4));
        var2 += Facings.X_OFFSET[var5];
        var4 += Facings.Z_OFFSET[var5];
        Block var6 = var1.getBlock(var2, var3, var4);
        return var6 == Blocks.LOG && AbstractLogBlock.getLogAxis(var1.getBlockMetadata(var2, var3, var4)) == 3;
    }

    @Override
    public int getRenderType() {
        return 28;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getCollisionShape(var1, var2, var3, var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        this.updateShape(var1, var2, var3, var4);
        return super.getOutlineShape(var1, var2, var3, var4);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        int var6 = getFacing(var5);
        int var7 = getNextGrowthStage(var5);
        int var8 = 4 + var7 * 2;
        int var9 = 5 + var7 * 2;
        float var10 = var8 / 2.0F;
        switch (var6) {
            case 0:
                this.setShape((8.0F - var10) / 16.0F, (12.0F - var9) / 16.0F, (15.0F - var8) / 16.0F, (8.0F + var10) / 16.0F, 0.75F, 0.9375F);
                break;
            case 1:
                this.setShape(0.0625F, (12.0F - var9) / 16.0F, (8.0F - var10) / 16.0F, (1.0F + var8) / 16.0F, 0.75F, (8.0F + var10) / 16.0F);
                break;
            case 2:
                this.setShape((8.0F - var10) / 16.0F, (12.0F - var9) / 16.0F, 0.0625F, (8.0F + var10) / 16.0F, 0.75F, (1.0F + var8) / 16.0F);
                break;
            case 3:
                this.setShape((15.0F - var8) / 16.0F, (12.0F - var9) / 16.0F, (8.0F - var10) / 16.0F, 0.9375F, 0.75F, (8.0F + var10) / 16.0F);
        }
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 0) % 4;
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
    }

    @Override
    public int getPlacementMetadata(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        if (var5 == 1 || var5 == 0) {
            var5 = 2;
        }

        return Facings.OPPOSITE[Facings.FROM_DIR[var5]];
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.setBlockWithMetadata(var2, var3, var4, byId(0), 0, 2);
        }
    }

    public static int getNextGrowthStage(int var0) {
        return (var0 & 12) >> 2;
    }

    @Override
    public void dropItems(World var1, int var2, int var3, int var4, int var5, float var6, int var7) {
        int var8 = getNextGrowthStage(var5);
        byte var9 = 1;
        if (var8 >= 2) {
            var9 = 3;
        }

        for (int var10 = 0; var10 < var9; var10++) {
            this.dropItem(var1, var2, var3, var4, new ItemStack(Items.DYE, 1, 3));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.DYE;
    }

    @Override
    public int getPickItemMetadata(World var1, int var2, int var3, int var4) {
        return 3;
    }

    @Override
    public boolean canGrow(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = var1.getBlockMetadata(var2, var3, var4);
        int var7 = getNextGrowthStage(var6);
        return var7 < 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.cocoaSprite = new Sprite[3];

        for (int var2 = 0; var2 < this.cocoaSprite.length; var2++) {
            this.cocoaSprite[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = var1.getBlockMetadata(var3, var4, var5);
        int var7 = HorizontalFacingBlock.getFacing(var6);
        int var8 = getNextGrowthStage(var6);
        var1.setBlockMetadata(var3, var4, var5, ++var8 << 2 | var7, 2);
    }
}

