package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.LightType;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DaylightDetectorBlock extends BlockWithBlockEntity {
    private Sprite[] sprites = new Sprite[2];

    public DaylightDetectorBlock(int var1) {
        super(var1, Material.WOOD);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public void updateShape(WorldView var1, int var2, int var3, int var4) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int getSignal(WorldView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockMetadata(var2, var3, var4);
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
    }

    public void updateOutputState(World var1, int var2, int var3, int var4) {
        if (!var1.dimension.noSky) {
            int var5 = var1.getBlockMetadata(var2, var3, var4);
            int var6 = var1.getLight(LightType.SKY, var2, var3, var4) - var1.ambientDarkness;
            float var7 = var1.getSunAngle(1.0F);
            if (var7 < (float) Math.PI) {
                var7 += (0.0F - var7) * 0.2F;
            } else {
                var7 += ((float) (Math.PI * 2) - var7) * 0.2F;
            }

            var6 = Math.round(var6 * MathHelper.cos(var7));
            if (var6 < 0) {
                var6 = 0;
            }

            if (var6 > 15) {
                var6 = 15;
            }

            if (var5 != var6) {
                var1.setBlockMetadata(var2, var3, var4, var6, 3);
            }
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
    public boolean isSignalSource() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DaylightDetectorBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        return var1 == 1 ? this.sprites[0] : this.sprites[1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprites[0] = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprites[1] = var1.registerSprite(this.getSpriteName() + "_side");
    }
}

