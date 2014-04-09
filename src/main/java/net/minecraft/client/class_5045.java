package net.minecraft.client;

import java.net.InetAddress;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkState;
import net.minecraft.network.ServerAddress;
import net.minecraft.network.packet.c2s.handshake.HandshakeC2SPacket;
import net.minecraft.network.packet.c2s.query.QueryRequestC2SPacket;
import net.minecraft.text.LiteralText;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Environment(EnvType.CLIENT)
public class class_5045 {
    private static final Logger field_22783 = LogManager.getLogger();
    private final List field_22784 = Collections.synchronizedList(new ArrayList());

    public void method_22225(class_5067 var1) {
        if (var1.field_22857 != null && !var1.field_22857.startsWith("0.0.0.0") && !var1.field_22857.isEmpty()) {
            ServerAddress var2 = ServerAddress.parse(var1.field_22857);
            ClientConnection var3 = ClientConnection.connect(InetAddress.getByName(var2.getAddress()), var2.getPort());
            this.field_22784.add(var3);
            var3.setPacketListener(new class_1938(this, var1, var3));

            try {
                var3.send(new HandshakeC2SPacket(5, var2.getAddress(), var2.getPort(), NetworkState.STATUS));
                var3.send(new QueryRequestC2SPacket());
            } catch (Throwable var5) {
                field_22783.error(var5);
            }
        }
    }

    public void method_22226() {
        synchronized (this.field_22784) {
            Iterator var2 = this.field_22784.iterator();

            while (var2.hasNext()) {
                ClientConnection var3 = (ClientConnection)var2.next();
                if (var3.isOpen()) {
                    var2.remove();
                    var3.disconnect(new LiteralText("Cancelled"));
                }
            }
        }
    }
}

