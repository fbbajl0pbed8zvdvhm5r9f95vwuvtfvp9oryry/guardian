package net.minecraft.block;

import com.google.common.collect.Maps;
import java.util.HashMap;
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
import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class CactusBlock extends Block {
    private static final IntegerProperty AGE = IntegerProperty.of("age", 0, 15);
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
    public void tick(World var1, BlockPos var2, Random var3) {
        BlockPos var4 = var2.up();
        if (var1.isAir(var4)) {
            int var5 = 1;

            while (var1.getBlock(var2.down(var5)) == this) {
                var5++;
            }

            if (var5 < 3) {
                int var6 = var1.getBlockMetadata(var2);
                if (var6 == 15) {
                    var1.setBlock(var4, this);
                    var1.setBlockMetadata(var2, 0, 4);
                    this.neighborChanged(var1, var4, this);
                } else {
                    var1.setBlockMetadata(var2, var6 + 1, 4);
                }
            }
        }
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        float var3 = 0.0625F;
        return new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1 - var3, var2.getZ() + 1 - var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Box getOutlineShape(World var1, BlockPos var2) {
        float var3 = 0.0625F;
        return new Box(var2.getX() + var3, var2.getY(), var2.getZ() + var3, var2.getX() + 1 - var3, var2.getY() + 1, var2.getZ() + 1 - var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.spriteTop;
        } else {
            return var1 == Direction.DOWN ? this.spriteBottom : this.sprite;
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
        return 3;
    }

    @Override
    public boolean canBePlaced(World var1, BlockPos var2) {
        return !super.canBePlaced(var1, var2) ? false : this.canSurvive(var1, var2);
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        if (!this.canSurvive(var1, var2)) {
            var1.breakBlock(var2, true);
        }
    }

    public boolean canSurvive(World var1, BlockPos var2) {
        if (var1.getBlock(var2.west()).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2.east()).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2.north()).getMaterial().isSolid()) {
            return false;
        }

        if (var1.getBlock(var2.south()).getMaterial().isSolid()) {
            return false;
        }

        Block var3 = var1.getBlock(var2.down());
        return var3 == Blocks.CACTUS || var3 == Blocks.SAND;
    }

    @Override
    public void onEntityCollision(World var1, BlockPos var2, Entity var3) {
        var3.takeDamage(DamageSource.CACTUS, 1.0F);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, AGE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite(this.getSpriteName() + "_side");
        this.spriteTop = var1.registerSprite(this.getSpriteName() + "_top");
        this.spriteBottom = var1.registerSprite(this.getSpriteName() + "_bottom");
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
        var4.put(AGE, var3);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(AGE);
    }
}

