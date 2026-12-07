# Student Manager — projekt Android (Java)

## Uruchomienie
1. Rozpakuj ZIP.
2. Otwórz Android Studio i wybierz **Open**.
3. Wskaż folder `StudentManager` (ten, w którym znajduje się `settings.gradle`).
4. Poczekaj na synchronizację Gradle.
5. Uruchom aplikację na emulatorze lub podłączonym telefonie (Run ▶).

Projekt używa natywnego SQLite (`SQLiteOpenHelper`) i nie wymaga instalowania serwera bazy danych,
XAMPP, Postmana ani dodatkowej aplikacji. Android Studio może pobrać wymagane komponenty Gradle
i Android SDK, jeśli nie są jeszcze obecne.

## Funkcje
- CRUD: dodawanie, odczyt, edycja i usuwanie studentów.
- Soft delete: przycisk „Do kosza” ustawia `is_deleted=1`.
- Przywracanie z kosza.
- Hard delete: trwałe usunięcie rekordu.
- Wyszukiwanie po imieniu, nazwisku i e-mailu.
- Relacyjna baza SQLite: `students` oraz `student_items` (klucz obcy `student_id`).

## Architektura i wymagania
- **MVVM (MVVC w treści zadania to najpewniej literówka):** `MainActivity` (View),
  `StudentViewModel` (logika prezentacji), `StudentRepository` (dostęp do danych).
- **Singleton:** `DatabaseHelper.getInstance()`.
- **OOP:** klasa abstrakcyjna `Person`, klasa `Student`, interfejsy `Contactable` i
  `Identifiable`, dziedziczenie i polimorfizm.
- **Wielodziedziczenie:** Java nie pozwala dziedziczyć po kilku klasach, dlatego
  `Student` dziedziczy po `Person` i implementuje dwa interfejsy.
- **SOLID / DRY / KISS:** odpowiedzialności rozdzielone na model, repozytorium,
  ViewModel i widok; wspólna walidacja i helpery ograniczają duplikację.
- **Clean Code:** nazwy opisowe, małe metody, brak nieużywanych klas.

## Testy (TDD)
Testy jednostkowe znajdują się w `app/src/test`. Uruchom je w Android Studio:
kliknij prawym przyciskiem folder `test` → **Run Tests**.
Testują walidację danych i model studenta.

### Testy integracyjne
W Android Studio można dodać testy instrumentacyjne dla `DatabaseHelper` na emulatorze.
Scenariusz: dodaj rekord → odczytaj → zaktualizuj → soft delete → przywróć → hard delete.
W tej prostej wersji nie dodano osobnego frameworka testów integracyjnych.

### Testy mutacyjne
Przykładowa ręczna kontrola mutacji: zmień w `Student.isValid()` warunek
`!firstName.trim().isEmpty()` na `firstName.trim().isEmpty()` i uruchom `StudentTest`.
Test `rejectsEmptyName` powinien wykryć błąd (mutacja powinna zostać zabita).
Następnie przywróć oryginalny warunek.

## REST API — demonstracyjny mikroserwis
W folderze `rest-api` znajduje się prosty serwer Java oparty wyłącznie na JDK (`HttpServer`).
To osobny, opcjonalny przykład REST API; aplikacja mobilna działa samodzielnie na SQLite
i nie wymaga uruchamiania serwera.

Uruchomienie (w terminalu Android Studio, jeśli dostępne jest JDK):
```bash
cd rest-api
javac --add-modules jdk.httpserver StudentApiServer.java
java --add-modules jdk.httpserver StudentApiServer
```
Serwer nasłuchuje na `http://localhost:8080`. Endpointy:
- `GET /students` — lista
- `POST /students` — dodanie, JSON: `{"name":"Anna","email":"anna@example.com"}`
- `PUT /students/{id}` — aktualizacja z tym samym JSON
- `DELETE /students/{id}` — usunięcie

Uwaga: `localhost` na telefonie oznacza telefon, a nie komputer. API jest demonstracją
osobnego mikroserwisu i nie jest potrzebne do działania aplikacji Android.

## Uwaga techniczna
Gradle Plugin 8.7.3 wymaga JDK 17 i zgodnej wersji Android SDK. Android Studio zwykle
udostępnia odpowiednie JDK w ustawieniu Gradle JDK. W razie pytania o aktualizację Gradle
nie aktualizuj wersji automatycznie przed pierwszym uruchomieniem.
