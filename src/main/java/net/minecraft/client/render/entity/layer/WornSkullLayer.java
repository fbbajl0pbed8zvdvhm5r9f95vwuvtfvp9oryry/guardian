package net.minecraft.client.render.entity.layer;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderDispatcher;
import net.minecraft.client.render.block.entity.SkullRenderer;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.model.ModelPart;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;
import org.lwjgl.opengl.GL11;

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
            GL11.glPushMatrix();
            this.model.transform(0.0625F);
            GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
            if (var10 instanceof BlockItem) {
                if (BlockRenderDispatcher.INSTANCE.isItem3d(Block.byItem(var10), var9.getMetadata())) {
                    float var11 = 0.625F;
                    GL11.glTranslatef(0.0F, -0.25F, 0.0F);
                    GL11.glRotatef(90.0F, 0.0F, 1.0F, 0.0F);
                    GL11.glScalef(var11, -var11, -var11);
                }

                this.dispatcher.itemInHandRenderer.render(var1, var9, 0);
            } else if (var10 == Items.SKULL) {
                float var13 = 1.0625F;
                GL11.glScalef(var13, -var13, -var13);
                String var12 = "";
                if (var9.hasNbt() && var9.getNbt().contains("SkullOwner", 8)) {
                    var12 = var9.getNbt().getString("SkullOwner");
                }

                SkullRenderer.INSTANCE.render(-0.5F, 0.0F, -0.5F, Direction.UP, 180.0F, var9.getMetadata(), var12);
            }

            GL11.glPopMatrix();
        }
    }

    @Override
    public boolean colorsWhenDamaged() {
        return true;
    }
}

