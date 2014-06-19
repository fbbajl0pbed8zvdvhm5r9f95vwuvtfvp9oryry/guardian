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
    protected static final EnumProperty LOG_AXIS = EnumProperty.of("axis", AbstractLogBlock__LogAxis.class);

    public AbstractLogBlock() {
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setSounds(WOOD_SOUNDS);
    }

    public static int getLogAxis(int var0) {
        return var0 & 3;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        byte var4 = 4;
        int var5 = var4 + 1;
        if (var1.isAreaLoaded(var2.add(-var5, -var5, -var5), var2.add(var5, var5, var5))) {
            for (int var6 = -var4; var6 <= var4; var6++) {
                for (int var7 = -var4; var7 <= var4; var7++) {
                    for (int var8 = -var4; var8 <= var4; var8++) {
                        BlockPos var9 = var2.add(var6, var7, var8);
                        BlockState var10 = var1.getBlockState(var9);
                        if (var10.getBlock().getMaterial() == Material.LEAVES && !(Boolean)var10.get(AbstractLeavesBlock.CHECK_DECAY)) {
                            var1.setBlockState(var9, var10.set(AbstractLeavesBlock.CHECK_DECAY, true), 4);
                        }
                    }
                }
            }
        }
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return super.getPlacementState(var1, var2, var3, var4, var5, var6, var7, var8).set(LOG_AXIS, AbstractLogBlock__LogAxis.byAxis(var3.getAxis()));
    }
}

