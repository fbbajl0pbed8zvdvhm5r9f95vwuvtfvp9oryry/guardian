package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class PaneBlock extends Block {
    private final String topSpriteName;
    private final boolean hasDrops;
    private final String sideSpriteName;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;

    protected PaneBlock(String var1, String var2, Material var3, boolean var4) {
        super(var3);
        this.topSpriteName = var2;
        this.hasDrops = var4;
        this.sideSpriteName = var1;
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return !this.hasDrops ? null : super.getDropItem(var1, var2, var3);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return this.material == Material.GLASS ? 41 : 18;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlock(var2, var3, var4) == this ? false : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Override
    public void addCollisions(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        boolean var8 = this.shouldConnectTo(var1.getBlock(var2, var3, var4 - 1));
        boolean var9 = this.shouldConnectTo(var1.getBlock(var2, var3, var4 + 1));
        boolean var10 = this.shouldConnectTo(var1.getBlock(var2 - 1, var3, var4));
        boolean var11 = this.shouldConnectTo(var1.getBlock(var2 + 1, var3, var4));
        if ((!var10 || !var11) && (var10 || var11 || var8 || var9)) {
            if (var10 && !var11) {
                this.setShape(0.0F, 0.0F, 0.4375F, 0.5F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
            } else if (!var10 && var11) {
                this.setShape(0.5F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
            }
        } else {
            this.setShape(0.0F, 0.0F, 0.4375F, 1.0F, 1.0F, 0.5625F);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }

        if ((!var8 || !var9) && (var10 || var11 || var8 || var9)) {
            if (var8 && !var9) {
                this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 0.5F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
            } else if (!var8 && var9) {
                this.setShape(0.4375F, 0.0F, 0.5F, 0.5625F, 1.0F, 1.0F);
                super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
            }
        } else {
            this.setShape(0.4375F, 0.0F, 0.0F, 0.5625F, 1.0F, 1.0F);
            super.addCollisions(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        float var5 = 0.4375F;
        float var6 = 0.5625F;
        float var7 = 0.4375F;
        float var8 = 0.5625F;
        boolean var9 = this.shouldConnectTo(var1.getBlock(var2, var3, var4 - 1));
        boolean var10 = this.shouldConnectTo(var1.getBlock(var2, var3, var4 + 1));
        boolean var11 = this.shouldConnectTo(var1.getBlock(var2 - 1, var3, var4));
        boolean var12 = this.shouldConnectTo(var1.getBlock(var2 + 1, var3, var4));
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

        this.setShape(var5, 0.0F, var7, var6, 1.0F, var8);
    }

    public final boolean shouldConnectTo(Block var1) {
        return var1.isOpaque()
            || var1 == this
            || var1 == Blocks.GLASS
            || var1 == Blocks.STAINED_GLASS
            || var1 == Blocks.STAINED_GLASS_PANE
            || var1 instanceof PaneBlock;
    }

    @Environment(EnvType.CLIENT)
    public Sprite getTopSprite() {
        return this.topSprite;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        return new ItemStack(Item.byBlock(this), 1, var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.sideSpriteName);
        this.topSprite = var1.registerSprite(this.topSpriteName);
    }
}

