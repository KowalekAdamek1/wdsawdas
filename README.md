# TurboFPS (Fabric 1.21.11)

Ustawienia pod FPS, własne menu ESC i wyciszanie pojedynczych dźwięków.

## Funkcje
- Presety **MAX FPS / Balans / Jakość** i **Auto FPS** (dopasowuje render distance do celu)
- Osobne limity odległości: przedmioty, XP, stojaki, ramki, moby, gracze, skrzynie/tabliczki
- Cząsteczki (procent, wybuchy, dym, kopanie), pogoda, niebo, mgła, animacje tekstur
- Elementy HUD, licznik FPS, limit FPS gdy gra w tle
- Wyciszanie każdego dźwięku osobno (także już grających, np. wagonika), z wyszukiwarką
- Własne menu ESC i ekran grafiki (oryginalne nadal dostępne)

## TurboFPS a Sodium
TurboFPS **nie przepisuje renderera chunków** – to robi Sodium. Najwięcej FPS daje użycie obu modów razem.
Ekran grafiki Sodium jest osobny; ustawienia TurboFPS otworzysz z menu ESC → „Grafika / FPS”.

## Jak zbudować .jar na GitHubie
1. Załóż puste repozytorium i wgraj **zawartość** tego folderu (razem z ukrytym `.github`).
2. Wejdź w zakładkę **Actions** → build → poczekaj na zielony znaczek.
3. Pobierz artefakt **TurboFPS**, rozpakuj i wrzuć plik `.jar` do `mods/`.

Lokalnie: `./gradlew build` (Java 25 lub zgodna z Loom), wynik w `build/libs/`.

## Wymagania
Minecraft 1.21.11, Fabric Loader 0.18.1+. Fabric API nie jest potrzebne.
