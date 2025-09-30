package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.util.debug.DebugBeeInfo;
import net.minecraft.util.debug.DebugGoalInfo;
import net.minecraft.util.debug.DebugHiveInfo;
import net.minecraft.util.debug.DebugSubscriptions;
import net.minecraft.util.debug.DebugValueAccess;
import net.minecraft.world.entity.Entity;

@Environment(EnvType.CLIENT)
public class BeeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final boolean SHOW_GOAL_FOR_ALL_BEES = true;
    private static final boolean SHOW_NAME_FOR_ALL_BEES = true;
    private static final boolean SHOW_HIVE_FOR_ALL_BEES = true;
    private static final boolean SHOW_FLOWER_POS_FOR_ALL_BEES = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true;
    private static final boolean SHOW_GOAL_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_NAME_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_FLOWER_POS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_MEMBERS = true;
    private static final boolean SHOW_BLACKLISTS = true;
    private static final int MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30;
    private static final int MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30;
    private static final int MAX_TARGETING_DIST = 8;
    private static final float TEXT_SCALE = 0.02F;
    private static final int ORANGE = -23296;
    private static final int GRAY = -3355444;
    private static final int PINK = -98404;
    private final Minecraft minecraft;
    @Nullable
    private UUID lastLookedAtUuid;

    public BeeDebugRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void render(
        PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ, DebugValueAccess debugValueAccess, Frustum frustum
    ) {
        this.doRender(poseStack, bufferSource, debugValueAccess);
        if (!this.minecraft.player.isSpectator()) {
            this.updateLastLookedAtUuid();
        }
    }

    private void doRender(PoseStack poseStack, MultiBufferSource bufferSource, DebugValueAccess debugValueAccess) {
        BlockPos blockPos = this.getCamera().getBlockPosition();
        debugValueAccess.forEachEntity(DebugSubscriptions.BEES, (key, value) -> {
            if (this.minecraft.player.closerThan(key, 30.0)) {
                DebugGoalInfo debugGoalInfo = debugValueAccess.getEntityValue(DebugSubscriptions.GOAL_SELECTORS, key);
                this.renderBeeInfo(poseStack, bufferSource, key, value, debugGoalInfo);
            }
        });
        this.renderFlowerInfos(poseStack, bufferSource, debugValueAccess);
        Map<BlockPos, Set<UUID>> map = this.createHiveBlacklistMap(debugValueAccess);
        debugValueAccess.forEachBlock(DebugSubscriptions.BEE_HIVES, (blockPos2, debugHiveInfo) -> {
            if (blockPos.closerThan(blockPos2, 30.0)) {
                highlightHive(poseStack, bufferSource, blockPos2);
                Set<UUID> set = map.getOrDefault(blockPos2, Set.of());
                this.renderHiveInfo(poseStack, bufferSource, blockPos2, debugHiveInfo, set, debugValueAccess);
            }
        });
        this.getGhostHives(debugValueAccess).forEach((blockPos2, list) -> {
            if (blockPos.closerThan(blockPos2, 30.0)) {
                this.renderGhostHive(poseStack, bufferSource, blockPos2, (List<String>)list);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> createHiveBlacklistMap(DebugValueAccess debugValueAccess) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        debugValueAccess.forEachEntity(DebugSubscriptions.BEES, (entity, debugBeeInfo) -> {
            for (BlockPos blockPos : debugBeeInfo.blacklistedHives()) {
                map.computeIfAbsent(blockPos, blockPosx -> new HashSet<>()).add(entity.getUUID());
            }
        });
        return map;
    }

    private void renderFlowerInfos(PoseStack poseStack, MultiBufferSource bufferSource, DebugValueAccess debugValueAccess) {
        Map<BlockPos, Set<UUID>> map = new HashMap<>();
        debugValueAccess.forEachEntity(DebugSubscriptions.BEES, (entity, debugBeeInfo) -> {
            if (debugBeeInfo.flowerPos().isPresent()) {
                map.computeIfAbsent(debugBeeInfo.flowerPos().get(), blockPos -> new HashSet<>()).add(entity.getUUID());
            }
        });
        map.forEach((blockPos, set) -> {
            Set<String> set2 = set.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
            int i = 1;
            DebugRenderer.renderTextOverBlock(poseStack, bufferSource, set2.toString(), blockPos, i++, -256, 0.02F);
            DebugRenderer.renderTextOverBlock(poseStack, bufferSource, "Flower", blockPos, i++, -1, 0.02F);
            float f = 0.05F;
            DebugRenderer.renderFilledBox(poseStack, bufferSource, blockPos, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
        });
    }

    private static String getBeeUuidsAsString(Collection<UUID> beeUuids) {
        if (beeUuids.isEmpty()) {
            return "-";
        } else {
            return beeUuids.size() > 3
                ? beeUuids.size() + " bees"
                : beeUuids.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet()).toString();
        }
    }

    private static void highlightHive(PoseStack poseStack, MultiBufferSource buffer, BlockPos hivePos) {
        float f = 0.05F;
        DebugRenderer.renderFilledBox(poseStack, buffer, hivePos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void renderGhostHive(PoseStack poseStack, MultiBufferSource buffer, BlockPos hivePos, List<String> ghostHives) {
        float f = 0.05F;
        DebugRenderer.renderFilledBox(poseStack, buffer, hivePos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        DebugRenderer.renderTextOverBlock(poseStack, buffer, ghostHives.toString(), hivePos, 0, -256, 0.02F);
        DebugRenderer.renderTextOverBlock(poseStack, buffer, "Ghost Hive", hivePos, 1, -65536, 0.02F);
    }

    private void renderHiveInfo(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        BlockPos pos,
        DebugHiveInfo hiveInfo,
        Collection<UUID> blacklistedBees,
        DebugValueAccess debugValueAccess
    ) {
        int i = 0;
        if (!blacklistedBees.isEmpty()) {
            renderTextOverHive(poseStack, bufferSource, "Blacklisted by " + getBeeUuidsAsString(blacklistedBees), pos, hiveInfo, i++, -65536);
        }

        renderTextOverHive(poseStack, bufferSource, "Out: " + getBeeUuidsAsString(this.getHiveMembers(pos, debugValueAccess)), pos, hiveInfo, i++, -3355444);
        if (hiveInfo.occupantCount() == 0) {
            renderTextOverHive(poseStack, bufferSource, "In: -", pos, hiveInfo, i++, -256);
        } else if (hiveInfo.occupantCount() == 1) {
            renderTextOverHive(poseStack, bufferSource, "In: 1 bee", pos, hiveInfo, i++, -256);
        } else {
            renderTextOverHive(poseStack, bufferSource, "In: " + hiveInfo.occupantCount() + " bees", pos, hiveInfo, i++, -256);
        }

        renderTextOverHive(poseStack, bufferSource, "Honey: " + hiveInfo.honeyLevel(), pos, hiveInfo, i++, -23296);
        renderTextOverHive(poseStack, bufferSource, hiveInfo.type().getName().getString() + (hiveInfo.sedated() ? " (sedated)" : ""), pos, hiveInfo, i++, -1);
    }

    private void renderBeeInfo(PoseStack poseStack, MultiBufferSource bufferSource, Entity bee, DebugBeeInfo beeInfo, @Nullable DebugGoalInfo goalInfo) {
        boolean bl = this.isBeeSelected(bee);
        int i = 0;
        DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, beeInfo.toString(), -1, 0.03F);
        if (beeInfo.hivePos().isEmpty()) {
            DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, "No hive", -98404, 0.02F);
        } else {
            DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, "Hive: " + this.getPosDescription(bee, beeInfo.hivePos().get()), -256, 0.02F);
        }

        if (beeInfo.flowerPos().isEmpty()) {
            DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, "No flower", -98404, 0.02F);
        } else {
            DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, "Flower: " + this.getPosDescription(bee, beeInfo.flowerPos().get()), -256, 0.02F);
        }

        if (goalInfo != null) {
            for (DebugGoalInfo.DebugGoal debugGoal : goalInfo.goals()) {
                if (debugGoal.isRunning()) {
                    DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, debugGoal.name(), -16711936, 0.02F);
                }
            }
        }

        if (beeInfo.travelTicks() > 0) {
            int j = beeInfo.travelTicks() < 2400 ? -3355444 : -23296;
            DebugRenderer.renderTextOverMob(poseStack, bufferSource, bee, i++, "Travelling: " + beeInfo.travelTicks() + " ticks", j, 0.02F);
        }
    }

    private static void renderTextOverHive(
        PoseStack poseStack, MultiBufferSource bufferSource, String text, BlockPos pos, DebugHiveInfo hiveInfo, int line, int color
    ) {
        DebugRenderer.renderTextOverBlock(poseStack, bufferSource, text, pos, line, color, 0.02F);
    }

    private Camera getCamera() {
        return this.minecraft.gameRenderer.getMainCamera();
    }

    private String getPosDescription(Entity entity, BlockPos pos) {
        double d = pos.distToCenterSqr(entity.position());
        double e = Math.round(d * 10.0) / 10.0;
        return pos.toShortString() + " (dist " + e + ")";
    }

    private boolean isBeeSelected(Entity entity) {
        return Objects.equals(this.lastLookedAtUuid, entity.getUUID());
    }

    private Collection<UUID> getHiveMembers(BlockPos pos, DebugValueAccess debugValueAccess) {
        Set<UUID> set = new HashSet<>();
        debugValueAccess.forEachEntity(DebugSubscriptions.BEES, (entity, debugBeeInfo) -> {
            if (debugBeeInfo.hasHive(pos)) {
                set.add(entity.getUUID());
            }
        });
        return set;
    }

    private Map<BlockPos, List<String>> getGhostHives(DebugValueAccess debugValueAccess) {
        Map<BlockPos, List<String>> map = new HashMap<>();
        debugValueAccess.forEachEntity(DebugSubscriptions.BEES, (entity, debugBeeInfo) -> {
            if (debugBeeInfo.hivePos().isPresent() && debugValueAccess.getBlockValue(DebugSubscriptions.BEE_HIVES, debugBeeInfo.hivePos().get()) == null) {
                map.computeIfAbsent(debugBeeInfo.hivePos().get(), blockPos -> Lists.newArrayList()).add(DebugEntityNameGenerator.getEntityName(entity));
            }
        });
        return map;
    }

    private void updateLastLookedAtUuid() {
        DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent(entity -> this.lastLookedAtUuid = entity.getUUID());
    }
}

