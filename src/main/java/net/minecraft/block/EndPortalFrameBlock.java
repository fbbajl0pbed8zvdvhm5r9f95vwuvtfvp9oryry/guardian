package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class EndPortalFrameBlock extends Block {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final BooleanProperty EYE = BooleanProperty.of("eye");

    public EndPortalFrameBlock() {
        super(Material.STONE, MaterialColor.GREEN);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(EYE, false));
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public void setBlockItemBounds() {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        if ((Boolean)var1.getBlockState(var2).get(EYE)) {
            this.setBoundingBox(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6);
        }

        this.setBlockItemBounds();
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite()).with(EYE, false);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        return var1.getBlockState(var2).get(EYE) ? 15 : 0;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(EYE, (var1 & 4) != 0).with(FACING, Direction.fromHorizontal(var1 & 3));
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        if ((Boolean)var1.get(EYE)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, EYE);
    }
}

