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
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CakeBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("uneaten", "slice1", "slice2", "slice3", "slice4", "slice5", "slice6");
    private static final IntegerProperty BITES = IntegerProperty.of("bites", 0, 5);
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
    public void updateShape(WorldView var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        this.setShape(var5, 0.0F, var4, 1.0F - var4, var6, 1.0F - var4);
    }

    @Override
    public void resetShape() {
        float var1 = 0.0625F;
        float var2 = 0.5F;
        this.setShape(var1, 0.0F, var1, 1.0F - var1, var2, 1.0F - var1);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        return new Box(var2.getX() + var5, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + var6, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        float var4 = 0.0625F;
        float var5 = (1 + var3 * 2) / 16.0F;
        float var6 = 0.5F;
        return new Box(var2.getX() + var5, var2.getY(), var2.getZ() + var4, var2.getX() + 1 - var4, var2.getY() + var6, var2.getZ() + 1 - var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.spriteTop;
        } else if (var1 == Direction.DOWN) {
            return this.spriteBottom;
        } else {
            return var2 > 0 && var1 == Direction.WEST ? this.spriteInner : this.sprite;
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean isCube() {
        return false;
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
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        this.eat(var1, var2, var3);
        return true;
    }

    @Override
    public void startMining(World var1, BlockPos var2, PlayerEntity var3) {
        this.eat(var1, var2, var3);
    }

    private void eat(World var1, BlockPos var2, PlayerEntity var3) {
        if (var3.canEat(false)) {
            var3.getHungerManager().add(2, 0.1F);
            int var4 = var1.getBlockMetadata(var2) + 1;
            if (var4 >= 6) {
                var1.removeBlock(var2);
            } else {
                var1.setBlockMetadata(var2, var4, 2);
            }
        }
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !super.canBePlaced(var1, var2) ? false : this.canSurvive(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!this.canSurvive(var1, var2)) {
            var1.removeBlock(var2);
        }
    }

    private boolean canSurvive(World var1, BlockPos var2) {
        return var1.getBlock(var2.down()).getMaterial().isSolid();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return null;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.CAKE;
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
        var4.put(BITES, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(BITES);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, BITES);
    }
}

