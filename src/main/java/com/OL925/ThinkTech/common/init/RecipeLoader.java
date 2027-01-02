package com.OL925.ThinkTech.common.init;

import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import com.OL925.ThinkTech.Recipe.*;
import com.OL925.ThinkTech.common.Material.ThTMaterial;

import bartworks.system.material.WerkstoffLoader;
import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.OrePrefixes;
import gregtech.api.util.GTModHandler;


public class RecipeLoader {

    public RecipeLoader() {
        new MaterialsRecipePool().loadRecipes();
        new implosionGeneratorFlueRecipe().loadFuelRecipes();
        new ItemRecipePool().loadRecipes();
        new OtherRecipePool().loadRecipes();
        new MachineRecipePool().loadRecipes();
        MeltSpinningRecipes.register();
        StageComponentRecipes.register();
        MaskWriterRecipes.register();
        ProjectionStepperRecipes.register();
        GTModHandler.addCraftingRecipe(
            GTModHandler.getIC2Item("miningPipe", 8L),
            GTModHandler.RecipeBits.BITS_STD,
            new Object[] { "PPP", "h w", "PPP", 'P', "plateDoubleIron" });
    }

    public static void registerRecipe() {
        GTModHandler.addCraftingRecipe(
            ThTList.Kiln.get(1),
            new Object[] { "CCC", "CMC", "CCC", 'M', ItemList.Hull_Bronze_Bricks, 'C', ItemList.Firebrick.get(1) });
        GTModHandler.addCraftingRecipe(
            ThTList.ThermalDrill.get(1),
            new Object[] { "BBB", "GRG", "BBB", 'B', "plateBronze", 'G', "gearGtIron", 'R',
                new ItemStack(Items.redstone) });
    }

    public static void registerSmelting() {
    }

    public static void registerFuel() {
        GameRegistry.registerFuelHandler(fuel -> {
            Item item = fuel.getItem();
            if (item == ThTList.BRIQUETTE.getItem()) return 12_800;

            // BartWorks shares each prefix's item across materials. Damage selects the material.
            if (fuel.getItemDamage() != ThTMaterial.methaneClathrate.getmID()) return 0;
            final int crystal = 25_600;
            if (item == WerkstoffLoader.items.get(OrePrefixes.gem) || item == WerkstoffLoader.items.get(OrePrefixes.dust))
                return crystal;
            if (item == WerkstoffLoader.items.get(OrePrefixes.crushed)) return crystal / 2;
            if (item == WerkstoffLoader.items.get(OrePrefixes.dustSmall)) return crystal / 4;
            if (item == WerkstoffLoader.items.get(OrePrefixes.dustTiny)) return crystal / 9;
            if (item == Item.getItemFromBlock(WerkstoffLoader.BWBlocks)) return crystal * 10;
            return 0;
        });
    }
}
