package net.minecraft.block;

import net.minecraft.block.entity.BlockEntity;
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
        super(Material.WOOD);
        this.setCreativeModeTab(CreativeModeTab.DECORATIONS);
    }

    @Override
    public BlockState defaultState() {
        BlockState var1 = super.defaultState();
        return var1.set(HAS_RECORD, false);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!(Boolean)var3.get(HAS_RECORD)) {
            return false;
        }

        this.removeRecord(var1, var2, var3);
        return true;
    }

    public void setRecord(World var1, BlockPos var2, BlockState var3, ItemStack var4) {
        if (!var1.isClient) {
            JukeboxBlock__JukeboxBlockEntity var5 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2);
            if (var5 != null) {
                var5.setRecord(var4.copy());
                var1.setBlockState(var2, var3.set(HAS_RECORD, true), 2);
            }
        }
    }

    public BlockState removeRecord(World var1, BlockPos var2, BlockState var3) {
        if (var1.isClient) {
            return var3;
        }

        JukeboxBlock__JukeboxBlockEntity var4 = (JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2);
        if (var4 == null) {
            return var3;
        }

        ItemStack var5 = var4.getRecord();
        if (var5 == null) {
            return var3;
        }

        var1.doEvent(1005, var2, 0);
        var1.playRecordMusic(var2, null);
        var4.setRecord(null);
        var3 = var3.set(HAS_RECORD, false);
        var1.setBlockState(var2, var3, 2);
        float var6 = 0.7F;
        double var7 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
        double var9 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.2 + 0.6;
        double var11 = var1.random.nextFloat() * var6 + (1.0F - var6) * 0.5;
        ItemStack var13 = var5.copy();
        ItemEntity var14 = new ItemEntity(var1, var2.getX() + var7, var2.getY() + var9, var2.getZ() + var11, var13);
        var14.setDefaultPickUpDelay();
        var1.addEntity(var14);
        return var3;
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        var3 = this.removeRecord(var1, var2, var3);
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
        ItemStack var3 = ((JukeboxBlock__JukeboxBlockEntity)var1.getBlockEntity(var2)).getRecord();
        return var3 == null ? 0 : Item.getId(var3.getItem()) + 1 - Item.getId(Items.RECORD_13);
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

