package corundum.rubinated_nether.backport.component;

import net.minecraft.nbt.CompoundTag;

import java.util.function.Consumer;

public final class CustomData {
	public static final CustomData EMPTY = new CustomData(new CompoundTag());

	private final CompoundTag tag;

	private CustomData(CompoundTag tag) {
		this.tag = tag;
	}

	public static CustomData of(CompoundTag tag) {
		return new CustomData(tag.copy());
	}

	public CustomData update(Consumer<CompoundTag> updater) {
		CompoundTag copy = this.tag.copy();
		updater.accept(copy);
		return new CustomData(copy);
	}

	public CompoundTag copyTag() {
		return this.tag.copy();
	}

	public boolean contains(String key) {
		return this.tag.contains(key);
	}

	public int size() {
		return this.tag.size();
	}

	public boolean isEmpty() {
		return this.tag.isEmpty();
	}

	@Override
	public boolean equals(Object other) {
		return other == this || other instanceof CustomData data && this.tag.equals(data.tag);
	}

	@Override
	public int hashCode() {
		return this.tag.hashCode();
	}

	@Override
	public String toString() {
		return this.tag.toString();
	}
}
