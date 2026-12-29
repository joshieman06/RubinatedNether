package corundum.rubinated_nether.backport.network.codec;

@FunctionalInterface
public interface StreamMemberEncoder<O, T> {
    void encode(T value, O buffer);
}
