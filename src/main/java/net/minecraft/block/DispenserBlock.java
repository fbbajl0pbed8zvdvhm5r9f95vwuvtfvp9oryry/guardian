package net.minecraft.block;

import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.DispenserBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.AbstractArrowEntity;
import net.minecraft.entity.projectile.SmallFireballEntity;
import net.minecraft.entity.thrown.EggEntity;
import net.minecraft.entity.thrown.ExperienceBottleEntity;
import net.minecraft.entity.thrown.PotionEntity;
import net.minecraft.entity.thrown.SnowballEntity;
import net.minecraft.entity.vehicle.AbstractMinecartEntity;
import net.minecraft.entity.vehicle.BoatEntity;
import net.minecraft.item.BucketItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.MinecartItem;
import net.minecraft.item.PotionItem;
import net.minecraft.item.SpawnEggItem;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DispenserBlock extends BlockWithEntity {
    private Random random = new Random();

    protected DispenserBlock(int var1) {
        super(var1, Material.STONE);
        this.field_439 = 45;
        this.setItemGroup(ItemGroup.REDSTONE);
    }

    @Override
    public int method_473() {
        return 4;
    }

    @Override
    public int method_398(int var1, Random var2, int var3) {
        return Block.DISPENSER.id;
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

            var1.method_3672(var2, var3, var4, var9);
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int method_439(BlockView var1, int var2, int var3, int var4, int var5) {
        if (var5 == 1) {
            return this.field_439 + 17;
        }

        if (var5 == 0) {
            return this.field_439 + 17;
        }

        int var6 = var1.getBlockData(var2, var3, var4);
        return var5 == var6 ? this.field_439 + 1 : this.field_439;
    }

    @Override
    public int method_395(int var1) {
        if (var1 == 1) {
            return this.field_439 + 17;
        } else if (var1 == 0) {
            return this.field_439 + 17;
        } else {
            return var1 == 3 ? this.field_439 + 1 : this.field_439;
        }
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

    private void method_300(World var1, int var2, int var3, int var4, Random var5) {
        int var6 = var1.getBlockData(var2, var3, var4);
        byte var9 = 0;
        byte var10 = 0;
        if (var6 == 3) {
            var10 = 1;
        } else if (var6 == 2) {
            var10 = -1;
        } else if (var6 == 5) {
            var9 = 1;
        } else {
            var9 = -1;
        }

        DispenserBlockEntity var11 = (DispenserBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var11 != null) {
            int var12 = var11.chooseNonEmptySlot();
            if (var12 < 0) {
                var1.dispatchEvent(1001, var2, var3, var4, 0);
            } else {
                double var13 = var2 + var9 * 0.6 + 0.5;
                double var15 = var3 + 0.5;
                double var17 = var4 + var10 * 0.6 + 0.5;
                ItemStack var19 = var11.getInvStack(var12);
                int var20 = method_298(var11, var1, var19, var5, var2, var3, var4, var9, var10, var13, var15, var17);
                if (var20 == 1) {
                    var11.takeInvStack(var12, 1);
                } else if (var20 == 0) {
                    var19 = var11.takeInvStack(var12, 1);
                    method_299(var1, var19, var5, 6, var9, var10, var13, var15, var17);
                    var1.dispatchEvent(1000, var2, var3, var4, 0);
                }

                var1.dispatchEvent(2000, var2, var3, var4, var9 + 1 + (var10 + 1) * 3);
            }
        }
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, int var5) {
        if (var5 > 0 && Block.BLOCKS[var5].emitsRedstonePower()) {
            boolean var6 = var1.isAnyFacePowered(var2, var3, var4) || var1.isAnyFacePowered(var2, var3 + 1, var4);
            if (var6) {
                var1.method_3599(var2, var3, var4, this.id, this.method_473());
            }
        }
    }

    @Override
    public void onTick(World var1, int var2, int var3, int var4, Random var5) {
        if (!var1.isClient && (var1.isAnyFacePowered(var2, var3, var4) || var1.isAnyFacePowered(var2, var3 + 1, var4))) {
            this.method_300(var1, var2, var3, var4, var5);
        }
    }

    @Override
    public BlockEntity method_309(World var1) {
        return new DispenserBlockEntity();
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5) {
        int var6 = MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3;
        if (var6 == 0) {
            var1.method_3672(var2, var3, var4, 2);
        }

        if (var6 == 1) {
            var1.method_3672(var2, var3, var4, 5);
        }

        if (var6 == 2) {
            var1.method_3672(var2, var3, var4, 3);
        }

        if (var6 == 3) {
            var1.method_3672(var2, var3, var4, 4);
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
                            var14.stack.setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.random.nextGaussian() * var15;
                        var14.velocityY = (float)this.random.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.random.nextGaussian() * var15;
                        var1.spawnEntity(var14);
                    }
                }
            }
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    private static void method_299(World var0, ItemStack var1, Random var2, int var3, int var4, int var5, double var6, double var8, double var10) {
        ItemEntity var12 = new ItemEntity(var0, var6, var8 - 0.3, var10, var1);
        double var13 = var2.nextDouble() * 0.1 + 0.2;
        var12.velocityX = var4 * var13;
        var12.velocityY = 0.2F;
        var12.velocityZ = var5 * var13;
        var12.velocityX = var12.velocityX + var2.nextGaussian() * 0.0075F * var3;
        var12.velocityY = var12.velocityY + var2.nextGaussian() * 0.0075F * var3;
        var12.velocityZ = var12.velocityZ + var2.nextGaussian() * 0.0075F * var3;
        var0.spawnEntity(var12);
    }

    private static int method_298(
        DispenserBlockEntity var0,
        World var1,
        ItemStack var2,
        Random var3,
        int var4,
        int var5,
        int var6,
        int var7,
        int var8,
        double var9,
        double var11,
        double var13
    ) {
        float var15 = 1.1F;
        byte var16 = 6;
        if (var2.id == Item.ARROW.id) {
            AbstractArrowEntity var35 = new AbstractArrowEntity(var1, var9, var11, var13);
            var35.method_3224(var7, 0.1F, var8, var15, var16);
            var35.pickup = 1;
            var1.spawnEntity(var35);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.EGG.id) {
            EggEntity var34 = new EggEntity(var1, var9, var11, var13);
            var34.method_3233(var7, 0.1F, var8, var15, var16);
            var1.spawnEntity(var34);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.SNOWBALL.id) {
            SnowballEntity var33 = new SnowballEntity(var1, var9, var11, var13);
            var33.method_3233(var7, 0.1F, var8, var15, var16);
            var1.spawnEntity(var33);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.POTION.id && PotionItem.isThrowable(var2.getData())) {
            PotionEntity var32 = new PotionEntity(var1, var9, var11, var13, var2.getData());
            var32.method_3233(var7, 0.1F, var8, var15 * 1.25F, var16 * 0.5F);
            var1.spawnEntity(var32);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.XP_BOTTLE.id) {
            ExperienceBottleEntity var31 = new ExperienceBottleEntity(var1, var9, var11, var13);
            var31.method_3233(var7, 0.1F, var8, var15 * 1.25F, var16 * 0.5F);
            var1.spawnEntity(var31);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.SPAWN_EGG.id) {
            SpawnEggItem.method_3456(var1, var2.getData(), var9 + var7 * 0.3, var11 - 0.3, var13 + var8 * 0.3);
            var1.dispatchEvent(1002, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.FIREBALL.id) {
            SmallFireballEntity var30 = new SmallFireballEntity(
                var1,
                var9 + var7 * 0.3,
                var11,
                var13 + var8 * 0.3,
                var7 + var3.nextGaussian() * 0.05,
                var3.nextGaussian() * 0.05,
                var8 + var3.nextGaussian() * 0.05
            );
            var1.spawnEntity(var30);
            var1.dispatchEvent(1009, var4, var5, var6, 0);
            return 1;
        }

        if (var2.id == Item.LAVA_BUCKET.id || var2.id == Item.WATER_BUCKET.id) {
            BucketItem var29 = (BucketItem)var2.getItem();
            if (var29.method_3312(var1, var4, var5, var6, var4 + var7, var5, var6 + var8)) {
                var2.id = Item.BUCKET.id;
                var2.count = 1;
                return 2;
            } else {
                return 0;
            }
        } else if (var2.id == Item.BUCKET.id) {
            int var28 = var4 + var7;
            int var18 = var6 + var8;
            Material var19 = var1.getMaterial(var28, var5, var18);
            int var20 = var1.getBlockData(var28, var5, var18);
            if (var19 == Material.WATER && var20 == 0) {
                var1.method_3690(var28, var5, var18, 0);
                if (--var2.count == 0) {
                    var2.id = Item.WATER_BUCKET.id;
                    var2.count = 1;
                } else if (var0.addToFirstFreeSlot(new ItemStack(Item.WATER_BUCKET)) < 0) {
                    method_299(var1, new ItemStack(Item.WATER_BUCKET), var3, 6, var7, var8, var9, var11, var13);
                }

                return 2;
            } else if (var19 == Material.LAVA && var20 == 0) {
                var1.method_3690(var28, var5, var18, 0);
                if (--var2.count == 0) {
                    var2.id = Item.LAVA_BUCKET.id;
                    var2.count = 1;
                } else if (var0.addToFirstFreeSlot(new ItemStack(Item.LAVA_BUCKET)) < 0) {
                    method_299(var1, new ItemStack(Item.LAVA_BUCKET), var3, 6, var7, var8, var9, var11, var13);
                }

                return 2;
            } else {
                return 0;
            }
        } else if (var2.getItem() instanceof MinecartItem) {
            var9 = var4 + (var7 < 0 ? var7 * 0.8 : var7 * 1.8F) + Math.abs(var8) * 0.5F;
            var13 = var6 + (var8 < 0 ? var8 * 0.8 : var8 * 1.8F) + Math.abs(var7) * 0.5F;
            if (RailBlock.method_355(var1, var4 + var7, var5, var6 + var8)) {
                var11 = var5 + 0.5F;
            } else {
                if (!var1.isAir(var4 + var7, var5, var6 + var8) || !RailBlock.method_355(var1, var4 + var7, var5 - 1, var6 + var8)) {
                    return 0;
                }

                var11 = var5 - 0.5F;
            }

            AbstractMinecartEntity var27 = new AbstractMinecartEntity(var1, var9, var11, var13, ((MinecartItem)var2.getItem()).field_4381);
            var1.spawnEntity(var27);
            var1.dispatchEvent(1000, var4, var5, var6, 0);
            return 1;
        } else if (var2.id == Item.BOAT.id) {
            var9 = var4 + (var7 < 0 ? var7 * 0.8 : var7 * 1.8F) + Math.abs(var8) * 0.5F;
            var13 = var6 + (var8 < 0 ? var8 * 0.8 : var8 * 1.8F) + Math.abs(var7) * 0.5F;
            if (var1.getMaterial(var4 + var7, var5, var6 + var8) == Material.WATER) {
                var11 = var5 + 1.0F;
            } else {
                if (!var1.isAir(var4 + var7, var5, var6 + var8) || var1.getMaterial(var4 + var7, var5 - 1, var6 + var8) != Material.WATER) {
                    return 0;
                }

                var11 = var5;
            }

            BoatEntity var17 = new BoatEntity(var1, var9, var11, var13);
            var1.spawnEntity(var17);
            var1.dispatchEvent(1000, var4, var5, var6, 0);
            return 1;
        } else {
            return 0;
        }
    }
}

