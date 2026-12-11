package com.fsbboss;

import com.fsbboss.item.FartSprayItem;
import com.fsbboss.item.SummonsItem;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    private ModItems() {}

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FsbBossMod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FsbBossMod.MODID);

    /** Повестка: призывает босса Артём ФСБ. */
    public static final DeferredItem<Item> SUMMONS = ITEMS.register("summons",
            () -> new SummonsItem(new Item.Properties().stacksTo(16)));

    /** Пердежный спрей: 64 использования. */
    public static final DeferredItem<Item> FART_SPRAY = ITEMS.register("fart_spray",
            () -> new FartSprayItem(new Item.Properties().durability(64)));

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = TABS.register("fsbboss",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.fsbboss"))
                    .icon(() -> new ItemStack(SUMMONS.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(SUMMONS.get());
                        output.accept(FART_SPRAY.get());
                    })
                    .build());
}
