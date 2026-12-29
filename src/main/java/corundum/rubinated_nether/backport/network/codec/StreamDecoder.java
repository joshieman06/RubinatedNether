package corundum.rubinated_nether.backport.network.codec;

@FunctionalInterface
public interface StreamDecoder<I, T> {
    T decode(I buffer);
}
