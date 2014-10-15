package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.MapColor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

public class JukeboxBlock extends BlockWithBlockEntity {
    public static final BooleanProperty HAS_RECORD = BooleanProperty.of("has_record");

    protected JukeboxBlock() {
        super(Material.WOOD, MapColor.DIRT);
        this.setDefaultState(this.stateDefinition.any().set(HAS_RECORD, false));
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if ((Boolean)var3.get(HAS_RECORD)) {
            this.removeRecord(var1, var2, var3);
            var3 = var3.set(HAS_RECORD, false);
            var1.setBlockState(var2, var3, 2);
            return true;
        } else {
            return false;
        }
    }

    public void setRecord(World var1, BlockPos var2, BlockState var3, ItemStack var4) {
        if (!var1.isClient) {
            BlockEntity var5 = var1.getBlockEntity(var2);
            if (var5 instanceof JukeboxBlock__JukeboxBlockEntity) {
                ((JukeboxBlock__JukeboxBlockEntity)var5).setRecord(new ItemStack(var4.getItem(), 1, var4.getMetadata()));
                var1.setBlockState(var2, var3.set(HAS_RECORD, true), 2);
            }
        }
    }

    private void removeRecord(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            BlockEntity var4 = var1.getBlockEntity(var2);
            if (var4 instanceof JukeboxBlock__JukeboxBlockEntity) {
                JukeboxBlock__JukeboxBlockEntity var5 = (JukeboxBlock__JukeboxBlockEntity)var4;
                ItemStack var6 = var5.getRecord();
                if (var6 != null) {
                    var1.doEvent(1005, var2, 0);
                    var1.playRecordMusic(var2, null);
                    var5.setRecord(null);
                    float var7 = 0.7F;
                    double var8 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    double var10 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.2 + 0.6;
                    double var12 = var1.random.nextFloat() * var7 + (1.0F - var7) * 0.5;
                    ItemStack var14 = var6.copy();
                    ItemEntity var15 = new ItemEntity(var1, var2.getX() + var8, var2.getY() + var10, var2.getZ() + var12, var14);
                    var15.setDefaultPickUpDelay();
                    var1.addEntity(var15);
                }
            }
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        this.removeRecord(var1, var2, var3);
        super.onRemoved(var1, var2, var3);
    }

    @Override
    public void dropItems(World var1, BlockPos var2, BlockState var3, float var4, int var5) {
        if (!var1.isClient) {
            super.dropItems(var1, var2, var3, var4, 0);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new JukeboxBlock__JukeboxBlockEntity();
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        BlockEntity var3 = var1.getBlockEntity(var2);
        if (var3 instanceof JukeboxBlock__JukeboxBlockEntity) {
            ItemStack var4 = ((JukeboxBlock__JukeboxBlockEntity)var3).getRecord();
            if (var4 != null) {
                return Item.getId(var4.getItem()) + 1 - Item.getId(Items.RECORD_13);
            }
        }

        return 0;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState().set(HAS_RECORD, var1 > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return var1.get(HAS_RECORD) ? 1 : 0;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, HAS_RECORD);
    }
}

