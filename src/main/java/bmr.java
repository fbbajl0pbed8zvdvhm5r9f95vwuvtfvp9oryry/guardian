import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;
import javax.crypto.SecretKey;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
class bmr implements GenericFutureListener {
    bmr(bmq var1, SecretKey var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        bmq.a(this.b).a(this.a);
    }
}

