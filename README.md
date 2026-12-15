# Warcaby – Java

Konsolowa gra w warcaby dla dwóch graczy, działająca w architekturze klient–serwer z wykorzystaniem gniazd TCP. Implementacja wykorzystuje klasyczne wzorce projektowe, wielowątkowość, testy jednostkowe oraz narzędzia do statycznej analizy jakości kodu.

---

## Technologie

Projekt wykorzystuje następujące technologie i narzędzia:

- **Java 17** – język programowania.
- **Maven** – zarządzanie projektem, zależnościami i procesem budowania.
- **TCP Sockets** – komunikacja pomiędzy klientem i serwerem.
- **Multithreading** – obsługa komunikacji z klientami w osobnych wątkach.
- **JUnit 5** – testy jednostkowe.
- **Checkstyle** – kontrola stylu i formatowania kodu.
- **PMD** – statyczna analiza kodu pod kątem potencjalnych problemów jakościowych.
- **Mermaid** – tworzenie diagramów UML dokumentujących architekturę projektu.

---

## Struktura projektu

Kod został podzielony na pięć pakietów, z których każdy odpowiada za określoną część aplikacji:

- **`checkers.model`** – podstawowe struktury danych gry (`Board`, `Piece`, `Field`, `Position`, `Move`, `MoveResult`, `Color`, `BoardFactory`). Klasy modelu są niezależne od warstwy sieciowej i interfejsu konsolowego.

- **`checkers.logic`** – logika rozgrywki i silnik gry (`Game`, `GameEngine`). Odpowiada za wykonywanie ruchów, sprawdzanie ich poprawności, kontrolowanie kolejności tur oraz wykrywanie zakończenia partii. Zawiera również interfejsy `MoveRule` i `GameListener` oraz klasy reprezentujące stany gry.

- **`checkers.protocol`** – definicje komunikatów tekstowych przesyłanych przez gniazda TCP (`MessageType`, `ServerMessage`) oraz mechanizm serializacji i deserializacji planszy (`BoardSerializer`).

- **`checkers.server`** – implementacja serwera TCP (`CheckersServer`), obsługa połączeń graczy (`ClientHandler`), zarządzanie sesją rozgrywki (`GameSession`) oraz parser i obiekty poleceń (`CommandParser`, `MoveCommand`, `ResignCommand`).

- **`checkers.client`** – klient konsolowy (`CheckersClient`), osobny wątek nasłuchujący komunikatów z serwera (`ServerListener`), obsługa wejścia użytkownika (`ConsoleInput`) oraz wyświetlanie planszy w terminalu (`ConsoleView`).

---

## Architektura klient–serwer

Aplikacja wykorzystuje architekturę klient–serwer opartą na protokole TCP.

Serwer odpowiada za:
- Przyjmowanie połączeń od klientów.
- Przypisywanie graczom kolorów (WHITE i BLACK).
- Tworzenie i zarządzanie sesją rozgrywki.
- Przekazywanie poleceń do silnika gry.
- Weryfikowanie poprawności ruchów.
- Rozsyłanie aktualnego stanu planszy i informacji o przebiegu rozgrywki do obu graczy.

Klient odpowiada za:
- Nawiązanie połączenia z serwerem.
- Odczytywanie poleceń wpisywanych przez użytkownika.
- Wysyłanie ruchów do serwera.
- Odbieranie komunikatów w osobnym wątku.
- Wyświetlanie planszy i informacji o aktualnym stanie rozgrywki.

Logika gry znajduje się po stronie serwera. Klienci nie modyfikują bezpośrednio planszy – wysyłają jedynie polecenia, które następnie są przetwarzane i weryfikowane przez serwer.

### Przebieg komunikacji

1. Pierwszy klient łączy się z serwerem i otrzymuje przypisanie koloru WHITE.
2. Drugi klient łączy się z serwerem i otrzymuje przypisanie koloru BLACK.
3. Serwer tworzy sesję gry i przesyła obu klientom początkową planszę oraz informację o aktualnej turze.
4. Gracz wpisuje ruch w konsoli, np. `A3-B4`.
5. Serwer odbiera polecenie, przetwarza je i przekazuje do silnika gry.
6. Silnik sprawdza poprawność ruchu i aktualizuje planszę.
7. Serwer informuje obu graczy o wykonanym ruchu, wysyła zaktualizowaną planszę i informację o kolejnej turze.
8. Rozgrywka trwa do momentu zwycięstwa jednego z graczy lub poddania partii.

---

## Zastosowane wzorce projektowe

W projekcie zastosowano następujące wzorce projektowe:

- **Facade (`GameEngine`)** – udostępnia uproszczony interfejs do obsługi logiki gry. Warstwa sieciowa korzysta z silnika wyłącznie poprzez interfejs `GameEngine`, nie znając szczegółów jego wewnętrznej implementacji.

- **State (`GameState`)** – reprezentuje aktualny stan związany z kolejnością wykonywania ruchów. Wyróżniono trzy stany: `WhiteTurnState`, `BlackTurnState` oraz `FinishedState`. Każdy z nich określa zachowanie silnika zależnie od tego, czyja jest tura lub czy gra została zakończona.

- **Strategy (`MoveRule`)** – oddziela zasady poruszania się pionków i wykonywania bić od pozostałej logiki gry. Implementacja `StandardPawnRule` odpowiada za weryfikację poprawności ruchów.

- **Observer (`GameListener`)** – umożliwia powiadamianie o zdarzeniach zachodzących w grze, takich jak wykonanie ruchu, zmiana tury czy zakończenie partii. `GameSession` nasłuchuje tych zdarzeń i przekazuje odpowiednie komunikaty do klientów.

- **Command (`Command`)** – reprezentuje polecenia gracza jako osobne obiekty. `CommandParser` przekształca otrzymane dane tekstowe w odpowiednie komendy, np. `MoveCommand` lub `ResignCommand`, które wykonują określone operacje na silniku gry.

- **Factory (`BoardFactory`)** – odpowiada za utworzenie początkowej planszy wraz z odpowiednim rozmieszczeniem pionków.

Zastosowanie wzorców pozwala na rozdzielenie odpowiedzialności pomiędzy komponentami oraz ułatwia rozwijanie i testowanie poszczególnych części aplikacji.

---

## Dokumentacja i diagramy UML

W katalogu `docs/` znajdują się diagramy w formacie Mermaid przedstawiające strukturę i działanie aplikacji:

- **[Diagram klas – model i logika gry](docs/class-diagram-logic.mmd)** – przedstawia strukturę modelu danych, zasady walidacji ruchów oraz zależności pomiędzy silnikiem gry, stanami i obserwatorami.

- **[Diagram klas – warstwa sieciowa](docs/class-diagram-network.mmd)** – obrazuje zależności pomiędzy serwerem, sesją rozgrywki, protokołem komunikacji oraz klientem konsolowym.

- **[Diagram sekwencji](docs/sequence-diagram.mmd)** – przedstawia przepływ komunikacji podczas wykonywania ruchu, od momentu wysłania polecenia przez klienta do aktualizacji planszy i powiadomienia obu graczy.

- **[Diagram maszyny stanów](docs/state-diagram.mmd)** – przedstawia przejścia pomiędzy stanami `WhiteTurnState`, `BlackTurnState` i `FinishedState`, odpowiadającymi kolejności tur oraz zakończeniu rozgrywki.

---

## Sterowanie i protokół komunikacji

### Polecenia użytkownika

Gracz obsługuje rozgrywkę za pomocą poleceń wpisywanych w konsoli klienta.

Dostępne polecenia:

| Polecenie | Opis |
|---|---|
| `A3-B4` | Wykonanie ruchu z pola A3 na pole B4. |
| `QUIT` | Poddanie partii i zakończenie rozgrywki. |
| `RESIGN` | Alternatywne polecenie poddania partii. |

Współrzędne planszy składają się z liter od A do H oraz cyfr od 1 do 8.

### Format komunikacji

Komunikacja między klientem i serwerem odbywa się za pomocą tekstowych komunikatów zakończonych znakiem nowej linii (`\n`).

**Klient → Serwer:**

- `A3-B4` – polecenie wykonania ruchu.
- `QUIT` / `RESIGN` – polecenie poddania partii.

**Serwer → Klient:**

| Typ komunikatu | Opis |
|---|---|
| `WELCOME <KOLOR>` | Informacja o przypisanym kolorze gracza. |
| `BOARD <STAN>` | Aktualny stan planszy. |
| `TURN <KOLOR>` | Informacja o graczu, którego kolej na ruch. |
| `INFO <WIADOMOŚĆ>` | Informacja o wykonanym ruchu lub wyniku rozgrywki. |
| `ERROR <POWÓD>` | Informacja o błędzie, np. niedozwolonym ruchu. |

Komunikaty są obsługiwane przez klasy z pakietu `checkers.protocol`.

---

## Uruchomienie projektu

### Wymagania

Do uruchomienia projektu wymagane są:

- Java Development Kit (JDK) 17 lub nowszy.
- Apache Maven.
- Terminal lub konsola systemowa.

Wszystkie poniższe polecenia należy wykonywać z głównego katalogu projektu.

### 1. Kompilacja projektu

```bash
mvn clean compile
```

### 2. Uruchomienie testów

```bash
mvn test
```

### 3. Analiza statyczna kodu

Uruchomienie narzędzi Checkstyle i PMD:

```bash
mvn checkstyle:check pmd:check
```

Oba narzędzia są skonfigurowane w pliku `pom.xml`.

### 4. Uruchomienie gry

Do przeprowadzenia rozgrywki potrzebne są **trzy osobne terminale**.

**Terminal 1 – uruchomienie serwera:**

```bash
java -cp target/classes checkers.server.CheckersServer
```

Domyślny port serwera to `5000`. Można go zmienić, podając numer portu jako argument:

```bash
java -cp target/classes checkers.server.CheckersServer 6000
```

**Terminal 2 – uruchomienie pierwszego gracza:**

```bash
java -cp target/classes checkers.client.CheckersClient
```

**Terminal 3 – uruchomienie drugiego gracza:**

```bash
java -cp target/classes checkers.client.CheckersClient
```

Domyślnie klient łączy się z serwerem działającym na `localhost:5000`.

Możliwe jest również podanie własnego adresu serwera i portu:

```bash
java -cp target/classes checkers.client.CheckersClient localhost 5000
```

Pierwszy połączony klient otrzymuje białe pionki (`WHITE`), a drugi czarne (`BLACK`).

Po połączeniu obu graczy serwer rozpoczyna rozgrywkę, a początkowa plansza zostaje wyświetlona w obu terminalach. Pierwszy ruch wykonują białe.

---

## Testowanie

Projekt wykorzystuje framework **JUnit 5** do przeprowadzania testów jednostkowych.

Testy obejmują poszczególne komponenty aplikacji, w tym:

- Model danych i operacje na planszy.
- Walidację ruchów i zasady gry.
- Zarządzanie stanami oraz kolejnością tur.
- Parsowanie poleceń użytkownika.
- Serializację i deserializację planszy.
- Obsługę komunikacji klient–serwer.
- Zarządzanie sesją rozgrywki.

Uruchomienie wszystkich testów:

```bash
mvn test
```

Uruchomienie testów wraz z ponowną kompilacją i wyczyszczeniem katalogu wynikowego:

```bash
mvn clean test
```