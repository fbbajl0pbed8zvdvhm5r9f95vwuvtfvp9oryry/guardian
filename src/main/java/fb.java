import io.netty.channel.ChannelFutureListener;
import io.netty.util.concurrent.GenericFutureListener;

class fb implements Runnable {
    fb(fa var1, ff var2, ff var3, gf var4, GenericFutureListener[] var5) {
        this.e = var1;
        this.a = var2;
        this.b = var3;
        this.c = var4;
        this.d = var5;
    }

    @Override
    public void run() {
        if (this.a != this.b) {
            this.e.a(this.a);
        }

        fa.a(this.e).writeAndFlush(this.c).addListeners(this.d).addListener(ChannelFutureListener.FIRE_EXCEPTION_ON_FAILURE);
    }
}

