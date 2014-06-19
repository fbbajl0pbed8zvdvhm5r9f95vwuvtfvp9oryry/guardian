package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.Entity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.Item;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class EndPortalFrameBlock extends Block {
    private static final List MODEL_VARIANTS = Lists.newArrayList("empty_s", "empty_w", "empty_n", "empty_e", "filled_s", "filled_w", "filled_n", "filled_e");
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final BooleanProperty EYE = BooleanProperty.of("eye");

    public EndPortalFrameBlock() {
        super(Material.STONE);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public void resetShape() {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.8125F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        int var7 = var1.getBlockMetadata(var2);
        if (hasEye(var7)) {
            this.setShape(0.3125F, 0.8125F, 0.3125F, 0.6875F, 1.0F, 0.6875F);
            super.addCollisions(var1, var2, var3, var4, var5, var6);
        }

        this.resetShape();
    }

    public static boolean hasEye(int var0) {
        return (var0 & 4) != 0;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return null;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        return hasEye(var3) ? 15 : 0;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(EYE, hasEye(var3)).set(FACING, Direction.byIdHorizontal(var3 & 3));
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if ((Boolean)var1.get(EYE)) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, EYE);
    }
}

