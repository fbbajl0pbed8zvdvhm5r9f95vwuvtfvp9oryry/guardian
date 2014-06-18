package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.BooleanProperty;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.client.render.block.BlockLayer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class HopperBlock extends BlockWithBlockEntity {
    private static final List MODEL_VARIANTS = Lists.newArrayList("down", "north", "south", "west", "east");
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", new HopperBlock__35666812());
    protected static final BooleanProperty ENABLED = BooleanProperty.of("enabled");
    private final Random random = new Random();

    public HopperBlock() {
        super(Material.IRON);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void updateShape(WorldView var1, BlockPos var2) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void addCollisions(World var1, BlockPos var2, BlockState var3, Box var4, List var5, Entity var6) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        float var7 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var7, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var7);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(1.0F - var7, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 1.0F - var7, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5, var6);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        Direction var9 = var3.getOpposite();
        if (var9 == Direction.UP) {
            var9 = Direction.DOWN;
        }

        return this.defaultState().set(FACING, var9);
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        super.onPlaced(var1, var2, var3, var4, var5);
        if (var5.hasCustomHoverName()) {
            HopperBlockEntity var6 = getHopperBlockEntity(var1, var2);
            var6.setCustomName(var5.getHoverName());
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
        this.updateEnabled(var1, var2, var3);
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        HopperBlockEntity var9 = getHopperBlockEntity(var1, var2);
        if (var9 != null) {
            var4.openChestMenu(var9);
        }

        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, BlockState var3, Block var4) {
        this.updateEnabled(var1, var2, var3);
    }

    private void updateEnabled(World var1, BlockPos var2, BlockState var3) {
        boolean var4 = !var1.hasNeighborSignal(var2);
        boolean var5 = (Boolean)var3.get(ENABLED);
        if (var4 != var5) {
            var1.setBlockState(var2, var3.set(ENABLED, var4), 4);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        HopperBlockEntity var4 = (HopperBlockEntity)var1.getBlockEntity(var2);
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

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderFace(WorldView var1, BlockPos var2, Direction var3) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    public static Direction getFacing(int var0) {
        return Direction.byId(var0 & 7);
    }

    public static boolean isEnabled(int var0) {
        return (var0 & 8) != 8;
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal(getHopperBlockEntity(var1, var2));
    }

    public static HopperBlockEntity getHopperBlockEntity(WorldView var0, BlockPos var1) {
        return (HopperBlockEntity)var0.getBlockEntity(var1);
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, getFacing(var3)).set(ENABLED, isEnabled(var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        int var2 = 0;
        var2 |= ((Direction)var1.get(FACING)).getId();
        if (!(Boolean)var1.get(ENABLED)) {
            var2 |= 8;
        }

        return var2;
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING, ENABLED);
    }
}

