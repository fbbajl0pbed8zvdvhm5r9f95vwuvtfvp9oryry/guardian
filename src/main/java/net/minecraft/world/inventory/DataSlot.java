package net.minecraft.world.inventory;

public abstract class DataSlot {
    private int prevValue;

    public static DataSlot forContainer(final ContainerData containerData, final int i) {
        return new DataSlot() {
            public int get() {
                return containerData.get(i);
            }

            public void set(int ix) {
                containerData.set(i, ix);
            }
        };
    }

    public static DataSlot shared(final int[] is, final int i) {
        return new DataSlot() {
            public int get() {
                return is[i];
            }

            public void set(int ix) {
                is[i] = ix;
            }
        };
    }

    public static DataSlot standalone() {
        return new DataSlot() {
            private int value;

            public int get() {
                return this.value;
            }

            public void set(int i) {
                this.value = i;
            }
        };
    }

    public abstract int get();

    public abstract void set(int var1);

    public boolean checkAndClearUpdateFlag() {
        int i = this.get();
        boolean bl = i != this.prevValue;
        this.prevValue = i;
        return bl;
    }
}

