package net.minecraft.client.renderer.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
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
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.network.protocol.game.DebugEntityNameGenerator;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.pathfinder.Path;

@Environment(EnvType.CLIENT)
public class BeeDebugRenderer implements DebugRenderer.SimpleDebugRenderer {
    private static final boolean SHOW_GOAL_FOR_ALL_BEES = true;
    private static final boolean SHOW_NAME_FOR_ALL_BEES = true;
    private static final boolean SHOW_HIVE_FOR_ALL_BEES = true;
    private static final boolean SHOW_FLOWER_POS_FOR_ALL_BEES = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_ALL_BEES = true;
    private static final boolean SHOW_PATH_FOR_ALL_BEES = false;
    private static final boolean SHOW_GOAL_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_NAME_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_FLOWER_POS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_TRAVEL_TICKS_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_PATH_FOR_SELECTED_BEE = true;
    private static final boolean SHOW_HIVE_MEMBERS = true;
    private static final boolean SHOW_BLACKLISTS = true;
    private static final int MAX_RENDER_DIST_FOR_HIVE_OVERLAY = 30;
    private static final int MAX_RENDER_DIST_FOR_BEE_OVERLAY = 30;
    private static final int MAX_TARGETING_DIST = 8;
    private static final int HIVE_TIMEOUT = 20;
    private static final float TEXT_SCALE = 0.02F;
    private static final int WHITE = -1;
    private static final int YELLOW = -256;
    private static final int ORANGE = -23296;
    private static final int GREEN = -16711936;
    private static final int GRAY = -3355444;
    private static final int PINK = -98404;
    private static final int RED = -65536;
    private final Minecraft minecraft;
    private final Map<BlockPos, BeeDebugRenderer.HiveInfo> hives = Maps.newHashMap();
    private final Map<UUID, BeeDebugRenderer.BeeInfo> beeInfosPerEntity = Maps.newHashMap();
    private UUID lastLookedAtUuid;

    public BeeDebugRenderer(Minecraft minecraft) {
        this.minecraft = minecraft;
    }

    @Override
    public void clear() {
        this.hives.clear();
        this.beeInfosPerEntity.clear();
        this.lastLookedAtUuid = null;
    }

    public void addOrUpdateHiveInfo(BeeDebugRenderer.HiveInfo hiveInfo) {
        this.hives.put(hiveInfo.pos, hiveInfo);
    }

    public void addOrUpdateBeeInfo(BeeDebugRenderer.BeeInfo beeInfo) {
        this.beeInfosPerEntity.put(beeInfo.uuid, beeInfo);
    }

    public void removeBeeInfo(int id) {
        this.beeInfosPerEntity.values().removeIf(beeInfo -> beeInfo.id == id);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource bufferSource, double camX, double camY, double camZ) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        this.clearRemovedHives();
        this.clearRemovedBees();
        this.doRender();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        if (!this.minecraft.player.isSpectator()) {
            this.updateLastLookedAtUuid();
        }
    }

    private void clearRemovedBees() {
        this.beeInfosPerEntity.entrySet().removeIf(beeInfo -> this.minecraft.level.getEntity(beeInfo.getValue().id) == null);
    }

    private void clearRemovedHives() {
        long l = this.minecraft.level.getGameTime() - 20L;
        this.hives.entrySet().removeIf(hiveInfo -> hiveInfo.getValue().lastSeen < l);
    }

    private void doRender() {
        BlockPos blockPos = this.getCamera().getBlockPosition();
        this.beeInfosPerEntity.values().forEach(beeInfo -> {
            if (this.isPlayerCloseEnoughToMob(beeInfo)) {
                this.renderBeeInfo(beeInfo);
            }
        });
        this.renderFlowerInfos();

        for (BlockPos blockPos2 : this.hives.keySet()) {
            if (blockPos.closerThan(blockPos2, 30.0)) {
                highlightHive(blockPos2);
            }
        }

        Map<BlockPos, Set<UUID>> map = this.createHiveBlacklistMap();
        this.hives.values().forEach(hiveInfo -> {
            if (blockPos.closerThan(hiveInfo.pos, 30.0)) {
                Set<UUID> set = map.get(hiveInfo.pos);
                this.renderHiveInfo(hiveInfo, set == null ? Sets.newHashSet() : set);
            }
        });
        this.getGhostHives().forEach((pos, beeNames) -> {
            if (blockPos.closerThan(pos, 30.0)) {
                this.renderGhostHive(pos, (List<String>)beeNames);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> createHiveBlacklistMap() {
        Map<BlockPos, Set<UUID>> map = Maps.newHashMap();
        this.beeInfosPerEntity
            .values()
            .forEach(beeInfo -> beeInfo.blacklistedHives.forEach(pos -> map.computeIfAbsent(pos, k -> Sets.newHashSet()).add(beeInfo.getUuid())));
        return map;
    }

    private void renderFlowerInfos() {
        Map<BlockPos, Set<UUID>> map = Maps.newHashMap();
        this.beeInfosPerEntity
            .values()
            .stream()
            .filter(BeeDebugRenderer.BeeInfo::hasFlower)
            .forEach(beeInfo -> map.computeIfAbsent(beeInfo.flowerPos, k -> Sets.newHashSet()).add(beeInfo.getUuid()));
        map.entrySet().forEach(flowerInfo -> {
            BlockPos blockPos = flowerInfo.getKey();
            Set<UUID> set = flowerInfo.getValue();
            Set<String> set2 = set.stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
            int i = 1;
            renderTextOverPos(set2.toString(), blockPos, i++, -256);
            renderTextOverPos("Flower", blockPos, i++, -1);
            float f = 0.05F;
            renderTransparentFilledBox(blockPos, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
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

    private static void highlightHive(BlockPos pos) {
        float f = 0.05F;
        renderTransparentFilledBox(pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void renderGhostHive(BlockPos pos, List<String> beeNames) {
        float f = 0.05F;
        renderTransparentFilledBox(pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        renderTextOverPos(beeNames + "", pos, 0, -256);
        renderTextOverPos("Ghost Hive", pos, 1, -65536);
    }

    private static void renderTransparentFilledBox(BlockPos pos, float size, float red, float green, float blue, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        DebugRenderer.renderFilledBox(pos, size, red, green, blue, alpha);
    }

    private void renderHiveInfo(BeeDebugRenderer.HiveInfo hiveInfo, Collection<UUID> beeUuids) {
        int i = 0;
        if (!beeUuids.isEmpty()) {
            renderTextOverHive("Blacklisted by " + getBeeUuidsAsString(beeUuids), hiveInfo, i++, -65536);
        }

        renderTextOverHive("Out: " + getBeeUuidsAsString(this.getHiveMembers(hiveInfo.pos)), hiveInfo, i++, -3355444);
        if (hiveInfo.occupantCount == 0) {
            renderTextOverHive("In: -", hiveInfo, i++, -256);
        } else if (hiveInfo.occupantCount == 1) {
            renderTextOverHive("In: 1 bee", hiveInfo, i++, -256);
        } else {
            renderTextOverHive("In: " + hiveInfo.occupantCount + " bees", hiveInfo, i++, -256);
        }

        renderTextOverHive("Honey: " + hiveInfo.honeyLevel, hiveInfo, i++, -23296);
        renderTextOverHive(hiveInfo.hiveType + (hiveInfo.sedated ? " (sedated)" : ""), hiveInfo, i++, -1);
    }

    private void renderPath(BeeDebugRenderer.BeeInfo beeInfo) {
        if (beeInfo.path != null) {
            PathfindingRenderer.renderPath(
                beeInfo.path, 0.5F, false, false, this.getCamera().getPosition().x(), this.getCamera().getPosition().y(), this.getCamera().getPosition().z()
            );
        }
    }

    private void renderBeeInfo(BeeDebugRenderer.BeeInfo beeInfo) {
        boolean bl = this.isBeeSelected(beeInfo);
        int i = 0;
        renderTextOverMob(beeInfo.pos, i++, beeInfo.toString(), -1, 0.03F);
        if (beeInfo.hivePos == null) {
            renderTextOverMob(beeInfo.pos, i++, "No hive", -98404, 0.02F);
        } else {
            renderTextOverMob(beeInfo.pos, i++, "Hive: " + this.getPosDescription(beeInfo, beeInfo.hivePos), -256, 0.02F);
        }

        if (beeInfo.flowerPos == null) {
            renderTextOverMob(beeInfo.pos, i++, "No flower", -98404, 0.02F);
        } else {
            renderTextOverMob(beeInfo.pos, i++, "Flower: " + this.getPosDescription(beeInfo, beeInfo.flowerPos), -256, 0.02F);
        }

        for (String string : beeInfo.goals) {
            renderTextOverMob(beeInfo.pos, i++, string, -16711936, 0.02F);
        }

        if (bl) {
            this.renderPath(beeInfo);
        }

        if (beeInfo.travelTicks > 0) {
            int j = beeInfo.travelTicks < 600 ? -3355444 : -23296;
            renderTextOverMob(beeInfo.pos, i++, "Travelling: " + beeInfo.travelTicks + " ticks", j, 0.02F);
        }
    }

    private static void renderTextOverHive(String text, BeeDebugRenderer.HiveInfo hiveInfo, int yScale, int color) {
        BlockPos blockPos = hiveInfo.pos;
        renderTextOverPos(text, blockPos, yScale, color);
    }

    private static void renderTextOverPos(String text, BlockPos pos, int yScale, int color) {
        double d = 1.3;
        double e = 0.2;
        double f = pos.getX() + 0.5;
        double g = pos.getY() + 1.3 + yScale * 0.2;
        double h = pos.getZ() + 0.5;
        DebugRenderer.renderFloatingText(text, f, g, h, color, 0.02F, true, 0.0F, true);
    }

    private static void renderTextOverMob(Position pos, int yScale, String text, int color, float scale) {
        double d = 2.4;
        double e = 0.25;
        BlockPos blockPos = new BlockPos(pos);
        double f = blockPos.getX() + 0.5;
        double g = pos.y() + 2.4 + yScale * 0.25;
        double h = blockPos.getZ() + 0.5;
        float i = 0.5F;
        DebugRenderer.renderFloatingText(text, f, g, h, color, scale, false, 0.5F, true);
    }

    private Camera getCamera() {
        return this.minecraft.gameRenderer.getMainCamera();
    }

    private Set<String> getHiveMemberNames(BeeDebugRenderer.HiveInfo hiveInfo) {
        return this.getHiveMembers(hiveInfo.pos).stream().map(DebugEntityNameGenerator::getEntityName).collect(Collectors.toSet());
    }

    private String getPosDescription(BeeDebugRenderer.BeeInfo beeInfo, BlockPos pos) {
        double d = Math.sqrt(pos.distSqr(beeInfo.pos.x(), beeInfo.pos.y(), beeInfo.pos.z(), true));
        double e = Math.round(d * 10.0) / 10.0;
        return pos.toShortString() + " (dist " + e + ")";
    }

    private boolean isBeeSelected(BeeDebugRenderer.BeeInfo beeInfo) {
        return Objects.equals(this.lastLookedAtUuid, beeInfo.uuid);
    }

    private boolean isPlayerCloseEnoughToMob(BeeDebugRenderer.BeeInfo beeInfo) {
        Player player = this.minecraft.player;
        BlockPos blockPos = new BlockPos(player.getX(), beeInfo.pos.y(), player.getZ());
        BlockPos blockPos2 = new BlockPos(beeInfo.pos);
        return blockPos.closerThan(blockPos2, 30.0);
    }

    private Collection<UUID> getHiveMembers(BlockPos pos) {
        return this.beeInfosPerEntity
            .values()
            .stream()
            .filter(beeInfo -> beeInfo.hasHive(pos))
            .map(BeeDebugRenderer.BeeInfo::getUuid)
            .collect(Collectors.toSet());
    }

    private Map<BlockPos, List<String>> getGhostHives() {
        Map<BlockPos, List<String>> map = Maps.newHashMap();

        for (BeeDebugRenderer.BeeInfo beeInfo : this.beeInfosPerEntity.values()) {
            if (beeInfo.hivePos != null && !this.hives.containsKey(beeInfo.hivePos)) {
                map.computeIfAbsent(beeInfo.hivePos, pos -> Lists.newArrayList()).add(beeInfo.getName());
            }
        }

        return map;
    }

    private void updateLastLookedAtUuid() {
        DebugRenderer.getTargetedEntity(this.minecraft.getCameraEntity(), 8).ifPresent(entity -> this.lastLookedAtUuid = entity.getUUID());
    }

    @Environment(EnvType.CLIENT)
    public static class BeeInfo {
        public final UUID uuid;
        public final int id;
        public final Position pos;
        @Nullable
        public final Path path;
        @Nullable
        public final BlockPos hivePos;
        @Nullable
        public final BlockPos flowerPos;
        public final int travelTicks;
        public final List<String> goals = Lists.newArrayList();
        public final Set<BlockPos> blacklistedHives = Sets.newHashSet();

        public BeeInfo(UUID uuid, int id, Position pos, Path path, BlockPos hivePos, BlockPos flowerPos, int travelTicks) {
            this.uuid = uuid;
            this.id = id;
            this.pos = pos;
            this.path = path;
            this.hivePos = hivePos;
            this.flowerPos = flowerPos;
            this.travelTicks = travelTicks;
        }

        public boolean hasHive(BlockPos pos) {
            return this.hivePos != null && this.hivePos.equals(pos);
        }

        public UUID getUuid() {
            return this.uuid;
        }

        public String getName() {
            return DebugEntityNameGenerator.getEntityName(this.uuid);
        }

        @Override
        public String toString() {
            return this.getName();
        }

        public boolean hasFlower() {
            return this.flowerPos != null;
        }
    }

    @Environment(EnvType.CLIENT)
    public static class HiveInfo {
        public final BlockPos pos;
        public final String hiveType;
        public final int occupantCount;
        public final int honeyLevel;
        public final boolean sedated;
        public final long lastSeen;

        public HiveInfo(BlockPos pos, String hiveType, int occupantCount, int honeyLevel, boolean sedated, long lastSeen) {
            this.pos = pos;
            this.hiveType = hiveType;
            this.occupantCount = occupantCount;
            this.honeyLevel = honeyLevel;
            this.sedated = sedated;
            this.lastSeen = lastSeen;
        }
    }
}

