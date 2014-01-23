import com.google.common.base.Charsets;
import com.google.common.collect.Iterables;
import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.SimpleChannelInboundHandler;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bni extends SimpleChannelInboundHandler {
    bni(bnh var1) {
        this.a = var1;
    }

    @Override
    public void channelActive(ChannelHandlerContext var1) {
        super.channelActive(var1);
        ByteBuf var2 = Unpooled.buffer();
        var2.writeByte(254);
        var2.writeByte(1);
        var2.writeByte(250);
        char[] var3 = "MC|PingHost".toCharArray();
        var2.writeShort(var3.length);

        for (char var7 : var3) {
            var2.writeChar(var7);
        }

        var2.writeShort(7 + 2 * this.a.a.a().length());
        var2.writeByte(127);
        var3 = this.a.a.a().toCharArray();
        var2.writeShort(var3.length);

        for (char var12 : var3) {
            var2.writeChar(var12);
        }

        var2.writeInt(this.a.a.b());
        var1.channel().writeAndFlush(var2).addListener(ChannelFutureListener.CLOSE_ON_FAILURE);
    }

    protected void a(ChannelHandlerContext var1, ByteBuf var2) {
        short var3 = var2.readUnsignedByte();
        if (var3 == 255) {
            String var4 = new String(var2.readBytes(var2.readShort() * 2).array(), Charsets.UTF_16BE);
            String[] var5 = Iterables.toArray(bnf.d().split(var4), String.class);
            if ("§1".equals(var5[0])) {
                int var6 = py.a(var5[1], 0);
                String var7 = var5[2];
                String var8 = var5[3];
                int var9 = py.a(var5[4], -1);
                int var10 = py.a(var5[5], -1);
                this.a.b.f = -1;
                this.a.b.g = var7;
                this.a.b.d = var8;
                this.a.b.c = a.h + "" + var9 + "" + a.i + "/" + a.h + var10;
            }
        }

        var1.close();
    }

    @Override
    public void exceptionCaught(ChannelHandlerContext var1, Throwable var2) {
        var1.close();
    }
}

