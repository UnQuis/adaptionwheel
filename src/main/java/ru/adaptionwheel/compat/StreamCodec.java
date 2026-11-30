package ru.adaptionwheel.compat;

import java.util.function.BiConsumer;
import java.util.function.BiFunction;
import java.util.function.Function;

/** Minimal stand-in for the 1.20.5+ StreamCodec API, backed by a FriendlyByteBuf. */
public interface StreamCodec<B, V> {
    void encode(B buf, V value);

    V decode(B buf);

    static <B, V> StreamCodec<B, V> of(BiConsumer<B, V> encoder, Function<B, V> decoder) {
        return new StreamCodec<>() {
            @Override public void encode(B buf, V value) { encoder.accept(buf, value); }
            @Override public V decode(B buf) { return decoder.apply(buf); }
        };
    }

    static <B, V> StreamCodec<B, V> unit(V value) {
        return new StreamCodec<>() {
            @Override public void encode(B buf, V v) { }
            @Override public V decode(B buf) { return value; }
        };
    }

    static <B, A, C, R> StreamCodec<B, R> composite(
            StreamCodec<B, A> c1, Function<R, A> g1,
            StreamCodec<B, C> c2, Function<R, C> g2,
            BiFunction<A, C, R> ctor) {
        return of((buf, r) -> {
            c1.encode(buf, g1.apply(r));
            c2.encode(buf, g2.apply(r));
        }, buf -> ctor.apply(c1.decode(buf), c2.decode(buf)));
    }

    static <B, A, C, D, R> StreamCodec<B, R> composite(
            StreamCodec<B, A> c1, Function<R, A> g1,
            StreamCodec<B, C> c2, Function<R, C> g2,
            StreamCodec<B, D> c3, Function<R, D> g3,
            TriFunction<A, C, D, R> ctor) {
        return of((buf, r) -> {
            c1.encode(buf, g1.apply(r));
            c2.encode(buf, g2.apply(r));
            c3.encode(buf, g3.apply(r));
        }, buf -> ctor.apply(c1.decode(buf), c2.decode(buf), c3.decode(buf)));
    }

    @FunctionalInterface
    interface TriFunction<A, B, C, R> {
        R apply(A a, B b, C c);
    }
}
