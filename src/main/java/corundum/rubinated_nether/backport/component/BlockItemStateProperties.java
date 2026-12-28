package corundum.rubinated_nether.backport.component;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;

public record BlockItemStateProperties(Map<String, String> properties) {
	public static final BlockItemStateProperties EMPTY = new BlockItemStateProperties(Map.of());

	public BlockItemStateProperties {
		properties = Map.copyOf(properties);
	}

	public <T extends Comparable<T>> BlockItemStateProperties with(Property<T> property, T value) {
		Map<String, String> copy = new HashMap<>(this.properties);
		copy.put(property.getName(), property.getName(value));
		return new BlockItemStateProperties(copy);
	}

	public <T extends Comparable<T>> BlockItemStateProperties with(Property<T> property, BlockState state) {
		return this.with(property, state.getValue(property));
	}

	@Nullable
	public <T extends Comparable<T>> T get(Property<T> property) {
		String value = this.properties.get(property.getName());
		return value == null ? null : property.getValue(value).orElse(null);
	}

	public BlockState apply(BlockState state) {
		for (Map.Entry<String, String> entry : this.properties.entrySet()) {
			Property<?> property = state.getBlock().getStateDefinition().getProperty(entry.getKey());
			if (property != null) state = updateState(state, property, entry.getValue());
		}
		return state;
	}

	private static <T extends Comparable<T>> BlockState updateState(BlockState state, Property<T> property, String value) {
		return property.getValue(value).map(parsed -> state.setValue(property, parsed)).orElse(state);
	}

	public boolean isEmpty() {
		return this.properties.isEmpty();
	}
}
