package net.minecraft.network.handler;

import io.netty.handler.codec.EncoderException;
import net.minecraft.class_10942;
import net.minecraft.class_9136$class_10944;

public class PacketEncoderException extends EncoderException implements class_10942, class_9136$class_10944 {
    public PacketEncoderException(String string) {
        super(string);
    }

    public PacketEncoderException(Throwable cause) {
        super(cause);
    }
}

