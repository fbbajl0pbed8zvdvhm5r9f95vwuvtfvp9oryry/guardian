package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.dispenser.DispenserBehavior;
import net.minecraft.block.dispenser.ItemDispenserBehavior;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.BlockPointer;
import net.minecraft.util.math.BlockPointerImpl;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Position;
import net.minecraft.util.math.PositionImpl;
import net.minecraft.util.registry.DefaultedRegistry;
import net.minecraft.util.registry.Registry;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithEntity {
    public static final Registry BEHAVIOR_REGISTRY = new DefaultedRegistry(new ItemDispenserBehavior());
    protected Random random = new Random();
    @Environment(EnvType.CLIENT)
    protected Texture field_5540;
    @Environment(EnvType.CLIENT)
    protected Texture field_5541;
    @Environment(EnvType.CLIENT)
    protected Texture field_5542;

    protected DispenserBlock(int var1) {
        super(var1, Material.STONE);
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public int getTickRate(World var1) {
        return 4;
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        this.method_301(var1, var2, var3, var4);
    }

    private void method_301(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            int var5 = var1.getBlock(var2, var3, var4 - 1);
            int var6 = var1.getBlock(var2, var3, var4 + 1);
            int var7 = var1.getBlock(var2 - 1, var3, var4);
            int var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (Block.field_493[var5] && !Block.field_493[var6]) {
                var9 = 3;
            }

            if (Block.field_493[var6] && !Block.field_493[var5]) {
                var9 = 2;
            }

            if (Block.field_493[var7] && !Block.field_493[var8]) {
                var9 = 5;
            }

            if (Block.field_493[var8] && !Block.field_493[var7]) {
                var9 = 4;
            }

            var1.method_4718(var2, var3, var4, var9, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        int var3 = var2 & 7;
        if (var1 == var3) {
            return var3 != 1 && var3 != 0 ? this.field_5541 : this.field_5542;
        } else if (var3 == 1 || var3 == 0) {
            return this.field_5540;
        } else {
            return var1 != 1 && var1 != 0 ? this.side : this.field_5540;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("furnace_side");
        this.field_5540 = var1.registerTexture("furnace_top");
        this.field_5541 = var1.registerTexture(this.getTextureName() + "_front_horizontal");
        this.field_5542 = var1.registerTexture(this.getTextureName() + "_front_vertical");
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        DispenserBlockEntity var10 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_3155(var10);
        }

        return true;
    }

    protected void method_4170(World var1, int var2, int var3, int var4) {
        BlockPointerImpl var5 = new BlockPointerImpl(var1, var2, var3, var4);
        DispenserBlockEntity var6 = (DispenserBlockEntity)var5.getBlockEntity();
        if (var6 != null) {
            int var7 = var6.chooseNonEmptySlot();
            if (var7 < 0) {
                var1.dispatchEvent(1001, var2, var3, var4, 0);
            } else {
                ItemStack var8 = var6.getInvStack(var7);
                DispenserBehavior var9 = this.getBehaviorForItem(var8);
                if (var9 != DispenserBehavior.INSTANCE) {
                    ItemStack var10 = var9.dispense(var5, var8);
                    var6.setInvStack(var7, var10.count == 0 ? null : var10);
                }
            }
        }
    }

    protected DispenserBehavior getBehaviorForItem(ItemStack var1) {
        return (DispenserBehavior)BEHAVIOR_REGISTRY.get(var1.getItem());
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        boolean var6 = var1.isAnyFacePowered(var2, var3, var4) || var1.isAnyFacePowered(var2, var3 + 1, var4);
        int var7 = var1.getBlockData(var2, var3, var4);
        boolean var8 = (var7 & 8) != 0;
        if (var6 && !var8) {
            var1.method_3599(var2, var3, var4, this.id, this.getTickRate(var1));
            var1.method_4718(var2, var3, var4, var7 | 8, 4);
        } else if (!var6 && var8) {
            var1.method_4718(var2, var3, var4, var7 & -9, 4);
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient) {
            this.method_4170(var1, var2, var3, var4);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new DispenserBlockEntity();
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = PistonBlock.method_555(var1, var2, var3, var4, var5);
        var1.method_4718(var2, var3, var4, var7, 2);
        if (var6.hasCustomName()) {
            ((DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getCustomName());
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, int var5, int var6) {
        DispenserBlockEntity var7 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getInvSize(); var8++) {
                ItemStack var9 = var7.getInvStack(var8);
                if (var9 != null) {
                    float var10 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.random.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.random.nextFloat() * 0.8F + 0.1F;

                    while (var9.count > 0) {
                        int var13 = this.random.nextInt(21) + 10;
                        if (var13 > var9.count) {
                            var13 = var9.count;
                        }

                        var9.count -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.id, var13, var9.getData()));
                        if (var9.hasNbt()) {
                            var14.method_4548().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.spawnEntity(var14);
                    }
                }
            }

            var1.method_4725(var2, var3, var4, var5);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    public static Position getPosition(BlockPointer var0) {
        Direction var1 = getDirection(var0.getBlockStateData());
        double var2 = var0.getX() + 0.7 * var1.getOffsetX();
        double var4 = var0.getY() + 0.7 * var1.getOffsetY();
        double var6 = var0.getZ() + 0.7 * var1.getOffsetZ();
        return new PositionImpl(var2, var4, var6);
    }

    public static Direction getDirection(int var0) {
        return Direction.getById(var0 & 7);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return ScreenHandler.calculateComparatorOutput((Inventory)var1.getBlockEntity(var2, var3, var4));
    }
}

