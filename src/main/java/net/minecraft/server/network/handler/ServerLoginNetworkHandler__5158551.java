package net.minecraft.server.network.handler;

import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;
import net.minecraft.network.encryption.EncryptionUtils;

class ServerLoginNetworkHandler__5158551 extends Thread {
    ServerLoginNetworkHandler__5158551(ServerLoginNetworkHandler var1, String var2) {
        super(var2);
        this.f_6780322 = var1;
    }

    @Override
    public void run() {
        GameProfile var1 = ServerLoginNetworkHandler.m_2234362(this.f_6780322);

        try {
            String var2 = new BigInteger(
                    EncryptionUtils.digest(
                        ServerLoginNetworkHandler.m_8064719(this.f_6780322),
                        ServerLoginNetworkHandler.m_2811029(this.f_6780322).getKeyPair().getPublic(),
                        ServerLoginNetworkHandler.m_0910552(this.f_6780322)
                    )
                )
                .toString(16);
            ServerLoginNetworkHandler.m_0423103(
                this.f_6780322,
                ServerLoginNetworkHandler.m_2811029(this.f_6780322).getSessionService().hasJoinedServer(new GameProfile(null, var1.getName()), var2)
            );
            if (ServerLoginNetworkHandler.m_2234362(this.f_6780322) != null) {
                ServerLoginNetworkHandler.m_6703418()
                    .info(
                        "UUID of player "
                            + ServerLoginNetworkHandler.m_2234362(this.f_6780322).getName()
                            + " is "
                            + ServerLoginNetworkHandler.m_2234362(this.f_6780322).getId()
                    );
                ServerLoginNetworkHandler.m_4262078(this.f_6780322, ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT);
            } else if (ServerLoginNetworkHandler.m_2811029(this.f_6780322).isSingleplayer()) {
                ServerLoginNetworkHandler.m_6703418().warn("Failed to verify username but will let them in anyway!");
                ServerLoginNetworkHandler.m_0423103(this.f_6780322, this.f_6780322.createFakeProfile(var1));
                ServerLoginNetworkHandler.m_4262078(this.f_6780322, ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT);
            } else {
                this.f_6780322.disconnect("Failed to verify username!");
                ServerLoginNetworkHandler.m_6703418()
                    .error("Username '" + ServerLoginNetworkHandler.m_2234362(this.f_6780322).getName() + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var3) {
            if (ServerLoginNetworkHandler.m_2811029(this.f_6780322).isSingleplayer()) {
                ServerLoginNetworkHandler.m_6703418().warn("Authentication servers are down but will let them in anyway!");
                ServerLoginNetworkHandler.m_0423103(this.f_6780322, this.f_6780322.createFakeProfile(var1));
                ServerLoginNetworkHandler.m_4262078(this.f_6780322, ServerLoginNetworkHandler__Stage.READY_TO_ACCEPT);
            } else {
                this.f_6780322.disconnect("Authentication servers are down. Please try again later, sorry!");
                ServerLoginNetworkHandler.m_6703418().error("Couldn't verify username because servers are unavailable");
            }
        }
    }
}

