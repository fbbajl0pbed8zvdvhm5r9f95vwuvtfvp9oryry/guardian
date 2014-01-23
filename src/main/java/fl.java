import com.google.common.collect.BiMap;
import io.netty.buffer.ByteBuf;
import io.netty.channel.ChannelHandlerContext;
import io.netty.handler.codec.ByteToMessageDecoder;
import java.io.IOException;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

public class fl extends ByteToMessageDecoder {
    private static final Logger a = LogManager.getLogger();
    private static final Marker b = MarkerManager.getMarker("PACKET_RECEIVED", fa.b);

    @Override
    protected void decode(ChannelHandlerContext var1, ByteBuf var2, List var3) {
        if (var2.readableBytes() != 0) {
            fk var4 = new fk(var2);
            int var5 = var4.b();
            gf var6 = gf.a(var1.channel().<BiMap>attr(fa.d).get(), var5);
            if (var6 == null) {
                throw new IOException("Bad packet id " + var5);
            }

            var6.a(var4);
            if (var4.readableBytes() > 0) {
                throw new IOException(
                    "Packet "
                        + var1.channel().<ff>attr(fa.c).get().c()
                        + "/"
                        + var5
                        + " was larger than I expected, found "
                        + var4.readableBytes()
                        + " bytes extra whilst reading packet "
                        + var5
                );
            }

            var3.add(var6);
            if (a.isDebugEnabled()) {
                a.debug(b, " IN: [{}:{}] {}[{}]", var1.channel().attr(fa.c).get(), var5, var6.getClass().getName(), var6.b());
            }
        }
    }
}

