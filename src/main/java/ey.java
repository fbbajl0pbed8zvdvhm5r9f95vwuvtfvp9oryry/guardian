import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToMessageDecoder;
import java.util.List;
import javax.crypto.Cipher;

public class ey extends MessageToMessageDecoder {
    private final ex a;

    public ey(Cipher var1) {
        this.a = new ex(var1);
    }

    protected void a(ChannelHandlerContext var1, ByteBuf var2, List var3) {
        var3.add(this.a.a(var1, var2));
    }
}

