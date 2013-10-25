package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.FurnaceBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class FurnaceBlock extends BlockWithEntity {
    private final Random field_280 = new Random();
    private final boolean isLit;
    private static boolean keepInventory;
    @Environment(EnvType.CLIENT)
    private Texture field_5553;
    @Environment(EnvType.CLIENT)
    private Texture field_5554;

    protected FurnaceBlock(boolean var1) {
        super(Material.STONE);
        this.isLit = var1;
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        return Item.fromBlock(Blocks.FURNACE);
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        this.method_322(var1, var2, var3, var4);
    }

    private void method_322(World var1, int var2, int var3, int var4) {
        if (!var1.isClient) {
            Block var5 = var1.getBlock(var2, var3, var4 - 1);
            Block var6 = var1.getBlock(var2, var3, var4 + 1);
            Block var7 = var1.getBlock(var2 - 1, var3, var4);
            Block var8 = var1.getBlock(var2 + 1, var3, var4);
            byte var9 = 3;
            if (var5.isFullBlock() && !var6.isFullBlock()) {
                var9 = 3;
            }

            if (var6.isFullBlock() && !var5.isFullBlock()) {
                var9 = 2;
            }

            if (var7.isFullBlock() && !var8.isFullBlock()) {
                var9 = 5;
            }

            if (var8.isFullBlock() && !var7.isFullBlock()) {
                var9 = 4;
            }

            var1.method_4718(var2, var3, var4, var9, 2);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        if (var1 == 1) {
            return this.field_5553;
        } else if (var1 == 0) {
            return this.field_5553;
        } else {
            return var1 != var2 ? this.side : this.field_5554;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.side = var1.registerTexture("furnace_side");
        this.field_5554 = var1.registerTexture(this.isLit ? "furnace_front_on" : "furnace_front_off");
        this.field_5553 = var1.registerTexture("furnace_top");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void spawnParticles(World var1, int var2, int var3, int var4, Random var5) {
        if (this.isLit) {
            int var6 = var1.getBlockData(var2, var3, var4);
            float var7 = var2 + 0.5F;
            float var8 = var3 + 0.0F + var5.nextFloat() * 6.0F / 16.0F;
            float var9 = var4 + 0.5F;
            float var10 = 0.52F;
            float var11 = var5.nextFloat() * 0.6F - 0.3F;
            if (var6 == 4) {
                var1.spawnParticle("smoke", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.spawnParticle("flame", var7 - var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 5) {
                var1.spawnParticle("smoke", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
                var1.spawnParticle("flame", var7 + var10, var8, var9 + var11, 0.0, 0.0, 0.0);
            } else if (var6 == 2) {
                var1.spawnParticle("smoke", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
                var1.spawnParticle("flame", var7 + var11, var8, var9 - var10, 0.0, 0.0, 0.0);
            } else if (var6 == 3) {
                var1.spawnParticle("smoke", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
                var1.spawnParticle("flame", var7 + var11, var8, var9 + var10, 0.0, 0.0, 0.0);
            }
        }
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        FurnaceBlockEntity var10 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_3156(var10);
        }

        return true;
    }

    public static void method_321(boolean var0, World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        BlockEntity var6 = var1.getBlockEntity(var2, var3, var4);
        keepInventory = true;
        if (var0) {
            var1.method_4719(var2, var3, var4, Blocks.LIT_FURNACE);
        } else {
            var1.method_4719(var2, var3, var4, Blocks.FURNACE);
        }

        keepInventory = false;
        var1.method_4718(var2, var3, var4, var5, 2);
        if (var6 != null) {
            var6.cancelRemoval();
            var1.method_3603(var2, var3, var4, var6);
        }
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new FurnaceBlockEntity();
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var7 == 0) {
            var1.method_4718(var2, var3, var4, 2, 2);
        }

        if (var7 == 1) {
            var1.method_4718(var2, var3, var4, 5, 2);
        }

        if (var7 == 2) {
            var1.method_4718(var2, var3, var4, 3, 2);
        }

        if (var7 == 3) {
            var1.method_4718(var2, var3, var4, 4, 2);
        }

        if (var6.hasCustomName()) {
            ((FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getCustomName());
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        if (!keepInventory) {
            FurnaceBlockEntity var7 = (FurnaceBlockEntity)var1.getBlockEntity(var2, var3, var4);
            if (var7 != null) {
                for (int var8 = 0; var8 < var7.getInvSize(); var8++) {
                    ItemStack var9 = var7.getInvStack(var8);
                    if (var9 != null) {
                        float var10 = this.field_280.nextFloat() * 0.8F + 0.1F;
                        float var11 = this.field_280.nextFloat() * 0.8F + 0.1F;
                        float var12 = this.field_280.nextFloat() * 0.8F + 0.1F;

                        while (var9.count > 0) {
                            int var13 = this.field_280.nextInt(21) + 10;
                            if (var13 > var9.count) {
                                var13 = var9.count;
                            }

                            var9.count -= var13;
                            ItemEntity var14 = new ItemEntity(
                                var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.getItem(), var13, var9.getData())
                            );
                            if (var9.hasNbt()) {
                                var14.getItemStack().setNbt((NbtCompound)var9.getNbt().copy());
                            }

                            float var15 = 0.05F;
                            var14.velocityX = (float)this.field_280.nextGaussian() * var15;
                            var14.velocityY = (float)this.field_280.nextGaussian() * var15 + 0.2F;
                            var14.velocityZ = (float)this.field_280.nextGaussian() * var15;
                            var1.spawnEntity(var14);
                        }
                    }
                }

                var1.method_4725(var2, var3, var4, var5);
            }
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return ScreenHandler.calculateComparatorOutput((Inventory)var1.getBlockEntity(var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Item method_407(World var1, int var2, int var3, int var4) {
        return Item.fromBlock(Blocks.FURNACE);
    }
}

