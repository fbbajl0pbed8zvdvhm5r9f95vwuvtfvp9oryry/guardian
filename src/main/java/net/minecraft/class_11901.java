package net.minecraft;

import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.util.SkinTextures;
import net.minecraft.entity.passive.ParrotEntity;
import net.minecraft.text.Text;

@Environment(EnvType.CLIENT)
public interface class_11901 {
    class_11902 method_74192();

    SkinTextures getSkinTextures();

    @Nullable
    Text method_74193();

    @Nullable
    ParrotEntity.Variant method_74191(boolean bl);

    boolean method_74194();
}

