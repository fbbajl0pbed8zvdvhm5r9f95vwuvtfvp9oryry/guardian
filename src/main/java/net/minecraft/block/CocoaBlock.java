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
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CocoaBlock extends HorizontalFacingBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "age0_s", "age0_w", "age0_n", "age0_e", "age1_s", "age1_w", "age1_n", "age1_e", "age2_s", "age2_w", "age2_n", "age2_e"
    );
    private static final IntegerProperty AGE = IntegerProperty.of("age", 0, 2);
    @Environment(EnvType.CLIENT)
    private Sprite[] cocoaSprite;

    public CocoaBlock() {
        super(Material.PLANT);
        this.setTicksRandomly(true);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        return this.cocoaSprite[getNextGrowthStage(var2)];
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!this.isSupported(var1, var2)) {
            this.breakCocao(var1, var2);
        } else if (var1.random.nextInt(5) == 0) {
            int var4 = var1.getBlockMetadata(var2);
            int var5 = getNextGrowthStage(var4);
            if (var5 < 2) {
                var1.setBlockMetadata(var2, ++var5 << 2 | getFacing(var4).getIdHorizontal(), 2);
            }
        }
    }

    public boolean isSupported(World var1, BlockPos var2) {
        Direction var3 = getFacing(var1.getBlockMetadata(var2));
        var2 = var2.offset(var3);
        Block var4 = var1.getBlock(var2);
        return var4 == Blocks.LOG && AbstractLogBlock.getLogAxis(var1.getBlockMetadata(var2)) == PlanksBlock__Variant.JUNGLE.getId();
    }

    @Override
    public int getRenderType() {
        return 3;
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
    public Box getCollisionShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getCollisionShape(var1, var2);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        Direction var4 = getFacing(var3);
        int var5 = getNextGrowthStage(var3);
        int var6 = 4 + var5 * 2;
        int var7 = 5 + var5 * 2;
        float var8 = var6 / 2.0F;
        switch (var4) {
            case SOUTH:
                this.setShape((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, (15.0F - var6) / 16.0F, (8.0F + var8) / 16.0F, 0.75F, 0.9375F);
                break;
            case NORTH:
                this.setShape((8.0F - var8) / 16.0F, (12.0F - var7) / 16.0F, 0.0625F, (8.0F + var8) / 16.0F, 0.75F, (1.0F + var6) / 16.0F);
                break;
            case WEST:
                this.setShape(0.0625F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, (1.0F + var6) / 16.0F, 0.75F, (8.0F + var8) / 16.0F);
                break;
            case EAST:
                this.setShape((15.0F - var6) / 16.0F, (12.0F - var7) / 16.0F, (8.0F - var8) / 16.0F, 0.9375F, 0.75F, (8.0F + var8) / 16.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        this.updateShape(var1, var2);
        return super.getOutlineShape(var1, var2);
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = (MathHelper.floor(var3.yaw * 4.0F / 360.0F + 0.5) & 3) % 4;
        var1.setBlockMetadata(var2, var5, 2);
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        if (var3 == Direction.UP || var3 == Direction.DOWN) {
            var3 = Direction.NORTH;
        }

        return var3.getOpposite().getIdHorizontal();
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!this.isSupported(var1, var2)) {
            this.breakCocao(var1, var2);
        }
    }

    private void breakCocao(World var1, BlockPos var2) {
        var1.setBlockWithMetadata(var2, Blocks.AIR, 0, 3);
        this.dropItems(var1, var2, var1.getBlockMetadata(var2), 0);
    }

    public static int getNextGrowthStage(int var0) {
        return (var0 & 12) >> 2;
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        int var6 = getNextGrowthStage(var3);
        byte var7 = 1;
        if (var6 >= 2) {
            var7 = 3;
        }

        for (int var8 = 0; var8 < var7; var8++) {
            this.dropItem(var1, var2, new ItemStack(Items.DYE, 1, DyeColor.BROWN.getMetadata()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.DYE;
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return DyeColor.BROWN.getMetadata();
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, boolean var3) {
        int var4 = var1.getBlockMetadata(var2);
        int var5 = getNextGrowthStage(var4);
        return var5 < 2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.cocoaSprite = new Sprite[3];

        for (int var2 = 0; var2 < this.cocoaSprite.length; var2++) {
            this.cocoaSprite[var2] = var1.registerSprite(this.getSpriteName() + "_stage_" + var2);
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3) {
        int var4 = var1.getBlockMetadata(var3);
        int var5 = getFacing(var4).getIdHorizontal();
        int var6 = getNextGrowthStage(var4);
        var1.setBlockMetadata(var3, ++var6 << 2 | var5, 2);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(AGE, getNextGrowthStage(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | (Integer)var1.get(AGE) << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, AGE);
    }
}

