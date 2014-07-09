package net.minecraft.client.render.entity.layer;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.block.ModelTransformations__Type;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class WornSkullLayer implements EntityRenderLayer {
    private final EntityRenderDispatcher dispatcher;
    private final ModelPart model;

    public WornSkullLayer(EntityRenderDispatcher var1, ModelPart var2) {
        this.dispatcher = var1;
        this.model = var2;
    }

    @Override
    public void render(LivingEntity var1, float var2, float var3, float var4, float var5, float var6, float var7, float var8) {
        ItemStack var9 = var1.getArmor(3);
        if (var9 != null && var9.getItem() != null) {
            Item var10 = var9.getItem();
            Minecraft var11 = Minecraft.getInstance();
            GlStateManager.pushMatrix();
            this.model.transform(0.0625F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var10 instanceof BlockItem) {
                float var12 = 0.625F;
                GlStateManager.translatef(0.0F, -0.25F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.scalef(var12, -var12, -var12);
                if (var1 instanceof VillagerEntity) {
                    GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
                }

                var11.getItemInHandRenderer().render(var1, var9, ModelTransformations__Type.HEAD);
            } else if (var10 == Items.SKULL) {
                float var15 = 1.1875F;
                GlStateManager.scalef(var15, -var15, -var15);
                if (var1 instanceof VillagerEntity) {
                    GlStateManager.translatef(0.0F, 0.0625F, 0.0F);
                }

                GameProfile var13 = null;
                if (var9.hasNbt()) {
                    NbtCompound var14 = var9.getNbt();
                    if (var14.contains("SkullOwner", 10)) {
                        var13 = NbtUtils.readProfile(var14.getCompound("SkullOwner"));
                    } else if (var14.contains("SkullOwner", 8)) {
                        var13 = SkullBlockEntity.updateProfile(new GameProfile(null, var14.getString("SkullOwner")));
                        var14.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), var13));
                    }
                }

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, Direction.UP, 180.0F, var9.getMetadata(), var13);
            }

            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

