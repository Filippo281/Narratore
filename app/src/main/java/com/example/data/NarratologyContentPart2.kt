package com.example.data

import com.example.model.DetectiveCase
import com.example.model.ExamQuestionKind
import com.example.model.FinalExamQuestion
import com.example.model.MatchExcerpt
import com.example.model.MatchScenario
import com.example.model.NarratorType

object NarratologyContentPart2 {

    // =========================================================================
    // SEZIONE 3: DETECTIVE DELLA NARRAZIONE (15 BRANI ORIGINALI A DIFFICOLTÀ CRESCENTE)
    // =========================================================================
    val detectiveCases: List<DetectiveCase> = listOf(
        // --- LIVELLO 1: BASE (1..5) ---
        DetectiveCase(
            id = 1,
            title = "Il diario del gol mancato",
            difficulty = 1,
            topic = "Sport",
            passage = "Ho preso la rincorsa con il fiato corto, convinto che questa volta avrei spiazzato il portiere. Quando il pallone ha colpito la traversa, mi sono messo le mani nei capelli. L'allenatore dalla panchina mi ha fatto cenno di non mollare: forse non era arrabbiato come credevo.",
            correctType = NarratorType.INTERNAL_FIXED,
            clues = listOf("Ho preso la rincorsa", "mi sono messo le mani", "forse non era arrabbiato come credevo"),
            explanation = "Un solo personaggio racconta in prima persona i propri gesti e sentimenti, e sugli altri può fare solo ipotesi («forse non era arrabbiato»)."
        ),
        DetectiveCase(
            id = 2,
            title = "La gita e la sorpresa segreta",
            difficulty = 1,
            topic = "Viaggi",
            passage = "Mentre il pullman entrava in autostrada, Pietro guardava fuori dal finestrino temendo che la gita a Firenze sarebbe stata noiosa. Due sedili più indietro, la professoressa Bianchi sorrideva tra sé: sapeva bene che i ragazzi non avevano ancora scoperto la caccia al tesoro nei musei che aveva preparato, una sorpresa che avrebbe reso quella giornata indimenticabile per tutti.",
            correctType = NarratorType.OMNISCIENT,
            clues = listOf("temendo che la gita", "sapeva bene che", "avrebbe reso quella giornata indimenticabile"),
            explanation = "Il narratore di grado zero entra nei pensieri sia di Pietro sia della professoressa e anticipa persino l'esito futuro della gita!"
        ),
        DetectiveCase(
            id = 3,
            title = "Cronaca di una ricreazione",
            difficulty = 1,
            topic = "Scuola",
            passage = "Due ragazzi con la felpa verde si avvicinano al distributore automatico. Il più alto inserisce una moneta e preme il tasto B4. La spirale metallica gira, ma il pacchetto di cracker resta incastrato a metà. L'altro ragazzo dà un colpetto leggero al vetro e scoppia a ridere. «Ci tocca dividere la mia mela», dice aprendo lo zaino.",
            correctType = NarratorType.EXTERNAL,
            clues = listOf("inserisce una moneta", "resta incastrato a metà", "scoppia a ridere", "«Ci tocca dividere la mia mela»"),
            explanation = "Nessun pensiero o sentimento interiore: il narratore funziona come una videocamera che registra solo gesti, suoni e dialoghi."
        ),
        DetectiveCase(
            id = 4,
            title = "Il mistero del gatto in giardino",
            difficulty = 1,
            topic = "Famiglia",
            passage = "ALICE: «Ho lasciato la finestra della cucina aperta per cambiare aria, poi ho sentito un miagolio e ho trovato le impronte sulla tovaglia. Mia madre darà sicuramente la colpa a me!»\n\nMAMMA: «Quando sono entrata in cucina e ho visto quelle minuscole zampette grigie sul tavolo, ho capito subito che era tornato il gattino dei vicini. Mi sono trattenuta dal ridere vedendo la faccia spaventata di Alice.»",
            correctType = NarratorType.INTERNAL_MULTIPLE,
            clues = listOf("ALICE: «Ho lasciato", "MAMMA: «Quando sono entrata", "ho capito subito"),
            explanation = "Due personaggi distinti raccontano in prima persona ciascuno la propria versione dello stesso piccolo imprevisto."
        ),
        DetectiveCase(
            id = 5,
            title = "Cambio di sguardo in biblioteca",
            difficulty = 1,
            topic = "Amicizia",
            passage = "Federico sfogliava il fumetto con il batticuore: mancavano solo due pagine per scoprire chi fosse il ladro mascherato, e sperava che nessuno lo disturbasse.\n\nAl tavolo accanto, Marta alzò gli occhi dal quaderno di matematica e si chiese perché il suo amico stesse facendo tutte quelle smorfie buffe. Decise di aspettare ancora un minuto prima di chiedergli in prestito la calcolatrice.",
            correctType = NarratorType.INTERNAL_VARIABLE,
            clues = listOf("Federico sfogliava... sperava che", "Marta alzò gli occhi... si chiese perché"),
            explanation = "Un unico racconto in terza persona sposta la telecamera mentale prima su Federico e poi su Marta, senza onniscienza sul futuro."
        ),

        // --- LIVELLO 2: INTERMEDIO (6..10) ---
        DetectiveCase(
            id = 6,
            title = "La scatola chiusa in soffitta",
            difficulty = 2,
            topic = "Mistero",
            passage = "La lampadina pendeva dal filo e oscillava lentamente, proiettando ombre lunghe sugli scatoloni. Un ragazzo tirò via il telo polveroso da un baule di legno, provò a sollevare il coperchio e si fermò davanti al lucchetto arrugginito. Si chinò a osservare la serratura, poi picchiettò due volte sul legno con le nocche: il suono uscì vuoto.",
            correctType = NarratorType.EXTERNAL,
            clues = listOf("proiettando ombre lunghe", "provò a sollevare", "picchiettò due volte", "il suono uscì vuoto"),
            explanation = "Anche se l'atmosfera è misteriosa, il narratore resta rigorosamente esterno: descrive solo luci, azioni e suoni senza mai dire cosa pensa o prova il ragazzo."
        ),
        DetectiveCase(
            id = 7,
            title = "Due messaggi, un solo malinteso",
            difficulty = 2,
            topic = "Amicizia",
            passage = "NOEMI: «Gli avevo scritto solo 'ok' perché stavo correndo a prendere l'autobus e avevo le mani gelate. Non immaginavo proprio che si sarebbe offeso fino a non salutarmi stamattina!»\n\nLORENZO: «Quando ho letto quell'unico 'ok' secco senza nemmeno un punto esclamativo, ci sono rimasto malissimo. Ho pensato che fosse arrabbiata con me per il progetto di tecnologia e stamattina ho preferito stare in disparte.»",
            correctType = NarratorType.INTERNAL_MULTIPLE,
            clues = listOf("NOEMI: «Gli avevo scritto", "LORENZO: «Quando ho letto", "Ho pensato che fosse arrabbiata"),
            explanation = "Noemi e Lorenzo offrono due versioni in prima persona dello stesso messaggio, permettendo al lettore di cogliere il malinteso."
        ),
        DetectiveCase(
            id = 8,
            title = "Prima del compito di inglese",
            difficulty = 2,
            topic = "Scuola",
            passage = "Beatrice ripassava i verbi irregolari sottovoce: si sentiva sicura di quasi tutti, tranne quelli che iniziavano con la lettera B.\n\nNel banco davanti, invece, Simone fissava la lavagna con la mente completamente vuota, pentendosi di aver giocato ai videogiochi fino a tardi. Chissà se Beatrice gli avrebbe passato almeno una gomma per rompere il ghiaccio prima della consegna.",
            correctType = NarratorType.INTERNAL_VARIABLE,
            clues = listOf("Beatrice ripassava... si sentiva sicura", "Simone fissava... pentendosi", "Chissà se Beatrice"),
            explanation = "Attenzione! Non è onnisciente: il narratore passa dai pensieri di Beatrice a quelli di Simone («Chissà se...» dimostra un punto di vista limitato al personaggio del momento, senza anticipazioni dall'alto)."
        ),
        DetectiveCase(
            id = 9,
            title = "Il cane sparito nel parco",
            difficulty = 2,
            topic = "Piccoli imprevisti",
            passage = "Ho chiamato Milo per dieci minuti girando intorno alle aiuole, con il guinzaglio vuoto che mi dondolava in mano. La gente sulle panchine continuava a leggere tranquilla e io iniziavo a vedere tutto sfocato dall'agitazione. Poi ho sentito un abbaiare felice dietro il chiosco dei gelati: quel furbetto aveva seguito una signora con i biscotti!",
            correctType = NarratorType.INTERNAL_FIXED,
            clues = listOf("Ho chiamato Milo", "mi dondolava in mano", "iniziavo a vedere tutto sfocato"),
            explanation = "Tutta la scena è filtrata dagli occhi e dalle emozioni di un unico personaggio che parla in prima persona."
        ),
        DetectiveCase(
            id = 10,
            title = "La bici nuova di zio Carlo",
            difficulty = 2,
            topic = "Famiglia",
            passage = "Filippo fissava la vecchia bici azzurra nel garage, convinto che nessuno in famiglia si fosse ricordato del suo compleanno. Al piano di sopra, intanto, i suoi genitori e lo zio Carlo nascondevano una mountain bike nuova dietro la tenda del terrazzo, divertiti all'idea della sua espressione. Di lì a mezz'ora, quella sarebbe diventata la sorpresa più bella dei suoi tredici anni.",
            correctType = NarratorType.OMNISCIENT,
            clues = listOf("convinto che nessuno", "divertiti all'idea", "Di lì a mezz'ora, quella sarebbe diventata"),
            explanation = "Il narratore vede contemporaneamente in due luoghi diversi, legge la mente di Filippo e dei familiari e conosce già il futuro («Di lì a mezz'ora...»)."
        ),

        // --- LIVELLO 3: ESPERTO (11..15) ---
        DetectiveCase(
            id = 11,
            title = "L'ombra sul campo da basket",
            difficulty = 3,
            topic = "Sport",
            passage = "«Cinque secondi!», urlò qualcuno dagli spalti. La giocatrice con la treccia raccolse il rimbalzo, fece una finta verso destra e palleggiò fino alla linea dei tre punti. Il difensore avversario alzò entrambe le braccia. La palla descrisse un arco alto, toccò il tabellone ed entrò nel retino mentre suonava la sirena. Le compagne corsero in campo sollevando le braccia.",
            correctType = NarratorType.EXTERNAL,
            clues = listOf("urlò qualcuno", "fece una finta", "toccò il tabellone", "corsero in campo"),
            explanation = "Perfetta ripresa oggettiva! Anche in una scena piena d'azione, il narratore non nomina alcuna emozione interiore («era felice», «sperava»): solo movimenti e suoni."
        ),
        DetectiveCase(
            id = 12,
            title = "Tre passi nel museo",
            difficulty = 3,
            topic = "Viaggi",
            passage = "Camilla osservava il sarcofago egizio chiedendosi quanti anni avesse davvero lo scriba che aveva inciso quei geroglifici.\n\nPoco distante, la guida museale notò l'espressione attenta della ragazza e ripensò con piacere al proprio primo viaggio al Cairo: decise che le avrebbe dedicato una spiegazione speciale.\n\nIn fondo alla sala, intanto, Tommaso sbadigliava di nascosto sperando che la pausa pranzo arrivasse prima di mezzogiorno.",
            correctType = NarratorType.INTERNAL_VARIABLE,
            clues = listOf("Camilla osservava... chiedendosi", "la guida museale... ripensò", "Tommaso sbadigliava... sperando"),
            explanation = "Difficile ma chiarissimo: un'unica narrazione sposta il focus interno su tre personaggi in sequenza (Camilla -> guida -> Tommaso) restando sempre nel presente della loro mente senza commenti o anticipazioni onniscienti."
        ),
        DetectiveCase(
            id = 13,
            title = "Il segreto del quaderno rosso",
            difficulty = 3,
            topic = "Mistero",
            passage = "A prima vista sembrava un normale quaderno dimenticato sul muretto del cortile, e infatti Greta lo raccolse pensando che appartenesse a qualcuno della prima media. Non poteva sapere che fra quelle pagine era nascosta la mappa disegnata trent'anni prima da suo nonno, né immaginava che il preside, osservandola dalla finestra del primo piano, aveva appena riconosciuto quella vecchia copertina rossa con un tuffo al cuore.",
            correctType = NarratorType.OMNISCIENT,
            clues = listOf("pensando che appartenesse", "Non poteva sapere che", "trent'anni prima", "aveva appena riconosciuto... con un tuffo al cuore"),
            explanation = "Narratore onnisciente di grado zero! Conosce il passato remoto (trent'anni prima), sa ciò che Greta ignora («Non poteva sapere che») e legge anche l'emozione del preside alla finestra."
        ),
        DetectiveCase(
            id = 14,
            title = "Testimonianze sulla torta sparita",
            difficulty = 3,
            topic = "Piccoli imprevisti",
            passage = "TESTIMONE 1 (DIEGO): «Quando sono passato in cucina alle quattro, la torta al cioccolato era ancora intatta sul tavolo. Ho solo preso un bicchiere d'acqua e sono tornato a studiare geografia.»\n\nTESTIMONE 2 (SOFIA): «Io in cucina non ci sono proprio entrata! Però ho visto Diego uscire verso le quattro con una briciola sospetta vicino al colletto della maglietta...»",
            correctType = NarratorType.INTERNAL_MULTIPLE,
            clues = listOf("TESTIMONE 1 (DIEGO): «Quando sono passato", "TESTIMONE 2 (SOFIA): «Io in cucina", "ho visto Diego"),
            explanation = "Due voci in prima persona confrontano versioni contrastanti dello stesso «caso» domestico: è il classico schema del narratore interno multiplo."
        ),
        DetectiveCase(
            id = 15,
            title = "Il testimone silenzioso",
            difficulty = 3,
            topic = "Scuola",
            passage = "Non ero io il protagonista della gara di robotica, ma sedevo in prima fila con la telecamera del giornale scolastico. Ho visto le mani di Riccardo stringere il telecomando mentre il nostro rover saliva sulla rampa inclinata. Dalla sua espressione tesa ho intuito che temeva un guasto al sensore destro, ma quando la lucina verde si è accesa ho esultato più forte di tutti!",
            correctType = NarratorType.INTERNAL_FIXED,
            clues = listOf("Non ero io il protagonista", "Ho visto le mani", "ho intuito che temeva", "ho esultato"),
            explanation = "Ottimo trabocchetto da esperti! Anche se il narratore non è il protagonista ma un testimone, racconta in prima persona dal proprio punto di vista fisso e può solo «intuire» ciò che prova Riccardo."
        )
    )

    // =========================================================================
    // ATTIVITÀ EXTRA CONSIGLIATA: «LA STESSA STORIA, CINQUE NARRATORI»
    // =========================================================================
    val matchScenarios: List<MatchScenario> = listOf(
        MatchScenario(
            id = "litigio",
            title = "Il litigio in cortile",
            subtitle = "Un battibecco tra Sara e Matteo prima dell'ingresso",
            premise = "Sara accusa Matteo di aver rovinato il cartellone di gruppo. Un compagno assiste alla scena.",
            excerpts = listOf(
                MatchExcerpt(
                    id = "lit_ext",
                    correctType = NarratorType.EXTERNAL,
                    text = "Sara appoggia il cartellone piegato sulla panchina e indica l'angolo strappato. «L'avevo tenuto io tutta la settimana!», dice alzando il tono. Matteo incrocia le braccia, fa un passo indietro e indica lo zaino aperto a terra.",
                    clueNote = "Solo azioni e parole udibili, zero pensieri."
                ),
                MatchExcerpt(
                    id = "lit_omn",
                    correctType = NarratorType.OMNISCIENT,
                    text = "Sara era furiosa per lo strappo sul cartellone, convinta che Matteo fosse stato distratto. Matteo, in realtà, si sentiva ferito perché lo aveva riparato tutta la sera dopo una folata di vento. Nessuno dei due sapeva ancora che la professoressa avrebbe premiato proprio quel lavoro per la sua originalità.",
                    clueNote = "Conosce i pensieri di entrambi e anticipa il premio futuro."
                ),
                MatchExcerpt(
                    id = "lit_fix",
                    correctType = NarratorType.INTERNAL_FIXED,
                    text = "Quando ho visto lo strappo sul nostro cartellone mi è venuto subito caldo in faccia. Ho indicato l'angolo rovinato a Matteo aspettandomi almeno delle scuse, ma lui ha incrociato le braccia: forse non gli importava davvero del voto di gruppo.",
                    clueNote = "Prima persona fissa di Sara, che fa solo un'ipotesi su Matteo."
                ),
                MatchExcerpt(
                    id = "lit_mul",
                    correctType = NarratorType.INTERNAL_MULTIPLE,
                    text = "SARA: «Ho lavorato tre pomeriggi su quel cartellone e lui lo ha portato tutto stropicciato!»\nMATTEO: «Non mi ha nemmeno lasciato spiegare che stamattina un cane mi è saltato addosso mentre aspettavo l'autobus!»",
                    clueNote = "Due personaggi parlano separatamente in prima persona."
                ),
                MatchExcerpt(
                    id = "lit_var",
                    correctType = NarratorType.INTERNAL_VARIABLE,
                    text = "Sara fissò lo strappo sul bordo giallo, sentendo salire la delusione per tutte le ore passate a colorare.\nPoco dopo, Matteo abbassò lo sguardo sul cartellone e ripensò con rabbia alla corsa sotto la pioggia per salvarlo: perché Sara non gli dava il tempo di raccontare com'era andata?",
                    clueNote = "Un unico racconto che sposta lo sguardo interno da Sara a Matteo."
                )
            )
        ),
        MatchScenario(
            id = "furto",
            title = "Il mistero del flauto scomparso",
            subtitle = "Aula di musica, terza ora",
            premise = "Il flauto di Chiara sparisce dalla custodia prima del saggio di classe.",
            excerpts = listOf(
                MatchExcerpt(
                    id = "fur_mul",
                    correctType = NarratorType.INTERNAL_MULTIPLE,
                    text = "CHIARA: «Ho aperto la custodia e dentro c'era solo lo spartito! Ero sicura che qualcuno mi stesse facendo uno scherzo.»\nLEO: «Ho visto il flauto di Chiara sul leggio del prof mentre uscivo e l'ho preso solo per portarglielo in classe!»",
                    clueNote = "Due versioni autonome in prima persona."
                ),
                MatchExcerpt(
                    id = "fur_var",
                    correctType = NarratorType.INTERNAL_VARIABLE,
                    text = "Chiara aprì la custodia vuota e si sentì gelare: tra dieci minuti avrebbe dovuto suonare davanti a tutta la scuola.\nIn corridoio, Leo accelerò il passo stringendo quel flauto trovato sul leggio: sperava di fare in tempo prima che Chiara si spaventasse.",
                    clueNote = "La telecamera passa dai pensieri di Chiara a quelli di Leo."
                ),
                MatchExcerpt(
                    id = "fur_ext",
                    correctType = NarratorType.EXTERNAL,
                    text = "Chiara apre la cerniera della custodia blu, guarda dentro e la scuote leggermente. Poi controlla sotto il leggio e dentro lo zaino. Dalla porta entra Leo con un flauto in mano e glielo porge.",
                    clueNote = "Ripresa puramente visiva di gesti e oggetti."
                ),
                MatchExcerpt(
                    id = "fur_fix",
                    correctType = NarratorType.INTERNAL_FIXED,
                    text = "Ho aperto la custodia e mi è mancato il fiato: il mio flauto non c'era! Ho guardato tutti i compagni intorno a me chiedendomi chi potesse averlo spostato per sbaglio.",
                    clueNote = "Solo il punto di vista in prima persona di Chiara."
                ),
                MatchExcerpt(
                    id = "fur_omn",
                    correctType = NarratorType.OMNISCIENT,
                    text = "Chiara temeva di aver perso per sempre il suo flauto, mentre Leo in corridoio correva felice all'idea di restituirglielo. Entrambi ignoravano che il professore aveva già deciso di rinviare il saggio al pomeriggio, regalando loro un'ora extra di prove.",
                    clueNote = "Grado zero: legge entrambe le menti e sa ciò che entrambi ignorano."
                )
            )
        ),
        MatchScenario(
            id = "partita",
            title = "Il rigore decisivo",
            subtitle = "Torneo scolastico di fine anno",
            premise = "Ultimo minuto di finale: Andrea calcia il rigore contro la portiera Elena.",
            excerpts = listOf(
                MatchExcerpt(
                    id = "par_omn",
                    correctType = NarratorType.OMNISCIENT,
                    text = "Andrea aveva già deciso di tirare forte a destra, convinto che nessuno lo avrebbe intuito. Sulla linea di porta, Elena invece aveva studiato tutti i suoi tiri precedenti e sapeva esattamente dove tuffarsi: tra tre secondi il suo guantone avrebbe deviato il pallone tra gli applausi dello stadio.",
                    clueNote = "Conosce entrambi i piani mentali e anticipa la parata."
                ),
                MatchExcerpt(
                    id = "par_fix",
                    correctType = NarratorType.INTERNAL_FIXED,
                    text = "Ho sistemato il pallone sul dischetto cercando di non ascoltare le urla dagli spalti. Ho guardato Elena negli occhi: sembrava calmissima, chissà da che parte aveva intenzione di tuffarsi.",
                    clueNote = "Solo la voce in prima persona di Andrea."
                ),
                MatchExcerpt(
                    id = "par_ext",
                    correctType = NarratorType.EXTERNAL,
                    text = "L'arbitro fischia. Il numero 10 prende quattro passi di rincorsa e calcia col destro verso l'angolino basso. La portiera si distende in tuffo e respinge il pallone in calcio d'angolo con la mano sinistra.",
                    clueNote = "Telecronaca oggettiva di soli movimenti."
                ),
                MatchExcerpt(
                    id = "par_mul",
                    correctType = NarratorType.INTERNAL_MULTIPLE,
                    text = "ANDREA: «Ho calciato benissimo verso l'angolino, ero sicuro che sarebbe entrata!»\nELENA: «Ho notato come aveva posizionato il piede d'appoggio e mi sono tuffata prima ancora che toccasse la palla!»",
                    clueNote = "Andrea ed Elena raccontano ciascuno la propria versione in 1ª persona."
                ),
                MatchExcerpt(
                    id = "par_var",
                    correctType = NarratorType.INTERNAL_VARIABLE,
                    text = "Andrea respirò a fondo sul dischetto: voleva a tutti i costi quel gol per la sua classe.\nSulla linea bianca, Elena strinse i guantoni sentendo il silenzio del cortile: se fosse riuscita a leggere la rincorsa, avrebbe salvato la coppa.",
                    clueNote = "Focus interno mobile: prima Andrea, poi Elena."
                )
            )
        ),
        MatchScenario(
            id = "incontro",
            title = "L'incontro in biblioteca",
            subtitle = "Un biglietto misterioso tra gli scaffali",
            premise = "Giulia trova un vecchio segnalibro cifrato mentre il bibliotecario la osserva.",
            excerpts = listOf(
                MatchExcerpt(
                    id = "inc_var",
                    correctType = NarratorType.INTERNAL_VARIABLE,
                    text = "Giulia estrasse il segnalibro dal romanzo di avventura e si chiese cosa significassero quei numeri scritti a matita.\nDietro il bancone, il signor Bruno notò il foglietto tra le mani della ragazza e sorrise al ricordo dei giochi enigmistici che inventava da giovane.",
                    clueNote = "Passaggio del punto di vista da Giulia al signor Bruno."
                ),
                MatchExcerpt(
                    id = "inc_ext",
                    correctType = NarratorType.EXTERNAL,
                    text = "Un cartoncino azzurro cade a terra dal libro appena aperto. La ragazza si china, lo raccoglie e lo gira tra le dita. Dietro il bancone, un uomo con gli occhiali tondi posa la penna e guarda verso lo scaffale numero 4.",
                    clueNote = "Solo gesti e azioni visibili dall'esterno."
                ),
                MatchExcerpt(
                    id = "inc_mul",
                    correctType = NarratorType.INTERNAL_MULTIPLE,
                    text = "GIULIA: «Quando ho trovato quel codice a numeri ho pensato di aver scoperto un segreto antico della scuola!»\nSIGNOR BRUNO: «Ho riconosciuto subito la mia calligrafia: era la combinazione della vecchia cassetta dei giochi di società!»",
                    clueNote = "Due voci in prima persona mettono a confronto due versioni."
                ),
                MatchExcerpt(
                    id = "inc_omn",
                    correctType = NarratorType.OMNISCIENT,
                    text = "Giulia immaginava già un tesoro nascosto sotto la biblioteca, mentre il signor Bruno sapeva bene che quei numeri aprivano soltanto un baule pieno di vecchi libri illustrati. Di lì a pochi giorni, comunque, quel piccolo mistero avrebbe fatto nascere il club di lettura più seguito della scuola.",
                    clueNote = "Conosce tutto su entrambi e anticipa il futuro."
                ),
                MatchExcerpt(
                    id = "inc_fix",
                    correctType = NarratorType.INTERNAL_FIXED,
                    text = "Ho raccolto quel cartoncino azzurro con il cuore che batteva forte: quattro cifre scritte a matita! Ho guardato verso il bibliotecario chiedendomi se fosse il caso di mostrarglielo subito.",
                    clueNote = "Prima persona fissa di Giulia."
                )
            )
        )
    )

    // =========================================================================
    // SEZIONE 6: SFIDA FINALE (10 DOMANDE MISTE: 5 MULTIPLE, 3 BRANI, 2 ERRORI)
    // =========================================================================
    val finalExamQuestions: List<FinalExamQuestion> = listOf(
        // --- 5 DOMANDE A RISPOSTA MULTIPLA ---
        FinalExamQuestion(
            id = 1,
            kind = ExamQuestionKind.MULTIPLE_CHOICE,
            topic = "Autore vs Narratore",
            prompt = "Quale affermazione distingue correttamente l'AUTORE dal NARRATORE?",
            options = listOf(
                "L'autore è la persona reale che scrive il testo; il narratore è la voce che racconta la storia.",
                "L'autore usa sempre la terza persona, il narratore sempre la prima.",
                "Autore e narratore sono sempre la stessa persona.",
                "Il narratore esiste solo nei romanzi di fantascienza."
            ),
            correctIndex = 0,
            explanation = "L'autore è una persona reale nel mondo esterno; il narratore è una figura creata dall'autore per raccontare la vicenda."
        ),
        FinalExamQuestion(
            id = 2,
            kind = ExamQuestionKind.MULTIPLE_CHOICE,
            topic = "Grado zero vs Narratore esterno",
            prompt = "Qual è la differenza fondamentale tra il narratore di grado zero (onnisciente) e il narratore esterno?",
            options = listOf(
                "L'onnisciente usa la prima persona, l'esterno la terza.",
                "L'onnisciente conosce i pensieri di tutti e può anticipare il futuro; l'esterno descrive solo ciò che è osservabile da fuori.",
                "L'esterno sa più dei personaggi, l'onnisciente sa meno.",
                "Non c'è alcuna differenza: sono sinonimi."
            ),
            correctIndex = 1,
            explanation = "Entrambi narrano di solito in terza persona, ma l'onnisciente (grado zero) entra nelle menti e conosce il futuro, mentre l'esterno si comporta come una videocamera."
        ),
        FinalExamQuestion(
            id = 3,
            kind = ExamQuestionKind.MULTIPLE_CHOICE,
            topic = "Narratore interno multiplo",
            prompt = "Quando si parla di «narratore interno multiplo»?",
            options = listOf(
                "Quando un solo personaggio racconta più storie diverse.",
                "Quando la voce narrante non partecipa alla vicenda.",
                "Quando più personaggi raccontano separatamente in prima persona la propria versione dello stesso evento.",
                "Quando l'autore scrive un libro insieme a un amico."
            ),
            correctIndex = 2,
            explanation = "Nel narratore interno multiplo abbiamo più telecamere in prima persona, ognuna legata a un personaggio che racconta la propria versione."
        ),
        FinalExamQuestion(
            id = 4,
            kind = ExamQuestionKind.MULTIPLE_CHOICE,
            topic = "Narratore interno variabile",
            prompt = "Come si comporta la «telecamera» nel narratore interno variabile?",
            options = listOf(
                "Resta immobile su un unico personaggio fino all'ultima pagina.",
                "Cambia personaggio e punto di vista nel corso del racconto, passando da uno sguardo interno all'altro.",
                "Riprende solo oggetti e paesaggi senza mai mostrare pensieri.",
                "Anticipa sempre il finale fin dalla prima riga."
            ),
            correctIndex = 1,
            explanation = "Il narratore interno variabile sposta il punto di vista da un personaggio all'altro lungo lo sviluppo della storia."
        ),
        FinalExamQuestion(
            id = 5,
            kind = ExamQuestionKind.MULTIPLE_CHOICE,
            topic = "Narratore interno fisso",
            prompt = "Perché un narratore interno fisso non può affermare con certezza cosa sta pensando un altro personaggio?",
            options = listOf(
                "Perché è un personaggio della storia e possiede solo il proprio punto di vista limitato.",
                "Perché nei racconti in prima persona non esistono altri personaggi.",
                "Perché la grammatica italiana vieta di parlare degli altri.",
                "Perché il narratore interno fisso è sempre onnisciente."
            ),
            correctIndex = 0,
            explanation = "Un personaggio dentro la storia conosce i propri pensieri, ma sugli altri può fare soltanto ipotesi basate su gesti e parole."
        ),

        // --- 3 BREVI BRANI DA CLASSIFICARE ---
        FinalExamQuestion(
            id = 6,
            kind = ExamQuestionKind.CLASSIFY_PASSAGE,
            topic = "Riconoscimento: Narratore esterno",
            prompt = "Leggi il brano e individua il tipo di narratore:",
            passage = "Il treno rallentò entrando sotto la pensilina. Un uomo con la valigia verde scese per primo, si guardò attorno e controllò lo schermo delle partenze. Una ragazza gli corse incontro agitando un ombrello rosso. «Ce l'hai fatta!», esclamò abbracciandolo.",
            options = listOf(
                "Narratore onnisciente",
                "Narratore interno fisso",
                "Narratore interno variabile",
                "Narratore esterno"
            ),
            correctIndex = 3,
            explanation = "Il brano mostra esclusivamente movimenti, oggetti e battute udibili senza entrare nella mente dei personaggi: è un narratore esterno."
        ),
        FinalExamQuestion(
            id = 7,
            kind = ExamQuestionKind.CLASSIFY_PASSAGE,
            topic = "Riconoscimento: Narratore onnisciente",
            prompt = "Leggi il brano e individua il tipo di narratore:",
            passage = "Daniele aprì il pacco con le mani tremanti, temendo che il modellino si fosse rotto durante il trasporto. Accanto a lui, suo fratello Luca nascondeva un sorriso orgoglioso: lo aveva imballato con cura per ore. Nessuno dei due immaginava ancora che quel veliero avrebbe vinto il concorso cittadino del mese successivo.",
            options = listOf(
                "Narratore onnisciente",
                "Narratore esterno",
                "Narratore interno fisso",
                "Narratore interno multiplo"
            ),
            correctIndex = 0,
            explanation = "Il narratore conosce i pensieri sia di Daniele sia di Luca e anticipa addirittura la vittoria del mese successivo: è onnisciente (grado zero)."
        ),
        FinalExamQuestion(
            id = 8,
            kind = ExamQuestionKind.CLASSIFY_PASSAGE,
            topic = "Riconoscimento: Narratore interno variabile",
            prompt = "Leggi il brano e individua il tipo di narratore:",
            passage = "Viola guardò il cronometro del laboratorio sentendo salire l'emozione: se il vulcano di bicarbonato avesse funzionato, l'esperimento sarebbe stato un successo.\n\nIn seconda fila, intanto, Giorgio strinse il taccuino chiedendosi se fosse il momento giusto per fare una foto da mettere sul giornalino della scuola.",
            options = listOf(
                "Narratore esterno",
                "Narratore interno fisso",
                "Narratore interno variabile",
                "Narratore interno multiplo"
            ),
            correctIndex = 2,
            explanation = "Il racconto passa dalla prospettiva interna di Viola a quella di Giorgio in un flusso continuo, senza onniscienza sul futuro."
        ),

        // --- 2 ESERCIZI DI RICONOSCIMENTO DEGLI ERRORI ---
        FinalExamQuestion(
            id = 9,
            kind = ExamQuestionKind.SPOT_ERROR,
            topic = "Coerenza del narratore esterno",
            prompt = "Uno studente doveva scrivere una scena con NARRATORE ESTERNO. Quale frase contiene un ERRORE di punto di vista?",
            passage = "1) «La porta della palestra si aprì con un cigolio.»\n2) «Marco posò il borsone sulla panca e si allacciò le scarpe.»\n3) «Dentro di sé sperava ardentemente che il mister lo facesse giocare titolare.»\n4) «Poi prese il pallone e iniziò a palleggiare.»",
            options = listOf(
                "Frase 1 (descrive un suono).",
                "Frase 2 (descrive azioni visibili).",
                "Frase 3 (entra nei pensieri e nei desideri nascosti di Marco).",
                "Frase 4 (descrive un movimento)."
            ),
            correctIndex = 2,
            explanation = "«Dentro di sé sperava ardentemente...» viola la regola della telecamera esterna: un narratore esterno non può leggere i desideri interiori!"
        ),
        FinalExamQuestion(
            id = 10,
            kind = ExamQuestionKind.SPOT_ERROR,
            topic = "Coerenza del narratore interno fisso",
            prompt = "Una studentessa doveva scrivere un diario con NARRATORE INTERNO FISSO (Elena in 1ª persona). Quale frase contiene un ERRORE di coerenza?",
            passage = "1) «Sono entrata in aula con il cuore in gola per il ritardo.»\n2) «Ho posato lo zaino in silenzio vicino all'ultimo banco.»\n3) «Il professore mi ha guardata e ha pensato segretamente che avrei preso un bel voto nella verifica di venerdì prossimo.»\n4) «Ho abbassato gli occhi sul quaderno sperando che la lezione ricominciasse subito.»",
            options = listOf(
                "Frase 1 (esprime le emozioni di Elena).",
                "Frase 2 (usa la prima persona).",
                "Frase 3 (Elena non può conoscere i pensieri segreti del professore né il futuro!).",
                "Frase 4 (descrive una speranza di Elena)."
            ),
            correctIndex = 2,
            explanation = "Bravo! Elena (narratore interno fisso) non può leggere i pensieri segreti del professore né prevedere il voto di venerdì: quello sarebbe uno sguardo onnisciente!"
        )
    )
}
