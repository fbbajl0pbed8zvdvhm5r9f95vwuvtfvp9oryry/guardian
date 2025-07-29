package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import java.util.Set;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Vector3f;

@Environment(EnvType.CLIENT)
public interface SpecialModelRenderer<T> {
    void render(@Nullable T object, ItemDisplayContext itemDisplayContext, PoseStack poseStack, MultiBufferSource multiBufferSource, int i, int j, boolean bl);

    void getExtents(Set<Vector3f> set);

    @Nullable
    T extractArgument(ItemStack itemStack);

    @Environment(EnvType.CLIENT)
    interface BakingContext {
        EntityModelSet entityModelSet();

        MaterialSet materials();

        @Environment(EnvType.CLIENT)
        record Simple(EntityModelSet entityModelSet, MaterialSet materials) implements SpecialModelRenderer.BakingContext {
        }
    }

    @Environment(EnvType.CLIENT)
    interface Unbaked {
        @Nullable
        SpecialModelRenderer<?> bake(SpecialModelRenderer.BakingContext bakingContext);

        MapCodec<? extends SpecialModelRenderer.Unbaked> type();
    }
}

