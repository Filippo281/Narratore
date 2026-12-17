package com.example.data

import com.example.model.BadgeItem
import com.example.model.BoothVersion
import com.example.model.CreativeChallenge
import com.example.model.NarratorLesson
import com.example.model.NarratorType

object NarratologyContentPart1 {

    const val AUTHOR_VS_NARRATOR_NOTE =
        "Attenzione! Non confondere mai l'AUTORE con il NARRATORE: l'autore è la persona reale in carne e ossa che scrive il libro; il narratore è la voce immaginaria che racconta la storia dentro il testo."

    const val DEGREE_EXPLANATION_SUMMARY =
        "• Narratore di GRADO ZERO (onnisciente): sa più dei personaggi, legge le loro menti e conosce passato e futuro.\n" +
            "• Narratore di PRIMO GRADO (interno): è un personaggio dentro la storia (racconta in prima persona: fisso, multiplo o variabile).\n" +
            "• Narratore ESTERNO (oggettivo): è fuori dalla vicenda e osserva solo gesti, azioni e parole come una videocamera."

    // =========================================================================
    // SEZIONE 1: IMPARIAMO A CONOSCERE IL NARRATORE
    // =========================================================================
    val narratorLessons: List<NarratorLesson> = listOf(
        NarratorLesson(
            type = NarratorType.OMNISCIENT,
            definition = "È il narratore di grado zero: racconta in terza persona e sa tutto sui personaggi, più di quanto sappiano loro stessi. Può entrare nella mente di ognuno, rivelare segreti nascosti e anticipare ciò che accadrà.",
            degreeExplanation = "Grado zero = conoscenza superiore ai personaggi. Non confonderlo con il narratore esterno: l'onnisciente entra nei pensieri e conosce il futuro!",
            features = listOf(
                "Usa di solito la terza persona (lui, lei, loro).",
                "Conosce pensieri, emozioni, ricordi e segreti di tutti i personaggi.",
                "Può fare anticipazioni sul futuro («Non sapeva ancora che...»).",
                "A volte commenta le azioni dei personaggi."
            ),
            exampleTitle = "Il biglietto sotto il banco",
            exampleStory = "Matteo fissava il foglio bianco della verifica con le mani sudate, convinto che la professoressa Rossi si fosse accorta della sua agitazione. In realtà, dalla cattedra, la professoressa stava pensando tutt'altro: ricordava con tenerezza la propria prima interrogazione alle medie e ammirava l'impegno del ragazzo. Nessuno dei due immaginava ancora che, cinque minuti dopo, un improvviso blackout avrebbe interrotto la prova e trasformato quella mattina in una divertente lezione a lume di torcia.",
            visualCue = "Cerca parole che svelano la mente di più personaggi («convinto che», «stava pensando») o anticipazioni del futuro («nessuno dei due immaginava ancora che...»).",
            checkQuestion = "Perché questo narratore è definito «onnisciente» e non semplicemente «esterno»?",
            checkOptions = listOf(
                "Perché usa la prima persona singolare.",
                "Perché entra nei pensieri di più personaggi e anticipa il futuro.",
                "Perché descrive soltanto ciò che si vede in aula."
            ),
            correctOptionIndex = 1,
            checkExplanation = "Esatto! A differenza del narratore esterno (che registra solo gesti visibili), il narratore onnisciente conosce i pensieri di Matteo e della professoressa e anticipa il blackout."
        ),
        NarratorLesson(
            type = NarratorType.INTERNAL_FIXED,
            definition = "È un narratore di primo grado: è un personaggio che partecipa alla vicenda e racconta sempre dal proprio unico punto di vista, in prima persona.",
            degreeExplanation = "Primo grado fisso = una sola voce protagonista (o testimone) dall'inizio alla fine. Il lettore sa solo ciò che questo personaggio vede, sente o ipotizza.",
            features = listOf(
                "Racconta in prima persona (io, mi, mio, noi).",
                "Il punto di vista resta ancorato allo stesso personaggio per tutta la storia.",
                "Conosce i propri pensieri, ma può solo intuire quelli degli altri.",
                "Crea forte immedesimazione con chi legge."
            ),
            exampleTitle = "La prima volta sul palco",
            exampleStory = "Quando il sipario iniziò ad aprirsi, sentii il cuore battermi forte fin dentro le orecchie. Strinsi il copione tra le dita e lanciai un'occhiata verso la prima fila, cercando il sorriso di mia sorella. Sara era lì e mi fece un piccolo cenno col pollice: forse aveva capito quanto ero terrorizzato, o forse voleva solo dirmi di parlare a voce alta. Feci un respiro profondo e pronunciai la prima battuta, stupendomi che la mia voce non tremasse affatto.",
            visualCue = "Cerca la prima persona costante («sentii», «strinsi», «mia sorella») e le ipotesi sugli altri («forse aveva capito...»).",
            checkQuestion = "Che cosa NON può fare con certezza un narratore interno fisso?",
            checkOptions = listOf(
                "Raccontare le proprie emozioni.",
                "Descrivere ciò che vede davanti a sé.",
                "Leggere con sicurezza i pensieri nascosti degli altri personaggi."
            ),
            correctOptionIndex = 2,
            checkExplanation = "Bravissimo! Un personaggio reale nella storia conosce i propri pensieri, ma sui pensieri degli altri può fare solo supposizioni."
        ),
        NarratorLesson(
            type = NarratorType.INTERNAL_MULTIPLE,
            definition = "Più personaggi raccontano separatamente in prima persona la stessa vicenda. Ogni voce mostra la propria verità, i propri dubbi e la propria interpretazione dei fatti.",
            degreeExplanation = "Primo grado multiplo = più «io» distinti che raccontano lo stesso evento in sezioni o capitoli separati, come un coro di testimoni.",
            features = listOf(
                "Ci sono più narratori in prima persona che si alternano.",
                "Spesso lo stesso episodio viene raccontato più volte da angolazioni diverse.",
                "Permette di scoprire malintesi, segreti e punti di vista contrastanti.",
                "Ogni sezione porta chiaramente la voce di un personaggio diverso."
            ),
            exampleTitle = "Il pallone finito nell'orto",
            exampleStory = "LEO: «Giuro che avevo mirato all'incrocio dei pali! Il vento ha deviato il tiro proprio sopra la rete del vicino. Quando ho visto il signor Ferri uscire di casa, mi sono bloccato: ero sicuro che ci avrebbe sequestrato il pallone.»\n\nSIGNOR FERRI: «Stavo annaffiando i pomodori quando un pallone arancione mi è rimbalzato accanto agli stivali. Ho visto quei ragazzini spaventati dietro il cancello e mi è venuto da ridere: alla loro età ero peggio di loro!»",
            visualCue = "Osserva se più personaggi usano ciascuno la prima persona («Giuro che...» / «Stavo annaffiando...») offrendo versioni diverse dello stesso fatto.",
            checkQuestion = "Qual è l'effetto più interessante del narratore interno multiplo?",
            checkOptions = listOf(
                "Scoprire come uno stesso evento viene vissuto in modo diverso da più personaggi.",
                "Eliminare completamente le emozioni dalla storia.",
                "Nascondere chi sono i personaggi della vicenda."
            ),
            correctOptionIndex = 0,
            checkExplanation = "Perfetto! Mettere a confronto le versioni di Leo e del signor Ferri mostra subito il malinteso e arricchisce la storia."
        ),
        NarratorLesson(
            type = NarratorType.INTERNAL_VARIABLE,
            definition = "Nel corso di un unico racconto, il punto di vista si sposta da un personaggio all'altro: la «telecamera mentale» segue prima uno e poi un altro, senza però diventare onnisciente su tutto.",
            degreeExplanation = "Sguardo interno mobile = il racconto procede in avanti cambiando il personaggio-filtro a ogni scena, entrando solo nei pensieri di chi è «inquadrato» in quel momento.",
            features = listOf(
                "La storia è continua (non ripete la stessa scena in versioni separate).",
                "Il punto di vista passa da un personaggio all'altro durante il racconto.",
                "In ogni momento il lettore conosce i pensieri del personaggio seguito in quella scena.",
                "Non anticipa il futuro come farebbe un narratore onnisciente."
            ),
            exampleTitle = "Staffetta in corridoio",
            exampleStory = "Chiara corse fino all'armadietto col fiato corto: se non avesse trovato la chiavetta USB con la presentazione di scienze, l'intero gruppo sarebbe rimasto senza slide. Frugò tra i quaderni sempre più in ansia.\n\nIntanto, due piani sopra, Davide osservava la porta del laboratorio chiedendosi perché Chiara tardasse tanto. Strinse nella tasca la chiavetta che lei gli aveva lasciato il giorno prima, realizzando all'improvviso che forse la stava cercando dappertutto.",
            visualCue = "Nota come la storia avanza nel tempo ma la telecamera cambia personaggio («Chiara corse... in ansia» -> «Intanto... Davide osservava... realizzando»).",
            checkQuestion = "In che cosa il narratore interno variabile si differenzia da quello interno multiplo?",
            checkOptions = listOf(
                "Nel variabile il racconto prosegue cambiando punto di vista da una scena all'altra; nel multiplo più personaggi raccontano ciascuno la propria versione in prima persona.",
                "Nel variabile non compaiono mai pensieri dei personaggi.",
                "Non c'è alcuna differenza tra i due."
            ),
            correctOptionIndex = 0,
            checkExplanation = "Ottimo! Nel multiplo abbiamo più voci in prima persona che raccontano la propria versione; nel variabile un unico flusso narrativo sposta il punto di vista da un personaggio a un altro."
        ),
        NarratorLesson(
            type = NarratorType.EXTERNAL,
            definition = "È un osservatore neutrale che resta completamente fuori dalla vicenda e dai personaggi: racconta soltanto ciò che si può vedere con gli occhi e ascoltare con le orecchie.",
            degreeExplanation = "Osservatore oggettivo = sa MENO dei personaggi! Non entra mai nei loro pensieri, non spiega i motivi segreti e non giudica.",
            features = listOf(
                "Usa la terza persona in modo neutro e distaccato.",
                "Descrive gesti, movimenti, espressioni del volto, suoni e dialoghi.",
                "NON rivela pensieri, ricordi o sentimenti interiori.",
                "Funziona esattamente come una videocamera appoggiata su un treppiede."
            ),
            exampleTitle = "L'attesa alla fermata",
            exampleStory = "La pioggia batteva sull'asfalto davanti alla pensilina della linea 14. Una ragazza con lo zaino giallo guardò l'orologio al polso, poi fece due passi verso il bordo del marciapiede e si sporse verso l'incrocio. Un ragazzo seduto sulla panchina chiuse il libro con un colpo secco e si alzò. «È già in ritardo di sette minuti», disse indicando il tabellone luminoso. La ragazza annuì e aprì l'ombrello.",
            visualCue = "Verifica che manchino del tutto verbi di pensiero («pensò», «sperava», «sapeva»): ci sono solo azioni osservabili e parole pronunciate!",
            checkQuestion = "Quale frase NON potrebbe mai comparire in un brano con narratore esterno?",
            checkOptions = listOf(
                "«Il ragazzo aprì lo zaino e tirò fuori una mela.»",
                "«La ragazza guardò l'orologio e sospirò.»",
                "«La ragazza era sicura che l'autobus non sarebbe mai arrivato in tempo.»"
            ),
            correctOptionIndex = 2,
            checkExplanation = "Centro perfetto! «Era sicura che...» entra nei pensieri della ragazza: una telecamera esterna non può riprendere ciò che accade dentro la testa!"
        )
    )

    // =========================================================================
    // SEZIONE 2: LA CABINA DEI NARRATORI
    // =========================================================================
    const val BOOTH_PREMISE =
        "Durante l'intervallo, Marco entra in aula e scopre che il suo zaino è sparito. Giulia lo osserva dalla porta. Luca sa qualcosa che gli altri ignorano."

    val boothVersions: List<BoothVersion> = listOf(
        BoothVersion(
            letter = "A",
            type = NarratorType.OMNISCIENT,
            subtitle = "Vede tutto, entra in tutte le menti e conosce il finale",
            storyText = "Quando la campanella dell'intervallo risuonò in corridoio, Marco rientrò in aula per prendere la merenda e rimase impietrito: accanto al suo banco c'era solo il pavimento vuoto. Un'ondata di panico lo travolse al pensiero del quaderno di geometria che aveva dentro. Sulla soglia, Giulia lo osservava in silenzio, combattuta tra la voglia di aiutarlo e il timore di sembrare invadente. Nel corridoio, intanto, Luca tratteneva a stento un sorriso nervoso: sapeva benissimo che il bidello aveva spostato lo zaino in segreteria perché perdeva acqua dalla borraccia, ma non immaginava che di lì a cinque minuti avrebbe dovuto confessarlo davanti a tutta la classe.",
            whoTells = "Una voce esterna superiore ai personaggi (narratore di grado zero).",
            grammarPerson = "Terza persona singolare e plurale.",
            whatNarratorKnows = "Tutto: il panico di Marco, l'esitazione di Giulia, il segreto di Luca e persino ciò che accadrà cinque minuti dopo.",
            whatReaderKnows = "Il lettore conosce già la verità sullo zaino prima dei protagonisti e prova suspense nel vedere come reagiranno."
        ),
        BoothVersion(
            letter = "B",
            type = NarratorType.INTERNAL_FIXED,
            subtitle = "Marco racconta in prima persona solo ciò che vede e prova",
            storyText = "Appena finita la prima parte dell'intervallo sono rientrato in aula per prendere il panino, ma vicino al mio banco non c'era più nulla. Il mio zaino blu era sparito! Ho controllato perfino sotto la cattedra, sentendo salire un nodo alla gola: lì dentro avevo la ricerca di storia da consegnare all'ora successiva. Mi sono girato di scatto verso la porta e ho visto Giulia che mi fissava senza dire una parola. Chissà se aveva visto qualcuno entrare! In fondo al corridoio ho incrociato lo sguardo di Luca, che ha subito abbassato gli occhi: perché sembrava così strano?",
            whoTells = "Marco, protagonista diretto dell'episodio.",
            grammarPerson = "Prima persona singolare («sono rientrato», «mio», «ho visto»).",
            whatNarratorKnows = "Solo ciò che Marco vede, ricorda e prova. Sugli altri può fare solo domande e ipotesi.",
            whatReaderKnows = "Il lettore vive lo stesso mistero e la stessa ansia di Marco: non sa ancora dov'è finito lo zaino."
        ),
        BoothVersion(
            letter = "C",
            type = NarratorType.INTERNAL_MULTIPLE,
            subtitle = "Marco e Giulia raccontano ciascuno la propria versione in 1ª persona",
            storyText = "MARCO:\n«Sono tornato in classe per prendere la merenda e il mio zaino non c'era più. Ho avuto un tuffo al cuore! Quando mi sono voltato verso la porta, Giulia era ferma lì che mi guardava in silenzio: ho pensato che credesse che me lo fossi dimenticato a casa come al solito.»\n\nGIULIA:\n«Stavo rientrando in aula con il succo di frutta quando ho visto Marco girare intorno al banco con la faccia bianca come un foglio. Volevo subito dirgli che poco prima avevo visto Luca parlare con il collaboratore scolastico vicino al suo banco, ma sono rimasta bloccata sulla porta perché avevo paura di accusare qualcuno senza prove.»",
            whoTells = "Due personaggi distinti, Marco e Giulia, uno dopo l'altro.",
            grammarPerson = "Prima persona singolare per entrambe le testimonianze.",
            whatNarratorKnows = "Ogni personaggio conosce solo i propri pensieri e i dettagli che ha osservato personalmente.",
            whatReaderKnows = "Il lettore unisce i pezzi del puzzle confrontando le due versioni e scopre un indizio che Marco non conosce."
        ),
        BoothVersion(
            letter = "D",
            type = NarratorType.INTERNAL_VARIABLE,
            subtitle = "Un unico racconto sposta la telecamera da Marco a Giulia, poi a Luca",
            storyText = "Marco varcò la soglia dell'aula e si bloccò davanti al banco vuoto: lo zaino non c'era più. Gli venne subito il timore di averlo lasciato in palestra dopo l'ora di motoria.\n\nDalla porta, Giulia notò il suo sguardo smarrito e si ricordò all'improvviso di un dettaglio: pochi minuti prima, quel tappo azzurro che spuntava dal corridoio era proprio quello della borraccia di Marco. Doveva dirglielo subito.\n\nIntanto, vicino alle macchinette, Luca si torturava il laccio della felpa: aveva promesso al bidello di avvisare Marco che lo zaino gocciolante era al sicuro in bidelleria, ma si era distratto chiacchierando e ora si sentiva terribilmente in colpa.",
            whoTells = "Un narratore che entra a turno nel punto di vista di Marco, poi di Giulia e infine di Luca.",
            grammarPerson = "Terza persona con focalizzazione interna che cambia da un capoverso all'altro.",
            whatNarratorKnows = "Di scena in scena conosce i pensieri del solo personaggio seguito in quel momento, senza anticipare il futuro.",
            whatReaderKnows = "Il lettore segue l'episodio come in un montaggio cinematografico, scoprendo gradualmente le ragioni di tutti e tre."
        ),
        BoothVersion(
            letter = "E",
            type = NarratorType.EXTERNAL,
            subtitle = "Una telecamera oggettiva registra solo gesti, espressioni e parole",
            storyText = "Suona la campanella di metà intervallo. Marco entra nella 2ª C, si avvicina al terzo banco della fila centrale e si ferma. Guarda a destra, poi a sinistra, poi si inginocchia a controllare sotto la sedia. «Dov'è il mio zaino?», dice a voce alta. Sulla porta dell'aula, Giulia resta immobile con una merendina in mano e fissa Marco senza rispondere. Poco più in là, nel corridoio, Luca si volta verso la finestra, si sistema gli occhiali e accelera il passo verso le scale.",
            whoTells = "Una voce esterna completamente oggettiva e neutrale.",
            grammarPerson = "Terza persona singolare.",
            whatNarratorKnows = "Soltanto ciò che accade davanti agli occhi: movimenti, oggetti, espressioni visibili e battute pronunciate.",
            whatReaderKnows = "Il lettore deve interpretare da solo i gesti dei ragazzi, esattamente come quando guarda una scena di un film muto di spiegazioni."
        )
    )

    // =========================================================================
    // SEZIONE 4: CAMBIA IL PUNTO DI VISTA
    // =========================================================================
    const val POV_SOURCE_STORY =
        "Elena arriva in ritardo a scuola. Entra in classe senza salutare, posa lo zaino e si siede in fondo. Il professore la guarda. I compagni si scambiano un'occhiata."

    fun povTipsFor(type: NarratorType): List<String> = when (type) {
        NarratorType.OMNISCIENT -> listOf(
            "Usa la terza persona e svela perché Elena è in ritardo e cosa sta provando.",
            "Entra anche nei pensieri del professore e dei compagni.",
            "Prova ad aggiungere una piccola anticipazione su ciò che succederà poco dopo!"
        )
        NarratorType.INTERNAL_FIXED -> listOf(
            "Scrivi nei panni di Elena in prima persona («Sono arrivata...», «Ho posato...»).",
            "Racconta ciò che provi tu (imbarazzo, fretta, stanchezza) e ciò che vedi.",
            "Non leggere con certezza la mente del professore: usa parole come «sembrava», «forse»."
        )
        NarratorType.INTERNAL_MULTIPLE -> listOf(
            "Dividi il testo in due parti: prima «ELENA:» e poi «IL PROFESSORE:».",
            "Entrambi devono raccontare lo stesso ingresso in prima persona («io»).",
            "Mostra come ciascuno interpreta diversamente lo stesso silenzio!"
        )
        NarratorType.INTERNAL_VARIABLE -> listOf(
            "Racconta la scena in 2 o 3 capoversi collegati in sequenza.",
            "Nel primo segui i pensieri di Elena; poi sposta la telecamera sul professore o su un compagno.",
            "Evita anticipazioni onniscienti sul futuro."
        )
        NarratorType.EXTERNAL -> listOf(
            "Immagina di filmare l'aula con una videocamera: descrivi solo gesti, suoni, espressioni e movimenti.",
            "VIETATO usare verbi come «pensava», «si sentiva», «temeva», «sapeva»!",
            "Arricchisci la scena con dettagli visivi e sonori (la porta, la sedia, gli sguardi)."
        )
    }

    // =========================================================================
    // SEZIONE 5: SCRITTORI IN AZIONE
    // =========================================================================
    val creativeChallenges: List<CreativeChallenge> = listOf(
        CreativeChallenge(
            id = "challenge_a",
            code = "SFIDA A",
            title = "Il mistero in aula",
            targetNarrator = NarratorType.OMNISCIENT,
            prompt = "Scrivi un breve racconto di almeno 100 parole con narratore onnisciente (grado zero). Il protagonista scopre qualcosa di misterioso nella propria aula: entra nei pensieri di almeno due personaggi e inserisci un'anticipazione su ciò che accadrà.",
            minWords = 100,
            starters = listOf(
                "Quella mattina di martedì, quando Tommaso aprì il cassetto sotto la lavagna, nessuno in 2ª A poteva immaginare che...",
                "Sofia aveva sempre pensato che la sua aula fosse il posto più prevedibile del mondo, finché non notò una busta sigillata...",
                "Mentre tutta la classe rideva per la battuta del prof, solo Andrea sapeva cosa si nascondeva dietro la cartina geografica..."
            ),
            selfCheckItems = listOf(
                "Ho scritto almeno 100 parole.",
                "Ho usato la terza persona con coerenza.",
                "Ho mostrato i pensieri o i sentimenti di almeno due personaggi.",
                "Ho inserito almeno un'anticipazione o un'informazione che i personaggi ignorano."
            )
        ),
        CreativeChallenge(
            id = "challenge_b",
            code = "SFIDA B",
            title = "Due versioni della stessa storia",
            targetNarrator = NarratorType.INTERNAL_MULTIPLE,
            prompt = "Racconta un litigio tra due amici prima dal punto di vista del primo personaggio e poi dal punto di vista del secondo. Utilizza il narratore interno multiplo (due blocchi separati in prima persona).",
            minWords = 80,
            starters = listOf(
                "PERSONAGGIO 1 (es. GIADA): «Non ci posso credere che abbia risposto così davanti a tutti! Io volevo soltanto...»",
                "PERSONAGGIO 2 (es. SAMUELE): «Lo so che sembro sempre quello arrabbiato, ma se ascoltaste cosa è successo prima...»",
                "Suggerimento: scegli un litigio realistico (un messaggio letto male, una partita persa, un segreto rivelato per sbaglio)."
            ),
            selfCheckItems = listOf(
                "Ho diviso chiaramente la versione del primo e del secondo amico.",
                "Entrambi i personaggi raccontano in prima persona («io»).",
                "Le due versioni raccontano lo stesso episodio con interpretazioni diverse.",
                "Nessuno dei due personaggi legge con certezza i pensieri dell'altro."
            )
        ),
        CreativeChallenge(
            id = "challenge_c",
            code = "SFIDA C",
            title = "La telecamera",
            targetNarrator = NarratorType.EXTERNAL,
            prompt = "Racconta una scena di tensione utilizzando il narratore esterno. Non puoi raccontare i pensieri o le emozioni interne dei personaggi: descrivi soltanto ciò che si vede e si sente, come se stessi riprendendo con una videocamera.",
            minWords = 70,
            starters = listOf(
                "La luce del corridoio lampeggiò due volte e si spense. Una scarpa da ginnastica scricchiolò sul pavimento vicino alla palestra...",
                "Il cronometro segnava 00:08. Il giocatore con la maglia numero 9 fece rimbalzare il pallone due volte e fissò il canestro...",
                "La porta della soffitta si aprì di pochi centimetri con un cigolio metallico. Due mani afferrarono la torcia..."
            ),
            selfCheckItems = listOf(
                "Ho usato la terza persona in modo neutro e oggettivo.",
                "Non ho mai scritto verbi come «pensava», «aveva paura», «sapeva», «sperava».",
                "Ho comunicato la tensione solo attraverso gesti, rumori, silenzi ed espressioni visibili.",
                "La scena si legge chiaramente come una ripresa cinematografica."
            )
        )
    )

    // =========================================================================
    // BADGE DI GAMIFICATION
    // =========================================================================
    val allBadges: List<BadgeItem> = listOf(
        BadgeItem(
            id = "occhio_narratore",
            title = "Occhio del narratore",
            description = "Hai completato tutte e 5 le schede della Sezione 1.",
            requiredCondition = "Completa le 5 domande di controllo nella Sezione 1"
        ),
        BadgeItem(
            id = "regista_narrazione",
            title = "Regista della narrazione",
            description = "Hai confrontato le 5 telecamere nella Cabina o vinto la sfida extra.",
            requiredCondition = "Usa il confronto a 5 versioni o completa una storia extra"
        ),
        BadgeItem(
            id = "detective_pov",
            title = "Detective del punto di vista",
            description = "Hai smascherato correttamente almeno 8 narratori nascosti.",
            requiredCondition = "Indovina almeno 8 brani nella Sezione 3"
        ),
        BadgeItem(
            id = "maestro_prima_persona",
            title = "Maestro della prima persona",
            description = "Hai sperimentato la scrittura in prima persona con successo.",
            requiredCondition = "Completa Elena (Interno fisso) o la Sfida B"
        ),
        BadgeItem(
            id = "scrittore_onnisciente",
            title = "Scrittore onnisciente",
            description = "Hai padroneggiato lo sguardo di grado zero nei tuoi racconti.",
            requiredCondition = "Completa la trasformazione Onnisciente o la Sfida A"
        ),
        BadgeItem(
            id = "campione_verifica",
            title = "Esperto di narratologia",
            description = "Hai superato la Sfida Finale con almeno il 75% di risposte corrette.",
            requiredCondition = "Ottieni almeno 75% nella Sezione 6"
        ),
        BadgeItem(
            id = "campione_lim",
            title = "Campione della LIM",
            description = "Hai partecipato a una Sfida in Classe a squadre.",
            requiredCondition = "Gioca una partita in modalità Sfida in Classe"
        )
    )
}
