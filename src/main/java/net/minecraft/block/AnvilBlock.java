package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.block.state.property.IntegerProperty;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Axis;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class AnvilBlock extends FallingBlock {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    public static final IntegerProperty DAMAGE = IntegerProperty.of("damage", 0, 2);

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setOpacity(0);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(FACING, Direction.NORTH).set(DAMAGE, 0);
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        Direction var9 = var8.getHorizontalFacing().clockwiseY();
        return super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(FACING, var9).set(DAMAGE, 0);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var1.isClient) {
            var4.openMenu(new AnvilBlock__MenuProvider(var1, var2));
        }

        return true;
    }

    @Override
    public int getDropItemMetadata(BlockState var1) {
        return (Integer)var1.get(DAMAGE);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        Direction var3 = (Direction)var1.getBlockState(var2).get(FACING);
        if (var3.getAxis() == Direction__Axis.X) {
            this.setShape(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        } else {
            this.setShape(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void addToCreativeMenu(Item var1, CreativeModeTab var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    protected void beforeStartFalling(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Override
    public void onTickFallingBlockEntity(World var1, BlockPos var2) {
        var1.doEvent(1022, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return var1 << 2;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(FACING, Direction.byIdHorizontal(var1 & 3)).set(DAMAGE, (var1 & 15) >> 2);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        return var2 | (Integer)var1.get(DAMAGE) << 2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, DAMAGE);
    }
}

