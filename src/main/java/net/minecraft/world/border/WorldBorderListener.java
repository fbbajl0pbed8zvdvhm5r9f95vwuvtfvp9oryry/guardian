package net.minecraft.world.border;

public interface WorldBorderListener {
    void onSizeChanged(WorldBorder worldBorder, double d);

    void onSizeChanged(WorldBorder worldBorder, double d, double e, long l);

    void onCenterChanged(WorldBorder worldBorder, double d, double e);

    void onWarningTimeChanged(WorldBorder worldBorder, int i);

    void onWarningBlocksChanged(WorldBorder worldBorder, int i);

    void onDamagePerBlockChanged(WorldBorder worldBorder, double d);

    void onSafeZoneChanged(WorldBorder worldBorder, double d);

    class C_42757341 implements WorldBorderListener {
        private final WorldBorder f_04036784;

        public C_42757341(WorldBorder worldBorder) {
            this.f_04036784 = worldBorder;
        }

        @Override
        public void onSizeChanged(WorldBorder worldBorder, double d) {
            this.f_04036784.setSize(d);
        }

        @Override
        public void onSizeChanged(WorldBorder worldBorder, double d, double e, long l) {
            this.f_04036784.setSize(d, e, l);
        }

        @Override
        public void onCenterChanged(WorldBorder worldBorder, double d, double e) {
            this.f_04036784.setCenter(d, e);
        }

        @Override
        public void onWarningTimeChanged(WorldBorder worldBorder, int i) {
            this.f_04036784.setWarningTime(i);
        }

        @Override
        public void onWarningBlocksChanged(WorldBorder worldBorder, int i) {
            this.f_04036784.setWarningDistance(i);
        }

        @Override
        public void onDamagePerBlockChanged(WorldBorder worldBorder, double d) {
            this.f_04036784.setDamagePerBlock(d);
        }

        @Override
        public void onSafeZoneChanged(WorldBorder worldBorder, double d) {
            this.f_04036784.setSafeZone(d);
        }
    }
}

