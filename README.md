# 📄 Github API

## Opis

Aplikacja **GitHub API** udostępnia endpoint do pobierania repozytoriów GitHub dla wskazanego użytkownika, **bez forków**.
Dla każdego repozytorium zwracane są również **wszystkie branchy wraz z ostatnim SHA commita**.

Jeżeli użytkownik nie istnieje, API zwraca odpowiedź 404 w ustalonym formacie JSON.

Aplikacja jest napisana w **Java 25 + Spring Boot 4**, korzysta z `RestTemplate` i nie używa WebFlux ani dodatkowych warstw DTO.

---

## 📦 Technologie

* Java 25
* Spring Boot 4
* Spring Web (`RestTemplate`)
* WireMock – testy integracyjne
* Maven – zarządzanie zależnościami
* JUnit 5 + AssertJ – testy

---

## 🚀 Uruchamianie

### 1. Klonowanie repozytorium

```bash
git clone <repo-url>
cd GithubApi
```

### 2. Budowanie projektu

```bash
mvn clean install
```

### 3. Uruchomienie aplikacji

#### a) Z poziomu IntelliJ:

* Otwórz projekt
* Kliknij prawym przyciskiem na klasę `GithubProxyApplication`
* Wybierz **Run 'GithubProxyApplication.main()'**

#### b) Z poziomu terminala:

```bash
mvn spring-boot:run
```

Aplikacja domyślnie startuje na porcie **8080**.

---

## 🌐 Endpointy

### Pobierz repozytoria użytkownika (bez forków)

```
GET /api/github/{username}/repositories
```

**Przykład odpowiedzi (JSON):**

```json
[
  {
    "repositoryName": "repo1",
    "ownerLogin": "octocat",
    "branches": [
      {
        "name": "main",
        "lastCommitSha": "abc123"
      }
    ]
  }
]
```

### Brak użytkownika

Jeżeli użytkownik nie istnieje, zwracany jest kod **404** z JSON:

```json
{
  "status": 404,
  "message": "GitHub user 'unknown-user' not found"
}
```

---

## 🧪 Testy integracyjne

* Testy znajdują się w katalogu `src/test/java`
* Do testów używany jest **WireMock** do emulacji GitHub API
* Testy pokrywają:

    * Pobranie repozytoriów istniejącego użytkownika
    * Obsługę nieistniejącego użytkownika (404)

### Uruchamianie testów

```bash
mvn test
```

---

## ⚙️ Konfiguracja

Aplikacja korzysta z następującej właściwości:

```properties
github.api.url=https://api.github.com
```

* Domyślnie: `https://api.github.com`
* W testach: przekierowywane na WireMock

---

## 🔧 Uwagi techniczne

* Brak DTO – dane są przekazywane wprost w formie `Map`
* Brak WebFlux – używamy klasycznego `RestTemplate`
* Brak cache, security, paginacji – minimalna architektura proxy: **Controller / Service / Client**
* Testy integracyjne są **minimum, ale logicznie pokrywają AC**

---
