import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

class ob implements GenericFutureListener {
    ob(oa var1, gc var2) {
        this.b = var1;
        this.a = var2;
    }

    @Override
    public void operationComplete(Future var1) {
        this.b.a.a(this.a);
    }
}

