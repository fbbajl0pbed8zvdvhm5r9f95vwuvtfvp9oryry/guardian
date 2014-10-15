package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.JukeboxBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.material.MaterialColor;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithEntity {
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");

    protected JukeboxBlock() {
        super(Material.WOOD, MaterialColor.DIRT);
        this.setDefaultState(this.stateManager.getDefaultState().with(HAS_RECORD, false));
        this.setItemGroup(ItemGroup.DECORATIONS);
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(HAS_RECORD)) {
            this.removeRecord(var1, var2, var3);
            var3 = var3.with(HAS_RECORD, false);
            var1.setBlockState(var2, var3, 2);
            return true;
        } else {
            return false;
        }
    }

    public void setRecord(World var1, BlockPos var2, BlockState var3, ItemStack var4) {
        if (!var1.isClient) {
            BlockEntity var5 = var1.getBlockEntity(var2);
            if (var5 instanceof JukeboxBlockEntity) {
                ((JukeboxBlockEntity)var5).method_4783(new ItemStack(var4.getItem(), 1, var4.getData()));
                var1.setBlockState(var2, var3.with(HAS_RECORD, true), 2);
            }
        }
    }

    private void removeRecord(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BlockEntity var4 = var1.getBlockEntity(var2);
            if (var4 instanceof JukeboxBlockEntity) {
                JukeboxBlockEntity var5 = (JukeboxBlockEntity)var4;
                ItemStack var6 = var5.method_4782();
                if (var6 != null) {
                    var1.syncGlobalEvent(1005, var2, 0);
                    var1.playMusicDisc(var2, null);
                    var5.method_4783(null);
                    float var7 = 0.7F;
                    double var8 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    double var10 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.2 + 0.6;
                    double var12 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    ItemStack var14 = var6.copy();
                    ItemEntity var15 = new ItemEntity(var1, var2.getX() + var8, var2.getY() + var10, var2.getZ() + var12, var14);
                    var15.setToDefaultPickupDelay();
                    var1.spawnEntity(var15);
                }
            }
        }
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        this.removeRecord(var1, var2, var3);
        super.onBreaking(var1, var2, var3);
    }

    @Override
    public void randomDropAsItem(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            super.randomDropAsItem(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new JukeboxBlockEntity();
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int getComparatorOutput(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        if (var3 instanceof JukeboxBlockEntity) {
            ItemStack var4 = ((JukeboxBlockEntity)var3).method_4782();
            if (var4 != null) {
                return Item.getRawId(var4.getItem()) + 1 - Item.getRawId(Items.RECORD_13);
            }
        }

        return 0;
    }

    @Override
    public int getBlockType() {
        return 3;
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState().with(HAS_RECORD, var1 > 0);
    }

    @Override
    public int getData(BlockState var1) {
        return var1.get(HAS_RECORD) ? 1 : 0;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, HAS_RECORD);
    }
}

