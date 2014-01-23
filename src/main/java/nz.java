import io.netty.util.concurrent.Future;
import io.netty.util.concurrent.GenericFutureListener;

class nz implements GenericFutureListener {
    nz(nv var1, fa var2, gc var3) {
        this.c = var1;
        this.a = var2;
        this.b = var3;
    }

    @Override
    public void operationComplete(Future var1) {
        this.a.a(this.b);
    }
}

