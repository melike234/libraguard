package com.libraguard.config;

import com.libraguard.model.AppUser;
import com.libraguard.model.AuditLog;
import com.libraguard.model.Book;
import com.libraguard.model.Feedback;
import com.libraguard.model.FeedbackStatus;
import com.libraguard.model.FeedbackType;
import com.libraguard.model.Loan;
import com.libraguard.model.LoanStatus;
import com.libraguard.model.Member;
import com.libraguard.model.Reservation;
import com.libraguard.model.Role;
import com.libraguard.repository.AppUserRepository;
import com.libraguard.repository.AuditLogRepository;
import com.libraguard.repository.BookRepository;
import com.libraguard.repository.FeedbackRepository;
import com.libraguard.repository.LoanRepository;
import com.libraguard.repository.MemberRepository;
import com.libraguard.repository.ReservationRepository;
import com.libraguard.service.LibraryPolicy;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;

@Component
@ConditionalOnProperty(name = "libraguard.seed.enabled", havingValue = "true")
public class DataInitializer implements CommandLineRunner {

    private final BookRepository bookRepository;
    private final MemberRepository memberRepository;
    private final AppUserRepository userRepository;
    private final LoanRepository loanRepository;
    private final ReservationRepository reservationRepository;
    private final FeedbackRepository feedbackRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(
            BookRepository bookRepository,
            MemberRepository memberRepository,
            AppUserRepository userRepository,
            LoanRepository loanRepository,
            ReservationRepository reservationRepository,
            FeedbackRepository feedbackRepository,
            AuditLogRepository auditLogRepository,
            PasswordEncoder passwordEncoder
    ) {
        this.bookRepository = bookRepository;
        this.memberRepository = memberRepository;
        this.userRepository = userRepository;
        this.loanRepository = loanRepository;
        this.reservationRepository = reservationRepository;
        this.feedbackRepository = feedbackRepository;
        this.auditLogRepository = auditLogRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            String encoded = passwordEncoder.encode("libraguard");
            userRepository.saveAll(List.of(
                    new AppUser("admin", "Sistem Yöneticisi", "admin@libraguard.local", encoded, Role.ADMIN),
                    new AppUser("librarian", "Kütüphane Görevlisi", "librarian@libraguard.local", encoded, Role.LIBRARIAN),
                    new AppUser("member", "Ayşe Yılmaz", "ayse.yilmaz@libraguard.local", encoded, Role.MEMBER),
                    new AppUser("member2", "Mehmet Kaya", "mehmet.kaya@libraguard.local", encoded, Role.MEMBER),
                    new AppUser("member3", "Zeynep Demir", "zeynep.demir@libraguard.local", encoded, Role.MEMBER),
                    new AppUser("member4", "Can Öztürk", "can.ozturk@libraguard.local", encoded, Role.MEMBER),
                    new AppUser("member5", "Elif Şahin", "elif.sahin@libraguard.local", encoded, Role.MEMBER)
            ));
        }

        if (bookRepository.count() == 0 && memberRepository.count() == 0) {
            Book cleanCode = new Book(
                    "Clean Code", "Robert C. Martin", "9780132350884", "Yazılım", 4, 3,
                    "Okunabilir, bakımı kolay ve sürdürülebilir yazılım geliştirme ilkelerini gerçek kod örnekleriyle anlatan temel mühendislik rehberi.",
                    "Temiz kod, bir sonraki geliştiriciye gösterilen özenin en açık kanıtıdır."
            );
            Book sucVeCeza = new Book(
                    "Suç ve Ceza", "Fyodor Dostoyevski", "9780143058144", "Roman", 3, 2,
                    "St. Petersburg'da yoksulluk içindeki genç hukuk öğrencisi Raskolnikov'un işlediği suçun ardından yaşadığı derin vicdan hesaplaşmasını konu alır.",
                    "İnsan her şeye alışır; ama vicdanın sesini susturmak o kadar kolay değildir."
            );
            Book kurkMantolu = new Book(
                    "Kürk Mantolu Madonna", "Sabahattin Ali", "9789753638029", "Roman", 5, 4,
                    "Sessiz ve içe dönük Raif Efendi'nin gençliğinde Berlin'de yaşadığı unutulmaz aşkı ve kırgınlıklarını siyah kaplı bir defter üzerinden anlatır.",
                    "Bir insanı sevmekle başlar her şey; anlaşılmak ise ömrün en nadir armağanıdır."
            );
            Book effectiveJava = new Book(
                    "Effective Java", "Joshua Bloch", "9780134685991", "Yazılım", 2, 0,
                    "Java dilinde güvenilir, performanslı ve hatasız kod yazmak için 90'dan fazla somut tasarım ve uygulama kuralı sunar.",
                    "İyi tasarlanmış bir API, doğru kullanılması kolay, yanlış kullanılması zor olandır."
            );
            Book sapiens = new Book(
                    "Sapiens", "Yuval Noah Harari", "9780062316097", "Tarih", 3, 3,
                    "İnsanlığın avcı-toplayıcı dönemden tarım, bilim ve dijital çağ devrimlerine uzanan kültürel ve tarihsel yolculuğunu inceler.",
                    "İnsanları diğer türlerden ayıran en büyük güç, ortak hikâyeler etrafında iş birliği yapabilmeleridir."
            );
            Book orwell1984 = new Book(
                    "1984", "George Orwell", "9780451524935", "Roman", 1, 0,
                    "Her adımın gözetlendiği ve gerçeğin sürekli yeniden yazıldığı totaliter bir düzende özgür düşünceyi korumaya çalışan Winston Smith'in hikâyesi.",
                    "Geçmişi kontrol eden geleceği kontrol eder; bugünü kontrol eden ise geçmişi."
            );
            Book dune = new Book(
                    "Dune", "Frank Herbert", "9780441172719", "Bilim Kurgu", 2, 0,
                    "Çöl gezegeni Arrakis'te baharat tekeli, siyaset, ekoloji ve kader ekseninde şekillenen modern bilim kurgunun başyapıtı.",
                    "Korku aklın katilidir; korkuyla yüzleşip içinden geçmelisin."
            );
            Book simyaci = new Book(
                    "Simyacı", "Paulo Coelho", "9780062315007", "Roman", 4, 4,
                    "Endülüslü genç çoban Santiago'nun Mısır piramitlerindeki hazinesini ararken kendi kişisel menkıbesini keşfetme yolculuğu.",
                    "Bir şeyi gerçekten istediğinde, bütün evren onu gerçekleştirmen için iş birliği yapar."
            );
            Book atomik = new Book(
                    "Atomik Alışkanlıklar", "James Clear", "9780735211292", "Psikoloji", 3, 2,
                    "Her gün %1 daha iyi olmanın bileşik etkisini, iyi alışkanlıklar kurma ve kötü alışkanlıkları kırma sistemleriyle açıklar.",
                    "Hedeflerinin seviyesine yükselmez, kurduğun sistemlerin seviyesine düşersin."
            );
            Book designPatterns = new Book(
                    "Design Patterns", "Erich Gamma, Richard Helm", "9780201633610", "Yazılım", 2, 2,
                    "Nesne yönelimli yazılım tasarımında sık karşılaşılan problemlere 23 klasik ve yeniden kullanılabilir çözüm kalıbı sunar.",
                    "Kalıtım yerine bileşimi tercih et; somut sınıflara değil arayüzlere göre programla."
            );
            Book sofie = new Book(
                    "Sofie'nin Dünyası", "Jostein Gaarder", "9780374530716", "Felsefe", 3, 3,
                    "Genç Sofie'nin posta kutusuna gelen gizemli mektuplarla Antik Yunan'dan günümüze felsefe tarihini sürükleyici bir hikâyeyle anlatır.",
                    "İyi bir filozof olmak için gereken tek şey, şaşırma yeteneğini kaybetmemektir."
            );
            Book fahrenheit = new Book(
                    "Fahrenheit 451", "Ray Bradbury", "9781451673319", "Bilim Kurgu", 2, 2,
                    "Kitapların yasaklanıp yakıldığı bir gelecekte, itfaiyeci Guy Montag'ın okumaya başlayarak sistemin dışına çıkışını konu alır.",
                    "Bir kültürü yok etmek için kitapları yakmak şart değildir; insanların onları okumasını bırakması yeter."
            );

            List<Book> extraBooks = List.of(
                    new Book("Refactoring", "Martin Fowler", "9780134757599", "Yazılım", 3, 3,
                            "Mevcut yazılım kodunun dış davranışını değiştirmeden iç yapısını adım adım iyileştirme tekniklerini anlatır.",
                            "Herhangi bir aptal bilgisayarın anlayacağı kodu yazabilir; iyi programcılar insanların anlayacağı kodu yazar."),
                    new Book("The Pragmatic Programmer", "Andrew Hunt, David Thomas", "9780135957059", "Yazılım", 4, 4,
                            "Yazılım geliştiricilerin kariyer boyu kullanabileceği pratik zanaatkârlık alışkanlıkları ve mimari ilkeler sunar.",
                            "Kırık pencerelerle yaşama; kötü tasarımı fark ettiğin anda onar."),
                    new Book("Clean Architecture", "Robert C. Martin", "9780134494166", "Yazılım", 3, 3,
                            "Bağımlılık yönetimi, katmanlı yapı ve uzun ömürlü yazılım sistemlerinin mimari temellerini açıklar.",
                            "İyi mimari, kritik olmayan kararları mümkün olduğunca geç verebilmeni sağlar."),
                    new Book("Designing Data-Intensive Applications", "Martin Kleppmann", "9781449373320", "Yazılım", 2, 2,
                            "Dağıtık sistemler, veritabanları, replikasyon, tutarlılık ve ölçeklenebilir veri mimarilerinin kapsamlı rehberi.",
                            "Güvenilir sistemler, hataları engellemekten çok hatalara rağmen doğru çalışacak şekilde tasarlanır."),
                    new Book("Domain-Driven Design", "Eric Evans", "9780321125217", "Yazılım", 2, 2,
                            "Karmaşık iş kurallarını yazılım modeline birebir yansıtmak için ortak dil ve bağlam sınırlarını öğretir.",
                            "Yazılımın kalbi, alan uzmanlarıyla kurulan ortak dilde atar."),
                    new Book("Introduction to Algorithms", "Thomas H. Cormen", "9780262033848", "Yazılım", 3, 3,
                            "Veri yapıları, graf algoritmaları, dinamik programlama ve karmaşıklık analizinin akademik başucu kitabı.",
                            "Doğru algoritma seçimi, donanımı yüz kat hızlandırmaktan daha değerlidir."),
                    new Book("Spring in Action", "Craig Walls", "9781617297571", "Yazılım", 3, 3,
                            "Spring Boot, REST API, güvenlik ve veri erişimi konularını uygulamalı örneklerle öğretir.",
                            "Spring, tekrar eden altyapı işlerini üstlenerek seni iş mantığına odaklar."),
                    new Book("Hayvan Çiftliği", "George Orwell", "9780451526342", "Roman", 4, 4,
                            "İnsan sahiplerine başkaldıran çiftlik hayvanlarının kurduğu yeni düzenin zamanla nasıl yozlaştığını anlatan politik taşlama.",
                            "Bütün hayvanlar eşittir, ama bazı hayvanlar öbürlerinden daha eşittir."),
                    new Book("Küçük Prens", "Antoine de Saint-Exupéry", "9780156012195", "Klasik", 5, 5,
                            "Çöle düşen bir pilot ile kendi küçük gezegeninden gelen çocuğun dostluk, sevgi ve sorumluluk üzerine konuşmaları.",
                            "İnsan ancak yüreğiyle baktığı zaman doğruyu görebilir; gerçeğin mayası gözle görülmez."),
                    new Book("Sefiller", "Victor Hugo", "9780451419439", "Klasik", 3, 3,
                            "Jean Valjean'ın merhamet, adalet ve vicdan ekseninde geçen ömrü üzerinden 19. yüzyıl Fransa'sının panoraması.",
                            "En karanlık gece bile sona erer ve güneş yeniden doğar."),
                    new Book("Dönüşüm", "Franz Kafka", "9780553213690", "Klasik", 4, 4,
                            "Bir sabah dev bir böceğe dönüşmüş olarak uyanan Gregor Samsa'nın ailesi ve toplumla yabancılaşmasını anlatır.",
                            "İnsan, başkalarının beklentilerine sığmadığı gün görünmez olmaya başlar."),
                    new Book("Yabancı", "Albert Camus", "9780679720201", "Klasik", 3, 3,
                            "Toplumsal kalıplara kayıtsız kalan Meursault'nun gözünden varoluş, anlam arayışı ve absürt felsefesi.",
                            "Kışın ortasında, içimde yenilmez bir yaz olduğunu öğrendim."),
                    new Book("Satranç", "Stefan Zweig", "9780141188737", "Klasik", 4, 4,
                            "Bir okyanus yolculuğunda dünya satranç şampiyonu ile zihnini satrançla ayakta tutmuş gizemli yolcunun karşılaşması.",
                            "Zihin, kendi karanlığına karşı en keskin silahını yine kendi içinde üretir."),
                    new Book("Bülbülü Öldürmek", "Harper Lee", "9780060935467", "Roman", 3, 3,
                            "Avukat Atticus Finch'in önyargılı bir kasabada adaleti savunuşunu küçük kızı Scout'un gözünden anlatır.",
                            "Bir insanı gerçekten anlamak için onun ayakkabılarını giyip etrafta dolaşman gerekir."),
                    new Book("Muhteşem Gatsby", "F. Scott Fitzgerald", "9780743273565", "Klasik", 3, 3,
                            "1920'lerin ışıltılı New York'unda Jay Gatsby'nin geçmişe ve ulaşılmaz bir aşka duyduğu saplantılı tutku.",
                            "Böylece akıntıya karşı kürek çekip duruyoruz, durmaksızın geçmişe sürüklenen tekneler gibi."),
                    new Book("Gurur ve Önyargı", "Jane Austen", "9780141439518", "Klasik", 3, 3,
                            "Elizabeth Bennet ile Bay Darcy arasında ilk izlenimlerin, toplumsal sınıfın ve gururun sınandığı zamansız hikâye.",
                            "Gurur, kendi hakkımızda ne düşündüğümüz; kibir ise başkalarının bizim hakkımızda ne düşünmesini istediğimizdir."),
                    new Book("Anna Karenina", "Lev Tolstoy", "9780143035008", "Klasik", 2, 2,
                            "Aşk, aile, sadakat ve toplum baskısı arasında sıkışan karakterlerin 19. yüzyıl Rusyası'ndaki dramatik yolculuğu.",
                            "Bütün mutlu aileler birbirine benzer; her mutsuz ailenin ise kendine özgü bir mutsuzluğu vardır."),
                    new Book("Cesur Yeni Dünya", "Aldous Huxley", "9780060850524", "Bilim Kurgu", 3, 3,
                            "Haz, tüketim ve genetik mühendislikle kontrol altında tutulan yapay bir ütopyada özgürlük arayışı.",
                            "İnsanlara köleliklerini sevmeyi öğrettiğinizde artık kırbaca ihtiyacınız kalmaz."),
                    new Book("Vakıf", "Isaac Asimov", "9780553293357", "Bilim Kurgu", 3, 3,
                            "Galaktik İmparatorluğun çöküşünü matematiksel psikotarih bilimiyle öngören Hari Seldon'un bin yıllık planı.",
                            "Şiddet, beceriksizlerin son sığınağıdır."),
                    new Book("Otostopçunun Galaksi Rehberi", "Douglas Adams", "9780345391803", "Bilim Kurgu", 4, 4,
                            "Dünya'nın yok edilmesinden saniyeler önce uzaya fırlayan Arthur Dent'in absürt ve mizahi galaksi macerası.",
                            "Panik yapma ve havlunu asla yanından ayırma."),
                    new Book("Marslı", "Andy Weir", "9780553418026", "Bilim Kurgu", 3, 3,
                            "Mars'ta tek başına mahsur kalan astronot Mark Watney'nin bilim, mizah ve mühendislikle hayatta kalma mücadelesi.",
                            "Her sorunu tek tek çözersin; yeterince sorunu çözersen eve dönersin."),
                    new Book("Üç Cisim Problemi", "Cixin Liu", "9780765382030", "Bilim Kurgu", 2, 2,
                            "Uzaydan gelen gizemli bir sinyalin insanlığın bilimini, tarihini ve geleceğini kökünden sarsışını anlatır.",
                            "Zayıflık ve cehalet hayatta kalmaya engel değildir; ama kibir öyledir."),
                    new Book("Yüzüklerin Efendisi: Yüzük Kardeşliği", "J.R.R. Tolkien", "9780547928210", "Fantastik", 4, 4,
                            "Orta Dünya'nın kaderini belirleyen Tek Yüzük'ü yok etmek üzere yola çıkan dokuz yol arkadaşının destansı başlangıcı.",
                            "Bize düşen tek karar, bize verilen zamanla ne yapacağımızdır."),
                    new Book("Hobbit", "J.R.R. Tolkien", "9780547928227", "Fantastik", 3, 3,
                            "Rahatına düşkün Bilbo Baggins'in cüceler ve büyücü Gandalf ile Yalnız Dağ'a uzanan beklenmedik yolculuğu.",
                            "Büyük karanlığı uzak tutan şey büyük güçler değil, sıradan insanların küçük iyilikleridir."),
                    new Book("Harry Potter ve Felsefe Taşı", "J.K. Rowling", "9780590353427", "Fantastik", 5, 5,
                            "On bir yaşında büyücü olduğunu öğrenen Harry'nin Hogwarts'ta dostluk, cesaret ve gizem dolu ilk yılı.",
                            "Kim olduğumuzu yeteneklerimizden çok yaptığımız seçimler gösterir."),
                    new Book("Rüzgarın Adı", "Patrick Rothfuss", "9780756404741", "Fantastik", 2, 2,
                            "Efsanevi büyücü ve müzisyen Kvothe'un kendi ağzından anlattığı gençlik, üniversite ve hakikat arayışı.",
                            "İyi bir hikâye, dinleyenin kalbinde kendi yankısını bulduğunda gerçeğe dönüşür."),
                    new Book("Hızlı ve Yavaş Düşünme", "Daniel Kahneman", "9780374533557", "Psikoloji", 3, 3,
                            "Nobel ödüllü psikolog Kahneman, zihnimizin sezgisel ve analitik iki sisteminin kararlarımızı nasıl şekillendirdiğini anlatır.",
                            "Zihnimiz, az bilgiyle bile tutarlı bir hikâye uydurmakta şaşırtıcı derecede ustadır."),
                    new Book("İnsanın Anlam Arayışı", "Viktor E. Frankl", "9780807014295", "Psikoloji", 4, 4,
                            "Toplama kampı deneyimlerinden yola çıkarak, en ağır şartlarda bile insanı ayakta tutan anlam duygusunu inceler.",
                            "Yaşamak için bir 'nedeni' olan kişi, hemen her 'nasıl'a katlanabilir."),
                    new Book("Akış", "Mihaly Csikszentmihalyi", "9780061339202", "Psikoloji", 3, 3,
                            "Zamanın nasıl geçtiğini unutturan derin odaklanma ve üretkenlik hâlinin psikolojik koşullarını açıklar.",
                            "Mutluluk başımıza gelen bir tesadüf değil, bilinçli bir odaklanmanın ürünüdür."),
                    new Book("Kendime Düşünceler", "Marcus Aurelius", "9780812968255", "Felsefe", 4, 4,
                            "Roma İmparatoru'nun savaş çadırında yalnızca kendine yazdığı, Stoacı dinginlik ve öz disiplin notları.",
                            "Dış olaylar üzerinde değil, yalnızca kendi zihnin üzerinde söz sahibisin; bunu fark ettiğinde güç bulacaksın."),
                    new Book("Devlet", "Platon", "9780140455113", "Felsefe", 3, 3,
                            "Adalet, ideal toplum, eğitim ve mağara alegorisi üzerine Batı felsefesinin temel diyalogu.",
                            "Gerçeği arayan göz, gölgelerle yetinmeyip ışığın kaynağına dönmelidir."),
                    new Book("Böyle Buyurdu Zerdüşt", "Friedrich Nietzsche", "9780140441185", "Felsefe", 2, 2,
                            "İnsanın kendi değerlerini yaratması ve kendini aşması üzerine şiirsel ve felsefi bir başyapıt.",
                            "İçinde hâlâ bir kaos taşımalı insan, dans eden bir yıldız doğurabilmek için."),
                    new Book("Kozmos", "Carl Sagan", "9780345539434", "Bilim", 3, 3,
                            "Evrenin doğuşundan yıldızların yaşamına, bilim tarihinden insanlığın kozmik yerine uzanan ilham verici bir yolculuk.",
                            "Bir yerlerde inanılmaz bir şey keşfedilmeyi bekliyor."),
                    new Book("Zamanın Kısa Tarihi", "Stephen Hawking", "9780553380163", "Bilim", 3, 3,
                            "Kara delikler, büyük patlama ve zamanın doğasını herkesin anlayabileceği berrak bir dille açıklar.",
                            "Ayaklarına değil yıldızlara bak; gördüğün her şeyin anlamını merak et."),
                    new Book("Tüfek, Mikrop ve Çelik", "Jared Diamond", "9780393317558", "Tarih", 2, 2,
                            "Kıtalar arası tarihsel eşitsizliklerin coğrafya, tarım ve çevre koşullarıyla nasıl şekillendiğini araştırır.",
                            "Tarih, farklı halkların farklı kaderlerini coğrafyanın sunduğu imkânlarla yazar."),
                    new Book("Homo Deus", "Yuval Noah Harari", "9780062464347", "Tarih", 3, 3,
                            "Yapay zekâ, biyoteknoloji ve veri çağında insanlığın önündeki yeni gündemleri ve etik soruları tartışır.",
                            "Tarihi incelemek geleceği tahmin etmek için değil, geçmişin yükünden özgürleşmek içindir."),
                    new Book("Steve Jobs", "Walter Isaacson", "9781451648539", "Biyografi", 3, 3,
                            "Teknoloji ve tasarım dünyasını dönüştüren Steve Jobs'un kırkın üzerinde röportaja dayanan kapsamlı yaşam öyküsü.",
                            "Sadelik, karmaşıklığı ortadan kaldırmanın en yüksek biçimidir."),
                    new Book("Elon Musk", "Ashlee Vance", "9780062301253", "Biyografi", 3, 3,
                            "Elektrikli araçlar, uzay taşımacılığı ve yenilenebilir enerji alanlarındaki yüksek riskli mühendislik girişimlerinin öyküsü.",
                            "Bir şey yeterince önemliyse, ihtimaller aleyhine olsa bile denemelisin.")
            );

            List<Book> allBooks = new java.util.ArrayList<>();
            allBooks.addAll(List.of(
                    cleanCode, sucVeCeza, kurkMantolu, effectiveJava, sapiens, orwell1984,
                    dune, simyaci, atomik, designPatterns, sofie, fahrenheit
            ));
            allBooks.addAll(extraBooks);
            bookRepository.saveAll(allBooks);

            Member ayse = new Member("Ayşe Yılmaz", "ayse.yilmaz@libraguard.local", true);
            Member mehmet = new Member("Mehmet Kaya", "mehmet.kaya@libraguard.local", true);
            Member zeynep = new Member("Zeynep Demir", "zeynep.demir@libraguard.local", true);
            Member can = new Member("Can Öztürk", "can.ozturk@libraguard.local", false);
            Member elif = new Member("Elif Şahin", "elif.sahin@libraguard.local", true);

            memberRepository.saveAll(List.of(ayse, mehmet, zeynep, can, elif));

            if (loanRepository.count() == 0) {
                LocalDate today = LocalDate.now();

                // Ayşe Yılmaz: 2 aktif ödünç + 1 zamanında iade
                Loan ayseCleanCode = new Loan(cleanCode, ayse, today.minusDays(4), today.plusDays(10));
                Loan ayseEffective = new Loan(effectiveJava, ayse, today.minusDays(2), today.plusDays(12));
                Loan ayseSapiensReturned = new Loan(sapiens, ayse, today.minusDays(25), today.minusDays(11));
                ayseSapiensReturned.setReturnDate(today.minusDays(13));
                ayseSapiensReturned.setStatus(LoanStatus.RETURNED);
                ayseSapiensReturned.setFineAmount(0);

                // Mehmet Kaya: 3/3 aktif ödünç (limit dolu!) + 1 geç iade (25 TL ceza)
                Loan mehmetKurk = new Loan(kurkMantolu, mehmet, today.minusDays(5), today.plusDays(9));
                Loan mehmetDune = new Loan(dune, mehmet, today.minusDays(3), today.plusDays(11));
                Loan mehmetAtomik = new Loan(atomik, mehmet, today.minusDays(1), today.plusDays(13));
                Loan mehmetSimyaciLate = new Loan(simyaci, mehmet, today.minusDays(28), today.minusDays(14));
                mehmetSimyaciLate.setReturnDate(today.minusDays(9));
                mehmetSimyaciLate.setStatus(LoanStatus.RETURNED);
                mehmetSimyaciLate.setFineAmount(LibraryPolicy.calculateFine(today.minusDays(14), today.minusDays(9)));

                // Zeynep Demir: 1 gecikmiş ödünç (6 gün -> 30 TL ceza) + 1 normal aktif ödünç
                LocalDate zeynepDue = today.minusDays(6);
                Loan zeynepOverdue = new Loan(sucVeCeza, zeynep, today.minusDays(20), zeynepDue);
                zeynepOverdue.setFineAmount(LibraryPolicy.calculateFine(zeynepDue, today));
                Loan zeynepDune = new Loan(dune, zeynep, today.minusDays(4), today.plusDays(10));

                // Elif Şahin: 1 ağır gecikmiş ödünç (12 gün -> 60 TL ceza) + 1 normal aktif ödünç
                LocalDate elifDue = today.minusDays(12);
                Loan elifOverdue = new Loan(orwell1984, elif, today.minusDays(26), elifDue);
                elifOverdue.setFineAmount(LibraryPolicy.calculateFine(elifDue, today));
                Loan elifEffective = new Loan(effectiveJava, elif, today.minusDays(3), today.plusDays(11));

                loanRepository.saveAll(List.of(
                        ayseCleanCode, ayseEffective, ayseSapiensReturned,
                        mehmetKurk, mehmetDune, mehmetAtomik, mehmetSimyaciLate,
                        zeynepOverdue, zeynepDune,
                        elifOverdue, elifEffective
                ));
            }

            if (reservationRepository.count() == 0) {
                reservationRepository.saveAll(List.of(
                        new Reservation(orwell1984, ayse),
                        new Reservation(orwell1984, mehmet),
                        new Reservation(effectiveJava, mehmet),
                        new Reservation(dune, elif)
                ));
            }

            if (feedbackRepository.count() == 0) {
                Feedback c1 = new Feedback(
                        FeedbackType.COMPLAINT, "Stok Yetersizliği",
                        "1984 ve Effective Java sürekli tükenmiş görünüyor",
                        "Bu iki kitabı haftalardır almak istiyorum ama rafta hiç kalmıyor, ek kopya alınmasını rica ederim.",
                        "Ayşe Yılmaz", "ayse.yilmaz@libraguard.local"
                );
                Feedback c2 = new Feedback(
                        FeedbackType.COMPLAINT, "Fiziksel Durum",
                        "Suç ve Ceza kitabının bazı sayfaları yıpranmış",
                        "Ödünç aldığım kopyanın 120. sayfası kopmak üzere, bakım yapılması veya yenilenmesi gerekiyor.",
                        "Zeynep Demir", "zeynep.demir@libraguard.local"
                );
                c2.setStatus(FeedbackStatus.IN_PROGRESS);
                c2.setAdminReply("Kütüphane görevlisine cilt bakımı için bilgi verildi, yeni baskı siparişi planlandı.");

                Feedback c3 = new Feedback(
                        FeedbackType.COMPLAINT, "Süre / Ceza",
                        "Gecikme hatırlatması daha erken yapılsa iyi olur",
                        "Teslim tarihini kaçırdım, son 2 gün kala uyarı görünse çok faydalı olurdu.",
                        "Mehmet Kaya", "mehmet.kaya@libraguard.local"
                );
                c3.setStatus(FeedbackStatus.RESOLVED);
                c3.setAdminReply("Ödünçlerim ekranına son teslim tarihi ve gecikme durumu rozetleri eklendi.");

                Feedback s1 = new Feedback(
                        FeedbackType.SUGGESTION, "Yeni Kitap Talebi",
                        "Yapay Zekâ ve Makine Öğrenmesi kategorisi eklensin",
                        "Hands-On Machine Learning ve Deep Learning gibi güncel yapay zekâ kitaplarının kataloğa eklenmesini öneriyorum.",
                        "Ayşe Yılmaz", "ayse.yilmaz@libraguard.local"
                );
                Feedback s2 = new Feedback(
                        FeedbackType.SUGGESTION, "Arayüz / Kullanım",
                        "Kitap detayında kısa açıklama ve alıntı çok güzel olmuş",
                        "Kitapları seçmeden önce ne anlattığını görebilmek çok işime yaradı, buna puanlama da eklenebilir.",
                        "Elif Şahin", "elif.sahin@libraguard.local"
                );
                s2.setStatus(FeedbackStatus.RESOLVED);
                s2.setAdminReply("Güzel geri bildiriminiz için teşekkürler! Önerinizi bir sonraki sürüm planına ekledik.");

                Feedback s3 = new Feedback(
                        FeedbackType.SUGGESTION, "Stok Yetersizliği",
                        "Bilim Kurgu serilerine daha fazla kopya ayrılsın",
                        "Dune ve Vakıf serileri çok hızlı tükeniyor, en az 4'er kopya bulundurulursa sıra bekleme azalır.",
                        "Mehmet Kaya", "mehmet.kaya@libraguard.local"
                );
                s3.setStatus(FeedbackStatus.IN_PROGRESS);
                s3.setAdminReply("Stok artırım uyarı paneline alındı, bu ayki bütçe ile ek kopyalar temin edilecek.");

                feedbackRepository.saveAll(List.of(c1, c2, c3, s1, s2, s3));
            }

            if (auditLogRepository.count() == 0) {
                auditLogRepository.saveAll(List.of(
                        new AuditLog("system", "SISTEM_BASLATMA", "LibraGuard", "50 kitap, 7 demo hesap ve başlangıç kayıtları yüklendi"),
                        new AuditLog("admin", "GERI_BILDIRIM_YANIT", "Bildirim #3", "Gecikme hatırlatma rozeti eklendi (Durum: RESOLVED)"),
                        new AuditLog("admin", "STOK_ARTIRIM", "Clean Code", "+2 kopya eklendi (Toplam: 4)")
                ));
            }
        }
    }
}
