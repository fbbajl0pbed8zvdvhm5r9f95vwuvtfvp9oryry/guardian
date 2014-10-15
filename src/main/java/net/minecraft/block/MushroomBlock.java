package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", MushroomBlock__Variant.class);
    private final Block plant;

    public MushroomBlock(Material var1, MapColor var2, Block var3) {
        super(var1, var2);
        this.setDefaultState(this.stateDefinition.any().set(VARIANT, MushroomBlock__Variant.ALL_OUTSIDE));
        this.plant = var3;
    }

    @Override
    public int getBaseDropCount(Random var1) {
        return Math.max(0, var1.nextInt(10) - 7);
    }

    @Override
    public MapColor getMapColor(BlockState var1) {
        switch ((MushroomBlock__Variant)var1.get(VARIANT)) {
            case ALL_STEM:
                return MapColor.WEB;
            case ALL_INSIDE:
                return MapColor.SAND;
            case STEM:
                return MapColor.SAND;
            default:
                return super.getMapColor(var1);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(this.plant);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(this.plant);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(VARIANT, MushroomBlock__Variant.byId(var1));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((MushroomBlock__Variant)var1.get(VARIANT)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, VARIANT);
    }
}

