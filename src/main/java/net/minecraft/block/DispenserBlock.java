package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Position;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockSource;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class DispenserBlock extends BlockWithBlockEntity {
    private static final List MODEL_VARIANTS = Lists.newArrayList("down", "up", "north", "south", "west", "east");
    protected static final DirectionProperty FACING = DirectionProperty.of("facing");
    protected static final BooleanProperty TRIGGERED = BooleanProperty.of("triggered");
    public static final Registry BEHAVIORS = new DefaultedRegistry(new DispenseItemBehavior());
    protected Random random = new Random();

    protected DispenserBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        super.onAdded(var1, var2, var3);
        this.updateFacing(var1, var2, var3);
    }

    private void updateFacing(World var1, BlockPos var2, BlockState var3) {
        if (!var1.isClient) {
            Block var4 = var1.getBlock(var2.north());
            Block var5 = var1.getBlock(var2.south());
            Block var6 = var1.getBlock(var2.west());
            Block var7 = var1.getBlock(var2.east());
            Direction var8 = Direction.SOUTH;
            if (var4.isOpaque() && !var5.isOpaque()) {
                var8 = Direction.SOUTH;
            }

            if (var5.isOpaque() && !var4.isOpaque()) {
                var8 = Direction.NORTH;
            }

            if (var6.isOpaque() && !var7.isOpaque()) {
                var8 = Direction.EAST;
            }

            if (var7.isOpaque() && !var6.isOpaque()) {
                var8 = Direction.WEST;
            }

            var1.setBlockState(var2, var3.set(FACING, var8), 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        DispenserBlockEntity var9 = (DispenserBlockEntity)var1.getBlockEntity(var2);
        if (var9 != null) {
            var4.openChestMenu(var9);
        }

        return true;
    }

    protected void dispense(World var1, BlockPos var2) {
        BlockSource var3 = new BlockSource(var1, var2);
        DispenserBlockEntity var4 = (DispenserBlockEntity)var3.getBlockEntity();
        if (var4 != null) {
            int var5 = var4.pickNonEmptySlot();
            if (var5 < 0) {
                var1.doEvent(1001, var2, 0);
            } else {
                ItemStack var6 = var4.getItem(var5);
                DispenseBehavior var7 = this.getDispenseBehavior(var6);
                if (var7 != DispenseBehavior.NONE) {
                    ItemStack var8 = var7.dispense(var3, var6);
                    var4.setItem(var5, var8.size == 0 ? null : var8);
                }
            }
        }
    }

    protected DispenseBehavior getDispenseBehavior(ItemStack var1) {
        return (DispenseBehavior)BEHAVIORS.get(var1.getItem());
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        boolean var5 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var2.up());
        boolean var6 = (Boolean)var3.get(TRIGGERED);
        if (var5 && !var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
            var1.setBlockState(var2, var3.set(TRIGGERED, true), 4);
        } else if (!var5 && var6) {
            var1.setBlockState(var2, var3.set(TRIGGERED, false), 4);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (!var1.isClient) {
            this.dispense(var1, var2);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DispenserBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, PistonBaseBlock.getFacingForPlacement(var1, var2, var8));
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.set(FACING, PistonBaseBlock.getFacingForPlacement(var1, var2, var4)), 2);
        if (var5.hasCustomHoverName()) {
            ((DispenserBlockEntity)var1.getBlockEntity(var2)).setCustomName(var5.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        DispenserBlockEntity var4 = (DispenserBlockEntity)var1.getBlockEntity(var2);
        if (var4 != null) {
            for (int var5 = 0; var5 < var4.getSize(); var5++) {
                ItemStack var6 = var4.getItem(var5);
                if (var6 != null) {
                    float var7 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var6.size > 0) {
                        int var10 = this.random.nextInt(21) + 10;
                        if (var10 > var6.size) {
                            var10 = var6.size;
                        }

                        var6.size -= var10;
                        ItemEntity var11 = new ItemEntity(
                            var1, var2.getX() + var7, var2.getY() + var8, var2.getZ() + var9, new ItemStack(var6.getItem(), var10, var6.getMetadata())
                        );
                        if (var6.hasNbt()) {
                            var11.getItem().setNbt((NbtCompound)var6.getNbt().copy());
                        }

                        float var12 = 0.05F;
                        var11.velocityX = this.random.nextGaussian() * var12;
                        var11.velocityY = this.random.nextGaussian() * var12 + 0.2F;
                        var11.velocityZ = this.random.nextGaussian() * var12;
                        var1.addEntity(var11);
                    }
                }
            }

            var1.updateNeighborComparators(var2, this);
        }

        super.onRemoved(var1, var2, var3);
    }

    public static IPosition getDispensePos(IBlockSource var0) {
        Direction var1 = getDirection(var0.getBlockMetadata());
        double var2 = var0.getX() + 0.7 * var1.getOffsetX();
        double var4 = var0.getY() + 0.7 * var1.getOffsetY();
        double var6 = var0.getZ() + 0.7 * var1.getOffsetZ();
        return new Position(var2, var4, var6);
    }

    public static Direction getDirection(int var0) {
        return Direction.byId(var0 & 7);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2));
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return Direction.SOUTH.getId();
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, getDirection(var3)).set(TRIGGERED, (var3 & 8) > 0);
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if ((Boolean)var1.get(TRIGGERED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, TRIGGERED);
    }
}

