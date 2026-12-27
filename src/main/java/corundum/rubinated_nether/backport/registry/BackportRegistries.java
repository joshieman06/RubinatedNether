package corundum.rubinated_nether.backport.registry;

import corundum.rubinated_nether.backport.attachment.AttachmentType;
import corundum.rubinated_nether.backport.component.DataComponentType;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ArmorMaterial;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class BackportRegistries {
	private static final Map<ResourceKey<?>, Map<ResourceLocation, DeferredHolder<?, ?>>> LOCAL = new ConcurrentHashMap<>();

	public static final ResourceKey<Registry<DataComponentType<?>>> DATA_COMPONENT_TYPE = local(new ResourceLocation("minecraft", "data_component_type"));
	public static final ResourceKey<Registry<AttachmentType<?>>> ATTACHMENT_TYPES = local(new ResourceLocation("neoforge", "attachment_types"));
	public static final ResourceKey<Registry<ArmorMaterial>> ARMOR_MATERIAL = local(new ResourceLocation("minecraft", "armor_material"));

	private BackportRegistries() {}

	public static <T> ResourceKey<Registry<T>> local(ResourceLocation name) {
		ResourceKey<Registry<T>> key = ResourceKey.createRegistryKey(name);
		LOCAL.computeIfAbsent(key, k -> new ConcurrentHashMap<>());
		return key;
	}

	static boolean isLocal(ResourceKey<?> registryKey) {
		return LOCAL.containsKey(registryKey);
	}

	static void add(ResourceKey<?> registryKey, DeferredHolder<?, ?> holder) {
		if (LOCAL.get(registryKey).putIfAbsent(holder.getId(), holder) != null) {
			throw new IllegalArgumentException("Duplicate registration " + holder.getId());
		}
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	public static <T> Map<ResourceLocation, DeferredHolder<T, ? extends T>> entries(ResourceKey<? extends Registry<T>> registryKey) {
		return (Map) LOCAL.getOrDefault(registryKey, Map.of());
	}

	public interface Named {
		void setRegistryId(ResourceLocation id);
	}
}
