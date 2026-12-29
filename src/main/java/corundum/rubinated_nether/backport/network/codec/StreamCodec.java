package corundum.rubinated_nether.backport.network.codec;

import com.mojang.datafixers.util.Function3;
import com.mojang.datafixers.util.Function4;
import com.mojang.datafixers.util.Function5;
import com.mojang.datafixers.util.Function6;
import com.mojang.datafixers.util.Function7;
import com.mojang.datafixers.util.Function8;
import com.mojang.datafixers.util.Function9;
import com.mojang.datafixers.util.Function10;
import io.netty.buffer.ByteBuf;

import java.util.function.BiFunction;
import java.util.function.Function;
import java.util.function.UnaryOperator;

public interface StreamCodec<B, V> extends StreamDecoder<B, V>, StreamEncoder<B, V> {
    static <B, V> StreamCodec<B, V> of(StreamEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return new StreamCodec<>() {
            @Override
            public V decode(B buffer) {
                return decoder.decode(buffer);
            }

            @Override
            public void encode(B buffer, V value) {
                encoder.encode(buffer, value);
            }
        };
    }

    static <B, V> StreamCodec<B, V> ofMember(StreamMemberEncoder<B, V> encoder, StreamDecoder<B, V> decoder) {
        return of((buffer, value) -> encoder.encode(value, buffer), decoder);
    }

    static <B, V> StreamCodec<B, V> unit(V expected) {
        return of((buffer, value) -> {
            if (!value.equals(expected)) {
                throw new IllegalStateException("Can't encode '" + value + "', expected '" + expected + "'");
            }
        }, buffer -> expected);
    }

    default <O> StreamCodec<B, O> apply(CodecOperation<B, V, O> operation) {
        return operation.apply(this);
    }

    default <O> StreamCodec<B, O> map(Function<? super V, ? extends O> to, Function<? super O, ? extends V> from) {
        return of((buffer, value) -> this.encode(buffer, from.apply(value)), buffer -> to.apply(this.decode(buffer)));
    }

    default <O extends ByteBuf> StreamCodec<O, V> mapStream(Function<O, ? extends B> operator) {
        return of((buffer, value) -> this.encode(operator.apply(buffer), value), buffer -> this.decode(operator.apply(buffer)));
    }

    default <U> StreamCodec<B, U> dispatch(Function<? super U, ? extends V> typeGetter, Function<? super V, ? extends StreamCodec<? super B, ? extends U>> codecGetter) {
        return of((buffer, value) -> {
            V type = typeGetter.apply(value);
            this.encode(buffer, type);
            @SuppressWarnings("unchecked")
            StreamCodec<? super B, U> codec = (StreamCodec<? super B, U>) codecGetter.apply(type);
            codec.encode(buffer, value);
        }, buffer -> codecGetter.apply(this.decode(buffer)).decode(buffer));
    }

    static <B, T> StreamCodec<B, T> recursive(UnaryOperator<StreamCodec<B, T>> operator) {
        return new StreamCodec<>() {
            private StreamCodec<B, T> inner;

            private StreamCodec<B, T> inner() {
                if (inner == null) inner = operator.apply(this);
                return inner;
            }

            @Override
            public T decode(B buffer) {
                return inner().decode(buffer);
            }

            @Override
            public void encode(B buffer, T value) {
                inner().encode(buffer, value);
            }
        };
    }

    @SuppressWarnings("unchecked")
    default <S extends B> StreamCodec<S, V> cast() {
        return (StreamCodec<S, V>) this;
    }

    static <B, C, T1> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            Function<T1, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            return factory.apply(value1);
        });
    }

    static <B, C, T1, T2> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            BiFunction<T1, T2, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            return factory.apply(value1, value2);
        });
    }

    static <B, C, T1, T2, T3> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            Function3<T1, T2, T3, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            return factory.apply(value1, value2, value3);
        });
    }

    static <B, C, T1, T2, T3, T4> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            Function4<T1, T2, T3, T4, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            return factory.apply(value1, value2, value3, value4);
        });
    }

    static <B, C, T1, T2, T3, T4, T5> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            Function5<T1, T2, T3, T4, T5, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            Function6<T1, T2, T3, T4, T5, T6, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            T6 value6 = codec6.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5, value6);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
            Function7<T1, T2, T3, T4, T5, T6, T7, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
            codec7.encode(buffer, getter7.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            T6 value6 = codec6.decode(buffer);
            T7 value7 = codec7.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5, value6, value7);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
            StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
            Function8<T1, T2, T3, T4, T5, T6, T7, T8, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
            codec7.encode(buffer, getter7.apply(value));
            codec8.encode(buffer, getter8.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            T6 value6 = codec6.decode(buffer);
            T7 value7 = codec7.decode(buffer);
            T8 value8 = codec8.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5, value6, value7, value8);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
            StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
            StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
            Function9<T1, T2, T3, T4, T5, T6, T7, T8, T9, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
            codec7.encode(buffer, getter7.apply(value));
            codec8.encode(buffer, getter8.apply(value));
            codec9.encode(buffer, getter9.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            T6 value6 = codec6.decode(buffer);
            T7 value7 = codec7.decode(buffer);
            T8 value8 = codec8.decode(buffer);
            T9 value9 = codec9.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5, value6, value7, value8, value9);
        });
    }

    static <B, C, T1, T2, T3, T4, T5, T6, T7, T8, T9, T10> StreamCodec<B, C> composite(
            StreamCodec<? super B, T1> codec1, Function<C, T1> getter1,
            StreamCodec<? super B, T2> codec2, Function<C, T2> getter2,
            StreamCodec<? super B, T3> codec3, Function<C, T3> getter3,
            StreamCodec<? super B, T4> codec4, Function<C, T4> getter4,
            StreamCodec<? super B, T5> codec5, Function<C, T5> getter5,
            StreamCodec<? super B, T6> codec6, Function<C, T6> getter6,
            StreamCodec<? super B, T7> codec7, Function<C, T7> getter7,
            StreamCodec<? super B, T8> codec8, Function<C, T8> getter8,
            StreamCodec<? super B, T9> codec9, Function<C, T9> getter9,
            StreamCodec<? super B, T10> codec10, Function<C, T10> getter10,
            Function10<T1, T2, T3, T4, T5, T6, T7, T8, T9, T10, C> factory) {
        return of((buffer, value) -> {
            codec1.encode(buffer, getter1.apply(value));
            codec2.encode(buffer, getter2.apply(value));
            codec3.encode(buffer, getter3.apply(value));
            codec4.encode(buffer, getter4.apply(value));
            codec5.encode(buffer, getter5.apply(value));
            codec6.encode(buffer, getter6.apply(value));
            codec7.encode(buffer, getter7.apply(value));
            codec8.encode(buffer, getter8.apply(value));
            codec9.encode(buffer, getter9.apply(value));
            codec10.encode(buffer, getter10.apply(value));
        }, buffer -> {
            T1 value1 = codec1.decode(buffer);
            T2 value2 = codec2.decode(buffer);
            T3 value3 = codec3.decode(buffer);
            T4 value4 = codec4.decode(buffer);
            T5 value5 = codec5.decode(buffer);
            T6 value6 = codec6.decode(buffer);
            T7 value7 = codec7.decode(buffer);
            T8 value8 = codec8.decode(buffer);
            T9 value9 = codec9.decode(buffer);
            T10 value10 = codec10.decode(buffer);
            return factory.apply(value1, value2, value3, value4, value5, value6, value7, value8, value9, value10);
        });
    }

    @FunctionalInterface
    interface CodecOperation<B, S, T> {
        StreamCodec<B, T> apply(StreamCodec<B, S> codec);
    }
}
