package net.minecraft.client.render.entity.feature;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_2464;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.block.entity.SkullBlockEntityRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.VillagerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtHelper;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class HeadFeatureRenderer implements FeatureRenderer {
    private final ModelPart modelPart;

    public HeadFeatureRenderer(ModelPart var1) {
        this.modelPart = var1;
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getArmorSlot(3);
        if (var9 != null && var9.getItem() != null) {
            Item var10 = var9.getItem();
            MinecraftClient var11 = MinecraftClient.getInstance();
            GlStateManager.pushMatrix();
            if (var1.isSneaking()) {
                GlStateManager.translate(0.0F, 0.2F, 0.0F);
            }

            boolean var12 = var1 instanceof VillagerEntity || var1 instanceof ZombieEntity && ((ZombieEntity)var1).isVillager();
            if (!var12 && var1.isBaby()) {
                float var13 = 2.0F;
                float var14 = 1.4F;
                GlStateManager.scale(var14 / var13, var14 / var13, var14 / var13);
                GlStateManager.translate(0.0F, 16.0F * var8, 0.0F);
            }

            this.modelPart.preRender(0.0625F);
            GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
            if (var10 instanceof BlockItem) {
                float var16 = 0.625F;
                GlStateManager.translate(0.0F, -0.25F, 0.0F);
                GlStateManager.rotate(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.scale(var16, -var16, -var16);
                if (var12) {
                    GlStateManager.translate(0.0F, 0.1875F, 0.0F);
                }

                var11.getHeldItemRenderer().method_9872(var1, var9, class_2464.HEAD);
            } else if (var10 == Items.SKULL) {
                float var17 = 1.1875F;
                GlStateManager.scale(var17, -var17, -var17);
                if (var12) {
                    GlStateManager.translate(0.0F, 0.0625F, 0.0F);
                }

                GameProfile var18 = null;
                if (var9.hasNbt()) {
                    NbtCompound var15 = var9.getNbt();
                    if (var15.contains("SkullOwner", 10)) {
                        var18 = NbtHelper.toGameProfile(var15.getCompound("SkullOwner"));
                    } else if (var15.contains("SkullOwner", 8)) {
                        var18 = SkullBlockEntity.loadProperties(new GameProfile(null, var15.getString("SkullOwner")));
                        var15.put("SkullOwner", NbtHelper.fromGameProfile(new NbtCompound(), var18));
                    }
                }

                SkullBlockEntityRenderer.instance.render(-0.5F, 0.0F, -0.5F, Direction.UP, 180.0F, var9.getData(), var18, -1);
            }

            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean combineTextures() {
        return true;
    }
}

