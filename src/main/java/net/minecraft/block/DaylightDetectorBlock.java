package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DaylightDetectorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.LightType;
import net.minecraft.world.World;

public class DaylightDetectorBlock extends BlockWithEntity {
    private Texture[] field_5537 = new Texture[2];

    public DaylightDetectorBlock(int var1) {
        super(var1, Material.WOOD);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.375F, 1.0F);
    }

    @Override
    public int getWeakRedstonePower(BlockView var1, int var2, int var3, int var4, int var5) {
        return var1.getBlockData(var2, var3, var4);
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
    }

    public void method_4752(World var1, int var2, int var3, int var4) {
        if (!var1.dimension.hasNoSkylight) {
            int var5 = var1.getBlockData(var2, var3, var4);
            int var6 = var1.method_3667(LightType.SKY, var2, var3, var4) - var1.ambientDarkness;
            float var7 = var1.getSkyAngleRadians(1.0F);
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
                var1.method_4718(var2, var3, var4, var6, 3);
            }
        }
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
    public boolean emitsRedstonePower() {
        return true;
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DaylightDetectorBlockEntity();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var1 == 1 ? this.field_5537[0] : this.field_5537[1];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5537[0] = var1.registerTexture(this.getTextureName() + "_top");
        this.field_5537[1] = var1.registerTexture(this.getTextureName() + "_side");
    }
}

