package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.DyeColor;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StainedGlassBlock extends TransparentBlock {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassBlock(Material var1) {
        super(var1, false);
        this.setDefaultState(this.stateDefinition.any().set(COLOR, DyeColor.WHITE));
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMapColor();
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    protected boolean hasSilkTouchDrops() {
        return true;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(COLOR, DyeColor.byId(var1));
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BeaconBlock.updateBeam(var1, var2);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BeaconBlock.updateBeam(var1, var2);
        }
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, COLOR);
    }
}

