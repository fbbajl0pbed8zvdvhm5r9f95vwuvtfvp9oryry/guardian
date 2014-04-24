package net.minecraft.block;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import java.util.HashMap;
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
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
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
    @Environment(EnvType.CLIENT)
    protected Sprite topSprite;
    @Environment(EnvType.CLIENT)
    protected Sprite horizontalSprite;
    @Environment(EnvType.CLIENT)
    protected Sprite verticalSprite;

    protected DispenserBlock() {
        super(Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void onAdded(World var1, BlockPos var2) {
        super.onAdded(var1, var2);
        this.updateFacing(var1, var2);
    }

    private void updateFacing(World var1, BlockPos var2) {
        if (!var1.isClient) {
            Block var3 = var1.getBlock(var2.north());
            Block var4 = var1.getBlock(var2.south());
            Block var5 = var1.getBlock(var2.west());
            Block var6 = var1.getBlock(var2.east());
            byte var7 = 3;
            if (var3.isOpaque() && !var4.isOpaque()) {
                var7 = 3;
            }

            if (var4.isOpaque() && !var3.isOpaque()) {
                var7 = 2;
            }

            if (var5.isOpaque() && !var6.isOpaque()) {
                var7 = 5;
            }

            if (var6.isOpaque() && !var5.isOpaque()) {
                var7 = 4;
            }

            var1.setBlockMetadata(var2, var7, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(Direction var1, int var2) {
        Direction var3 = Direction.byId(var2 & 7);
        if (var1 == var3) {
            return var3 != Direction.UP && var3 != Direction.DOWN ? this.horizontalSprite : this.verticalSprite;
        } else if (var3 == Direction.UP || var3 == Direction.DOWN) {
            return this.topSprite;
        } else {
            return var1 != Direction.UP && var1 != Direction.DOWN ? this.sprite : this.topSprite;
        }
    }

    @Override
    public List getModelVariants() {
        return MODEL_VARIANTS;
    }

    @Override
    public boolean use(World var1, BlockPos var2, PlayerEntity var3, Direction var4, float var5, float var6, float var7) {
        if (var1.isClient) {
            return true;
        }

        DispenserBlockEntity var8 = (DispenserBlockEntity)var1.getBlockEntity(var2);
        if (var8 != null) {
            var3.openChestMenu(var8);
        }

        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("furnace_side");
        this.topSprite = var1.registerSprite("furnace_top");
        this.horizontalSprite = var1.registerSprite(this.getSpriteName() + "_front_horizontal");
        this.verticalSprite = var1.registerSprite(this.getSpriteName() + "_front_vertical");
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
    public void neighborChanged(World var1, BlockPos var2, Block var3) {
        boolean var4 = var1.hasNeighborSignal(var2) || var1.hasNeighborSignal(var2.up());
        int var5 = var1.getBlockMetadata(var2);
        boolean var6 = (var5 & 8) != 0;
        if (var4 && !var6) {
            var1.scheduleTick(var2, this, this.getTickRate(var1));
            var1.setBlockMetadata(var2, var5 | 8, 4);
        } else if (!var4 && var6) {
            var1.setBlockMetadata(var2, var5 & -9, 4);
        }
    }

    @Override
    public void tick(World var1, BlockPos var2, Random var3) {
        if (!var1.isClient) {
            this.dispense(var1, var2);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new DispenserBlockEntity();
    }

    @Override
    public void onPlaced(World var1, BlockPos var2, LivingEntity var3, ItemStack var4) {
        int var5 = PistonBaseBlock.getFacingForPlacement(var1, var2, var3).getId();
        var1.setBlockMetadata(var2, var5, 2);
        if (var4.hasCustomHoverName()) {
            ((DispenserBlockEntity)var1.getBlockEntity(var2)).setCustomName(var4.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, BlockPos var2, Block var3, int var4) {
        DispenserBlockEntity var5 = (DispenserBlockEntity)var1.getBlockEntity(var2);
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
    public int getAnalogSignal(World var1, BlockPos var2, int var3) {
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

    @Environment(EnvType.CLIENT)
    @Override
    public BlockState getStateFromMetadata(WorldView var1, BlockPos var2, int var3) {
        HashMap var4 = Maps.newHashMap();
        var4.put(FACING, getDirection(var3));
        var4.put(TRIGGERED, (var3 & 8) > 0);
        return this.stateDefinition().get(var4);
    }

    @Environment(EnvType.CLIENT)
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

