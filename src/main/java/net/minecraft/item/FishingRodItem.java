package net.minecraft.item;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.FishingBobberEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.world.World;

public class FishingRodItem extends Item {
    @Environment(EnvType.CLIENT)
    private Texture castTexture;

    public FishingRodItem(int var1) {
        super(var1);
        this.setMaxDamage(64);
        this.setMaxCount(1);
        this.setItemGroup(ItemGroup.TOOLS);
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean isHandheld() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean shouldRotate() {
        return true;
    }

    @Override
    public ItemStack onStartUse(ItemStack var1, World var2, PlayerEntity var3) {
        if (var3.fishHook != null) {
            int var4 = var3.fishHook.retract();
            var1.method_3406(var4, var3);
            var3.method_3207();
        } else {
            var2.playSound((Entity)var3, "random.bow", 0.5F, 0.4F / (RANDOM.nextFloat() * 0.4F + 0.8F));
            if (!var2.isClient) {
                var2.spawnEntity(new FishingBobberEntity(var2, var3));
            }

            var3.method_3207();
        }

        return var1;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.castTexture = var1.registerTexture("fishingRod_empty");
    }

    @Environment(EnvType.CLIENT)
    public Texture getCastTexture() {
        return this.castTexture;
    }
}

