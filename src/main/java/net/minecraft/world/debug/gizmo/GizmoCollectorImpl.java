package net.minecraft.world.debug.gizmo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class GizmoCollectorImpl implements GizmoCollector {
    private final List<GizmoCollectorImpl.VisibilityConfigurableGizmo> gizmos = new ArrayList<>();

    @Override
    public VisibilityConfigurable collect(Gizmo gizmo) {
        GizmoCollectorImpl.VisibilityConfigurableGizmo visibilityConfigurableGizmo = new GizmoCollectorImpl.VisibilityConfigurableGizmo(gizmo);
        this.gizmos.add(visibilityConfigurableGizmo);
        return visibilityConfigurableGizmo;
    }

    public List<GizmoCollectorImpl.VisibilityConfigurableGizmo> extractGizmos() {
        ArrayList<GizmoCollectorImpl.VisibilityConfigurableGizmo> arrayList = new ArrayList<>(this.gizmos);
        this.gizmos.clear();
        return arrayList;
    }

    public List<GizmoCollectorImpl.VisibilityConfigurableGizmo> getGizmos() {
        return this.gizmos;
    }

    public void addGizmos(Collection<GizmoCollectorImpl.VisibilityConfigurableGizmo> gizmos) {
        this.gizmos.addAll(gizmos);
    }

    public void clear() {
        this.gizmos.clear();
    }

    public static class VisibilityConfigurableGizmo implements VisibilityConfigurable {
        private final Gizmo gizmo;
        private boolean ignoreOcclusion;

        VisibilityConfigurableGizmo(Gizmo gizmo) {
            this.gizmo = gizmo;
        }

        @Override
        public VisibilityConfigurable ignoreOcclusion() {
            this.ignoreOcclusion = true;
            return this;
        }

        public boolean ignoresOcclusion() {
            return this.ignoreOcclusion;
        }

        public Gizmo getGizmo() {
            return this.gizmo;
        }
    }
}

