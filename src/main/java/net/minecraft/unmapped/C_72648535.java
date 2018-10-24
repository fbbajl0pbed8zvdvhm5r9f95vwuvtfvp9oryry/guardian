package net.minecraft.unmapped;

import com.google.common.annotations.VisibleForTesting;
import com.google.common.collect.Maps;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.resource.Identifier;
import net.minecraft.server.MinecraftServer;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class C_72648535<C> {
    private static final Logger f_66649552 = LogManager.getLogger();
    public static final C_72648535<MinecraftServer> f_33345971 = new C_72648535<MinecraftServer>()
        .m_34241185(new C_60084261.C_89397548())
        .m_34241185(new C_56999940.C_03125584());
    private final Map<Identifier, C_62125707.C_80512730<C, ?>> f_81485264 = Maps.newHashMap();
    private final Map<Class<?>, C_62125707.C_80512730<C, ?>> f_49510985 = Maps.newHashMap();

    public C_72648535<C> m_34241185(C_62125707.C_80512730<C, ?> c_80512730) {
        this.f_81485264.put(c_80512730.m_34706928(), c_80512730);
        this.f_49510985.put(c_80512730.m_89603481(), c_80512730);
        return this;
    }

    private <T extends C_62125707<C>> C_62125707.C_80512730<C, T> m_62047762(Class<?> class_) {
        return (C_62125707.C_80512730<C, T>)this.f_49510985.get(class_);
    }

    public <T extends C_62125707<C>> NbtCompound m_06915215(T c_62125707) {
        C_62125707.C_80512730<C, T> c_80512730 = this.m_62047762(c_62125707.getClass());
        NbtCompound nbtCompound = new NbtCompound();
        c_80512730.m_64019713(nbtCompound, c_62125707);
        nbtCompound.putString("Type", c_80512730.m_34706928().toString());
        return nbtCompound;
    }

    @Nullable
    public C_62125707<C> m_91485090(NbtCompound nbtCompound) {
        Identifier identifier = Identifier.parse(nbtCompound.getString("Type"));
        C_62125707.C_80512730<C, ?> c_80512730 = this.f_81485264.get(identifier);
        if (c_80512730 == null) {
            f_66649552.error("Failed to deserialize timer callback: " + nbtCompound);
            return null;
        }

        try {
            return c_80512730.m_59889510(nbtCompound);
        } catch (Exception exception) {
            f_66649552.error("Failed to deserialize timer callback: " + nbtCompound, exception);
            return null;
        }
    }
}

