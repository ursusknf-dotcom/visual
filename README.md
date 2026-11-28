# Hit Visuals (Fabric 1.21.4)

Funkcje: kolor trafienia, hit sound, particle, animowany hitmarker, flash ekranu.

## Zbudowanie jara
**GitHub (bez instalowania):** wrzuc caly folder na GitHub -> zakladka Actions -> build -> pobierz artifact `hitvisuals-jar`.
**Lokalnie:** Java 21 + Gradle 8.12 -> `gradle build` -> jar w `build/libs/` (ten bez `-sources`).

## Uzywanie
1. Wrzuc jar do `mods/` razem z Fabric API.
2. Odpal gre raz - powstanie `config/visuals.json`.
3. Edytuj plik, w grze wcisnij `]` (zmienisz w kontrolach) zeby przeladowac bez restartu.

Dzwieki i particle: dowolne ID z vanilli, np. `minecraft:entity.arrow.hit_player`, `minecraft:block.note_block.pling`,
`minecraft:heart`, `minecraft:flame`, `minecraft:end_rod`.
