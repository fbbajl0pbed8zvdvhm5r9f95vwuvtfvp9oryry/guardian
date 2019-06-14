package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.GlStateManager;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.util.DebugNameGenerator;
import net.minecraft.entity.ai.pathing.Path;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkSectionPos;
import net.minecraft.util.math.Position;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class PointOfInterestDebugRenderer implements DebugRenderer.Renderer {
    private static final Logger field_18920 = LogManager.getLogger();
    private final MinecraftClient field_18786;
    private final Map<BlockPos, PointOfInterestDebugRenderer.class_4233> pointsOfInterest = Maps.newHashMap();
    private final Set<ChunkSectionPos> field_18788 = Sets.newHashSet();
    private final Map<UUID, PointOfInterestDebugRenderer.class_4232> field_18921 = Maps.newHashMap();
    private UUID field_18922;

    public PointOfInterestDebugRenderer(MinecraftClient minecraftClient) {
        this.field_18786 = minecraftClient;
    }

    @Override
    public void method_20414() {
        this.pointsOfInterest.clear();
        this.field_18788.clear();
        this.field_18921.clear();
        this.field_18922 = null;
    }

    public void method_19701(PointOfInterestDebugRenderer.class_4233 lvt1) {
        this.pointsOfInterest.put(lvt1.field_18931, lvt1);
    }

    public void removePointOfInterest(BlockPos blockPos) {
        this.pointsOfInterest.remove(blockPos);
    }

    public void method_19702(BlockPos blockPos, int i) {
        PointOfInterestDebugRenderer.class_4233 lvt3 = this.pointsOfInterest.get(blockPos);
        if (lvt3 == null) {
            field_18920.warn("Strange, setFreeTicketCount was called for an unknown POI: " + blockPos);
        } else {
            lvt3.field_18933 = i;
        }
    }

    public void method_19433(ChunkSectionPos chunkSectionPos) {
        this.field_18788.add(chunkSectionPos);
    }

    public void method_19435(ChunkSectionPos chunkSectionPos) {
        this.field_18788.remove(chunkSectionPos);
    }

    public void addPointOfInterest(PointOfInterestDebugRenderer.class_4232 lvt1) {
        this.field_18921.put(lvt1.field_18923, lvt1);
    }

    @Override
    public void render(long l) {
        GlStateManager.pushMatrix();
        GlStateManager.enableBlend();
        GlStateManager.blendFuncSeparate(
            GlStateManager.SourceFactor.SRC_ALPHA,
            GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
            GlStateManager.SourceFactor.ONE,
            GlStateManager.DestFactor.ZERO
        );
        GlStateManager.disableTexture();
        this.method_19699();
        GlStateManager.enableTexture();
        GlStateManager.disableBlend();
        GlStateManager.popMatrix();
        if (!this.field_18786.field_1724.isSpectator()) {
            this.method_19710();
        }
    }

    private void method_19699() {
        BlockPos blockPos = this.getCamera().getBlockPos();
        this.field_18788.forEach(chunkSectionPos -> {
            if (blockPos.isWithinDistance(chunkSectionPos.getCenterPos(), 60.0)) {
                method_19714(chunkSectionPos);
            }
        });
        this.field_18921.values().forEach(lvt1 -> {
            if (this.method_19715(lvt1)) {
                this.method_20571(lvt1);
            }
        });

        for (BlockPos blockPos2 : this.pointsOfInterest.keySet()) {
            if (blockPos.isWithinDistance(blockPos2, 30.0)) {
                method_19709(blockPos2);
            }
        }

        this.pointsOfInterest.values().forEach(lvt2 -> {
            if (blockPos.isWithinDistance(lvt2.field_18931, 30.0)) {
                this.method_19708(lvt2);
            }
        });
        this.method_20572().forEach((blockPos2x, list) -> {
            if (blockPos.isWithinDistance(blockPos2x, 30.0)) {
                this.method_20567(blockPos2x, (List<String>)list);
            }
        });
    }

    private static void method_19714(ChunkSectionPos chunkSectionPos) {
        float f = 1.0F;
        BlockPos blockPos = chunkSectionPos.getCenterPos();
        BlockPos blockPos2 = blockPos.add(-1.0, -1.0, -1.0);
        BlockPos blockPos3 = blockPos.add(1.0, 1.0, 1.0);
        DebugRenderer.method_19697(blockPos2, blockPos3, 0.2F, 1.0F, 0.2F, 0.15F);
    }

    private static void method_19709(BlockPos blockPos) {
        float f = 0.05F;
        DebugRenderer.method_19696(blockPos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void method_20567(BlockPos blockPos, List<String> list) {
        float f = 0.05F;
        DebugRenderer.method_19696(blockPos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        method_20569("" + list, blockPos, 0, -256);
        method_20569("Ghost POI", blockPos, 1, -65536);
    }

    private void method_19708(PointOfInterestDebugRenderer.class_4233 lvt1) {
        int i = 0;
        if (this.method_19712(lvt1).size() < 4) {
            method_20568("" + this.method_19712(lvt1), lvt1, i, -256);
        } else {
            method_20568("" + this.method_19712(lvt1).size() + " ticket holders", lvt1, i, -256);
        }

        method_20568("Free tickets: " + lvt1.field_18933, lvt1, ++i, -256);
        method_20568(lvt1.field_18932, lvt1, ++i, -1);
    }

    private void method_20570(PointOfInterestDebugRenderer.class_4232 lvt1) {
        if (lvt1.field_19330 != null) {
            PathfindingDebugRenderer.method_20556(this.getCamera(), lvt1.field_19330, 0.5F, false, false);
        }
    }

    private void method_20571(PointOfInterestDebugRenderer.class_4232 lvt1) {
        boolean bl = this.method_19711(lvt1);
        int i = 0;
        method_19704(lvt1.field_18926, i, lvt1.field_19328, -1, 0.03F);
        i++;
        if (bl) {
            method_19704(lvt1.field_18926, i, lvt1.field_18925 + " " + lvt1.field_19329 + "xp", -1, 0.02F);
            i++;
        }

        if (bl && !lvt1.field_19372.equals("")) {
            method_19704(lvt1.field_18926, i, lvt1.field_19372, -98404, 0.02F);
            i++;
        }

        if (bl) {
            for (String string : lvt1.field_18928) {
                method_19704(lvt1.field_18926, i, string, -16711681, 0.02F);
                i++;
            }
        }

        if (bl) {
            for (String string2 : lvt1.field_18927) {
                method_19704(lvt1.field_18926, i, string2, -16711936, 0.02F);
                i++;
            }
        }

        if (lvt1.field_19373) {
            method_19704(lvt1.field_18926, i, "Wants Golem", -23296, 0.02F);
            i++;
        }

        if (bl) {
            for (String string3 : lvt1.field_19375) {
                if (string3.startsWith(lvt1.field_19328)) {
                    method_19704(lvt1.field_18926, i, string3, -1, 0.02F);
                } else {
                    method_19704(lvt1.field_18926, i, string3, -23296, 0.02F);
                }

                i++;
            }
        }

        if (bl) {
            for (String string4 : Lists.reverse(lvt1.field_19374)) {
                method_19704(lvt1.field_18926, i, string4, -3355444, 0.02F);
                i++;
            }
        }

        if (bl) {
            this.method_20570(lvt1);
        }
    }

    private static void method_20568(String string, PointOfInterestDebugRenderer.class_4233 lvt1, int i, int j) {
        BlockPos blockPos = lvt1.field_18931;
        method_20569(string, blockPos, i, j);
    }

    private static void method_20569(String string, BlockPos blockPos, int i, int j) {
        double d = 1.3;
        double e = 0.2;
        double f = blockPos.getX() + 0.5;
        double g = blockPos.getY() + 1.3 + i * 0.2;
        double h = blockPos.getZ() + 0.5;
        DebugRenderer.method_3712(string, f, g, h, j, 0.02F, true, 0.0F, true);
    }

    private static void method_19704(Position position, int i, String string, int j, float f) {
        double d = 2.4;
        double e = 0.25;
        BlockPos blockPos = new BlockPos(position);
        double g = blockPos.getX() + 0.5;
        double h = position.getY() + 2.4 + i * 0.25;
        double k = blockPos.getZ() + 0.5;
        float l = 0.5F;
        DebugRenderer.method_3712(string, g, h, k, j, f, false, 0.5F, true);
    }

    private Camera getCamera() {
        return this.field_18786.field_1773.getCamera();
    }

    private Set<String> method_19712(PointOfInterestDebugRenderer.class_4233 lvt1) {
        return this.method_19713(lvt1.field_18931).stream().map(DebugNameGenerator::getDebugName).collect(Collectors.toSet());
    }

    private boolean method_19711(PointOfInterestDebugRenderer.class_4232 lvt1) {
        return Objects.equals(this.field_18922, lvt1.field_18923);
    }

    private boolean method_19715(PointOfInterestDebugRenderer.class_4232 lvt1) {
        PlayerEntity playerEntity = this.field_18786.field_1724;
        BlockPos blockPos = new BlockPos(playerEntity.x, lvt1.field_18926.getY(), playerEntity.z);
        BlockPos blockPos2 = new BlockPos(lvt1.field_18926);
        return blockPos.isWithinDistance(blockPos2, 30.0);
    }

    private Collection<UUID> method_19713(BlockPos blockPos) {
        return this.field_18921
            .values()
            .stream()
            .filter(lvt1 -> lvt1.method_19718(blockPos))
            .map(PointOfInterestDebugRenderer.class_4232::method_19716)
            .collect(Collectors.toSet());
    }

    private Map<BlockPos, List<String>> method_20572() {
        Map<BlockPos, List<String>> map = Maps.newHashMap();

        for (PointOfInterestDebugRenderer.class_4232 lvt3 : this.field_18921.values()) {
            for (BlockPos blockPos : lvt3.field_18930) {
                if (!this.pointsOfInterest.containsKey(blockPos)) {
                    List<String> list = map.get(blockPos);
                    if (list == null) {
                        list = Lists.newArrayList();
                        map.put(blockPos, list);
                    }

                    list.add(lvt3.field_19328);
                }
            }
        }

        return map;
    }

    private void method_19710() {
        DebugRenderer.method_19694(this.field_18786.getCameraEntity(), 8).ifPresent(entity -> this.field_18922 = entity.getUuid());
    }

    @Environment(EnvType.CLIENT)
    public static class class_4232 {
        public final UUID field_18923;
        public final int field_18924;
        public final String field_19328;
        public final String field_18925;
        public final int field_19329;
        public final Position field_18926;
        public final String field_19372;
        public final Path field_19330;
        public final boolean field_19373;
        public final List<String> field_18927 = Lists.newArrayList();
        public final List<String> field_18928 = Lists.newArrayList();
        public final List<String> field_19374 = Lists.newArrayList();
        public final List<String> field_19375 = Lists.newArrayList();
        public final Set<BlockPos> field_18930 = Sets.newHashSet();

        public class_4232(UUID uUID, int i, String string, String string2, int j, Position position, String string3, @Nullable Path path, boolean bl) {
            this.field_18923 = uUID;
            this.field_18924 = i;
            this.field_19328 = string;
            this.field_18925 = string2;
            this.field_19329 = j;
            this.field_18926 = position;
            this.field_19372 = string3;
            this.field_19330 = path;
            this.field_19373 = bl;
        }

        private boolean method_19718(BlockPos blockPos) {
            return this.field_18930.stream().anyMatch(blockPos::equals);
        }

        public UUID method_19716() {
            return this.field_18923;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class class_4233 {
        public final BlockPos field_18931;
        public String field_18932;
        public int field_18933;

        public class_4233(BlockPos blockPos, String string, int i) {
            this.field_18931 = blockPos;
            this.field_18932 = string;
            this.field_18933 = i;
        }
    }
}

