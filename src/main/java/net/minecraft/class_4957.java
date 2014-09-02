package net.minecraft;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import net.minecraft.network.NetworkEncryptionUtils;
import net.minecraft.server.network.ServerLoginNetworkHandler;

class class_4957 extends Thread {
    class_4957(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.field_11782 = var1;
    }

    @Override
    public void run() {
        GameProfile var1 = ServerLoginNetworkHandler.method_8173(this.field_11782);

        try {
            String var2 = new BigInteger(
                    NetworkEncryptionUtils.generateServerId(
                        ServerLoginNetworkHandler.method_8176(this.field_11782),
                        ServerLoginNetworkHandler.method_8178(this.field_11782).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.method_8180(this.field_11782)
                    )
                )
                .toString(16);
            ServerLoginNetworkHandler.method_8174(
                this.field_11782,
                ServerLoginNetworkHandler.method_8178(this.field_11782).getSessionService().hasJoinedServer(new GameProfile(null, var1.getName()), var2)
            );
            if (ServerLoginNetworkHandler.method_8173(this.field_11782) != null) {
                ServerLoginNetworkHandler.method_8181()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.method_8173(this.field_11782).getName()
                            + " is "
                            + ServerLoginNetworkHandler.method_8173(this.field_11782).getId()
                    );
                ServerLoginNetworkHandler.method_8175(this.field_11782, class_2114.READY_TO_ACCEPT);
            } else if (ServerLoginNetworkHandler.method_8178(this.field_11782).isSinglePlayer()) {
                ServerLoginNetworkHandler.method_8181().warn("Failed to verify username but will let them in anyway!");
                ServerLoginNetworkHandler.method_8174(this.field_11782, this.field_11782.toOfflineProfile(var1));
                ServerLoginNetworkHandler.method_8175(this.field_11782, class_2114.READY_TO_ACCEPT);
            } else {
                this.field_11782.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.method_8181()
                    .error("Username '" + ServerLoginNetworkHandler.method_8173(this.field_11782).getName() + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var3) {
            if (ServerLoginNetworkHandler.method_8178(this.field_11782).isSinglePlayer()) {
                ServerLoginNetworkHandler.method_8181().warn("Authentication servers are down but will let them in anyway!");
                ServerLoginNetworkHandler.method_8174(this.field_11782, this.field_11782.toOfflineProfile(var1));
                ServerLoginNetworkHandler.method_8175(this.field_11782, class_2114.READY_TO_ACCEPT);
            } else {
                this.field_11782.disconnect("Authentication servers are down. Please try again later, sorry!");
                ServerLoginNetworkHandler.method_8181().error("Couldn't verify username because servers are unavailable");
            }
        }
    }
}

