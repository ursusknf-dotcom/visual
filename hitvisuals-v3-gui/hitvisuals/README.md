# Hit Visuals (Fabric 1.21.4)

Moduly: hit color, hit sound, particle, hitmarker, screen flash, custom crosshair, target HUD, kill effects.

## Menu
Prawy Shift otwiera GUI (zmienisz w Controls). Zakladki po lewej, podglad na zzywo po prawej.
Wszystko zapisuje sie do `config/visuals.json` po zamknieciu menu.
Klawisz `]` przeladowuje plik JSON bez restartu.

## Build
GitHub Actions (zakladka Actions -> artifact hitvisuals-jar) albo lokalnie `gradle build` (Java 21, Gradle 8.12).

## Menu (v3)

Otwierasz prawym Shiftem (klawisz zmienisz w Controls).

- **Cards**: siatka kart z zakladkami kategorii. Przycisk na karcie wlacza/wylacza modul, klik w karte lub w trzy kropki otwiera ustawienia.
- **Columns**: waskie panele z przelacznikami. Lewy klik wlacza/wylacza, prawy klik otwiera ustawienia.
- Pole **Search** filtruje moduly, przelacznik Cards/Columns jest na dole.
