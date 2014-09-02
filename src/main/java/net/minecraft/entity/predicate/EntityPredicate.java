package net.minecraft.entity.predicate;

import com.google.common.base.Predicate;
import net.minecraft.class_4980;
import net.minecraft.class_4981;
import net.minecraft.class_4982;
import net.minecraft.class_4983;

public final class EntityPredicate {
    /**
     * Tests if an entity is valid.
     * 
     * <p>An entity is valid when the entity is alive.
     * 
     * @see net.minecraft.entity.Entity#isAlive()
     */
    public static final Predicate VALID_ENTITY = new class_4980();
    /**
     * Tests if an entity is not mounted.
     * 
     * <p>An entity is not mounted when:
     * 
     * <ul><li>The entity is alive
     * <li>The entity has no passengers
     * <li>The entity is not in a vehicle
     * </ul>
     */
    public static final Predicate NOT_MOUNTED = new class_4981();
    /**
     * Tests if an entity has a valid inventory.
     * 
     * <p>An entity has a valid inventory when:
     * 
     * <ul><li>The entity is alive
     * <li>The entity implements {@link net.minecraft.inventory.Inventory}
     * </ul>
     * 
     * @see net.minecraft.entity.vehicle.StorageMinecartEntity
     */
    public static final Predicate VALID_INVENTORY = new class_4982();
    public static final Predicate EXCEPT_SPECTATOR = new class_4983();
}

