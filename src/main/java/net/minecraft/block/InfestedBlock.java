package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class InfestedBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("stone", "cobblestone", "stone_brick", "mossy_brick", "cracked", "chiseled");
    public static final String[] VARIANTS = new String[]{"stone", "cobble", "brick", "mossybrick", "crackedbrick", "chiseledbrick"};

    public InfestedBlock() {
        super(Material.CLAY);
        this.setStrength(0.0F);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        switch (var2) {
            case 1:
                return Blocks.COBBLESTONE.getSprite(var1);
            case 2:
                return Blocks.STONE_BRICKS.getSprite(var1);
            case 3:
                return Blocks.STONE_BRICKS.getSprite(var1, 1);
            case 4:
                return Blocks.STONE_BRICKS.getSprite(var1, 2);
            case 5:
                return Blocks.STONE_BRICKS.getSprite(var1, 3);
            default:
                return Blocks.STONE.getSprite(var1);
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public void onBroken(World var1, BlockPos var2, int var3) {
        super.onBroken(var1, var2, var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    public static boolean canBeInfested(Block var0, int var1) {
        boolean var2 = var0 == Blocks.STONE ? var1 == 0 : false;
        return var2 || var0 == Blocks.COBBLESTONE || var0 == Blocks.STONE_BRICKS;
    }

    public static int getVariant(Block var0, int var1) {
        if (var1 == 0) {
            if (var0 == Blocks.COBBLESTONE) {
                return 1;
            }

            if (var0 == Blocks.STONE_BRICKS) {
                return 2;
            }
        } else if (var0 == Blocks.STONE_BRICKS) {
            switch (var1) {
                case 1:
                    return 3;
                case 2:
                    return 4;
                case 3:
                    return 5;
            }
        }

        return 0;
    }

    public static ImmutablePair getHostBlock(int var0) {
        switch (var0) {
            case 1:
                return new ImmutablePair<>(Blocks.COBBLESTONE, 0);
            case 2:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 0);
            case 3:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 1);
            case 4:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 2);
            case 5:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 3);
            default:
                return new ImmutablePair<>(Blocks.STONE, 0);
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        switch (var1) {
            case 1:
                return new ItemStack(Blocks.COBBLESTONE);
            case 2:
                return new ItemStack(Blocks.STONE_BRICKS);
            case 3:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 1);
            case 4:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 2);
            case 5:
                return new ItemStack(Blocks.STONE_BRICKS, 1, 3);
            default:
                return new ItemStack(Blocks.STONE);
        }
    }

    @Override
    public void dropItems(World var1, BlockPos var2, int var3, float var4, int var5) {
        if (!var1.isClient) {
            SilverfishEntity var6 = new SilverfishEntity(var1);
            var6.setPositionAndAngles(var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, 0.0F, 0.0F);
            var1.addEntity(var6);
            var6.animateSpawn();
        }
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return var1.getBlockMetadata(var2);
    }

    @Override
    public int getRenderType() {
        return 43;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < VARIANTS.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }
}

