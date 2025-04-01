package net.minecraft.client.gui.screens.unlocks;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.multiplayer.ClientPlayerUnlocks;
import net.minecraft.core.Holder;
import net.minecraft.server.players.PlayerUnlock;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

@Environment(EnvType.CLIENT)
public class RadialLayerLayout {
    private static final float DISTANCE = 1.1F;
    private static final float ADJUSTMENT_FRACTION = 0.025F;
    private static final float MAX_ADJUSTMENT_ANGLE = 0.17453294F;
    private static final float MIN_ANGLE_PER_CHILD = 0.08726647F;
    private static final int MAX_ITERATIONS = 50;
    private final Map<Holder<PlayerUnlock>, RadialLayerLayout.LayoutData> layoutData = new HashMap<>();
    private final Holder<PlayerUnlock> root;
    private final PlayerUnlocksTree tree;
    private final ClientPlayerUnlocks unlocks;

    private RadialLayerLayout(PlayerUnlocksTree playerUnlocksTree, Holder<PlayerUnlock> holder, ClientPlayerUnlocks clientPlayerUnlocks) {
        this.root = holder;
        this.tree = playerUnlocksTree;
        this.unlocks = clientPlayerUnlocks;
        this.setupLayoutData(holder, 0);
    }

    private static float getDistance(float f, int i) {
        float g = 1.1F * Math.max(1.0F, (i + 1) / f);
        if (Float.isNaN(g)) {
            throw new IllegalStateException("BLAH");
        } else {
            return g;
        }
    }

    private RadialLayerLayout.LayoutData setupLayoutData(Holder<PlayerUnlock> holder, int i) {
        RadialLayerLayout.LayoutData layoutData = new RadialLayerLayout.LayoutData();
        layoutData.layer = i;
        layoutData.startAngle = (float) -Math.PI;
        layoutData.endAngle = (float) Math.PI;
        List<Holder<PlayerUnlock>> list = this.tree.getChildren(holder);
        layoutData.childCount = (int)list.stream().filter(this.unlocks::isVisibleAtAll).count();
        layoutData.distance = getDistance((float) (Math.PI * 2), layoutData.childCount);
        this.layoutData.put(holder, layoutData);
        int j = 0;

        for (Holder<PlayerUnlock> holder2 : list) {
            if (this.unlocks.isVisibleAtAll(holder2)) {
                RadialLayerLayout.LayoutData layoutData2 = this.setupLayoutData(holder2, i + 1);
                layoutData2.index = j++;
                if (layoutData2.distance > layoutData.distance) {
                    layoutData.distance = layoutData2.distance;
                }
            }
        }

        return layoutData;
    }

    private void apply() {
        this.apply(this.root);
    }

    private void apply(Holder<PlayerUnlock> holder) {
        DisplayInfo displayInfo = holder.value().display();
        Optional<Holder<PlayerUnlock>> optional = holder.value().parent();
        RadialLayerLayout.LayoutData layoutData = this.layoutData.get(holder);
        if (optional.isPresent()) {
            Holder<PlayerUnlock> holder2 = optional.get();
            RadialLayerLayout.LayoutData layoutData2 = this.layoutData.get(holder2);
            float f = holder2.value().display().getX();
            float g = holder2.value().display().getY();
            int i = layoutData2.childCount;
            Vec2 vec2;
            int j;
            if (holder2.value().parent().isPresent()) {
                vec2 = getCoordinates(holder2).add(getCoordinates(holder2.value().parent().get()).negated()).normalized();
                j = i + 1;
            } else {
                vec2 = new Vec2(1.0F, 0.0F);
                j = i;
            }

            float h = (float)Math.acos(vec2.x) * (vec2.y > 0.0F ? -1 : 1);
            float l = layoutData2.endAngle - layoutData2.startAngle;
            float m = layoutData2.distance;
            float n;
            if (i == 1) {
                n = h + layoutData2.startAngle + l / 2.0F;
            } else {
                n = h + layoutData2.startAngle + (layoutData.index + 1) * l / j;
            }

            displayInfo.setLocation(f + Mth.cos(n) * m, g - Mth.sin(n) * m);
        } else {
            displayInfo.setLocation(0.0F, 0.0F);
        }

        for (Holder<PlayerUnlock> holder3 : this.tree.getChildren(holder)) {
            if (this.unlocks.isVisibleAtAll(holder3)) {
                this.apply(holder3);
            }
        }
    }

    private static Vec2 getCoordinates(Holder<PlayerUnlock> holder) {
        DisplayInfo displayInfo = holder.value().display();
        return new Vec2(displayInfo.getX(), displayInfo.getY());
    }

    private boolean iterate(Holder<PlayerUnlock> holder) {
        float f = 1.21F;
        RadialLayerLayout.LayoutData layoutData = this.layoutData.get(holder);
        layoutData.done = true;
        Optional<Holder<PlayerUnlock>> optional = holder.value().parent();
        if (optional.isPresent()) {
            for (Holder<PlayerUnlock> holder2 : this.tree.getChildren(optional.get())) {
                if (this.unlocks.isVisibleAtAll(holder2)) {
                    Vec2 vec2 = getCoordinates(holder2);

                    for (Entry<Holder<PlayerUnlock>, RadialLayerLayout.LayoutData> entry : this.layoutData.entrySet()) {
                        Holder<PlayerUnlock> holder3 = entry.getKey();
                        if (holder2 != holder3
                            && holder2 != holder3.value().parent().orElse(null)
                            && holder != holder3
                            && holder != holder3.value().parent().orElse(null)) {
                            Vec2 vec22 = getCoordinates(holder3);
                            float g = vec2.distanceToSqr(vec22);
                            if (!(g > 1.21F)) {
                                layoutData.done = false;
                                this.squeeze(holder, layoutData, vec22);
                                break;
                            }
                        }
                    }
                }
            }
        }

        for (Holder<PlayerUnlock> holder4 : this.tree.getChildren(holder)) {
            if (this.unlocks.isVisibleAtAll(holder4) && !this.iterate(holder4)) {
                layoutData.done = false;
            }
        }

        return layoutData.done;
    }

    private void squeeze(Holder<PlayerUnlock> holder, RadialLayerLayout.LayoutData layoutData, Vec2 vec2) {
        Optional<Holder<PlayerUnlock>> optional = holder.value().parent();
        if (!optional.isEmpty()) {
            float f = layoutData.endAngle - layoutData.startAngle;
            float g = Math.min(f * 0.025F, 0.17453294F);
            if ((f - g) / layoutData.childCount < 0.08726647F) {
                Optional<Holder<PlayerUnlock>> optional2 = holder.value().parent();

                Optional<RadialLayerLayout.LayoutData> optional3;
                for (optional3 = optional2.map(this.layoutData::get);
                    optional2.isPresent() && optional3.isPresent() && optional3.get().childCount == 1;
                    optional3 = optional2.map(this.layoutData::get)
                ) {
                    optional2 = optional2.get().value().parent();
                }

                if (optional2.isPresent() && optional2.get().value().parent().isPresent()) {
                    this.squeeze(optional2.get(), optional3.get(), vec2);
                    return;
                }
            }

            Vec2 vec22 = getCoordinates(holder);
            Vec2 vec23 = getCoordinates(optional.get());
            Vec2 vec24 = vec22.add(vec23.negated()).normalized();
            Vec2 vec25 = vec2.add(vec22.negated()).normalized();
            float h = new Vec2(vec24.y, -vec24.x).dot(vec25);
            if (h < 0.0F) {
                layoutData.startAngle += g;
            } else {
                layoutData.endAngle -= g;
            }

            layoutData.distance = getDistance(f, layoutData.childCount);
        }
    }

    private void iterate() {
        this.iterate(this.root);
    }

    private boolean isDone() {
        return this.layoutData.get(this.root).done;
    }

    private void finalizePositions() {
        float f = Float.MAX_VALUE;
        float g = Float.MAX_VALUE;

        for (Entry<Holder<PlayerUnlock>, RadialLayerLayout.LayoutData> entry : this.layoutData.entrySet()) {
            DisplayInfo displayInfo = entry.getKey().value().display();
            f = Math.min(f, displayInfo.getX());
            g = Math.min(g, displayInfo.getY());
        }

        for (Entry<Holder<PlayerUnlock>, RadialLayerLayout.LayoutData> entry2 : this.layoutData.entrySet()) {
            DisplayInfo displayInfo2 = entry2.getKey().value().display();
            displayInfo2.setLocation(displayInfo2.getX() - f, displayInfo2.getY() - g);
        }
    }

    public static void run(PlayerUnlocksTree playerUnlocksTree, Holder<PlayerUnlock> holder, ClientPlayerUnlocks clientPlayerUnlocks) {
        RadialLayerLayout radialLayerLayout = new RadialLayerLayout(playerUnlocksTree, holder, clientPlayerUnlocks);
        radialLayerLayout.apply();

        for (int i = 0; i < 50 && !radialLayerLayout.isDone(); i++) {
            radialLayerLayout.iterate();
            radialLayerLayout.apply();
        }

        radialLayerLayout.finalizePositions();
    }

    @Environment(EnvType.CLIENT)
    class LayoutData {
        public int layer;
        public float startAngle;
        public float endAngle;
        public int index;
        public int childCount;
        public float distance;
        public boolean done;
    }
}

