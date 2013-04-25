package net.minecraft.block;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.BeaconBlockEntity;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.block.material.Material;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.CreativeModeTab;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

public class BeaconBlock extends BlockWithBlockEntity {
    @Environment(EnvType.CLIENT)
    private Sprite sprite;

    public BeaconBlock(int var1) {
        super(var1, Material.GLASS);
        this.setStrength(3.0F);
        this.setCreativeModeTab(CreativeModeTab.MISC);
    }

    @Override
    public BlockEntity createBlockEntity(World var1) {
        return new BeaconBlockEntity();
    }

    @Override
    public boolean use(World var1, int var2, int var3, int var4, PlayerEntity var5, int var6, float var7, float var8, float var9) {
        if (var1.isMultiplayer) {
            return true;
        }

        BeaconBlockEntity var10 = (BeaconBlockEntity)var1.getBlockEntity(var2, var3, var4);
        if (var10 != null) {
            var5.openBeaconMenu(var10);
        }

        return true;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean isCube() {
        return false;
    }

    @Override
    public int getRenderType() {
        return 34;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerSprites(SpriteRegistry var1) {
        super.registerSprites(var1);
        this.sprite = var1.registerSprite("beacon");
    }

    @Environment(EnvType.CLIENT)
    public Sprite getSprite() {
        return this.sprite;
    }

    @Override
    public void onPlaced(World var1, int var2, int var3, int var4, LivingEntity var5, ItemStack var6) {
        super.onPlaced(var1, var2, var3, var4, var5, var6);
        if (var6.hasCustomHoverName()) {
            ((BeaconBlockEntity)var1.getBlockEntity(var2, var3, var4)).setCustomName(var6.getHoverName());
        }
    }
}

