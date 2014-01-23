import com.mojang.authlib.GameProfile;
import com.mojang.authlib.exceptions.AuthenticationUnavailableException;
import java.math.BigInteger;

class oh extends Thread {
    oh(og var1, String var2) {
        super(var2);
        this.a = var1;
    }

    @Override
    public void run() {
        try {
            String var1 = new BigInteger(pk.a(og.a(this.a), og.b(this.a).J().getPublic(), og.c(this.a))).toString(16);
            og.a(this.a, og.b(this.a).at().hasJoinedServer(new GameProfile(null, og.d(this.a).getName()), var1));
            if (og.d(this.a) != null) {
                og.e().info("UUID of player " + og.d(this.a).getName() + " is " + og.d(this.a).getId());
                og.a(this.a, oi.d);
            } else {
                this.a.a("Failed to verify username!");
                og.e().error("Username '" + og.d(this.a).getName() + "' tried to join with an invalid session");
            }
        } catch (AuthenticationUnavailableException var2) {
            this.a.a("Authentication servers are down. Please try again later, sorry!");
            og.e().error("Couldn't verify username because servers are unavailable");
        }
    }
}

