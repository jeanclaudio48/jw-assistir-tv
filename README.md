# JW Assistir TV

Aplicativo Android TV simples que abre a biblioteca de vídeos do JW.ORG em português do Brasil.

## Compilação pelo GitHub Actions

1. Crie um repositório GitHub chamado `jw-assistir-tv`.
2. Envie todos os arquivos desta pasta para a raiz do repositório.
3. Abra a aba **Actions**.
4. Se necessário, habilite os workflows.
5. Execute **Build JW Assistir TV APK** com **Run workflow** ou faça um push na branch `main`.
6. Ao terminar, abra a execução e baixe o artefato **JW-Assistir-TV-APK**.

O APK estará dentro do ZIP do artefato, com nome `app-debug.apk`.

## Instalação na TCL

Ative a instalação de apps de fontes desconhecidas na TV e instale o APK por USB ou por um aplicativo de transferência compatível.

## Observações

- O app abre `https://www.jw.org/pt/biblioteca/videos/`.
- A reprodução e os controles de vídeo dependem do suporte do site e do WebView instalado na TV.
- O botão de reprodução automática/aleatória é um recurso do próprio JW.ORG quando disponível em cada canal.
- Este projeto não baixa, hospeda nem altera conteúdo do JW.ORG.
