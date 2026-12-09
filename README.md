# GLA Client — Android ARM64 Alpha

Aplicativo Android independente com núcleo C++ ARM64 e ferramentas locais de planejamento de construção.

## O que funciona nesta alpha

### AutoMapArt — planejador local
- Importa imagem pela seleção de arquivos do Android.
- Dimensiona em grades de 1×1, 2×2 ou 3×5 mapas (128 pixels por mapa).
- Converte pixels opacos para uma paleta aproximada de blocos.
- Ignora pixels transparentes.
- Permite definir a coordenada exata do primeiro bloco (X/Y/Z) e girar a arte em passos de 90°.
- Exporta um CSV com as coordenadas e outro com a quantidade de materiais em `Downloads/GLA Client`.

### AutoBuild — importador Sponge
- Importa schematics Sponge v2/v3 em NBT gzip, zlib ou sem compressão.
- Lê dimensões, paleta e BlockData.
- Ignora blocos de ar, preserva a posição relativa e as propriedades presentes no identificador do bloco.
- Permite origem exata e rotação.
- Exporta um CSV de colocação e um CSV de materiais em `Downloads/GLA Client`.
- Impõe limites de tamanho para proteger a memória do telefone.

### Núcleo nativo
- O C++ é compilado para Android ARM64 como `libgla_build_core.so`.
- O Java carrega a biblioteca via JNI e utiliza a transformação de coordenadas nativa.
- Os testes C++ de host cobrem origem sem deslocamento, rotação, transparência, quantidade de stack e escala de schematic.

### Abertura do Minecraft
- O botão de abertura inicia o pacote oficial instalado `com.mojang.minecraftpe`, quando encontrado.

## Limites importantes — ainda não é um cliente in-game completo

Esta versão **não** lê o inventário real do Minecraft, não observa entidades, não envia colocações de blocos e não injeta módulos dentro do processo do jogo. Portanto, AutoBuild ainda gera um plano; AutoMapArt ainda gera um plano. ESP, KillAura, AutoTotem, MobAura, Xray, Freecam e Night Vision ainda não estão implementados em jogo.

O núcleo C++ e o importador são peças reais reutilizáveis para a integração futura, mas não substituem uma ponte documentada e funcional com o runtime Minecraft Bedrock. O UNIVERSAL documenta scripts para o próprio runtime UNIVERSAL; sua documentação não fornece, por si só, o runtime para incorporar em outro APK. Os arquivos extraídos do Gayto que temos disponíveis são binários compilados, não o código-fonte dos módulos.

Não se distribui uma cópia modificada do Minecraft. A aplicação abre a instalação do jogo que o usuário já possui. Não há patch de proteção do jogo, bypass de anti-cheat ou alteração de memória protegida.

## Build

GitHub Actions compila um APK debug ARM64 e executa os testes C++ no runner. Um build concluído valida a compilação, não a conexão in-game.

- Projeto: https://github.com/ssappy956-cloud/GLA-Client
