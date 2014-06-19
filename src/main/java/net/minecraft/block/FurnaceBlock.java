package net.minecraft.block;

import com.google.common.collect.Lists;
import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.BlockState;
import net.minecraft.block.state.StateDefinition;
import net.minecraft.block.state.property.DirectionProperty;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.entity.particle.ParticleType;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Direction__Plane;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;

public class FurnaceBlock extends BlockWithBlockEntity {
    private static final List MODEL_VARIANTS = Lists.newArrayList("north", "south", "west", "east");
    protected static final DirectionProperty FACING = DirectionProperty.of("facing", Direction__Plane.HORIZONTAL);
    private final Random random = new Random();
    private final boolean lit;
    private static boolean ignoreBlockRemoval;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.lit = var1;
    }

    @Override
    public Item getDropItem(BlockState var1, Random var2, int var3) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public void onAdded(World var1, BlockPos var2, BlockState var3) {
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
            } else if (var5.isOpaque() && !var4.isOpaque()) {
                var8 = Direction.NORTH;
            } else if (var6.isOpaque() && !var7.isOpaque()) {
                var8 = Direction.EAST;
            } else if (var7.isOpaque() && !var6.isOpaque()) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, BlockPos var2, BlockState var3, Random var4) {
        if (this.lit) {
            Direction var5 = (Direction)var3.get(FACING);
            float var6 = var2.getX() + 0.5F;
            float var7 = var2.getY() + 0.0F + var4.nextFloat() * 6.0F / 16.0F;
            float var8 = var2.getZ() + 0.5F;
            float var9 = 0.52F;
            float var10 = var4.nextFloat() * 0.6F - 0.3F;
            switch (var5) {
                case WEST:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 - var9, var7, var8 + var10, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 - var9, var7, var8 + var10, 0.0, 0.0, 0.0);
                    break;
                case EAST:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var9, var7, var8 + var10, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var9, var7, var8 + var10, 0.0, 0.0, 0.0);
                    break;
                case NORTH:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var10, var7, var8 - var9, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var10, var7, var8 - var9, 0.0, 0.0, 0.0);
                    break;
                case SOUTH:
                    var1.addParticle(ParticleType.SMOKE_NORMAL, var6 + var10, var7, var8 + var9, 0.0, 0.0, 0.0);
                    var1.addParticle(ParticleType.FLAME, var6 + var10, var7, var8 + var9, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean use(World var1, BlockPos var2, BlockState var3, PlayerEntity var4, Direction var5, float var6, float var7, float var8) {
        if (var1.isClient) {
            return true;
        }

        FurnaceBlockEntity var9 = (FurnaceBlockEntity)var1.getBlockEntity(var2);
        if (var9 != null) {
            var4.openChestMenu(var9);
        }

        return true;
    }

    public static void updateLitState(boolean var0, World var1, BlockPos var2) {
        BlockState var3 = var1.getBlockState(var2);
        BlockEntity var4 = var1.getBlockEntity(var2);
        ignoreBlockRemoval = true;
        if (var0) {
            var1.setBlockState(var2, Blocks.LIT_FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.LIT_FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
        } else {
            var1.setBlockState(var2, Blocks.FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
            var1.setBlockState(var2, Blocks.FURNACE.defaultState().set(FACING, var3.get(FACING)), 3);
        }

        ignoreBlockRemoval = false;
        if (var4 != null) {
            var4.cancelRemoval();
            var1.setBlockEntity(var2, var4);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new FurnaceBlockEntity();
    }

    @Override
    public BlockState getPlacementState(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7, LivingEntity var8) {
        return this.defaultState().set(FACING, var8.getHorizontalFacing().getOpposite());
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, BlockState var3, LivingEntity var4, ItemStack var5) {
        var1.setBlockState(var2, var3.set(FACING, var4.getHorizontalFacing().getOpposite()), 2);
        if (var5.hasCustomHoverName()) {
            ((FurnaceBlockEntity)var1.getBlockEntity(var2)).setCustomName(var5.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, BlockState var3) {
        if (!ignoreBlockRemoval) {
            FurnaceBlockEntity var4 = (FurnaceBlockEntity)var1.getBlockEntity(var2);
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
        }

        super.onRemoved(var1, var2, var3);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, BlockPos var2) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, BlockPos var2) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public int getRenderType() {
        return 3;
    }

    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        return this.defaultState().set(FACING, Direction.byId(var3));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getMetadataForRendering(int var1) {
        return Direction.SOUTH.getId();
    }

    @Override
    public int getMetadataFromState(BlockState var1) {
        return ((Direction)var1.get(FACING)).getId();
    }

    @Override
    protected StateDefinition createStateDefinition() {
        return new StateDefinition(this, FACING);
    }
}

