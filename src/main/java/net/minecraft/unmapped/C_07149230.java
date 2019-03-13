package net.minecraft.unmapped;

import com.mojang.datafixers.util.Pair;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.entity.living.LivingEntity;
import net.minecraft.server.world.ServerWorld;

public class C_07149230<E extends LivingEntity> extends C_87953623<E> {
    private final Set<Pair<C_72847347<?>, C_10635490>> f_26804358;
    private final Set<C_72847347<?>> f_77537848;
    private final C_07149230.C_61213305 f_51271172;
    private final C_07149230.C_38821694 f_01347022;
    private final C_99486433<C_87953623<? super E>> f_68492065 = new C_99486433<>();

    public C_07149230(
        Set<Pair<C_72847347<?>, C_10635490>> set,
        Set<C_72847347<?>> set2,
        C_07149230.C_61213305 c_61213305,
        C_07149230.C_38821694 c_38821694,
        List<Pair<C_87953623<? super E>, Integer>> list
    ) {
        this.f_26804358 = set;
        this.f_77537848 = set2;
        this.f_51271172 = c_61213305;
        this.f_01347022 = c_38821694;
        list.forEach(pair -> this.f_68492065.m_76277077(pair.getFirst(), pair.getSecond()));
    }

    @Override
    protected Set<Pair<C_72847347<?>, C_10635490>> m_29932944() {
        return this.f_26804358;
    }

    @Override
    protected boolean m_37240958(ServerWorld serverWorld, E livingEntity, long l) {
        return this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .anyMatch(c_87953623 -> c_87953623.m_37240958(serverWorld, livingEntity, l));
    }

    @Override
    protected void m_71030287(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_51271172.m_76085140(this.f_68492065);
        if (this.f_01347022 == C_07149230.C_38821694.RUN_ONE) {
            this.f_68492065
                .m_38628687()
                .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.STOPPED)
                .filter(c_87953623 -> c_87953623.m_40767729(serverWorld, livingEntity, l))
                .findFirst();
        } else if (this.f_01347022 == C_07149230.C_38821694.TRY_ALL) {
            this.f_68492065
                .m_38628687()
                .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.STOPPED)
                .forEach(c_87953623 -> c_87953623.m_40767729(serverWorld, livingEntity, l));
        }
    }

    @Override
    protected void m_10071510(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .forEach(c_87953623 -> c_87953623.m_26808060(serverWorld, livingEntity, l));
    }

    @Override
    protected void m_01223961(ServerWorld serverWorld, E livingEntity, long l) {
        this.f_68492065
            .m_38628687()
            .filter(c_87953623 -> c_87953623.m_02292951() == C_87953623.C_23805395.RUNNING)
            .forEach(c_87953623 -> c_87953623.m_42205324(serverWorld, livingEntity, l));
        C_51222497<?> c_51222497 = livingEntity.m_14073201();
        this.f_77537848.forEach(c_51222497::m_23697047);
    }

    enum C_38821694 {
        RUN_ONE,
        TRY_ALL;
    }

    enum C_61213305 {
        ORDERED(c_99486433 -> {}),
        SHUFFLED(C_99486433::m_11746656);

        private final Consumer<C_99486433<?>> f_34689591;

        C_61213305(Consumer<C_99486433<?>> consumer) {
            this.f_34689591 = consumer;
        }

        public void m_76085140(C_99486433<?> c_99486433) {
            this.f_34689591.accept(c_99486433);
        }
    }
}

