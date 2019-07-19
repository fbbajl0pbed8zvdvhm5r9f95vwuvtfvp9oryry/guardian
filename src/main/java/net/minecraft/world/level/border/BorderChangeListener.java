package net.minecraft.world.level.border;

public interface BorderChangeListener {
    void onBorderSizeSet(WorldBorder var1, double var2);

    void onBorderSizeLerping(WorldBorder var1, double var2, double var4, long var6);

    void onBorderCenterSet(WorldBorder var1, double var2, double var4);

    void onBorderSetWarningTime(WorldBorder var1, int var2);

    void onBorderSetWarningBlocks(WorldBorder var1, int var2);

    void onBorderSetDamagePerBlock(WorldBorder var1, double var2);

    void onBorderSetDamageSafeZOne(WorldBorder var1, double var2);

    public static class DelegateBorderChangeListener implements BorderChangeListener {
        private final WorldBorder worldBorder;

        public DelegateBorderChangeListener(WorldBorder worldBorder) {
            this.worldBorder = worldBorder;
        }

        public void onBorderSizeSet(WorldBorder worldBorder, double d) {
            this.worldBorder.setSize(d);
        }

        public void onBorderSizeLerping(WorldBorder worldBorder, double d, double e, long l) {
            this.worldBorder.lerpSizeBetween(d, e, l);
        }

        public void onBorderCenterSet(WorldBorder worldBorder, double d, double e) {
            this.worldBorder.setCenter(d, e);
        }

        public void onBorderSetWarningTime(WorldBorder worldBorder, int i) {
            this.worldBorder.setWarningTime(i);
        }

        public void onBorderSetWarningBlocks(WorldBorder worldBorder, int i) {
            this.worldBorder.setWarningBlocks(i);
        }

        public void onBorderSetDamagePerBlock(WorldBorder worldBorder, double d) {
            this.worldBorder.setDamagePerBlock(d);
        }

        public void onBorderSetDamageSafeZOne(WorldBorder worldBorder, double d) {
            this.worldBorder.setDamageSafeZone(d);
        }
    }
}

