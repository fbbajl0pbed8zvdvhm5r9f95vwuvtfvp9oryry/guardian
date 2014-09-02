package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.DyeColor;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class StainedGlassBlock extends TransparentBlock {
    public static final EnumProperty COLOR = EnumProperty.of("color", DyeColor.class);

    public StainedGlassBlock(Material var1) {
        super(var1, false);
        this.setDefaultState(this.stateManager.getDefaultState().with(COLOR, DyeColor.WHITE));
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
    }

    @Override
    public int getMeta(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (DyeColor var7 : DyeColor.values()) {
            var3.add(new ItemStack(var1, 1, var7.getId()));
        }
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getMaterialColor();
    }

    @Override
    public int getDropCount(Random var1) {
        return 0;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public RenderLayer getRenderLayerType() {
        return RenderLayer.TRANSLUCENT;
    }

    @Override
    protected boolean requiresSilkTouch() {
        return true;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(COLOR, DyeColor.byId(var1));
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BeaconBlock.updateState(var1, var2);
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BeaconBlock.updateState(var1, var2);
        }
    }

    @Override
    public int getData(BlockState var1) {
        return ((DyeColor)var1.get(COLOR)).getId();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, COLOR);
    }
}

