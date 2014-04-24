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
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.apache.commons.lang3.tuple.ImmutablePair;

public class InfestedBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("stone", "cobblestone", "stone_brick", "mossy_brick", "cracked", "chiseled");
    public static final EnumProperty VARIANT = EnumProperty.of("variant", InfestedBlock__Variant.class);

    public InfestedBlock() {
        super(Material.CLAY);
        this.setStrength(0.0F);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        switch (InfestedBlock__Variant.byId(var2)) {
            case COBBLESTONE:
                return Blocks.COBBLESTONE.getSprite(var1);
            case STONEBRICK:
                return Blocks.STONE_BRICKS.getSprite(var1);
            case MOSSY_STONEBRICK:
                return Blocks.STONE_BRICKS.getSprite(var1, 1);
            case CRACKED_STONEBRICK:
                return Blocks.STONE_BRICKS.getSprite(var1, 2);
            case CHISELED_STONEBRICK:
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
        boolean var2 = var0 == Blocks.STONE && var1 == 0;
        return var2 || var0 == Blocks.COBBLESTONE || var0 == Blocks.STONE_BRICKS;
    }

    public static int getVariant(Block var0, int var1) {
        if (var1 == 0) {
            if (var0 == Blocks.COBBLESTONE) {
                return InfestedBlock__Variant.COBBLESTONE.getId();
            }

            if (var0 == Blocks.STONE_BRICKS) {
                return InfestedBlock__Variant.STONEBRICK.getId();
            }
        } else if (var0 == Blocks.STONE_BRICKS) {
            switch (StonebrickBlock__Variant.byId(var1)) {
                case MOSSY:
                    return InfestedBlock__Variant.MOSSY_STONEBRICK.getId();
                case CRACKED:
                    return InfestedBlock__Variant.CRACKED_STONEBRICK.getId();
                case CHISELED:
                    return InfestedBlock__Variant.CHISELED_STONEBRICK.getId();
            }
        }

        return InfestedBlock__Variant.STONE.getId();
    }

    public static ImmutablePair getHostBlock(int var0) {
        switch (InfestedBlock__Variant.byId(var0)) {
            case COBBLESTONE:
                return new ImmutablePair<>(Blocks.COBBLESTONE, 0);
            case STONEBRICK:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, 0);
            case MOSSY_STONEBRICK:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, StonebrickBlock__Variant.MOSSY.getId());
            case CRACKED_STONEBRICK:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, StonebrickBlock__Variant.CRACKED.getId());
            case CHISELED_STONEBRICK:
                return new ImmutablePair<>(Blocks.STONE_BRICKS, StonebrickBlock__Variant.CHISELED.getId());
            default:
                return new ImmutablePair<>(Blocks.STONE, 0);
        }
    }

    @Override
    protected ItemStack getSilkTouchDrop(int var1) {
        switch (InfestedBlock__Variant.byId(var1)) {
            case COBBLESTONE:
                return new ItemStack(Blocks.COBBLESTONE);
            case STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS);
            case MOSSY_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock__Variant.MOSSY.getId());
            case CRACKED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock__Variant.CRACKED.getId());
            case CHISELED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, StonebrickBlock__Variant.CHISELED.getId());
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
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (InfestedBlock__Variant var7 : InfestedBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(VARIANT, InfestedBlock__Variant.byId(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((InfestedBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

