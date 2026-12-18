package com.example.earthcore.jei;

import com.example.earthcore.EarthCore;
import com.example.earthcore.ModItems;
import com.example.earthcore.ModRecipes;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

// Carregado pelo JEI só quando ele está instalado; nenhuma outra classe do mod referencia este pacote.
@JeiPlugin
public class EarthCoreJeiPlugin implements IModPlugin {
    private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(EarthCore.MODID, "jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return UID;
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper gui = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(new GuideCategory(gui), new CoreRefineryCategory(gui));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(GuideCategory.TYPE, GuideEntries.buildPages(Minecraft.getInstance().font));
        if (Minecraft.getInstance().level != null) {
            registration.addRecipes(CoreRefineryCategory.TYPE,
                    Minecraft.getInstance().level.getRecipeManager().getAllRecipesFor(ModRecipes.CORE_REFINERY_TYPE.get()));
        }
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalyst(ModItems.CORE_REFINERY_ITEM.get(), CoreRefineryCategory.TYPE);
    }
}
