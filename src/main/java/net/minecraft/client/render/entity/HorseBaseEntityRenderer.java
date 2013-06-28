package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.texture.LayeredTexture;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.entity.passive.HorseBaseEntity;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HorseBaseEntityRenderer extends MobEntityRenderer {
    private static final Map MODEL_IDENTIFIERS = Maps.newHashMap();
    private static final Identifier WHITE_HORSE = new Identifier("textures/entity/horse/horse_white.png");
    private static final Identifier MULE = new Identifier("textures/entity/horse/mule.png");
    private static final Identifier DONKEY = new Identifier("textures/entity/horse/donkey.png");
    private static final Identifier ZOMBIE_HORSE = new Identifier("textures/entity/horse/horse_zombie.png");
    private static final Identifier SKELETON_HORSE = new Identifier("textures/entity/horse/horse_skeleton.png");

    public HorseBaseEntityRenderer(EntityModel var1, float var2) {
        super(var1, var2);
    }

    protected void scale(HorseBaseEntity var1, float var2) {
        float var3 = 1.0F;
        int var4 = var1.getType();
        if (var4 == 1) {
            var3 *= 0.87F;
        } else if (var4 == 2) {
            var3 *= 0.92F;
        }

        GL11.glScalef(var3, var3, var3);
        super.scale(var1, var2);
    }

    protected void renderModel(HorseBaseEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.isInvisible()) {
            this.model.setAngles(var2, var3, var4, var5, var6, var7, var1);
        } else {
            this.method_5746(var1);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    protected Identifier getTexture(HorseBaseEntity var1) {
        if (!var1.method_6271()) {
            switch (var1.getType()) {
                case 0:
                default:
                    return WHITE_HORSE;
                case 1:
                    return DONKEY;
                case 2:
                    return MULE;
                case 3:
                    return ZOMBIE_HORSE;
                case 4:
                    return SKELETON_HORSE;
            }
        } else {
            return this.method_5756(var1);
        }
    }

    private Identifier method_5756(HorseBaseEntity var1) {
        String var2 = var1.method_6272();
        Identifier var3 = (Identifier)MODEL_IDENTIFIERS.get(var2);
        if (var3 == null) {
            var3 = new Identifier(var2);
            TextureManager var4 = MinecraftClient.getInstance().getTextureManager();
            if (var4.getTexture(var3) == null) {
                var4.loadTexture(var3, new LayeredTexture(var1.method_6273()));
            }

            MODEL_IDENTIFIERS.put(var2, var3);
        }

        return var3;
    }
}

