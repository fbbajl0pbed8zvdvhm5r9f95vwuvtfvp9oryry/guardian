package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.network.ServerLoginNetworkHandler;

class class_2113 extends Thread {
    class_2113(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.field_8962 = var1;
    }

    @Override
    public void run() {
        GameProfile var1 = ServerLoginNetworkHandler.method_8173(this.field_8962);

        try {
            String var2 = new BigInteger(
                    NetworkEncryptionUtils.generateServerId(
                        ServerLoginNetworkHandler.method_8176(this.field_8962),
                        ServerLoginNetworkHandler.method_8178(this.field_8962).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.method_8180(this.field_8962)
                    )
                )
                .toString(16);
            ServerLoginNetworkHandler.method_8174(
                this.field_8962,
                ServerLoginNetworkHandler.method_8178(this.field_8962).getSessionService().hasJoinedServer(new GameProfile(null, var1.getName()), var2)
            );
            if (ServerLoginNetworkHandler.method_8173(this.field_8962) != null) {
                ServerLoginNetworkHandler.method_8181()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.method_8173(this.field_8962).getName()
                            + " is "
                            + ServerLoginNetworkHandler.method_8173(this.field_8962).getId()
                    );
                ServerLoginNetworkHandler.method_8175(this.field_8962, class_2114.READY_TO_ACCEPT);
            } else if (ServerLoginNetworkHandler.method_8178(this.field_8962).isSinglePlayer()) {
                ServerLoginNetworkHandler.method_8181().warn("Failed to verify username but will let them in anyway!");
                ServerLoginNetworkHandler.method_8174(this.field_8962, this.field_8962.toOfflineProfile(var1));
                ServerLoginNetworkHandler.method_8175(this.field_8962, class_2114.READY_TO_ACCEPT);
            } else {
                this.field_8962.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.method_8181()
                    .error("Username '" + ServerLoginNetworkHandler.method_8173(this.field_8962).getName() + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var3) {
            if (ServerLoginNetworkHandler.method_8178(this.field_8962).isSinglePlayer()) {
                ServerLoginNetworkHandler.method_8181().warn("Authentication servers are down but will let them in anyway!");
                ServerLoginNetworkHandler.method_8174(this.field_8962, this.field_8962.toOfflineProfile(var1));
                ServerLoginNetworkHandler.method_8175(this.field_8962, class_2114.READY_TO_ACCEPT);
            } else {
                this.field_8962.disconnect("Authentication servers are down. Please try again later, sorry!");
                ServerLoginNetworkHandler.method_8181().error("Couldn't verify username because servers are unavailable");
            }
        }
    }
}

