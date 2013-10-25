package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class PaneBlock extends Block {
    private final String field_5608;
    private final boolean canDrop;
    private final String field_5609;
    @Environment(EnvType.CLIENT)
    private Texture field_5610;

    protected PaneBlock(String var1, String var2, Material var3, boolean var4) {
        super(var3);
        this.field_5608 = var2;
        this.canDrop = var4;
        this.field_5609 = var1;
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return !this.canDrop ? null : super.method_398(var1, var2, var3);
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
        return this.material == Material.GLASS ? 41 : 18;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this ? false : super.shouldRenderSide(var1, var2, var3, var4, var5);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        boolean var8 = this.canConnectToGlass(var1.getBlock(var2, var3, var4 - 1));
        boolean var9 = this.canConnectToGlass(var1.getBlock(var2, var3, var4 + 1));
        boolean var10 = this.canConnectToGlass(var1.getBlock(var2 - 1, var3, var4));
        boolean var11 = this.canConnectToGlass(var1.getBlock(var2 + 1, var3, var4));
        if ((!var10 || !var11) && (var10 || var11 || var8 || var9)) {
            if (var10 && !var11) {
                this.setBoundingBox(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
            } else if (!var10 && var11) {
                this.setBoundingBox(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
            }
        } else {
            this.setBoundingBox(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }

        if ((!var8 || !var9) && (var10 || var11 || var8 || var9)) {
            if (var8 && !var9) {
                this.setBoundingBox(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
            } else if (!var8 && var9) {
                this.setBoundingBox(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
            }
        } else {
            this.setBoundingBox(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        float var5 = 0.4375F;
        float var6 = 0.5625F;
        float var7 = 0.4375F;
        float var8 = 0.5625F;
        boolean var9 = this.canConnectToGlass(var1.getBlock(var2, var3, var4 - 1));
        boolean var10 = this.canConnectToGlass(var1.getBlock(var2, var3, var4 + 1));
        boolean var11 = this.canConnectToGlass(var1.getBlock(var2 - 1, var3, var4));
        boolean var12 = this.canConnectToGlass(var1.getBlock(var2 + 1, var3, var4));
        if ((!var11 || !var12) && (var11 || var12 || var9 || var10)) {
            if (var11 && !var12) {
                var5 = 0.0F;
            } else if (!var11 && var12) {
                var6 = 1.0F;
            }
        } else {
            var5 = 0.0F;
            var6 = 1.0F;
        }

        if ((!var9 || !var10) && (var11 || var12 || var9 || var10)) {
            if (var9 && !var10) {
                var7 = 0.0F;
            } else if (!var9 && var10) {
                var8 = 1.0F;
            }
        } else {
            var7 = 0.0F;
            var8 = 1.0F;
        }

        this.setBoundingBox(var5, 0.0F, var7, var6, 1.0F, var8);
    }

    public final boolean canConnectToGlass(Block var1) {
        return var1.isFullBlock()
            || var1 == this
            || var1 == Blocks.GLASS
            || var1 == Blocks.STAINED_GLASS
            || var1 == Blocks.STAINED_GLASS_PANE
            || var1 instanceof PaneBlock;
    }

    @Environment(EnvType.CLIENT)
    public Texture method_391() {
        return this.field_5610;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Override
    protected ItemStack method_448(int var1) {
        return new ItemStack(Item.fromBlock(this), 1, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture(this.field_5609);
        this.field_5610 = var1.registerTexture(this.field_5608);
    }
}

