package io.wurmatron.viral.common;

import io.wurmatron.viral.Viral;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class ViralItems {

    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, Viral.MODID);

    public static final RegistryObject<Item> SYRINGE_EMPTY = ITEMS.register("syringeempty", () -> new SyringeItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(8)));
    public static final RegistryObject<Item> SYRINGE_FILLED = ITEMS.register("syringefilled", () -> new SyringeItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(4)));
    public static final RegistryObject<Item> SYRINGE_CURE = ITEMS.register("syringecure", () -> new SyringeItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(4)));
    public static final RegistryObject<Item> SYRINGE_IMMUNITY = ITEMS.register("syringeimmunity", () -> new SyringeItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(4).rarity(Rarity.RARE)));
    public static final RegistryObject<Item> GLOWSTICK = ITEMS.register("glowstick", () -> new GlowstickItem(new Item.Properties().tab(CreativeModeTab.TAB_MISC).stacksTo(1).durability(100)));
    public static final RegistryObject<Item> MOB_MASH = ITEMS.register("mobmash", () -> new Item(new Item.Properties().tab(CreativeModeTab.TAB_MISC)));

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }
}
