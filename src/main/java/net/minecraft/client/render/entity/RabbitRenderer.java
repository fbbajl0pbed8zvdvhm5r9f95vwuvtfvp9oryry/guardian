package net.minecraft.client.render.entity;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.Model;
import net.minecraft.entity.living.mob.passive.animal.RabbitEntity;
import net.minecraft.resource.Identifier;
import net.minecraft.text.Formatting;

@Environment(EnvType.CLIENT)
public class RabbitRenderer extends MobRenderer {
    private static final Identifier BROWN_LOCATION = new Identifier("textures/entity/rabbit/brown.png");
    private static final Identifier WHITE_LOCATION = new Identifier("textures/entity/rabbit/white.png");
    private static final Identifier BLACK_LOCATION = new Identifier("textures/entity/rabbit/black.png");
    private static final Identifier GOLD_LOCATION = new Identifier("textures/entity/rabbit/gold.png");
    private static final Identifier SALT_LOCATION = new Identifier("textures/entity/rabbit/salt.png");
    private static final Identifier WHITE_SPLOTCHED_LOCATION = new Identifier("textures/entity/rabbit/white_splotched.png");
    private static final Identifier TOAST_LOCATION = new Identifier("textures/entity/rabbit/toast.png");
    private static final Identifier CAERBANNOG_LOCATION = new Identifier("textures/entity/rabbit/caerbannog.png");

    public RabbitRenderer(EntityRenderDispatcher var1, Model var2, float var3) {
        super(var1, var2, var3);
    }

    protected Identifier getTextureLocation(RabbitEntity var1) {
        String var2 = Formatting.strip(var1.getName());
        if (var2 != null && var2.equals("Toast")) {
            return TOAST_LOCATION;
        }

        switch (var1.getSkin()) {
            case 0:
            default:
                return BROWN_LOCATION;
            case 1:
                return WHITE_LOCATION;
            case 2:
                return BLACK_LOCATION;
            case 3:
                return WHITE_SPLOTCHED_LOCATION;
            case 4:
                return GOLD_LOCATION;
            case 5:
                return SALT_LOCATION;
            case 99:
                return CAERBANNOG_LOCATION;
        }
    }
}

