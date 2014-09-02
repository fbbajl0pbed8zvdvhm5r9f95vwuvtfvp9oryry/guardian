package net.minecraft.util.registry;

import com.google.common.collect.Maps;
import java.util.Collections;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import org.apache.commons.lang3.Validate;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class MutableRegistry implements Registry {
    private static final Logger LOGGER = LogManager.getLogger();
    protected final Map map = this.createMap();

    protected Map createMap() {
        return Maps.newHashMap();
    }

    @Override
    public Object get(Object var1) {
        return this.map.get(var1);
    }

    @Override
    public void put(Object var1, Object var2) {
        Validate.notNull(var1);
        Validate.notNull(var2);
        if (this.map.containsKey(var1)) {
            LOGGER.debug("Adding duplicate key '" + var1 + "' to registry");
        }

        this.map.put(var1, var2);
    }

    public Set keySet() {
        return Collections.unmodifiableSet(this.map.keySet());
    }

    public boolean containsKey(Object var1) {
        return this.map.containsKey(var1);
    }

    @Override
    public Iterator iterator() {
        return this.map.values().iterator();
    }
}

