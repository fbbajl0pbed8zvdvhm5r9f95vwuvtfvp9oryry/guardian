package net.minecraft.block;

import net.minecraft.class_2197;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public abstract class LogBlock extends PillarBlock {
    public static final EnumProperty LOG_AXIS = EnumProperty.of("axis", class_2197.class);

    public LogBlock() {
        super(Material.WOOD);
        this.setItemGroup(ItemGroup.BUILDING_BLOCKS);
        this.setStrength(2.0F);
        this.setBlockSoundGroup(WOOD_SOUND_GROUP);
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        byte var4 = 4;
        int var5 = var4 + 1;
        if (var1.isRegionLoaded(var2.add(-var5, -var5, -var5), var2.add(var5, var5, var5))) {
            for (BlockPos var7 : BlockPos.iterate(var2.add(-var4, -var4, -var4), var2.add(var4, var4, var4))) {
                BlockState var8 = var1.getBlockState(var7);
                if (var8.getBlock().getMaterial() == Material.FOLIAGE && !(Boolean)var8.get(LeavesBlock.CHECK_DECAY)) {
                    var1.setBlockState(var7, var8.with(LeavesBlock.CHECK_DECAY, true), 4);
                }
            }
        }
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return super.getStateFromData(var1, var2, var3, var4, var5, var6, var7, var8).with(LOG_AXIS, class_2197.method_8824(var3.method_10538()));
    }
}

