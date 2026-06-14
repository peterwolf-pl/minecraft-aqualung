package com.piotrek.aqualung;

import java.util.function.Function;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.WaterloggedTransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AqualungMod implements ModInitializer {
	public static final String MOD_ID = "aqualung";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
	private static final double OXYGEN_BONUS_FOR_50X_AIR_TIME = 49.0;

	public static final Block AQUALUNG_BLOCK = registerBlock("aqualung", TransparentBlock::new, glassLikeProperties());
	public static final Item AQUALUNG = registerItem("aqualung", properties -> new BlockItem(AQUALUNG_BLOCK, aqualungProperties(properties)));
	public static final Block GLASS_CASED_TORCH_BLOCK = registerBlock(
		"glass_cased_torch",
		WaterloggedTransparentBlock::new,
		glassLikeProperties().lightLevel(state -> 14)
	);
	public static final Item GLASS_CASED_TORCH = registerItem(
		"glass_cased_torch",
		properties -> new BlockItem(GLASS_CASED_TORCH_BLOCK, properties.useBlockDescriptionPrefix())
	);

	@Override
	public void onInitialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(output -> output.accept(AQUALUNG));
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> {
			output.accept(AQUALUNG);
			output.accept(GLASS_CASED_TORCH);
		});
		LOGGER.info("Registered aqualung");
	}

	public static Identifier id(final String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	private static BlockBehaviour.Properties glassLikeProperties() {
		return BlockBehaviour.Properties.of()
			.instrument(NoteBlockInstrument.HAT)
			.strength(0.3F)
			.sound(SoundType.GLASS)
			.noOcclusion()
			.isValidSpawn((state, level, pos, entityType) -> false)
			.isRedstoneConductor((state, level, pos) -> false)
			.isSuffocating((state, level, pos) -> false)
			.isViewBlocking((state, level, pos) -> false);
	}

	private static Item.Properties aqualungProperties(final Item.Properties properties) {
		return properties.stacksTo(1)
			.useBlockDescriptionPrefix()
			.component(
				DataComponents.EQUIPPABLE,
				Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_TURTLE).setDamageOnHurt(false).build()
			)
			.attributes(createAqualungAttributes());
	}

	private static ItemAttributeModifiers createAqualungAttributes() {
		return ItemAttributeModifiers.builder()
			.add(
				Attributes.OXYGEN_BONUS,
				new AttributeModifier(id("aqualung_oxygen_bonus"), OXYGEN_BONUS_FOR_50X_AIR_TIME, AttributeModifier.Operation.ADD_VALUE),
				EquipmentSlotGroup.HEAD,
				ItemAttributeModifiers.Display.hidden()
			)
			.build();
	}

	private static Block registerBlock(
		final String path, final Function<BlockBehaviour.Properties, Block> blockFactory, final BlockBehaviour.Properties properties
	) {
		ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, id(path));
		Block block = blockFactory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.BLOCK, key, block);
	}

	private static Item registerItem(final String path, final Function<Item.Properties, Item> itemFactory) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, id(path));
		Item item = itemFactory.apply(new Item.Properties().setId(key));
		if (item instanceof BlockItem blockItem) {
			blockItem.registerBlocks(Item.BY_BLOCK, item);
		}

		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}
}
