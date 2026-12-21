/*
 * Copyright (C) 2018 BARBOTIN Nicolas
 */

package net.montoyo.wd.client.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.montoyo.wd.utilities.Log;

import java.util.ArrayList;
import java.util.stream.IntStream;


public class RenderRecipe extends Screen {
    public RenderRecipe() {
        super(Component.nullToEmpty(null));
    }

    private static class NameRecipePair {

        private final String name;
        private final ShapedRecipe recipe;

        private NameRecipePair(String n, ShapedRecipe r) {
            this.name = n;
            this.recipe = r;
        }

    }

    private static final Identifier CRAFTING_TABLE_GUI_TEXTURES = Identifier.withDefaultNamespace("textures/gui/container/crafting_table.png");
    private static final int SIZE_X = 176;
    private static final int SIZE_Y = 166;
    private int x;
    private int y;

    private final ItemStack[] recipe = new ItemStack[3 * 3];
    private ItemStack recipeResult;
    private String recipeName;
    private final ArrayList<NameRecipePair> recipes = new ArrayList<>();


    @Override
    public void init() {
        x = (width - SIZE_X) / 2;
        y = (height - SIZE_Y) / 2;
        if (minecraft.getSingleplayerServer() == null) {
            onClose();
            return;
        }

        for(RecipeHolder<?> recipeHolder : minecraft.getSingleplayerServer().getRecipeManager().getRecipes()) {
            Identifier regName = recipeHolder.id().identifier();

            if(regName != null && regName.getNamespace().equals("webdisplays")) {
                if(recipeHolder.value() instanceof ShapedRecipe shapedRecipe)
                    recipes.add(new NameRecipePair(regName.getPath(), shapedRecipe));
                else
                    Log.warning("Found non-shaped recipe %s", regName.toString());
            }
        }

        Log.info("Loaded %d recipes", recipes.size());
        nextRecipe();
    }
    
    @Override
    public void extractRenderState(GuiGraphicsExtractor context) {
        extractBackground(context);
        context.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, CRAFTING_TABLE_GUI_TEXTURES, x, y, 0, 0, SIZE_X, SIZE_Y, 256, 256);
        for(int sy = 0; sy < 3; sy++) {
            for(int sx = 0; sx < 3; sx++) {
                ItemStack is = recipe[sy * 3 + sx];

                if(is != null) {
                    int x = this.x + 30 + sx * 18;
                    int y = this.y + 17 + sy * 18;

                    context.item(is, x, y);
                    context.itemDecorations(font, is, x, y);
                }
            }
        }

        if(recipeResult != null) {
            context.item(recipeResult, x + 124, y + 35);
            context.itemDecorations(font, recipeResult, x + 124, y + 35);
        }

//        GlStateManager.enableLighting();

    }

    private void setRecipe(ShapedRecipe recipe) {
        IntStream.range(0, this.recipe.length).forEach(i -> this.recipe[i] = null);
        var ingredients = recipe.getIngredients();
        int pos = 0;

        for(int y = 0; y < recipe.getHeight(); y++) {
            for(int x = 0; x < recipe.getWidth(); x++) {
                this.recipe[y * 3 + x] = ingredients.get(pos++).flatMap(ingredient -> ingredient.items().findFirst())
                        .map(ItemStack::new).orElse(ItemStack.EMPTY);
            }
        }
        recipeResult = recipe.assemble(net.minecraft.world.item.crafting.CraftingInput.EMPTY);
    }

    private void nextRecipe() {
        if(recipes.isEmpty())
            minecraft.gui.setScreen(null);
        else {
            NameRecipePair pair = recipes.remove(0);
            setRecipe(pair.recipe);
            recipeName = pair.name;
        }
    }

    @Override
    public boolean mouseClicked(net.minecraft.client.input.MouseButtonEvent event, boolean doubleClick) {
        nextRecipe();
        return true;
    }
}
