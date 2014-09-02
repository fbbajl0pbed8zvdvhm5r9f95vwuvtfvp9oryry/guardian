package net.minecraft.block;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2169;
import net.minecraft.class_2558;
import net.minecraft.class_2560;
import net.minecraft.block.material.Material;
import net.minecraft.entity.FallingBlockEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.DirectionProperty;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class AnvilBlock extends FallingBlock {
    public static final DirectionProperty FACING = DirectionProperty.of("facing", class_2560.HORIZONTAL);
    public static final IntProperty DAMAGE = IntProperty.of("damage", 0, 2);

    protected AnvilBlock() {
        super(Material.ANVIL);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(DAMAGE, 0));
        this.setOpacity(0);
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        Direction var9 = var8.getHorizontalDirection().rotateYClockwise();
        return super.getStateFromData(var1, var2, var3, var4, var5, var6, var7, var8).with(FACING, var9).with(DAMAGE, var7 >> 2);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var1.isClient) {
            var4.openHandledScreen(new class_2169(var1, var2));
        }

        return true;
    }

    @Override
    public int getMeta(BlockState var1) {
        return (Integer)var1.get(DAMAGE);
    }

    @Override
    public void setBoundingBox(BlockView var1, BlockPos var2) {
        Direction var3 = (Direction)var1.getBlockState(var2).get(FACING);
        if (var3.method_10538() == class_2558.X) {
            this.setBoundingBox(0.0F, 0.0F, 0.125F, 1.0F, 1.0F, 0.875F);
        } else {
            this.setBoundingBox(0.125F, 0.0F, 0.0F, 0.875F, 1.0F, 1.0F);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        var3.add(new ItemStack(var1, 1, 0));
        var3.add(new ItemStack(var1, 1, 1));
        var3.add(new ItemStack(var1, 1, 2));
    }

    @Override
    protected void configureFallingBlockEntity(FallingBlockEntity var1) {
        var1.setHurtingEntities(true);
    }

    @Override
    public void onDestroyedOnLanding(World var1, BlockPos var2) {
        var1.syncGlobalEvent(1022, var2, 0);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isSideInvisible(BlockView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getRenderState(BlockState var1) {
        return this.getDefaultState().with(FACING, Direction.SOUTH);
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(FACING, Direction.fromHorizontal(var1 & 3)).with(DAMAGE, (var1 & 15) >> 2);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        return var2 | (Integer)var1.get(DAMAGE) << 2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, DAMAGE);
    }
}

