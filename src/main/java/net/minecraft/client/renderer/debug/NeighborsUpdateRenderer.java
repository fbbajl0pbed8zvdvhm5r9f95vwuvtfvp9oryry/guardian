package net.minecraft.client.renderer.debug;

import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Comparator;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.AABB;

@Environment(EnvType.CLIENT)
public class NeighborsUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Long, Map<BlockPos, Integer>> lastUpdate = Maps.newTreeMap((Comparator)Ordering.natural().reverse());

    NeighborsUpdateRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addUpdate(long l, BlockPos blockPos) {
        Map<BlockPos, Integer> map = (Map)this.lastUpdate.get(l);
        if (map == null) {
            map = Maps.newHashMap();
            this.lastUpdate.put(l, map);
        }

        Integer integer = (Integer)((Map)map).get(blockPos);
        if (integer == null) {
            integer = 0;
        }

        ((Map)map).put(blockPos, integer + 1);
    }

    public void render(long l) {
        long m = this.minecraft.level.getGameTime();
        Camera camera = this.minecraft.gameRenderer.getMainCamera();
        double d = camera.getPosition().x;
        double e = camera.getPosition().y;
        double f = camera.getPosition().z;
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.lineWidth(2.0F);
        RenderSystem.disableTexture();
        RenderSystem.depthMask(false);
        int i = true;
        double g = 0.0025;
        Set<BlockPos> set = Sets.newHashSet();
        Map<BlockPos, Integer> map = Maps.newHashMap();
        Iterator<Map.Entry<Long, Map<BlockPos, Integer>>> iterator = this.lastUpdate.entrySet().iterator();

        while(true) {
            Map.Entry entry3;
            while(iterator.hasNext()) {
                entry3 = (Map.Entry)iterator.next();
                Long long_ = (Long)entry3.getKey();
                Map<BlockPos, Integer> map2 = (Map)entry3.getValue();
                long n = m - long_;
                if (n > 200L) {
                    iterator.remove();
                } else {
                    Iterator var23 = map2.entrySet().iterator();

                    while(var23.hasNext()) {
                        Map.Entry<BlockPos, Integer> entry2 = (Map.Entry)var23.next();
                        BlockPos blockPos = (BlockPos)entry2.getKey();
                        Integer integer = (Integer)entry2.getValue();
                        if (set.add(blockPos)) {
                            LevelRenderer.renderLineBox((new AABB(BlockPos.ZERO)).inflate(0.002).deflate(0.0025 * (double)n).move((double)blockPos.getX(), (double)blockPos.getY(), (double)blockPos.getZ()).move(-d, -e, -f), 1.0F, 1.0F, 1.0F, 1.0F);
                            map.put(blockPos, integer);
                        }
                    }
                }
            }

            iterator = map.entrySet().iterator();

            while(iterator.hasNext()) {
                entry3 = (Map.Entry)iterator.next();
                BlockPos blockPos2 = (BlockPos)entry3.getKey();
                Integer integer2 = (Integer)entry3.getValue();
                DebugRenderer.renderFloatingText(String.valueOf(integer2), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), -1);
            }

            RenderSystem.depthMask(true);
            RenderSystem.enableTexture();
            RenderSystem.disableBlend();
            return;
        }
    }
}

