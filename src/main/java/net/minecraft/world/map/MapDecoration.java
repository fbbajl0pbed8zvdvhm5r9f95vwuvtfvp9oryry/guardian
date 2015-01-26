package net.minecraft.world.map;

public class MapDecoration {
    private byte type;
    private byte x;
    private byte y;
    private byte rotation;

    public MapDecoration(byte b, byte c, byte d, byte e) {
        this.type = b;
        this.x = c;
        this.y = d;
        this.rotation = e;
    }

    public MapDecoration(MapDecoration mapDecoration) {
        this.type = mapDecoration.type;
        this.x = mapDecoration.x;
        this.y = mapDecoration.y;
        this.rotation = mapDecoration.rotation;
    }

    public byte getType() {
        return this.type;
    }

    public byte getX() {
        return this.x;
    }

    public byte getY() {
        return this.y;
    }

    public byte getRotation() {
        return this.rotation;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        } else if (!(object instanceof MapDecoration)) {
            return false;
        } else {
            MapDecoration mapDecoration = (MapDecoration)object;
            if (this.type != mapDecoration.type) {
                return false;
            } else if (this.rotation != mapDecoration.rotation) {
                return false;
            } else {
                return this.x != mapDecoration.x ? false : this.y == mapDecoration.y;
            }
        }
    }

    @Override
    public int hashCode() {
        int i = this.type;
        i = 31 * i + this.x;
        i = 31 * i + this.y;
        return 31 * i + this.rotation;
    }
}

