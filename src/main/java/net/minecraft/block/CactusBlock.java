package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public class CactusBlock extends Block {
    @Environment(EnvType.CLIENT)
    private Sprite spriteTop;
    @Environment(EnvType.CLIENT)
    private Sprite spriteBottom;

    protected CactusBlock() {
        super(Material.CACTUS);
        this.setTicksRandomly(true);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (var1.isAir(var2, var3 + 1, var4)) {
            int var6 = 1;

            while (var1.getBlock(var2, var3 - var6, var4) == this) {
                var6++;
            }

            if (var6 < 3) {
                int var7 = var1.getBlockMetadata(var2, var3, var4);
                if (var7 == 15) {
                    var1.setBlock(var2, var3 + 1, var4, this);
                    var1.setBlockMetadata(var2, var3, var4, 0, 4);
                    this.neighborChanged(var1, var2, var3 + 1, var4, this);
                } else {
                    var1.setBlockMetadata(var2, var3, var4, var7 + 1, 4);
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.getPool().create(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1 - var5, var4 + 1 - var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, int var2, int var3, int var4) {
        float var5 = 0.0625F;
        return Box.getPool().create(var2 + var5, var3, var4 + var5, var2 + 1 - var5, var3 + 1, var4 + 1 - var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.spriteTop;
        } else {
            return var1 == 0 ? this.spriteBottom : this.sprite;
        }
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
    public int getRenderType() {
        return 13;
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        return !super.canBePlaced(var1, var2, var3, var4) ? false : this.canSurvive(var1, var2, var3, var4);
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, Block var5) {
        if (!this.canSurvive(var1, var2, var3, var4)) {
            var1.breakBlock(var2, var3, var4, true);
        }
    }

    @Override
    public boolean canSurvive(World var1, int var2, int var3, int var4) {
        if (var1.getBlock(var2 - 1, var3, var4).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2 + 1, var3, var4).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2, var3, var4 - 1).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2, var3, var4 + 1).getMaterial().isSolid()) {
            return false;
        }

        Block var5 = var1.getBlock(var2, var3 - 1, var4);
        return var5 == Blocks.CACTUS || var5 == Blocks.SAND;
    }

    @Override
    public void onEntityCollision(World var1, int var2, int var3, int var4, Entity var5) {
        var5.takeDamage(DamageSource.CACTUS, 1.0F);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_bottom");
    }
}

