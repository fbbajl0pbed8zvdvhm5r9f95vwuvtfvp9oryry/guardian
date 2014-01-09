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
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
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
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.topSprite;
        } else if (var1 == Direction.DOWN) {
            return this.topSprite;
        } else if (var2 == 2 && var1 == Direction.NORTH) {
            return this.faceSprite;
        } else if (var2 == 3 && var1 == Direction.EAST) {
            return this.faceSprite;
        } else if (var2 == 0 && var1 == Direction.SOUTH) {
            return this.faceSprite;
        } else {
            return var2 == 1 && var1 == Direction.WEST ? this.faceSprite : this.sprite;
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        if (var1.getBlock(var2.down()) == Blocks.SNOW && var1.getBlock(var2.down(2)) == Blocks.SNOW) {
            if (!var1.isClient) {
                var1.setBlockWithMetadata(var2, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2.down(), byId(0), 0, 2);
                var1.setBlockWithMetadata(var2.down(2), byId(0), 0, 2);
                SnowGolemEntity var7 = new SnowGolemEntity(var1);
                var7.setPositionAndAngles(var2.getX() + 0.5, var2.getY() - 1.95, var2.getZ() + 0.5, 0.0F, 0.0F);
                var1.addEntity(var7);
                var1.onBlockChanged(var2, byId(0));
                var1.onBlockChanged(var2.down(), byId(0));
                var1.onBlockChanged(var2.down(2), byId(0));
            }

            for (int var8 = 0; var8 < 120; var8++) {
                var1.addParticle(
                    "snowshovel",
                    var2.getX() + var1.random.nextDouble(),
                    var2.getY() - 2 + var1.random.nextDouble() * 2.5,
                    var2.getZ() + var1.random.nextDouble(),
                    0.0,
                    0.0,
                    0.0
                );
            }
        } else if (var1.getBlock(var2.down()) == Blocks.IRON_BLOCK && var1.getBlock(var2.down(2)) == Blocks.IRON_BLOCK) {
            boolean var3 = var1.getBlock(var2.west().down()) == Blocks.IRON_BLOCK && var1.getBlock(var2.east().down()) == Blocks.IRON_BLOCK;
            boolean var4 = var1.getBlock(var2.north().down()) == Blocks.IRON_BLOCK && var1.getBlock(var2.south().down()) == Blocks.IRON_BLOCK;
            if (var3 || var4) {
                var1.setBlockWithMetadata(var2, byId(0), 0, 2);
                var1.setBlockWithMetadata(var2.down(), byId(0), 0, 2);
                var1.setBlockWithMetadata(var2.down(2), byId(0), 0, 2);
                if (var3) {
                    var1.setBlockWithMetadata(var2.west().down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2.east().down(), byId(0), 0, 2);
                } else {
                    var1.setBlockWithMetadata(var2.north().down(), byId(0), 0, 2);
                    var1.setBlockWithMetadata(var2.south().down(), byId(0), 0, 2);
                }

                IronGolemEntity var5 = new IronGolemEntity(var1);
                var5.setPlayerCreated(true);
                var5.setPositionAndAngles(var2.getX() + 0.5, var2.getY() - 1.95, var2.getZ() + 0.5, 0.0F, 0.0F);
                var1.addEntity(var5);

                for (int var6 = 0; var6 < 120; var6++) {
                    var1.addParticle(
                        "snowballpoof",
                        var2.getX() + var1.random.nextDouble(),
                        var2.getY() - 2 + var1.random.nextDouble() * 3.9,
                        var2.getZ() + var1.random.nextDouble(),
                        0.0,
                        0.0,
                        0.0
                    );
                }

                var1.onBlockChanged(var2, byId(0));
                var1.onBlockChanged(var2.down(), byId(0));
                var1.onBlockChanged(var2.down(2), byId(0));
                if (var3) {
                    var1.onBlockChanged(var2.west().down(), byId(0));
                    var1.onBlockChanged(var2.east().down(), byId(0));
                } else {
                    var1.onBlockChanged(var2.north().down(), byId(0));
                    var1.onBlockChanged(var2.south().down(), byId(0));
                }
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return var1.getBlock(var2).material.isReplaceable() && World.hasSolidTop(var1, var2.down());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = MathHelper.floor(var3.yaw * 4.0F / 360.0F + 2.5) & 3;
        var1.setBlockMetadata(var2, var5, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.faceSprite = var1.registerSprite(this.getSpriteName() + "_face_" + (this.lit ? "on" : "off"));
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }
}

