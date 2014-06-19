package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.world.color.GrassColors;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class TallPlantBlock extends PlantBlock implements Fertilizable {
    private static final List MODEL_VARIANTS = Lists.newArrayList("dead_bush", "tall_grass", "fern");
    public static final EnumProperty TYPE = EnumProperty.of("type", TallPlantBlock__Type.class);

    protected TallPlantBlock() {
        super(Material.REPLACEABLE_PLANT);
        float var1 = 0.4F;
        this.setShape(0.5F - var1, 0.0F, 0.5F - var1, 0.5F + var1, 0.8F, 0.5F + var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelDefinitions() {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getItemModelDefinitions(String var1) {
        return MODEL_VARIANTS;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor() {
        double var1 = 0.5;
        double var3 = 1.0;
        return GrassColors.getColor(var1, var3);
    }

    @Override
    public boolean canSurvive(World var1, BlockPos var2, BlockState var3) {
        return this.canBePlacedOn(var1.getBlock(var2.down()));
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return var2.nextInt(8) == 0 ? Items.WHEAT_SEEDS : null;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(int var1) {
        return var1 == TallPlantBlock__Type.DEAD_BUSH.getId() ? 16777215 : GrassColors.getColor(0.5, 1.0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getColor(WorldView var1, BlockPos var2, int var3) {
        return var1.getBiome(var2).getGrassColor(var2);
    }

    @Override
    public int getDropCount(int var1, Random var2) {
        return 1 + var2.nextInt(var1 * 2 + 1);
    }

    @Override
    public void afterMinedByPlayer(World var1, PlayerEntity var2, BlockPos var3, BlockState var4) {
        if (!var1.isClient && var2.getItemInHand() != null && var2.getItemInHand().getItem() == Items.SHEARS) {
            var2.incrementStat(Stats.BLOCKS_MINED[Block.getId(this)]);
            this.dropItem(var1, var3, new ItemStack(Blocks.TALLGRASS, 1, ((TallPlantBlock__Type)var4.get(TYPE)).getId()));
        } else {
            super.afterMinedByPlayer(var1, var2, var3, var4);
        }
    }

    @Override
    public int getPickItemMetadata(World var1, BlockPos var2) {
        return var1.getBlockMetadata(var2);
    }

    @Override
    public boolean canGrow(World var1, BlockPos var2, BlockState var3, boolean var4) {
        return var3.get(TYPE) != TallPlantBlock__Type.DEAD_BUSH;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 1; var4 < 3; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean canBeFertilized(World var1, Random var2, BlockPos var3, BlockState var4) {
        return true;
    }

    @Override
    public void grow(World var1, Random var2, BlockPos var3, BlockState var4) {
        DoublePlantBlock__Variant var5 = DoublePlantBlock__Variant.GRASS;
        if (var4.get(TYPE) == TallPlantBlock__Type.FERN) {
            var5 = DoublePlantBlock__Variant.FERN;
        }

        if (Blocks.DOUBLE_PLANT.canBePlaced(var1, var3)) {
            Blocks.DOUBLE_PLANT.place(var1, var3, var5, 2);
        }
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(TYPE, TallPlantBlock__Type.byId(var3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((TallPlantBlock__Type)var1.get(TYPE)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, TYPE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Block__OffsetType getOffsetType() {
        return Block__OffsetType.XYZ;
    }
}

