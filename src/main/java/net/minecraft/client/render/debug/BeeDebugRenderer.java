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
    public void clear() {
        this.targetedEntity = null;
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ, DebugDataStore store) {
        this.render(matrices, vertexConsumers, store);
        if (!this.client.player.isSpectator()) {
            this.updateTargetedEntity();
        }
    }

    private void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, DebugDataStore debugDataStore) {
        BlockPos blockPos = this.getCameraPos().getBlockPos();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            if (this.client.player.isInRange(entity, 30.0)) {
                GoalSelectorDebugData goalSelectorDebugData = debugDataStore.getEntityData(DebugSubscriptionTypes.GOAL_SELECTORS, entity);
                this.drawBee(matrices, vertexConsumers, entity, beeDebugData, goalSelectorDebugData);
            }
        });
        this.drawFlowers(matrices, vertexConsumers, debugDataStore);
        Map<BlockPos, Set<UUID>> map = this.getBlacklistingBees(debugDataStore);
        debugDataStore.forEachBlockData(DebugSubscriptionTypes.BEE_HIVES, (blockPos2, beeHiveDebugData) -> {
            if (blockPos.isWithinDistance(blockPos2, 30.0)) {
                drawHive(matrices, vertexConsumers, blockPos2);
                Set<UUID> set = map.getOrDefault(blockPos2, Set.of());
                this.drawHiveInfo(matrices, vertexConsumers, blockPos2, beeHiveDebugData, set, debugDataStore);
            }
        });
        this.getBeesByHive(debugDataStore).forEach((hive, bees) -> {
            if (blockPos.isWithinDistance(hive, 30.0)) {
                this.drawHiveBees(matrices, vertexConsumers, hive, (List<String>)bees);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> getBlacklistingBees(DebugDataStore debugDataStore) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            for (BlockPos blockPos : beeDebugData.blacklistedHives()) {
                map.computeIfAbsent(blockPos, blockPosx -> new HashSet<>()).add(entity.getUuid());
            }
        });
        return map;
    }

    private void drawFlowers(MatrixStack matrices, VertexConsumerProvider vertexConsumers, DebugDataStore debugDataStore) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            if (beeDebugData.flowerPos().isPresent()) {
                map.computeIfAbsent(beeDebugData.flowerPos().get(), flower -> new HashSet<>()).add(entity.getUuid());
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
        BlockPos blockPos,
        BeeHiveDebugData beeHiveDebugData,
        Collection<UUID> collection,
        DebugDataStore debugDataStore
    ) {
        int i = 0;
        if (!collection.isEmpty()) {
            drawString(matrices, vertexConsumers, "Blacklisted by " + toString(collection), blockPos, beeHiveDebugData, i++, -65536);
        }

        drawString(matrices, vertexConsumers, "Out: " + toString(this.getBeesForHive(blockPos, debugDataStore)), blockPos, beeHiveDebugData, i++, -3355444);
        if (beeHiveDebugData.occupantCount() == 0) {
            drawString(matrices, vertexConsumers, "In: -", blockPos, beeHiveDebugData, i++, -256);
        } else if (beeHiveDebugData.occupantCount() == 1) {
            drawString(matrices, vertexConsumers, "In: 1 bee", blockPos, beeHiveDebugData, i++, -256);
        } else {
            drawString(matrices, vertexConsumers, "In: " + beeHiveDebugData.occupantCount() + " bees", blockPos, beeHiveDebugData, i++, -256);
        }

        drawString(matrices, vertexConsumers, "Honey: " + beeHiveDebugData.honeyLevel(), blockPos, beeHiveDebugData, i++, -23296);
        drawString(
            matrices,
            vertexConsumers,
            beeHiveDebugData.type().getName().getString() + (beeHiveDebugData.sedated() ? " (sedated)" : ""),
            blockPos,
            beeHiveDebugData,
            i++,
            -1
        );
    }

    private void drawBee(
        MatrixStack matrices,
        VertexConsumerProvider vertexConsumers,
        Entity entity,
        BeeDebugData beeDebugData,
        @Nullable GoalSelectorDebugData goalSelectorDebugData
    ) {
        boolean bl = this.isTargeted(entity);
        int i = 0;
        DebugRenderer.method_74784(matrices, vertexConsumers, entity, i++, beeDebugData.toString(), -1, 0.03F);
        if (beeDebugData.hivePos().isEmpty()) {
            DebugRenderer.method_74784(matrices, vertexConsumers, entity, i++, "No hive", -98404, 0.02F);
        } else {
            DebugRenderer.method_74784(
                matrices, vertexConsumers, entity, i++, "Hive: " + this.getPositionString(entity, beeDebugData.hivePos().get()), -256, 0.02F
            );
        }

        if (beeDebugData.flowerPos().isEmpty()) {
            DebugRenderer.method_74784(matrices, vertexConsumers, entity, i++, "No flower", -98404, 0.02F);
        } else {
            DebugRenderer.method_74784(
                matrices, vertexConsumers, entity, i++, "Flower: " + this.getPositionString(entity, beeDebugData.flowerPos().get()), -256, 0.02F
            );
        }

        if (goalSelectorDebugData != null) {
            for (GoalSelectorDebugData.Goal goal : goalSelectorDebugData.goals()) {
                if (goal.isRunning()) {
                    DebugRenderer.method_74784(matrices, vertexConsumers, entity, i++, goal.name(), -16711936, 0.02F);
                }
            }
        }

        if (beeDebugData.travelTicks() > 0) {
            int j = beeDebugData.travelTicks() < 2400 ? -3355444 : -23296;
            DebugRenderer.method_74784(matrices, vertexConsumers, entity, i++, "Travelling: " + beeDebugData.travelTicks() + " ticks", j, 0.02F);
        }
    }

    private static void drawString(
        MatrixStack matrices, VertexConsumerProvider vertexConsumers, String string, BlockPos blockPos, BeeHiveDebugData beeHiveDebugData, int color, int i
    ) {
        DebugRenderer.drawFloatingText(matrices, vertexConsumers, string, blockPos, color, i, 0.02F);
    }

    private Camera getCameraPos() {
        return this.client.gameRenderer.getCamera();
    }

    private String getPositionString(Entity entity, BlockPos pos) {
        double d = pos.getSquaredDistance(entity.getPos());
        double e = Math.round(d * 10.0) / 10.0;
        return pos.toShortString() + " (dist " + e + ")";
    }

    private boolean isTargeted(Entity entity) {
        return Objects.equals(this.targetedEntity, entity.getUuid());
    }

    private Collection<UUID> getBeesForHive(BlockPos blockPos, DebugDataStore debugDataStore) {
        Set<UUID> set = new HashSet<>();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            if (beeDebugData.hivePosEquals(blockPos)) {
                set.add(entity.getUuid());
            }
        });
        return set;
    }

    private Map<BlockPos, List<String>> getBeesByHive(DebugDataStore debugDataStore) {
        Map<BlockPos, List<String>> map = new HashMap<>();
        debugDataStore.forEachEntityData(DebugSubscriptionTypes.BEES, (entity, beeDebugData) -> {
            if (beeDebugData.hivePos().isPresent() && debugDataStore.getBlockData(DebugSubscriptionTypes.BEE_HIVES, beeDebugData.hivePos().get()) == null) {
                map.computeIfAbsent(beeDebugData.hivePos().get(), hive -> Lists.newArrayList()).add(NameGenerator.name(entity));
            }
        });
        return map;
    }

    private void updateTargetedEntity() {
        DebugRenderer.getTargetedEntity(this.client.getCameraEntity(), 8).ifPresent(entity -> this.targetedEntity = entity.getUuid());
    }
}

