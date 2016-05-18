package net.minecraft.entity;

import net.minecraft.world.World;

public interface EntityType {
    Entity create(World world);

    class Simple implements EntityType {
        private final Class<? extends Entity> type;

        public Simple(Class<? extends Entity> class_) {
            this.type = class_;
        }

        @Override
        public Entity create(World world) {
            try {
                return this.type.getConstructor(World.class).newInstance(world);
            } catch (Exception exception) {
                exception.printStackTrace();
                return null;
            }
        }
    }
}

