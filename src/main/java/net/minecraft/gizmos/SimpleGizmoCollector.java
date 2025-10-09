package net.minecraft.gizmos;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class SimpleGizmoCollector implements GizmoCollector {
    private final List<SimpleGizmoCollector.GizmoInstance> gizmos = new ArrayList<>();

    @Override
    public GizmoProperties add(Gizmo gizmo) {
        SimpleGizmoCollector.GizmoInstance gizmoInstance = new SimpleGizmoCollector.GizmoInstance(gizmo);
        this.gizmos.add(gizmoInstance);
        return gizmoInstance;
    }

    public List<SimpleGizmoCollector.GizmoInstance> drainGizmos() {
        ArrayList<SimpleGizmoCollector.GizmoInstance> arrayList = new ArrayList<>(this.gizmos);
        this.gizmos.clear();
        return arrayList;
    }

    public List<SimpleGizmoCollector.GizmoInstance> getGizmos() {
        return this.gizmos;
    }

    public void addGizmos(Collection<SimpleGizmoCollector.GizmoInstance> collection) {
        this.gizmos.addAll(collection);
    }

    public void clear() {
        this.gizmos.clear();
    }

    public static class GizmoInstance implements GizmoProperties {
        private final Gizmo gizmo;
        private boolean isAlwaysOnTop;

        GizmoInstance(Gizmo gizmo) {
            this.gizmo = gizmo;
        }

        @Override
        public GizmoProperties setAlwaysOnTop() {
            this.isAlwaysOnTop = true;
            return this;
        }

        public boolean isAlwaysOnTop() {
            return this.isAlwaysOnTop;
        }

        public Gizmo gizmo() {
            return this.gizmo;
        }
    }
}

