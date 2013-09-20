package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteBottom;
    @Environment(EnvType.CLIENT)
    private Sprite spriteInner;

    protected CakeBlock() {
        super(Material.CAKE);
        this.setTicksRandomly(true);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        this.setShape(var7, 0.0F, var6, 1.0F - var6, var8, 1.0F - var6);
    }

    @Override
    public void resetShape() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.setShape(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        return Box.getPool().create(var2 + var7, var3, var4 + var6, var2 + 1 - var6, var3 + var8 - var6, var4 + 1 - var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        float var6 = 0.0625F;
        float var7 = (1 + var5 * 2) / 16.0F;
        float var8 = 0.5F;
        return Box.getPool().create(var2 + var7, var3, var4 + var6, var2 + 1 - var6, var3 + var8, var4 + 1 - var6);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.spriteTop;
        } else if (var1 == 0) {
            return this.spriteBottom;
        } else {
            return var2 > 0 && var1 == 4 ? this.spriteInner : this.sprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteInner = var1.registerSprite(this.getSpriteName() + "_inner");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_bottom");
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
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        this.eat(var1, var2, var3, var4, var5);
        return true;
    }

    @Override
    public void startMining(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        this.eat(var1, var2, var3, var4, var5);
    }

    private void eat(World var1, int var2, int var3, int var4, PlayerEntity var5) {
        if (var5.canEat(false)) {
            var5.getHungerManager().add(2, 0.1F);
            int var6 = var1.getBlockMetadata(var2, var3, var4) + 1;
            if (var6 >= 6) {
                var1.removeBlock(var2, var3, var4);
            } else {
                var1.setBlockMetadata(var2, var3, var4, var6, 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return !super.canBePlaced(var1, var2, var3, var4) ? false : this.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            var1.removeBlock(var2, var3, var4);
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        return var1.getBlock(var2, var3 - 1, var4).getMaterial().isSolid();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Items.CAKE;
    }
}

