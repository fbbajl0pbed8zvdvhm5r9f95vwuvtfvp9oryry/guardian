package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.inventory.menu.InventoryMenu;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithBlockEntity {
    private final Random random = new Random();
    private final boolean lit;
    private static boolean ignoreBlockRemoval;
    @Environment(EnvType.CLIENT)
    private Sprite furnaceTopSprite;
    @Environment(EnvType.CLIENT)
    private Sprite furnaceFrontSprite;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.lit = var1;
    }

    @Override
    public Item getDropItem(int var1, Random var2, int var3) {
        return Item.byBlock(Blocks.FURNACE);
    }

    @Override
    public void onAdded(World var1, int var2, int var3, int var4) {
        super.onAdded(var1, var2, var3, var4);
        this.updateFacing(var1, var2, var3, var4);
    }

    private void updateFacing(World var1, int var2, int var3, int var4) {
        if (!var1.isMultiplayer) {
            Block var5 = var1.getBlock(var2, var3, var4 - 1);
            Block var6 = var1.getBlock(var2, var3, var4 + 1);
            Block var7 = var1.getBlock(var2 - 1, var3, var4);
            Block var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (isOpaqueCube(var5) && !isOpaqueCube(var6)) {
                var9 = 3;
            }

            if (isOpaqueCube(var6) && !isOpaqueCube(var5)) {
                var9 = 2;
            }

            if (isOpaqueCube(var7) && !isOpaqueCube(var8)) {
                var9 = 5;
            }

            if (isOpaqueCube(var8) && !isOpaqueCube(var7)) {
                var9 = 4;
            }

            var1.setBlockMetadata(var2, var3, var4, var9, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Sprite getSprite(int var1, int var2) {
        if (var1 == 1) {
            return this.furnaceTopSprite;
        } else if (var1 == 0) {
            return this.furnaceTopSprite;
        } else {
            return var1 != var2 ? this.sprite : this.furnaceFrontSprite;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        this.sprite = var1.registerSprite("furnace_side");
        this.furnaceFrontSprite = var1.registerSprite(this.lit ? "furnace_front_on" : "furnace_front_off");
        this.furnaceTopSprite = var1.registerSprite("furnace_top");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void randomDisplayTick(World var1, int var2, int var3, int var4, Random var5) {
        if (this.lit) {
            int var6 = var1.getBlockMetadata(var2, var3, var4);
            float var7 = var2 + 0.5F;
            float var8 = var3 + 0.0F + var5.nextFloat() * 6.0F / 16.0F;
            float var9 = var4 + 0.5F;
            float var10 = 0.52F;
            float var11 = var5.nextFloat() * 0.6F - 0.3F;
            if (var6 == 4) {
                var1.addParticle("smoke", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 5) {
                var1.addParticle("smoke", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 2) {
                var1.addParticle("smoke", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
            } else if (var6 == 3) {
                var1.addParticle("smoke", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
                var1.addParticle("flame", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        FurnaceBlockEntity var10 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openFurnaceMenu(var10);
        }

        return true;
    }

    public static void updateLitState(boolean var0, World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockMetadata(var2, var3, var4);
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        ignoreBlockRemoval = true;
        if (var0) {
            var1.setBlock(var2, var3, var4, Blocks.LIT_FURNACE);
        } else {
            var1.setBlock(var2, var3, var4, Blocks.FURNACE);
        }

        ignoreBlockRemoval = false;
        var1.setBlockMetadata(var2, var3, var4, var5, 2);
        if (var6 != null) {
            var6.cancelRemoval();
            var1.setBlockEntity(var2, var3, var4, var6);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new FurnaceBlockEntity();
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var7 == 0) {
            var1.setBlockMetadata(var2, var3, var4, 2, 2);
        }

        if (var7 == 1) {
            var1.setBlockMetadata(var2, var3, var4, 5, 2);
        }

        if (var7 == 2) {
            var1.setBlockMetadata(var2, var3, var4, 3, 2);
        }

        if (var7 == 3) {
            var1.setBlockMetadata(var2, var3, var4, 4, 2);
        }

        if (var6.hasCustomHoverName()) {
            ((FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }

    @Override
    public void onRemoved(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (!ignoreBlockRemoval) {
            FurnaceBlockEntity var7 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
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
                            ItemEntity var14 = new ItemEntity(
                                var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.getItem(), var13, var9.getMetadata())
                            );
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
        }

        super.onRemoved(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean isAnalogSignalSource() {
        return true;
    }

    @Override
    public int getAnalogSignal(World var1, int var2, int var3, int var4, int var5) {
        return InventoryMenu.getAnalogSignal((Inventory)var1.getBlockEntity(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item getPickItem(World var1, int var2, int var3, int var4) {
        return Item.byBlock(Blocks.FURNACE);
    }
}

