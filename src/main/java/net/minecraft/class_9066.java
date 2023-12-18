package net.minecraft;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import javax.annotation.Nullable;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class class_9066 {
    public static final class_9066 field_47751 = new class_9066(Map.of());
    private final Map<class_9064, List<Vec3d>> field_47752;

    class_9066(Map<class_9064, List<Vec3d>> map) {
        this.field_47752 = map;
    }

    public static class_9066.class_9067 method_55673() {
        return new class_9066.class_9067();
    }

    public class_9066 method_55674(float f, float g, float h) {
        Map<class_9064, List<Vec3d>> map = new EnumMap<>(class_9064.class);

        for (Entry<class_9064, List<Vec3d>> entry : this.field_47752.entrySet()) {
            map.put(entry.getKey(), method_55677(entry.getValue(), f, g, h));
        }

        return new class_9066(map);
    }

    private static List<Vec3d> method_55677(List<Vec3d> list, float f, float g, float h) {
        List<Vec3d> list2 = new ArrayList<>(list.size());

        for (Vec3d vec3d : list) {
            list2.add(vec3d.multiply(f, g, h));
        }

        return list2;
    }

    @Nullable
    public Vec3d method_55675(class_9064 enum_, int i, float f) {
        List<Vec3d> list = this.field_47752.get(enum_);
        return i >= 0 && i < list.size() ? method_55676(list.get(i), f) : null;
    }

    public Vec3d method_55678(class_9064 enum_, int i, float f) {
        Vec3d vec3d = this.method_55675(enum_, i, f);
        if (vec3d == null) {
            throw new IllegalStateException("Had no attachment point of type: " + enum_ + " for index: " + i);
        } else {
            return vec3d;
        }
    }

    public Vec3d method_55679(class_9064 enum_, int i, float f) {
        List<Vec3d> list = this.field_47752.get(enum_);
        if (list.isEmpty()) {
            throw new IllegalStateException("Had no attachment points of type: " + enum_);
        }

        Vec3d vec3d = list.get(MathHelper.clamp(i, 0, list.size() - 1));
        return method_55676(vec3d, f);
    }

    private static Vec3d method_55676(Vec3d vec3d, float f) {
        return vec3d.rotateY(-f * (float) (Math.PI / 180.0));
    }

    public static class class_9067 {
        private final Map<class_9064, List<Vec3d>> field_47753 = new EnumMap<>(class_9064.class);

        class_9067() {
        }

        public class_9066.class_9067 method_55682(class_9064 enum_, float f, float g, float h) {
            return this.method_55683(enum_, new Vec3d(f, g, h));
        }

        public class_9066.class_9067 method_55683(class_9064 enum_, Vec3d vec3d) {
            this.field_47753.computeIfAbsent(enum_, enum_x -> new ArrayList<>(1)).add(vec3d);
            return this;
        }

        public class_9066 method_55680(float f, float g) {
            Map<class_9064, List<Vec3d>> map = new EnumMap<>(class_9064.class);

            for (class_9064 enum_ : class_9064.values()) {
                List<Vec3d> list = this.field_47753.get(enum_);
                map.put(enum_, list != null ? List.copyOf(list) : enum_.method_55670(f, g));
            }

            return new class_9066(map);
        }
    }
}

