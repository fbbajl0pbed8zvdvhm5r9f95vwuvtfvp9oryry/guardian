package net.minecraft.world.debug.gizmo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import net.minecraft.util.Util;
import net.minecraft.util.math.MathHelper;

public class GizmoCollectorImpl implements GizmoCollector {
    private final List<GizmoCollectorImpl.VisibilityConfigurableGizmo> gizmos = new ArrayList<>();
    private final List<GizmoCollectorImpl.VisibilityConfigurableGizmo> field_63929 = new ArrayList<>();

    @Override
    public VisibilityConfigurable collect(Gizmo gizmo) {
        GizmoCollectorImpl.VisibilityConfigurableGizmo visibilityConfigurableGizmo = new GizmoCollectorImpl.VisibilityConfigurableGizmo(gizmo);
        this.gizmos.add(visibilityConfigurableGizmo);
        return visibilityConfigurableGizmo;
    }

    public List<GizmoCollectorImpl.VisibilityConfigurableGizmo> extractGizmos() {
        ArrayList<GizmoCollectorImpl.VisibilityConfigurableGizmo> arrayList = new ArrayList<>(this.gizmos);
        arrayList.addAll(this.field_63929);
        long l = Util.getMeasuringTimeMs();
        this.gizmos.removeIf(visibilityConfigurableGizmo -> visibilityConfigurableGizmo.method_75858() < l);
        this.field_63929.clear();
        return arrayList;
    }

    public List<GizmoCollectorImpl.VisibilityConfigurableGizmo> getGizmos() {
        return this.gizmos;
    }

    public void method_75856(Collection<GizmoCollectorImpl.VisibilityConfigurableGizmo> collection) {
        this.field_63929.addAll(collection);
    }

    public static class VisibilityConfigurableGizmo implements VisibilityConfigurable {
        private final Gizmo gizmo;
        private boolean ignoreOcclusion;
        private long field_63930;
        private long field_63931;
        private boolean field_63932;

        VisibilityConfigurableGizmo(Gizmo gizmo) {
            this.gizmo = gizmo;
        }

        @Override
        public VisibilityConfigurable ignoreOcclusion() {
            this.ignoreOcclusion = true;
            return this;
        }

        @Override
        public VisibilityConfigurable method_75851(int i) {
            this.field_63930 = Util.getMeasuringTimeMs();
            this.field_63931 = this.field_63930 + i;
            return this;
        }

        @Override
        public VisibilityConfigurable method_75852() {
            this.field_63932 = true;
            return this;
        }

        public float method_75857(long l) {
            if (this.field_63932) {
                long m = this.field_63931 - this.field_63930;
                long n = l - this.field_63930;
                return 1.0F - MathHelper.clamp((float)n / (float)m, 0.0F, 1.0F);
            } else {
                return 1.0F;
            }
        }

        public boolean ignoresOcclusion() {
            return this.ignoreOcclusion;
        }

        public long method_75858() {
            return this.field_63931;
        }

        public Gizmo getGizmo() {
            return this.gizmo;
        }
    }
}

