package com.example.earthcore;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, EarthCore.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<OreSynthesizerMenu>> ORE_SYNTHESIZER =
            MENUS.register("ore_synthesizer", () ->
                    IMenuTypeExtension.create((id, inventory, buf) -> new OreSynthesizerMenu(id, inventory, buf)));
}
