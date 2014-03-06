package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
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
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class PumpkinBlock extends HorizontalFacingBlock {
    private static final List MODEL_VARIANTS = Lists.newArrayList("north", "south", "west", "east");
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

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.trySpawnGolem(var1, var2);
    }

    public boolean canSpawnGolem(World var1, BlockPos var2) {
        BlockPos var3 = var2.down();
        BlockPos var4 = var3.down();
        Block var5 = var1.getBlock(var3);
        Block var6 = var1.getBlock(var4);
        if (var5 == Blocks.SNOW && var6 == Blocks.SNOW) {
            return true;
        }

        if (var5 == Blocks.IRON_BLOCK && var6 == Blocks.IRON_BLOCK) {
            for (Direction__Axis var10 : Direction__Plane.HORIZONTAL.getAxes()) {
                BlockPos var11 = var3.offset(var10, -1);
                BlockPos var12 = var3.offset(var10, 1);
                if (var1.getBlock(var11) == Blocks.IRON_BLOCK && var1.getBlock(var12) == Blocks.IRON_BLOCK) {
                    return true;
                }
            }
        }

        return false;
    }

    private void trySpawnGolem(World var1, BlockPos var2) {
        BlockPos var3 = var2.down();
        BlockPos var4 = var3.down();
        Block var5 = var1.getBlock(var3);
        Block var6 = var1.getBlock(var4);
        if (var5 == Blocks.SNOW && var6 == Blocks.SNOW) {
            var1.setBlockWithMetadata(var2, Blocks.AIR, 0, 2);
            var1.setBlockWithMetadata(var3, Blocks.AIR, 0, 2);
            var1.setBlockWithMetadata(var4, Blocks.AIR, 0, 2);
            SnowGolemEntity var15 = new SnowGolemEntity(var1);
            var15.setPositionAndAngles(var2.getX() + 0.5, var2.getY() - 1.95, var2.getZ() + 0.5, 0.0F, 0.0F);
            var1.addEntity(var15);

            for (int var16 = 0; var16 < 120; var16++) {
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

            var1.onBlockChanged(var2, Blocks.AIR);
            var1.onBlockChanged(var3, Blocks.AIR);
            var1.onBlockChanged(var4, Blocks.AIR);
        } else if (var5 == Blocks.IRON_BLOCK && var6 == Blocks.IRON_BLOCK) {
            for (Direction__Axis var10 : Direction__Plane.HORIZONTAL.getAxes()) {
                BlockPos var11 = var3.offset(var10, -1);
                BlockPos var12 = var3.offset(var10, 1);
                if (var1.getBlock(var11) == Blocks.IRON_BLOCK && var1.getBlock(var12) == Blocks.IRON_BLOCK) {
                    var1.setBlockWithMetadata(var2, Blocks.AIR, 0, 2);
                    var1.setBlockWithMetadata(var3, Blocks.AIR, 0, 2);
                    var1.setBlockWithMetadata(var4, Blocks.AIR, 0, 2);
                    var1.setBlockWithMetadata(var11, Blocks.AIR, 0, 2);
                    var1.setBlockWithMetadata(var12, Blocks.AIR, 0, 2);
                    IronGolemEntity var13 = new IronGolemEntity(var1);
                    var13.setPlayerCreated(true);
                    var13.setPositionAndAngles(var2.getX() + 0.5, var2.getY() - 1.95, var2.getZ() + 0.5, 0.0F, 0.0F);
                    var1.addEntity(var13);

                    for (int var14 = 0; var14 < 120; var14++) {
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

                    var1.onBlockChanged(var2, Blocks.AIR);
                    var1.onBlockChanged(var3, Blocks.AIR);
                    var1.onBlockChanged(var4, Blocks.AIR);
                    var1.onBlockChanged(var11, Blocks.AIR);
                    var1.onBlockChanged(var12, Blocks.AIR);
                    return;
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

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.faceSprite = var1.registerSprite(this.getSpriteName() + "_face_" + (this.lit ? "on" : "off"));
        this.topSprite = var1.registerSprite(this.getSpriteName() + "_top");
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
    }
}

