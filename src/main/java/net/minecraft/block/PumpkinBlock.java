package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.IronGolemEntity;
import net.minecraft.entity.living.mob.SnowGolemEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PumpkinBlock extends HorizontalFacingBlock {
    private boolean lit;
    @Environment(EnvType.CLIENT)
    private Sprite topSprite;
    @Environment(EnvType.CLIENT)
    private Sprite faceSprite;

    protected PumpkinBlock(boolean var1) {
        super(Material.PUMPKIN);
        this.setTicksRandomly(true);
        this.lit = var1;
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.topSprite;
        } else if (var1 == 0) {
            return this.topSprite;
        } else if (var2 == 2 && var1 == 2) {
            return this.faceSprite;
        } else if (var2 == 3 && var1 == 5) {
            return this.faceSprite;
        } else if (var2 == 0 && var1 == 3) {
            return this.faceSprite;
        } else {
            return var2 == 1 && var1 == 4 ? this.faceSprite : this.sprite;
        }
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        if (var1.getBlock(var2, var3 - 1, var4) == Blocks.SNOW && var1.getBlock(var2, var3 - 2, var4) == Blocks.SNOW) {
            if (!var1.isMultiplayer) {
                var1.setBlockWithMetadata(var2, var3, var4, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2, var3 - 1, var4, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2, var3 - 2, var4, byId(0), 0, 2);
                SnowGolemEntity var9 = new SnowGolemEntity(var1);
                var9.setPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.addEntity(var9);
                var1.onBlockChanged(var2, var3, var4, byId(0));
                var1.onBlockChanged(var2, var3 - 1, var4, byId(0));
                var1.onBlockChanged(var2, var3 - 2, var4, byId(0));
            }

            for (int var10 = 0; var10 < 120; var10++) {
                var1.addParticle(
                    "snowshovel", var2 + var1.random.nextDouble(), var3 - 2 + var1.random.nextDouble() * 2.5, var4 + var1.random.nextDouble(), 0.0, 0.0, 0.0
                );
            }
        } else if (var1.getBlock(var2, var3 - 1, var4) == Blocks.IRON_BLOCK && var1.getBlock(var2, var3 - 2, var4) == Blocks.IRON_BLOCK) {
            boolean var5 = var1.getBlock(var2 - 1, var3 - 1, var4) == Blocks.IRON_BLOCK && var1.getBlock(var2 + 1, var3 - 1, var4) == Blocks.IRON_BLOCK;
            boolean var6 = var1.getBlock(var2, var3 - 1, var4 - 1) == Blocks.IRON_BLOCK && var1.getBlock(var2, var3 - 1, var4 + 1) == Blocks.IRON_BLOCK;
            if (var5 || var6) {
                var1.setBlockWithMetadata(var2, var3, var4, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2, var3 - 1, var4, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2, var3 - 2, var4, byId(0), 0, 2);
                if (var5) {
                    var1.setBlockWithMetadata(var2 - 1, var3 - 1, var4, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2 + 1, var3 - 1, var4, byId(0), 0, 2);
                } else {
                    var1.setBlockWithMetadata(var2, var3 - 1, var4 - 1, byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2, var3 - 1, var4 + 1, byId(0), 0, 2);
                }

                IronGolemEntity var7 = new IronGolemEntity(var1);
                var7.setPlayerCreated(true);
                var7.setPositionAndAngles(var2 + 0.5, var3 - 1.95, var4 + 0.5, 0.0F, 0.0F);
                var1.addEntity(var7);

                for (int var8 = 0; var8 < 120; var8++) {
                    var1.addParticle(
                        "snowballpoof",
                        var2 + var1.random.nextDouble(),
                        var3 - 2 + var1.random.nextDouble() * 3.9,
                        var4 + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                var1.onBlockChanged(var2, var3, var4, byId(0));
                var1.onBlockChanged(var2, var3 - 1, var4, byId(0));
                var1.onBlockChanged(var2, var3 - 2, var4, byId(0));
                if (var5) {
                    var1.onBlockChanged(var2 - 1, var3 - 1, var4, byId(0));
                    var1.onBlockChanged(var2 + 1, var3 - 1, var4, byId(0));
                } else {
                    var1.onBlockChanged(var2, var3 - 1, var4 - 1, byId(0));
                    var1.onBlockChanged(var2, var3 - 1, var4 + 1, byId(0));
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        return (var5 == null || var5.material.isReplaceable()) && var1.hasSolidTop(var2, var3 - 1, var4);
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.faceSprite = var1.registerSprite(this.getSpriteName() + "_face_" + (this.lit ? "on" : "off"));
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }
}

