package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.BlockEntityProvider;
import net.minecraft.block.entity.ComparatorBlockEntity;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.EnumProperty;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.entity.decoration.ItemFrameEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class ComparatorBlock extends DiodeBlock implements BlockEntityProvider {
    private static final List MODEL_VARIANTS = Lists.newArrayList(
        "unlit_north",
        "unlit_east",
        "unlit_south",
        "unlit_west",
        "unlit_subtract_north",
        "unlit_subtract_east",
        "unlit_subtract_south",
        "unlit_subtract_west",
        "lit_north",
        "lit_east",
        "lit_south",
        "lit_west",
        "lit_subtract_north",
        "lit_subtract_east",
        "lit_subtract_south",
        "lit_subtract_west"
    );
    private static final BooleanProperty POWERED = BooleanProperty.of("powered");
    private static final EnumProperty MODE = EnumProperty.of("mode", ComparatorBlock__Mode.class);

    public ComparatorBlock(boolean var1) {
        super(var1);
        this.hasBlockEntity = true;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Items.COMPARATOR;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Items.COMPARATOR;
    }

    @Override
    protected int getDelay(int var1) {
        return 2;
    }

    @Override
    protected DiodeBlock getPoweredBlock() {
        return Blocks.POWERED_COMPARATOR;
    }

    @Override
    protected DiodeBlock getUnpoweredBlock() {
        return Blocks.COMPARATOR;
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        boolean var3 = this.powered || (var2 & 8) != 0;
        if (var1 == Direction.DOWN) {
            return Blocks.REDSTONE_TORCH.getSprite(var1);
        } else if (var1 == Direction.UP) {
            return var3 ? Blocks.POWERED_COMPARATOR.sprite : this.sprite;
        } else {
            return var1 == Direction.NORTH ? Blocks.UNLIT_REDSTONE_TORCH.getSprite(var1) : Blocks.DOUBLE_STONE_SLAB.getSprite(Direction.UP);
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    protected boolean isPowered(int var1) {
        return this.powered || (var1 & 8) != 0;
    }

    @Override
    protected int getOutputSignal(WorldView var1, BlockPos var2, int var3) {
        return this.getComparatorBlockEntity(var1, var2).getOutputSignal();
    }

    private int calculateOutputSignal(World var1, BlockPos var2, int var3) {
        return !this.isInCompareMode(var3)
            ? this.getInputSignal(var1, var2, var3)
            : Math.max(this.getInputSignal(var1, var2, var3) - this.getInputSignalFromSides(var1, var2, var3), 0);
    }

    public boolean isInCompareMode(int var1) {
        return (var1 & 4) == 4;
    }

    @Override
    protected boolean shouldBePowered(World var1, BlockPos var2, int var3) {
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
    protected int getInputSignal(World var1, BlockPos var2, int var3) {
        int var4 = super.getInputSignal(var1, var2, var3);
        Direction var5 = getFacing(var3);
        BlockPos var6 = var2.offset(var5);
        Block var7 = var1.getBlock(var6);
        if (var7.isAnalogSignalSource()) {
            var4 = var7.getAnalogSignal(var1, var6, var5.getOpposite().getIdHorizontal());
        } else if (var4 < 15 && var7.isSolid()) {
            var6 = var6.offset(var5);
            var7 = var1.getBlock(var6);
            if (var7.isAnalogSignalSource()) {
                var4 = var7.getAnalogSignal(var1, var6, var5.getOpposite().getIdHorizontal());
            } else if (var7 == Blocks.AIR) {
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

    public ComparatorBlockEntity getComparatorBlockEntity(WorldView var1, BlockPos var2) {
        return (ComparatorBlockEntity)var1.getBlockEntity(var2);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (!var3.abilities.canModifyWorld) {
            return false;
        }

        int var8 = var1.getBlockMetadata(var2);
        boolean var9 = this.powered | (var8 & 8) != 0;
        boolean var10 = !this.isInCompareMode(var8);
        int var11 = var10 ? 4 : 0;
        var11 |= var9 ? 8 : 0;
        var1.playSound(var2.getX() + 0.5, var2.getY() + 0.5, var2.getZ() + 0.5, "random.click", 0.3F, var10 ? 0.55F : 0.5F);
        var1.setBlockMetadata(var2, var11 | var8 & 3, 2);
        this.updateOutputState(var1, var2, var1.random);
        return true;
    }

    @Override
    protected void checkOutputState(World var1, BlockPos var2, Block var3) {
        if (!var1.willTickThisTick(var2, this)) {
            int var4 = var1.getBlockMetadata(var2);
            int var5 = this.calculateOutputSignal(var1, var2, var4);
            int var6 = this.getComparatorBlockEntity(var1, var2).getOutputSignal();
            if (var5 != var6 || this.isPowered(var4) != this.shouldBePowered(var1, var2, var4)) {
                if (this.shouldPrioritize(var1, var2, var4)) {
                    var1.scheduleTick(var2, this, this.getDelay(0), -1);
                } else {
                    var1.scheduleTick(var2, this, this.getDelay(0), 0);
                }
            }
        }
    }

    private void updateOutputState(World var1, BlockPos var2, Random var3) {
        int var4 = var1.getBlockMetadata(var2);
        int var5 = this.calculateOutputSignal(var1, var2, var4);
        int var6 = this.getComparatorBlockEntity(var1, var2).getOutputSignal();
        this.getComparatorBlockEntity(var1, var2).setOutputSignal(var5);
        if (var6 != var5 || !this.isInCompareMode(var4)) {
            boolean var7 = this.shouldBePowered(var1, var2, var4);
            boolean var8 = this.powered || (var4 & 8) != 0;
            if (var8 && !var7) {
                var1.setBlockMetadata(var2, var4 & -9, 2);
            } else if (!var8 && var7) {
                var1.setBlockMetadata(var2, var4 | 8, 2);
            }

            this.updateNeighbors(var1, var2);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (this.powered) {
            int var4 = var1.getBlockMetadata(var2);
            var1.setBlockWithMetadata(var2, this.getUnpoweredBlock(), var4 | 8, 4);
        }

        this.updateOutputState(var1, var2, var3);
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        var1.setBlockEntity(var2, this.createBlockEntity(var1, 0));
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        super.onRemoved(var1, var2, var3, var4);
        var1.removeBlockEntity(var2);
        this.updateNeighbors(var1, var2);
    }

    @Override
    public boolean doEvent(World var1, BlockPos var2, int var3, int var4) {
        super.doEvent(var1, var2, var3, var4);
        BlockEntity var5 = var1.getBlockEntity(var2);
        return var5 != null ? var5.doEvent(var3, var4) : false;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new ComparatorBlockEntity();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, MODE, POWERED);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(POWERED, (var3 & 8) > 0);
        var4.put(MODE, (var3 & 4) > 0 ? ComparatorBlock__Mode.SUBTRACT : ComparatorBlock__Mode.COMPARE);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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
}

