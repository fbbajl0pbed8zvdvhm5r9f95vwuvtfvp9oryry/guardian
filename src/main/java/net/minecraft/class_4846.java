package net.minecraft;

import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.render.model.ModelLoader;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.client.texture.TextureCreator;
import net.minecraft.util.Identifier;

@Environment(EnvType.CLIENT)
class class_4846 implements TextureCreator {
    class_4846(ModelLoader var1, Set var2) {
        this.field_11319 = var1;
        this.field_11318 = var2;
    }

    @Override
    public void create(SpriteAtlasTexture var1) {
        for (Identifier var3 : this.field_11318) {
            Sprite var4 = var1.getSprite(var3);
            ModelLoader.method_10388(this.field_11319).put(var3, var4);
        }
    }
}

