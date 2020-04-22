package net.minecraft.client.render.debug;

import com.google.common.collect.Lists;
import com.google.common.collect.Maps;
import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.class_4703$class_5243;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Position;

@Environment(EnvType.CLIENT)
public class BeeDebugRenderer implements DebugRenderer.Renderer {
    private final MinecraftClient client;
    private final Map<BlockPos, BeeDebugRenderer.Hive> hives = Maps.newHashMap();
    private final Map<UUID, class_4703$class_5243> bees = Maps.newHashMap();
    private UUID targetedEntity;

    public BeeDebugRenderer(MinecraftClient client) {
        this.client = client;
    }

    @Override
    public void clear() {
        this.hives.clear();
        this.bees.clear();
        this.targetedEntity = null;
    }

    public void addHive(BeeDebugRenderer.Hive hive) {
        this.hives.put(hive.pos, hive);
    }

    public void addBee(class_4703$class_5243 lvt1) {
        this.bees.put(lvt1.field_24322, lvt1);
    }

    @Override
    public void render(MatrixStack matrices, VertexConsumerProvider vertexConsumers, double cameraX, double cameraY, double cameraZ) {
        RenderSystem.pushMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        this.removeOutdatedHives();
        this.removeInvalidBees();
        this.render();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.popMatrix();
        if (!this.client.player.isSpectator()) {
            this.updateTargetedEntity();
        }
    }

    private void removeInvalidBees() {
        this.bees.entrySet().removeIf(entry -> this.client.world.getEntityById(entry.getValue().field_24323) == null);
    }

    private void removeOutdatedHives() {
        long l = this.client.world.getTime() - 20L;
        this.hives.entrySet().removeIf(entry -> entry.getValue().time < l);
    }

    private void render() {
        BlockPos blockPos = this.getCameraPos().getBlockPos();
        this.bees.values().forEach(lvt1 -> {
            if (this.isInRange(lvt1)) {
                this.drawBee(lvt1);
            }
        });
        this.drawFlowers();

        for (BlockPos blockPos2 : this.hives.keySet()) {
            if (blockPos.isWithinDistance(blockPos2, 30.0)) {
                drawHive(blockPos2);
            }
        }

        Map<BlockPos, Set<UUID>> map = this.getBlacklistingBees();
        this.hives.values().forEach(hive -> {
            if (blockPos.isWithinDistance(hive.pos, 30.0)) {
                Set<UUID> set = map.get(hive.pos);
                this.drawHiveInfo(hive, set == null ? Sets.newHashSet() : set);
            }
        });
        this.getBeesByHive().forEach((blockPos2x, list) -> {
            if (blockPos.isWithinDistance(blockPos2x, 30.0)) {
                this.drawHiveBees(blockPos2x, (List<String>)list);
            }
        });
    }

    private Map<BlockPos, Set<UUID>> getBlacklistingBees() {
        Map<BlockPos, Set<UUID>> map = Maps.newHashMap();
        this.bees.values().forEach(lvt1 -> lvt1.field_24330.forEach(blockPos -> addToMap(map, lvt1, blockPos)));
        return map;
    }

    private void drawFlowers() {
        Map<BlockPos, Set<UUID>> map = Maps.newHashMap();
        this.bees.values().stream().filter(class_4703$class_5243::method_27651).forEach(lvt1 -> {
            Set<UUID> set = map.get(lvt1.field_24327);
            if (set == null) {
                set = Sets.newHashSet();
                map.put(lvt1.field_24327, set);
            }

            set.add(lvt1.method_27648());
        });
        map.entrySet().forEach(entry -> {
            BlockPos blockPos = entry.getKey();
            Set<UUID> set = entry.getValue();
            Set<String> set2 = set.stream().map(NameGenerator::name).collect(Collectors.toSet());
            int i = 1;
            drawString(set2.toString(), blockPos, i++, -256);
            drawString("Flower", blockPos, i++, -1);
            float f = 0.05F;
            drawBox(blockPos, 0.05F, 0.8F, 0.8F, 0.0F, 0.3F);
        });
    }

    private static String toString(Collection<UUID> bees) {
        if (bees.isEmpty()) {
            return "-";
        } else {
            return bees.size() > 3 ? "" + bees.size() + " bees" : bees.stream().map(NameGenerator::name).collect(Collectors.toSet()).toString();
        }
    }

    private static void addToMap(Map<BlockPos, Set<UUID>> map, class_4703$class_5243 lvt1, BlockPos pos) {
        Set<UUID> set = map.get(pos);
        if (set == null) {
            set = Sets.newHashSet();
            map.put(pos, set);
        }

        set.add(lvt1.method_27648());
    }

    private static void drawHive(BlockPos pos) {
        float f = 0.05F;
        drawBox(pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
    }

    private void drawHiveBees(BlockPos pos, List<String> bees) {
        float f = 0.05F;
        drawBox(pos, 0.05F, 0.2F, 0.2F, 1.0F, 0.3F);
        drawString("" + bees, pos, 0, -256);
        drawString("Ghost Hive", pos, 1, -65536);
    }

    private static void drawBox(BlockPos pos, float expand, float red, float green, float blue, float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        DebugRenderer.drawBox(pos, expand, red, green, blue, alpha);
    }

    private void drawHiveInfo(BeeDebugRenderer.Hive hive, Collection<UUID> blacklistingBees) {
        int i = 0;
        if (!blacklistingBees.isEmpty()) {
            drawString("Blacklisted by " + toString(blacklistingBees), hive, i++, -65536);
        }

        drawString("Out: " + toString(this.getBeesForHive(hive.pos)), hive, i++, -3355444);
        if (hive.beeCount == 0) {
            drawString("In: -", hive, i++, -256);
        } else if (hive.beeCount == 1) {
            drawString("In: 1 bee", hive, i++, -256);
        } else {
            drawString("In: " + hive.beeCount + " bees", hive, i++, -256);
        }

        drawString("Honey: " + hive.honeyLevel, hive, i++, -23296);
        drawString(hive.field_21544 + (hive.sedated ? " (sedated)" : ""), hive, i++, -1);
    }

    private void drawPath(class_4703$class_5243 lvt1) {
        if (lvt1.field_24325 != null) {
            PathfindingDebugRenderer.drawPath(
                lvt1.field_24325,
                0.5F,
                false,
                false,
                this.getCameraPos().getPos().getX(),
                this.getCameraPos().getPos().getY(),
                this.getCameraPos().getPos().getZ()
            );
        }
    }

    private void drawBee(class_4703$class_5243 lvt1) {
        boolean bl = this.isTargeted(lvt1);
        int i = 0;
        drawString(lvt1.field_24324, i++, lvt1.toString(), -1, 0.03F);
        if (lvt1.field_24326 == null) {
            drawString(lvt1.field_24324, i++, "No hive", -98404, 0.02F);
        } else {
            drawString(lvt1.field_24324, i++, "Hive: " + this.getPositionString(lvt1, lvt1.field_24326), -256, 0.02F);
        }

        if (lvt1.field_24327 == null) {
            drawString(lvt1.field_24324, i++, "No flower", -98404, 0.02F);
        } else {
            drawString(lvt1.field_24324, i++, "Flower: " + this.getPositionString(lvt1, lvt1.field_24327), -256, 0.02F);
        }

        for (String string : lvt1.field_24329) {
            drawString(lvt1.field_24324, i++, string, -16711936, 0.02F);
        }

        if (bl) {
            this.drawPath(lvt1);
        }

        if (lvt1.field_24328 > 0) {
            int j = lvt1.field_24328 < 600 ? -3355444 : -23296;
            drawString(lvt1.field_24324, i++, "Travelling: " + lvt1.field_24328 + " ticks", j, 0.02F);
        }
    }

    private static void drawString(String string, BeeDebugRenderer.Hive hive, int line, int color) {
        BlockPos blockPos = hive.pos;
        drawString(string, blockPos, line, color);
    }

    private static void drawString(String string, BlockPos pos, int line, int color) {
        double d = 1.3;
        double e = 0.2;
        double f = pos.getX() + 0.5;
        double g = pos.getY() + 1.3 + line * 0.2;
        double h = pos.getZ() + 0.5;
        DebugRenderer.drawString(string, f, g, h, color, 0.02F, true, 0.0F, true);
    }

    private static void drawString(Position pos, int line, String string, int color, float size) {
        double d = 2.4;
        double e = 0.25;
        BlockPos blockPos = new BlockPos(pos);
        double f = blockPos.getX() + 0.5;
        double g = pos.getY() + 2.4 + line * 0.25;
        double h = blockPos.getZ() + 0.5;
        float i = 0.5F;
        DebugRenderer.drawString(string, f, g, h, color, size, false, 0.5F, true);
    }

    private Camera getCameraPos() {
        return this.client.gameRenderer.getCamera();
    }

    private String getPositionString(class_4703$class_5243 lvt1, BlockPos pos) {
        float f = MathHelper.sqrt(pos.getSquaredDistance(lvt1.field_24324.getX(), lvt1.field_24324.getY(), lvt1.field_24324.getZ(), true));
        double d = Math.round(f * 10.0F) / 10.0;
        return pos.toShortString() + " (dist " + d + ")";
    }

    private boolean isTargeted(class_4703$class_5243 lvt1) {
        return Objects.equals(this.targetedEntity, lvt1.field_24322);
    }

    private boolean isInRange(class_4703$class_5243 lvt1) {
        PlayerEntity playerEntity = this.client.player;
        BlockPos blockPos = new BlockPos(playerEntity.getX(), lvt1.field_24324.getY(), playerEntity.getZ());
        BlockPos blockPos2 = new BlockPos(lvt1.field_24324);
        return blockPos.isWithinDistance(blockPos2, 30.0);
    }

    private Collection<UUID> getBeesForHive(BlockPos hivePos) {
        return this.bees.values().stream().filter(lvt1 -> lvt1.method_27649(hivePos)).map(class_4703$class_5243::method_27648).collect(Collectors.toSet());
    }

    private Map<BlockPos, List<String>> getBeesByHive() {
        Map<BlockPos, List<String>> map = Maps.newHashMap();

        for (class_4703$class_5243 lvt3 : this.bees.values()) {
            if (lvt3.field_24326 != null && !this.hives.containsKey(lvt3.field_24326)) {
                List<String> list = map.get(lvt3.field_24326);
                if (list == null) {
                    list = Lists.newArrayList();
                    map.put(lvt3.field_24326, list);
                }

                list.add(lvt3.method_27650());
            }
        }

        return map;
    }

    private void updateTargetedEntity() {
        DebugRenderer.getTargetedEntity(this.client.getCameraEntity(), 8).ifPresent(entity -> this.targetedEntity = entity.getUuid());
    }

    @Environment(EnvType.CLIENT)
    public static class Hive {
        public final BlockPos pos;
        public final String field_21544;
        public final int beeCount;
        public final int honeyLevel;
        public final boolean sedated;
        public final long time;

        public Hive(BlockPos pos, String string, int beeCount, int honeyLevel, boolean sedated, long time) {
            this.pos = pos;
            this.field_21544 = string;
            this.beeCount = beeCount;
            this.honeyLevel = honeyLevel;
            this.sedated = sedated;
            this.time = time;
        }
    }
}

