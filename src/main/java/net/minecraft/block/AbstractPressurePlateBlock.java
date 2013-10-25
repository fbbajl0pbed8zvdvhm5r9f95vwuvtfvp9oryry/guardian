package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public abstract class AbstractPressurePlateBlock extends Block {
    private String field_5515;

    protected AbstractPressurePlateBlock(String var1, Material var2) {
        super(var2);
        this.field_5515 = var1;
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setTickRandomly(true);
        this.method_4732(this.method_4735(15));
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.method_4732(var1.getBlockData(var2, var3, var4));
    }

    protected void method_4732(int var1) {
        boolean var2 = this.method_4734(var1) > 0;
        float var3 = 0.0625F;
        if (var2) {
            this.setBoundingBox(var3, 0.0F, var3, 1.0F - var3, 0.03125F, 1.0F - var3);
        } else {
            this.setBoundingBox(var3, 0.0F, var3, 1.0F - var3, 0.0625F, 1.0F - var3);
        }
    }

    @Override
    public int getTickRate(World var1) {
        return 20;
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
    public boolean method_446(BlockView var1, int var2, int var3, int var4) {
        return true;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) || FenceBlock.method_6484(var1.getBlock(var2, var3 - 1, var4));
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        boolean var6 = false;
        if (!World.canBuildOnTopOfBlock(var1, var2, var3 - 1, var4) && !FenceBlock.method_6484(var1.getBlock(var2, var3 - 1, var4))) {
            var6 = true;
        }

        if (var6) {
            this.canStayPlaced(var1, var2, var3, var4, var1.getBlockData(var2, var3, var4), 0);
            var1.method_4722(var2, var3, var4);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            int var6 = this.method_4734(var1.getBlockData(var2, var3, var4));
            if (var6 > 0) {
                this.method_4731(var1, var2, var3, var4, var6);
            }
        }
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        if (!var1.isClient) {
            int var6 = this.method_4734(var1.getBlockData(var2, var3, var4));
            if (var6 == 0) {
                this.method_4731(var1, var2, var3, var4, var6);
            }
        }
    }

    protected void method_4731(World var1, int var2, int var3, int var4, int var5) {
        int var6 = this.method_4736(var1, var2, var3, var4);
        boolean var7 = var5 > 0;
        boolean var8 = var6 > 0;
        if (var5 != var6) {
            var1.method_4718(var2, var3, var4, this.method_4735(var6), 2);
            this.method_4733(var1, var2, var3, var4);
            var1.onRenderRegionUpdate(var2, var3, var4, var2, var3, var4);
        }

        if (!var8 && var7) {
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.5F);
        } else if (var8 && !var7) {
            var1.playSound(var2 + 0.5, var3 + 0.1, var4 + 0.5, "random.click", 0.3F, 0.6F);
        }

        if (var8) {
            var1.method_3599(var2, var3, var4, this, this.getTickRate(var1));
        }
    }

    protected Box method_4730(int var1, int var2, int var3) {
        float var4 = 0.125F;
        return Box.method_22400().method_22403(var1 + var4, var2, var3 + var4, var1 + 1 - var4, var2 + 0.25, var3 + 1 - var4);
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (this.method_4734(var6) > 0) {
            this.method_4733(var1, var2, var3, var4);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    protected void method_4733(World var1, int var2, int var3, int var4) {
        var1.notifyOfNeighborChange(var2, var3, var4, this);
        var1.notifyOfNeighborChange(var2, var3 - 1, var4, this);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return this.method_4734(var1.getBlockData(var2, var3, var4));
    }

    @Override
    public int getStrongRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? this.method_4734(var1.getBlockData(var2, var3, var4)) : 0;
    }

    @Override
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public void setBlockItemBounds() {
        float var1 = 0.5F;
        float var2 = 0.125F;
        float var3 = 0.5F;
        this.setBoundingBox(0.5F - var1, 0.5F - var2, 0.5F - var3, 0.5F + var1, 0.5F + var2, 0.5F + var3);
    }

    @Override
    public int getPistonInteractionType() {
        return 1;
    }

    protected abstract int method_4736(World world, int i, int j, int k);

    protected abstract int method_4734(int i);

    protected abstract int method_4735(int i);

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.field_5515);
    }
}

