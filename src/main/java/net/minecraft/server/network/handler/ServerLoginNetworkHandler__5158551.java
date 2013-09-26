package net.minecraft.server.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;

class ServerLoginNetworkHandler__5158551 extends Thread {
    ServerLoginNetworkHandler__5158551(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.f_6780322 = var1;
    }

    @Override
    public void run() {
        try {
            ServerLoginNetworkHandler.m_0423103(
                this.f_6780322,
                ServerLoginNetworkHandler.m_2811029(this.f_6780322)
                    .getSessionService()
                    .hasJoinedServer(
                        new GameProfile(null, ServerLoginNetworkHandler.m_9756412(this.f_6780322)), ServerLoginNetworkHandler.m_8064719(this.f_6780322)
                    )
            );
            if (ServerLoginNetworkHandler.m_2234362(this.f_6780322) != null) {
                ServerLoginNetworkHandler.m_6703418()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.m_9756412(this.f_6780322)
                            + " is "
                            + ServerLoginNetworkHandler.m_2234362(this.f_6780322).getId()
                    );
                ServerLoginNetworkHandler.m_8496951(this.f_6780322, true);
            } else {
                this.f_6780322.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.m_6703418()
                    .error("Username '" + ServerLoginNetworkHandler.m_9756412(this.f_6780322) + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var2) {
            this.f_6780322.disconnect("Authentication servers are down. Please try again later, sorry!");
            ServerLoginNetworkHandler.m_6703418().error("Couldn't verify username because servers are unavailable");
        }
    }
}

