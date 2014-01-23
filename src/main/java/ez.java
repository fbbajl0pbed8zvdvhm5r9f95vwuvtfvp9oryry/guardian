import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import javax.crypto.Cipher;

public class ez extends MessageToByteEncoder {
    private final ex a;

    public ez(Cipher var1) {
        this.a = new ex(var1);
    }

    protected void a(ChannelHandlerContext var1, ByteBuf var2, ByteBuf var3) {
        this.a.a(var2, var3);
    }
}

