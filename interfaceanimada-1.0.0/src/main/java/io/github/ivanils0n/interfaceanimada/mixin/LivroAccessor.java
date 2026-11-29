package io.github.ivanils0n.interfaceanimada.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Livro de receitas da tela, para o painel e o personagem abrirem espaço quando ele está aberto. */
@Mixin(AbstractRecipeBookScreen.class)
public interface LivroAccessor {
	@Accessor("recipeBookComponent")
	RecipeBookComponent<?> interfaceanimada$livro();
}
