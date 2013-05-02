package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CarpetBlock extends Block {
    protected CarpetBlock(int var1) {
        super(var1, Material.CARPET);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.0625F, 1.0F);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
        this.updateShape(0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return Block.WOOL.getSprite(var1, var2);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        byte var5 = 0;
        float var6 = 0.0625F;
        return Box.getPool().create(var2 + this.minX, var3 + this.minY, var4 + this.minZ, var2 + this.maxX, var3 + var5 * var6, var4 + this.maxZ);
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
    public void resetShape() {
        this.updateShape(0);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.updateShape(var1.getBlockMetadata(var2, var3, var4));
    }

    protected void updateShape(int var1) {
        byte var2 = 0;
        float var3 = 1 * (1 + var2) / 16.0F;
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, var3, 1.0F);
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return super.canBePlaced(var1, var2, var3, var4) && this.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        this.tryBreak(var1, var2, var3, var4);
    }

    private boolean tryBreak(World var1, int var2, int var3, int var4) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            this.dropItems(var1, var2, var3, var4, var1.getBlockMetadata(var2, var3, var4), 0);
            var1.removeBlock(var2, var3, var4);
            return false;
        } else {
            return true;
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        Block var5 = BY_ID[var1.getBlock(var2, var3 - 1, var4)];
        if (var5 == null) {
            return false;
        } else {
            return var1.hasSolidTop(var5, var1.getBlockMetadata(var2, var3 - 1, var4)) ? true : var5.material == Material.GLASS;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, int var2, int var3, int var4, int var5) {
        return var5 == 1 ? true : super.shouldRenderFace(var1, var2, var3, var4, var5);
    }

    @Override
    public int getDropItemMetadata(int var1) {
        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(int var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }
}

