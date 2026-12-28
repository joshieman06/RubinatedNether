package corundum.rubinated_nether.backport.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import corundum.rubinated_nether.content.RNRarity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Unit;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.RecordItem;
import net.minecraft.world.item.TippedArrowItem;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class DataComponents {
	private static final Map<ResourceLocation, DataComponentType<?>> BY_ID = new HashMap<>();
	private static final int HIDE_UNBREAKABLE = ItemStack.TooltipPart.UNBREAKABLE.getMask();

	private static final Codec<Rarity> RARITY_CODEC = Codec.STRING.comapFlatMap(DataComponents::rarityByName, DataComponents::rarityName);

	public static final DataComponentType<Integer> MAX_STACK_SIZE = register("max_stack_size", new Stored<>(Codec.intRange(1, 99)) {
		@Override
		@SuppressWarnings("deprecation")
		protected Integer defaultValue(Item item) {
			return item.getMaxStackSize();
		}
	});

	public static final DataComponentType<Rarity> RARITY = register("rarity", new Stored<>(RARITY_CODEC) {
		@Override
		protected Rarity defaultValue(Item item) {
			return ((ItemDefaults) item).rn$baseRarity();
		}
	});

	public static final DataComponentType<Boolean> ENCHANTMENT_GLINT_OVERRIDE = register("enchantment_glint_override", new Stored<>(Codec.BOOL));

	public static final DataComponentType<Unit> INTANGIBLE_PROJECTILE = register("intangible_projectile", new Stored<>(Codec.unit(Unit.INSTANCE)));

	public static final DataComponentType<Integer> MAX_DAMAGE = register("max_damage", new ItemOnly<>() {
		@Override
		@SuppressWarnings("deprecation")
		protected Integer defaultValue(Item item) {
			return item.getMaxDamage() > 0 ? item.getMaxDamage() : null;
		}
	});

	public static final DataComponentType<FoodProperties> FOOD = register("food", new ItemOnly<>() {
		@Override
		protected FoodProperties read(ItemStack stack) {
			return stack.getFoodProperties(null);
		}

		@Override
		@SuppressWarnings("deprecation")
		protected FoodProperties defaultValue(Item item) {
			return item.getFoodProperties();
		}
	});

	public static final DataComponentType<RecordItem> JUKEBOX_PLAYABLE = register("jukebox_playable", new ItemOnly<>() {
		@Override
		protected RecordItem defaultValue(Item item) {
			return item instanceof RecordItem record ? record : null;
		}
	});

	public static final DataComponentType<Integer> DAMAGE = register("damage", new Native<>() {
		@Override
		protected Integer read(ItemStack stack) {
			return stack.getTag().contains("Damage", Tag.TAG_ANY_NUMERIC) ? stack.getTag().getInt("Damage") : null;
		}

		@Override
		protected void write(ItemStack stack, Integer value) {
			stack.getOrCreateTag().putInt("Damage", value);
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("Damage");
		}

		@Override
		protected Integer defaultValue(Item item) {
			return MAX_DAMAGE.defaultValue(item) == null ? null : 0;
		}
	});

	public static final DataComponentType<Unbreakable> UNBREAKABLE = register("unbreakable", new Native<>() {
		@Override
		protected Unbreakable read(ItemStack stack) {
			CompoundTag tag = stack.getTag();
			return tag.getBoolean("Unbreakable") ? new Unbreakable((tag.getInt("HideFlags") & HIDE_UNBREAKABLE) == 0) : null;
		}

		@Override
		protected void write(ItemStack stack, Unbreakable value) {
			this.clear(stack);
			stack.getOrCreateTag().putBoolean("Unbreakable", true);
			if (!value.showInTooltip()) stack.hideTooltipPart(ItemStack.TooltipPart.UNBREAKABLE);
		}

		@Override
		protected void clear(ItemStack stack) {
			CompoundTag tag = stack.getTag();
			if (tag == null || !tag.contains("Unbreakable")) return;
			int flags = tag.getInt("HideFlags") & ~HIDE_UNBREAKABLE;
			if (flags != 0) tag.putInt("HideFlags", flags);
			else stack.removeTagKey("HideFlags");
			stack.removeTagKey("Unbreakable");
		}
	});

	public static final DataComponentType<Component> CUSTOM_NAME = register("custom_name", new Native<>() {
		@Override
		protected Component read(ItemStack stack) {
			CompoundTag display = stack.getTagElement("display");
			if (display == null || !display.contains("Name", Tag.TAG_STRING)) return null;
			try {
				return Component.Serializer.fromJson(display.getString("Name"));
			} catch (Exception exception) {
				return null;
			}
		}

		@Override
		protected void write(ItemStack stack, Component value) {
			stack.setHoverName(value);
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.resetHoverName();
		}
	});

	public static final DataComponentType<CustomModelData> CUSTOM_MODEL_DATA = register("custom_model_data", new Native<>() {
		@Override
		protected CustomModelData read(ItemStack stack) {
			return stack.getTag().contains("CustomModelData", Tag.TAG_ANY_NUMERIC) ? new CustomModelData(stack.getTag().getInt("CustomModelData")) : null;
		}

		@Override
		protected void write(ItemStack stack, CustomModelData value) {
			stack.getOrCreateTag().putInt("CustomModelData", value.value());
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("CustomModelData");
		}
	});

	public static final DataComponentType<ItemEnchantments> ENCHANTMENTS = register("enchantments", new EnchantmentList("Enchantments"));

	public static final DataComponentType<ItemEnchantments> STORED_ENCHANTMENTS = register("stored_enchantments", new EnchantmentList("StoredEnchantments"));

	public static final DataComponentType<BlockItemStateProperties> BLOCK_STATE = register("block_state", new Native<>() {
		@Override
		protected BlockItemStateProperties read(ItemStack stack) {
			CompoundTag tag = stack.getTagElement("BlockStateTag");
			if (tag == null) return null;
			Map<String, String> properties = new HashMap<>();
			for (String key : tag.getAllKeys()) properties.put(key, tag.get(key).getAsString());
			return new BlockItemStateProperties(properties);
		}

		@Override
		protected void write(ItemStack stack, BlockItemStateProperties value) {
			if (value.isEmpty()) {
				this.clear(stack);
				return;
			}
			CompoundTag tag = new CompoundTag();
			value.properties().forEach(tag::putString);
			stack.addTagElement("BlockStateTag", tag);
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("BlockStateTag");
		}
	});

	public static final DataComponentType<ItemContainerContents> CONTAINER = register("container", new Native<>() {
		private final DecodeCache<ItemContainerContents> cache = new DecodeCache<>();

		@Override
		protected ItemContainerContents read(ItemStack stack) {
			CompoundTag tag = stack.getTagElement("BlockEntityTag");
			return tag == null || !tag.contains("Items", Tag.TAG_LIST) ? null : this.cache.get(tag.get("Items"), DataComponents::readSlots);
		}

		@Override
		protected void write(ItemStack stack, ItemContainerContents value) {
			if (value.getSlots() == 0) {
				this.clear(stack);
				return;
			}
			ListTag list = new ListTag();
			List<ItemStack> items = value.itemsUnsafe();
			for (int i = 0; i < items.size(); i++) {
				if (items.get(i).isEmpty()) continue;
				CompoundTag slot = new CompoundTag();
				slot.putByte("Slot", (byte) i);
				items.get(i).save(slot);
				list.add(slot);
			}
			stack.getOrCreateTagElement("BlockEntityTag").put("Items", list);
		}

		@Override
		protected void clear(ItemStack stack) {
			removeBlockEntityData(stack, "Items");
		}
	});

	public static final DataComponentType<ResourceLocation> CONTAINER_LOOT = register("container_loot", new Native<>() {
		@Override
		protected ResourceLocation read(ItemStack stack) {
			CompoundTag tag = stack.getTagElement("BlockEntityTag");
			return tag == null || !tag.contains("LootTable", Tag.TAG_STRING) ? null : ResourceLocation.tryParse(tag.getString("LootTable"));
		}

		@Override
		protected void write(ItemStack stack, ResourceLocation value) {
			stack.getOrCreateTagElement("BlockEntityTag").putString("LootTable", value.toString());
		}

		@Override
		protected void clear(ItemStack stack) {
			removeBlockEntityData(stack, "LootTable");
		}
	});

	public static final DataComponentType<BundleContents> BUNDLE_CONTENTS = register("bundle_contents", new Native<>() {
		private final DecodeCache<BundleContents> cache = new DecodeCache<>();

		@Override
		protected BundleContents read(ItemStack stack) {
			if (this.defaultValue(stack.getItem()) == null || !stack.getTag().contains("Items", Tag.TAG_LIST)) return null;
			return this.cache.get(stack.getTag().get("Items"), DataComponents::readBundle);
		}

		@Override
		protected void write(ItemStack stack, BundleContents value) {
			ListTag list = new ListTag();
			for (ItemStack item : value.items()) list.add(item.save(new CompoundTag()));
			stack.addTagElement("Items", list);
		}

		@Override
		protected void clear(ItemStack stack) {
			if (this.defaultValue(stack.getItem()) != null) stack.removeTagKey("Items");
		}

		@Override
		protected BundleContents defaultValue(Item item) {
			BundleContents value = super.defaultValue(item);
			return value == null && item instanceof BundleItem ? BundleContents.EMPTY : value;
		}
	});

	public static final DataComponentType<ChargedProjectiles> CHARGED_PROJECTILES = register("charged_projectiles", new Native<>() {
		@Override
		protected ChargedProjectiles read(ItemStack stack) {
			CompoundTag tag = stack.getTag();
			if (!tag.getBoolean("Charged") || !tag.contains("ChargedProjectiles", Tag.TAG_LIST)) return null;
			return ChargedProjectiles.of(readStacks(tag.getList("ChargedProjectiles", Tag.TAG_COMPOUND)));
		}

		@Override
		protected void write(ItemStack stack, ChargedProjectiles value) {
			ListTag list = new ListTag();
			for (ItemStack item : value.getItems()) list.add(item.save(new CompoundTag()));
			stack.addTagElement("ChargedProjectiles", list);
			CrossbowItem.setCharged(stack, !value.isEmpty());
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("ChargedProjectiles");
			stack.removeTagKey("Charged");
		}

		@Override
		protected ChargedProjectiles defaultValue(Item item) {
			return item instanceof CrossbowItem ? ChargedProjectiles.EMPTY : null;
		}
	});

	public static final DataComponentType<CustomData> ENTITY_DATA = register("entity_data", new Native<>() {
		@Override
		protected CustomData read(ItemStack stack) {
			CompoundTag tag = stack.getTagElement("EntityTag");
			return tag == null ? null : CustomData.of(tag);
		}

		@Override
		protected void write(ItemStack stack, CustomData value) {
			stack.addTagElement("EntityTag", value.copyTag());
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("EntityTag");
		}
	});

	public static final DataComponentType<Integer> MAP_ID = register("map_id", new Native<>() {
		@Override
		protected Integer read(ItemStack stack) {
			return stack.getTag().contains("map", Tag.TAG_ANY_NUMERIC) ? stack.getTag().getInt("map") : null;
		}

		@Override
		protected void write(ItemStack stack, Integer value) {
			stack.getOrCreateTag().putInt("map", value);
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey("map");
		}
	});

	public static final DataComponentType<PotionContents> POTION_CONTENTS = register("potion_contents", new Native<>() {
		@Override
		protected PotionContents read(ItemStack stack) {
			CompoundTag tag = stack.getTag();
			boolean color = tag.contains(PotionUtils.TAG_CUSTOM_POTION_COLOR, Tag.TAG_ANY_NUMERIC);
			if (!color && !tag.contains(PotionUtils.TAG_POTION) && !tag.contains(PotionUtils.TAG_CUSTOM_POTION_EFFECTS)) return null;
			Potion potion = PotionUtils.getPotion(tag);
			return new PotionContents(
					potion == Potions.EMPTY ? Optional.empty() : Optional.of(potion),
					color ? Optional.of(tag.getInt(PotionUtils.TAG_CUSTOM_POTION_COLOR)) : Optional.empty(),
					List.copyOf(PotionUtils.getCustomEffects(tag))
			);
		}

		@Override
		protected void write(ItemStack stack, PotionContents value) {
			this.clear(stack);
			value.potion().ifPresent(potion -> PotionUtils.setPotion(stack, potion));
			PotionUtils.setCustomEffects(stack, value.customEffects());
			value.customColor().ifPresent(color -> stack.getOrCreateTag().putInt(PotionUtils.TAG_CUSTOM_POTION_COLOR, color));
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey(PotionUtils.TAG_POTION);
			stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_EFFECTS);
			stack.removeTagKey(PotionUtils.TAG_CUSTOM_POTION_COLOR);
		}

		@Override
		protected PotionContents defaultValue(Item item) {
			return item instanceof PotionItem || item instanceof TippedArrowItem ? PotionContents.EMPTY : null;
		}
	});

	private DataComponents() {}

	private static <T> DataComponentType<T> register(String name, DataComponentType<T> type) {
		ResourceLocation id = new ResourceLocation("minecraft", name);
		type.setRegistryId(id);
		BY_ID.put(id, type);
		return type;
	}

	@Nullable
	static DataComponentType<?> byId(ResourceLocation id) {
		return BY_ID.get(id);
	}

	public static String rarityName(Rarity rarity) {
		if (rarity == RNRarity.RUBINATED_NETHER_RUBY.get()) return "rubinated_nether:ruby";
		if (rarity == RNRarity.RUBINATED_NETHER_NULLED.get()) return "rubinated_nether:nulled";
		return rarity.name().toLowerCase(Locale.ROOT);
	}

	private static DataResult<Rarity> rarityByName(String name) {
		for (Rarity rarity : Rarity.values()) {
			if (rarityName(rarity).equals(name)) return DataResult.success(rarity);
		}
		return DataResult.error(() -> "Unknown rarity: " + name);
	}

	private static ItemContainerContents readSlots(Tag tag) {
		ListTag list = (ListTag) tag;
		List<ItemStack> items = new ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			CompoundTag slotTag = list.getCompound(i);
			int slot = slotTag.getByte("Slot") & 255;
			while (items.size() <= slot) items.add(ItemStack.EMPTY);
			items.set(slot, ItemStack.of(slotTag));
		}
		return ItemContainerContents.fromItems(items);
	}

	private static BundleContents readBundle(Tag tag) {
		List<ItemStack> items = readStacks((ListTag) tag);
		return items.isEmpty() ? BundleContents.EMPTY : new BundleContents(List.copyOf(items));
	}

	private static List<ItemStack> readStacks(ListTag list) {
		List<ItemStack> items = new ArrayList<>();
		for (int i = 0; i < list.size(); i++) {
			ItemStack stack = ItemStack.of(list.getCompound(i));
			if (!stack.isEmpty()) items.add(stack);
		}
		return items;
	}

	private static void removeBlockEntityData(ItemStack stack, String key) {
		CompoundTag tag = stack.getTagElement("BlockEntityTag");
		if (tag == null) return;
		tag.remove(key);
		if (tag.isEmpty() || tag.size() == 1 && tag.contains("id")) stack.removeTagKey("BlockEntityTag");
	}

	private static class Stored<T> extends DataComponentType<T> {
		Stored(Codec<T> codec) {
			super(codec, null);
		}

		@Override
		protected boolean canHideDefault() {
			return false;
		}
	}

	private abstract static class Native<T> extends DataComponentType<T> {
		Native() {
			super(null, null);
		}

		@Override
		protected abstract T read(ItemStack stack);

		@Override
		protected abstract void write(ItemStack stack, T value);

		@Override
		protected abstract void clear(ItemStack stack);

		@Override
		protected boolean canHideDefault() {
			return false;
		}
	}

	private abstract static class ItemOnly<T> extends Native<T> {
		@Override
		protected T read(ItemStack stack) {
			return null;
		}

		@Override
		protected void write(ItemStack stack, T value) {
			throw new UnsupportedOperationException(this.id() + " cannot be set on a stack on 1.20.1");
		}

		@Override
		protected void clear(ItemStack stack) {}
	}

	private static class EnchantmentList extends Native<ItemEnchantments> {
		private final String tagKey;
		private final DecodeCache<ItemEnchantments> cache = new DecodeCache<>();

		EnchantmentList(String tagKey) {
			this.tagKey = tagKey;
		}

		@Override
		protected ItemEnchantments read(ItemStack stack) {
			CompoundTag tag = stack.getTag();
			if (!tag.contains(this.tagKey, Tag.TAG_LIST)) return null;
			return this.cache.get(tag.get(this.tagKey), list -> new ItemEnchantments(EnchantmentHelper.deserializeEnchantments((ListTag) list)));
		}

		@Override
		protected void write(ItemStack stack, ItemEnchantments value) {
			ListTag list = new ListTag();
			for (Map.Entry<Enchantment, Integer> entry : value.entrySet()) {
				list.add(EnchantmentHelper.storeEnchantment(BuiltInRegistries.ENCHANTMENT.getKey(entry.getKey()), entry.getValue()));
			}
			stack.addTagElement(this.tagKey, list);
		}

		@Override
		protected void clear(ItemStack stack) {
			stack.removeTagKey(this.tagKey);
		}

		@Override
		protected ItemEnchantments defaultValue(Item item) {
			return ItemEnchantments.EMPTY;
		}
	}
}
