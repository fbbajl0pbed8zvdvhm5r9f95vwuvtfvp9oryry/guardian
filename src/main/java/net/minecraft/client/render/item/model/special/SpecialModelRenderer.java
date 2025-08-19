package net.minecraft.client.render.item.model.special;

import com.mojang.serialization.MapCodec;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_11786;
import net.minecraft.client.render.entity.command.EntityRenderCommandQueue;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.texture.SpriteHolder;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public interface SpecialModelRenderer<T> {
    void render(
        @Nullable T data,
        ItemDisplayContext displayContext,
        MatrixStack matrices,
        EntityRenderCommandQueue entityRenderCommandQueue,
        int light,
        int overlay,
        boolean glint
    );

    void collectVertices(Set<Vector3f> vertices);

    @Nullable
    T getData(ItemStack stack);

    @Environment(EnvType.CLIENT)
    interface BakeContext {
        LoadedEntityModels entityModelSet();

        SpriteHolder materials();

        class_11786 playerSkinRenderCache();

        @Environment(EnvType.CLIENT)
        record class_11696(LoadedEntityModels entityModelSet, SpriteHolder materials, class_11786 playerSkinRenderCache)
            implements SpecialModelRenderer.BakeContext {
        }
    }

    @Environment(EnvType.CLIENT)
    interface Unbaked {
        @Nullable
        SpecialModelRenderer<?> bake(SpecialModelRenderer.BakeContext context);

        MapCodec<? extends SpecialModelRenderer.Unbaked> getCodec();
    }
}

