package com.molox.createimp.network;

import net.minecraft.network.FriendlyByteBuf;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/**
 * 1.20.1 没有原版的 StreamCodec，这里提供一个最小兼容实现，使移植过来的
 * 数据包/网络数据结构代码保持原有写法。实际编解码统一走 FriendlyByteBuf。
 */
public interface StreamCodec<B, V> {

    void encode(FriendlyByteBuf buf, V value);

    V decode(FriendlyByteBuf buf);

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        StreamCodec<B, V> self = this;
        return new StreamCodec<B, O>() {
            @Override
            public void encode(FriendlyByteBuf buf, O value) {
                self.encode(buf, from.apply(value));
            }

            @Override
            public O decode(FriendlyByteBuf buf) {
                return to.apply(self.decode(buf));
            }
        };
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<V, O> operation) {
        return operation.apply(this);
    }

    interface CodecOperation<V, O> {
        <B> StreamCodec<B, O> apply(StreamCodec<B, V> codec);
    }

    static <B, V> StreamCodec<B, V> of(BiConsumer<FriendlyByteBuf, V> encoder, Function<FriendlyByteBuf, V> decoder) {
        return new StreamCodec<B, V>() {
            @Override
            public void encode(FriendlyByteBuf buf, V value) {
                encoder.accept(buf, value);
            }

            @Override
            public V decode(FriendlyByteBuf buf) {
                return decoder.apply(buf);
            }
        };
    }

    static <B, T1, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            Function<T1, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                return factory.apply(c1.decode(buf));
            }
        };
    }

    static <B, T1, T2, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            BiFunction<T1, T2, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                return factory.apply(v1, v2);
            }
        };
    }

    static <B, T1, T2, T3, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            StreamCodec<?, T3> c3, Function<R, T3> g3,
            TriFunction<T1, T2, T3, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                T3 v3 = c3.decode(buf);
                return factory.apply(v1, v2, v3);
            }
        };
    }

    static <B, T1, T2, T3, T4, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            StreamCodec<?, T3> c3, Function<R, T3> g3,
            StreamCodec<?, T4> c4, Function<R, T4> g4,
            QuadFunction<T1, T2, T3, T4, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                T3 v3 = c3.decode(buf);
                T4 v4 = c4.decode(buf);
                return factory.apply(v1, v2, v3, v4);
            }
        };
    }

    static <B, T1, T2, T3, T4, T5, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            StreamCodec<?, T3> c3, Function<R, T3> g3,
            StreamCodec<?, T4> c4, Function<R, T4> g4,
            StreamCodec<?, T5> c5, Function<R, T5> g5,
            QuintFunction<T1, T2, T3, T4, T5, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
                c5.encode(buf, g5.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                T3 v3 = c3.decode(buf);
                T4 v4 = c4.decode(buf);
                T5 v5 = c5.decode(buf);
                return factory.apply(v1, v2, v3, v4, v5);
            }
        };
    }

    static <B, T1, T2, T3, T4, T5, T6, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            StreamCodec<?, T3> c3, Function<R, T3> g3,
            StreamCodec<?, T4> c4, Function<R, T4> g4,
            StreamCodec<?, T5> c5, Function<R, T5> g5,
            StreamCodec<?, T6> c6, Function<R, T6> g6,
            HexFunction<T1, T2, T3, T4, T5, T6, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
                c5.encode(buf, g5.apply(value));
                c6.encode(buf, g6.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                T3 v3 = c3.decode(buf);
                T4 v4 = c4.decode(buf);
                T5 v5 = c5.decode(buf);
                T6 v6 = c6.decode(buf);
                return factory.apply(v1, v2, v3, v4, v5, v6);
            }
        };
    }

    static <B, T1, T2, T3, T4, T5, T6, T7, R> StreamCodec<B, R> composite(
            StreamCodec<?, T1> c1, Function<R, T1> g1,
            StreamCodec<?, T2> c2, Function<R, T2> g2,
            StreamCodec<?, T3> c3, Function<R, T3> g3,
            StreamCodec<?, T4> c4, Function<R, T4> g4,
            StreamCodec<?, T5> c5, Function<R, T5> g5,
            StreamCodec<?, T6> c6, Function<R, T6> g6,
            StreamCodec<?, T7> c7, Function<R, T7> g7,
            HeptFunction<T1, T2, T3, T4, T5, T6, T7, R> factory) {
        return new StreamCodec<B, R>() {
            @Override
            public void encode(FriendlyByteBuf buf, R value) {
                c1.encode(buf, g1.apply(value));
                c2.encode(buf, g2.apply(value));
                c3.encode(buf, g3.apply(value));
                c4.encode(buf, g4.apply(value));
                c5.encode(buf, g5.apply(value));
                c6.encode(buf, g6.apply(value));
                c7.encode(buf, g7.apply(value));
            }

            @Override
            public R decode(FriendlyByteBuf buf) {
                T1 v1 = c1.decode(buf);
                T2 v2 = c2.decode(buf);
                T3 v3 = c3.decode(buf);
                T4 v4 = c4.decode(buf);
                T5 v5 = c5.decode(buf);
                T6 v6 = c6.decode(buf);
                T7 v7 = c7.decode(buf);
                return factory.apply(v1, v2, v3, v4, v5, v6, v7);
            }
        };
    }

    @FunctionalInterface
    interface TriFunction<A, B, C, R> {
        R apply(A a, B b, C c);
    }

    @FunctionalInterface
    interface QuadFunction<A, B, C, D, R> {
        R apply(A a, B b, C c, D d);
    }

    @FunctionalInterface
    interface QuintFunction<A, B, C, D, E, R> {
        R apply(A a, B b, C c, D d, E e);
    }

    @FunctionalInterface
    interface HexFunction<A, B, C, D, E, F, R> {
        R apply(A a, B b, C c, D d, E e, F f);
    }

    @FunctionalInterface
    interface HeptFunction<A, B, C, D, E, F, G, R> {
        R apply(A a, B b, C c, D d, E e, F f, G g);
    }
}
