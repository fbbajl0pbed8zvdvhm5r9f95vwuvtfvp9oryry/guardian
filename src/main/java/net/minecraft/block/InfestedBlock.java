package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.mob.monster.SilverfishEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", InfestedBlock__Variant.class);

    public InfestedBlock() {
        super(Material.CLAY);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, InfestedBlock__Variant.STONE));
        this.setStrength(0.0F);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    public static boolean canBeInfested(BlockState var0) {
        Block var1 = var0.getBlock();
        return var0 == Blocks.STONE.defaultState().set(StoneBlock.VARIANT, StoneBlock__Variant.STONE)
            || var1 == Blocks.COBBLESTONE
            || var1 == Blocks.STONE_BRICKS;
    }

    @Override
    protected ItemStack getSilkTouchDrop(BlockState var1) {
        switch ((InfestedBlock__Variant)var1.get(VARIANT)) {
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
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient && var1.getGameRules().getBoolean("doTileDrops")) {
            SilverfishEntity var6 = new SilverfishEntity(var1);
            var6.setPositionAndAngles(var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, 0.0F, 0.0F);
            var1.addEntity(var6);
            var6.animateSpawn();
        }
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        return var3.getBlock().getMetadataFromState(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (InfestedBlock__Variant var7 : InfestedBlock__Variant.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, InfestedBlock__Variant.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((InfestedBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

