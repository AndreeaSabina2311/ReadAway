package com.example.readaway.data.ai

import com.example.readaway.data.model.Book
import com.example.readaway.data.model.Quote
import java.util.Locale

data class RecommendedBook(
    val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val summary: String,
    val matchReason: String,
    val matchPercentage: Int,
    val totalPages: Int = 320,
    val accentColorHex: String = "#3F51B5"
)

object AiRecommendationEngine {

    val CATALOG = listOf(
        RecommendedBook(
            id = "rec_dune",
            title = "Dune",
            author = "Frank Herbert",
            genre = "Sci-Fi / Epica",
            summary = "Capodopera SF despre planeta deșertică Arrakis, mirodenia melanj și destinul tânărului Paul Atreides într-un univers plin de intrigă politică și misticism. O operă monumentală care a redefinit genul science-fiction, abordând teme profunde precum ecologia, religia, politica și evoluția umană. Această poveste epică nu este doar despre supraviețuire pe cea mai neospitalieră planetă din galaxie, ci și despre trezirea conștiinței și a puterii latente.",
            matchReason = "Recomandat pe baza interesului tău pentru lecturi SF și universuri complexe",
            matchPercentage = 96,
            totalPages = 680,
            accentColorHex = "#E65100"
        ),
        RecommendedBook(
            id = "rec_f451",
            title = "Fahrenheit 451",
            author = "Ray Bradbury",
            genre = "Distopie",
            summary = "O viziune înfiorătoare asupra unui viitor în care cărțile sunt interzise și arse de către pompieri, iar gândirea critică este suprimată. Protagonistul Guy Montag începe să pună la îndoială rolul său și societatea în care trăiește după o întâlnire revelatoare. Romanul servește ca un avertisment puternic împotriva cenzurii, a obsesiei pentru tehnologie și a pierderii conexiunii umane autentice.",
            matchReason = "Bazat pe recenzia ta entuziastă la '1984'",
            matchPercentage = 98,
            totalPages = 249,
            accentColorHex = "#D84315"
        ),
        RecommendedBook(
            id = "rec_maestrul",
            title = "Maestrul și Margareta",
            author = "Mihail Bulgakov",
            genre = "Filosofie / Realism Magic",
            summary = "O satiră sclipitoare și profundă despre vizita Diavolului în Moscova anilor 1930, îmbinată cu povestea de dragoste dintre Maestru și Margareta și procesul lui Iisus. Bulgakov creează un univers în care magicul se împletește cu banalul, iar critica adusă societății sovietice este ascunsă sub un văl de fantezie debordantă. O carte despre curaj, iubire și iertare, care te va pune pe gânduri.",
            matchReason = "Pentru că apreciezi literatura clasică cu valențe filosofice și psihologice",
            matchPercentage = 94,
            totalPages = 480,
            accentColorHex = "#6A1B9A"
        ),
        RecommendedBook(
            id = "rec_meditatii",
            title = "Meditații",
            author = "Marcus Aurelius",
            genre = "Filosofie Stoică",
            summary = "Însemnările personale ale împăratului roman Marcus Aurelius despre stoicism, autodisciplină, datorie și natura umană. Aceste gânduri intime, scrise în timpul campaniilor militare, nu au fost destinate publicării, ceea ce le face cu atât mai sincere și pătrunzătoare. Oferă un ghid atemporal pentru a găsi pacea interioară într-o lume haotică și pentru a trăi o viață virtuoasă.",
            matchReason = "Potrivire 95% cu notele tale din 'Micul Prinț' și pasiunea pentru reflecție",
            matchPercentage = 95,
            totalPages = 220,
            accentColorHex = "#455A64"
        ),
        RecommendedBook(
            id = "rec_sapiens",
            title = "Sapiens: Scurtă istorie a omenirii",
            author = "Yuval Noah Harari",
            genre = "Istorie / Știință",
            summary = "O explorare fascinantă a modului în care o specie nesemnificativă de maimuțe a ajuns stăpâna planetei Pământ prin revoluția cognitivă, agricolă și științifică. Harari examinează cum miturile comune, precum religia, banii și națiunile, ne-au permis să cooperăm în număr mare și să modelăm istoria lumii. O lectură care îți va schimba perspectiva asupra a ceea ce înseamnă să fii om.",
            matchReason = "Recomandat pe baza interesului tău pentru non-ficțiune și dezvoltare intelectuală",
            matchPercentage = 92,
            totalPages = 464,
            accentColorHex = "#00695C"
        ),
        RecommendedBook(
            id = "rec_frankl",
            title = "Omul în căutarea sensului vieții",
            author = "Viktor E. Frankl",
            genre = "Psihologie / Memoriu",
            summary = "Experiența psihiatrului Viktor Frankl în lagărele de concentrare naziste și dezvoltarea logoterapiei – căutarea sensului ca forță motrice a existenței. În ciuda ororilor de nedescris, Frankl argumentează că omul nu poate fi lipsit de ultima sa libertate: aceea de a-și alege atitudinea în orice set de circumstanțe. O carte profund emoționantă și inspirațională despre reziliența spiritului uman.",
            matchReason = "Bazat pe notele și recenziile tale cu tematică existențială și emoțională",
            matchPercentage = 97,
            totalPages = 210,
            accentColorHex = "#283593"
        ),
        RecommendedBook(
            id = "rec_algernon",
            title = "Flori pentru Algernon",
            author = "Daniel Keyes",
            genre = "SF / Psihologie",
            summary = "Jurnalul emoționant al lui Charlie Gordon, un bărbat cu dizabilități intelectuale care suferă o operație experimentală pentru triplarea coeficientului de inteligență. Pe măsură ce intelectul său se dezvoltă, el începe să înțeleagă realitățile crude ale lumii și complexitatea relațiilor umane. O poveste sfâșietoare despre prețul inteligenței și importanța empatiei.",
            matchReason = "Pentru că preferi romane emoționante cu rating mare",
            matchPercentage = 93,
            totalPages = 320,
            accentColorHex = "#C2185B"
        ),
        RecommendedBook(
            id = "rec_hail_mary",
            title = "Proiectul Hail Mary",
            author = "Andy Weir",
            genre = "SF / Aventura",
            summary = "Ryland Grace este singurul supraviețuitor al unei misiuni disperate de salvare a omenirii și a Soarelui, trebuind să rezolve mistere științifice cu umor și ingeniozitate. Trezindu-se cu amnezie la ani lumină de casă, el trebuie să-și folosească cunoștințele de biologie și fizică pentru a găsi o soluție la un fenomen cosmic care amenință viața pe Pământ. O aventură spațială plină de suspans și știință exactă.",
            matchReason = "Recomandare AI bazată pe aprecierea ta pentru romane dinamice și captivante",
            matchPercentage = 91,
            totalPages = 496,
            accentColorHex = "#1565C0"
        ),
        RecommendedBook(
            id = "rec_deep_work",
            title = "Deep Work: Munca profundă",
            author = "Cal Newport",
            genre = "Dezvoltare Personală",
            summary = "Reguli pentru succesul într-o lume distrasă: cum să îți cultivi atenția concentrată și să obții rezultate excepționale fără întreruperi. Newport argumentează că abilitatea de a te concentra fără distragere pe o sarcină cognitivă solicitantă este una dintre cele mai valoroase abilități în economia actuală. Cartea oferă strategii practice pentru a elimina distracțiile și a atinge starea de 'muncă profundă'.",
            matchReason = "Bazat pe faptul că citești 'Atomic Habits' de James Clear",
            matchPercentage = 99,
            totalPages = 304,
            accentColorHex = "#2E7D32"
        ),
        RecommendedBook(
            id = "rec_eco",
            title = "Numele Trandafirului",
            author = "Umberto Eco",
            genre = "Mister Istoric",
            summary = "În 1327, într-o mănăstire benedictină izolată, călugărul William de Baskerville investighează o serie de crime enigmatice legate de o bibliotecă secretă. Romanul combină elemente de ficțiune polițistă, semiotică, analiză biblică și studii medievale într-un mod magistral. O lectură densă și captivantă care te invită să descifrezi misterele ascunse printre rânduri și pergamente.",
            matchReason = "Pentru că îți plac poveștile complexe despre cărți și mistere",
            matchPercentage = 90,
            totalPages = 592,
            accentColorHex = "#4E342E"
        )
    )

    fun generateRecommendations(
        userBooks: List<Book>,
        userQuotes: List<Quote> = emptyList()
    ): List<RecommendedBook> {
        val existingTitles = userBooks.map { it.title.lowercase(Locale.getDefault()).trim() }.toSet()
        val existingAuthors = userBooks.map { it.author.lowercase(Locale.getDefault()).trim() }.toSet()

        val candidates = CATALOG.filter { rec ->
            val titleClean = rec.title.lowercase(Locale.getDefault()).trim()
            val authorClean = rec.author.lowercase(Locale.getDefault()).trim()
            !existingTitles.contains(titleClean) && !existingAuthors.contains(authorClean)
        }

        val highRatedBooks = userBooks.filter { it.rating >= 4.0f }
        val completedAndLikedBooks = userBooks.filter { it.status.name == "COMPLETED" && it.rating >= 4.0f }
        
        val reviewsText = userBooks.map { it.review }.joinToString(" ").lowercase(Locale.getDefault())
        val quotesText = userQuotes.map { it.quoteText + " " + (it.noteText ?: "") }.joinToString(" ").lowercase(Locale.getDefault())
        val combinedText = "$reviewsText $quotesText"

        val hasDistopiaOrSF = combinedText.contains("distopic") || combinedText.contains("sf") ||
                combinedText.contains("orwell") || combinedText.contains("1984") || combinedText.contains("viitor") ||
                userBooks.any { it.title.contains("1984", ignoreCase = true) && it.rating >= 4.0f }

        val hasHabitsOrSelfDev = combinedText.contains("obicei") || combinedText.contains("util") ||
                combinedText.contains("dezvoltare") || combinedText.contains("schimbari") ||
                userBooks.any { it.title.contains("Atomic Habits", ignoreCase = true) && it.rating >= 4.0f }

        val hasPoetryOrPhilosophy = combinedText.contains("filosofic") || combinedText.contains("suflet") ||
                combinedText.contains("inima") || combinedText.contains("esențial") ||
                userBooks.any { it.title.contains("Prinț", ignoreCase = true) && it.rating >= 4.0f }

        val personalizedList = candidates.map { rec ->
            var matchScore = rec.matchPercentage
            var customReason = rec.matchReason

            if (rec.id == "rec_f451" && hasDistopiaOrSF) {
                matchScore = 98
                customReason = "Bazat pe recenzia ta la '1984' și pasiunea pentru literatură distopică (din cărțile citite și apreciate)"
            } else if (rec.id == "rec_deep_work" && hasHabitsOrSelfDev) {
                matchScore = 99
                customReason = "Pentru că ți-a plăcut 'Atomic Habits' și citești cărți de dezvoltare personală"
            } else if (rec.id == "rec_meditatii" && hasPoetryOrPhilosophy) {
                matchScore = 97
                customReason = "Bazat pe citatele tale salvate și cărțile filosofice care ți-au plăcut"
            } else if (completedAndLikedBooks.isNotEmpty()) {
                val sampleBook = completedAndLikedBooks.random()
                matchScore = 95
                customReason = "Din istoricul tău: ai citit și ți-a plăcut foarte mult '${sampleBook.title}'"
            } else if (highRatedBooks.isNotEmpty()) {
                val sampleBook = highRatedBooks.random()
                matchScore = 94
                customReason = "Recomandat pentru că ai oferit rating mare cărții '${sampleBook.title}'"
            }

            rec.copy(
                matchPercentage = matchScore,
                matchReason = customReason
            )
        }.sortedByDescending { it.matchPercentage }

        return if (personalizedList.isNotEmpty()) personalizedList else CATALOG.sortedByDescending { it.matchPercentage }
    }

    fun extractUserInsights(userBooks: List<Book>): Pair<List<String>, List<String>> {
        val topAuthors = userBooks.filter { it.rating >= 4.0f }
            .map { it.author }
            .distinct()
            .take(3)

        val genres = mutableListOf<String>()
        val allText = userBooks.joinToString(" ") { "${it.title} ${it.review} ${it.description}" }.lowercase(Locale.getDefault())

        if (allText.contains("distop") || allText.contains("orwell") || allText.contains("1984")) genres.add("Distopic / SF")
        if (allText.contains("obicei") || allText.contains("habits") || allText.contains("ghid")) genres.add("Dezvoltare Personală")
        if (allText.contains("filosof") || allText.contains("poetic") || allText.contains("prinț")) genres.add("Filosofie & Clasice")
        if (allText.contains("realism") || allText.contains("sat")) genres.add("Realism Literar")

        if (genres.isEmpty()) {
            genres.add("Ficțiune Generală")
            genres.add("Dezvoltare Personală")
        }

        return Pair(genres, topAuthors)
    }
}
