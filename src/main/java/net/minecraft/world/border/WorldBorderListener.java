package net.minecraft.world.border;

public interface WorldBorderListener {
    void onSizeChanged(WorldBorder worldBorder, double d);

    void onSizeChanged(WorldBorder worldBorder, double d, double e, long l);

    void onCenterChanged(WorldBorder worldBorder, double d, double e);

    void onWarningTimeChanged(WorldBorder worldBorder, int i);

    void onWarningBlocksChanged(WorldBorder worldBorder, int i);

    void onDamagePerBlockChanged(WorldBorder worldBorder, double d);

    void onSafeZoneChanged(WorldBorder worldBorder, double d);

    class C_3615385 implements WorldBorderListener {
        private final WorldBorder f_2794439;

        public C_3615385(WorldBorder worldBorder) {
            this.f_2794439 = worldBorder;
        }

        @Override
        public void onSizeChanged(WorldBorder worldBorder, double d) {
            this.f_2794439.setSize(d);
        }

        @Override
        public void onSizeChanged(WorldBorder worldBorder, double d, double e, long l) {
            this.f_2794439.setSize(d, e, l);
        }

        @Override
        public void onCenterChanged(WorldBorder worldBorder, double d, double e) {
            this.f_2794439.setCenter(d, e);
        }

        @Override
        public void onWarningTimeChanged(WorldBorder worldBorder, int i) {
            this.f_2794439.setWarningTime(i);
        }

        @Override
        public void onWarningBlocksChanged(WorldBorder worldBorder, int i) {
            this.f_2794439.setWarningDistance(i);
        }

        @Override
        public void onDamagePerBlockChanged(WorldBorder worldBorder, double d) {
            this.f_2794439.setDamagePerBlock(d);
        }

        @Override
        public void onSafeZoneChanged(WorldBorder worldBorder, double d) {
            this.f_2794439.setSafeZone(d);
        }
    }
}

