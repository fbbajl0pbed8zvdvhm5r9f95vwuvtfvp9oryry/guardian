package net.minecraft.client.render.entity.layer;

import com.mojang.authlib.GameProfile;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.BannerBlock;
import net.minecraft.block.entity.SkullBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.client.renderer.system.GlStateManager;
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
import org.apache.commons.lang3.StringUtils;

@Environment(EnvType.CLIENT)
public class WornSkullLayer implements EntityRenderLayer<LivingEntity> {
    private final ModelPart model;

    public WornSkullLayer(ModelPart modelPart) {
        this.model = modelPart;
    }

    @Override
    public void render(LivingEntity livingEntity, float f, float g, float h, float i, float j, float k, float l) {
        ItemStack itemStack = livingEntity.getEquipment(EquipmentSlot.HEAD);
        if (!itemStack.isEmpty()) {
            Item item = itemStack.getItem();
            Minecraft minecraft = Minecraft.getInstance();
            GlStateManager.m_55305366();
            if (livingEntity.isSneaking()) {
                GlStateManager.m_36201038(0.0F, 0.2F, 0.0F);
            }

            boolean bl = livingEntity instanceof VillagerEntity || livingEntity instanceof ZombieVillagerEntity;
            if (livingEntity.isBaby() && !(livingEntity instanceof VillagerEntity)) {
                float m = 2.0F;
                float n = 1.4F;
                GlStateManager.m_36201038(0.0F, 0.5F * l, 0.0F);
                GlStateManager.m_77345436(0.7F, 0.7F, 0.7F);
                GlStateManager.m_36201038(0.0F, 16.0F * l, 0.0F);
            }

            this.model.transform(0.0625F);
            GlStateManager.m_64365553(1.0F, 1.0F, 1.0F, 1.0F);
            if (item instanceof BlockItem && ((BlockItem)item).getBlock() instanceof BannerBlock) {
                float o = 1.1875F;
                GlStateManager.m_77345436(1.1875F, -1.1875F, -1.1875F);
                if (bl) {
                    GlStateManager.m_36201038(0.0F, 0.0625F, 0.0F);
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

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, null, 180.0F, ((BannerBlock)((BlockItem)item).getBlock()).m_40805337(), gameProfile, -1, f);
            } else if (!(item instanceof ArmorItem) || ((ArmorItem)item).getSlot() != EquipmentSlot.HEAD) {
                float p = 0.625F;
                GlStateManager.m_36201038(0.0F, -0.25F, 0.0F);
                GlStateManager.m_51248307(180.0F, 0.0F, 1.0F, 0.0F);
                GlStateManager.m_77345436(0.625F, -0.625F, -0.625F);
                if (bl) {
                    GlStateManager.m_36201038(0.0F, 0.1875F, 0.0F);
                }

                minecraft.getItemInHandRenderer().render(livingEntity, itemStack, ModelTransformations.Type.HEAD);
            }

            GlStateManager.m_23590488();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return false;
    }
}

