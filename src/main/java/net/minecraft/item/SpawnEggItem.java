package net.minecraft.item;

import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.Texture;
import net.minecraft.client.TextureRegistry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.class_868;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.itemgroup.ItemGroup;
import net.minecraft.util.CommonI18n;
import net.minecraft.util.class_830;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

public class SpawnEggItem extends Item {
    @Environment(EnvType.CLIENT)
    private Texture field_6204;

    public SpawnEggItem(int var1) {
        super(var1);
        this.setUnbreakable(true);
        this.setItemGroup(ItemGroup.MISC);
    }

    @Override
    public String getDisplayName(ItemStack var1) {
        String var2 = ("" + CommonI18n.translate(this.getTranslationKey() + ".name")).trim();
        String var3 = EntityType.getEntityName(var1.getData());
        if (var3 != null) {
            var2 = var2 + " " + CommonI18n.translate("entity." + var3 + ".name");
        }

        return var2;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public int getDisplayColor(ItemStack var1, int var2) {
        class_868 var3 = (class_868)EntityType.field_3267.get(var1.getData());
        if (var3 != null) {
            return var2 == 0 ? var3.field_3274 : var3.field_3275;
        } else {
            return 16777215;
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public boolean method_3397() {
        return true;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public Texture method_3369(int var1, int var2) {
        return var2 > 0 ? this.field_6204 : super.method_3369(var1, var2);
    }

    @Override
    public boolean method_3355(ItemStack var1, PlayerEntity var2, World var3, int var4, int var5, int var6, int var7, float var8, float var9, float var10) {
        if (var3.isClient) {
            return true;
        }

        int var11 = var3.getBlock(var4, var5, var6);
        var4 += class_830.field_3062[var7];
        var5 += class_830.field_3063[var7];
        var6 += class_830.field_3064[var7];
        double var12 = 0.0;
        if (var7 == 1 && Block.BLOCKS[var11] != null && Block.BLOCKS[var11].getBlockType() == 11) {
            var12 = 0.5;
        }

        Entity var14 = spawnEntity(var3, var1.getData(), var4 + 0.5, var5 + var12, var6 + 0.5);
        if (var14 != null) {
            if (var14 instanceof MobEntity && var1.hasCustomName()) {
                ((MobEntity)var14).method_5397(var1.getCustomName());
            }

            if (!var2.abilities.creativeMode) {
                var1.count--;
            }
        }

        return true;
    }

    public static Entity spawnEntity(World var0, int var1, double var2, double var4, double var6) {
        if (!EntityType.field_3267.containsKey(var1)) {
            return null;
        }

        Entity var8 = null;

        for (int var9 = 0; var9 < 1; var9++) {
            var8 = EntityType.createInstanceFromRawId(var1, var0);
            if (var8 != null && var8 instanceof MobEntity) {
                MobEntity var10 = (MobEntity)var8;
                var8.refreshPositionAndAngles(var2, var4, var6, MathHelper.wrapDegrees(var0.random.nextFloat() * 360.0F), 0.0F);
                var10.field_3315 = var10.yaw;
                var10.field_3313 = var10.yaw;
                var10.method_4475();
                var0.spawnEntity(var8);
                var10.playAmbientSound();
            }
        }

        return var8;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_3345(int var1, ItemGroup var2, List var3) {
        for (class_868 var5 : EntityType.field_3267.values()) {
            var3.add(new ItemStack(var1, 1, var5.field_3273));
        }
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void registerTextures(TextureRegistry var1) {
        super.registerTextures(var1);
        this.field_6204 = var1.registerTexture("monsterPlacer_overlay");
    }
}

