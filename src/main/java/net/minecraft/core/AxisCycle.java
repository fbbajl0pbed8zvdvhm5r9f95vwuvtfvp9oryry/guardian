package net.minecraft.core;

public enum AxisCycle {
    NONE {
        public int cycle(int i, int j, int k, Direction.Axis axis) {
            return axis.choose(i, j, k);
        }

        public double cycle(double d, double e, double f, Direction.Axis axis) {
            return axis.choose(d, e, f);
        }

        public Direction.Axis cycle(Direction.Axis axis) {
            return axis;
        }

        public AxisCycle inverse() {
            return this;
        }
    },
    FORWARD {
        public int cycle(int i, int j, int k, Direction.Axis axis) {
            return axis.choose(k, i, j);
        }

        public double cycle(double d, double e, double f, Direction.Axis axis) {
            return axis.choose(f, d, e);
        }

        public Direction.Axis cycle(Direction.Axis axis) {
            return AXIS_VALUES[Math.floorMod(axis.ordinal() + 1, 3)];
        }

        public AxisCycle inverse() {
            return BACKWARD;
        }
    },
    BACKWARD {
        public int cycle(int i, int j, int k, Direction.Axis axis) {
            return axis.choose(j, k, i);
        }

        public double cycle(double d, double e, double f, Direction.Axis axis) {
            return axis.choose(e, f, d);
        }

        public Direction.Axis cycle(Direction.Axis axis) {
            return AXIS_VALUES[Math.floorMod(axis.ordinal() - 1, 3)];
        }

        public AxisCycle inverse() {
            return FORWARD;
        }
    };

    public static final Direction.Axis[] AXIS_VALUES = Direction.Axis.values();
    public static final AxisCycle[] VALUES = values();

    private AxisCycle() {
    }

    public abstract int cycle(int var1, int var2, int var3, Direction.Axis var4);

    public abstract double cycle(double var1, double var3, double var5, Direction.Axis var7);

    public abstract Direction.Axis cycle(Direction.Axis var1);

    public abstract AxisCycle inverse();

    public static AxisCycle between(Direction.Axis axis, Direction.Axis axis2) {
        return VALUES[Math.floorMod(axis2.ordinal() - axis.ordinal(), 3)];
    }
}

