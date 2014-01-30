package net.minecraft.client.network;

import com.google.common.base.Charsets;
import com.google.common.collect.Iterables;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.text.Formatting;
import net.minecraft.util.math.MathHelper;

@Environment(EnvType.CLIENT)
class MultiplayerServerListPinger__14188739__47393468 extends SimpleChannelInboundHandler {
    MultiplayerServerListPinger__14188739__47393468(MultiplayerServerListPinger__14188739 var1) {
        this.channelInitializer = var1;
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

            var2.writeShort(7 + 2 * this.channelInitializer.serverAddress.getAddress().length());
            var2.writeByte(127);
            var3 = this.channelInitializer.serverAddress.getAddress().toCharArray();
            var2.writeShort(var3.length);

            for (char var15 : var3) {
                var2.writeChar(var15);
            }

            var2.writeInt(this.channelInitializer.serverAddress.getPort());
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
                this.channelInitializer.serverListEntry.protocol = -1;
                this.channelInitializer.serverListEntry.version = var7;
                this.channelInitializer.serverListEntry.motd = var8;
                this.channelInitializer.serverListEntry.status = Formatting.GRAY + "" + var9 + "" + Formatting.DARK_GRAY + "/" + Formatting.GRAY + var10;
            }
        }

        var1.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        var1.close();
    }
}

