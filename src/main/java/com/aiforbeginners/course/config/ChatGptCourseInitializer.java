package com.aiforbeginners.course.config;

import com.aiforbeginners.course.model.Exercise;
import com.aiforbeginners.course.model.Lesson;
import com.aiforbeginners.course.model.QuizQuestion;
import com.aiforbeginners.course.model.Section;
import com.aiforbeginners.course.repository.ExerciseRepository;
import com.aiforbeginners.course.repository.LessonRepository;
import com.aiforbeginners.course.repository.QuizQuestionRepository;
import com.aiforbeginners.course.repository.SectionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Component
@Order(2)
@RequiredArgsConstructor
public class ChatGptCourseInitializer implements ApplicationRunner {

    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;
    private final ExerciseRepository exerciseRepository;
    private final QuizQuestionRepository quizQuestionRepository;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        addWelcomeLesson();
        addChatGptModules();
        addChatGptQuizQuestions();
    }

    private void addWelcomeLesson() {
        Section section = getOrCreateSection(
                "Uvod u kurs",
                "Orijentacija, očekivanja i načini rada kroz kurs.",
                0);
        Lesson welcome = getOrCreateLesson(section, "Dobrodošli", """
                <h3>Dobrodošli na kurs</h3>
                <p>Ovaj kurs spaja 28-dnevni uvod u veštačku inteligenciju sa dodatnim programom
                <strong>ChatGPT za svakodnevni posao</strong>. Cilj je da naučiš da koristiš AI kao
                praktičnog pomoćnika, a da pritom zadržiš sopstveno znanje, iskustvo i odgovornost.</p>
                <h4>Šta ćeš naučiti</h4>
                <ul>
                    <li>Kako rade AI i ChatGPT, šta mogu da urade i gde su njihova ograničenja.</li>
                    <li>Kako da napišeš precizne upite, poboljšaš odgovor i proveriš činjenice.</li>
                    <li>Kako da pripremiš mejlove, izveštaje, sažetke, planove i prezentacije.</li>
                    <li>Kako da koristiš dokumente i podatke uz proveru rezultata i dostupnih alata.</li>
                    <li>Kako da zaštitiš lične i poslovne podatke i odgovorno primeniš AI na poslu.</li>
                </ul>
                <h4>Kome je namenjen</h4>
                <p>Dodatni program ChatGPT namenjen je zaposlenima, preduzetnicima, administrativnim
                radnicima, nastavnicima i menadžerima. Potrebno je osnovno poznavanje rada na računaru
                i internetu. Pet ChatGPT modula ima ukupno 15 lekcija i okvirno zahteva 5–7 sati
                samostalnog rada.</p>
                <h4>Kako da pratiš kurs</h4>
                <p>Najpre prođi lekcije po redosledu, a zatim uradi kratke interaktivne vežbe.
                Posle 28. dana slede zasebno grupisani ChatGPT moduli. Za završetak kursa položi
                završni test sa najmanje 80% tačnih odgovora. Ako koristiš ChatGPT praktično,
                nemoj unositi poverljive ili lične podatke i proveravaj važne rezultate.</p>
                <div class="alert alert-info"><strong>Glavna poruka:</strong> ChatGPT nije zamena za
                tvoje znanje i iskustvo. To je digitalni pomoćnik koji može ubrzati razmišljanje,
                organizaciju informacija i pripremu svakodnevnih poslovnih zadataka.</div>
                <h4>Mini provera</h4><p>Reši interaktivnu vežbu ispod teksta da potvrdiš da si spreman/spremna za početak.</p>
                """, 1);
        ensureExercise(welcome, new ExerciseSeed(
                "Koja je najbolja polazna tačka za korišćenje ChatGPT-a na poslu?",
                "Da mu prepustim konačnu odluku bez provere",
                "Da ga koristim kao pomoćnika, uz proveru i sopstvenu procenu",
                "Da unosim sve poslovne podatke radi boljeg odgovora",
                "Da prihvatim prvi odgovor kao tačan",
                "B",
                "Tačno. ChatGPT može pomoći u radu, ali korisnik proverava rezultat i ostaje odgovoran."));
    }

    private void addChatGptModules() {
        for (int moduleIndex = 0; moduleIndex < MODULES.size(); moduleIndex++) {
            ModuleSeed module = MODULES.get(moduleIndex);
            int moduleNumber = moduleIndex + 1;
            Section section = getOrCreateSection(
                    "ChatGPT modul " + moduleNumber + ": " + module.title(),
                    module.description(),
                    4 + moduleNumber);

            for (int lessonIndex = 0; lessonIndex < module.lessons().size(); lessonIndex++) {
                LessonSeed seed = module.lessons().get(lessonIndex);
                int lessonNumber = lessonIndex + 1;
                String label = moduleNumber + "." + lessonNumber;
                String content = buildLessonContent(moduleNumber, label, seed);
                Lesson lesson = getOrCreateLesson(section, seed.title(), content, lessonNumber);
                ensureExercise(lesson, seed.exercise());
            }
        }
    }

    private Section getOrCreateSection(String title, String description, int sortOrder) {
        return sectionRepository.findAll().stream()
                .filter(section -> section.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> sectionRepository.save(Section.builder()
                        .title(title)
                        .description(description)
                        .sortOrder(sortOrder)
                        .build()));
    }

    private Lesson getOrCreateLesson(Section section, String title, String content, int sortOrder) {
        Lesson lesson = lessonRepository.findBySectionIdOrderBySortOrderAsc(section.getId()).stream()
                .filter(candidate -> candidate.getTitle().equals(title))
                .findFirst()
                .orElseGet(() -> lessonRepository.save(Lesson.builder()
                        .title(title)
                        .content(content)
                        .sortOrder(sortOrder)
                        .section(section)
                        .build()));
        String imagePath = imagePathFor(title);
        if (imagePath != null && !imagePath.equals(lesson.getImagePath())) {
            lesson.setImagePath(imagePath);
            lesson = lessonRepository.save(lesson);
        }
        return lesson;
    }

    private String imagePathFor(String title) {
        return switch (title) {
            case "Šta je ChatGPT?" -> "/images/lessons/chatgpt-modul1-lekcija1.1.jpeg";
            case "Kako funkcioniše razgovor sa ChatGPT-om?" -> "/images/lessons/chatgpt-modul1-lekcija1.2.jpeg";
            default -> null;
        };
    }

    private void ensureExercise(Lesson lesson, ExerciseSeed seed) {
        if (exerciseRepository.findByLessonIdOrderBySortOrderAsc(lesson.getId()).isEmpty()) {
            exerciseRepository.save(Exercise.builder()
                    .lesson(lesson)
                    .prompt(seed.prompt())
                    .optionA(seed.optionA())
                    .optionB(seed.optionB())
                    .optionC(seed.optionC())
                    .optionD(seed.optionD())
                    .correctAnswer(seed.correctAnswer())
                    .feedbackCorrect(seed.feedbackCorrect())
                    .feedbackWrong("Pročitaj ključne ideje lekcije i pokušaj ponovo.")
                    .sortOrder(1)
                    .build());
        }
    }

    private String buildLessonContent(int moduleNumber, String lessonNumber, LessonSeed lesson) {
        StringBuilder html = new StringBuilder();
        html.append("<h3>ChatGPT · Modul ").append(moduleNumber).append(", lekcija ")
                .append(lessonNumber).append(": ").append(escapeHtml(lesson.title())).append("</h3>");
        html.append("<p>").append(escapeHtml(lesson.introduction())).append("</p>");
        html.append("<h4>Ključne ideje</h4><ul>");
        for (String point : lesson.keyPoints()) {
            html.append("<li>").append(escapeHtml(point)).append("</li>");
        }
        html.append("</ul><div class=\"alert alert-info\"><strong>Praktični zadatak:</strong> ")
                .append(escapeHtml(lesson.practice())).append("</div>");
        html.append("<div class=\"lesson-image-placeholder p-4 my-3 text-center border rounded\" role=\"img\" aria-label=\"")
                .append(escapeHtml(lesson.imageDescription())).append("\">")
                .append("<strong>Slika za lekciju</strong><br><span>")
                .append(escapeHtml(lesson.imageDescription())).append("</span></div>");
        html.append("<h4>Mini provera</h4><p>Odgovori na interaktivno pitanje ispod teksta.</p>");
        return html.toString();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("\"", "&quot;")
                .replace("<", "&lt;").replace(">", "&gt;");
    }

    private void addChatGptQuizQuestions() {
        List<QuizQuestion> existingQuestions = quizQuestionRepository.findAllByOrderBySortOrderAsc();
        Set<String> questionTexts = new HashSet<>();
        int nextSortOrder = 1;
        for (QuizQuestion question : existingQuestions) {
            questionTexts.add(question.getQuestionText());
            nextSortOrder = Math.max(nextSortOrder, question.getSortOrder() + 1);
        }

        for (QuizSeed seed : CHATGPT_QUIZ) {
            if (questionTexts.add(seed.question())) {
                quizQuestionRepository.save(QuizQuestion.builder()
                        .questionText(seed.question())
                        .optionA(seed.optionA())
                        .optionB(seed.optionB())
                        .optionC(seed.optionC())
                        .optionD(seed.optionD())
                        .correctAnswer(seed.correctAnswer())
                        .sortOrder(nextSortOrder++)
                        .build());
            }
        }
    }

    private static final List<ModuleSeed> MODULES = List.of(
            new ModuleSeed("Upoznajmo ChatGPT",
                    "Razumi šta je ChatGPT, kako funkcioniše razgovor i koje su mogućnosti i ograničenja alata.",
                    List.of(
                            new LessonSeed("Šta je ChatGPT?",
                                    "ChatGPT je AI asistent sa kojim razgovaraš običnim jezikom. Može da pripremi nacrt teksta, organizuje ideje i pomogne oko poslovnih zadataka; odgovor zatim možeš da doradiš.",
                                    List.of("ChatGPT generiše odgovor na osnovu naučenih jezičkih obrazaca i konteksta koji mu je dostupan.",
                                            "Može pomoći u pisanju mejlova, planiranju, sažimanju, objašnjavanju i stvaranju ideja.",
                                            "Odgovor može biti koristan, ali nije automatski tačan; čovek odlučuje šta će upotrebiti."),
                                    "Isprobaj upit za objašnjenje ChatGPT-a početniku, upit za pet načina primene u svom poslu i upit za plan radnog dana. Zabeleži koji odgovor ti je bio najkorisniji.",
                                    "Ilustracija osobe koja razgovara sa digitalnim asistentom i bira između poslovnog mejla, plana dana i sažetka.",
                                    new ExerciseSeed("Šta je ChatGPT u kontekstu svakodnevnog rada?",
                                            "Program koji samostalno donosi sve poslovne odluke",
                                            "AI asistent za razgovor i obradu informacija",
                                            "Zamena za stručnost svakog zaposlenog",
                                            "Garantovano tačna poslovna baza podataka",
                                            "B", "Tačno. ChatGPT pomaže u obradi informacija, ali nije zamena za ljudsku procenu.")),
                            new LessonSeed("Kako funkcioniše razgovor sa ChatGPT-om?",
                                    "Razgovor je niz upita i odgovora. Možeš da nastaviš prethodni odgovor dodatnim instrukcijama umesto da svaki put krećeš ispočetka.",
                                    List.of("Zatraži dopunu, drugi ton, kraću verziju ili drugačiji format.",
                                            "U dugom razgovoru podseti alat na važne odluke i cilj; nemoj pretpostavljati da će svaki detalj ostati dostupan.",
                                            "Pregledaj izmene da bi proverio da li su sačuvali smisao i činjenice."),
                                    "Zatraži kratak mejl klijentu o spremnoj porudžbini. Zatim traži ljubazniji ton, najviše pet rečenica i na kraju uporedi prvu i poslednju verziju.",
                                    "Tri koraka razgovora prikazuju prvi nacrt mejla, promenu tona i sažetu završnu verziju.",
                                    new ExerciseSeed("Kako najlakše unaprediš prvi nacrt odgovora?",
                                            "Otvori novi nalog",
                                            "Dodaj preciznu instrukciju u nastavku razgovora",
                                            "Prihvati odgovor bez čitanja",
                                            "Pošalji isti upit više puta bez izmene",
                                            "B", "Tačno. Dodatne instrukcije usmeravaju odgovor ka željenom tonu ili formatu.")),
                            new LessonSeed("Šta ChatGPT može, a šta ne može?",
                                    "ChatGPT može da pripremi nacrt, objasni pojam, uporedi dostavljene opcije i pomogne u radu sa tekstom ili podacima kada su odgovarajući alati dostupni.",
                                    List.of("Mogućnosti kao što su analiza fajlova zavise od funkcija, podešavanja i naloga.",
                                            "Model može pogrešiti u imenima, datumima, propisima, brojkama i tumačenju dokumenata.",
                                            "Za važne poslovne, finansijske, pravne i bezbednosne odluke koristi pouzdane izvore i stručnu proveru."),
                                    "Postavi pitanje o temi koju dobro poznaješ. Proveri odgovor i zabeleži jednu tvrdnju kojoj treba dodatna potvrda ili preciziranje.",
                                    "Odgovor asistenta je podeljen u delove: korisna ideja, činjenica za proveru i konačna ljudska procena.",
                                    new ExerciseSeed("Šta treba uraditi sa važnom tvrdnjom iz odgovora ChatGPT-a?",
                                            "Smatrati je tačnom ako zvuči uverljivo",
                                            "Proveriti je u pouzdanom, nezavisnom izvoru",
                                            "Proslediti je kolegama bez čitanja",
                                            "Koristiti je samo ako je odgovor dugačak",
                                            "B", "Tačno. Uverljiv stil ne garantuje tačnost, zato važne činjenice proveri.")))),
            new ModuleSeed("Umetnost postavljanja upita",
                    "Nauči da definišeš zadatak, kontekst, publiku i format, a zatim iterativno poboljšavaš odgovor.",
                    List.of(
                            new LessonSeed("Šta je prompt?",
                                    "Prompt je pitanje, zahtev ili instrukcija koju upućuješ ChatGPT-u. Što jasnije opišeš očekivani rezultat, lakše je dobiti upotrebljiv nacrt.",
                                    List.of("Navedi zadatak i kontekst, kome je rezultat namenjen, željeni format i ton.",
                                            "Dodaj kriterijume kao što su dužina, obavezne činjenice ili poziv na akciju.",
                                            "Izbegavaj neodređene zahteve poput „napiši nešto dobro“."),
                                    "Prepravi upit „Napiši nešto o prodaji“ tako da navedeš proizvod, ciljnu grupu, kanal, ton i maksimalnu dužinu. Uporedi rezultate.",
                                    "Slab poslovni upit se razlaže na cilj, kontekst, publiku, format i ton.",
                                    new ExerciseSeed("Koji upit je najprecizniji?",
                                            "Napiši nešto o poslu.",
                                            "Daj mi ideju.",
                                            "Napiši kratak profesionalan mejl klijentu o kašnjenju isporuke i predloži sledeći korak.",
                                            "Napiši bilo šta što zvuči dobro.",
                                            "C", "Tačno. Dobar prompt objašnjava zadatak, publiku ili kontekst i željeni rezultat.")),
                            new LessonSeed("Kako da ChatGPT dobije ulogu?",
                                    "Možeš da zatražiš određenu perspektivu, kao što su lektor, administrativni asistent ili analitičar. Uloga usmerava stil i pristup, ali model time ne postaje stvarni stručnjak.",
                                    List.of("Poveži ulogu sa jasnim zadatkom i kriterijumima kvaliteta.",
                                            "Zatražena titula ili stručnost ne garantuje tačnost ni profesionalnu licencu.",
                                            "Proveri da li rezultat odgovara konkretnoj situaciji i pravilima organizacije."),
                                    "Traži tri verzije istog obaveštenja: iz perspektive administrativnog asistenta, marketing saradnika i menadžera. Uporedi razlike.",
                                    "Isti poslovni zadatak prikazan je kroz tri različite profesionalne perspektive.",
                                    new ExerciseSeed("Šta zapravo postiže uputstvo da ChatGPT preuzme određenu ulogu?",
                                            "Garantuje da odgovor bude stručan i tačan",
                                            "Usmerava stil i perspektivu odgovora, bez garancije stručnosti",
                                            "Zamenjuje proveru činjenica",
                                            "Daje alatu profesionalnu licencu",
                                            "B", "Tačno. Uloga utiče na stil i način obrade, ne potvrđuje stručnost niti tačnost.")),
                            new LessonSeed("Kako unaprediti i ispraviti odgovor?",
                                    "Prvi odgovor je početni nacrt. Kroz dodatne upite možeš da tražiš jednostavnije objašnjenje, primere, tabelu, kraću verziju ili drugačiji ton.",
                                    List.of("Iterativni rad znači da rezultat poboljšavaš kroz nekoliko kontrolisanih koraka.",
                                            "Navedi šta treba zadržati, šta promeniti i šta model ne sme da izmišlja.",
                                            "Proveri konačnu verziju pre nego što je pošalješ ili objaviš."),
                                    "Napravi obaveštenje zaposlenima o promeni radnog vremena. Traži formalnu verziju, zatim kraću verziju i verziju za internu grupu.",
                                    "Jedan poslovni tekst se postepeno menja u formalnu, kratku i internu verziju.",
                                    new ExerciseSeed("Šta uraditi ako prvi odgovor nije dovoljno dobar?",
                                            "Objaviti ga bez izmene",
                                            "Precizirati instrukcije i tražiti konkretnu doradu",
                                            "Pretpostaviti da je bolji odgovor nemoguć",
                                            "Poslati mu poverljive podatke",
                                            "B", "Tačno. Jasna povratna instrukcija pomaže da odgovor prilagodiš stvarnoj potrebi.")))),
            new ModuleSeed("ChatGPT u svakodnevnom poslovanju",
                    "Primeni ChatGPT na poslovne mejlove, izveštaje, raspored rada i prezentacije.",
                    List.of(
                            new LessonSeed("Pisanje poslovnih mejlova",
                                    "ChatGPT može da pripremi nacrt odgovora klijentu, ponude, poziva na sastanak, zahteva za dokumentaciju ili zahvalnice. Ti unosiš stvarni kontekst, a zatim proveravaš poruku.",
                                    List.of("Opiši primaoca, svrhu mejla, željeni ton i potrebnu dužinu.",
                                            "Proveri imena, datume, cene, rokove i obećanja pre slanja.",
                                            "Ne traži automatsko slanje poruke bez ljudskog pregleda."),
                                    "Pripremi nacrt odgovora na upit klijenta, zahvalnicu nakon sastanka i obaveštenje o promeni termina. Pregledaj da li je svaki mejl spreman za primaoca.",
                                    "Tri nacrta poslovnih mejlova prikazana su uz kontrolnu listu za proveru pre slanja.",
                                    new ExerciseSeed("Kako je najbezbednije koristiti ChatGPT za poslovni mejl?",
                                            "Zatražiti nacrt, proveriti činjenice i urediti ga pre slanja",
                                            "Omogućiti automatsko slanje svih odgovora bez pregleda",
                                            "Prepustiti alatu obećanja u ime kompanije",
                                            "Smatrati da su imena i datumi uvek tačni",
                                            "A", "Tačno. ChatGPT može ubrzati pripremu nacrta, a korisnik proverava i odobrava poruku.")),
                            new LessonSeed("Izrada izveštaja i sažimanje informacija",
                                    "Od dužeg teksta možeš zatražiti sažetak, ključne zaključke, pregled rokova ili izveštaj u zadatoj strukturi. Navedi da model ne dodaje podatke koji nisu u izvoru.",
                                    List.of("Zadaj strukturu, publiku, dužinu i obavezne informacije.",
                                            "Uporedi sažetak i zaključke sa izvornim dokumentom.",
                                            "Pre slanja dokumenta proveri dozvolu i ukloni lične ili poverljive podatke."),
                                    "Napiši kratak izveštaj o završenom zadatku. Zatraži da ga organizuje u cilj, aktivnosti, rezultate, probleme i naredne korake, pa uporedi svaku stavku sa svojim zapisom.",
                                    "Dug izvorni tekst pretvara se u strukturisan izveštaj sa proverljivim zaključcima.",
                                    new ExerciseSeed("Šta treba uraditi sa AI sažetkom poslovnog dokumenta?",
                                            "Objaviti ga bez čitanja",
                                            "Uporediti ga sa izvornim tekstom i proveriti da ništa važno nije izostavljeno",
                                            "Dopuniti ga izmišljenim podacima",
                                            "Pretpostaviti da je svaki zaključak činjenica",
                                            "B", "Tačno. Sažetak mora biti proveren prema izvornom materijalu.")),
                            new LessonSeed("Planiranje radnog dana i organizacija zadataka",
                                    "ChatGPT može predložiti raspored, prioritete, nedeljni plan ili podelu projekta na korake. Koristi ga kao nacrt koji prilagođavaš stvarnim obavezama.",
                                    List.of("Navedene sastanke, trajanje zadataka, rokove i raspoloživo radno vreme.",
                                            "Zatraži vreme za pauze i označi šta ima viši prioritet.",
                                            "Proveri realnost rasporeda i nemoj tretirati predlog kao potvrdu da su obaveze završene."),
                                    "Unesi najmanje osam izmišljenih ili neosetljivih radnih zadataka i traži nedeljni raspored. Uredi ga prema stvarnim rokovima i svom kapacitetu.",
                                    "Dnevni plan prikazuje blokove zadataka, prioritete, sastanak i pauze.",
                                    new ExerciseSeed("Koja je odgovarajuća uloga ChatGPT-a u planiranju radnog dana?",
                                            "Da automatski zna sve obaveze korisnika",
                                            "Da predloži raspored i prioritete koje korisnik proverava",
                                            "Da preuzme odgovornost za ispunjenje rokova",
                                            "Da odredi raspored bez podataka o sastancima",
                                            "B", "Tačno. Model može predložiti raspored, ali korisnik proverava podatke i prilagođava plan.")),
                            new LessonSeed("Priprema prezentacija i edukativnih materijala",
                                    "ChatGPT može predložiti tok prezentacije, naslove slajdova, ključne poruke, govorni tekst i pitanja za proveru znanja. Sadržaj treba prilagoditi publici i proveriti.",
                                    List.of("Definiši temu, broj slajdova, ciljnu grupu i željeni nivo detalja.",
                                            "Traži da svaki slajd ima jednu jasnu poruku i praktičan primer.",
                                            "Proveri izvore i činjenice; vizuali treba da pojasne poruku, ne da je zaklone."),
                                    "Napravi plan prezentacije od najmanje pet slajdova o temi koju poznaješ. Proveri redosled, činjenice i prikladnost primera za publiku.",
                                    "Plan prezentacije prikazan je kao niz slajdova sa naslovima, porukama i primerima.",
                                    new ExerciseSeed("Za šta može ChatGPT praktično da pomogne pri izradi prezentacije?",
                                            "Da garantuje tačnost svih činjenica",
                                            "Da predloži strukturu, naslove i nacrt poruka",
                                            "Da zameni proveru izvora",
                                            "Da preuzme odgovornost za konačnu prezentaciju",
                                            "B", "Tačno. Alat može pomoći sa strukturom i nacrtom, dok autor proverava sadržaj.")))),
            new ModuleSeed("Produktivnost, dokumenti i analiza",
                    "Radi sa dokumentima, tabelama i ponovljivim zadacima, uz proveru dostupnosti funkcija i rezultata.",
                    List.of(
                            new LessonSeed("Rad sa dokumentima i fajlovima",
                                    "U zavisnosti od naloga i dostupnih funkcija, ChatGPT može da obradi podržane dokumente, PDF fajlove, tabele ili prezentacije. Pre otpremanja proveri šta alat podržava i da li dokument sme da se deli.",
                                    List.of("Jasno navedi šta želiš: teme, rokove, obaveze ili tabelu zadataka.",
                                            "Traži da nepoznati ili nedostajući podaci budu označeni, a ne dopunjeni nagađanjem.",
                                            "Koristi samo materijal koji imaš pravo da dostaviš i ukloni poverljive informacije."),
                                    "Izaberi dokument bez poverljivih podataka koji smeš da koristiš. Zatraži sažetak, rokove i listu obaveza, pa proveri rezultate u originalu.",
                                    "Bezbedno izabran dokument se pretvara u sažetak i tabelu obaveza za proveru.",
                                    new ExerciseSeed("Šta treba precizirati pri slanju dokumenta na analizu?",
                                            "Koji rezultat želiš i kako treba da bude strukturisan",
                                            "Samo naziv fajla",
                                            "Ništa, alat sam zna poslovni cilj",
                                            "Lozinku za otvaranje dokumenta",
                                            "A", "Tačno. Konkretan cilj i format daju smisleniji rezultat; fajl šalji samo ako je to dozvoljeno.")),
                            new LessonSeed("Rad sa tabelama i podacima",
                                    "ChatGPT može pomoći da razumeš tabelu, pripremiš Excel formule ili istražiš obrazac, a naprednija analiza zavisi od dostupnih alata i ispravnih podataka.",
                                    List.of("Objasni kolone i traženu računicu; traži da se prikažu koraci ili formula.",
                                            "Proveri formule i numeričke rezultate prema izvornim podacima.",
                                            "Povezanost u tabeli sama po sebi ne dokazuje uzrok i posledicu."),
                                    "Napravi malu tabelu sa pet proizvoda i cenama. Zatraži Excel formulu za zbir i prosečnu cenu, pa proveri oba rezultata ručnim računom.",
                                    "Jednostavna tabela cena prikazuje formulu, rezultat i nezavisnu proveru.",
                                    new ExerciseSeed("Šta je najvažnije proveriti u AI analizi tabele?",
                                            "Samo boju ćelija",
                                            "Formule, ulazne podatke i izračunate rezultate",
                                            "Samo naziv fajla",
                                            "Ništa ako je odgovor u tabeli",
                                            "B", "Tačno. Formule i brojeve proveri prema izvornim podacima.")),
                            new LessonSeed("Kreiranje ličnog poslovnog asistenta",
                                    "Za česte zadatke možeš sačuvati proverene instrukcije koje opisuju stil i format rada. Dostupnost prilagođenih uputstava i posebnih GPT alata zavisi od funkcija tvog naloga.",
                                    List.of("Napravi ponovljiv prompt za konkretan zadatak, umesto neograničenog zahteva.",
                                            "Uključi jezik, ton, format i pravilo da se nedostajući podaci ne izmišljaju.",
                                            "Prompt ne treba da sadrži lozinke, tajne niti lične podatke."),
                                    "Napiši poslovni prompt koji traži jasan tekst na srpskom, profesionalan ton, bez dodavanja nedostajućih činjenica i sa pitanjem kada nema dovoljno konteksta. Isprobaj ga na tri neosetljiva zadatka.",
                                    "Kartica sačuvanog poslovnog prompta prikazuje ton, format, granice i proveru.",
                                    new ExerciseSeed("Šta je koristan skup promptova za ponovljene zadatke?",
                                            "Zbirka proverenih instrukcija koje se mogu prilagoditi",
                                            "Arhiva nasumičnih AI odgovora",
                                            "Spisak lozinki za poslovne alate",
                                            "Automatska zamena za proveru rezultata",
                                            "A", "Tačno. Proverene instrukcije štede vreme, ali svaki rezultat i dalje treba pregledati.")))),
            new ModuleSeed("Bezbedna i odgovorna upotreba ChatGPT-a",
                    "Zaštiti poslovne i lične podatke, proveravaj činjenice i zadrži odgovornost za konačni rezultat.",
                    List.of(
                            new LessonSeed("Privatnost i zaštita poslovnih podataka",
                                    "Pre unošenja informacija proveri interna pravila organizacije, podešavanja alata i uslove korišćenja. Za vežbanje koristi izmišljene ili anonimizovane primere.",
                                    List.of("Ne unosi lozinke, pristupne podatke, identifikacione brojeve, podatke klijenata ili poslovne tajne bez izričite dozvole i odgovarajuće zaštite.",
                                            "Ukloni imena i druge identifikatore kada nisu potrebni za zadatak.",
                                            "Posebno proveri pravila pre slanja internih dokumenata ili finansijskih podataka."),
                                    "U primeru mejla prepoznaj ime klijenta i broj lične karte. Prepiši zahtev tako da koristi neutralnu oznaku klijenta i samo podatke neophodne za zadatak.",
                                    "Osetljivi podaci se uklanjaju iz poslovnog primera pre nego što se unese u AI alat.",
                                    new ExerciseSeed("Koje podatke ne treba unositi u AI alat bez odgovarajuće dozvole i zaštite?",
                                            "Opšte javne informacije",
                                            "Lozinke, identifikacione podatke i poverljive poslovne informacije",
                                            "Izmišljene podatke za vežbu",
                                            "Anonimizovan primer bez identifikatora",
                                            "B", "Tačno. Osetljive podatke isključi ili anonimizuj i poštuj pravila organizacije.")),
                            new LessonSeed("Provera informacija i odgovornost korisnika",
                                    "ChatGPT može da iznese uverljivu, ali netačnu informaciju. Korisnik zato proverava činjenice, datume, brojeve i reference i odgovoran je za dokument ili odluku koju koristi.",
                                    List.of("Uporedi tvrdnje sa pouzdanim i, kada je moguće, primarnim izvorima.",
                                            "Ne koristi AI kao jedini izvor za važnu poslovnu, pravnu ili finansijsku odluku.",
                                            "Proveri dozvole i izvore generisanog sadržaja pre objavljivanja; konačnu odluku donosi odgovorna osoba."),
                                    "Traži tri činjenice o temi koju poznaješ. Proveri ih u pouzdanim izvorima i označi šta je potvrđeno, šta treba dopuniti i šta nije potkrepljeno.",
                                    "Kontrolna lista proverava činjenice, izvor, datum i ljudsko odobrenje pre upotrebe.",
                                    new ExerciseSeed("Ko je odgovoran za konačan poslovni dokument pripremljen uz ChatGPT?",
                                            "Isključivo ChatGPT",
                                            "Korisnik ili odgovorno lice koje proverava i koristi dokument",
                                            "Internet provajder",
                                            "Niko, ako je tekst generisan automatski",
                                            "B", "Tačno. Osoba koja odobrava ili koristi rezultat zadržava odgovornost."))))
    );

    private static final List<QuizSeed> CHATGPT_QUIZ = List.of(
            new QuizSeed("Šta je ChatGPT u svakodnevnom poslovanju?",
                    "Zamena za stručno znanje i odluke", "AI pomoćnik za obradu informacija i zadatke",
                    "Baza koja garantuje tačne podatke", "Automatski odobravalac dokumenata", "B"),
            new QuizSeed("Koji elementi čine precizniji poslovni prompt?",
                    "Samo što više reči", "Zadatak, kontekst, publika i željeni format",
                    "Samo naziv alata", "Neodređen zahtev bez cilja", "B"),
            new QuizSeed("Šta znači zadati ChatGPT-u određenu ulogu?",
                    "Model dobija stvarnu licencu za tu profesiju",
                    "Odgovor dobija usmerenu perspektivu ili stil, bez garancije stručnosti",
                    "Činjenice više ne treba proveravati",
                    "Model postaje odgovoran za odluku", "B"),
            new QuizSeed("Kako postupiti sa nacrtom poslovnog mejla koji je napravio ChatGPT?",
                    "Poslati ga bez čitanja", "Proveriti podatke i urediti nacrt pre slanja",
                    "Pretpostaviti da su datumi i cene tačni", "Prepustiti modelu da obeća rok", "B"),
            new QuizSeed("Šta uraditi sa sažetkom poslovnog dokumenta?",
                    "Uporediti ga sa izvornim tekstom", "Objaviti ga bez pregleda",
                    "Dopuniti ga nepoznatim činjenicama", "Zanemariti original", "A"),
            new QuizSeed("Kako koristiti ChatGPT za raspored radnog dana?",
                    "Zatražiti predlog i prilagoditi ga stvarnim obavezama",
                    "Pretpostaviti da alat zna sve sastanke",
                    "Prepustiti mu odgovornost za rokove",
                    "Izostaviti trajanje i prioritete", "A"),
            new QuizSeed("Šta proveriti kada ChatGPT predloži formulu za tabelu?",
                    "Samo naziv formule", "Ulazne podatke, formulu i dobijeni rezultat",
                    "Samo boju ćelija", "Ništa ako postoji grafikon", "B"),
            new QuizSeed("Šta uraditi pre otpremanja poslovnog dokumenta u AI alat?",
                    "Proveriti dozvolu i ukloniti nepotrebne osetljive podatke",
                    "Dodati lozinke radi konteksta", "Poslati svaki dokument bez pregleda",
                    "Uključiti sve lične podatke", "A"),
            new QuizSeed("Kako najbolje zaštititi podatke u primeru za vežbu?",
                    "Koristiti stvarne identifikacione brojeve",
                    "Zameniti identifikatore izmišljenim ili anonimizovanim podacima",
                    "Objaviti podatke u promptu", "Dodati više podataka nego što je potrebno", "B"),
            new QuizSeed("Ko je odgovoran za konačan rezultat pripremljen uz ChatGPT?",
                    "ChatGPT", "Korisnik ili odgovorno lice koje ga proverava i koristi",
                    "Samo proizvođač računara", "Niko ako je tekst kratak", "B")
    );

    private record ModuleSeed(String title, String description, List<LessonSeed> lessons) {}

    private record LessonSeed(
            String title,
            String introduction,
            List<String> keyPoints,
            String practice,
            String imageDescription,
            ExerciseSeed exercise) {}

    private record ExerciseSeed(
            String prompt,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctAnswer,
            String feedbackCorrect) {}

    private record QuizSeed(
            String question,
            String optionA,
            String optionB,
            String optionC,
            String optionD,
            String correctAnswer) {}
}
