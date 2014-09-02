package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2198;
import net.minecraft.class_2217;
import net.minecraft.class_2218;
import net.minecraft.block.material.Material;
import net.minecraft.entity.mob.SilverfishEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class InfestedBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2198.class);

    public InfestedBlock() {
        super(Material.CLAY);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2198.STONE));
        this.setStrength(0.0F);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    public static boolean isInfestable(BlockState var0) {
        Block var1 = var0.getBlock();
        return var0 == Blocks.STONE.getDefaultState().with(StoneBlock.VARIANT, class_2217.STONE) || var1 == Blocks.COBBLESTONE || var1 == Blocks.STONE_BRICKS;
    }

    @Override
    protected ItemStack createStackFromBlock(BlockState var1) {
        switch ((class_2198)var1.get(VARIANT)) {
            case COBBLESTONE:
                return new ItemStack(Blocks.COBBLESTONE);
            case STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS);
            case MOSSY_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, class_2218.MOSSY.method_8923());
            case CRACKED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, class_2218.CRACKED.method_8923());
            case CHISELED_STONEBRICK:
                return new ItemStack(Blocks.STONE_BRICKS, 1, class_2218.CHISELED.method_8923());
            default:
                return new ItemStack(Blocks.STONE);
        }
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient && var1.getGameRules().getBoolean("doTileDrops")) {
            SilverfishEntity var6 = new SilverfishEntity(var1);
            var6.refreshPositionAndAngles(var2.getX() + 0.5, var2.getY(), var2.getZ() + 0.5, 0.0F, 0.0F);
            var1.spawnEntity(var6);
            var6.playSpawnEffects();
        }
    }

    @Override
    public int getMeta(World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        return var3.getBlock().getData(var3);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (class_2198 var7 : class_2198.values()) {
            var3.add(new ItemStack(var1, 1, var7.method_8826()));
        }
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2198.method_8827(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2198)var1.get(VARIANT)).method_8826();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

