package net.minecraft.server.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;

class ServerLoginNetworkHandler__15575233 extends Thread {
    ServerLoginNetworkHandler__15575233(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.f_55814992 = var1;
    }

    @Override
    public void run() {
        try {
            ServerLoginNetworkHandler.m_88782706(
                this.f_55814992,
                ServerLoginNetworkHandler.m_60634586(this.f_55814992)
                    .getSessionService()
                    .hasJoinedServer(
                        new GameProfile(null, ServerLoginNetworkHandler.m_48983840(this.f_55814992)), ServerLoginNetworkHandler.m_39628368(this.f_55814992)
                    )
            );
            if (ServerLoginNetworkHandler.m_48505465(this.f_55814992) != null) {
                ServerLoginNetworkHandler.m_21169763()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.m_48983840(this.f_55814992)
                            + " is "
                            + ServerLoginNetworkHandler.m_48505465(this.f_55814992).getId()
                    );
                ServerLoginNetworkHandler.m_44042324(this.f_55814992, true);
            } else {
                this.f_55814992.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.m_21169763()
                    .error("Username '" + ServerLoginNetworkHandler.m_48983840(this.f_55814992) + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var2) {
            this.f_55814992.disconnect("Authentication servers are down. Please try again later, sorry!");
            ServerLoginNetworkHandler.m_21169763().error("Couldn't verify username because servers are unavailable");
        }
    }
}

