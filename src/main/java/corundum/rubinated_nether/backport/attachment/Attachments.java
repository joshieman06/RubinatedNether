package corundum.rubinated_nether.backport.attachment;

import corundum.rubinated_nether.RubinatedNether;
import corundum.rubinated_nether.backport.registry.BackportRegistries;
import corundum.rubinated_nether.backport.registry.DeferredHolder;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import javax.annotation.Nullable;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = RubinatedNether.MODID)
public final class Attachments {
	private static final String KEY = RubinatedNether.MODID + ":attachments";

	private Attachments() {}

	public static <T> T get(Entity entity, AttachmentType<T> type) {
		T value = getExisting(entity, type);
		if (value == null) {
			value = Objects.requireNonNull(type.defaultValueSupplier.get());
			values(entity).put(type, value);
		}
		return value;
	}

	public static <T> T get(Entity entity, Supplier<? extends AttachmentType<T>> type) {
		return get(entity, type.get());
	}

	@Nullable
	@SuppressWarnings("unchecked")
	public static <T> T getExisting(Entity entity, AttachmentType<T> type) {
		T value = (T) values(entity).get(type);
		if (value == null && type.codec != null) {
			value = readSaved(entity, type);
			if (value != null) values(entity).put(type, value);
		}
		return value;
	}

	@Nullable
	public static <T> T getExisting(Entity entity, Supplier<? extends AttachmentType<T>> type) {
		return getExisting(entity, type.get());
	}

	public static boolean has(Entity entity, AttachmentType<?> type) {
		return getExisting(entity, type) != null;
	}

	public static boolean has(Entity entity, Supplier<? extends AttachmentType<?>> type) {
		return has(entity, type.get());
	}

	@Nullable
	public static <T> T set(Entity entity, AttachmentType<T> type, T value) {
		T old = getExisting(entity, type);
		values(entity).put(type, Objects.requireNonNull(value));
		return old;
	}

	@Nullable
	public static <T> T set(Entity entity, Supplier<? extends AttachmentType<T>> type, T value) {
		return set(entity, type.get(), value);
	}

	@Nullable
	public static <T> T remove(Entity entity, AttachmentType<T> type) {
		T old = getExisting(entity, type);
		values(entity).remove(type);
		CompoundTag data = entity.getPersistentData();
		if (data.contains(KEY, Tag.TAG_COMPOUND)) {
			CompoundTag saved = data.getCompound(KEY);
			saved.remove(type.id().toString());
			if (saved.isEmpty()) data.remove(KEY);
		}
		return old;
	}

	@Nullable
	public static <T> T remove(Entity entity, Supplier<? extends AttachmentType<T>> type) {
		return remove(entity, type.get());
	}

	private static Map<AttachmentType<?>, Object> values(Entity entity) {
		return ((AttachmentHolder) entity).rn$attachments();
	}

	@Nullable
	private static <T> T readSaved(Entity entity, AttachmentType<T> type) {
		CompoundTag data = entity.getPersistentData();
		if (!data.contains(KEY, Tag.TAG_COMPOUND)) return null;
		Tag tag = data.getCompound(KEY).get(type.id().toString());
		if (tag == null) return null;
		return type.codec.parse(NbtOps.INSTANCE, tag)
				.resultOrPartial(error -> RubinatedNether.LOGGER.error("Could not read attachment {}: {}", type, error))
				.orElse(null);
	}

	public static void save(Entity entity) {
		values(entity).forEach((type, value) -> save(entity, type, value));
	}

	@SuppressWarnings("unchecked")
	private static <T> void save(Entity entity, AttachmentType<T> type, Object value) {
		if (type.codec == null) return;
		type.codec.encodeStart(NbtOps.INSTANCE, (T) value)
				.resultOrPartial(error -> RubinatedNether.LOGGER.error("Could not save attachment {}: {}", type, error))
				.ifPresent(tag -> {
					CompoundTag data = entity.getPersistentData();
					CompoundTag saved = data.getCompound(KEY);
					saved.put(type.id().toString(), tag);
					data.put(KEY, saved);
				});
	}

	public static void onLoad(Entity entity) {
		values(entity).keySet().removeIf(type -> type.codec != null);
	}

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public static void onPlayerClone(PlayerEvent.Clone event) {
		for (DeferredHolder<AttachmentType<?>, ? extends AttachmentType<?>> holder : BackportRegistries.entries(BackportRegistries.ATTACHMENT_TYPES).values()) {
			AttachmentType<?> type = holder.get();
			if (type.codec != null && (type.copyOnDeath || !event.isWasDeath())) copy(event.getOriginal(), event.getEntity(), type);
		}
	}

	private static <T> void copy(Entity from, Entity to, AttachmentType<T> type) {
		T value = getExisting(from, type);
		if (value != null) set(to, type, value);
	}
}
