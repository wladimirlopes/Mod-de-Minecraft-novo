# Diamante Vermelho (Red Diamond) — Forge 1.20.1

Mod para Minecraft Java 1.20.1 (Forge 47.3.0, Java 17).

## Como compilar (gera o .jar)
1. Baixe o MDK oficial do Forge 1.20.1-47.3.0 em https://files.minecraftforge.net/ e extraia.
2. Copie para esta pasta os arquivos do MDK: `gradlew`, `gradlew.bat` e a pasta `gradle/` (wrapper).
3. Nesta pasta, rode: `./gradlew build` (Windows: `gradlew.bat build`).
4. O mod aparece em `build/libs/reddiamond-1.0.0.jar`. Coloque em `.minecraft/mods`.
   (Para testar direto: `./gradlew runClient`.)

## Como obter o item
Receita: diamante no centro + 8 blocos de redstone ao redor. No criativo: aba "Diamante Vermelho".

## Estágios (segundos com o diamante no inventário)
| Estágio | Tempo | O que libera |
|---|---|---|
| 1 Despertar | 0 | bênçãos aleatórias + atributos leves |
| 2 Sintonia | 5 min | atributos maiores + menu de poderes (G): Força, Resistência, Agilidade (30s, recarga 90s) |
| 3 Ascensão | 15 min | Asas Rubras (equipe no peito) + impulso com V durante o planeio |
| 4 Fusão | 30 min | Armadura Rubra (60s, recarga 180s) com asas e os 3 efeitos automáticos |

## Teclas (reconfiguráveis)
H = tela de conexão · G = menu de poderes · V = impulso das asas

## Comandos de teste (OP)
- `/reddiamond stage <1-4>` (precisa estar com o diamante no inventário; use `/give @s reddiamond:red_diamond`)
- `/reddiamond points <segundos>`
- `/reddiamond reset`

Balanceamento: constantes no topo de `BondManager.java` e `BondData.THRESHOLDS`.
Texturas são provisórias (geradas por script); substitua em `src/main/resources/assets/reddiamond/textures`.

## Build sem instalar nada (GitHub Actions)
1. Crie um repositório no GitHub e envie o conteúdo desta pasta (incluindo `.github`).
2. Aba Actions > "Build mod" > aguarde terminar > baixe o artefato `reddiamond-jar`.
3. Extraia o `reddiamond-1.0.0.jar` e coloque em `.minecraft/mods`.
Funciona em qualquer launcher (inclusive não oficiais) que rode Forge 1.20.1.
