package net.minecraft.client.renderer.special;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.MobTrophyRenderer;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobTrophyInfo;

@Environment(EnvType.CLIENT)
public class MobTrophySpecialRenderer implements SpecialModelRenderer<MobTrophyInfo> {
    public void render(
        @Nullable MobTrophyInfo mobTrophyInfo,
        ItemDisplayContext itemDisplayContext,
        PoseStack poseStack,
        MultiBufferSource multiBufferSource,
        int i,
        int j,
        boolean bl
    ) {
        if (mobTrophyInfo != null) {
            Minecraft minecraft = Minecraft.getInstance();
            EntityRenderDispatcher entityRenderDispatcher = minecraft.getEntityRenderDispatcher();
            MobTrophyRenderer.render(poseStack, multiBufferSource, i, mobTrophyInfo, entityRenderDispatcher, Direction.NORTH, minecraft.level);
        }
    }

    @Nullable
    public MobTrophyInfo extractArgument(ItemStack itemStack) {
        return itemStack.get(DataComponents.MOB_TROPHY_TYPE);
    }

    @Environment(EnvType.CLIENT)
    public record Unbaked() implements SpecialModelRenderer.Unbaked {
        public static final MapCodec<MobTrophySpecialRenderer.Unbaked> MAP_CODEC = MapCodec.unit(MobTrophySpecialRenderer.Unbaked::new);

        @Override
        public MapCodec<MobTrophySpecialRenderer.Unbaked> type() {
            return MAP_CODEC;
        }

        @Override
        public SpecialModelRenderer<?> bake(EntityModelSet entityModelSet) {
            return new MobTrophySpecialRenderer();
        }
    }
}

