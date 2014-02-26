package net.minecraft.client;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterables;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.network.MultiplayerServerListPinger;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class class_1851 extends SimpleChannelInboundHandler {
    class_1851(class_1850 var1) {
        this.field_7945 = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        ByteBuf var2 = Unpooled.buffer();

        try {
            var2.writeByte(254);
            var2.writeByte(1);
            var2.writeByte(250);
            char[] var3 = "MC|PingHost".toCharArray();
            var2.writeShort(var3.length);

            for (char var7 : var3) {
                var2.writeChar(var7);
            }

            var2.writeShort(7 + 2 * this.field_7945.field_7942.getAddress().length());
            var2.writeByte(127);
            var3 = this.field_7945.field_7942.getAddress().toCharArray();
            var2.writeShort(var3.length);

            for (char var15 : var3) {
                var2.writeChar(var15);
            }

            var2.writeInt(this.field_7945.field_7942.getPort());
            var1.channel().writeAndFlush(var2).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
        } finally {
            var2.release();
        }
    }

    protected void channelRead0(ChannelHandlerContext var1, ByteBuf var2) {
        short var3 = var2.readUnsignedByte();
        if (var3 == 255) {
            String var4 = new String(var2.readBytes(var2.readShort() * 2).array(), Charsets.UTF_16BE);
            String[] var5 = Iterables.toArray(MultiplayerServerListPinger.getZeroSplitter().split(var4), String.class);
            if ("§1".equals(var5[0])) {
                int var6 = MathHelper.parseInt(var5[1], 0);
                String var7 = var5[2];
                String var8 = var5[3];
                int var9 = MathHelper.parseInt(var5[4], -1);
                int var10 = MathHelper.parseInt(var5[5], -1);
                this.field_7945.field_7943.protocolVersion = -1;
                this.field_7945.field_7943.version = var7;
                this.field_7945.field_7943.label = var8;
                this.field_7945.field_7943.playerCountLabel = Formatting.GRAY + "" + var9 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var10;
            }
        }

        var1.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        var1.close();
    }
}

