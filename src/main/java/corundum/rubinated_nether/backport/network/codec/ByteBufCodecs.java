package corundum.rubinated_nether.backport.network.codec;

import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import corundum.rubinated_nether.backport.network.RegistryFriendlyByteBuf;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import io.netty.handler.codec.EncoderException;
import net.minecraft.core.Holder;
import net.minecraft.core.IdMap;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.function.ToIntFunction;

public interface ByteBufCodecs {
    StreamCodec<ByteBuf, Boolean> BOOL = StreamCodec.of(ByteBuf::writeBoolean, ByteBuf::readBoolean);
    StreamCodec<ByteBuf, Byte> BYTE = StreamCodec.of((buffer, value) -> buffer.writeByte(value), ByteBuf::readByte);
    StreamCodec<ByteBuf, Short> SHORT = StreamCodec.of((buffer, value) -> buffer.writeShort(value), ByteBuf::readShort);
    StreamCodec<ByteBuf, Integer> UNSIGNED_SHORT = StreamCodec.of(ByteBuf::writeShort, ByteBuf::readUnsignedShort);
    StreamCodec<ByteBuf, Integer> INT = StreamCodec.of(ByteBuf::writeInt, ByteBuf::readInt);
    StreamCodec<ByteBuf, Integer> VAR_INT = friendly(FriendlyByteBuf::writeVarInt, FriendlyByteBuf::readVarInt);
    StreamCodec<ByteBuf, Long> VAR_LONG = friendly(FriendlyByteBuf::writeVarLong, FriendlyByteBuf::readVarLong);
    StreamCodec<ByteBuf, Float> FLOAT = StreamCodec.of(ByteBuf::writeFloat, ByteBuf::readFloat);
    StreamCodec<ByteBuf, Double> DOUBLE = StreamCodec.of(ByteBuf::writeDouble, ByteBuf::readDouble);
    StreamCodec<ByteBuf, byte[]> BYTE_ARRAY = friendly(FriendlyByteBuf::writeByteArray, FriendlyByteBuf::readByteArray);
    StreamCodec<ByteBuf, String> STRING_UTF8 = stringUtf8(32767);
    StreamCodec<ByteBuf, Tag> TAG = friendly((buffer, tag) -> {
        CompoundTag root = new CompoundTag();
        root.put("", tag);
        buffer.writeNbt(root);
    }, buffer -> {
        CompoundTag root = buffer.readNbt();
        Tag tag = root == null ? null : root.get("");
        if (tag == null) throw new DecoderException("Expected non-null tag");
        return tag;
    });
    StreamCodec<ByteBuf, CompoundTag> COMPOUND_TAG = friendly(FriendlyByteBuf::writeNbt, buffer -> {
        CompoundTag tag = buffer.readNbt();
        if (tag == null) throw new DecoderException("Expected non-null compound tag");
        return tag;
    });
    StreamCodec<ByteBuf, Vector3f> VECTOR3F = friendly(FriendlyByteBuf::writeVector3f, FriendlyByteBuf::readVector3f);
    StreamCodec<ByteBuf, Quaternionf> QUATERNIONF = friendly(FriendlyByteBuf::writeQuaternion, FriendlyByteBuf::readQuaternion);

    static <V> StreamCodec<ByteBuf, V> friendly(BiConsumer<FriendlyByteBuf, V> encoder, Function<FriendlyByteBuf, V> decoder) {
        return StreamCodec.of((buffer, value) -> encoder.accept(friendly(buffer), value), buffer -> decoder.apply(friendly(buffer)));
    }

    private static FriendlyByteBuf friendly(ByteBuf buffer) {
        return buffer instanceof FriendlyByteBuf friendlyBuffer ? friendlyBuffer : new FriendlyByteBuf(buffer);
    }

    static StreamCodec<ByteBuf, byte[]> byteArray(int maxSize) {
        return friendly((buffer, value) -> {
            if (value.length > maxSize) throw new EncoderException("ByteArray with size " + value.length + " is bigger than allowed " + maxSize);
            buffer.writeByteArray(value);
        }, buffer -> buffer.readByteArray(maxSize));
    }

    static StreamCodec<ByteBuf, String> stringUtf8(int maxLength) {
        return friendly((buffer, value) -> buffer.writeUtf(value, maxLength), buffer -> buffer.readUtf(maxLength));
    }

    static <T> StreamCodec<ByteBuf, T> fromCodec(Codec<T> codec) {
        return TAG.map(
                tag -> codec.parse(NbtOps.INSTANCE, tag).getOrThrow(false, error -> {}),
                value -> codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow(false, error -> {}));
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> fromCodecWithRegistries(Codec<T> codec) {
        return StreamCodec.of(
                (buffer, value) -> TAG.encode(buffer, codec.encodeStart(RegistryOps.create(NbtOps.INSTANCE, buffer.registryAccess()), value).getOrThrow(false, error -> {})),
                buffer -> codec.parse(RegistryOps.create(NbtOps.INSTANCE, buffer.registryAccess()), TAG.decode(buffer)).getOrThrow(false, error -> {}));
    }

    static <B extends ByteBuf, V> StreamCodec<B, Optional<V>> optional(StreamCodec<B, V> codec) {
        return StreamCodec.of((buffer, value) -> {
            buffer.writeBoolean(value.isPresent());
            value.ifPresent(present -> codec.encode(buffer, present));
        }, buffer -> buffer.readBoolean() ? Optional.of(codec.decode(buffer)) : Optional.empty());
    }

    static int readCount(ByteBuf buffer, int maxSize) {
        int count = VAR_INT.decode(buffer);
        if (count < 0 || count > maxSize) throw new DecoderException(count + " elements exceeded max size of: " + maxSize);
        return count;
    }

    static void writeCount(ByteBuf buffer, int count, int maxSize) {
        if (count > maxSize) throw new EncoderException(count + " elements exceeded max size of: " + maxSize);
        VAR_INT.encode(buffer, count);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> codec) {
        return collection(factory, codec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec<B, C> collection(IntFunction<C> factory, StreamCodec<? super B, V> codec, int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            writeCount(buffer, value.size(), maxSize);
            for (V element : value) codec.encode(buffer, element);
        }, buffer -> {
            int count = readCount(buffer, maxSize);
            C result = factory.apply(Math.min(count, 65536));
            for (int i = 0; i < count; i++) result.add(codec.decode(buffer));
            return result;
        });
    }

    static <B extends ByteBuf, V, C extends Collection<V>> StreamCodec.CodecOperation<B, V, C> collection(IntFunction<C> factory) {
        return codec -> collection(factory, codec);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list() {
        return list(Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, V> StreamCodec.CodecOperation<B, V, List<V>> list(int maxSize) {
        return codec -> collection(ArrayList::new, codec, maxSize);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory, StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec) {
        return map(factory, keyCodec, valueCodec, Integer.MAX_VALUE);
    }

    static <B extends ByteBuf, K, V, M extends Map<K, V>> StreamCodec<B, M> map(IntFunction<? extends M> factory, StreamCodec<? super B, K> keyCodec, StreamCodec<? super B, V> valueCodec, int maxSize) {
        return StreamCodec.of((buffer, value) -> {
            writeCount(buffer, value.size(), maxSize);
            value.forEach((k, v) -> {
                keyCodec.encode(buffer, k);
                valueCodec.encode(buffer, v);
            });
        }, buffer -> {
            int count = readCount(buffer, maxSize);
            M result = factory.apply(Math.min(count, 65536));
            for (int i = 0; i < count; i++) {
                K key = keyCodec.decode(buffer);
                result.put(key, valueCodec.decode(buffer));
            }
            return result;
        });
    }

    static <B extends ByteBuf, L, R> StreamCodec<B, Either<L, R>> either(StreamCodec<? super B, L> leftCodec, StreamCodec<? super B, R> rightCodec) {
        return StreamCodec.of((buffer, value) -> value.ifLeft(left -> {
            buffer.writeBoolean(true);
            leftCodec.encode(buffer, left);
        }).ifRight(right -> {
            buffer.writeBoolean(false);
            rightCodec.encode(buffer, right);
        }), buffer -> buffer.readBoolean() ? Either.left(leftCodec.decode(buffer)) : Either.right(rightCodec.decode(buffer)));
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IntFunction<T> idLookup, ToIntFunction<T> idGetter) {
        return VAR_INT.map(idLookup::apply, idGetter::applyAsInt);
    }

    static <T> StreamCodec<ByteBuf, T> idMapper(IdMap<T> idMap) {
        return idMapper(idMap::byIdOrThrow, value -> idOrThrow(idMap, value));
    }

    private static <T> int idOrThrow(IdMap<T> idMap, T value) {
        int id = idMap.getId(value);
        if (id == -1) throw new EncoderException("Can't find id for '" + value + "' in map " + idMap);
        return id;
    }

    @SuppressWarnings("unchecked")
    private static <T> Registry<T> registry(RegistryFriendlyByteBuf buffer, ResourceKey<? extends Registry<T>> key) {
        Registry<T> builtIn = (Registry<T>) BuiltInRegistries.REGISTRY.get(key.location());
        return builtIn != null ? builtIn : buffer.registryAccess().registryOrThrow(key);
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, T> registry(ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of(
                (buffer, value) -> VAR_INT.encode(buffer, idOrThrow(registry(buffer, registryKey), value)),
                buffer -> registry(buffer, registryKey).byIdOrThrow(VAR_INT.decode(buffer)));
    }

    static <T> StreamCodec<RegistryFriendlyByteBuf, Holder<T>> holderRegistry(ResourceKey<? extends Registry<T>> registryKey) {
        return StreamCodec.of(
                (buffer, value) -> VAR_INT.encode(buffer, idOrThrow(registry(buffer, registryKey).asHolderIdMap(), value)),
                buffer -> registry(buffer, registryKey).asHolderIdMap().byIdOrThrow(VAR_INT.decode(buffer)));
    }
}
