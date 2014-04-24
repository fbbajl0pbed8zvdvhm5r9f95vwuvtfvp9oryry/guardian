package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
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
    @Environment(EnvType.CLIENT)
    private Sprite hopperOutsideSprite;
    @Environment(EnvType.CLIENT)
    private Sprite hopperTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite hopperInsideSprite;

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
    public void addCollisions(World var1, BlockPos var2, Box var3, List var4, Entity var5) {
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        float var6 = 0.125F;
        this.setShape(0.0F, 0.0F, 0.0F, var6, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var6);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(1.0F - var6, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(0.0F, 0.0F, 1.0F - var6, 1.0F, 1.0F, 1.0F);
        super.addCollisions(var1, var2, var3, var4, var5);
        this.setShape(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int getPlacementMetadata(World var1, BlockPos var2, Direction var3, float var4, float var5, float var6, int var7) {
        Direction var8 = var3.getOpposite();
        if (var8 == Direction.UP) {
            var8 = Direction.DOWN;
        }

        return var8.getId();
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new HopperBlockEntity();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        super.onPlaced(var1, var2, var3, var4);
        if (var4.hasCustomHoverName()) {
            HopperBlockEntity var5 = getHopperBlockEntity(var1, var2);
            var5.setCustomName(var4.getHoverName());
        }
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.updateEnabled(var1, var2);
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        HopperBlockEntity var8 = getHopperBlockEntity(var1, var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
        }

        return true;
    }

    @Override
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        this.updateEnabled(var1, var2);
    }

    private void updateEnabled(World var1, BlockPos var2) {
        int var3 = var1.getBlockMetadata(var2);
        Direction var4 = getFacing(var3);
        boolean var5 = !var1.hasNeighborSignal(var2);
        boolean var6 = isEnabled(var3);
        if (var5 != var6) {
            var1.setBlockMetadata(var2, var4.getId() | (var5 ? 0 : 8), 4);
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        HopperBlockEntity var5 = (HopperBlockEntity)var1.getBlockEntity(var2);
        if (var5 != null) {
            for (int var6 = 0; var6 < var5.getSize(); var6++) {
                ItemStack var7 = var5.getItem(var6);
                if (var7 != null) {
                    float var8 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var9 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var7.size > 0) {
                        int var11 = this.random.nextInt(21) + 10;
                        if (var11 > var7.size) {
                            var11 = var7.size;
                        }

                        var7.size -= var11;
                        ItemEntity var12 = new ItemEntity(
                            var1, var2.getX() + var8, var2.getY() + var9, var2.getZ() + var10, new ItemStack(var7.getItem(), var11, var7.getMetadata())
                        );
                        if (var7.hasNbt()) {
                            var12.getItem().setNbt((NbtCompound)var7.getNbt().copy());
                        }

                        float var13 = 0.05F;
                        var12.velocityX = this.random.nextGaussian() * var13;
                        var12.velocityY = this.random.nextGaussian() * var13 + 0.2F;
                        var12.velocityZ = this.random.nextGaussian() * var13;
                        var1.addEntity(var12);
                    }
                }
            }

            var1.updateNeighborComparators(var2, var3);
        }

        super.onRemoved(var1, var2, var3, var4);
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
    public Sprite getSprite(Direction var1, int var2) {
        if (var1 == Direction.UP) {
            return this.hopperTopSprite;
        } else {
            return var1 == Direction.DOWN ? this.hopperInsideSprite : this.hopperOutsideSprite;
        }
    }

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
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
        return InventoryMenu.getAnalogSignal(getHopperBlockEntity(var1, var2));
    }

    public static HopperBlockEntity getHopperBlockEntity(WorldView var0, BlockPos var1) {
        return (HopperBlockEntity)var0.getBlockEntity(var1);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.hopperOutsideSprite = var1.registerSprite("hopper_outside");
        this.hopperTopSprite = var1.registerSprite("hopper_top");
        this.hopperInsideSprite = var1.registerSprite("hopper_inside");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockLayer getRenderLayer() {
        return BlockLayer.CUTOUT_MIPPED;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getFacing(var3));
        var4.put(ENABLED, isEnabled(var3));
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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

