# GLA Client — Android ARM64 Alpha

Aplicativo Android independente com interface GLA e ferramentas locais de planejamento de construção.

## O que funciona nesta alpha

### AutoMapArt — planejador local
- Importa uma imagem pelo seletor de arquivos do Android.
- Dimensiona em grades de 1×1, 2×2 ou 3×5 mapas (128 pixels por mapa).
- Converte pixels opacos para uma paleta aproximada de blocos e ignora pixels transparentes.
- Permite definir a origem exata X/Y/Z e rotação em passos de 90°.
- Exporta CSV de coordenadas/blocos e CSV de materiais em Downloads/GLA Client.

### AutoBuild — importador e planejador local
- Importa Sponge .schem v2/v3 e Bedrock .mcstructure.
- Lê NBT comprimido e não comprimido dentro dos limites de segurança definidos pelo parser.
- Interpreta dimensões, paletas e índices de blocos; preserva os estados Bedrock no modelo importado.
- Permite origem exata e rotação.
- Exporta CSV de colocação e CSV de materiais em Downloads/GLA Client.

### Núcleo nativo e abertura do jogo
- C++ compilado para Android ARM64 como libgla_build_core.so.
- Java carrega a biblioteca por JNI e utiliza a transformação nativa de coordenadas.
- Botão para abrir a instalação de Minecraft já existente no dispositivo.

## O que ainda NÃO funciona em jogo
Esta alpha não lê o mundo Bedrock em tempo real, não lê posição/inventário/baús do jogador e não envia colocações de blocos. AutoMapArt e AutoBuild geram planos e arquivos CSV; não constroem automaticamente no mundo.
Também não há overlay flutuante in-game, carregador de módulos nativos, ESP, KillAura, AutoTotem, MobAura, Xray, Freecam ou Night Vision funcionais.

Gayto foi indicado como referência de interface/comportamento, mas os binários APK/.so/.dex recebidos não são código-fonte. A documentação do UNIVERSAL descreve a API de scripts do próprio runtime UNIVERSAL; ela não fornece o runtime necessário para incorporá-lo diretamente no GLA.

## Build e validação
O GitHub Actions compila um APK debug ARM64 e executa testes JVM Android e testes nativos C++.
Última validação concluída com sucesso: commit 79a9215b7baca2c981f4c16acd4d2561f5e33357.
Um build bem-sucedido comprova compilação e testes automatizados, não a integração com o jogo nem o funcionamento in-game.

Projeto: https://github.com/ssappy956-cloud/GLA-Client
