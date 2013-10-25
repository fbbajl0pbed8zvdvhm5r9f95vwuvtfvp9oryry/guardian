package net.minecraft.block;

import java.util.List;
import java.util.Random;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.entity.HopperBlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.util.class_830;
import net.minecraft.util.math.Box;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;

public class HopperBlock extends BlockWithEntity {
    private final Random field_5559 = new Random();
    @Environment(EnvType.CLIENT)
    private Texture field_5560;
    @Environment(EnvType.CLIENT)
    private Texture field_5561;
    @Environment(EnvType.CLIENT)
    private Texture field_5562;

    public HopperBlock() {
        super(Material.IRON);
        this.setItemGroup(ItemGroup.REDSTONE);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void onRender(BlockView var1, int var2, int var3, int var4) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void appendCollisionBoxes(World var1, int var2, int var3, int var4, Box var5, List var6, Entity var7) {
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 0.625F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        float var8 = 0.125F;
        this.setBoundingBox(0.0F, 0.0F, 0.0F, var8, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, var8);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(1.0F - var8, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(0.0F, 0.0F, 1.0F - var8, 1.0F, 1.0F, 1.0F);
        super.appendCollisionBoxes(var1, var2, var3, var4, var5, var6, var7);
        this.setBoundingBox(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public int method_4185(World var1, int var2, int var3, int var4, int var5, float var6, float var7, float var8, int var9) {
        int var10 = class_830.field_3061[var5];
        if (var10 == 1) {
            var10 = 0;
        }

        return var10;
    }

    @Override
    public BlockEntity createBlockEntity(World var1, int var2) {
        return new HopperBlockEntity();
    }

    @Override
    public void onBreak(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        super.onBreak(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomName()) {
            HopperBlockEntity var7 = method_4777(var1, var2, var3, var4);
            var7.setCustomName(var6.getCustomName());
        }
    }

    @Override
    public void breakNaturally(World var1, int var2, int var3, int var4) {
        super.breakNaturally(var1, var2, var3, var4);
        this.method_4778(var1, var2, var3, var4);
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        HopperBlockEntity var10 = method_4777(var1, var2, var3, var4);
        if (var10 != null) {
            var5.method_5442(var10);
        }

        return true;
    }

    @Override
    public void onNeighborUpdate(World var1, int var2, int var3, int var4, Block var5) {
        this.method_4778(var1, var2, var3, var4);
    }

    private void method_4778(World var1, int var2, int var3, int var4) {
        int var5 = var1.getBlockData(var2, var3, var4);
        int var6 = method_4775(var5);
        boolean var7 = !var1.isAnyFacePowered(var2, var3, var4);
        boolean var8 = isEnabled(var5);
        if (var7 != var8) {
            var1.method_4718(var2, var3, var4, var6 | (var7 ? 0 : 8), 4);
        }
    }

    @Override
    public void method_411(World var1, int var2, int var3, int var4, Block var5, int var6) {
        HopperBlockEntity var7 = (HopperBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var7 != null) {
            for (int var8 = 0; var8 < var7.getInvSize(); var8++) {
                ItemStack var9 = var7.getInvStack(var8);
                if (var9 != null) {
                    float var10 = this.field_5559.nextFloat() * 0.8F + 0.1F;
                    float var11 = this.field_5559.nextFloat() * 0.8F + 0.1F;
                    float var12 = this.field_5559.nextFloat() * 0.8F + 0.1F;

                    while (var9.count > 0) {
                        int var13 = this.field_5559.nextInt(21) + 10;
                        if (var13 > var9.count) {
                            var13 = var9.count;
                        }

                        var9.count -= var13;
                        ItemEntity var14 = new ItemEntity(var1, var2 + var10, var3 + var11, var4 + var12, new ItemStack(var9.getItem(), var13, var9.getData()));
                        if (var9.hasNbt()) {
                            var14.getItemStack().setNbt((NbtCompound)var9.getNbt().copy());
                        }

                        float var15 = 0.05F;
                        var14.velocityX = (float)this.field_5559.nextGaussian() * var15;
                        var14.velocityY = (float)this.field_5559.nextGaussian() * var15 + 0.2F;
                        var14.velocityZ = (float)this.field_5559.nextGaussian() * var15;
                        var1.spawnEntity(var14);
                    }
                }
            }

            var1.method_4725(var2, var3, var4, var5);
        }

        super.method_411(var1, var2, var3, var4, var5, var6);
    }

    @Override
    public int getBlockType() {
        return 38;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRenderSide(BlockView var1, int var2, int var3, int var4, int var5) {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture getTexture(int var1, int var2) {
        return var1 == 1 ? this.field_5561 : this.field_5560;
    }

    public static int method_4775(int var0) {
        return var0 & 7;
    }

    public static boolean isEnabled(int var0) {
        return (var0 & 8) != 8;
    }

    @Override
    public boolean hasComparatorOutput() {
        return true;
    }

    @Override
    public int method_4793(World var1, int var2, int var3, int var4, int var5) {
        return ScreenHandler.calculateComparatorOutput(method_4777(var1, var2, var3, var4));
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        this.field_5560 = var1.registerTexture("hopper_outside");
        this.field_5561 = var1.registerTexture("hopper_top");
        this.field_5562 = var1.registerTexture("hopper_inside");
    }

    @Environment(EnvType.CLIENT)
    public static Texture method_4774(String var0) {
        if (var0.equals("hopper_outside")) {
            return Blocks.HOPPER.field_5560;
        } else {
            return var0.equals("hopper_inside") ? Blocks.HOPPER.field_5562 : null;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public String method_4798() {
        return "hopper";
    }

    public static HopperBlockEntity method_4777(BlockView var0, int var1, int var2, int var3) {
        return (HopperBlockEntity)var0.getBlockEntity(var1, var2, var3);
    }
}

