# AI od nule za manje od mesec dana – AI i ChatGPT kurs

Spring Boot platforma za kurs **AI od nule za manje od mesec dana**, proširen uvodnom lekcijom i dodatnim programom **ChatGPT za svakodnevni posao**:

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

- 1 uvodna lekcija i 28 lekcija podeljenih u četiri nedelje
- 5 ChatGPT modula sa 15 lekcija za poslovnu primenu (predviđeno 5–7 sati samostalnog rada)
- 44 interaktivne vežbe, po jedna za svaku lekciju
- 30 pitanja završnog testa (20 pitanja o osnovama AI i 10 o ChatGPT-u)
- Prag prolaska: 80% (24 od 30)

## Produkciono pokretanje pomoću Dockera

PostgreSQL i aplikacija se pokreću u odvojenim kontejnerima; baza nije izložena na host port. Napravite lokalni `.env` iz primera i postavite jedinstvene jake lozinke za bazu i početne naloge, kao i javni URL aplikacije:

```bash
cp .env.example .env
docker compose up -d --build
```

`.env` sadrži tajne i ne sme se komitovati. U Compose okruženju početne lozinke se zadaju kroz `ADMIN_PASSWORD` i `DEMO_USER_PASSWORD`; one se primenjuju samo kada se kreiraju početni nalozi. Podrazumevani HTTP port aplikacije je `8082` (može se promeniti sa `APP_PORT`). Otvorite taj TCP port u firewall/Oracle Cloud pravilima ili postavite reverse proxy sa HTTPS-om. Za spoljašnji pristup sertifikatima, `APP_BASE_URL` mora biti javna HTTPS adresa.

Podaci PostgreSQL-a i korisnički uploadovi čuvaju se u Docker named volumes. Za potpunu kopiju baze:

```bash
docker compose exec -T postgres pg_dump -U ai -d ai_for_beginners -Fc > ai_for_beginners.dump
```

Administratorska opcija „Backup trenutno stanje“ pravi internu kopiju sadržaja kursa unutar iste baze; nije zamena za prenosivu kopiju PostgreSQL baze i ne obuhvata korisnike, rezultate kviza ni uploadovane fajlove.
