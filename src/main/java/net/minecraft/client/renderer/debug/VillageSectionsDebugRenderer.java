package net.minecraft.client.renderer.debug;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;

@Environment(EnvType.CLIENT)
public class VillageSectionsDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final int MAX_RENDER_DIST_FOR_VILLAGE_SECTIONS = 60;
    private final Set<SectionPos> villageSections = Sets.newHashSet();

    VillageSectionsDebugRenderer() {
    }

    @Override
    public void clear() {
        this.villageSections.clear();
    }

    public void setVillageSection(SectionPos pos) {
        this.villageSections.add(pos);
    }

    public void setNotVillageSection(SectionPos pos) {
        this.villageSections.remove(pos);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        this.doRender(camX, camY, camZ);
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }

    private void doRender(double x, double y, double z) {
        BlockPos blockPos = new BlockPos(x, y, z);
        this.villageSections.forEach(pos -> {
            if (blockPos.closerThan(pos.center(), 60.0)) {
                highlightVillageSection(pos);
            }
        });
    }

    private static void highlightVillageSection(SectionPos pos) {
        float f = 1.0F;
        BlockPos blockPos = pos.center();
        BlockPos blockPos2 = blockPos.offset(-1.0, -1.0, -1.0);
        BlockPos blockPos3 = blockPos.offset(1.0, 1.0, 1.0);
        DebugRenderer.renderFilledBox(blockPos2, blockPos3, 0.2F, 1.0F, 0.2F, 0.15F);
    }
}

