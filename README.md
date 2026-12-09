# AI od nule za manje od mesec dana – 28-dnevni AI izazov

Spring Boot aplikacija za novi kurs **AI for Beginners**, sa istim radnim modelom kao prethodni projekat:

- Sekcije i lekcije sa HTML sadržajem i slikama
- Interaktivne vežbe vezane za lekcije
- Praćenje napretka korisnika
- Završni kviz i pokušaji kviza
- PDF sertifikat i QR verifikacija
- Admin panel za lekcije, vežbe, kviz i korisnike
- PostgreSQL baza i Docker Compose

## Tehnologije

- Java 21
- Spring Boot 3.3
- Spring Security i Thymeleaf
- Spring Data JPA
- PostgreSQL
- OpenPDF i ZXing

## Pokretanje

```bash
mvn spring-boot:run
```

Aplikacija je dostupna na `http://localhost:8080`.

Demo nalozi:

| Email | Lozinka | Uloga |
|---|---|---|
| admin@ai-beginners.local | admin123 | ADMIN |
| user@ai-beginners.local | user123 | USER |

Promenite početnu lozinku pre produkcijskog korišćenja.

## Baza

Docker Compose koristi novu bazu `ai_for_beginners` i nove tablice sa prefiksom `ai_`:

- `ai_users`
- `ai_sections`
- `ai_lessons`
- `ai_exercises`
- `ai_quiz_questions`
- `ai_quiz_attempts`
- `ai_quiz_answers`
- `ai_user_progress`

Inicijalni sadržaj kursa:

- 28 lekcija podeljenih u četiri nedelje
- 28 interaktivnih vežbi
- 20 pitanja završnog testa
- Prag prolaska: 80% (16 od 20)
