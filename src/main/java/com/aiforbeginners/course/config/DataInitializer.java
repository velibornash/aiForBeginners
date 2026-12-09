package com.aiforbeginners.course.config;

import com.aiforbeginners.course.model.*;
import com.aiforbeginners.course.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@Order(1)
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SectionRepository sectionRepository;
    private final LessonRepository lessonRepository;
    private final ExerciseRepository exerciseRepository;
    private final QuizQuestionRepository quizQuestionRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.bootstrap.admin-password:admin123}")
    private String adminPassword;

    @Value("${app.bootstrap.user-password:user123}")
    private String demoUserPassword;

    @Override
    @Transactional
    public void run(String... args) {
        initUsers();
        if (lessonRepository.count() == 0) {
            initCourse();
        }
        if (quizQuestionRepository.count() == 0) {
            initQuiz();
        }
        fixMiniCheckHeading();
        initFirstLessonImage();
    }

    private void fixMiniCheckHeading() {
        for (Lesson lesson : lessonRepository.findAll()) {
            String content = lesson.getContent();
            if (content != null && content.contains("Mini proveru")) {
                lesson.setContent(content.replace("Mini proveru", "Mini provera"));
                lessonRepository.save(lesson);
            }
        }
    }

    private void initFirstLessonImage() {
        List<Lesson> lessons = lessonRepository.findAllBySectionSortOrderThenLessonSortOrder().stream()
                .filter(lesson -> lesson.getSection().getTitle().startsWith("Nedelja "))
                .toList();
        List<String> imagePaths = List.of(
                "/images/lessons/lekcija1.jpeg",
                "/images/lessons/lekcija2.jpeg",
                "/images/lessons/lekcija3.jpeg",
                "/images/lessons/lekcija4.jpeg",
                "/images/lessons/lekcija5.jpeg",
                "/images/lessons/lekcija6.jpeg",
                "/images/lessons/lekcija7.jpeg",
                "/images/lessons/lekcija8.jpeg",
                "/images/lessons/lekcija9.jpeg",
                "/images/lessons/lekcija10.jpeg",
                "/images/lessons/lekcija11.jpeg",
                "/images/lessons/lekcija12.jpeg",
                "/images/lessons/lekcija13.jpeg",
                "/images/lessons/lekcija14.jpeg",
                "/images/lessons/lekcija15.jpeg",
                "/images/lessons/lekcija16.jpeg",
                "/images/lessons/lekcija17.jpeg",
                "/images/lessons/lekcija18.jpeg",
                "/images/lessons/lekcija19.jpeg",
                "/images/lessons/lekcija20.jpeg",
                "/images/lessons/lekcija21.jpeg",
                "/images/lessons/lekcija22.jpeg",
                "/images/lessons/lekcija23.jpeg",
                "/images/lessons/lekcija24.jpeg",
                "/images/lessons/lekcija25.jpeg",
                "/images/lessons/lekcija26.jpeg",
                "/images/lessons/lekcija27.jpeg",
                "/images/lessons/lekcija28.jpeg");

        for (int i = 0; i < Math.min(lessons.size(), imagePaths.size()); i++) {
            Lesson lesson = lessons.get(i);
            if (lesson.getImagePath() == null || lesson.getImagePath().isBlank()) {
                lesson.setImagePath(imagePaths.get(i));
                lessonRepository.save(lesson);
            }
        }
    }

    private void initUsers() {
        if (userRepository.count() == 0) {
            userRepository.save(User.builder()
                    .firstName("AI").lastName("Administrator")
                    .email("admin@ai-beginners.local")
                    .password(passwordEncoder.encode(adminPassword))
                    .role(Role.ADMIN).enabled(true).build());
            userRepository.save(User.builder()
                    .firstName("AI").lastName("User")
                    .email("user@ai-beginners.local")
                    .password(passwordEncoder.encode(demoUserPassword))
                    .role(Role.USER).enabled(true).build());
        }
    }

    private void initCourse() {
        String[][] sections = {
            {"Nedelja 1: Osnove veštačke inteligencije", "Saznaj šta je AI i nauči prvi put da ga primeniš."},
            {"Nedelja 2: Prompteri i pouzdani rezultati", "Nauči kako da postaviš jasne zahteve i proveriš odgovore."},
            {"Nedelja 3: Praktična primena i alati", "Pretvori AI u pomoćnika za učenje, rad i svakodnevne zadatke."},
            {"Nedelja 4: Odgovorno korišćenje i sopstveni projekat", "Razumej rizike, zaštiti podatke i napravi praktičan plan primene."}
        };

        String[][] lessons = {
            {"Šta je veštačka inteligencija?", "AI je skup metoda pomoću kojih računari uče obrasce iz podataka i generišu odgovore ili odluke.", "AI ne „misli\" kao osoba, već izračunava verovatne rezultate na osnovu treniranih podataka.", "Najlakše ga prepoznaješ kroz zadatke: klasifikacija, preporuka, prevođenje i generisanje teksta.", "Zapiši jedan zadatak iz svog života koji bi bio lakši ako sistem prepozna obrazac.", "Ilustracija početnika koji bira između asistent za tekst, pretraga slika i pametna preporuka."},
            {"AI, mašinsko učenje i duboko učenje", "Mašinsko učenje je način da sistem uči iz primera, a duboko učenje je podvrsta koja koristi neuronske mreže.", "AI je širije polje, ML je jedan pristup, a duboko učenje je specifičan pristup u okviru ML-a.", "Pitanje „šta poboljšava rezultat?\" je važnije od memorisanja naziva.", "Razvrstaj reči AI, mašinsko učenje i duboko učenje u odnosu širine pojmova.", "Koncentrični krugovi: AI najveći, mašinsko učenje srednji, duboko učenje najmanji."},
            {"Kako sistem uči iz podataka?", "Model uči iz velikog broja primeraka tako što prilagođava unutrašnje parametre da smanji greške.", "Učenje zavisi od kvaliteta i raznovrsnosti podataka, ne samo od njihove količine.", "Loši primeri, nedostajući podaci i pristrasni primeri mogu dati loš rezultat.", "Za zadatak „prepoznaj zelenu jabuku\" napiši koji primeri i uslove čine dobar skup podataka.", "Jednostavan dijagram ulazni primeri, model i ispravak greške."},
            {"Podaci, ulazi i izlazi", "Svaki AI sistem ima ulaz koji obrađuje i izlaz koji vraća.", "Ulaz može biti pitanje, slika, zvuk ili tabela; izlaz može biti tekst, oznaka ili preporuka.", "Dobro definiši šta ti treba i u kom obliku da rezultat bude koristan.", "Prethodni zadatak pretvori u tabelu sa kolonama: ulaz, željeni izlaz, kriterijum uspeha.", "Tabela sa redovima za tekst, sliku i zvuk; uloge ulaz/model/izlaz."},
            {"Prediktivni i generativni AI", "Prediktivni AI procenjuje rezultat ili kategoriju, a generativni AI stvara novi tekst, sliku, zvuk ili kod.", "Prediktivni primer je filtriranje nepoželjne pošte; generativni primer je pisanje kratke poruke.", "Mogu se kombinovati: jedan sistem proceni nameru, drugi odgovori.", "Za četiri situacije odluči da li je prediktivna ili generativna AI funkcija potrebnija.", "Podela na dve strane: predviđanje, ocena i preporuka naspram stvaranja novih sadržaja."},
            {"Osnovni modeli i trenirana veština", "Model je sistem obučen da izvršava određene vrste zadataka.", "Veći model nije uvek najbolji; važni su zadatak, cena, brzina i pouzdanost.", "Osnovni modeli mogu da obrade mnogo zadataka, ali ih i dalje treba usmeriti promptom i podacima.", "Izaberi najmanji opravdani model za sažimanje, klasifikaciju i kreativno pisanje.", "Matrica zadataka i preferencija modela: jednostavan/napredan, brz/spor."},
            {"Tvoj prvi interaktivni zadatak", "U ovim lekcijama koristiš AI kao pomoćnika, ne kao samostalni izvor istine.", "Dobro pitanje navodi cilj, kontekst, željeni format i ograničenja.", "Počni jednostavno: „Objasni X početniku u pet rečenica, navedi primer i proveri da li je jasno.\"", "Napiši prvi prompt za objašnjenje teme, pa ga poboljšaj dodavanjem publike i formata.", "Četiri kartice: cilj, publika, format i ograničenja prompta."},
            {"Anatomija dobrog prompta", "Prompt je instrukcija koju daješ modelu.", "Jasno navedeni cilj, kontekst, publika i format smanjuju broj pogrešnih rezultata.", "Izbegavaj nejasne zahteve poput „Napiši nešto dobro\".", "Prepiši slab prompt u način: cilj + publika + format + kriterijum kvaliteta.", "Šablon prompta razložen na obojene delove."},
            {"Kontekst, primer i ograničenje", "Kontekst objašnjava situaciju u kojoj se rezultat koristi.", "Primeri pokazati stilu i nivoa; ograničenja sprečavaju nepotrebne ili neprihvatljive odgovore.", "Manje, relevantnih informacija obično radi bolje od velike količine neorganizovanog teksta.", "Dodaj dva primerka dobre poruke i traži da se sledeća poruka prilagodi istom tonu.", "Kartice sa ulaznim tekstom, primerom i očekivanim izlaganjem."},
            {"Razgovor u više koraka", "AI razgovor ima više deonica: svako pitanje i odgovor grade kontekst.", "Ne pretpostavljaj da model pamti sve; ako je tema dugačka, sažmi ključne odluke.", "Počni široko, pa suzi zahtev u narednim koracima.", "Odaberi temu i napravi tri koraka razgovora: objašnšenje, primer, proveru razumevanja.", "Vodoravna sukcesija koraka u razgovoru."},
            {"Rola i ton odgovora", "Možeš tražiti da model odgovara u ulozi nastavnika, urednika ili istraživača.", "Rola poboljšava stil samo ako je povezana sa jasnim zadatkom i standardima.", "Ispusti anegdotsku ulogu i zadrži konkretnu odgovornost i format.", "Napiši isti zahtev u tonu nastavnika, stručnog analitičara i prijateljskog mentora.", "Tri balona sa istim podacima u različitim tonovima."},
            {"Hallucinacije i činjenice", "Halucinacija je uverljiv odgovor koji nije zasnovan na istinitim ili poznatim činjenicama.", "Model može zvučati samouvereno i pogrešiti.", "Koristite proverljivi izvor i ne smatrajte odgovor istinom bez verifikacije.", "Za tvrđenje iz AI odgovora napiši kako bi ga proverio u nezavisnom izvoru.", "Ilustracija odgovora sa oznakama „činjenično\", „pretpostavljeno\" i „za proveru\"."},
            {"Kritičko verifikovanje izvora", "Svaki odgovor koji utiče na odluku proveri kroz pouzdane izvore.", "Proveri autor, datum, metod, okolnost i primarnost izvora.", "Za zdravstvene, pravne i finansijske teme konsultuj stručnjaka.", "Izaberi dva izvora za istu tvrdnju i uporedi ko ima više dokaza.", "Lista za proveru izvora sa ikonama za autor, datum i dokument."},
            {"Bezbednost i privatnost podataka", "Nikad ne unosi u AI alat tajne, lozinke, lične podatke ili poverljive poslovne dokumente.", "Anonimizuj podatke zamenom imena i identifikatora.", "Čuvanje podataka i način obuke zavise od politika alata.", "Pronađi tri osetljive informacije u primeru i napiši bezbedniju verziju.", "Bezbednosni štit između korisnika, prompta i spoljnog alata."},
            {"Šta su AI agenti?", "AI agent je sistem koji planira korake i koristi alate ili informacije da izvrši zadatak.", "Agent može pretraživati, kreirati dokumente ili pokretati radnje, ali zahteva ograničenja i pregled.", "Čovek treba da potvrdi važne odluke i posledice.", "Podeli zadatak „pripremi prezentaciju\" na korake koje agent može i ne može sam da uradi.", "Dijagram cilja, plana, alata i ljudskog odobrenja."},
            {"Promptni radni tok", "Dobar radni tok deli veliki zadatak na mali, proverljivi korak.", "Ulazni materijal, obrada, revizija i konačna odluka čine pouzdanu sekvencu.", "Svaki korak treba imati očekivani rezultat i kriterijum.", "Napravi pet koraka za pretvaranje dugog članka u kratku studiju slučaja.", "Procesna traka sa ulazom, obradom, proverom i isporukom."},
            {"Sažimanje i struktura teksta", "Sažimanje zadržava suštinu, glavno pitanje i ključne zaključke.", "Navedi dužinu, publiku i obavezne informacije u promptu.", "Nakon sažetka proveri da li je izostavljena važna činjenica.", "Sažmi jedan tekst u tri rečenice i izdvoj dve potencijalno nejasne tačke.", "Dugačak paragraf koji se pretvara u tri kratke kartice."},
            {"Prepisivanje i prilagođavanje teksta", "AI može promeniti dužinu, ton i format teksta bez menjanja činjenica.", "Traži eksplicitno šta treba zadržati i šta smete promeniti.", "Prepisivanje ne sme prećutkati ograničenja ili promeniti smisao.", "Prilagodi tehničku poruku klijentu koji nema tehničko znanje.", "Jedan izvorni tekst i tri ciljne publike."},
            {"Generisanje ideja i procena", "AI može brzo proizvesti mnogo ideja, ali korisnik bira i ocenjuje najbolje.", "Dobra ideja je upotrebljiva, pristupačna i povezana sa ciljem.", "Koristi kriterijume kao što su trošak, vreme, uticaj i rizik.", "Napravi pet ideja za projekat i ocenavi ih po uticaju i naporu.", "Tablica ideja sa procenom uticaja i napora."},
            {"Analiza podataka bez koda", "Bez koda možeš analizirati malu tabelu i tražiti tumačenje obrazaca.", "Ne zaključuj uzročnost samo iz korelacije.", "AI treba dati rezultat uz metodu i objašnjenje ograničenja.", "Izaberi tri od merljive kolone i postavi pitanje koje otkriva obrazac.", "Jednostavna tabela i grafikon sa trendom."},
            {"Automatizacija svakodnevnog rada", "Automatizacija povezuje ponavljajuću radnju sa jasnim pravilima i automatskim izvršenjem.", "Počni sa zadacima koji su učestalimi, prostima i imaju mali rizik.", "Čovek ostaje u procesu kada se donosi važna ili nenormalna odluka.", "Izaberi jednu rutinsku radnju i napiši tri koraka automatizacije.", "Lanac: ulazni događaj, pravilo, rezultat i proveravač."},
            {"AI u timu i organizaciji", "AI može pomoći u brzini rada, ali ostaje odgovornost tima za konačan rezultat.", "Uvedi jasne smernice: šta je dozvoljeno, šta se proverava i ko odobrava.", "Transparentnost i kvalitet važniji su od brzog korišćenja bez kontrola.", "Napravi mini pravilo za timsku upotrebu AI alata u tri tačke.", "Timski proces sa autorom, AI asistentom i revidentom."},
            {"Vizuelni AI i generisanje slika", "Vizuelni AI stvara ili menja sliku na osnovu opisnog zahteva i primerka.", "Poboljšaj sliku navodeći subjekt, stil, svetlo, kompoziciju i ograničenja.", "Pravo na autorstvo, privatnost i tačnost moraju biti razmatrani pre objavljivanja.", "Napiši prompt za neutralnu ilustraciju tečaja bez teksta i prepoznatljivih osoba.", "Mrežni plan slike: predmet, pozadina, svetlo i stil."},
            {"Kreiranje prezentacije i studije", "AI može izraditi strukturu prezentacije, ali ti biraš činjenice i vizuale.", "Svaka tvrdnja treba imati izvor i jasnu razliku između tvrdnje i dokaza.", "Vizual treba da pojasni poruku, ne da je zaklanja dekoracijom.", "Napravi šest slajdova za kratku studiju: problem, cilj, činjenice, rešenje, rezultat, rizik.", "Šest mini slajdova raspoređenih po prioritetu poruke."},
            {"Pristrasnost i pravednost", "Pristrasnost nastaje kad podaci, dizajn ili odluka ne predstavljaju sve grupe pravedno.", "AI može pojačati postojeće nejednake obrasce.", "Testiraj rezultate na različitim grupama, jezicima i situacijama.", "Za preporučeni scenario identifikuj jednu moguću pristrasnost i način njenog testiranja.", "Dijagram jednakih kriterijuma primenjenih na različite grupe korisnika."},
            {"Autorska prava i odgovornost", "Generisani sadržaj može podsećati na postojeći materijal ili dokumente bez jasnog vlasništva.", "Sadržaj treba koristiti samo ako je licenca dozvoljena i izvor nije poverljiv.", "Ljudska odgovornost ostaje kada se objavi ili primeni rezultat koji je predložio AI.", "Za sliku i tekst proveri licencu, izvor i ugovor o autorskim pravima.", "Lanac odgovornosti: alat, korisnik, vlasnik i objava."},
            {"Budućnost AI posla i učenja", "AI menja način rada, ali ne briše veštine kao što su rasuđivanje, komunikacija i procena.", "Najkorisnija veština je da znaš kada da koristiš AI i kako da proveriš rezultat.", "Kontinuirani učenje i praktični projekti daju trajnu vrednost.", "Napiši tri veštine koje želiš da razviješ uz pomoć AI u narednih 90 dana.", "Putanja učenja sa osnovama, praksom i proverom znanja."},
            {"Završni mini projekat", "Mini projekat treba da pokaže cilj, process, rezultat i ograničenja.", "Izaberi problem koji možeš rešiti u kratko vreme bez osetljivih podataka.", "Predaj kratku dokumentaciju: problem, prompt, rezultat, reviziju i sledeći korak.", "Napravi jedan praktičan proizvod: plan učenja, sažetak tekst, automatizaciju ili skup slajdova.", "Šablon mini projekta: problem, rešenje, dokaz i refleksija."}
        };

        String[][][] sectionLessons = {
            {lessons[0], lessons[1], lessons[2], lessons[3], lessons[4], lessons[5], lessons[6]},
            {lessons[7], lessons[8], lessons[9], lessons[10], lessons[11], lessons[12], lessons[13]},
            {lessons[14], lessons[15], lessons[16], lessons[17], lessons[18], lessons[19], lessons[20]},
            {lessons[21], lessons[22], lessons[23], lessons[24], lessons[25], lessons[26], lessons[27]}
        };

        int lessonNumber = 1;
        for (int s = 0; s < sections.length; s++) {
            Section section = sectionRepository.save(Section.builder()
                    .title(sections[s][0]).description(sections[s][1])
                    .sortOrder(s + 1).build());
            for (int i = 0; i < sectionLessons[s].length; i++) {
                String[] l = sectionLessons[s][i];
                Lesson lesson = lessonRepository.save(Lesson.builder()
                        .title(l[0]).content(buildLessonContent(lessonNumber, l))
                        .sortOrder(i + 1).section(section).build());
                addExercise(lesson, lessonNumber);
                lessonNumber++;
            }
        }
    }

    private String buildLessonContent(int day, String[] lesson) {
        StringBuilder html = new StringBuilder();
        html.append("<h3>Dan ").append(day).append(": ").append(lesson[0]).append("</h3>");
        html.append("<p>").append(lesson[1]).append("</p>");
        html.append("<h4>Ključna razumevanja</h4><ul>");
        html.append("<li>").append(lesson[2]).append("</li>");
        html.append("<li>").append(lesson[3]).append("</li></ul>");
        html.append("<div class=\"alert alert-info\"><strong>Zadatak za danas:</strong> ").append(lesson[4]).append("</div>");
        html.append("<div class=\"lesson-image-placeholder p-4 my-3 text-center border rounded\" role=\"img\" ");
        html.append("aria-label=\"").append(escapeHtml(lesson[5])).append("\">");
        html.append("<strong>Slika za lekciju</strong><br><span>").append(escapeHtml(lesson[5])).append("</span></div>");
        html.append("<h4>Mini provera</h4><p>Na kraju lekcije reši interaktivnu vežbu ispod teksta.</p>");
        return html.toString();
    }

    private String escapeHtml(String value) {
        return value.replace("&", "&amp;").replace("\"", "&quot;").replace("<", "&lt;").replace(">", "&gt;");
    }

    private void addExercise(Lesson lesson, int day) {
        String[][] exercises = {
            {"Koji primer najbolje opisuje AI?", "Pravilo koje zatvoren u naredbi", "Sistem koji uči obrazac iz podataka", "Elektronski kalkulator", "Skup fotografija", "B", "Tačno. AI sistem koristi podatke i obrazce da izvrši zadatak."},
            {"Kako se odnose pojmovi?", "Duboko učenje je šire od AI", "Mašinsko učenje je oblik AI", "AI je podvrsta baze podataka", "Svi pojmovi su isti", "B", "Mašinsko učenje je pristup u okviru šire oblasti AI."},
            {"Šta najviše utiče na kvalitet učenja?", "Boja interfejsa", "Broj i kvalitet primeraka", "Dužina šifre", "Naziv računara", "B", "Model uči iz primera, pa su relevantni i raznovrsni primeri ključni."},
            {"Koji primer ima jasne ulaz i izlaz?", "Telefon", "Izvorni tekst i klasifikacija tog teksta", "Komandna linija", "Internet", "B", "Ulaz i izlaz treba imati jasnu definiciju da bi sistem bio merljiv."},
            {"Za koju situaciju koristiš prediktivni AI?", "Predviđanje da li poruka sadrži spam", "Pisanje nove pesme", "Kreiranje fotografije", "Prevaiđenje jezika", "A", "Prediktivni AI procenjuje klasu ili rezultat."},
            {"Šta treba uzeti u obzir pri izboru modela?", "Samo ime modela", "Zadatak, cena, brzina i pouzdanost", "Samo veličinu ekrana", "Sam broj slova", "B", "Izbor zavisi od praktičnih zahteva i ograničenja."},
            {"Koja struktura prompta je najsigurnija?", "Samonaloga bez cilja", "Cilj + publika + format + kriterijum", "Lista nasumičnih reči", "Novi problem bez konteksta", "B", "Jasna struktura gradi pouzdaniji i korisniji rezultat."},
            {"Šta treba dodati slabom promptu?", "Što više tema", "Cilj, kontekst i format", "Nasumičan šablon", "Samo dužu lozinku", "B", "Cilj, kontekst i format su osnovni elementi prompta."},
            {"Zašto se koristi primer u promptu?", "Da bi se model zbunio", "Da bi označio stil i očekivan format", "Da bi se smanjila količina podataka", "Da bi se izbegla verificiranje", "B", "Primer pomaže modelu da razume željeni stil i strukturu."},
            {"Kako treba nastaviti dug razgovor?", "Ponoviti sve bez sažimanja", "Sažeti odluke i nastaviti sa novim ciljem", "Zaboraviti prethodni cilj", "Poslati isti zahtev", "B", "Sažimanje i jasno usmeravanje olakšavaju nastavak."},
            {"Zašto je uloga korisna u promptu?", "Uvek garantuje tačnost", "Pomaže da se definšu stil i odgovornost", "Zamenjuje podatke", "Eliminiše proveru", "B", "Rola usmerava stil, ali ne zamenjuje kriterijume i proveru."},
            {"Kako se naziva uverljiv, ali pogrešan odgovor?", "Sažimanje", "Halucinacija", "Klasifikacija", "Automatizacija", "B", "Halucinacija je uverljiv odgovor koji nije tačan ili potvrđen."},
            {"Šta je bitno pri proveri izvora?", "Samo popularnost", "Autor, datum, metod i primarnost", "Broj emotikona", "Boja strane", "B", "Pouzdani izvori imaju proverljive podatke i jasnu metodologiju."},
            {"Koji podatak ne bi trebalo slati u AI alat?", "Opšta lekcija", "Lozinka ili poverljivi identifikator", "Javno pravilo", "Neutravna definicija", "B", "Osetljive i tajne podatke treba zaštiti i isključiti iz prompta."},
            {"Koji korak je obavezan kod AI agenta?", "Samostalna važna odluka", "Ljudski pregled važnih odluka", "Brisanje svih podataka", "Isključivanje alata", "B", "Agent treba ljudsku kontrolu pre važnih posledica."},
            {"Šta čini dobar radni tok?", "Jedan veliki nejasan korak", "Mali koraci sa jasnim rezultatima i proverom", "Bez povratne sprege", "Slanje svih podataka", "B", "Podeljeni koraci i provere čine radni tok pouzdanim."},
            {"Koji kriterijum treba uzeti za sažimanje?", "Nasumična dužina", "Publika, dužina i obavezne informacije", "Samo ton", "Samo ključne reči", "B", "Sažetak mora imati jasnu publiku i obavezne činjenice."},
            {"Šta je bezbedno prepisati?", "Svako poverljivo delo", "Sadržaj koji smete koristiti i čiji smisao ostaje isti", "Svaki tekst bez provere", "Tekst sa lažnim tvrdnjama", "B", "Autorska prava i tačnost ostaju važni pri prepisivanju."},
            {"Koji kriterijum najbolji ocenjuje ideju?", "Sam broj reči", "Uticaj, trošak i vreme", "Samo zanimljiv naziv", "Samo boja", "B", "Praktična procena koristi merljive kriterijume."},
            {"Šta ne smeš zaključiti iz korelacije?", "Da postoji obrazac", "Neposredno uzročnost", "Da treba proveriti podatke", "Da grafikon ima trend", "B", "Korelacija ne dokazuje uzročnost."},
            {"Koji zadatak je dobar za automatizaciju?", "Iznimna pravna odluka", "Ponavljajući zadatak sa jasnim pravilima", "Slučaj bez kriterijuma", "Osetljiva tajna odluka", "B", "Automatizacija je najbezbednija za ponavljajuće, jasne zadatke."},
            {"Ko je odgovoran za finalni rezultat u timu?", "Isključivo AI alat", "Tim i osoba koja odobrava rezultat", "Sam korisnik bez procesa", "Niko", "B", "Tim i osoba koja odobrava rezultat ostaju odgovorni."},
            {"Koji detalj poboljšava prompt za sliku?", "Sam cilj", "Subjekt, stil, svetlo i kompoziciju", "Samo emotikon", "Nasumičan tekst", "B", "Vizuelni prompt treba precizne komponente."},
            {"Šta AI može da pomogne u prezentaciji?", "Potvrditi nečije tajne", "Izraditi strukturu i nacrt poruka", "Zameniti zakon", "Garantovati činjenice", "B", "AI pomaže strukturu, ali činjenice i odgovornost ostaju ljudski."},
            {"Kako smanjuješ rizik pristrasnosti?", "Koristiš samo jednu grupu", "Testiraš više grupa i kriterijuma", "Skrivam greške", "Izbežeš reviziju", "B", "Raznovrsni testovi otkrivaju nejednaka ponašanja."},
            {"Šta proveriti pre objave generisanog sadržaja?", "Samo dužinu", "Licencu, izvor i autorska prava", "Samo font", "Samo vreme objave", "B", "Objava zahteva proveru vlasništva i licenciranja."},
            {"Koja veština ostaje važna uz AI?", "Samo pisanje prompta", "Rasuđivanje, komunikacija i procena", "Samo brzina prepisivanja", "Samo memorisanje", "B", "AI ne zamenjuje procenu i profesionalne veštine."},
            {"Šta dobar mini projekat mora imati?", "Samo rezultat", "Problem, proces, rezultat i ograničenja", "Puno beznačajnih detalja", "Nije potrebno proveren", "B", "Mini projekat pokazuje celokupan rad i refleksiju."}
        };

        String[] e = exercises[day - 1];
        exerciseRepository.save(Exercise.builder()
                .lesson(lesson).prompt(e[0]).optionA(e[1]).optionB(e[2])
                .optionC(e[3]).optionD(e[4]).correctAnswer(e[5])
                .feedbackCorrect(e[6]).feedbackWrong("Još jednom proveri ključni koncept i pokušaj ponovo.")
                .sortOrder(1).build());
    }

    private void initQuiz() {
        String[][] quiz = {
            {"Šta je AI?", "Računar koji uvek nema greške", "Sistem koji uči obrasce i izvodi zadatke", "Sam program za internet", "Baza podataka", "B"},
            {"Koji odnos je tačan?", "Mašinsko učenje je širak od AI", "Mašinsko učenje je pristup u okviru AI", "AI je podvrsta ML", "Duboko učenje nema veze sa AI", "B"},
            {"Šta najviše utiče na kvalitet modela?", "Kvalitet i raznovrsnost podataka", "Broj ikona", "Boja interfejsa", "Naziv korisnika", "A"},
            {"Šta je prompt?", "Instrukcija koju daješ modelu", "Vrsta baze podataka", "API ključ", "Kompresovani fajl", "A"},
            {"Koji elementi čine dobar prompt?", "Cilj, kontekst, publika i format", "Samo puno znakova", "Samo emotikoni", "Nasumične reči", "A"},
            {"Šta je halucinacija?", "Uverljiv, ali pogrešan ili nepotvrđen odgovor", "Brzina odgovora", "Kratak odgovor", "Greška u fontu", "A"},
            {"Šta najpre uradiš sa AI tvrdnjom?", "Pretpostavi da je tačna", "Proveri pouzdani izvor", "Podeli je svima", "Prepiši je bez provere", "B"},
            {"Koji podaci su rizični za prompt?", "Lozinke i lični identifikatori", "Javna definicija", "Opšta tema", "Izdvojeni primer bez identiteta", "A"},
            {"Šta može AI agent?", "Garantovati ispravnu odluku", "Planirati korake i koristiti alate uz ograničenja", "Brisati svako poverljivo delo", "Zameniti ljudski pregled", "B"},
            {"Koja funkcija je prediktivna?", "Generisanje pesme", "Procena da li poruka sadrži spam", "Crtanje slike", "Pisanje priče", "B"},
            {"Zašto je važno sažeti dug razgovor?", "Da se izrade duže poruke", "Da se zadrže ključne odluke i omogući nastavak", "Da se uključe svi podaci", "Da se izbegne nova pitanja", "B"},
            {"Kako smanjuješ pristrasnost?", "Testiraš različite grupe i situacije", "Koristiš samo jednu populaciju", "Izbegavaš reviziju", "Skrivaš rezultate", "A"},
            {"Koji zadatak je dobar za automatizaciju?", "Ponavljajuća radnja sa jasnim pravilima", "Odluka o životu bez procene", "Poverljivi ugovor bez pregleda", "Nasumična veća investicija", "A"},
            {"Šta korelacija ne dokazuje?", "Da postoji povezanost", "Uzročnost", "Da treba ispitati podatke", "Da grafikon ima obrazac", "B"},
            {"Šta je bezbedan način za korišćenje osetljivih podataka?", "Anonimizacija i saglasnost", "Slanje lozinki", "Slanje puno identifikatora", "Objava tajne poruke", "A"},
            {"Šta treba proveriti kod generisane slike?", "Licencu i pravo na autorsko delo", "Samo rezoluciju", "Samo naziv fajla", "Samo boju pozadine", "A"},
            {"Zašto je ljudski pregled važan?", "Zato što AI nema odgovornost i može pogrešiti", "Zato što AI uvek tačan", "Zato što se prompt ne može promeniti", "Zato što su podaci besplatni", "A"},
            {"Koji radni tok je pouzdan?", "Ulaz, obrada, revizija, isporuka", "Nasumična obrada bez kriterijuma", "Isporučivanje bez provere", "Jedan nejasan korak", "A"},
            {"Šta treba imati završni mini projekat?", "Problem, proces, rezultat i ograničenja", "Samo ekran sa sliku", "Samo ime", "Bez ikakvog objašnjenja", "A"},
            {"Koja veština ostaje ključna uz AI?", "Kritička procena i odgovornost", "Pamćenje svih izlaza", "Samo brzina tipkanja", "Verovanje svakom odgovoru", "A"}
        };
        for (int i = 0; i < quiz.length; i++) {
            String[] q = quiz[i];
            quizQuestionRepository.save(QuizQuestion.builder()
                    .questionText(q[0]).optionA(q[1]).optionB(q[2])
                    .optionC(q[3]).optionD(q[4]).correctAnswer(q[5])
                    .sortOrder(i + 1).build());
        }
    }
}
