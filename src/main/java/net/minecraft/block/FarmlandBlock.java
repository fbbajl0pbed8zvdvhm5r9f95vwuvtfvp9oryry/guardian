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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FarmlandBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "dry", "dry_moist1", "dry_moist2", "dry_moist3", "dry_moist4", "dry_moist5", "dry_moist6", "moist"
    );
    public static final IntegerProperty MOISTURE = IntegerProperty.of("moisture", 0, 7);
    @Environment(EnvType.CLIENT)
    private Sprite spriteWet;
    @Environment(EnvType.CLIENT)
    private Sprite spriteDry;

    protected FarmlandBlock() {
        super(Material.DIRT);
        this.setTicksRandomly(true);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.9375F, 1.0F);
        this.setOpacity(255);
    }

    @Override
    public Box getCollisionShape(World var1, BlockPos var2) {
        return new Box(var2.getX(), var2.getY(), var2.getZ(), var2.getX() + 1, var2.getY() + 1, var2.getZ() + 1);
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return var2 > 0 ? this.spriteWet : this.spriteDry;
        } else {
            return Blocks.DIRT.getSprite(var1);
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!this.isNearWater(var1, var2) && !var1.isRaining(var2.up())) {
            int var4 = var1.getBlockMetadata(var2);
            if (var4 > 0) {
                var1.setBlockMetadata(var2, var4 - 1, 2);
            } else if (!this.isUnderCrop(var1, var2)) {
                var1.setBlock(var2, Blocks.DIRT);
            }
        } else {
            var1.setBlockMetadata(var2, 7, 2);
        }
    }

    @Override
    public void onFallenOn(World var1, BlockPos var2, Entity var3, float var4) {
        if (var3 instanceof LivingEntity) {
            if (!var1.isClient && var1.random.nextFloat() < var4 - 0.5F) {
                if (!(var3 instanceof PlayerEntity) && !var1.getGameRules().getBoolean("mobGriefing")) {
                    return;
                }

                var1.setBlock(var2, Blocks.DIRT);
            }

            super.onFallenOn(var1, var2, var3, var4);
        }
    }

    private boolean isUnderCrop(World var1, BlockPos var2) {
        byte var3 = 0;

        for (int var4 = -var3; var4 <= var3; var4++) {
            for (int var5 = -var3; var5 <= var3; var5++) {
                Block var6 = var1.getBlock(var2.add(var4, 1, var5));
                if (var6 == Blocks.WHEAT || var6 == Blocks.MELON_STEM || var6 == Blocks.PUMPKIN_STEM || var6 == Blocks.POTATOES || var6 == Blocks.CARROTS) {
                    return true;
                }
            }
        }

        return false;
    }

    private boolean isNearWater(World var1, BlockPos var2) {
        for (int var3 = -4; var3 <= 4; var3++) {
            for (int var4 = 0; var4 <= 1; var4++) {
                for (int var5 = -4; var5 <= 4; var5++) {
                    if (var1.getBlock(var2.add(var3, var4, var5)).getMaterial() == Material.WATER) {
                        return true;
                    }
                }
            }
        }

        return false;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        super.neighborChanged(var1, var2, var3);
        Material var4 = var1.getBlock(var2.up()).getMaterial();
        if (var4.isSolid()) {
            var1.setBlock(var2, Blocks.DIRT);
        }
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Blocks.DIRT.getDropItem(0, var2, var3);
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, MOISTURE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.DIRT);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.spriteWet = var1.registerSprite(this.getSpriteName() + "_wet");
        this.spriteDry = var1.registerSprite(this.getSpriteName() + "_dry");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(MOISTURE, var3 & 7);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return (Integer)var1.get(MOISTURE);
    }
}

