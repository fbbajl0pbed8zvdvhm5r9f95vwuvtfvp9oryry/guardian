package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.locale.I18n;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock implements BlockEntityProvider {
    public static final BooleanProperty POWERED = BooleanProperty.of("powered");
    public static final EnumProperty MODE = EnumProperty.of("mode", ComparatorBlock__Mode.class);

    public ComparatorBlock(boolean var1) {
        super(var1);
        this.setDefaultState(this.stateDefinition.any().set(FACING, Direction.NORTH).set(POWERED, false).set(MODE, ComparatorBlock__Mode.COMPARE));
        this.hasBlockEntity = true;
    }

    @Override
    public String getName() {
        return I18n.translate("item.comparator.name");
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
    protected int getDelay(BlockState var1) {
        return 2;
    }

    @Override
    protected BlockState setUnpowered(BlockState var1) {
        Boolean var2 = (Boolean)var1.get(POWERED);
        ComparatorBlock__Mode var3 = (ComparatorBlock__Mode)var1.get(MODE);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.POWERED_COMPARATOR.defaultState().set(FACING, var4).set(POWERED, var2).set(MODE, var3);
    }

    @Override
    protected BlockState setPowered(BlockState var1) {
        Boolean var2 = (Boolean)var1.get(POWERED);
        ComparatorBlock__Mode var3 = (ComparatorBlock__Mode)var1.get(MODE);
        Direction var4 = (Direction)var1.get(FACING);
        return Blocks.COMPARATOR.defaultState().set(FACING, var4).set(POWERED, var2).set(MODE, var3);
    }

    @Override
    protected boolean isPowered(BlockState var1) {
        return this.powered || (Boolean)var1.get(POWERED);
    }

    @Override
    protected int getOutputSignal(WorldView var1, BlockPos var2, BlockState var3) {
        BlockEntity var4 = var1.getBlockEntity(var2);
        return var4 instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)var4).getOutputSignal() : 0;
    }

    private int calculateOutputSignal(World var1, BlockPos var2, BlockState var3) {
        return var3.get(MODE) == ComparatorBlock__Mode.SUBTRACT
            ? Math.max(this.getInputSignal(var1, var2, var3) - this.getInputSignalFromSides(var1, var2, var3), 0)
            : this.getInputSignal(var1, var2, var3);
    }

    @Override
    protected boolean shouldBePowered(World var1, BlockPos var2, BlockState var3) {
        int var4 = this.getInputSignal(var1, var2, var3);
        if (var4 >= 15) {
            return true;
        }

        if (var4 == 0) {
            return false;
        }

        int var5 = this.getInputSignalFromSides(var1, var2, var3);
        return var5 == 0 ? true : var4 >= var5;
    }

    @Override
    protected int getInputSignal(World var1, BlockPos var2, BlockState var3) {
        int var4 = super.getInputSignal(var1, var2, var3);
        Direction var5 = (Direction)var3.get(FACING);
        BlockPos var6 = var2.offset(var5);
        Block var7 = var1.getBlockState(var6).getBlock();
        if (var7.isAnalogSignalSource()) {
            var4 = var7.getAnalogSignal(var1, var6);
        } else if (var4 < 15 && var7.isSolid()) {
            var6 = var6.offset(var5);
            var7 = var1.getBlockState(var6).getBlock();
            if (var7.isAnalogSignalSource()) {
                var4 = var7.getAnalogSignal(var1, var6);
            } else if (var7.getMaterial() == Material.AIR) {
                ItemFrameEntity var8 = this.getItemFrame(var1, var5, var6);
                if (var8 != null) {
                    var4 = var8.getAnalogSignal();
                }
            }
        }

        return var4;
    }

    private ItemFrameEntity getItemFrame(World var1, Direction var2, BlockPos var3) {
        List var4 = var1.getEntitiesOfType(
            ItemFrameEntity.class,
            new Box(var3.getX(), var3.getY(), var3.getZ(), var3.getX() + 1, var3.getY() + 1, var3.getZ() + 1),
            new ComparatorBlock__54804355(this, var2)
        );
        return var4.size() == 1 ? (ItemFrameEntity)var4.get(0) : null;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (!var4.abilities.canModifyWorld) {
            return false;
        }

        var3 = var3.next(MODE);
        var1.playSound(
            var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var3.get(MODE) == ComparatorBlock__Mode.SUBTRACT ? 0.55F : 0.5F
        );
        var1.setBlockState(var2, var3, 2);
        this.updateOutputState(var1, var2, var3);
        return true;
    }

    @Override
    protected void checkOutputState(World var1, BlockPos var2, BlockState var3) {
        if (!var1.willTickThisTick(var2, this)) {
            int var4 = this.calculateOutputSignal(var1, var2, var3);
            BlockEntity var5 = var1.getBlockEntity(var2);
            int var6 = var5 instanceof ComparatorBlockEntity ? ((ComparatorBlockEntity)var5).getOutputSignal() : 0;
            if (var4 != var6 || this.isPowered(var3) != this.shouldBePowered(var1, var2, var3)) {
                if (this.shouldPrioritize(var1, var2, var3)) {
                    var1.scheduleTick(var2, this, 2, -1);
                } else {
                    var1.scheduleTick(var2, this, 2, 0);
                }
            }
        }
    }

    private void updateOutputState(World var1, BlockPos var2, BlockState var3) {
        int var4 = this.calculateOutputSignal(var1, var2, var3);
        BlockEntity var5 = var1.getBlockEntity(var2);
        int var6 = 0;
        if (var5 instanceof ComparatorBlockEntity) {
            ComparatorBlockEntity var7 = (ComparatorBlockEntity)var5;
            var6 = var7.getOutputSignal();
            var7.setOutputSignal(var4);
        }

        if (var6 != var4 || var3.get(MODE) == ComparatorBlock__Mode.COMPARE) {
            boolean var9 = this.shouldBePowered(var1, var2, var3);
            boolean var8 = this.isPowered(var3);
            if (var8 && !var9) {
                var1.setBlockState(var2, var3.set(POWERED, false), 2);
            } else if (!var8 && var9) {
                var1.setBlockState(var2, var3.set(POWERED, true), 2);
            }

            this.updateNeighbors(var1, var2, var3);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.powered) {
            var1.setBlockState(var2, this.setPowered(var3).set(POWERED, true), 4);
        }

        this.updateOutputState(var1, var2, var3);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        var1.setBlockEntity(var2, this.createBlockEntity(var1, 0));
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        super.onRemoved(var1, var2, var3);
        var1.removeBlockEntity(var2);
        this.updateNeighbors(var1, var2, var3);
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, BlockState var3, int var4, int var5) {
        super.doEvent(var1, var2, var3, var4, var5);
        BlockEntity var6 = var1.getBlockEntity(var2);
        return var6 == null ? false : var6.doEvent(var4, var5);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new ComparatorBlockEntity();
    }

    @Override
    public BlockState getStateFromMetadata(int var1) {
        return this.defaultState()
            .set(FACING, Direction.byIdHorizontal(var1))
            .set(POWERED, (var1 & 8) > 0)
            .set(MODE, (var1 & 4) > 0 ? ComparatorBlock__Mode.SUBTRACT : ComparatorBlock__Mode.COMPARE);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getIdHorizontal();
        if ((Boolean)var1.get(POWERED)) {
            var2 |= 8;
        }

        if (var1.get(MODE) == ComparatorBlock__Mode.SUBTRACT) {
            var2 |= 4;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, MODE, POWERED);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite()).set(POWERED, false).set(MODE, ComparatorBlock__Mode.COMPARE);
    }
}

