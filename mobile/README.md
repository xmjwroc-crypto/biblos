# Biblos – aplikacja mobilna (Android + iOS)

Wersja aplikacji Biblos w Kotlinie: Compose Multiplatform, jeden wspólny kod dla Androida i iOS.

## Co jest w aplikacji

- **Dwa kursy:** język hebrajski (T. Lambdin, 55 lekcji, 736 słówek) i język grecki NT (A. Piwowar, 58 lekcji, 1385 słówek).
- **Nauka lekcji (fiszki):** odwracane karty z transliteracją i czytaniem na głos. „Umiem” dodaje słówko do powtórek, „Nie umiem” przesuwa je na koniec lekcji.
- **Powtórki** według algorytmu SM-2 (jak w wersji webowej), z przenoszeniem słówek do archiwum i przywracaniem ich z archiwum.
- **Quiz:** trzy gry na słówkach z powtórek: test wyboru (10 pytań z czterema odpowiedziami), pamięć (szukanie par zakrytych kart, 4 lub 6 par) i łączenie par (dwie kolumny). Dostępny, gdy w powtórkach jest co najmniej 10 słów.
- **Statystyki:** postęp kursu, ukończone lekcje, sesje powtórek, wyniki quizów i dni aktywności.
- **Wprowadzenie:** tekst o fonetyce, karty alfabetu (w hebrajskim także samogłoski) i ćwiczenia transliteracji.
- **Wymowa:** zamiast plików MP3 aplikacja używa systemowego syntezatora mowy (grecki `el-GR`, hebrajski `he-IL`).
- **Postępy** zapisują się na urządzeniu (Android: SharedPreferences, iOS: NSUserDefaults), osobno dla każdego kursu.

Bazy słówek leżą w `composeApp/src/commonMain/composeResources/files/`. To te same pliki co `greek_vocab.json` i `hebrew_vocab.json` w katalogu głównym repozytorium.

## Budowanie

### Android

1. Zainstaluj [Android Studio](https://developer.android.com/studio) (z pluginem **Kotlin Multiplatform**).
2. Otwórz w nim katalog `mobile/` (File → Open). Pierwsza synchronizacja Gradle pobierze wszystkie zależności.
3. Wybierz konfigurację `composeApp` i uruchom na emulatorze albo podłączonym telefonie.
4. Plik APK zbudujesz poleceniem `./gradlew :composeApp:assembleDebug`. Wynik trafi do `composeApp/build/outputs/apk/debug/`.

Jeśli Android Studio zaproponuje aktualizację Android Gradle Plugin albo Kotlina, możesz ją przyjąć.

### iOS (wymagany Mac z Xcode 15 lub nowszym)

1. Otwórz `iosApp/iosApp.xcodeproj` w Xcode.
2. Utwórz plik `iosApp/Configuration/Local.xcconfig` z wierszem `TEAM_ID=…` (plik jest w `.gitignore`). Jest potrzebny tylko do instalacji na fizycznym iPhonie, w symulatorze aplikacja działa bez niego.
3. Uruchom schemat `iosApp`. Xcode sam wywoła Gradle (`embedAndSignAppleFrameworkForXcode`) i zbuduje framework Kotlina.

Na iOS czytanie na głos wymaga zainstalowanego głosu greckiego lub hebrajskiego (Ustawienia → Dostępność → Treść mówiona → Głosy). Na Androidzie trzeba zainstalować dane głosowe w ustawieniach syntezatora mowy.

## Struktura

```
composeApp/src/
  commonMain/kotlin/pl/biblos/app/
    App.kt               – nawigacja między ekranami
    data/                – modele, wczytywanie słowników, postępy, SM-2, alfabety
    platform/Platform.kt – interfejsy platformowe (zapis, mowa, data, „wstecz”)
    ui/                  – motyw, wspólne komponenty i ekrany
  androidMain/           – MainActivity, implementacje dla Androida
  iosMain/               – MainViewController, implementacje dla iOS
iosApp/                  – projekt Xcode (SwiftUI, który osadza widok Compose)
```
