package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenseBehavior;
import net.minecraft.block.dispenser.DispenseItemBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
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
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.IPosition;
import net.minecraft.util.math.Position;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.BlockSource;
import net.minecraft.world.IBlockSource;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithBlockEntity {
    public static final Registry BEHAVIORS = new DefaultedRegistry(new DispenseItemBehavior());
    protected Random random = new Random();
    @Environment(EnvType.CLIENT)
    protected Sprite topSprite;
    @Environment(EnvType.CLIENT)
    protected Sprite horizontalSprite;
    @Environment(EnvType.CLIENT)
    protected Sprite verticalSprite;

    protected DispenserBlock(int var1) {
        super(var1, Material.STONE);
        this.setCreativeModeTab(CreativeModeTab.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateFacing(var1, var2, var3, var4);
    }

    private void updateFacing(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            int var5 = var1.getBlock(var2, var3, var4 - 1);
            int var6 = var1.getBlock(var2, var3, var4 + 1);
            int var7 = var1.getBlock(var2 - 1, var3, var4);
            int var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (Block.IS_SOLID_RENDER[var5] && !Block.IS_SOLID_RENDER[var6]) {
                var9 = 3;
            }

            if (Block.IS_SOLID_RENDER[var6] && !Block.IS_SOLID_RENDER[var5]) {
                var9 = 2;
            }

            if (Block.IS_SOLID_RENDER[var7] && !Block.IS_SOLID_RENDER[var8]) {
                var9 = 5;
            }

            if (Block.IS_SOLID_RENDER[var8] && !Block.IS_SOLID_RENDER[var7]) {
                var9 = 4;
            }

            var1.setBlockMetadata(var2, var3, var4, var9, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        int var3 = var2 & 7;
        if (var1 == var3) {
            return var3 != 1 && var3 != 0 ? this.horizontalSprite : this.verticalSprite;
        } else if (var3 == 1 || var3 == 0) {
            return this.topSprite;
        } else {
            return var1 != 1 && var1 != 0 ? this.sprite : this.topSprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("furnace_side");
        this.topSprite = var1.registerSprite("furnace_top");
        this.horizontalSprite = var1.registerSprite(this.getSpriteName() + "_front_horizontal");
        this.verticalSprite = var1.registerSprite(this.getSpriteName() + "_front_vertical");
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        DispenserBlockEntity var10 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openDispenserMenu(var10);
        }

        return true;
    }

    protected void dispense(World var1, int var2, int var3, int var4) {
        BlockSource var5 = new BlockSource(var1, var2, var3, var4);
        DispenserBlockEntity var6 = (DispenserBlockEntity)var5.getBlockEntity();
        if (var6 != null) {
            int var7 = var6.pickNonEmptySlot();
            if (var7 < 0) {
                var1.doEvent(1001, var2, var3, var4, 0);
            } else {
                ItemStack var8 = var6.getItem(var7);
                DispenseBehavior var9 = this.getDispenseBehavior(var8);
                if (var9 != DispenseBehavior.NONE) {
                    ItemStack var10 = var9.dispense(var5, var8);
                    var6.setItem(var7, var10.size == 0 ? null : var10);
                }
            }
        }
    }

    protected DispenseBehavior getDispenseBehavior(ItemStack var1) {
        return (DispenseBehavior)BEHAVIORS.get(var1.getItem());
    }

    @Override
    public void neighborChanged(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = var1.hasNeighborSignal(var2, var3, var4) || var1.hasNeighborSignal(var2, var3 + 1, var4);
        int var7 = var1.getBlockMetadata(var2, var3, var4);
        boolean var8 = (var7 & 8) != 0;
        if (var6 && !var8) {
            var1.scheduleTick(var2, var3, var4, this.id, this.getTickRate(var1));
            var1.setBlockMetadata(var2, var3, var4, var7 | 8, 4);
        } else if (!var6 && var8) {
            var1.setBlockMetadata(var2, var3, var4, var7 & -9, 4);
        }
    }

    @Override
    public void tick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isMultiplayer) {
            this.dispense(var1, var2, var3, var4);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DispenserBlockEntity();
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = PistonBaseBlock.getFacingForPlacement(var1, var2, var3, var4, var5);
        var1.setBlockMetadata(var2, var3, var4, var7, 2);
        if (var6.hasCustomHoverName()) {
            ((DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, int var5, int var6) {
        DispenserBlockEntity var7 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getSize(); var8++) {
                ItemStack var9 = var7.getItem(var8);
                if (var9 != null) {
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var9.size > 0) {
                        int var13 = this.random.nextInt(21) + 10;
                        if (var13 > var9.size) {
                            var13 = var9.size;
                        }

                        var9.size -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getMetadata()));
                        if (var9.hasNbt()) {
                            var14.getItem().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.addEntity(var14);
                    }
                }
            }

            var1.updateNeighborComparators(var2, var3, var4, var5);
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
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
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2, var3, var4));
    }
}

