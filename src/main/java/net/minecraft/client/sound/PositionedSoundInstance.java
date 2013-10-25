package net.minecraft.client.sound;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.class_1901;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public class PositionedSoundInstance extends AbstractSoundInstance {
    public static PositionedSoundInstance master(Identifier var0, float var1) {
        return new PositionedSoundInstance(var0, 0.25F, var1, false, 0, class_1901.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static PositionedSoundInstance method_7051(Identifier var0) {
        return new PositionedSoundInstance(var0, 1.0F, 1.0F, false, 0, class_1901.NONE, 0.0F, 0.0F, 0.0F);
    }

    public static PositionedSoundInstance method_7053(Identifier var0, float var1, float var2, float var3) {
        return new PositionedSoundInstance(var0, 4.0F, 1.0F, false, 0, class_1901.LINEAR, var1, var2, var3);
    }

    public PositionedSoundInstance(Identifier var1, float var2, float var3, float var4, float var5, float var6) {
        this(var1, var2, var3, false, 0, class_1901.LINEAR, var4, var5, var6);
    }

    private PositionedSoundInstance(Identifier var1, float var2, float var3, boolean var4, int var5, class_1901 var6, float var7, float var8, float var9) {
        super(var1);
        this.volume = var2;
        this.pitch = var3;
        this.x = var7;
        this.y = var8;
        this.z = var9;
        this.repeat = var4;
        this.repeatDelay = var5;
        this.field_8143 = var6;
    }
}

