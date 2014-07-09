package net.minecraft.world.map;

import net.minecraft.entity.living.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.s2c.play.MapDataS2CPacket;

public class SavedMapData__Holder {
    public final PlayerEntity player;
    private boolean dirty;
    private int dirtyMinX;
    private int dirtyMinY;
    private int dirtyMaxX;
    private int dirtyMaxY;
    private int ticks;
    public int step;

    public SavedMapData__Holder(SavedMapData var1, PlayerEntity var2) {
        this.mapData = var1;
        this.dirty = true;
        this.dirtyMinX = 0;
        this.dirtyMinY = 0;
        this.dirtyMaxX = 127;
        this.dirtyMaxY = 127;
        this.player = var2;
    }

    public Packet createUpdatePacket(ItemStack var1) {
        if (this.dirty) {
            this.dirty = false;
            return new MapDataS2CPacket(
                var1.getMetadata(),
                this.mapData.scale,
                this.mapData.decorations.values(),
                this.mapData.colors,
                this.dirtyMinX,
                this.dirtyMinY,
                this.dirtyMaxX + 1 - this.dirtyMinX,
                this.dirtyMaxY + 1 - this.dirtyMinY
            );
        } else {
            return this.ticks++ % 5 == 0
                ? new MapDataS2CPacket(var1.getMetadata(), this.mapData.scale, this.mapData.decorations.values(), this.mapData.colors, 0, 0, 0, 0)
                : null;
        }
    }

    public void markDirty(int var1, int var2) {
        if (this.dirty) {
            this.dirtyMinX = Math.min(this.dirtyMinX, var1);
            this.dirtyMinY = Math.min(this.dirtyMinY, var2);
            this.dirtyMaxX = Math.max(this.dirtyMaxX, var1);
            this.dirtyMaxY = Math.max(this.dirtyMaxY, var2);
        } else {
            this.dirty = true;
            this.dirtyMinX = var1;
            this.dirtyMinY = var2;
            this.dirtyMaxX = var1;
            this.dirtyMaxY = var2;
        }
    }
}

