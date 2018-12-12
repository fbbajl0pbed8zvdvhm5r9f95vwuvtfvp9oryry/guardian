package net.minecraft.client.render.entity.layer;

import com.mojang.authlib.GameProfile;
import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.entity.living.mob.monster.ZombieVillagerEntity;
import net.minecraft.entity.living.mob.passive.VillagerEntity;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.unmapped.C_3377290;
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class WornSkullLayer<T extends LivingEntity, M extends Model<T> & C_3377290> extends EntityRenderLayer<T, M> {
    public WornSkullLayer(EntityRenderLayerParent<T, M> entityRenderLayerParent) {
        super(entityRenderLayerParent);
    }

    public void render(T livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.HEAD);
        if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            GlStateManager.pushMatrix();
            if (livingEntity.isSneaking()) {
                GlStateManager.translatef(0.0F, 0.2F, 0.0F);
            }

            boolean bl = livingEntity instanceof VillagerEntity || livingEntity instanceof ZombieVillagerEntity;
            if (livingEntity.isBaby() && !(livingEntity instanceof VillagerEntity)) {
                float m = 2.0F;
                float n = 1.4F;
                GlStateManager.translatef(0.0F, 0.5F * l, 0.0F);
                GlStateManager.scalef(0.7F, 0.7F, 0.7F);
                GlStateManager.translatef(0.0F, 16.0F * l, 0.0F);
            }

            this.getModel().m_8111276(0.0625F);
            GlStateManager.color4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof BannerBlock) {
                float o = 1.1875F;
                GlStateManager.scalef(1.1875F, -1.1875F, -1.1875F);
                if (bl) {
                    GlStateManager.translatef(0.0F, 0.0625F, 0.0F);
                }

                GameProfile gameProfile = null;
                if (itemStack.hasNbt()) {
                    NbtCompound nbtCompound = itemStack.getNbt();
                    if (nbtCompound.contains("SkullOwner", 10)) {
                        gameProfile = NbtUtils.readProfile(nbtCompound.getCompound("SkullOwner"));
                    } else if (nbtCompound.contains("SkullOwner", 8)) {
                        String string = nbtCompound.getString("SkullOwner");
                        if (!StringUtils.isBlank(string)) {
                            gameProfile = SkullBlockEntity.updateProfile(new GameProfile(null, string));
                            nbtCompound.put("SkullOwner", NbtUtils.writeProfile(new NbtCompound(), gameProfile));
                        }
                    }
                }

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, null, 180.0F, ((BannerBlock)((BlockItem)item).getBlock()).m_5770511(), gameProfile, -1, f);
            } else if (!(item instanceof ArmorItem) || ((ArmorItem)item).getSlot() != EquipmentSlot.HEAD) {
                float p = 0.625F;
                GlStateManager.translatef(0.0F, -0.25F, 0.0F);
                GlStateManager.rotatef(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.scalef(0.625F, -0.625F, -0.625F);
                if (bl) {
                    GlStateManager.translatef(0.0F, 0.1875F, 0.0F);
                }

                Minecraft.getInstance().getItemInHandRenderer().render(livingEntity, itemStack, ModelTransformations.Type.HEAD);
            }

            GlStateManager.popMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

