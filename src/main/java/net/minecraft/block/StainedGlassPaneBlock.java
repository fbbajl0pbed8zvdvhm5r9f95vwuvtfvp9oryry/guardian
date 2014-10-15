package net.minecraft.block;

import java.util.List;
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

public class StainedGlassPaneBlock extends PaneBlock {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassPaneBlock() {
        super(Material.GLASS, false);
        this.setDefaultState(this.stateDefinition.any().set(NORTH, false).set(EAST, false).set(SOUTH, false).set(WEST, false).set(COLOR, DyeColor.WHITE));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        for (int var4 = 0; var4 < DyeColor.values().length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMapColor();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(COLOR, DyeColor.byId(var1));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.TRANSLUCENT;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, NORTH, EAST, WEST, SOUTH, COLOR);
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
}

