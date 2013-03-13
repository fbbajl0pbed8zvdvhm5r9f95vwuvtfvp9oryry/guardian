package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithEntity {
    @Environment(EnvType.CLIENT)
    private Texture field_5518;

    public BeaconBlock(int var1) {
        super(var1, Material.GLASS);
        this.setStrength(3.0F);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean onActivated(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isClient) {
            return true;
        }

        BeaconBlockEntity var10 = (BeaconBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.method_4571(var10);
        }

        return true;
    }

    @Override
    public boolean hasTransparency() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    public int getBlockType() {
        return 34;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_5518 = var1.registerTexture("beacon");
    }

    @Environment(EnvType.CLIENT)
    public Texture method_4743() {
        return this.field_5518;
    }

    @Override
    public void method_419(World var1, int var2, int var3, int var4, MobEntity var5, ItemStack var6) {
        super.method_419(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomName()) {
            ((BeaconBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getCustomName());
        }
    }
}

