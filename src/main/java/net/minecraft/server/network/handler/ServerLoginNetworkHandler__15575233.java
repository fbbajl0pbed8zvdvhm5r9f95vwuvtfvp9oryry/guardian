package net.minecraft.server.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import net.minecraft.network.encryption.EncryptionUtils;

class ServerLoginNetworkHandler__15575233 extends Thread {
    ServerLoginNetworkHandler__15575233(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.f_55814992 = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = new BigInteger(
                    EncryptionUtils.digest(
                        ServerLoginNetworkHandler.m_39628368(this.f_55814992),
                        ServerLoginNetworkHandler.m_60634586(this.f_55814992).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.m_27725182(this.f_55814992)
                    )
                )
                .toString(16);
            ServerLoginNetworkHandler.m_88782706(
                this.f_55814992,
                ServerLoginNetworkHandler.m_60634586(this.f_55814992)
                    .getSessionService()
                    .hasJoinedServer(new GameProfile(null, ServerLoginNetworkHandler.m_48505465(this.f_55814992).getName()), var1)
            );
            if (ServerLoginNetworkHandler.m_48505465(this.f_55814992) != null) {
                ServerLoginNetworkHandler.m_21169763()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.m_48505465(this.f_55814992).getName()
                            + " is "
                            + ServerLoginNetworkHandler.m_48505465(this.f_55814992).getId()
                    );
                ServerLoginNetworkHandler.m_19346736(this.f_55814992, ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT);
            } else {
                this.f_55814992.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.m_21169763()
                    .error("Username '" + ServerLoginNetworkHandler.m_48505465(this.f_55814992).getName() + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var2) {
            this.f_55814992.disconnect("Authentication servers are down. Please try again later, sorry!");
            ServerLoginNetworkHandler.m_21169763().error("Couldn't verify username because servers are unavailable");
        }
    }
}

