package net.minecraft.client.render.entity;

import com.google.common.collect.Maps;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.model.Model;
import net.minecraft.client.render.texture.LayeredTexture;
import net.minecraft.client.render.texture.TextureManager;
import net.minecraft.client.resource.Identifier;
import net.minecraft.entity.living.mob.passive.animal.HorseBaseEntity;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public class HorseRenderer extends MobRenderer {
    private static final Map ARMORED_TEXTURE_LOCATIONS = Maps.newHashMap();
    private static final Identifier WHITE_HORSE_LOCATION = new Identifier("textures/entity/horse/horse_white.png");
    private static final Identifier MULE_LOCATION = new Identifier("textures/entity/horse/mule.png");
    private static final Identifier DONKEY_LOCATION = new Identifier("textures/entity/horse/donkey.png");
    private static final Identifier ZOMBIE_HORSE_LOCATION = new Identifier("textures/entity/horse/horse_zombie.png");
    private static final Identifier SKELETON_HORSE_LOCATION = new Identifier("textures/entity/horse/horse_skeleton.png");

    public HorseRenderer(Model var1, float var2) {
        super(var1, var2);
    }

    protected void applyScale(HorseBaseEntity var1, float var2) {
        float var3 = 1.0F;
        int var4 = var1.getType();
        if (var4 == 1) {
            var3 *= 0.87F;
        } else if (var4 == 2) {
            var3 *= 0.92F;
        }

        GL11.glScalef(var3, var3, var3);
        super.applyScale(var1, var2);
    }

    protected void renderModel(HorseBaseEntity var1, float var2, float var3, float var4, float var5, float var6, float var7) {
        if (var1.isInvisible()) {
            this.model.setupAnimation(var2, var3, var4, var5, var6, var7, var1);
        } else {
            this.bindTexture(var1);
            this.model.render(var1, var2, var3, var4, var5, var6, var7);
        }
    }

    protected Identifier getTextureLocation(HorseBaseEntity var1) {
        if (!var1.hasArmor()) {
            switch (var1.getType()) {
                case 0:
                default:
                    return WHITE_HORSE_LOCATION;
                case 1:
                    return DONKEY_LOCATION;
                case 2:
                    return MULE_LOCATION;
                case 3:
                    return ZOMBIE_HORSE_LOCATION;
                case 4:
                    return SKELETON_HORSE_LOCATION;
            }
        } else {
            return this.getArmoredTextureLocation(var1);
        }
    }

    private Identifier getArmoredTextureLocation(HorseBaseEntity var1) {
        String var2 = var1.getBaseTexturePath();
        Identifier var3 = (Identifier)ARMORED_TEXTURE_LOCATIONS.get(var2);
        if (var3 == null) {
            var3 = new Identifier(var2);
            TextureManager var4 = Minecraft.getInstance().getTextureManager();
            if (var4.get(var3) == null) {
                var4.register(var3, new LayeredTexture(var1.getArmoredTexturePaths()));
            }

            ARMORED_TEXTURE_LOCATIONS.put(var2, var3);
        }

        return var3;
    }
}

