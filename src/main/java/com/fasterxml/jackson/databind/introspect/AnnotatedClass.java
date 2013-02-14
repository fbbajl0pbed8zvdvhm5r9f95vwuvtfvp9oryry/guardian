package com.fasterxml.jackson.databind.introspect;

import com.fasterxml.jackson.databind.AnnotationIntrospector;
import com.fasterxml.jackson.databind.util.Annotations;
import com.fasterxml.jackson.databind.util.ClassUtil;
import java.lang.annotation.Annotation;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

@Environment(EnvType.CLIENT)
public final class AnnotatedClass extends Annotated {
    private static final AnnotationMap[] NO_ANNOTATION_MAPS = new AnnotationMap[0];
    protected final Class<?> _class;
    protected final List<Class<?>> _superTypes;
    protected final AnnotationIntrospector _annotationIntrospector;
    protected final ClassIntrospector$MixInResolver _mixInResolver;
    protected final Class<?> _primaryMixIn;
    protected AnnotationMap _classAnnotations;
    protected boolean _creatorsResolved = false;
    protected AnnotatedConstructor _defaultConstructor;
    protected List<AnnotatedConstructor> _constructors;
    protected List<AnnotatedMethod> _creatorMethods;
    protected AnnotatedMethodMap _memberMethods;
    protected List<AnnotatedField> _fields;

    private AnnotatedClass(Class<?> var1, List<Class<?>> var2, AnnotationIntrospector var3, ClassIntrospector$MixInResolver var4, AnnotationMap var5) {
        this._class = var1;
        this._superTypes = var2;
        this._annotationIntrospector = var3;
        this._mixInResolver = var4;
        this._primaryMixIn = this._mixInResolver == null ? null : this._mixInResolver.findMixInClassFor(this._class);
        this._classAnnotations = var5;
    }

    public AnnotatedClass withAnnotations(AnnotationMap var1) {
        return new AnnotatedClass(this._class, this._superTypes, this._annotationIntrospector, this._mixInResolver, var1);
    }

    public static AnnotatedClass construct(Class<?> var0, AnnotationIntrospector var1, ClassIntrospector$MixInResolver var2) {
        return new AnnotatedClass(var0, ClassUtil.findSuperTypes(var0, null), var1, var2, null);
    }

    public static AnnotatedClass constructWithoutSuperTypes(Class<?> var0, AnnotationIntrospector var1, ClassIntrospector$MixInResolver var2) {
        return new AnnotatedClass(var0, Collections.emptyList(), var1, var2, null);
    }

    public Class<?> getAnnotated() {
        return this._class;
    }

    @Override
    public int getModifiers() {
        return this._class.getModifiers();
    }

    @Override
    public String getName() {
        return this._class.getName();
    }

    @Override
    public <A extends Annotation> A getAnnotation(Class<A> var1) {
        if (this._classAnnotations == null) {
            this.resolveClassAnnotations();
        }

        return this._classAnnotations.get(var1);
    }

    @Override
    public Type getGenericType() {
        return this._class;
    }

    @Override
    public Class<?> getRawType() {
        return this._class;
    }

    @Override
    protected AnnotationMap getAllAnnotations() {
        if (this._classAnnotations == null) {
            this.resolveClassAnnotations();
        }

        return this._classAnnotations;
    }

    public Annotations getAnnotations() {
        if (this._classAnnotations == null) {
            this.resolveClassAnnotations();
        }

        return this._classAnnotations;
    }

    public boolean hasAnnotations() {
        if (this._classAnnotations == null) {
            this.resolveClassAnnotations();
        }

        return this._classAnnotations.size() > 0;
    }

    public AnnotatedConstructor getDefaultConstructor() {
        if (!this._creatorsResolved) {
            this.resolveCreators();
        }

        return this._defaultConstructor;
    }

    public List<AnnotatedConstructor> getConstructors() {
        if (!this._creatorsResolved) {
            this.resolveCreators();
        }

        return this._constructors;
    }

    public List<AnnotatedMethod> getStaticMethods() {
        if (!this._creatorsResolved) {
            this.resolveCreators();
        }

        return this._creatorMethods;
    }

    public Iterable<AnnotatedMethod> memberMethods() {
        if (this._memberMethods == null) {
            this.resolveMemberMethods();
        }

        return this._memberMethods;
    }

    public int getMemberMethodCount() {
        if (this._memberMethods == null) {
            this.resolveMemberMethods();
        }

        return this._memberMethods.size();
    }

    public AnnotatedMethod findMethod(String var1, Class<?>[] var2) {
        if (this._memberMethods == null) {
            this.resolveMemberMethods();
        }

        return this._memberMethods.find(var1, var2);
    }

    public int getFieldCount() {
        if (this._fields == null) {
            this.resolveFields();
        }

        return this._fields.size();
    }

    public Iterable<AnnotatedField> fields() {
        if (this._fields == null) {
            this.resolveFields();
        }

        return this._fields;
    }

    private void resolveClassAnnotations() {
        this._classAnnotations = new AnnotationMap();
        if (this._annotationIntrospector != null) {
            if (this._primaryMixIn != null) {
                this._addClassMixIns(this._classAnnotations, this._class, this._primaryMixIn);
            }

            this._addAnnotationsIfNotPresent(this._classAnnotations, this._class.getDeclaredAnnotations());

            for (Class var2 : this._superTypes) {
                this._addClassMixIns(this._classAnnotations, var2);
                this._addAnnotationsIfNotPresent(this._classAnnotations, var2.getDeclaredAnnotations());
            }

            this._addClassMixIns(this._classAnnotations, Object.class);
        }
    }

    private void resolveCreators() {
        ArrayList var1 = null;
        Constructor[] var2 = this._class.getDeclaredConstructors();

        for (Constructor var6 : var2) {
            if (var6.getParameterTypes().length == 0) {
                this._defaultConstructor = this._constructConstructor(var6, true);
            } else {
                if (var1 == null) {
                    var1 = new ArrayList(Math.max(10, var2.length));
                }

                var1.add(this._constructConstructor(var6, false));
            }
        }

        if (var1 == null) {
            this._constructors = Collections.emptyList();
        } else {
            this._constructors = var1;
        }

        if (this._primaryMixIn != null && (this._defaultConstructor != null || !this._constructors.isEmpty())) {
            this._addConstructorMixIns(this._primaryMixIn);
        }

        if (this._annotationIntrospector != null) {
            if (this._defaultConstructor != null && this._annotationIntrospector.hasIgnoreMarker(this._defaultConstructor)) {
                this._defaultConstructor = null;
            }

            if (this._constructors != null) {
                int var9 = this._constructors.size();

                while (--var9 >= 0) {
                    if (this._annotationIntrospector.hasIgnoreMarker(this._constructors.get(var9))) {
                        this._constructors.remove(var9);
                    }
                }
            }
        }

        ArrayList var10 = null;

        for (Method var7 : this._class.getDeclaredMethods()) {
            if (Modifier.isStatic(var7.getModifiers())) {
                int var8 = var7.getParameterTypes().length;
                if (var8 >= 1) {
                    if (var10 == null) {
                        var10 = new ArrayList(8);
                    }

                    var10.add(this._constructCreatorMethod(var7));
                }
            }
        }

        if (var10 == null) {
            this._creatorMethods = Collections.emptyList();
        } else {
            this._creatorMethods = var10;
            if (this._primaryMixIn != null) {
                this._addFactoryMixIns(this._primaryMixIn);
            }

            if (this._annotationIntrospector != null) {
                int var12 = this._creatorMethods.size();

                while (--var12 >= 0) {
                    if (this._annotationIntrospector.hasIgnoreMarker(this._creatorMethods.get(var12))) {
                        this._creatorMethods.remove(var12);
                    }
                }
            }
        }

        this._creatorsResolved = true;
    }

    private void resolveMemberMethods() {
        this._memberMethods = new AnnotatedMethodMap();
        AnnotatedMethodMap var1 = new AnnotatedMethodMap();
        this._addMemberMethods(this._class, this._memberMethods, this._primaryMixIn, var1);

        for (Class var3 : this._superTypes) {
            Class var4 = this._mixInResolver == null ? null : this._mixInResolver.findMixInClassFor(var3);
            this._addMemberMethods(var3, this._memberMethods, var4, var1);
        }

        if (this._mixInResolver != null) {
            Class var7 = this._mixInResolver.findMixInClassFor(Object.class);
            if (var7 != null) {
                this._addMethodMixIns(this._class, this._memberMethods, var7, var1);
            }
        }

        if (this._annotationIntrospector != null && !var1.isEmpty()) {
            for (AnnotatedMethod var9 : var1) {
                try {
                    Method var10 = Object.class.getDeclaredMethod(var9.getName(), var9.getRawParameterTypes());
                    if (var10 != null) {
                        AnnotatedMethod var5 = this._constructMethod(var10);
                        this._addMixOvers(var9.getAnnotated(), var5, false);
                        this._memberMethods.add(var5);
                    }
                } catch (Exception var6) {
                }
            }
        }
    }

    private void resolveFields() {
        Map var1 = this._findFields(this._class, null);
        if (var1 != null && var1.size() != 0) {
            this._fields = new ArrayList<>(var1.size());
            this._fields.addAll(var1.values());
        } else {
            this._fields = Collections.emptyList();
        }
    }

    protected void _addClassMixIns(AnnotationMap var1, Class<?> var2) {
        if (this._mixInResolver != null) {
            this._addClassMixIns(var1, var2, this._mixInResolver.findMixInClassFor(var2));
        }
    }

    protected void _addClassMixIns(AnnotationMap var1, Class<?> var2, Class<?> var3) {
        if (var3 != null) {
            this._addAnnotationsIfNotPresent(var1, var3.getDeclaredAnnotations());

            for (Class var5 : ClassUtil.findSuperTypes(var3, var2)) {
                this._addAnnotationsIfNotPresent(var1, var5.getDeclaredAnnotations());
            }
        }
    }

    protected void _addConstructorMixIns(Class<?> var1) {
        MemberKey[] var2 = null;
        int var3 = this._constructors == null ? 0 : this._constructors.size();

        for (Constructor var7 : var1.getDeclaredConstructors()) {
            if (var7.getParameterTypes().length == 0) {
                if (this._defaultConstructor != null) {
                    this._addMixOvers(var7, this._defaultConstructor, false);
                }
            } else {
                if (var2 == null) {
                    var2 = new MemberKey[var3];

                    for (int var8 = 0; var8 < var3; var8++) {
                        var2[var8] = new MemberKey(this._constructors.get(var8).getAnnotated());
                    }
                }

                MemberKey var10 = new MemberKey(var7);

                for (int var9 = 0; var9 < var3; var9++) {
                    if (var10.equals(var2[var9])) {
                        this._addMixOvers(var7, this._constructors.get(var9), true);
                        break;
                    }
                }
            }
        }
    }

    protected void _addFactoryMixIns(Class<?> var1) {
        MemberKey[] var2 = null;
        int var3 = this._creatorMethods.size();

        for (Method var7 : var1.getDeclaredMethods()) {
            if (Modifier.isStatic(var7.getModifiers()) && var7.getParameterTypes().length != 0) {
                if (var2 == null) {
                    var2 = new MemberKey[var3];

                    for (int var8 = 0; var8 < var3; var8++) {
                        var2[var8] = new MemberKey(this._creatorMethods.get(var8).getAnnotated());
                    }
                }

                MemberKey var10 = new MemberKey(var7);

                for (int var9 = 0; var9 < var3; var9++) {
                    if (var10.equals(var2[var9])) {
                        this._addMixOvers(var7, this._creatorMethods.get(var9), true);
                        break;
                    }
                }
            }
        }
    }

    protected void _addMemberMethods(Class<?> var1, AnnotatedMethodMap var2, Class<?> var3, AnnotatedMethodMap var4) {
        if (var3 != null) {
            this._addMethodMixIns(var1, var2, var3, var4);
        }

        if (var1 != null) {
            for (Method var8 : var1.getDeclaredMethods()) {
                if (this._isIncludableMemberMethod(var8)) {
                    AnnotatedMethod var9 = var2.find(var8);
                    if (var9 == null) {
                        AnnotatedMethod var10 = this._constructMethod(var8);
                        var2.add(var10);
                        var9 = var4.remove(var8);
                        if (var9 != null) {
                            this._addMixOvers(var9.getAnnotated(), var10, false);
                        }
                    } else {
                        this._addMixUnders(var8, var9);
                        if (var9.getDeclaringClass().isInterface() && !var8.getDeclaringClass().isInterface()) {
                            var2.add(var9.withMethod(var8));
                        }
                    }
                }
            }
        }
    }

    protected void _addMethodMixIns(Class<?> var1, AnnotatedMethodMap var2, Class<?> var3, AnnotatedMethodMap var4) {
        ArrayList var5 = new ArrayList();
        var5.add(var3);
        ClassUtil.findSuperTypes(var3, var1, var5);

        for (Class var7 : var5) {
            for (Method var11 : var7.getDeclaredMethods()) {
                if (this._isIncludableMemberMethod(var11)) {
                    AnnotatedMethod var12 = var2.find(var11);
                    if (var12 != null) {
                        this._addMixUnders(var11, var12);
                    } else {
                        var4.add(this._constructMethod(var11));
                    }
                }
            }
        }
    }

    protected Map<String, AnnotatedField> _findFields(Class<?> var1, Map<String, AnnotatedField> var2) {
        Class var3 = var1.getSuperclass();
        if (var3 != null) {
            var2 = this._findFields(var3, var2);

            for (Field var7 : var1.getDeclaredFields()) {
                if (this._isIncludableField(var7)) {
                    if (var2 == null) {
                        var2 = new LinkedHashMap();
                    }

                    var2.put(var7.getName(), this._constructField(var7));
                }
            }

            if (this._mixInResolver != null) {
                Class var8 = this._mixInResolver.findMixInClassFor(var1);
                if (var8 != null) {
                    this._addFieldMixIns(var3, var8, var2);
                }
            }
        }

        return var2;
    }

    protected void _addFieldMixIns(Class<?> var1, Class<?> var2, Map<String, AnnotatedField> var3) {
        ArrayList var4 = new ArrayList();
        var4.add(var2);
        ClassUtil.findSuperTypes(var2, var1, var4);

        for (Class var6 : var4) {
            for (Field var10 : var6.getDeclaredFields()) {
                if (this._isIncludableField(var10)) {
                    String var11 = var10.getName();
                    AnnotatedField var12 = (AnnotatedField)var3.get(var11);
                    if (var12 != null) {
                        this._addOrOverrideAnnotations(var12, var10.getDeclaredAnnotations());
                    }
                }
            }
        }
    }

    protected AnnotatedMethod _constructMethod(Method var1) {
        return this._annotationIntrospector == null
            ? new AnnotatedMethod(var1, this._emptyAnnotationMap(), null)
            : new AnnotatedMethod(var1, this._collectRelevantAnnotations(var1.getDeclaredAnnotations()), null);
    }

    protected AnnotatedConstructor _constructConstructor(Constructor<?> var1, boolean var2) {
        if (this._annotationIntrospector == null) {
            return new AnnotatedConstructor(var1, this._emptyAnnotationMap(), this._emptyAnnotationMaps(var1.getParameterTypes().length));
        }

        if (var2) {
            return new AnnotatedConstructor(var1, this._collectRelevantAnnotations(var1.getDeclaredAnnotations()), null);
        }

        Annotation[][] var3 = var1.getParameterAnnotations();
        int var4 = var1.getParameterTypes().length;
        AnnotationMap[] var5 = null;
        if (var4 != var3.length) {
            Class var6 = var1.getDeclaringClass();
            if (var6.isEnum() && var4 == var3.length + 2) {
                Annotation[][] var8 = var3;
                var3 = new Annotation[var8.length + 2][];
                System.arraycopy(var8, 0, var3, 2, var8.length);
                var5 = this._collectRelevantAnnotations(var3);
            } else if (var6.isMemberClass() && var4 == var3.length + 1) {
                Annotation[][] var7 = var3;
                var3 = new Annotation[var7.length + 1][];
                System.arraycopy(var7, 0, var3, 1, var7.length);
                var5 = this._collectRelevantAnnotations(var3);
            }

            if (var5 == null) {
                throw new IllegalStateException(
                    "Internal error: constructor for "
                        + var1.getDeclaringClass().getName()
                        + " has mismatch: "
                        + var4
                        + " parameters; "
                        + var3.length
                        + " sets of annotations"
                );
            }
        } else {
            var5 = this._collectRelevantAnnotations(var3);
        }

        return new AnnotatedConstructor(var1, this._collectRelevantAnnotations(var1.getDeclaredAnnotations()), var5);
    }

    protected AnnotatedMethod _constructCreatorMethod(Method var1) {
        return this._annotationIntrospector == null
            ? new AnnotatedMethod(var1, this._emptyAnnotationMap(), this._emptyAnnotationMaps(var1.getParameterTypes().length))
            : new AnnotatedMethod(
                var1, this._collectRelevantAnnotations(var1.getDeclaredAnnotations()), this._collectRelevantAnnotations(var1.getParameterAnnotations())
            );
    }

    protected AnnotatedField _constructField(Field var1) {
        return this._annotationIntrospector == null
            ? new AnnotatedField(var1, this._emptyAnnotationMap())
            : new AnnotatedField(var1, this._collectRelevantAnnotations(var1.getDeclaredAnnotations()));
    }

    private AnnotationMap _emptyAnnotationMap() {
        return new AnnotationMap();
    }

    private AnnotationMap[] _emptyAnnotationMaps(int var1) {
        if (var1 == 0) {
            return NO_ANNOTATION_MAPS;
        }

        AnnotationMap[] var2 = new AnnotationMap[var1];

        for (int var3 = 0; var3 < var1; var3++) {
            var2[var3] = this._emptyAnnotationMap();
        }

        return var2;
    }

    protected boolean _isIncludableMemberMethod(Method var1) {
        if (Modifier.isStatic(var1.getModifiers())) {
            return false;
        } else if (!var1.isSynthetic() && !var1.isBridge()) {
            int var2 = var1.getParameterTypes().length;
            return var2 <= 2;
        } else {
            return false;
        }
    }

    private boolean _isIncludableField(Field var1) {
        if (var1.isSynthetic()) {
            return false;
        }

        int var2 = var1.getModifiers();
        return !Modifier.isStatic(var2) && !Modifier.isTransient(var2);
    }

    protected AnnotationMap[] _collectRelevantAnnotations(Annotation[][] var1) {
        int var2 = var1.length;
        AnnotationMap[] var3 = new AnnotationMap[var2];

        for (int var4 = 0; var4 < var2; var4++) {
            var3[var4] = this._collectRelevantAnnotations(var1[var4]);
        }

        return var3;
    }

    protected AnnotationMap _collectRelevantAnnotations(Annotation[] var1) {
        AnnotationMap var2 = new AnnotationMap();
        this._addAnnotationsIfNotPresent(var2, var1);
        return var2;
    }

    private void _addAnnotationsIfNotPresent(AnnotationMap var1, Annotation[] var2) {
        if (var2 != null) {
            LinkedList var3 = null;

            for (Annotation var7 : var2) {
                if (this._isAnnotationBundle(var7)) {
                    if (var3 == null) {
                        var3 = new LinkedList();
                    }

                    var3.add(var7.annotationType().getDeclaredAnnotations());
                } else {
                    var1.addIfNotPresent(var7);
                }
            }

            if (var3 != null) {
                for (Annotation[] var9 : var3) {
                    this._addAnnotationsIfNotPresent(var1, var9);
                }
            }
        }
    }

    private void _addAnnotationsIfNotPresent(AnnotatedMember var1, Annotation[] var2) {
        if (var2 != null) {
            LinkedList var3 = null;

            for (Annotation var7 : var2) {
                if (this._isAnnotationBundle(var7)) {
                    if (var3 == null) {
                        var3 = new LinkedList();
                    }

                    var3.add(var7.annotationType().getDeclaredAnnotations());
                } else {
                    var1.addIfNotPresent(var7);
                }
            }

            if (var3 != null) {
                for (Annotation[] var9 : var3) {
                    this._addAnnotationsIfNotPresent(var1, var9);
                }
            }
        }
    }

    private void _addOrOverrideAnnotations(AnnotatedMember var1, Annotation[] var2) {
        if (var2 != null) {
            LinkedList var3 = null;

            for (Annotation var7 : var2) {
                if (this._isAnnotationBundle(var7)) {
                    if (var3 == null) {
                        var3 = new LinkedList();
                    }

                    var3.add(var7.annotationType().getDeclaredAnnotations());
                } else {
                    var1.addOrOverride(var7);
                }
            }

            if (var3 != null) {
                for (Annotation[] var9 : var3) {
                    this._addOrOverrideAnnotations(var1, var9);
                }
            }
        }
    }

    protected void _addMixOvers(Constructor<?> var1, AnnotatedConstructor var2, boolean var3) {
        this._addOrOverrideAnnotations(var2, var1.getDeclaredAnnotations());
        if (var3) {
            Annotation[][] var4 = var1.getParameterAnnotations();
            int var5 = 0;

            for (int var6 = var4.length; var5 < var6; var5++) {
                for (Annotation var10 : var4[var5]) {
                    var2.addOrOverrideParam(var5, var10);
                }
            }
        }
    }

    protected void _addMixOvers(Method var1, AnnotatedMethod var2, boolean var3) {
        this._addOrOverrideAnnotations(var2, var1.getDeclaredAnnotations());
        if (var3) {
            Annotation[][] var4 = var1.getParameterAnnotations();
            int var5 = 0;

            for (int var6 = var4.length; var5 < var6; var5++) {
                for (Annotation var10 : var4[var5]) {
                    var2.addOrOverrideParam(var5, var10);
                }
            }
        }
    }

    protected void _addMixUnders(Method var1, AnnotatedMethod var2) {
        this._addAnnotationsIfNotPresent(var2, var1.getDeclaredAnnotations());
    }

    private final boolean _isAnnotationBundle(Annotation var1) {
        return this._annotationIntrospector != null && this._annotationIntrospector.isAnnotationBundle(var1);
    }

    @Override
    public String toString() {
        return "[AnnotedClass " + this._class.getName() + "]";
    }
}

