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
import net.minecraft.client.render.Frustum;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.NameGenerator;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.debug.DebugDataStore;
import net.minecraft.world.debug.DebugSubscriptionTypes;
import net.minecraft.world.debug.data.BeeDebugData;
import net.minecraft.world.debug.data.BeeHiveDebugData;
import net.minecraft.world.debug.data.GoalSelectorDebugData;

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
    private static final float DEFAULT_DRAWN_STRING_SIZE = 0.02F;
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
    public void render(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store, Frustum frustum
    ) {
        this.render(matrices, vertexConsumers, store);
        if (!this.client.player.isSpectator()) {
            this.updateTargetedEntity();
        }
    }

    private void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, DebugDataStore dataStore) {
        BlockPos blockPos = this.getCameraPos().getBlockPos();
        dataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            if (this.client.player.isInRange(entity, 30.0)) {
                GoalSelectorDebugData goalSelectorDebugData = dataStore.getEntityData(DebugSubscriptionTypes.GOAL_SELECTORS, entity);
                this.drawBee(matrices, vertexConsumers, entity, data, goalSelectorDebugData);
            }
        });
        this.drawFlowers(matrices, vertexConsumers, dataStore);
        Map<BlockPos, Set<UUID>> map = this.getBlacklistingBees(dataStore);
        dataStore.forEachBlockData(DebugSubscriptionTypes.BEE_HIVES, (pos, data) -> {
            if (blockPos.isWithinDistance(pos, 30.0)) {
                drawHive(matrices, vertexConsumers, pos);
                Set<UUID> set = map.getOrDefault(pos, Set.of());
                this.drawHiveInfo(matrices, vertexConsumers, pos, data, set, dataStore);
            }
        });
        this.getBeesByHive(dataStore).forEach((hive, bees) -> {
            if (blockPos.isWithinDistance(hive, 30.0)) {
                this.drawHiveBees(matrices, vertexConsumers, hive, (List<String>)bees);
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

    private void drawFlowers(MatrixStack matrices, VertexConsumerProvider vertexConsumers, DebugDataStore dataStore) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        dataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, data) -> {
            if (data.flowerPos().isPresent()) {
                map.computeIfAbsent(data.flowerPos().get(), flower -> new HashSet<>()).add(entity.getUuid());
            }
        });
        map.forEach((flowerPos, bees) -> {
            Set<String> set = bees.stream().map(NameGenerator::name).collect(Collectors.toSet());
            int i = 1;
            DebugRenderer.drawFloatingText(matrices, vertexConsumers, set.toString(), flowerPos, i++, -256, 0.02F);
            DebugRenderer.drawFloatingText(matrices, vertexConsumers, "Flower", flowerPos, i++, -1, 0.02F);
            float f = 0.05F;
            DebugRenderer.drawBox(matrices, vertexConsumers, flowerPos, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
        });
    }

    private static String toString(Collection<UUID> bees) {
        if (bees.isEmpty()) {
            return "-";
        } else {
            return bees.size() > 3 ? bees.size() + " bees" : bees.stream().map(NameGenerator::name).collect(Collectors.toSet()).toString();
        }
    }

    private static void drawHive(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos) {
        float f = 0.05F;
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void drawHiveBees(MatrixStack matrices, VertexConsumerProvider vertexConsumers, BlockPos pos, List<String> bees) {
        float f = 0.05F;
        DebugRenderer.drawBox(matrices, vertexConsumers, pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, bees.toString(), pos, 0, -256, 0.02F);
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, "Ghost Hive", pos, 1, -65536, 0.02F);
    }

    private void drawHiveInfo(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        BlockPos pos,
        BeeHiveDebugData data,
        Collection<UUID> blacklistingBees,
        DebugDataStore dataStore
    ) {
        int i = 0;
        if (!blacklistingBees.isEmpty()) {
            drawString(matrices, vertexConsumers, "Blacklisted by " + toString(blacklistingBees), pos, data, i++, -65536);
        }

        drawString(matrices, vertexConsumers, "Out: " + toString(this.getBeesForHive(pos, dataStore)), pos, data, i++, -3355444);
        if (data.occupantCount() == 0) {
            drawString(matrices, vertexConsumers, "In: -", pos, data, i++, -256);
        } else if (data.occupantCount() == 1) {
            drawString(matrices, vertexConsumers, "In: 1 bee", pos, data, i++, -256);
        } else {
            drawString(matrices, vertexConsumers, "In: " + data.occupantCount() + " bees", pos, data, i++, -256);
        }

        drawString(matrices, vertexConsumers, "Honey: " + data.honeyLevel(), pos, data, i++, -23296);
        drawString(matrices, vertexConsumers, data.type().getName().getString() + (data.sedated() ? " (sedated)" : ""), pos, data, i++, -1);
    }

    private void drawBee(MatrixStack matrices, VertexConsumerProvider vertexConsumers, Entity bee, BeeDebugData data, @Nullable GoalSelectorDebugData goalData) {
        boolean bl = this.isTargeted(bee);
        int i = 0;
        DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, data.toString(), -1, 0.03F);
        if (data.hivePos().isEmpty()) {
            DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, "No hive", -98404, 0.02F);
        } else {
            DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, "Hive: " + this.getPositionString(bee, data.hivePos().get()), -256, 0.02F);
        }

        if (data.flowerPos().isEmpty()) {
            DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, "No flower", -98404, 0.02F);
        } else {
            DebugRenderer.drawLargeFloatingText(
                matrices, vertexConsumers, bee, i++, "Flower: " + this.getPositionString(bee, data.flowerPos().get()), -256, 0.02F
            );
        }

        if (goalData != null) {
            for (GoalSelectorDebugData.Goal goal : goalData.goals()) {
                if (goal.isRunning()) {
                    DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, goal.name(), -16711936, 0.02F);
                }
            }
        }

        if (data.travelTicks() > 0) {
            int j = data.travelTicks() < 2400 ? -3355444 : -23296;
            DebugRenderer.drawLargeFloatingText(matrices, vertexConsumers, bee, i++, "Travelling: " + data.travelTicks() + " ticks", j, 0.02F);
        }
    }

    private static void drawString(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, BlockPos pos, BeeHiveDebugData beeHiveDebugData, int lineNumber, int color
    ) {
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, string, pos, lineNumber, color, 0.02F);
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

