package net.minecraft.block;

enum RedstoneWireBlock__ConnectionSide {
    UP,
    SIDE,
    NONE;

    // $VF: Unable to simplify switch on enum
    // Please report this to the Vineflower issue tracker, at https://github.com/Vineflower/vineflower/issues with a copy of the class file (if you have the rights to distribute it!)
    @Override
    public String toString() {
        switch (this) {
            case UP:
                return "up";
            case SIDE:
                return "side";
            case NONE:
                return "none";
            default:
                return super.toString();
        }
    }
}

