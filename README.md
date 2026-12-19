# MC-Mods

Mods Fabric para Minecraft. Cada pasta `<mod>-<versão>/` é um mod independente.

| Mod | Pasta | Minecraft |
|-----|-------|-----------|
| Mob Health Bar | `mobhealthbar-1.2.1/` | 26.2 e 26.3+ (Fabric, só cliente) |
| Altar de Teleporte | `tpaltar-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Altar de Teleporte | `tpaltar-1.0.0/` | 26.2 e 26.3+ (Fabric, servidor ou singleplayer, requer Fabric API) |
| Baú Central | `smartchest-1.2.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Baú Central | `smartchest-1.1.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Golem de Cobre Inteligente | `coppergolem-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Golem de Cobre Inteligente | `coppergolem-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Autômato | `automato-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Autômato | `automato-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Saco do Ender | `sacoender-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Saco do Ender | `sacoender-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Coletor | `coletor-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Coletor | `coletor-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Túmulo | `tumulo-1.1.0/` | 26.4 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Túmulo | `tumulo-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Mochilas | `mochilas-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API; Polymer e SGUI já vêm dentro) |
| Lenhador | `lumberjack-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| ChunkMap | `chunkmap-1.2.0/` | 26.4 (Fabric, só cliente, requer Fabric API) |
| ChunkMap (versão antiga) | `chunkmap-1.1.0/` | 26.2 (Fabric, só cliente, requer Fabric API) |
| Fornalha Industrial | `fornalha-1.0.0/` | 26.2 (Fabric, servidor ou singleplayer, requer Fabric API) |
| Interface Animada | `interfaceanimada-1.0.0/` | 26.2 (Fabric, só cliente, requer Fabric API) |

## Releases

Cada mod e versão tem um release `<mod_id>-<versão>` (ex.: `tpaltar-1.0.0`) com o .jar de cada versão do Minecraft e, se o mod tem resource pack, o `<mod_id>-pack-<sha1>.zip`. O CI cria tudo sozinho a cada push na `main`.

Mod novo: pasta `<mod>-<versão>/` com `build.gradle` e `gradle.properties` (`mod_id`, `mod_version`). Com resource pack (`src/pack/`), o link no código é `releases/download/<mod_id>-` + versão do mod (sem o `+mc...`) + `/<mod_id>-pack-<sha1>.zip`, como em `TpAltar.modVersion()`.

## Altar de Teleporte

Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo.

- **Receita** (bancada): pedra lisa ×3 em cima; pedra lisa, ender pearl, pedra lisa no meio; obsidiana ×3 embaixo. Aparece no livro de receitas quando o jogador pega uma ender pearl.
- **Colocar**: clique no chão com o altar; abre uma tela de bigorna para digitar o nome (até 24 letras, único por dimensão). Clique na ender pearl do resultado para confirmar ou feche a tela para desistir. Precisa de 3 blocos livres de altura.
- **Abastecer**: abra o menu do altar e coloque ender pearls nos 4 espaços da última fileira (até 64); dá para tirar de volta do mesmo jeito. Cada viagem **até** este altar gasta 2 (32 viagens). O estoque é compartilhado por todos.
- **Viajar**: clique no altar → lista dos outros altares da mesma dimensão → clique no destino. Não há limite de altares: acima de 45 destinos a lista ganha páginas (setas nas pontas da última fileira). Sem 2 pérolas no destino, a viagem é recusada. Saída e chegada soltam partículas roxas.
- **Em uso**: o olho gira para encarar o jogador mais próximo (até 16 blocos) e muda de cor enquanto alguém está com o menu aberto; nesse tempo ninguém mais abre o menu daquele altar.
- **Remover**: quebre a base de obsidiana. Com picareta de diamante ou netherite o altar e as pérolas guardadas voltam; com qualquer outra coisa ele se despedaça sem dropar nada.
- **Visual (obelisco rúnico)**: obelisco com runas que acendem em onda, quatro cristais girando em volta e um olho 3D flutuante (verde parado, roxo em uso). Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack ao jogador quando ele entra (só pergunta na primeira vez; atualiza sozinho quando a textura muda). O item do altar vira um obelisco 3D em miniatura e os destinos da lista viram olhos rúnicos (aberto: com carga; fechado: sem ender pearls) e as telas do altar e de nome ganham fundo próprio (os vidros da fileira de pérolas ficam invisíveis). Quem recusar vê o visual simples (pedra lisa, pérola, olho do fim e telas vanilla). As texturas são geradas por `arte/gerar.py`.
- **Desempenho**: altares sem jogador a 48 blocos ficam parados (sem giro, animação ou partículas); as animações são interpoladas pelo cliente (1 atualização a cada 2 s por altar) e as mudanças de pérolas são gravadas no máximo 1 vez por segundo.
- Cada dimensão tem sua própria lista. Os dados ficam em `<mundo>/tpaltar.json`, fora do save do Minecraft. A decoração (coluna, tampo, olho) nunca é salva no mapa: sem o mod, sobra só uma obsidiana comum; com o mod, ela é recriada sozinha. Sobras de versões antigas são apagadas automaticamente.

## Baú Inteligente

Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo.

- **Receitas** (bancada): **Baú Inteligente** = 8 obsidianas em volta de um baú. **Vinculador** = 8 ender pearls em volta de uma vara de blaze. Aparecem no livro de receitas ao pegar obsidiana / vara de blaze.
- **Colocar**: clique no chão com o Baú Inteligente. Ele fica virado para você e nunca se junta com baús vizinhos.
- **Vincular**: clique no Baú Inteligente com o Vinculador (ele passa a "apontar" para esse baú) e depois clique nos baús e barris que quer ligar; clicar de novo num baú ligado o desliga. Baú duplo entra inteiro com um clique. Limites: mesma dimensão, até 64 baús e distância:
  - **1.1.0** (26.2): sem limite de blocos; o baú precisa estar dentro da distância de visão (a menor entre a do servidor e a do jogador, em chunks) contada a partir do Baú Inteligente, senão aparece "Baú muito longe". Se a distância de visão diminuir depois, os baús que ficarem fora continuam ligados, mas não aparecem: ao abrir o Baú Inteligente aparece quantos estão fora, e eles voltam quando a área estiver carregada de novo. Desligar sempre funciona. Segurando o Vinculador você vê partículas nos baús ligados.
- **Usar**: clique no Baú Inteligente. A tela junta os itens de todos os baús ligados (itens iguais somados; o número no espaço vai até 99 e o total exato aparece ao passar o mouse).
  - Clique: pega um pack · botão direito: metade · Shift+clique: direto para o inventário.
  - Guardar: solte um item em qualquer espaço da grade, Shift+clique num item do seu inventário ou use o botão **Guardar inventário** (tudo menos a hotbar). Primeiro completa pilhas iguais, depois usa espaços vazios. Se os baús ligados estiverem cheios, nada é guardado e o item fica com você.
  - Barra de baixo: ◀ página ▶ · **pesquisar** (abre uma caixa de texto; o resultado mostra ao vivo o que foi achado; botão direito limpa) · **ordenar** (quantidade, nome, mod/id) · **guardar inventário** · **baús ligados** (fecha a tela e marca os baús com partículas).
- **Pesquisa no idioma do jogo**: acha pelo nome no idioma de cada jogador, pelo nome em inglês e pelo id do item, sem diferenciar acentos ("pa" acha "Pá"). Em singleplayer usa o idioma do próprio jogo. No servidor dedicado, o arquivo de idioma do jogador é baixado uma vez da Mojang (conferido pelo SHA-1) e guardado em `<mundo>/smartchest-lang/`; sem internet, a pesquisa usa inglês e id.
- **Quebrar**: como a obsidiana, só volta com picareta de diamante ou netherite. Os vínculos são apagados: ao colocar de novo, é preciso vincular os baús outra vez. Nenhum item se perde (eles sempre ficam nos baús normais).
- **Visual (Obsidiana do End)**: o baú e o Vinculador ("Chave do End") têm textura própria, e a tela ganha fundo escuro com botões. Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack ao jogador. Quem recusar vê obsidiana, vara de blaze e a tela de baú comum (com flechas, livro, comparador, funil e laço como botões). As texturas são geradas por `arte/gerar.py`.
  - **1.1.0** (26.2): os itens do mod usam modelos próprios (`smartchest:*`), então a textura do mod vale mesmo com outros resource packs ativos, e os itens vanilla (livro, flecha, funil...) continuam com o pack do jogador. O topo da tela do baú mostra só "filtro: ..." quando há uma pesquisa ativa. Quem recusar o pack vê o Baú Inteligente e o Vinculador sem textura (roxo e preto); os botões da tela continuam como itens vanilla.
  - **1.1.0** (26.2): a primeira fileira da tela tem abas: um encaixe de **filtro pelo item** (clique nele com um item na mão para ver só itens desse tipo; sem item, tira o filtro) e 8 categorias, baseadas nas abas do modo criativo do próprio jogo: Todos, Construção (inclui madeira, troncos e blocos funcionais como bancada, fornalha e baús), Armaduras (de jogador, cavalo, lobo...), Minérios (minério, minério bruto, lingotes, gemas e seus blocos), Redstone (o que dá ou recebe sinal: pistão, comparador, observador, ejetor, funil...), Ferramentas e combate, Comidas, sementes e poções (inclui mudas e plantas) e Ingredientes e outros. A lista mostra 36 itens por página. Aba e filtro voltam para "Todos" ao abrir o baú de novo. Passando o mouse num item aparecem o total e em quantos baús ele está (o número no item vai até 99). Os ícones das abas são os itens do próprio jogo (seguem o resource pack do jogador) e a aba ativa brilha. A ordem padrão é por nome. A rodinha do **Mouse Tweaks** tira itens (precisa de um espaço vazio no inventário; o item junta com o monte que já existe). No encaixe do filtro, as teclas 1-9 filtram pelo item daquele espaço da hotbar.
  - **1.1.0** (26.2): **pesquisa** com fundo "Céu do End". O inventário da tela vira parte do baú: os 27 espaços mostram os itens que batem com o que você digita (atualiza a cada letra) e a hotbar vira a fileira de **separados**. Pegue o item com o mouse e solte na fileira, como num baú comum (botão direito pega metade ou solta 1; Shift+clique manda o pacote direto para a fileira). O botão verde, Esc ou E levam os separados para a sua hotbar/inventário e voltam ao baú; a **seta** volta ao baú sem a pesquisa e sem os separados e o **X** limpa o texto (os separados continuam). Nada sai dos baús até confirmar, e o seu inventário de verdade nunca é tocado enquanto pesquisa.
  - **1.1.0** (26.2): **tipo de baú**: com o Vinculador, o **botão esquerdo** num baú abre uma fileira para escolher o tipo (liga o baú, se ainda não estiver ligado, ou troca o tipo): **qualquer item** (o normal, igual ao botão direito), **uma categoria** (os itens dela vão primeiro para esses baús, e nenhum outro item entra neles; se encherem, o resto vai para os baús de qualquer item) ou **só retirar** (você põe itens nele à mão; o Baú Central mostra, pesquisa e tira dele, mas nunca guarda nem organiza nada ali). O botão direito continua ligando para qualquer item e desligando.
  - **1.1.0** (26.2): botão **Organizar baús** (na barra de baixo): junta as pilhas e separa os itens por categoria, na ordem das abas, cada categoria começando num baú próprio; se não houver baús para todas, ficam em sequência.
  - **1.1.0** (26.2): **mesa de trabalho ligada**: com o Vinculador, clique numa mesa de trabalho a até 33 blocos do Baú Central (clique de novo para desligar). Ela ganha textura própria. Ao abrir, aparece uma pesquisa (a mesma tela de digitar do Baú Central) com tudo o que dá para craftar com os itens dos baús ligados e do seu inventário (passe o mouse para ver os ingredientes). Clicar num item abre a mesa, com tela tematizada, já com a receita montada com o máximo que os itens permitem (primeiro os dos baús, faltando, os do inventário); quando a grade acaba, ela é montada de novo sozinha, então dá para craftar quantos quiser. A grade é da mesa: não dá para pôr itens nela nem levá-los para a mão; clicar num item da grade tira 1 (botão direito: metade, Shift: tudo) e ele volta para os baús. Só o craftado vai para o inventário. Ao fechar, as sobras voltam de onde vieram: o que saiu do inventário volta para ele, o resto para os baús. O livro de receitas fica fechado: no lugar do botão dele há uma seta que volta para a pesquisa (o livro das outras mesas continua como o jogador deixou). Baús fora da distância de visão não entram, e aparece um aviso ao abrir a mesa.
  - **1.1.0** (26.2): o mod passa a se chamar **Baú Central** (itens antigos mudam de nome ao serem segurados), aceita até **512 baús ligados** (antes 64), a **tampa abre** enquanto alguém usa o baú, o texto de cada item mostra total, baús e **categoria**, e clicar no baú com comida, escudo ou pérola na mão não usa mais o item.
- **Desempenho**: os baús só são lidos enquanto alguém está com a tela aberta (1 vez por segundo) e nunca carregam chunks; baús ligados longe demais para estarem carregados aparecem como "longe demais agora".
- Os dados ficam em `<mundo>/smartchest.json`, fora do save do Minecraft. Sem o mod, sobra só uma obsidiana comum e os itens continuam nos baús.

## Coletor

Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo.

- **Receita** (bancada): ferro, enxada de ferro, ferro em cima; composteira, barril, composteira no meio; 3 ferros embaixo.
- **Colher**: a cada meio segundo procura plantas maduras na área (quadrado em volta do Coletor, da altura dele, 1 abaixo e 1 acima), guarda tudo o que elas soltariam e replanta com uma das sementes colhidas (sem semente na colheita, usa uma guardada). Trigo, cenoura, batata, beterraba, fungo do Nether e cacau são replantados; frutas silvestres são colhidas como pela mão (o arbusto fica); abóbora e melancia só as ligadas a um caule; cana e cacto acima da base.
- **Farinha de osso**: guardada no Coletor, ele aduba uma planta da área ainda crescendo a cada meio segundo (dá para desligar na tela).
- **Cheio**: se a colheita não couber, a planta fica no pé (nada cai no chão). Por baixo é um barril de verdade: funis tiram a colheita e põem farinha.
- **Redstone**: com sinal (alavanca, botão...) ele pausa.
- **Tela**: 27 espaços do barril e uma fileira com a situação (colhendo, esperando crescer, pausado, cheio), a área (3×3, 5×5, 7×7, 9×9 padrão, 11×11) e a farinha de osso liga/desliga (o "esperando crescer" e a farinha usam a semente, a farinha e o osso do jogo, que seguem o resource pack do jogador).
- **Quebrar**: volta o Coletor e tudo o que estava guardado.
- **Visual (Ferro e Enxada)**: pedra com faixas de ferro e uma enxada, grade de ferro sobre a terra no topo; a tela ganha fundo de pedra e ferro com a fileira de controle sobre terra e botões próprios. Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack. Quem recusar vê um barril e a tela de baú comum (vidros, o escolhido brilhando, e itens do jogo como botões). As texturas são geradas por `arte/gerar.py` e `arte/tela.py`.
- Os dados ficam em `<mundo>/coletor.json`, fora do save do Minecraft. Sem o mod, sobra um barril comum com a colheita dentro.

Versões: `coletor-1.1.0/` é a do Minecraft 26.4 (release `coletor-1.1.0`); `coletor-1.0.0/` é a do 26.2 (release `coletor-1.0.0`). As duas têm as mesmas funções e usam o mesmo arquivo `coletor.json`.

## Fornalha Industrial

Uma fornalha 3×3×3 de aço que funde vários itens de uma vez. Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo.

- **Receitas** (bancada):
  - **Casca Industrial** (rende 8): 8 pedras lisas em volta de 1 lingote de ferro.
  - **Controlador Industrial**: lingote de ferro, comparador, lingote de ferro em cima; pedra lisa, alto-forno, pedra lisa no meio; lingote de ferro, fornalha, lingote de ferro embaixo.
- **Montar**: coloque o Controlador (a frente fica virada para você). Atrás dele vai um cubo 3×3×3: o Controlador no meio da face da frente, o **núcleo** no centro do cubo e **25 Cascas Industriais** em todo o resto. Clique no Controlador: ele confere a estrutura e monta (ou diz o que falta e onde). Cada casca só pode pertencer a uma fornalha.
- **Núcleo** (bloco do centro) define o nível e a cor da textura (faixa e rebites):

  | Núcleo | Itens por vez | Velocidade | Bônus no minério bruto |
  |--------|---------------|------------|------------------------|
  | Bloco de ferro | 4 | 1,5× | 25% de 1 lingote extra |
  | Bloco de ouro | 8 | 2× | 33% |
  | Bloco de diamante | 16 | 3× | 42% |
  | Bloco de netherite | 32 | 4× | 50% |

  Trocar o bloco do centro muda o nível na hora.
- **Tela** (clique no Controlador ou em qualquer casca da fornalha montada): entrada 3×3 à esquerda, saída 3×3 à direita (só tirar), chama com a situação, barra de progresso, núcleo/nível, tanque de combustível com o espaço de combustível ao lado, XP guardado (clique para coletar), modo e liga/desliga.
  - **Combustível**: qualquer combustível do jogo vai para o tanque (até 64 baldes de lava; o balde vazio vai para a saída). Cada item fundido gasta 100 ticks de queima (metade da fornalha comum).
  - **Modo**: Tudo (receitas da fornalha, ciclo de 10 s ÷ velocidade), Minérios (só alto-forno) ou Comida (só defumador), esses dois com ciclo de 5 s ÷ velocidade. As receitas são as do jogo (datapacks valem).
  - **Redstone**: sinal no Controlador pausa.
- **Funis**: um baú ou funil em cima da casca do meio do topo abastece a fornalha (itens que ela funde vão para a entrada, combustível para o tanque) e a saída vai para um baú ou funil embaixo da casca do meio da base.
- **Quebrar**: a casca volta com picareta (a fornalha desmonta). O Controlador volta com qualquer ferramenta, com os itens guardados e o XP; o combustível do tanque se perde.
- **Visual (Aço Industrial)**: chapas de aço rebitadas com a faixa e os rebites na cor do núcleo; a frente do Controlador acende com brasa animada enquanto funde. A tela ganha fundo de aço, barra de progresso e tanque. Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack. Quem recusar vê pedra lisa, alto-forno e a tela de baú comum (pepitas e lingotes de ouro na barra, baldes no tanque). As texturas são geradas por `arte/gerar.py`.
- Por baixo são blocos do jogo: as cascas são pedras lisas e o Controlador é um barril com os itens dentro. Os dados ficam em `<mundo>/fornalha.json`, fora do save do Minecraft, e o visual nunca é salvo no mapa.

## Compilar

O GitHub Actions compila a cada push. Os `.jar` ficam em **Actions → último build → Artifacts**, um download por mod e versão do Minecraft (ex.: `mc26.2-tpaltar-1.0.0`; o de `mc26.1.2` serve para 26.1, 26.1.1 e 26.1.2). As versões ficam na matriz do `build.yml`; cada mod escolhe as suas com `ci_minecraft_versions` no `gradle.properties` (sem a linha: 26.3 e 26.2).

Localmente (Java 25): `./gradlew build` → `<pasta>/build/libs/`.

## Novo mod

Crie uma pasta `<mod>-<versão>/` com `build.gradle` e `gradle.properties` (copie do mobhealthbar). Ela entra no build automaticamente.

## Golem de Cobre Inteligente

O golem de cobre do jogo passa a trabalhar sozinho entre baús que você liga com o **Cajado do Golem** (receita: 3 barras de cobre, 1 bloco de cobre e 1 palito).

- Botão direito no golem com o cajado: liga o cajado e abre a tela de vínculos. Depois clique em baús ou barris (abre uma tela para escolher **origem**, **guardar** ou desligar).
- **Baú de cobre** = recarga: guarde barras de cobre; quando o golem enferruja, ele vai lá e usa 1 barra por nível de ferrugem (como uma passada de machado). Também dá para clicar no golem com uma barra de cobre na mão. As barras também raspam a ferrugem do próprio baú de cobre. O baú abre a tampa quando o golem mexe nele.
- **Shift + botão direito** no golem com o cajado: guarda o golem no inventário (com ferrugem, nome e baús vinculados). Botão direito no chão com ele: solta o mesmo golem.
- Ligue primeiro o baú de cobre: origem e guardar só até **33 blocos** dele (sem limite de quantidade).
- **Origem**: de onde ele pega itens. **Guardar**: para onde ele leva. Moldura com um item num baú de guardar: só entra esse item; sem moldura, qualquer item, agrupando por categoria do criativo.
- Textura por resource pack (enviado a servidores dedicados), mesmo esquema dos outros mods. Dados em `<mundo>/coppergolem.json`.

Versões: `coppergolem-1.1.0/` é a do Minecraft 26.4 (release `coppergolem-1.1.0`); `coppergolem-1.0.0/` é a do 26.2 (release `coppergolem-1.0.0`). Funcionam igual, e os vínculos e golens guardados continuam valendo na outra.

## Autômato

Um bloco que usa as ferramentas guardadas nele como um jogador parado na frente dele. Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo.

- **Receita** (bancada): barra de ferro, observador, barra de ferro em cima; barra de ferro, ejetor, barra de ferro no meio; barra de ferro, bloco de redstone, barra de ferro embaixo. Aparece no livro de receitas ao pegar um ejetor.
- **Colocar**: a frente fica virada para onde você olha (também para cima ou para baixo).
- **Tela** (clique no bloco): a fileira de cima tem 9 espaços que só aceitam ferramentas e armas (à mão ou por funil). A fileira de baixo escolhe o **alcance da quebra**, de 1 a 5 blocos à frente (começa em 1); com uma arma em uso, os mesmos botões escolhem a **espera do golpe**, de 1 a 5 segundos (começa em 1).
- **Ligar**: redstone ou alavanca direto nele. Ligado, ele usa a primeira ferramenta dos 9 espaços; quando ela quebra, passa para a próxima.
  - **Picareta, pá, enxada, tesoura**: quebram o primeiro bloco à frente dentro do alcance, na velocidade de um jogador com essa ferramenta (eficiência conta), com a rachadura aparecendo e 5 ticks de pausa entre blocos. Fortuna e toque suave valem; os drops caem no chão.
  - **Espada, maça, tridente, lança**: golpeiam o mob à frente (até 3 blocos, como o jogador): com um mob à frente, esperam o tempo escolhido (1 a 5 s) e, se ele ainda estiver lá, golpeiam; a espera recomeça a cada golpe (e nunca é menor que a recarga da arma). Golpe com a barra cheia, com encantamentos.
  - **Machado**: golpeia se houver mob à frente (com a mesma espera da arma); se não, corta o bloco dentro do alcance.
  - **Encantamentos** da ferramenta valem como num jogador: Eficiência, Fortuna, Toque Suave, Inquebrável, Afiação, Aspecto Flamejante, Repulsão, Corte Arrebatador e Pilhagem. Com Remendo, o XP coletado conserta a ferramenta antes de ir para o pote.
  - Gasta a durabilidade como um jogador. Não bate em jogadores nem em suportes de armadura. O alcance do golpe não passa de paredes.
- **XP**: as bolinhas de XP que aparecem à frente dele (dos mobs que ele mata e dos blocos que ele quebra) vão para o pote da tela, até o equivalente a 100 níveis (cheio, ficam no chão). O pote mostra quantos níveis tem (os pontos exatos aparecem ao passar o mouse) e o botão **Recolher** passa todo o XP para você (itens com Remendo nas mãos ou vestidos são consertados primeiro, como ao pegar bolinhas de XP).
- **Quebrar**: as ferramentas guardadas caem no chão e, com picareta, o Autômato volta como item.
- **Visual (Pedra e Carvalho)**: bloco de tijolos de pedra com relevo e boca em arco; ligado, a brasa no fundo tremula. A ferramenta em uso aparece de verdade saindo do arco (com o material e o brilho de encantamento dela) e dá uma batida a cada golpe ou enquanto cava. A tela ganha fundo próprio e as placas de alcance numeradas. Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack ao jogador. Quem recusar vê um ejetor comum, a tela de baú comum e flechas no lugar das placas (o número é a quantidade). As texturas são geradas por `arte/final.py`.
- Por baixo é um ejetor de verdade: os dados ficam em `<mundo>/automato.json`, fora do save do Minecraft, e o visual nunca é salvo no mapa. Sem o mod, sobra um ejetor comum com as ferramentas dentro.

Versões: `automato-1.1.0/` é a do Minecraft 26.4 (release `automato-1.1.0`); `automato-1.0.0/` é a do 26.2 (release `automato-1.0.0`). As duas usam o mesmo arquivo `automato.json`; na 26.4 não há o som de batida enquanto ele cava.

## Mochilas

Mochilas de couro (9 espaços), ferro (18), ouro (27) e diamante (54), com inventário próprio, que aparecem em 3D nas costas do jogador para todo mundo. Só no servidor: os jogadores entram com o Minecraft sem mods.

- **Instalar (servidor)**: coloque o `.jar` em `mods/` junto com o Fabric API (o Polymer e o SGUI já vêm dentro do .jar). Na primeira vez o mod liga o envio automático do resource pack do Polymer (`config/polymer/auto-host.json`, `"enabled": true`): o pack é montado ao iniciar o servidor e enviado pela mesma porta do jogo a quem entra. Atrás de proxy/Docker com outro endereço, preencha `"forced_address"` nesse arquivo (ex.: `"http://seu.servidor:25565"`).
- **Instalar (singleplayer)**: o mesmo `.jar` + Fabric API em `mods/` do jogo. As texturas carregam direto, sem resource pack.
- **Resource pack**: é gerado sozinho a cada início do servidor. Para atualizar depois de trocar texturas, reinicie o servidor. O arquivo fica em `polymer/resource_pack.zip`. As texturas e modelos são gerados por `mochilas-1.0.0/arte/gerar.py` (`python3 arte/gerar.py`).
- **Receitas** (bancada):
  - Couro: couro, linha, couro / couro, baú, couro / couro, couro, couro.
  - Melhorias (mochila + 1 bloco em qualquer lugar da grade): couro + bloco de ferro = ferro; ferro + bloco de ouro = ouro; ouro + bloco de diamante = diamante. Os itens guardados e o nome dado na bigorna continuam.
- **Usar**: segure a mochila e clique com o botão direito para colocá-la nas costas (não ocupa o peitoral; se já houver uma, as duas trocam). `/backpack` (ou `/mochila`) abre, `/backpack unequip` tira e devolve ao inventário com os itens dentro, `/backpack info` mostra nível, espaços usados e ID.
- **Admin** (op nível 2): `/backpack give <jogador> <couro|ferro|ouro|diamante>`, `/backpack reload` (relê `config/mochilas.json`).
- **Tela**: igual à de um baú, com exatamente a capacidade do nível. Shift-clique, arrastar e teclas numéricas funcionam; tudo é validado no servidor. Mochilas não entram em mochilas. Uma mochila só pode estar aberta por uma pessoa de cada vez.
- **Config** (`config/mochilas.json`): `capacidades` (múltiplos de 9, de 9 a 54; se diminuir, o que passar do limite volta para o jogador ao abrir), `soltar_ao_morrer` (padrão `true`: a mochila equipada cai no chão ao morrer, com os itens; com keepInventory ela fica) e `ativar_autohost`.
- **Onde fica salvo**: cada mochila tem um ID próprio (no item) e o inventário fica em `<mundo>/mochilas/<id>.dat`, gravado só quando muda. A mochila equipada fica salva nos dados do jogador. Cópias de um mesmo item (criativo) abrem o mesmo inventário, então não duplicam itens.
- **Visual**: um `item_display` virtual (Polymer Virtual Entity) montado no jogador; o cliente o carrega junto, sem pacotes de posição. O servidor só manda a rotação quando o corpo vira ou a pose muda (agachar, nadar, planar), e some com invisibilidade, espectador ou dormindo. O próprio dono recebe uma cópia marcada com uma cor quase branca; os shaders `item` e `entity` do resource pack (`assets/minecraft/shaders/core`, cópias dos do 26.2 com um trecho a mais) escondem essa cópia quando a câmera está a menos de 1,6 bloco: na 1ª pessoa a mochila some da tela e, ao apertar F5 (3ª pessoa), aparece de novo. Os outros jogadores sempre a veem. Com shaders do Iris a cópia do dono aparece também na 1ª pessoa. Na montagem do resource pack, os arquivos das mochilas (texturas, modelos e os shaders `item`/`entity`) são gravados por último, por cima dos de qualquer outro mod Polymer; o log avisa quando outro mod tentou trocar algum deles.

## Saco do Ender

Um saquinho que abre os **9 últimos espaços do seu baú do fim** de qualquer lugar. Só no servidor: os jogadores entram sem instalar nada. Vai na pasta `mods/` do servidor junto com o Fabric API; em singleplayer, o mesmo .jar na pasta `mods/` do jogo.

- **Receita** (bancada): uma trouxa vazia (de qualquer cor) no centro e 8 obsidianas em volta (o baú do fim usa olho do Ender no centro, então as receitas não se misturam). Trouxa com itens dentro não serve, para os itens não se perderem. Aparece no livro de receitas ao pegar uma trouxa ou obsidiana.
- **Usar**: segure o saco e clique com o botão direito (mão principal ou secundária). Abre (com som de trouxa) uma tela de baú de 1 fileira com os **9 últimos espaços** (a última fileira) do baú do fim de **quem está usando** (cada jogador vê o próprio baú). Shift+clique, arrastar e teclas numéricas funcionam como num baú. As outras duas fileiras só aparecem no baú do fim de verdade. Pela tela do saco não dá para guardar o próprio saco nesses espaços.
- **Seguro sem o mod**: o mod não guarda nada. A tela mexe direto no baú do fim do jogador, que o próprio jogo salva junto com o jogador, então o que você põe no saco já está no baú do fim. O saco é uma trouxa do jogo marcada e sem espaço próprio (não dá para pôr itens nela nem esvaziá-la como trouxa): se o mod for removido, ele vira uma trouxa chamada "Saco do Ender" que não guarda nada, e nada se perde nem quebra o mundo; ao instalar o mod de novo, volta a funcionar. Tingido, continua sendo o saco.
- **Visual (Trouxa Redonda)**: bolsinha redonda em tons escuros de preto-arroxeado, boca franzida com babado e laço lilás. Vem dentro do .jar (singleplayer) e, no servidor dedicado, o próprio mod envia o resource pack ao jogador. No baú do Ender, os 9 últimos espaços (os do saco, na última fileira) aparecem em cinza-lavanda com cantos lilás. Isso é desenhado por cima, só nesses 9 espaços e só na tela do baú do Ender: a textura do baú não é trocada, então o resto da tela (e os outros baús) segue o resource pack que você usar. Quem recusar vê uma trouxa comum e a tela normal do baú do Ender. As texturas e o modelo são gerados por `arte/gerar.py`.

Versões: `sacoender-1.1.0/` é a do Minecraft 26.4 (release `sacoender-1.1.0`); `sacoender-1.0.0/` é a do 26.2 (release `sacoender-1.0.0`). Funcionam igual, e o saco feito numa continua valendo na outra.

## Túmulo

Quando um jogador morre, os itens não caem no chão: o corpo dele fica deitado no lugar, com a skin e a armadura que vestia, guardando tudo. Só no servidor: os jogadores entram sem instalar nada. Vai na pasta `mods/` do servidor junto com o Fabric API; em singleplayer, o mesmo .jar na pasta `mods/` do jogo.

- **Morrer**: o corpo aparece no chão logo abaixo de onde o jogador morreu (no fundo da água ou da lava, se for o caso). Quem cai no vazio deixa o corpo no último lugar com chão em que pisou. O dono recebe no chat as coordenadas e o tempo. Com `keepInventory` ligado nada muda. Itens com Maldição do Desaparecimento somem como no jogo; o XP cai como no jogo.
- **Pegar os itens**: botão direito no corpo abre uma tela de baú de 6 fileiras com tudo (inventário, hotbar, armadura, mão secundária e itens que outros mods soltam na morte, como a mochila equipada). Dá só para tirar. **Shift + botão direito** pega tudo de uma vez: cada item volta para o mesmo lugar (armadura vestida, hotbar...) se estiver livre; o resto vai para qualquer espaço, e o que não couber fica no corpo. Qualquer jogador pode pegar (veja `somente_dono`).
- **Sumir**: o corpo some quando fica vazio ou quando o tempo acaba (padrão: 30 minutos de jogo, contando mesmo com ninguém por perto). O nome em cima do corpo mostra o tempo restante (amarelo nos últimos 5 minutos, vermelho no último). O corpo não apanha, não cai e não é empurrado; com `/kill` nele, os itens caem no chão.
- **Config** (`config/tumulo.json`, criado no primeiro início): `minutos` (30), `soltar_itens_ao_sumir` (`false`: o corpo some com os itens; `true`: os itens caem no chão quando o tempo acaba) e `somente_dono` (`false`: qualquer um pega; `true`: só o dono e jogadores no criativo).
- **Por baixo**: o corpo é um mannequin do jogo deitado, com a skin de quem morreu (as texturas do perfil vão junto, então aparece mesmo em servidor offline com mod de skin), alinhado de 90 em 90 graus; a área clicável são três entidades de interação pequenas ao longo do corpo, do tamanho dele. Os itens ficam em `<mundo>/tumulo.json`, fora do save do Minecraft, gravado na hora em que o túmulo aparece e sempre que alguém pega algo. Sem o mod, os corpos ficam parados no mapa (sem itens) e somem sozinhos quando o mod voltar e o túmulo já tiver acabado; os itens dos túmulos ainda abertos continuam no arquivo e voltam com o mod.

Versões: `tumulo-1.1.0/` é a do Minecraft 26.4 (release `tumulo-1.1.0`); `tumulo-1.0.0/` é a do 26.2 (release `tumulo-1.0.0`). As duas têm as mesmas funções e usam o mesmo arquivo `tumulo.json`.

## ChunkMap

Minimapa e mapa em tela cheia com waypoints e jogadores, como o Xaero, e, a partir da seed, os biomas e as estruturas do mundo, como o Chunkbase. Só no cliente: vai na pasta `mods/` do jogo junto com o Fabric API e funciona em qualquer servidor (o servidor não precisa ter nada).

Versões: `chunkmap-1.2.0/` é a do Minecraft 26.4 (release `chunkmap-1.2.0`); `chunkmap-1.1.0/` é a do 26.2 (release `chunkmap-1.1.0`). As duas têm as mesmas funções.

- **Minimapa** (canto superior esquerdo; some com o **F3**): moldura azul com o "N" do norte, você no meio (seta que gira para onde você olha), outros jogadores (cabeça da skin), mobs perto da sua altura (setinhas em pixel art apontando para onde olham: vermelho hostil, amarelo neutro, verde passivo; hostis e passivos podem ser escondidos no ⚙), itens no chão (o ícone do próprio item), waypoints (fora da área ficam na borda, apontando a direção) e os ícones das estruturas. Embaixo: coordenadas, bioma e dia/horário. Teclas `=` e `-` mudam o zoom. Segurando **TAB** (a lista de jogadores do jogo), o minimapa (e o mapa em tela cheia) fica detalhado, se "Mobs hostis" ou "Mobs passivos" estiver ligado; os itens no chão ficam maiores e cada mob perto da sua altura aparece com a cabeça do próprio modelo do jogo (borda vermelha: hostis; amarela: os outros; até 40, os mais perto por cima) e você com a cabeça da sua skin (borda azul) e a seta à frente.
- **Mapa** (tecla **M**): filtros em cima (vilas, templos, cabana de bruxa, iglu, monumento, mansão, fortaleza do End, cidade ancestral, câmaras do desafio, naufrágio, portal em ruínas, posto de saqueadores, tesouro enterrado, mina abandonada, chunks de slime, ponto de nascimento, fortaleza do Nether, bastião e cidade do End); embaixo a **seed** (campo + Aplicar), ir para X/Z, dimensão (Superfície/Nether/End), **Grade** (chunks; de longe, a cada 512 blocos), **Terreno** e **+ Waypoint**. Arraste para mover, rodinha para o zoom (de 8 pixels por bloco até 64 blocos por pixel), Espaço ou ◎ para voltar até você, setas do teclado também movem. Passando o mouse aparecem as coordenadas e o bioma do ponto, e o nome e as coordenadas de cada estrutura. **Biomas ▾** abre a lista dos biomas da dimensão: clique para destacar (os outros ficam escuros).
- **Waypoints** (tecla **B**): no jogo, marca onde você está; no mapa aberto, marca onde está o mouse (ou clique com o botão direito no mapa). Nome, X/Y/Z, 8 cores e mostrar/esconder; clique num waypoint do mapa para editar ou excluir. No mundo aparecem como alfinetes por cima do jogo, com nome e distância quando estão perto do meio da tela. Ao morrer, um ponto "Morte" com uma caveira é criado (um por dimensão); ele some sozinho quando você chega a 4 blocos do lugar. A lista completa fica no botão **Waypoints** do mapa ou direto na tecla **U**.
- **Seed**: no singleplayer já vem a do próprio mundo e usa a geração do servidor integrado (exata, inclusive com data packs). No multiplayer, digite a seed do servidor (número ou texto, como na tela de criar mundo; no servidor dá para ver com `/seed` se tiver permissão): o mod carrega a geração vanilla que vem dentro do jogo (menos de 1 s, uma vez só) e calcula tudo no seu computador. Em ⚙ escolha o **tipo de mundo** do servidor (normal, biomas grandes ou amplificado) e se os biomas são os da **superfície** ou das **cavernas** (Y 0).
- **Como as estruturas são achadas**: o mesmo código do jogo para a grade de cada tipo de estrutura (chunk candidato de cada região, frequência, distância de vilas para postos...), o sorteio entre as estruturas do mesmo grupo e a conferência de terreno e bioma do próprio jogo (vilas, postos e cidades usam a peça inicial, com os moldes que vêm dentro do jogo, também no multiplayer). As fortalezas do End usam os anéis calculados pelo próprio jogo. O teste no CI compara, chunk a chunk, o que o mod prevê com o que o servidor gera de verdade num quadrado de 8192 blocos, pelos dois caminhos (singleplayer e multiplayer), e confere o `/locate`: 754 estruturas de 12 tipos, todas certas, nenhuma a mais.
- **1.1.0**: modo caverna, TAB detalhado, minimapa some com F3, seta do jogador menor e texturas refinadas (ícones, seta, alfinete e aba do N em 32x32, com relevo e contorno).
- **Modo caverna** (tecla **K**: automático → sempre → desligado; também em ⚙): no automático liga sozinho quando você está debaixo da terra (e sempre no Nether). O minimapa passa a mostrar as cavernas na sua altura: em volta de você (raio de 6 chunks), cada coluna é lida de 2 blocos acima da sua cabeça para baixo até o chão do primeiro vão (até 24 blocos); quanto mais fundo, mais escuro, e rocha maciça fica cinza bem escuro. Conforme você desce, o mapa é refeito na nova altura, e o que já foi visto fica salvo em `chunkmap/<mundo>/cavernas/`. Os mobs perto da sua altura aparecem como pontos (vermelho: hostis). No mapa grande, a caixa **Cavernas** mostra esse mapa (já vem marcada se o modo estiver valendo).
- **Terreno explorado**: os chunks que chegam do servidor viram um mapa de verdade (cor do bloco de cima com sombra do relevo; no Nether, o chão abaixo do teto). Fica salvo em `chunkmap/<mundo>/terreno/` e aparece no minimapa sem seed, ou no mapa com **Terreno** ligado (até 8 blocos por pixel).
- **Opções** (⚙ no mapa): minimapa ligado/desligado (ou tecla própria em Controles), tamanho (64 a 160), o que o minimapa mostra (automático: biomas com seed, terreno sem), zoom, coordenadas, bioma, horário, mobs e waypoints no mundo. Ficam em `config/chunkmap.json`.
- **Arquivos**: cada mundo/servidor tem sua pasta em `.minecraft/chunkmap/` (`sp_<pasta do mundo>` ou `mp_<endereço>`) com `mundo.json` (seed, filtros, waypoints) e o terreno. Nada é gravado no mundo nem no servidor.
- **Desempenho**: biomas e estruturas são calculados em 1 a 3 threads em segundo plano (os biomas primeiro, o que está na tela antes do que saiu dela) e guardados; o desenho só usa o que já está pronto (no CI: tela cheia a 16 blocos por pixel pronta em ~1,6 s, a 64 em ~5 s). De longe os ícones não se amontoam (os mais raros ganham a vez) e aparece "Aproxime para ver todas as estruturas marcadas", como no Chunkbase. As câmaras do desafio (muito comuns) começam desligadas nos filtros.
- **Limites**: estruturas e biomas de outros mods só aparecem no singleplayer (no multiplayer o mod conhece só a geração vanilla). No mapa, o bioma é o de cada bloco de 4x4 da geração; o jogo mistura um pouco as bordas, então perto de uma divisa o F3 pode mostrar o vizinho (97% iguais no teste). Outros jogadores só aparecem no mapa enquanto o servidor os envia (perto de você). A seed de um servidor só é conhecida se alguém digitar.

## Lenhador

Quebrar um tronco de árvore derruba a árvore inteira. Vai na pasta `mods/` do servidor, junto com o Fabric API; os jogadores entram sem instalar nada. Em singleplayer, coloque o mesmo .jar na pasta `mods/` do jogo. Num servidor sem o mod, o cliente com o mod corta normalmente (a lógica é do servidor).

- **Como funciona**: no modo sobrevivência, com um **machado** e **sem agachar**, quebrar um tronco derruba todos os troncos do mesmo tipo ligados a ele (também na diagonal: galhos de acácia, carvalho-escuro e selva 2×2, mangue, cerejeira, fungos gigantes do Nether), até 256 troncos e 10 blocos para os lados.
- **Troncos colocados por jogadores** são anotados ao serem colocados e **nunca** caem em cadeia: quebrar um deles quebra só ele, e eles não servem de ponte entre a árvore e a sua casa. Uma árvore natural encostada numa construção cai sem levar os troncos colocados.
- **Só é árvore com folhas naturais** (as que o jogo gerou; folhas colocadas não contam) ou verruga/luz-cogumelo do Nether encostadas nos troncos. Protege construções feitas antes de instalar o mod e casas de vila.
- Cada tronco é quebrado como se fosse pelo próprio jogador: o machado gasta 1 por tronco (Inquebrável vale), estatísticas e fome contam, e mods de proteção de terreno podem bloquear. O corte para quando o machado fica com 1 de durabilidade. Os troncos caem todos no lugar do tronco quebrado (não ficam presos nas folhas).
- **Agachado** (Shift) ou **sem machado**: quebra só um, como no jogo normal. No criativo não derruba em cadeia. Máquinas de outros mods (jogadores falsos, como o Autômato) cortam um por vez.
- **Configuração**: `config/lumberjack.json` (exigir machado, agachar desativa, proteger o machado, exigir folhas, juntar drops, limite e raio).
- Os troncos colocados ficam em `<mundo>/lumberjack.dat`, fora do save do Minecraft: removendo o mod, nada muda no mundo. Troncos colocados antes de instalar o mod não estão anotados (as folhas naturais protegem esses casos).

## Interface Animada

Só no cliente (pasta `mods/` do jogo, junto com o Fabric API); funciona em qualquer servidor. Tudo é visual: o jogador de verdade não se move.

- **Abrir um bloco** em primeira pessoa: se você está longe, o personagem caminha até perto dele; depois faz a pose do bloco enquanto a câmera se afasta e gira em volta dele. A tela vira um painel 3D no mundo, levemente curvo e virado para o personagem, que chega voando do lado; o mouse acompanha o painel (cliques e dicas batem). A barra de itens e o fundo escurecido somem durante a cena. No fim do giro a câmera fecha um pouco o zoom e fica "respirando" de leve.
- **Cada bloco tem a sua cena** (pose, ângulo da câmera, partículas e reação):
  - **Bancada** (e tear, cortador de pedra, cartografia, crafter): inclinado com as mãos nas beiradas da mesa, câmera do outro lado da mesa. Ao pegar o item craftado, soca a bancada com o braço direito (com som).
  - **Fornalha** (alto-forno, defumador): agacha de frente para o fogo com as mãos esticadas, câmera baixa e de lado; chamas e fumaça saem da fornalha acesa. Quando um item termina de fundir (ou você pega o resultado), sopra as mãos.
  - **Baú** (barril, shulker, funil, ejetor): ajoelha com o joelho direito no chão, mãos na beirada, olhando para dentro; câmera de lado. Ao pegar um item, a mão direita entra no baú e leva o item ao bolso; ao guardar, faz o contrário.
  - **Bigorna** (mesa de ferraria, rebolo): segura um martelo 3D; a cada item criado, ergue e martela a bigorna, com faíscas e tremor de câmera.
  - **Encantamento** (suporte de poções, atril, sinalizador): braços abertos ondulando, com runas saindo das mãos para a mesa, câmera de baixo. Ao encantar, abre bem os braços, com runas e luz.
  - **Inventário** (E): fica em terceira pessoa de frente para a câmera, com as mãos na cintura e só um pouco virado para a tela, e a cabeça segue o mouse.
- **Corpo**: braços e pernas com cotovelo e joelho, tronco que inclina e gira, respiração e troca de peso; tudo segue molas suaves. Funciona também em terceira pessoa e no inventário do criativo. Com o livro de receitas aberto, o painel encolhe e o personagem vai mais para o canto. As armaduras dobram junto (com cor, acabamentos e brilho). Em todas as telas de bloco ele olha para o bloco. Se algum bloco atrapalhar a vista, a câmera vai para cima do ombro (direito, depois esquerdo), para o lado oposto ou para cima.
- **Pôr e tirar itens**: em todos os blocos com itens (menos a bancada), a mão direita vai até o bloco e leva o item ao bolso, ou o contrário ao guardar.
- **Altura do bloco**: agachar, ajoelhar e debruçar só quando o bloco está baixo. Na altura do peito ele fica em pé com as mãos no bloco; acima da cabeça, só fica em pé olhando para ele.
- **Fechar**: a câmera volta para a primeira pessoa e o personagem volta para o lugar.
- **Câmera** (Opções da Interface Animada > Câmera...): automática (ângulo de cada bloco, desviando de paredes; se tudo estiver apertado, procura em volta o lugar com mais espaço ou vai para cima), ângulo de cada bloco, ombro direito, ombro esquerdo ou desligada (a câmera não se mexe; a tela continua no painel). Também distância, altura, tremor, respiração e zoom.
- **Inventário**: ao abrir, ele vira para a câmera dando passinhos; em primeira pessoa e em terceira de costas a câmera vai para trás dele e ele dá a volta inteira até ficar de frente (a cabeça vira primeiro, o tronco puxa e os pés acompanham), e só então põe as mãos na cintura. Com o mouse fora do painel, o boneco da tela continua seguindo o ponteiro e o item que você está carregando aparece junto do ponteiro.
- **Opções**: no menu de opções do jogo, botão **Interface Animada...** logo acima de Músicas e sons. **Espaço** pula a animação de abrir (não conta enquanto digita na bigorna; muda em Controles, categoria Interface Animada).
- **Opções** (`config/interfaceanimada.json`): velocidade (0,5x a 2x), tela à direita ou à esquerda, painel curvo (desligado: reto, de frente para a câmera), caminhar até o bloco, partículas, câmera e cada cena ligada ou não.
- Criativo, telas de entidades (cavalo, aldeão) e terceira pessoa ficam como no vanilla. A câmera não atravessa paredes.
- Prints de cada cena: `./gradlew :interfaceanimada-1.0.0:runClientGameTest` (ficam em `interfaceanimada-1.0.0/build/run/clientGameTest/screenshots`).
