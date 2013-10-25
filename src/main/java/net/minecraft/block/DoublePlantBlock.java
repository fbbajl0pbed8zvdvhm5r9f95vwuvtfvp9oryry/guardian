package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.stat.Stats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class DoublePlantBlock extends PlantBlock implements Growable {
    public static final String[] field_7451 = new String[]{"sunflower", "syringa", "grass", "fern", "rose", "paeonia"};
    @Environment(EnvType.CLIENT)
    private Texture[] field_7449;
    @Environment(EnvType.CLIENT)
    private Texture[] field_7450;
    @Environment(EnvType.CLIENT)
    public Texture[] field_7452;

    public DoublePlantBlock() {
        super(Material.PLANT);
        this.setStrength(0.0F);
        this.setBlockSoundGroup(GRASS_SOUND_GROUP);
        this.setTranslationKey("doublePlant");
    }

    @Override
    public int getBlockType() {
        return 40;
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    public int method_6478(BlockView var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        return !method_6475(var5) ? var5 & 7 : var1.getBlockData(var2, var3 - 1, var4) & 7;
    }

    @Override
    public boolean canPlaceBlockAt(World var1, int var2, int var3, int var4) {
        return super.canPlaceBlockAt(var1, var2, var3, var4) && var1.isAir(var2, var3 + 1, var4);
    }

    @Override
    protected void method_6464(World var1, int var2, int var3, int var4) {
        if (!this.canStayPlaced(var1, var2, var3, var4)) {
            int var5 = var1.getBlockData(var2, var3, var4);
            if (!method_6475(var5)) {
                this.canStayPlaced(var1, var2, var3, var4, var5, 0);
                if (var1.getBlock(var2, var3 + 1, var4) == this) {
                    var1.setBlock(var2, var3 + 1, var4, Blocks.AIR, 0, 2);
                }
            }

            var1.setBlock(var2, var3, var4, Blocks.AIR, 0, 2);
        }
    }

    @Override
    public boolean canStayPlaced(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        return method_6475(var5)
            ? var1.getBlock(var2, var3 - 1, var4) == this
            : var1.getBlock(var2, var3 + 1, var4) == this && super.canStayPlaced(var1, var2, var3, var4);
    }

    @Override
    public Item method_398(int var1, Random var2, int var3) {
        if (method_6475(var1)) {
            return null;
        }

        int var4 = method_6477(var1);
        return var4 != 3 && var4 != 2 ? Item.fromBlock(this) : null;
    }

    @Override
    public int method_431(int var1) {
        return method_6475(var1) ? 0 : var1 & 7;
    }

    public static boolean method_6475(int var0) {
        return (var0 & 8) != 0;
    }

    public static int method_6477(int var0) {
        return var0 & 7;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return method_6475(var2) ? this.field_7449[0] : this.field_7449[var2 & 7];
    }

    @Environment(EnvType.CLIENT)
    public Texture method_6473(boolean var1, int var2) {
        return var1 ? this.field_7450[var2] : this.field_7449[var2];
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getTint(BlockView var1, int var2, int var3, int var4) {
        int var5 = this.method_6478(var1, var2, var3, var4);
        return var5 != 2 && var5 != 3 ? 16777215 : var1.getBiome(var2, var4).method_6425(var2, var3, var4);
    }

    public void method_6476(World var1, int var2, int var3, int var4, int var5, int var6) {
        var1.setBlock(var2, var3, var4, this, var5, var6);
        var1.setBlock(var2, var3 + 1, var4, this, 8, var6);
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        int var7 = ((MathHelper.floor(var5.yaw * 4.0F / 360.0F + 0.5) & 3) + 2) % 4;
        var1.setBlock(var2, var3 + 1, var4, this, 8 | var7, 2);
    }

    @Override
    public void method_424(World var1, PlayerEntity var2, int var3, int var4, int var5, int var6) {
        if (var1.isClient
            || var2.getMainHandStack() == null
            || var2.getMainHandStack().getItem() != Items.SHEARS
            || method_6475(var6)
            || !this.method_6474(var1, var3, var4, var5, var6, var2)) {
            super.method_424(var1, var2, var3, var4, var5, var6);
        }
    }

    @Override
    public void method_412(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        if (method_6475(var5)) {
            if (var1.getBlock(var2, var3 - 1, var4) == this) {
                if (!var6.abilities.creativeMode) {
                    int var7 = var1.getBlockData(var2, var3 - 1, var4);
                    int var8 = method_6477(var7);
                    if (var8 != 3 && var8 != 2) {
                        var1.method_4715(var2, var3 - 1, var4, true);
                    } else {
                        if (!var1.isClient && var6.getMainHandStack() != null && var6.getMainHandStack().getItem() == Items.SHEARS) {
                            this.method_6474(var1, var2, var3, var4, var7, var6);
                        }

                        var1.method_4722(var2, var3 - 1, var4);
                    }
                } else {
                    var1.method_4722(var2, var3 - 1, var4);
                }
            }
        } else if (var6.abilities.creativeMode && var1.getBlock(var2, var3 + 1, var4) == this) {
            var1.setBlock(var2, var3 + 1, var4, Blocks.AIR, 0, 2);
        }

        super.method_412(var1, var2, var3, var4, var5, var6);
    }

    private boolean method_6474(World var1, int var2, int var3, int var4, int var5, PlayerEntity var6) {
        int var7 = method_6477(var5);
        if (var7 != 3 && var7 != 2) {
            return false;
        }

        var6.incrementStat(Stats.BLOCK_STATS[Block.getIdByBlock(this)], 1);
        byte var8 = 1;
        if (var7 == 3) {
            var8 = 2;
        }

        this.method_422(var1, var2, var3, var4, new ItemStack(Blocks.TALLGRASS, 2, var8));
        return true;
    }

    @Override
    public int method_463(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        return method_6475(var5) ? method_6477(var1.getBlockData(var2, var3 - 1, var4)) : method_6477(var5);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_7449 = new Texture[field_7451.length];
        this.field_7450 = new Texture[field_7451.length];

        for (int var2 = 0; var2 < this.field_7449.length; var2++) {
            this.field_7449[var2] = var1.registerTexture("double_plant_" + field_7451[var2] + "_bottom");
            this.field_7450[var2] = var1.registerTexture("double_plant_" + field_7451[var2] + "_top");
        }

        this.field_7452 = new Texture[2];
        this.field_7452[0] = var1.registerTexture("double_plant_sunflower_front");
        this.field_7452[1] = var1.registerTexture("double_plant_sunflower_back");
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void appendItemStacks(Item var1, ItemGroup var2, List var3) {
        for (int var4 = 0; var4 < this.field_7449.length; var4++) {
            var3.add(new ItemStack(var1, 1, var4));
        }
    }

    @Override
    public boolean method_6460(World var1, int var2, int var3, int var4, boolean var5) {
        int var6 = this.method_6478(var1, var2, var3, var4);
        return var6 != 2 && var6 != 3;
    }

    @Override
    public boolean method_6461(World var1, Random var2, int var3, int var4, int var5) {
        return true;
    }

    @Override
    public void method_6462(World var1, Random var2, int var3, int var4, int var5) {
        int var6 = this.method_6478(var1, var3, var4, var5);
        this.method_422(var1, var3, var4, var5, new ItemStack(this, 1, var6));
    }
}

