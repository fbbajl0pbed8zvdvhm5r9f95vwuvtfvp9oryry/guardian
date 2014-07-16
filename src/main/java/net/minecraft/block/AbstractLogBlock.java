package net.minecraft.block;

import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class AbstractLogBlock extends AxisBlock {
    public static final EnumProperty LOG_AXIS = EnumProperty.of("axis", AbstractLogBlock__LogAxis.class);

    public AbstractLogBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(WOOD_SOUNDS);
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        byte var4 = 4;
        int var5 = var4 + 1;
        if (var1.isAreaLoaded(var2.add(-var5, -var5, -var5), var2.add(var5, var5, var5))) {
            for (BlockPos var7 : BlockPos.iterateRegion(var2.add(-var4, -var4, -var4), var2.add(var4, var4, var4))) {
                BlockState var8 = var1.getBlockState(var7);
                if (var8.getBlock().getMaterial() == Material.LEAVES && !(Boolean)var8.get(AbstractLeavesBlock.CHECK_DECAY)) {
                    var1.setBlockState(var7, var8.set(AbstractLeavesBlock.CHECK_DECAY, true), 4);
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(LOG_AXIS, AbstractLogBlock__LogAxis.byAxis(var3.getAxis()));
    }
}

