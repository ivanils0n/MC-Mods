package io.github.ivanils0n.interfaceanimada;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.core.BlockPos;

/**
 * Abre o jogo de verdade, monta um palco de pedra onde o jogador nasceu e abre cada bloco de 3 blocos de distância
 * (o personagem caminha até ele), tirando prints no meio e no fim da cena, numa reação e no inventário.
 */
public class ClientShots implements FabricClientGameTest {
	private BlockPos o;

	@Override
	public void runTest(ClientGameTestContext context) {
		try (TestSingleplayerContext sp = context.worldBuilder().setUseConsistentSettings(false)
				.adjustSettings(s -> s.setAllowCommands(true)).create()) {
			context.waitTicks(40);
			sp.getServer().runCommand("time set 6000");
			sp.getServer().runCommand("weather clear");
			sp.getServer().runCommand("gamemode survival @a");
			context.runOnClient(mc -> mc.options.chatVisibility().set(net.minecraft.world.entity.player.ChatVisiblity.HIDDEN));
			BlockPos p = context.computeOnClient(mc -> mc.player.blockPosition());
			o = new BlockPos(p.getX(), 160, p.getZ());
			cmd(sp, "fill %d %d %d %d %d %d stone", -8, -1, -8, 8, -1, 8);
			cmd(sp, "setblock %d %d %d oak_log", -5, 0, -5);
			cmd(sp, "setblock %d %d %d oak_log", 5, 0, -5);
			sp.getServer().runCommand("give @p diamond 5");
			sp.getServer().runCommand("give @p oak_log 2");
			for (String peca : new String[] {"chest", "legs", "feet", "head"})
				sp.getServer().runCommand("item replace entity @p armor." + peca + " with diamond_" + switch (peca) {
					case "chest" -> "chestplate"; case "legs" -> "leggings"; case "feet" -> "boots"; default -> "helmet"; });
			cena(context, sp, "crafting_table", "1_bancada");
			cena(context, sp, "furnace[lit=true,facing=south]", "2_fornalha");
			cena(context, sp, "chest[facing=south]", "3_bau");
			cena(context, sp, "chest[facing=south]", "3b_bau_alto_peito", 1);
			cena(context, sp, "chest[facing=south]", "3c_bau_alto_cabeca", 2);
			cena(context, sp, "anvil[facing=east]", "4_bigorna");
			cena(context, sp, "enchanting_table", "5_encantamento");

			ir(context, sp, 0, 3, 0);
			context.getInput().pressKey(opt -> opt.keyInventory);
			for (int i = 1; i <= 5; i++) {
				context.waitTicks(3);
				context.takeScreenshot("interfaceanimada_6_inventario_virando_" + i);
			}
			context.waitTicks(20);
			context.getInput().setCursorPos(100, 100);
			context.waitTicks(4);
			context.takeScreenshot("interfaceanimada_6_inventario_mouse_canto");
			context.getInput().setCursorPos(1200, 650);
			context.waitTicks(4);
			context.takeScreenshot("interfaceanimada_6_inventario_mouse_outro_canto");
			clicar(context, 8 + 8, 142 + 8); // pega o diamante
			context.runOnClient(mc -> {});
			double[] canto = context.computeOnClient(mc -> new double[] {mc.getWindow().getScreenWidth() * 0.18, mc.getWindow().getScreenHeight() * 0.55});
			context.getInput().setCursorPos(canto[0], canto[1]);
			context.waitTicks(4);
			context.takeScreenshot("interfaceanimada_6_inventario_item_fora_do_painel");
			clicar(context, 8 + 8, 142 + 8); // devolve
			livro(context, "interfaceanimada_6_inventario_livro");
			context.setScreen(() -> null);
			context.waitTicks(20);

			context.setScreen(() -> new net.minecraft.client.gui.screens.options.OptionsScreen(null, net.minecraft.client.Minecraft.getInstance().options, true));
			context.waitTicks(5);
			context.takeScreenshot("interfaceanimada_0_menu_opcoes");
			context.setScreen(() -> null);
			context.waitTicks(5);

			// criativo: o mesmo palco no inventário
			sp.getServer().runCommand("gamemode creative @a");
			context.waitTicks(10);
			context.getInput().pressKey(opt -> opt.keyInventory);
			context.waitTicks(45);
			context.takeScreenshot("interfaceanimada_7_criativo");
			context.setScreen(() -> null);
			context.waitTicks(20);
			sp.getServer().runCommand("gamemode survival @a");

			// terceira pessoa: a câmera sai de trás do personagem
			context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_BACK));
			cena(context, sp, "crafting_table", "8_terceira_pessoa");
			ir(context, sp, 0, 3, 0);
			context.getInput().pressKey(opt -> opt.keyInventory);
			for (int i = 1; i <= 5; i++) {
				context.waitTicks(3);
				context.takeScreenshot("interfaceanimada_8_terceira_pessoa_inventario_virando_" + i);
			}
			context.waitTicks(20);
			context.takeScreenshot("interfaceanimada_8_terceira_pessoa_inventario");
			context.setScreen(() -> null);
			context.waitTicks(20);
			context.runOnClient(mc -> mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON));

			// parede onde ficaria a câmera da bancada: a cena escolhe outro ângulo (por cima do ombro)
			cmd(sp, "fill %d %d %d %d %d %d stone", -4, 0, -2, 4, 3, -2);
			cena(context, sp, "crafting_table", "9_parede");
			cmd(sp, "fill %d %d %d %d %d %d air", -4, 0, -2, 4, 3, -2);
		}
	}

	/** Abre o livro de receitas da tela atual e tira um print (o painel e o personagem abrem espaço). */
	private static void livro(ClientGameTestContext context, String nome) {
		context.runOnClient(mc -> {
			if (mc.gui.screen() instanceof io.github.ivanils0n.interfaceanimada.mixin.LivroAccessor l) l.interfaceanimada$livro().toggleVisibility();
		});
		context.waitTicks(15);
		context.takeScreenshot(nome);
		context.runOnClient(mc -> {
			if (mc.gui.screen() instanceof io.github.ivanils0n.interfaceanimada.mixin.LivroAccessor l) l.interfaceanimada$livro().toggleVisibility();
		});
	}

	/** Comando com coordenadas relativas ao palco (trios x, y, z). */
	private void cmd(TestSingleplayerContext sp, String fmt, int... xyz) {
		Object[] a = new Object[xyz.length];
		for (int i = 0; i < xyz.length; i++) a[i] = xyz[i] + (i % 3 == 0 ? o.getX() : i % 3 == 1 ? o.getY() : o.getZ());
		sp.getServer().runCommand(String.format(fmt, a));
	}

	/** Leva o jogador até o palco (x, z relativos), olhando para o norte e para baixo. */
	private void ir(ClientGameTestContext context, TestSingleplayerContext sp, int x, int z, float pitch) {
		sp.getServer().runCommand(String.format(java.util.Locale.ROOT, "tp @p %.1f %d %.1f", o.getX() + x + 0.5, o.getY(), o.getZ() + z + 0.5));
		context.waitTicks(10);
		context.runOnClient(mc -> {
			mc.player.setYRot(180);
			mc.player.setXRot(pitch);
		});
		context.waitTicks(5);
	}

	/** Bloco no centro do palco, jogador a 3 blocos olhando para ele; abre, espera, reage e fecha. */
	private void cena(ClientGameTestContext context, TestSingleplayerContext sp, String bloco, String nome) {
		cena(context, sp, bloco, nome, 0);
	}

	/** Bloco a y blocos do chão (em cima de pedras), para as posturas de bloco alto. */
	private void cena(ClientGameTestContext context, TestSingleplayerContext sp, String bloco, String nome, int y) {
		for (int i = 0; i < y; i++) cmd(sp, "setblock %d %d %d stone", 0, i, 0);
		cmd(sp, "setblock %d %d %d " + bloco, 0, y, 0);
		ir(context, sp, 0, 3, y == 0 ? 20 : y == 1 ? 2 : -18);
		context.getInput().pressKey(opt -> opt.keyUse);
		context.waitTicks(6);
		context.takeScreenshot("interfaceanimada_" + nome + "_a_caminhando");
		context.waitTicks(40);
		context.takeScreenshot("interfaceanimada_" + nome + "_b_pose");
		if (nome.contains("bau")) mouseNoDiamante(context, nome);
		if (nome.equals("1_bancada")) craftar(context, sp);
		if (nome.contains("fornalha") || nome.contains("bau_alto")) {
			context.runOnClient(mc -> Cena.mao(false));
			context.waitTicks(5);
			context.takeScreenshot("interfaceanimada_" + nome + "_b5_mao_no_bloco");
			context.waitTicks(10);
		}
		if (nome.equals("1_bancada")) livro(context, "interfaceanimada_1_bancada_b3_livro");
		context.runOnClient(mc -> Cena.reagir());
		context.waitTicks(3);
		context.takeScreenshot("interfaceanimada_" + nome + "_c_reacao");
		context.waitTicks(4);
		context.takeScreenshot("interfaceanimada_" + nome + "_d_reacao");
		context.setScreen(() -> null);
		context.waitTicks(20);
		for (int i = 0; i <= y; i++) cmd(sp, "setblock %d %d %d air", 0, i, 0);
	}

	/** Mouse em cima do diamante (1º espaço da hotbar na tela do baú), no lugar onde ele aparece depois de deslocado e inclinado: a dica deve aparecer. */
	private void mouseNoDiamante(ClientGameTestContext context, String nome) {
		double[] px = context.computeOnClient(mc -> {
			int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
			float gx = (w - 176) / 2 + 16, gy = (h - 168) / 2 + 151;
			org.joml.Vector2f v = Painel.naJanela(gx / w, gy / h);
			return new double[] {v.x * mc.getWindow().getScreenWidth(), v.y * mc.getWindow().getScreenHeight()};
		});
		context.getInput().setCursorPos(px[0], px[1]);
		context.waitTicks(3);
		context.takeScreenshot("interfaceanimada_" + nome + "_b2_mouse_no_diamante");
	}
	/** Clique de verdade (mouse do jogo) no ponto da GUI (x, y) da tela de 176x166, já deslocado e curvado no painel. */
	private static void clicar(ClientGameTestContext context, int gx, int gy) {
		double[] px = context.computeOnClient(mc -> {
			int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
			float x = (w - 176) / 2 + gx, y = (h - 166) / 2 + gy;
			org.joml.Vector2f v = Painel.naJanela(x / w, y / h);
			return new double[] {v.x * mc.getWindow().getScreenWidth(), v.y * mc.getWindow().getScreenHeight()};
		});
		context.getInput().setCursorPos(px[0], px[1]);
		context.waitTicks(2);
		context.getInput().pressMouse(org.lwjgl.glfw.GLFW.GLFW_MOUSE_BUTTON_LEFT);
		context.waitTicks(3);
	}

	/** Na bancada: tronco do 2º espaço da hotbar para a grade, pega as tábuas do resultado e solta no inventário. */
	private static void craftar(ClientGameTestContext context, TestSingleplayerContext sp) {
		clicar(context, 8 + 18 + 8, 142 + 8);   // tronco na hotbar
		clicar(context, 30 + 8, 17 + 8);         // grade
		context.waitTicks(5);
		clicar(context, 124 + 8, 35 + 8);        // resultado
		clicar(context, 8 + 4 * 18 + 8, 84 + 8); // espaço vazio do inventário
		context.waitTicks(5);
		String r = context.computeOnClient(mc -> {
			int tabuas = 0;
			for (int i = 0; i < mc.player.getInventory().getContainerSize(); i++) {
				net.minecraft.world.item.ItemStack s = mc.player.getInventory().getItem(i);
				if (s.is(net.minecraft.world.item.Items.OAK_PLANKS)) tabuas += s.getCount();
			}
			return "tabuas=" + tabuas + " cursor=" + mc.player.containerMenu.getCarried();
		});
		System.out.println("PALCO TESTE craft: " + r);
		context.takeScreenshot("interfaceanimada_1_bancada_b4_craft");
	}
}
