package net.minecraft;

import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.entity.boss.BossBar;
import net.minecraft.network.PacketByteBuf;

class class_2629$class_5887 implements class_2629$class_5882 {
    private final BossBar.Color field_29120;
    private final BossBar.Style field_29121;

    private class_2629$class_5887(BossBar.Color color, BossBar.Style style) {
        this.field_29120 = color;
        this.field_29121 = style;
    }

    private class_2629$class_5887(PacketByteBuf packetByteBuf) {
        this.field_29120 = packetByteBuf.readEnumConstant(BossBar.Color.class);
        this.field_29121 = packetByteBuf.readEnumConstant(BossBar.Style.class);
    }

    @Override
    public class_2629$class_5883 method_34105() {
        return class_2629$class_5883.field_29111;
    }

    @Environment(EnvType.CLIENT)
    @Override
    public void method_34106(UUID uUID, class_2629$class_5881 lvt2) {
        lvt2.method_34101(uUID, this.field_29120, this.field_29121);
    }

    @Override
    public void method_34107(PacketByteBuf packetByteBuf) {
        packetByteBuf.writeEnumConstant(this.field_29120);
        packetByteBuf.writeEnumConstant(this.field_29121);
    }
}

