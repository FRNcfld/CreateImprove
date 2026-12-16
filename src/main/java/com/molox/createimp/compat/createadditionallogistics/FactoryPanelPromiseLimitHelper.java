package com.molox.createimp.compat.createadditionallogistics;

import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBehaviour;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 承诺上限（Create: Additional Logistics）兼容层。
 *
 * <p>上游这个类直接引用该模组的 {@code IPromiseLimit} 接口（通过 Mixin 挂到
 * {@link FactoryPanelBehaviour} 上）。这里改成**反射**调用同名方法：
 * <ul>
 *   <li>不需要把该模组加成本模组的依赖（维持"只兼容、不依赖"的契约）；</li>
 *   <li>装了该模组时行为与上游一致（真的读到上限值）；</li>
 *   <li>没装时永远返回"没有上限"，调用方本来也用
 *       {@link CreateAdditionalLogisticsCompat#isLoaded()} 挡在前面。</li>
 * </ul>
 * 方法查找结果按类缓存（该接口是 Mixin 加到被注入类上的，同一个类的实例行为一致），
 * 未找到时缓存一个哨兵，避免在每 tick 的请求路径上反复做失败的反射查找。
 *
 * <p>【重要】本类任何方法只允许在调用方已确认
 * {@link CreateAdditionalLogisticsCompat#isLoaded()} 为真之后调用。
 */
public final class FactoryPanelPromiseLimitHelper {

    private static final Method ABSENT;

    static {
        try {
            ABSENT = FactoryPanelPromiseLimitHelper.class.getDeclaredMethod("absent");
        } catch (NoSuchMethodException e) {
            throw new ExceptionInInitializerError(e);
        }
    }

    private static final Map<Class<?>, Method> HAS_LIMIT = new ConcurrentHashMap<>();
    private static final Map<Class<?>, Method> GET_LIMIT = new ConcurrentHashMap<>();

    private FactoryPanelPromiseLimitHelper() {
    }

    /**
     * 该仪表当前是否设置了有效的承诺上限。该模组自己的配置开关与"是否设置了非 -1
     * 的具体数值"这两层判断都由它自己的 {@code hasCALPromiseLimit()} 内部完成。
     */
    public static boolean hasPromiseLimit(FactoryPanelBehaviour behaviour) {
        Object result = invoke(cached(HAS_LIMIT, behaviour, "hasCALPromiseLimit"), behaviour);
        return result instanceof Boolean value && value;
    }

    /** 取出该仪表设置的承诺上限原始数值，单位是"批次数"。 */
    public static int getPromiseLimitBatches(FactoryPanelBehaviour behaviour) {
        Object result = invoke(cached(GET_LIMIT, behaviour, "getCALPromiseLimit"), behaviour);
        return result instanceof Integer value ? value : -1;
    }

    private static Method cached(Map<Class<?>, Method> cache, FactoryPanelBehaviour behaviour,
                                 String methodName) {
        return cache.computeIfAbsent(behaviour.getClass(), type -> {
            try {
                return type.getMethod(methodName);
            } catch (NoSuchMethodException e) {
                return ABSENT;
            }
        });
    }

    private static Object invoke(Method method, FactoryPanelBehaviour behaviour) {
        if (method == ABSENT) {
            return null;
        }
        try {
            return method.invoke(behaviour);
        } catch (ReflectiveOperationException e) {
            return null;
        }
    }

    /** 只作为"查不到方法"的哨兵，永远不会被调用。 */
    private static void absent() {
    }
}
