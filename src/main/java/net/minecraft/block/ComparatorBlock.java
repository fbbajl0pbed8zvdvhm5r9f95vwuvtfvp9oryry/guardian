package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4627;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.block.enums.ComparatorMode;
import net.minecraft.block.material.Material;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.state.property.EnumProperty;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class ComparatorBlock extends AbstractRedstoneGateBlock implements BlockEntityProvider {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty MODE = EnumProperty.of("mode", ComparatorMode.class);

    public ComparatorBlock(boolean var1) {
        super(var1);
        this.setDefaultState(this.stateManager.getDefaultState().with(FACING, Direction.NORTH).with(POWERED, false).with(MODE, ComparatorMode.COMPARE));
        this.blockEntity = true;
    }

    @Override
    public String getTranslatedName() {
        return CommonI18n.translate("item.comparator.name");
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Items.COMPARATOR;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.COMPARATOR;
    }

    @Override
    protected int getUpdateDelayInternal(BlockState var1) {
        return 2;
    }

    @Override
    protected BlockState getPoweredState(BlockState var1) {
        Boolean var2 = (Boolean)var1.get(POWERED);
        ComparatorMode var3 = (ComparatorMode)var1.get(MODE);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.POWERED_COMPARATOR.getDefaultState().with(FACING, var4).with(POWERED, var2).with(MODE, var3);
    }

    @Override
    protected BlockState getUnpoweredState(BlockState var1) {
        Boolean var2 = (Boolean)var1.get(POWERED);
        ComparatorMode var3 = (ComparatorMode)var1.get(MODE);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.UNPOWERED_COMPARATOR.getDefaultState().with(FACING, var4).with(POWERED, var2).with(MODE, var3);
    }

    @Override
    protected boolean isPowered(BlockState var1) {
        return this.powered || (Boolean)var1.get(POWERED);
    }

    @Override
    protected int getOutputLevel(BlockView var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        return var4 instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)var4).getOutputSignal() : 0;
    }

    private int calculateOutputSignal(World var1, BlockPos var2, BlockState var3) {
        return var3.get(MODE) == ComparatorMode.SUBTRACT
            ? Math.max(this.getPower(var1, var2, var3) - this.getMaxInputLevelSides(var1, var2, var3), 0)
            : this.getPower(var1, var2, var3);
    }

    @Override
    protected boolean hasPower(World var1, BlockPos var2, BlockState var3) {
        int var4 = this.getPower(var1, var2, var3);
        if (var4 >= 15) {
            return true;
        }

        if (var4 == 0) {
            return false;
        }

        int var5 = this.getMaxInputLevelSides(var1, var2, var3);
        return var5 == 0 ? true : var4 >= var5;
    }

    @Override
    protected int getPower(World var1, BlockPos var2, BlockState var3) {
        int var4 = super.getPower(var1, var2, var3);
        Direction var5 = (Direction)var3.get(FACING);
        BlockPos var6 = var2.offset(var5);
        Block var7 = var1.getBlockState(var6).getBlock();
        if (var7.hasComparatorOutput()) {
            var4 = var7.getComparatorOutput(var1, var6);
        } else if (var4 < 15 && var7.isFullCube()) {
            var6 = var6.offset(var5);
            var7 = var1.getBlockState(var6).getBlock();
            if (var7.hasComparatorOutput()) {
                var4 = var7.getComparatorOutput(var1, var6);
            } else if (var7.getMaterial() == Material.AIR) {
                ItemFrameEntity var8 = this.getAttachedItemFrame(var1, var5, var6);
                if (var8 != null) {
                    var4 = var8.getComparatorPower();
                }
            }
        }

        return var4;
    }

    private ItemFrameEntity getAttachedItemFrame(World var1, Direction var2, BlockPos var3) {
        List var4 = var1.getEntitiesInBox(
            ItemFrameEntity.class,
            new Box(var3.getX(), var3.getY(), var3.getZ(), var3.getX() + 1, var3.getY() + 1, var3.getZ() + 1),
            new class_4627(this, var2)
        );
        return var4.size() == 1 ? (ItemFrameEntity)var4.get(0) : null;
    }

    @Override
    public boolean onUse(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var4.abilities.allowModifyWorld) {
            return false;
        }

        var3 = var3.withDefaultValue(MODE);
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var3.get(MODE) == ComparatorMode.SUBTRACT ? 0.55F : 0.5F);
        var1.setBlockState(var2, var3, 2);
        this.update(var1, var2, var3);
        return true;
    }

    @Override
    protected void updatePowered(World var1, BlockPos var2, BlockState var3) {
        if (!var1.hasScheduledTick(var2, this)) {
            int var4 = this.calculateOutputSignal(var1, var2, var3);
            BlockEntity var5 = var1.getBlockEntity(var2);
            int var6 = var5 instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)var5).getOutputSignal() : 0;
            if (var4 != var6 || this.isPowered(var3) != this.hasPower(var1, var2, var3)) {
                if (this.isTargetNotAligned(var1, var2, var3)) {
                    var1.createAndScheduleBlockTick(var2, this, 2, -1);
                } else {
                    var1.createAndScheduleBlockTick(var2, this, 2, 0);
                }
            }
        }
    }

    private void update(World var1, BlockPos var2, BlockState var3) {
        int var4 = this.calculateOutputSignal(var1, var2, var3);
        BlockEntity var5 = var1.getBlockEntity(var2);
        int var6 = 0;
        if (var5 instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity var7 = (ComparatorBlockEntity)var5;
            var6 = var7.getOutputSignal();
            var7.setOutputSignal(var4);
        }

        if (var6 != var4 || var3.get(MODE) == ComparatorMode.COMPARE) {
            boolean var9 = this.hasPower(var1, var2, var3);
            boolean var8 = this.isPowered(var3);
            if (var8 && !var9) {
                var1.setBlockState(var2, var3.with(POWERED, false), 2);
            } else if (!var8 && var9) {
                var1.setBlockState(var2, var3.with(POWERED, true), 2);
            }

            this.updateTarget(var1, var2, var3);
        }
    }

    @Override
    public void onScheduledTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.powered) {
            var1.setBlockState(var2, this.getUnpoweredState(var3).with(POWERED, true), 4);
        }

        this.update(var1, var2, var3);
    }

    @Override
    public void onCreation(World var1, BlockPos var2, BlockState var3) {
        super.onCreation(var1, var2, var3);
        var1.setBlockEntity(var2, this.createBlockEntity(var1, 0));
    }

    @Override
    public void onBreaking(World var1, BlockPos var2, BlockState var3) {
        super.onBreaking(var1, var2, var3);
        var1.removeBlockEntity(var2);
        this.updateTarget(var1, var2, var3);
    }

    @Override
    public boolean onEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        super.onEvent(var1, var2, var3, var4, var5);
        BlockEntity var6 = var1.getBlockEntity(var2);
        return var6 == null ? false : var6.onBlockAction(var4, var5);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new ComparatorBlockEntity();
    }

    @Override
    public BlockState stateFromData(int var1) {
        return this.getDefaultState()
            .with(FACING, Direction.fromHorizontal(var1))
            .with(POWERED, (var1 & 8) > 0)
            .with(MODE, (var1 & 4) > 0 ? ComparatorMode.SUBTRACT : ComparatorMode.COMPARE);
    }

    @Override
    public int getData(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if (var1.get(MODE) == ComparatorMode.SUBTRACT) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateManager appendProperties() {
        return new StateManager(this, FACING, MODE, POWERED);
    }

    @Override
    public BlockState getStateFromData(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.getDefaultState().with(FACING, var8.getHorizontalDirection().getOpposite()).with(POWERED, false).with(MODE, ComparatorMode.COMPARE);
    }
}

