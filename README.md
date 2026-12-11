# ReadAway

**ReadAway** este o aplicație mobilă Android dezvoltată în **Kotlin** și **Jetpack Compose**, creată pentru pasionații de lectură care doresc să își organizeze biblioteca personală, să își urmărească progresul zilnic, să descopere cărți noi și să se bucure de o atmosferă relaxantă în timp ce citesc.

---

## Funcționalități principale

### 1. Autentificare și Profil Utilizator
- Înregistrare cont nou, autentificare cu email și parolă și recuperare parolă prin **Firebase Authentication**.
- Stocarea și actualizarea datelor de profil (nume, prenume, nume de utilizator, poză de profil) în **Cloud Firestore**.
- Încărcarea fotografiei de profil din galeria telefonului cu stocare în cloud prin **Cloudinary**.

### 2. Bibliotecă Personală și Jurnal de Lectură
- Gestionare completă a cărților (adăugare, editare, ștergere, căutare și filtrare după status: *Vreau să citesc*, *Citesc acum*, *Finalizată*).
- **Autocompletare inteligentă** la adăugarea cărților folosind **Google Books API**, **Open Library API** și **Wikipedia API (RO)**, împreună cu detectarea limbii și traducerea automată a descrierilor prin **Google ML Kit**.
- Actualizarea paginii curente cu calcul automat al progresului și al statusului de lectură.
- Sistem de **rating (stele) și recenzii**, completat de un ecran dedicat pentru **Istoricul Ratingurilor**.
- Salvarea **citatelor preferate** pentru fiecare carte, alături de numărul paginii și notițe personale.
- Populare inițială cu cărți și citate demonstrative la prima deschidere a aplicației.

### 3. Scanner de Cărți (CameraX & ML Kit)
- Scanarea codurilor de bare **ISBN (EAN-13)** de pe coperta cărților folosind **CameraX** și **ML Kit Barcode Scanning**, cu preluarea automată a detaliilor din Google Books API.
- Căutare manuală cu sugestii în timp real și transfer rapid al datelor către formularul de adăugare carte.

### 4. Recomandări Personalizate
- Motor de recomandări (`AiRecommendationEngine`) care analizează cărțile din bibliotecă, evaluările, recenziile și citatele salvate pentru a genera sugestii personalizate, scoruri de potrivire și genuri/autori preferați.
- Vizualizare detaliată pentru fiecare recomandare și adăugare rapidă în biblioteca personală, cu descărcarea automată a descrierii oficiale.

### 5. Statistici, Obiective și Notificări
- Stabilirea unui **obiectiv zilnic de pagini citite** și monitorizarea seriei consecutive de lectură (*streak*).
- Centralizarea statisticilor cheie: total pagini citite, cărți finalizate, cărți în curs de citire și rating mediu.
- Vizualizarea activității săptămânale pe zile.
- Mementouri prin **notificări locale și vibrații** pentru menținerea obiceiului zilnic de lectură.

### 6. Muzică Ambientală pentru Lectură
- Player ambiental integrat cu sinteză audio PCM în timp real (`AudioTrack`), fără a necesita fișiere audio externe.
- 4 moduri de atmosferă sonoră: **Ploaie pe geam**, **Cafenea Liniștită**, **Foc în șemineu** și **Melodie Piano**, cu control de volum și vizualizator de amplitudine.

---

## Tehnologii și Arhitectură

Aplicația urmează arhitectura **MVVM (Model – View – ViewModel)** cu fluxuri reactive (`StateFlow`, Kotlin Coroutines) și separare pe straturi (`data`, `media`, `navigation`, `ui`, `util`).

| Categorie | Tehnologii utilizate |
| --- | --- |
| **Limbaj & UI** | Kotlin `2.2.10`, Jetpack Compose (Material 3), Navigation Compose, Coil |
| **Bază de date locală** | Room (`2.8.4`, KSP), DataStore Preferences |
| **Backend & Cloud** | Firebase Authentication, Cloud Firestore, Cloudinary Android SDK |
| **Rețea & API-uri** | Retrofit `3.0.0`, OkHttp `5.3.2`, Moshi — Google Books API, Open Library API, Wikipedia API |
| **Cameră & ML** | CameraX `1.6.1`, Google ML Kit (Barcode Scanning, Text Recognition, Language ID, Translate) |
| **Audio** | Android `AudioTrack` (sinteză audio ambientală în timp real) |
| **Build & SDK** | Android Gradle Plugin `9.5.0`, `minSdk = 24`, `compileSdk / targetSdk = 37`, Java 11 |

---

## Structura proiectului

```text
app/src/main/java/com/example/readaway/
├── MainActivity.kt               # Activitatea principală Compose
├── ReadAwayApplication.kt        # Inițializare aplicație, baza de date și repository-uri
├── data/
│   ├── ai/                       # Motor recomandări & traducere ML Kit
│   ├── cloud/                    # Încărcare imagini Cloudinary
│   ├── dao/                      # DAO-uri Room (BookDao, QuoteDao, UserStatsDao)
│   ├── db/                       # AppDatabase & TypeConverters
│   ├── model/                    # Entități și modele (Book, Quote, UserGoalStats, UserProfile)
│   ├── network/                  # Servicii Retrofit (Google Books, Open Library, Wikipedia)
│   └── repository/               # BookRepository & AuthRepository
├── media/                        # AmbientPlayerManager (sintetizator sunete ambientale)
├── navigation/                   # Rute (Screen) și graful de navigare (ReadAwayNavGraph)
├── ui/
│   ├── MainScreen.kt             # Container principal și bara de navigare inferioară
│   ├── ViewModelFactory.kt       # Factory pentru instanțierea ViewModel-urilor
│   ├── components/               # Componente UI reutilizabile
│   ├── screens/                  # Ecranele aplicației (Home, Library, Detail, Scanner, Music, Stats, Recommendations, Auth, Profile)
│   └── theme/                    # Temă, culori și tipografie Material 3
└── util/                         # NotificationHelper (notificări locale și vibrații)
```

---

## Cerințe și Rulare Locală

### Cerințe preliminare
- **Android Studio** (versiune compatibilă cu AGP `9.5.0` și Android SDK `37`)
- **JDK 11** sau mai nou
- Dispozitiv Android sau emulator cu **Android 7.0 (API 24)+**

### Pași de instalare
1. Clonează repository-ul:
   ```bash
   git clone https://github.com/AndreeaSabina2311/AplicatieSMA.git
   cd AplicatieSMA
   ```
2. Deschide proiectul în **Android Studio** și așteaptă sincronizarea Gradle.
3. Configurează serviciile externe (dacă folosești propriul proiect Firebase / Cloudinary / Google Books):
   - Plasează fișierul `google-services.json` în directorul `app/`.
   - Verifică configurările din `app/src/main/java/com/example/readaway/data/network/ApiKey.kt` și `app/src/main/java/com/example/readaway/data/cloud/CloudinaryManager.kt`.
4. Rulează aplicația pe un emulator sau dispozitiv fizic folosind butonul **Run** din Android Studio sau comanda:
   ```bash
   ./gradlew assembleDebug
   ```

### Rularea testelor unitare
```bash
./gradlew testDebugUnitTest
```
Testele acoperă logica motorului de recomandări (`AiRecommendationEngineTest`), player-ul ambiental (`AmbientPlayerManagerTest`) și scanner-ul (`CameraScannerViewModelTest`).

---

## Permisiuni Android utilizate
- `INTERNET` — autentificare Firebase, sincronizare Firestore, încărcare poze Cloudinary și căutare cărți prin API-uri.
- `CAMERA` — scanarea codurilor de bare ISBN ale cărților.
- `POST_NOTIFICATIONS` & `VIBRATE` — mementouri zilnice pentru atingerea obiectivului de lectură.
