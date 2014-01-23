import com.google.common.collect.BiMap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.MessageToByteEncoder;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class fm extends MessageToByteEncoder {
    private static final Logger a = LogManager.getLogger();
    private static final Marker b = MarkerManager.getMarker("PACKET_SENT", fa.b);

    protected void a(ChannelHandlerContext var1, gf var2, ByteBuf var3) {
        Integer var4 = (Integer)var1.channel().<BiMap>attr(fa.e).get().inverse().get(var2.getClass());
        if (a.isDebugEnabled()) {
            a.debug(b, "OUT: [{}:{}] {}[{}]", var1.channel().attr(fa.c).get(), var4, var2.getClass().getName(), var2.b());
        }

        if (var4 == null) {
            throw new IOException("Can't serialize unregistered packet");
        }

        fk var5 = new fk(var3);
        var5.b(var4);
        var2.b(var5);
    }
}

