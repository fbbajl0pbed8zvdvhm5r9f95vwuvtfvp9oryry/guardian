package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2195;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class MushroomBlock extends Block {
    public static final EnumProperty VARIANT = EnumProperty.of("variant", class_2195.class);
    private final Block block;

    public MushroomBlock(Material var1, MaterialColor var2, Block var3) {
        super(var1, var2);
        this.setDefaultState(this.stateManager.getDefaultState().with(VARIANT, class_2195.ALL_OUTSIDE));
        this.block = var3;
    }

    @Override
    public int getDropCount(Random var1) {
        return Math.max(0, var1.nextInt(10) - 7);
    }

    @Override
    public MaterialColor getMaterialColor(BlockState var1) {
        switch ((class_2195)var1.get(VARIANT)) {
            case ALL_STEM:
                return MaterialColor.WEB;
            case ALL_INSIDE:
                return MaterialColor.SAND;
            case STEM:
                return MaterialColor.SAND;
            default:
                return super.getMaterialColor(var1);
        }
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.fromBlock(this.block);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.fromBlock(this.block);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(VARIANT, class_2195.method_8800(var1));
    }

    @Override
    public int getData(BlockState var1) {
        return ((class_2195)var1.get(VARIANT)).method_8799();
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, VARIANT);
    }
}

