package corundum.rubinated_nether.backport.component;

import net.minecraft.nbt.Tag;

import javax.annotation.Nullable;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;

final class DecodeCache<T> {
	private static final int MAX_SIZE = 128;

	private final Map<Tag, Optional<T>> values = new LinkedHashMap<>(16, 0.75F, true) {
		@Override
		protected boolean removeEldestEntry(Map.Entry<Tag, Optional<T>> eldest) {
			return this.size() > MAX_SIZE;
		}
	};

	@Nullable
	synchronized T get(Tag tag, Function<Tag, T> decoder) {
		Optional<T> cached = this.values.get(tag);
		if (cached == null) {
			cached = Optional.ofNullable(decoder.apply(tag));
			this.values.put(tag.copy(), cached);
		}
		return cached.orElse(null);
	}
}
