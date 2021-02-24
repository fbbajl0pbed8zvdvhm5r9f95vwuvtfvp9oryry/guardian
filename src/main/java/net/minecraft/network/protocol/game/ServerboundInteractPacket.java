package net.minecraft.network.protocol.game;

import java.util.function.Function;
import javax.annotation.Nullable;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.Packet;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

public class ServerboundInteractPacket implements Packet<ServerGamePacketListener> {
    private final int entityId;
    private final Action action;
    private final boolean usingSecondaryAction;
    private static final Action ATTACK_ACTION = new Action() {
        public ActionType getType() {
            return ServerboundInteractPacket.ActionType.ATTACK;
        }

        public void dispatch(Handler handler) {
            handler.onAttack();
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
        }
    };

    @Environment(EnvType.CLIENT)
    private ServerboundInteractPacket(int i, boolean bl, Action action) {
        this.entityId = i;
        this.action = action;
        this.usingSecondaryAction = bl;
    }

    @Environment(EnvType.CLIENT)
    public static ServerboundInteractPacket createAttackPacket(Entity entity, boolean bl) {
        return new ServerboundInteractPacket(entity.getId(), bl, ATTACK_ACTION);
    }

    @Environment(EnvType.CLIENT)
    public static ServerboundInteractPacket createInteractionPacket(Entity entity, boolean bl, InteractionHand interactionHand) {
        return new ServerboundInteractPacket(entity.getId(), bl, new InteractionAction(interactionHand));
    }

    @Environment(EnvType.CLIENT)
    public static ServerboundInteractPacket createInteractionPacket(Entity entity, boolean bl, InteractionHand interactionHand, Vec3 vec3) {
        return new ServerboundInteractPacket(entity.getId(), bl, new InteractionAtLocationAction(interactionHand, vec3));
    }

    public ServerboundInteractPacket(FriendlyByteBuf friendlyByteBuf) {
        this.entityId = friendlyByteBuf.readVarInt();
        ActionType actionType = (ActionType)friendlyByteBuf.readEnum(ActionType.class);
        this.action = (Action)actionType.reader.apply(friendlyByteBuf);
        this.usingSecondaryAction = friendlyByteBuf.readBoolean();
    }

    public void write(FriendlyByteBuf friendlyByteBuf) {
        friendlyByteBuf.writeVarInt(this.entityId);
        friendlyByteBuf.writeEnum(this.action.getType());
        this.action.write(friendlyByteBuf);
        friendlyByteBuf.writeBoolean(this.usingSecondaryAction);
    }

    public void handle(ServerGamePacketListener serverGamePacketListener) {
        serverGamePacketListener.handleInteract(this);
    }

    @Nullable
    public Entity getTarget(ServerLevel serverLevel) {
        return serverLevel.getEntityOrPart(this.entityId);
    }

    public boolean isUsingSecondaryAction() {
        return this.usingSecondaryAction;
    }

    public void dispatch(Handler handler) {
        this.action.dispatch(handler);
    }

    static class InteractionAtLocationAction implements Action {
        private final InteractionHand hand;
        private final Vec3 location;

        @Environment(EnvType.CLIENT)
        private InteractionAtLocationAction(InteractionHand interactionHand, Vec3 vec3) {
            this.hand = interactionHand;
            this.location = vec3;
        }

        private InteractionAtLocationAction(FriendlyByteBuf friendlyByteBuf) {
            this.location = new Vec3((double)friendlyByteBuf.readFloat(), (double)friendlyByteBuf.readFloat(), (double)friendlyByteBuf.readFloat());
            this.hand = (InteractionHand)friendlyByteBuf.readEnum(InteractionHand.class);
        }

        public ActionType getType() {
            return ServerboundInteractPacket.ActionType.INTERACT_AT;
        }

        public void dispatch(Handler handler) {
            handler.onInteraction(this.hand, this.location);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeFloat((float)this.location.x);
            friendlyByteBuf.writeFloat((float)this.location.y);
            friendlyByteBuf.writeFloat((float)this.location.z);
            friendlyByteBuf.writeEnum(this.hand);
        }
    }

    static class InteractionAction implements Action {
        private final InteractionHand hand;

        @Environment(EnvType.CLIENT)
        private InteractionAction(InteractionHand interactionHand) {
            this.hand = interactionHand;
        }

        private InteractionAction(FriendlyByteBuf friendlyByteBuf) {
            this.hand = (InteractionHand)friendlyByteBuf.readEnum(InteractionHand.class);
        }

        public ActionType getType() {
            return ServerboundInteractPacket.ActionType.INTERACT;
        }

        public void dispatch(Handler handler) {
            handler.onInteraction(this.hand);
        }

        public void write(FriendlyByteBuf friendlyByteBuf) {
            friendlyByteBuf.writeEnum(this.hand);
        }
    }

    interface Action {
        ActionType getType();

        void dispatch(Handler var1);

        void write(FriendlyByteBuf var1);
    }

    public interface Handler {
        void onInteraction(InteractionHand var1);

        void onInteraction(InteractionHand var1, Vec3 var2);

        void onAttack();
    }

    static enum ActionType {
        INTERACT((friendlyByteBuf) -> {
            return new InteractionAction(friendlyByteBuf);
        }),
        ATTACK((friendlyByteBuf) -> {
            return ServerboundInteractPacket.ATTACK_ACTION;
        }),
        INTERACT_AT((friendlyByteBuf) -> {
            return new InteractionAtLocationAction(friendlyByteBuf);
        });

        private final Function<FriendlyByteBuf, Action> reader;

        private ActionType(Function function) {
            this.reader = function;
        }
    }
}

