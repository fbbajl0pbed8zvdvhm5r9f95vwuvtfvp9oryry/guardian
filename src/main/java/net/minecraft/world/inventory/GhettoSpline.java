package net.minecraft.world.inventory;

import java.util.LinkedList;
import java.util.List;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec2;

public class GhettoSpline {
    private final List<GhettoSpline.Entry> entries;
    private final double totalLength;

    public GhettoSpline(List<Vec2> list) {
        List<Vec2> list2 = new LinkedList<>(list);
        list2.addAll(list.reversed());
        this.entries = new LinkedList<>();
        double d = 0.0;

        for (int i = 0; i < list2.size(); i++) {
            Vec2 vec2 = list2.get(i);
            Vec2 vec22 = i + 1 < list2.size() ? list2.get(i + 1) : list2.get(i);
            double e = Mth.sqrt(vec2.distanceToSqr(vec22));
            this.entries.add(new GhettoSpline.Entry(vec2, e));
            d += e;
        }

        this.totalLength = d;
    }

    public Vec2 interpolate(float f) {
        double d = this.totalLength * (f % 1.0);

        for (int i = 0; i < this.entries.size(); i++) {
            GhettoSpline.Entry entry = this.entries.get(i);
            d -= entry.distance;
            if (d <= 0.0) {
                GhettoSpline.Entry entry2 = i + 1 < this.entries.size() ? this.entries.get(i + 1) : this.entries.get(i - 1);
                Vec2 vec2 = entry2.pos.add(entry.pos.negated()).normalized();
                float g = (float)(entry.distance + d);
                return entry.pos.add(vec2.scale(g));
            }
        }

        return this.entries.getFirst().pos;
    }

    record Entry(Vec2 pos, double distance) {
    }
}

