package net.minecraft.unmapped;

import com.mojang.blaze3d.platform.GlStateManager;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.CampfireBlock;
import net.minecraft.block.entity.CampfireBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.block.entity.BlockEntityRenderer;
import net.minecraft.client.render.model.block.ModelTransformations;
import net.minecraft.item.ItemStack;
import net.minecraft.util.DefaultedList;
import net.minecraft.util.math.Direction;

@Environment(EnvType.CLIENT)
public class C_09337827 extends BlockEntityRenderer<CampfireBlockEntity> {
    public void m_64548353(CampfireBlockEntity campfireBlockEntity, double d, double e, double f, float g, int i) {
        Direction direction = campfireBlockEntity.getBlockState().get(CampfireBlock.FACING);
        DefaultedList<ItemStack> defaultedList = campfireBlockEntity.m_51422921();

        for (int j = 0; j < defaultedList.size(); j++) {
            ItemStack itemStack = defaultedList.get(j);
            if (itemStack != ItemStack.EMPTY) {
                GlStateManager.pushMatrix();
                GlStateManager.translate((float)d + 0.5F, (float)e + 0.44921875F, (float)f + 0.5F);
                Direction direction2 = Direction.byIdHorizontal((j + direction.getIdHorizontal()) % 4);
                GlStateManager.rotate(-direction2.getRotation(), 0.0F, 1.0F, 0.0F);
                GlStateManager.rotate(90.0F, 1.0F, 0.0F, 0.0F);
                GlStateManager.translate(-0.3125F, -0.3125F, 0.0F);
                GlStateManager.scale(0.375F, 0.375F, 0.375F);
                Minecraft.getInstance().getItemRenderer().renderItemInHand(itemStack, ModelTransformations.Type.FIXED);
                GlStateManager.popMatrix();
            }
        }
    }
}

