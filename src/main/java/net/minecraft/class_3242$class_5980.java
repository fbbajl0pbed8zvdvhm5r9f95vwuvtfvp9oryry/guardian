package net.minecraft;

import com.google.common.collect.Lists;
import io.netty.channel.ChannelHandlerContext;
import io.netty.channel.ChannelInboundHandlerAdapter;
import io.netty.util.HashedWheelTimer;
import io.netty.util.Timeout;
import io.netty.util.Timer;
import java.util.List;
import java.util.concurrent.TimeUnit;

class class_3242$class_5980 extends ChannelInboundHandlerAdapter {
    private static final Timer field_29772 = new HashedWheelTimer();
    private final int field_29773;
    private final int field_29774;
    private final List<class_3242$class_5980.class_5981> field_29775 = Lists.newArrayList();

    public class_3242$class_5980(int i, int j) {
        this.field_29773 = i;
        this.field_29774 = j;
    }

    @Override
    public void channelRead(ChannelHandlerContext channelHandlerContext, Object object) {
        this.method_34880(channelHandlerContext, object);
    }

    private void method_34880(ChannelHandlerContext channelHandlerContext, Object object) {
        int i = this.field_29773 + (int)(Math.random() * this.field_29774);
        this.field_29775.add(new class_3242$class_5980.class_5981(channelHandlerContext, object));
        field_29772.newTimeout(this::method_34881, i, TimeUnit.MILLISECONDS);
    }

    private void method_34881(Timeout timeout) {
        class_3242$class_5980.class_5981 lvt2 = this.field_29775.remove(0);
        lvt2.field_29776.fireChannelRead(lvt2.field_29777);
    }

    static class class_5981 {
        public final ChannelHandlerContext field_29776;
        public final Object field_29777;

        public class_5981(ChannelHandlerContext channelHandlerContext, Object object) {
            this.field_29776 = channelHandlerContext;
            this.field_29777 = object;
        }
    }
}

