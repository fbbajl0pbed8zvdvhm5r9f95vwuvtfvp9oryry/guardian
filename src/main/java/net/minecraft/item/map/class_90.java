package net.minecraft.item.map;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.Packet;
import net.minecraft.network.packet.s2c.play.MapUpdateS2CPacket;

public class class_90 {
    public final PlayerEntity playerEntity;
    private boolean field_4984;
    private int field_10250;
    private int field_10251;
    private int field_10252;
    private int field_10253;
    private int field_10254;
    public int field_4983;

    public class_90(MapState var1, PlayerEntity var2) {
        this.mapState = var1;
        this.field_4984 = true;
        this.field_10250 = 0;
        this.field_10251 = 0;
        this.field_10252 = 127;
        this.field_10253 = 127;
        this.playerEntity = var2;
    }

    public Packet method_9311(ItemStack var1) {
        if (this.field_4984) {
            this.field_4984 = false;
            return new MapUpdateS2CPacket(
                var1.getData(),
                this.mapState.scale,
                this.mapState.icons.values(),
                this.mapState.colors,
                this.field_10250,
                this.field_10251,
                this.field_10252 + 1 - this.field_10250,
                this.field_10253 + 1 - this.field_10251
            );
        } else {
            return this.field_10254++ % 5 == 0
                ? new MapUpdateS2CPacket(var1.getData(), this.mapState.scale, this.mapState.icons.values(), this.mapState.colors, 0, 0, 0, 0)
                : null;
        }
    }

    public void method_9310(int var1, int var2) {
        if (this.field_4984) {
            this.field_10250 = Math.min(this.field_10250, var1);
            this.field_10251 = Math.min(this.field_10251, var2);
            this.field_10252 = Math.max(this.field_10252, var1);
            this.field_10253 = Math.max(this.field_10253, var2);
        } else {
            this.field_4984 = true;
            this.field_10250 = var1;
            this.field_10251 = var2;
            this.field_10252 = var1;
            this.field_10253 = var2;
        }
    }
}

