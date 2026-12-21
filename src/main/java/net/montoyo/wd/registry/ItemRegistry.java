package net.montoyo.wd.registry;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.montoyo.wd.block.item.KeyboardItem;
import net.montoyo.wd.core.CraftComponent;
import net.montoyo.wd.core.DefaultUpgrade;
import net.montoyo.wd.item.*;

import java.util.Locale;

@SuppressWarnings({"unchecked", "unused"})
public class ItemRegistry {
    public static void init(IEventBus bus) {
        ITEMS.register(bus);
    }

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems("webdisplays");

    protected static final DeferredHolder<Item, Item>[] COMP_CRAFT_ITEMS = new DeferredHolder[CraftComponent.values().length];
    protected static final DeferredHolder<Item, Item>[] UPGRADE_ITEMS = new DeferredHolder[DefaultUpgrade.values().length];

    public static final DeferredHolder<Item, Item> CONFIGURATOR = ITEMS.registerItem("screencfg", props -> new ItemScreenConfigurator(props));
    public static final DeferredHolder<Item, Item> OWNERSHIP_THEIF = ITEMS.registerItem("ownerthief", props -> new ItemOwnershipThief(props));
    public static final DeferredHolder<Item, Item> LINKER = ITEMS.registerItem("linker", props -> new ItemLinker(props));
    public static final DeferredHolder<Item, Item> MINEPAD = ITEMS.registerItem("minepad", props -> new ItemMinePad2(props, false));
    public static final DeferredHolder<Item, Item> MINEPAD2 = ITEMS.registerItem("minepad2", props -> new ItemMinePad2(props, true));
    public static final DeferredHolder<Item, Item> LASER_POINTER = ITEMS.registerItem("laserpointer", props -> new ItemLaserPointer(props));

    static {
        DefaultUpgrade[] defaultUpgrades = DefaultUpgrade.values();
        for (int i = 0; i < defaultUpgrades.length; i++) {
            DefaultUpgrade upgrade = defaultUpgrades[i];
            UPGRADE_ITEMS[i] = ITEMS.registerItem("upgrade_" + upgrade.name().toLowerCase(Locale.ROOT), props -> new ItemUpgrade(upgrade, props));
        }

        CraftComponent[] components = CraftComponent.values();
        for (int i = 0; i < components.length; i++) {
            CraftComponent cc = components[i];
            COMP_CRAFT_ITEMS[i] = ITEMS.registerItem("craftcomp_" + cc.name().toLowerCase(Locale.ROOT), props -> new ItemCraftComponent(props));
        }
    }

    public static final DeferredHolder<Item, Item> SCREEN = ITEMS.registerItem("screen", props -> new BlockItem(BlockRegistry.SCREEN_BLOCk.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> SCREEN_THIN = ITEMS.registerItem("screen_thin", props -> new BlockItem(BlockRegistry.SCREEN_THIN_BLOCK.get(), props.useBlockDescriptionPrefix()));

    public static final DeferredHolder<Item, Item> KEYBOARD = ITEMS.registerItem("keyboard", props -> new KeyboardItem(BlockRegistry.KEYBOARD_BLOCK.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> REDSTONE_CONTROLLER = ITEMS.registerItem("redctrl", props -> new BlockItem(BlockRegistry.REDSTONE_CONTROL_BLOCK.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> REMOTE_CONTROLLER = ITEMS.registerItem("rctrl", props -> new BlockItem(BlockRegistry.REMOTE_CONTROLLER_BLOCK.get(), props.useBlockDescriptionPrefix()));
    public static final DeferredHolder<Item, Item> SERVER = ITEMS.registerItem("server", props -> new BlockItem(BlockRegistry.SERVER_BLOCK.get(), props.useBlockDescriptionPrefix()));

    public static DeferredHolder<Item, Item> getComputerCraftItem(int index) {
        return COMP_CRAFT_ITEMS[index];
    }

    public static DeferredHolder<Item, Item> getUpgradeItem(int index) {
        return UPGRADE_ITEMS[index];
    }

    public static int countCompCraftItems() {
        return COMP_CRAFT_ITEMS.length;
    }

    public static int countUpgrades() {
        return UPGRADE_ITEMS.length;
    }

    public static boolean isCompCraftItem(Item item) {
        for (DeferredHolder<Item, Item> itemRegistryObject : COMP_CRAFT_ITEMS)
            if (item == itemRegistryObject.get())
                return true;
        return false;
    }
}
