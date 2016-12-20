package net.minecraft.client.render.debug;

import com.google.common.collect.Maps;
import com.google.common.collect.Ordering;
import com.google.common.collect.Sets;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.render.platform.GlStateManager;
import net.minecraft.client.render.world.WorldRenderer;
import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

@Environment(EnvType.CLIENT)
public class BlockUpdateRenderer implements DebugRenderer.SimpleDebugRenderer {
    private final Minecraft minecraft;
    private final Map<Long, Map<BlockPos, Integer>> updates = Maps.newTreeMap(Ordering.natural().reverse());

    BlockUpdateRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    public void addUpdate(long l, BlockPos blockPos) {
        Map<BlockPos, Integer> map = this.updates.get(l);
        if (map == null) {
            map = Maps.newHashMap();
            this.updates.put(l, map);
        }

        Integer integer = map.get(blockPos);
        if (integer == null) {
            integer = 0;
        }

        map.put(blockPos, integer + 1);
    }

    @Override
    public void render(float f, long l) {
        long m = this.minecraft.world.getTime();
        PlayerEntity playerEntity = this.minecraft.player;
        double d = playerEntity.prevX + (playerEntity.x - playerEntity.prevX) * f;
        double e = playerEntity.prevY + (playerEntity.y - playerEntity.prevY) * f;
        double g = playerEntity.prevZ + (playerEntity.z - playerEntity.prevZ) * f;
        World world = this.minecraft.player.world;
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.lineWidth(2.0F);
        GlStateManager.disableTexture();
        GlStateManager.depthMask(false);
        int i = 200;
        double h = 0.0025;
        Set<BlockPos> set = Sets.newHashSet();
        Map<BlockPos, Integer> map = Maps.newHashMap();
        Iterator<Entry<Long, Map<BlockPos, Integer>>> iterator = this.updates.entrySet().iterator();

        while (iterator.hasNext()) {
            Entry<Long, Map<BlockPos, Integer>> entry = iterator.next();
            Long long_ = entry.getKey();
            Map<BlockPos, Integer> map2 = entry.getValue();
            long n = m - long_;
            if (n > 200L) {
                iterator.remove();
            } else {
                for (Entry<BlockPos, Integer> entry2 : map2.entrySet()) {
                    BlockPos blockPos = entry2.getKey();
                    Integer integer = entry2.getValue();
                    if (set.add(blockPos)) {
                        WorldRenderer.renderOutlineShape(
                            new Box(BlockPos.ORIGIN)
                                .expand(0.002)
                                .contract(0.0025 * n)
                                .moved(blockPos.getX(), blockPos.getY(), blockPos.getZ())
                                .moved(-d, -e, -g),
                            1.0F,
                            1.0F,
                            1.0F,
                            1.0F
                        );
                        map.put(blockPos, integer);
                    }
                }
            }
        }

        for (Entry<BlockPos, Integer> entry3 : map.entrySet()) {
            BlockPos blockPos2 = entry3.getKey();
            Integer integer2 = entry3.getValue();
            DebugRenderer.renderText(String.valueOf(integer2), blockPos2.getX(), blockPos2.getY(), blockPos2.getZ(), f, -1);
        }

        GlStateManager.depthMask(true);
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
    }
}

