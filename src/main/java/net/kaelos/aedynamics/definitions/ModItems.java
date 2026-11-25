package net.kaelos.aedynamics.definitions;

import appeng.api.parts.PartModels;
import appeng.api.stacks.AEKeyType;
import appeng.api.upgrades.Upgrades;
import appeng.items.materials.StorageComponentItem;
import appeng.items.materials.UpgradeCardItem;
import appeng.items.parts.PartItem;
import appeng.items.parts.PartModelsHelper;
import net.kaelos.aedynamics.AED;
import net.kaelos.aedynamics.entity.part.AdvancedPatternProviderPart;
import net.kaelos.aedynamics.item.storage.UnlimitedStorageCell;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public class ModItems {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, AED.MOD_ID);

    public static final RegistryObject<Item> ADVANCED_ITEM_CELL_HOUSING = registerSimpleItem("advanced_item_cell_housing");

    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_1024K = registerComponent("cell_component_1024k", 1024);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_4096K = registerComponent("cell_component_4096k", 4096);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_16384K = registerComponent("cell_component_16384k", 16384);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_65536K = registerComponent("cell_component_65536k", 65536);
    public static final RegistryObject<StorageComponentItem> CELL_COMPONENT_262144K = registerComponent("cell_component_262144k", 262144);

    public static final RegistryObject<UnlimitedStorageCell> ITEM_STORAGE_CELL_1024K =
            registerItemCell("item_storage_cell_1024k", CELL_COMPONENT_1024K, 3.0, 1024, 8192);
    public static final RegistryObject<UnlimitedStorageCell> ITEM_STORAGE_CELL_4096K =
            registerItemCell("item_storage_cell_4096k", CELL_COMPONENT_4096K, 3.5, 4096, 32768);
    public static final RegistryObject<UnlimitedStorageCell> ITEM_STORAGE_CELL_16384K =
            registerItemCell("item_storage_cell_16384k", CELL_COMPONENT_16384K, 4.0, 16384, 131072);
    public static final RegistryObject<UnlimitedStorageCell> ITEM_STORAGE_CELL_65536K =
            registerItemCell("item_storage_cell_65536k", CELL_COMPONENT_65536K, 4.5, 65536, 524288);
    public static final RegistryObject<UnlimitedStorageCell> ITEM_STORAGE_CELL_262144K =
            registerItemCell("item_storage_cell_262144k", CELL_COMPONENT_262144K, 5.0, 262144, 2097152);

    public static final RegistryObject<Item> EMPIRITIC_CRYSTAL = registerSimpleItem("empiritic_crystal");
    public static final RegistryObject<Item> EMPIRITIC_DUST = registerSimpleItem("empiritic_dust");
    public static final RegistryObject<Item> PRINTED_EMPIRITIC_PROCESSOR = registerSimpleItem("printed_empiritic_processor");
    public static final RegistryObject<Item> EMPIRITIC_PROCESSOR = registerSimpleItem("empiritic_processor");

    public static final RegistryObject<Item> ELECTRITE_DUST = registerSimpleItem("electrite_dust");
    public static final RegistryObject<Item> ELECTRITE_INGOT = registerSimpleItem("electrite_ingot");

    public static final RegistryObject<Item> MOLECULAR_STACK_CARD = ITEMS.register("molecular_stack_card",
            () -> new UpgradeCardItem(new Item.Properties().stacksTo(16)) {
                    @OnlyIn(Dist.CLIENT)
                    @Override
                    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag advancedTooltips) {
                        super.appendHoverText(stack, level, lines, advancedTooltips);
                        lines.add(Component.empty());
                        lines.add(Component.translatable("gui." + AED.MOD_ID + ".molecular_stack").withStyle(ChatFormatting.GRAY));
                    }
                });
    public static final RegistryObject<Item> ADVANCED_SPEED_CARD = ITEMS.register("advanced_speed_card",
            () -> Upgrades.createUpgradeCardItem(new Item.Properties()));
    public static final RegistryObject<Item> EXPANSION_CARD = ITEMS.register("expansion_card",
            () -> Upgrades.createUpgradeCardItem(new Item.Properties()));

    public static final RegistryObject<PartItem<AdvancedPatternProviderPart>> ADVANCED_PATTERN_PROVIDER = ITEMS.register("advanced_pattern_provider_part",
            () -> {
                PartModels.registerModels(PartModelsHelper.createModels(AdvancedPatternProviderPart.class));

                return new PartItem<>(
                        new Item.Properties(),
                        AdvancedPatternProviderPart.class,
                        AdvancedPatternProviderPart::new
                );
            });

    private static RegistryObject<Item> registerSimpleItem(String name) {
        return ITEMS.register(name, () -> new Item(new Item.Properties()));
    }

    private static RegistryObject<StorageComponentItem> registerComponent(String name, int kb) {
        return ITEMS.register(name, () -> new StorageComponentItem(new Item.Properties(), kb));
    }

    private static RegistryObject<UnlimitedStorageCell> registerItemCell(
            String name,
            RegistryObject<StorageComponentItem> component,
            double idleDrain,
            int kb,
            int bytesPerType
    ) {
        return ITEMS.register(name, () -> new UnlimitedStorageCell(
                new Item.Properties(),
                component.get(),
                ADVANCED_ITEM_CELL_HOUSING.get(),
                idleDrain,
                kb,
                bytesPerType,
                AEKeyType.items()
        ));
    }

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
