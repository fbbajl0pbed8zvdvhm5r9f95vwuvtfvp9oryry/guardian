package net.minecraft.item.map;

public class MapIcon {
    private byte typeId;
    private byte x;
    private byte y;
    private byte rot;

    public MapIcon(byte var1, byte var2, byte var3, byte var4) {
        this.typeId = var1;
        this.x = var2;
        this.y = var3;
        this.rot = var4;
    }

    public MapIcon(MapIcon var1) {
        this.typeId = var1.typeId;
        this.x = var1.x;
        this.y = var1.y;
        this.rot = var1.rot;
    }

    public byte getTypeId() {
        return this.typeId;
    }

    public byte getX() {
        return this.x;
    }

    public byte getY() {
        return this.y;
    }

    public byte getRotation() {
        return this.rot;
    }

    @Override
    public boolean equals(Object var1) {
        if (this == var1) {
            return true;
        } else if (!(var1 instanceof MapIcon)) {
            return false;
        } else {
            MapIcon var2 = (MapIcon)var1;
            if (this.typeId != var2.typeId) {
                return false;
            } else if (this.rot != var2.rot) {
                return false;
            } else {
                return this.x != var2.x ? false : this.y == var2.y;
            }
        }
    }

    @Override
    public int hashCode() {
        int var1 = this.typeId;
        var1 = 31 * var1 + this.x;
        var1 = 31 * var1 + this.y;
        return 31 * var1 + this.rot;
    }
}

