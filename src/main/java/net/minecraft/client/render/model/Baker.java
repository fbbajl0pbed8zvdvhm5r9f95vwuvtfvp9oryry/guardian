package net.minecraft.client.render.model;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_7775$class_10897;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
public interface Baker {
    BakedSimpleModel getModel(Identifier id);

    ErrorCollectingSpriteGetter getSpriteGetter();

    <T> T method_68549(class_7775$class_10897<T> var1);
}

