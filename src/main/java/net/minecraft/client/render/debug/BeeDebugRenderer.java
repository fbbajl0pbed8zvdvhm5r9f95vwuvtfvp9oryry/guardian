package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import java.util.Collection;
import java.util.HashMap;
import java.util.HashSet;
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
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.Frustum;
import net.minecraft.entity.Entity;
import net.minecraft.util.NameGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.data.BeeDebugData;
import net.minecraft.world.debug.data.BeeHiveDebugData;
import net.minecraft.world.debug.data.GoalSelectorDebugData;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

@Environment(EnvType.CLIENT)
public class BeeDebugRenderer implements DebugRenderer.Renderer {
    private static final boolean field_32841 = true;
    private static final boolean field_32842 = true;
    private static final boolean field_32843 = true;
    private static final boolean field_32844 = true;
    private static final boolean field_32845 = true;
    private static final boolean field_32847 = true;
    private static final boolean field_32848 = true;
    private static final boolean field_32849 = true;
    private static final boolean field_32850 = true;
    private static final boolean field_32851 = true;
    private static final boolean field_32853 = true;
    private static final boolean field_32854 = true;
    private static final int HIVE_RANGE = 30;
    private static final int BEE_RANGE = 30;
    private static final int TARGET_ENTITY_RANGE = 8;
    private static final float DEFAULT_DRAWN_STRING_SIZE = 0.32F;
    private static final int ORANGE = -23296;
    private static final int GRAY = -3355444;
    private static final int PINK = -98404;
    private final MinecraftClient client;
    @Nullable
    private UUID targetedEntity;

    public BeeDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void render(double d, double cameraX, double cameraY, DebugDataStore store, Frustum frustum, float tickDelta) {
        this.render(store);
        if (!this.client.player.isSpectator()) {
            this.updateTargetedEntity();
        }
    }

    private void render(DebugDataStore debugDataStore) {
        BlockPos blockPos = this.getCameraPos().getBlockPos();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            if (this.client.player.isInRange(entity, 30.0)) {
                GoalSelectorDebugData goalSelectorDebugData = debugDataStore.getEntityData(DebugSubscriptionTypes.GOAL_SELECTORS, entity);
                this.drawBee(entity, beeDebugData, goalSelectorDebugData);
            }
        });
        this.drawFlowers(debugDataStore);
        Map<BlockPos, Set<UUID>> map = this.getBlacklistingBees(debugDataStore);
        debugDataStore.forEachBlockData(DebugSubscriptionTypes.BEE_HIVES, (blockPos2, beeHiveDebugData) -> {
            if (blockPos.isWithinDistance(blockPos2, 30.0)) {
                drawHive(blockPos2);
                Set<UUID> set = map.getOrDefault(blockPos2, Set.of());
                this.drawHiveInfo(blockPos2, beeHiveDebugData, set, debugDataStore);
            }
        });
        this.getBeesByHive(debugDataStore).forEach((blockPos2, list) -> {
            if (blockPos.isWithinDistance(blockPos2, 30.0)) {
                this.drawHiveBees(blockPos2, (List<String>)list);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> getBlacklistingBees(DebugDataStore dataStore) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        dataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            for (BlockPos blockPos : data.blacklistedHives()) {
                map.computeIfAbsent(blockPos, pos -> new HashSet<>()).add(entity.getUuid());
            }
        });
        return map;
    }

    private void drawFlowers(DebugDataStore debugDataStore) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            if (data.flowerPos().isPresent()) {
                map.computeIfAbsent(data.flowerPos().get(), flower -> new HashSet<>()).add(entity.getUuid());
            }
        });
        map.forEach((blockPos, set) -> {
            Set<String> set2 = set.stream().map(NameGenerator::name).collect(Collectors.toSet());
            int i = 1;
            GizmoDrawing.blockLabel(set2.toString(), blockPos, i++, -256, 0.32F);
            GizmoDrawing.blockLabel("Flower", blockPos, i++, -1, 0.32F);
            GizmoDrawing.box(blockPos, 0.05F, DrawStyle.filled(ColorHelper.fromFloats(0.3F, 0.8F, 0.8F, 0.0F)));
        });
    }

    private static String toString(Collection<UUID> bees) {
        if (bees.isEmpty()) {
            return "-";
        } else {
            return bees.size() > 3 ? bees.size() + " bees" : bees.stream().map(NameGenerator::name).collect(Collectors.toSet()).toString();
        }
    }

    private static void drawHive(BlockPos blockPos) {
        float f = 0.05F;
        GizmoDrawing.box(blockPos, 0.05F, DrawStyle.filled(ColorHelper.fromFloats(0.3F, 0.2F, 0.2F, 1.0F)));
    }

    private void drawHiveBees(BlockPos blockPos, List<String> list) {
        float f = 0.05F;
        GizmoDrawing.box(blockPos, 0.05F, DrawStyle.filled(ColorHelper.fromFloats(0.3F, 0.2F, 0.2F, 1.0F)));
        GizmoDrawing.blockLabel(list.toString(), blockPos, 0, -256, 0.32F);
        GizmoDrawing.blockLabel("Ghost Hive", blockPos, 1, -65536, 0.32F);
    }

    private void drawHiveInfo(BlockPos blockPos, BeeHiveDebugData beeHiveDebugData, Collection<UUID> collection, DebugDataStore debugDataStore) {
        int i = 0;
        if (!collection.isEmpty()) {
            drawString("Blacklisted by " + toString(collection), blockPos, i++, -65536);
        }

        drawString("Out: " + toString(this.getBeesForHive(blockPos, debugDataStore)), blockPos, i++, -3355444);
        if (beeHiveDebugData.occupantCount() == 0) {
            drawString("In: -", blockPos, i++, -256);
        } else if (beeHiveDebugData.occupantCount() == 1) {
            drawString("In: 1 bee", blockPos, i++, -256);
        } else {
            drawString("In: " + beeHiveDebugData.occupantCount() + " bees", blockPos, i++, -256);
        }

        drawString("Honey: " + beeHiveDebugData.honeyLevel(), blockPos, i++, -23296);
        drawString(beeHiveDebugData.type().getName().getString() + (beeHiveDebugData.sedated() ? " (sedated)" : ""), blockPos, i++, -1);
    }

    private void drawBee(Entity entity, BeeDebugData beeDebugData, @Nullable GoalSelectorDebugData goalSelectorDebugData) {
        boolean bl = this.isTargeted(entity);
        int i = 0;
        GizmoDrawing.entityLabel(entity, i++, beeDebugData.toString(), -1, 0.48F);
        if (beeDebugData.hivePos().isEmpty()) {
            GizmoDrawing.entityLabel(entity, i++, "No hive", -98404, 0.32F);
        } else {
            GizmoDrawing.entityLabel(entity, i++, "Hive: " + this.getPositionString(entity, beeDebugData.hivePos().get()), -256, 0.32F);
        }

        if (beeDebugData.flowerPos().isEmpty()) {
            GizmoDrawing.entityLabel(entity, i++, "No flower", -98404, 0.32F);
        } else {
            GizmoDrawing.entityLabel(entity, i++, "Flower: " + this.getPositionString(entity, beeDebugData.flowerPos().get()), -256, 0.32F);
        }

        if (goalSelectorDebugData != null) {
            for (GoalSelectorDebugData.Goal goal : goalSelectorDebugData.goals()) {
                if (goal.isRunning()) {
                    GizmoDrawing.entityLabel(entity, i++, goal.name(), -16711936, 0.32F);
                }
            }
        }

        if (beeDebugData.travelTicks() > 0) {
            int j = beeDebugData.travelTicks() < 2400 ? -3355444 : -23296;
            GizmoDrawing.entityLabel(entity, i++, "Travelling: " + beeDebugData.travelTicks() + " ticks", j, 0.32F);
        }
    }

    private static void drawString(String string, BlockPos blockPos, int i, int j) {
        GizmoDrawing.blockLabel(string, blockPos, i, j, 0.32F);
    }

    private Camera getCameraPos() {
        return this.client.gameRenderer.getCamera();
    }

    private String getPositionString(Entity bee, BlockPos pos) {
        double d = pos.getSquaredDistance(bee.getEntityPos());
        double e = Math.round(d * 10.0) / 10.0;
        return pos.toShortString() + " (dist " + e + ")";
    }

    private boolean isTargeted(Entity bee) {
        return Objects.equals(this.targetedEntity, bee.getUuid());
    }

    private Collection<UUID> getBeesForHive(BlockPos pos, DebugDataStore dataStore) {
        Set<UUID> set = new HashSet<>();
        dataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            if (data.hivePosEquals(pos)) {
                set.add(entity.getUuid());
            }
        });
        return set;
    }

    private Map<BlockPos, List<String>> getBeesByHive(DebugDataStore dataStore) {
        Map<BlockPos, List<String>> map = new HashMap<>();
        dataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            if (data.hivePos().isPresent() && dataStore.getBlockData(DebugSubscriptionTypes.BEE_HIVES, data.hivePos().get()) == null) {
                map.computeIfAbsent(data.hivePos().get(), hive -> Lists.newArrayList()).add(NameGenerator.name(entity));
            }
        });
        return map;
    }

    private void updateTargetedEntity() {
        DebugRenderer.getTargetedEntity(this.client.getCameraEntity(), 8).ifPresent(entity -> this.targetedEntity = entity.getUuid());
    }
}

