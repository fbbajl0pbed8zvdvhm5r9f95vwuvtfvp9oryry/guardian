package net.minecraft.world.entity.livingblock.movement;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;

public interface MovementData {
    MovementData EMPTY = new MovementData() {};
    StreamCodec<ByteBuf, MovementData> STREAM_CODEC = new StreamCodec<ByteBuf, MovementData>() {
        public MovementData decode(final ByteBuf input) {
            byte type = input.readByte();

            return switch (type) {
                case 1 -> (BouncingMovement.Data)BouncingMovement.Data.STREAM_CODEC.decode(input);
                case 2 -> (RollingMovement.Data)RollingMovement.Data.STREAM_CODEC.decode(input);
                case 3 -> (FloatingMovement.Data)FloatingMovement.Data.STREAM_CODEC.decode(input);
                default -> MovementData.EMPTY;
            };
        }

        public void encode(final ByteBuf output, final MovementData value) {
            int type = switch (value) {
                case BouncingMovement.Data var11 -> 1;
                case RollingMovement.Data var12 -> 2;
                case FloatingMovement.Data var13 -> 3;
                default -> 0;
            };
            output.writeByte(type);
            switch (value) {
                case BouncingMovement.Data data:
                    BouncingMovement.Data.STREAM_CODEC.encode(output, data);
                    break;
                case RollingMovement.Data data:
                    RollingMovement.Data.STREAM_CODEC.encode(output, data);
                    break;
                case FloatingMovement.Data data:
                    FloatingMovement.Data.STREAM_CODEC.encode(output, data);
                    break;
                default:
            }
        }
    };
}

