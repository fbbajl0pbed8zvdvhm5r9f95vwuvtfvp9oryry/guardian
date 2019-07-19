package net.minecraft.world.inventory;

public abstract class DataSlot {
    private int prevValue;

    public static DataSlot forContainer(final ContainerData containerData, final int i) {
        return new DataSlot() {
            @Override
            public int get() {
                return containerData.get(i);
            }

            @Override
            public void set(int ix) {
                containerData.set(i, i);
            }
        };
    }

    public static DataSlot shared(final int[] is, final int i) {
        return new DataSlot() {
            @Override
            public int get() {
                return is[i];
            }

            @Override
            public void set(int ix) {
                is[i] = i;
            }
        };
    }

    public static DataSlot standalone() {
        return new DataSlot() {
            private int value;

            @Override
            public int get() {
                return this.value;
            }

            @Override
            public void set(int i) {
                this.value = i;
            }
        };
    }

    public abstract int get();

    public abstract void set(int i);

    public boolean checkAndClearUpdateFlag() {
        int i = this.get();
        boolean bl = i != this.prevValue;
        this.prevValue = i;
        return bl;
    }
}

