package net.minecraft.world.level.gameevent;

import net.minecraft.world.phys.Vec3;

public interface GameEventListenerRegistry {
    GameEventListenerRegistry NOOP = new GameEventListenerRegistry() {
        @Override
        public boolean isEmpty() {
            return true;
        }

        @Override
        public void register(GameEventListener listener) {
        }

        @Override
        public void unregister(GameEventListener listener) {
        }

        @Override
        public boolean visitInRangeListeners(GameEvent event, Vec3 pos, GameEvent.Context context, GameEventListenerRegistry.ListenerVisitor listenerVisitor) {
            return false;
        }
    };

    boolean isEmpty();

    void register(GameEventListener listener);

    void unregister(GameEventListener listener);

    boolean visitInRangeListeners(GameEvent event, Vec3 pos, GameEvent.Context context, GameEventListenerRegistry.ListenerVisitor listenerVisitor);

    @FunctionalInterface
    interface ListenerVisitor {
        void visit(GameEventListener listener, Vec3 pos);
    }
}

