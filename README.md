# Velvet Recipes

Przepisy w jednym pliku `recipes.json` (zdjęcia w `images/`), a dwa interfejsy czytają te same dane:

- **Strona** (`index.html`) – działa na GitHub Pages i da się ją zainstalować na Androidzie jako aplikację (PWA).
- **Aplikacja Android** (`android/`) – Kotlin + Jetpack Compose, pobiera `recipes.json` z GitHuba i zapisuje go lokalnie, więc działa też offline. APK buduje GitHub Actions i wrzuca do wydania „latest”.

## Dodawanie przepisu
Wystarczy dopisać obiekt do `recipes.json` (i ewentualnie zdjęcie do `images/`). Pola: `id`, `title`, `category`, `tags`, `rating` (1–3), `time`, `servings`, `image`, `ingredients`, `steps`, `notes`, `remarks`, `source`. Strona i aplikacja pokażą zmianę po odświeżeniu (GitHub może cache'ować plik do kilku minut).
