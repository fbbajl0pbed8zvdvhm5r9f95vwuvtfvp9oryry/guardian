package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.block.Growable;
import net.minecraft.block.LogBlock;
import net.minecraft.block.WoolBlock;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.passive.SheepEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class DyeItem extends Item {
    public static final String[] field_4196 = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "lightBlue", "magenta", "orange", "white"
    };
    public static final String[] field_6171 = new String[]{
        "black", "red", "green", "brown", "blue", "purple", "cyan", "silver", "gray", "pink", "lime", "yellow", "light_blue", "magenta", "orange", "white"
    };
    public static final int[] COLORS = new int[]{
        1973019, 11743532, 3887386, 5320730, 2437522, 8073150, 2651799, 11250603, 4408131, 14188952, 4312372, 14602026, 6719955, 12801229, 15435844, 15790320
    };
    @Environment(EnvType.CLIENT)
    private Texture[] field_6172;

    public DyeItem() {
        this.setUnbreakable(true);
        this.setMaxDamage(0);
        this.setItemGroup(ItemGroup.MATERIALS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1) {
        int var2 = MathHelper.clamp(var1, 0, 15);
        return this.field_6172[var2];
    }

    @Override
    public String getTranslationKey(ItemStack var1) {
        int var2 = MathHelper.clamp(var1.getData(), 0, 15);
        return super.getTranslationKey() + "." + field_4196[var2];
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (!var2.method_4570(var4, var5, var6, var7, var1)) {
            return false;
        }

        if (var1.getData() == 15) {
            if (method_6346(var1, var3, var4, var5, var6)) {
                if (!var3.isClient) {
                    var3.dispatchEvent(2005, var4, var5, var6, 0);
                }

                return true;
            }
        } else if (var1.getData() == 3) {
            Block var11 = var3.getBlock(var4, var5, var6);
            int var12 = var3.getBlockData(var4, var5, var6);
            if (var11 == Blocks.LOG && LogBlock.method_495(var12) == 3) {
                if (var7 == 0) {
                    return false;
                }

                if (var7 == 1) {
                    return false;
                }

                if (var7 == 2) {
                    var6--;
                }

                if (var7 == 3) {
                    var6++;
                }

                if (var7 == 4) {
                    var4--;
                }

                if (var7 == 5) {
                    var4++;
                }

                if (var3.isAir(var4, var5, var6)) {
                    int var13 = Blocks.COCOA.method_4185(var3, var4, var5, var6, var7, var8, var9, var10, 0);
                    var3.setBlock(var4, var5, var6, Blocks.COCOA, var13, 2);
                    if (!var2.abilities.creativeMode) {
                        var1.count--;
                    }
                }

                return true;
            }
        }

        return false;
    }

    public static boolean method_6346(ItemStack var0, World var1, int var2, int var3, int var4) {
        Block var5 = var1.getBlock(var2, var3, var4);
        if (var5 instanceof Growable) {
            Growable var6 = (Growable)var5;
            if (var6.method_6460(var1, var2, var3, var4, var1.isClient)) {
                if (!var1.isClient) {
                    if (var6.method_6461(var1, var1.random, var2, var3, var4)) {
                        var6.method_6462(var1, var1.random, var2, var3, var4);
                    }

                    var0.count--;
                }

                return true;
            }
        }

        return false;
    }

    @Override
    public boolean canUseOnEntity(ItemStack var1, PlayerEntity var2, LivingEntity var3) {
        if (var3 instanceof SheepEntity) {
            SheepEntity var4 = (SheepEntity)var3;
            int var5 = WoolBlock.method_6467(var1.getData());
            if (!var4.isSheared() && var4.method_2866() != var5) {
                var4.method_2862(var5);
                var1.count--;
            }

            return true;
        } else {
            return false;
        }
    }

    @Environment(EnvType.CLIENT)
    public static void method_5459(World var0, int var1, int var2, int var3, int var4) {
        if (var4 == 0) {
            var4 = 15;
        }

        Block var5 = var0.getBlock(var1, var2, var3);
        if (var5.getMaterial() != Material.AIR) {
            var5.onRender(var0, var1, var2, var3);

            for (int var6 = 0; var6 < var4; var6++) {
                double var7 = RANDOM.nextGaussian() * 0.02;
                double var9 = RANDOM.nextGaussian() * 0.02;
                double var11 = RANDOM.nextGaussian() * 0.02;
                var0.spawnParticle(
                    "happyVillager", var1 + RANDOM.nextFloat(), var2 + RANDOM.nextFloat() * var5.getMaxY(), var3 + RANDOM.nextFloat(), var7, var9, var11
                );
            }
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < 16; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_6172 = new Texture[field_6171.length];

        for (int var2 = 0; var2 < field_6171.length; var2++) {
            this.field_6172[var2] = var1.registerTexture(this.getTextureName() + "_" + field_6171[var2]);
        }
    }
}

