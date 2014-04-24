package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class StemBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "growth0", "growth1", "growth2", "growth3", "growth4", "growth5", "growth6", "growth7", "fruit_west", "fruit_east", "fruit_north", "fruit_south"
    );
    public static final IntegerProperty AGE = IntegerProperty.of("age", 0, 7);
    public static final DirectionProperty FACING = DirectionProperty.of("facing", new StemBlock__62242391());
    private final Block plant;
    @Environment(EnvType.CLIENT)
    private Sprite connectedSprite;

    protected StemBlock(Block var1) {
        this.plant = var1;
        this.setTicksRandomly(true);
        float var2 = 0.125F;
        this.setShape(0.5F - var2, 0.0F, 0.5F - var2, 0.5F + var2, 0.25F, 0.5F + var2);
        this.setCreativeModeTab(null);
    }

    @Override
    protected boolean canBePlacedOn(Block var1) {
        return var1 == Blocks.FARMLAND;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        super.tick(var1, var2, var3);
        if (var1.getRawBrightness(var2.up()) >= 9) {
            float var4 = this.getGrowthChance(var1, var2);
            if (var3.nextInt((int)(25.0F / var4) + 1) == 0) {
                int var5 = var1.getBlockMetadata(var2);
                if (var5 < 7) {
                    var1.setBlockMetadata(var2, ++var5, 2);
                } else {
                    for (Direction var9 : Direction__Plane.HORIZONTAL.get()) {
                        if (var1.getBlock(var2.offset(var9)) == this.plant) {
                            return;
                        }
                    }

                    var2 = var2.offset(Direction__Plane.HORIZONTAL.pick(var3));
                    Block var12 = var1.getBlock(var2.down());
                    if (var1.getBlock(var2).material == Material.AIR && (var12 == Blocks.FARMLAND || var12 == Blocks.DIRT || var12 == Blocks.GRASS)) {
                        var1.setBlock(var2, this.plant);
                    }
                }
            }
        }
    }

    public void grow(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2) + MathHelper.nextInt(var1.random, 2, 5);
        if (var3 > 7) {
            var3 = 7;
        }

        var1.setBlockMetadata(var2, var3, 2);
    }

    private float getGrowthChance(World var1, BlockPos var2) {
        float var3 = 1.0F;
        Block var4 = var1.getBlock(var2.north());
        Block var5 = var1.getBlock(var2.south());
        Block var6 = var1.getBlock(var2.west());
        Block var7 = var1.getBlock(var2.east());
        Block var8 = var1.getBlock(var2.west().north());
        Block var9 = var1.getBlock(var2.east().north());
        Block var10 = var1.getBlock(var2.east().south());
        Block var11 = var1.getBlock(var2.west().south());
        boolean var12 = var6 == this || var7 == this;
        boolean var13 = var4 == this || var5 == this;
        boolean var14 = var8 == this || var9 == this || var10 == this || var11 == this;

        for (int var15 = -1; var15 <= 1; var15++) {
            for (int var16 = -1; var16 <= 1; var16++) {
                BlockPos var17 = var2.add(var15, -1, var16);
                Block var18 = var1.getBlock(var17);
                float var19 = 0.0F;
                if (var18 == Blocks.FARMLAND) {
                    var19 = 1.0F;
                    if (var1.getBlockMetadata(var17) > 0) {
                        var19 = 3.0F;
                    }
                }

                if (var15 != 0 || var16 != 0) {
                    var19 /= 4.0F;
                }

                var3 += var19;
            }
        }

        if (var14 || var12 && var13) {
            var3 /= 2.0F;
        }

        return var3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        int var2 = var1 * 32;
        int var3 = 255 - var1 * 8;
        int var4 = var1 * 4;
        return var2 << 16 | var3 << 8 | var4;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2) {
        return this.getColor(var1.getBlockMetadata(var2));
    }

    @Override
    public void resetShape() {
        float var1 = 0.125F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.25F, 0.5F + var1);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.maxY = (var1.getBlockMetadata(var2) * 2 + 2) / 16.0F;
        float var3 = 0.125F;
        this.setShape(0.5F - var3, 0.0F, 0.5F - var3, 0.5F + var3, (float)this.maxY, 0.5F + var3);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    public int getConnectDirection(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        if (var3 < 7) {
            return 0;
        } else if (var1.getBlock(var2.west()) == this.plant) {
            return 1;
        } else if (var1.getBlock(var2.east()) == this.plant) {
            return 2;
        } else if (var1.getBlock(var2.north()) == this.plant) {
            return 3;
        } else {
            return var1.getBlock(var2.south()) == this.plant ? 4 : 0;
        }
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        super.dropItems(var1, var2, var3, var4, var5);
        if (!var1.isClient) {
            Item var6 = null;
            if (this.plant == Blocks.PUMPKIN) {
                var6 = Items.PUMPKIN_SEEDS;
            }

            if (this.plant == Blocks.MELON_BLOCK) {
                var6 = Items.MELON_SEEDS;
            }

            for (int var7 = 0; var7 < 3; var7++) {
                if (var1.random.nextInt(15) <= var3) {
                    this.dropItem(var1, var2, new ItemStack(var6));
                }
            }
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 1;
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        return var1.getBlockMetadata(var2) != 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        if (this.plant == Blocks.PUMPKIN) {
            return Items.PUMPKIN_SEEDS;
        } else {
            return this.plant == Blocks.MELON_BLOCK ? Items.MELON_SEEDS : Item.byId(0);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_disconnected");
        this.connectedSprite = var1.registerSprite(this.getSpriteName() + "_connected");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return var1 == Direction.DOWN ? this.sprite : this.connectedSprite;
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        this.grow(var1, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(AGE, var3);
        var4.put(FACING, Direction.UP);

        for (Direction var8 : Direction__Plane.HORIZONTAL.get()) {
            if (var1.getBlock(var2.offset(var8)) == this.plant) {
                var4.put(FACING, var8);
                break;
            }
        }

        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE, FACING);
    }
}

