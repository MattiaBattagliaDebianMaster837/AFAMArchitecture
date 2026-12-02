# Uniparty

**Uniparty** è un platform 2D in **pixel art** per **Android**, con mappa del mondo, **7 mondi più un mondo speciale, 40 livelli e 12 boss**.
È arrivata la lettera di ammissione all'Università di Palermo, ma prima c'è un **viaggio in quattro città siciliane**:
**Capo d'Orlando**, **Paceco**, **Barcellona Pozzo di Gotto** (finita sotto il ghiaccio) e **Naso**. Poi comincia il
**vero gioco**: 3 mondi all'**Università di Palermo (Unipa)**, dove ad aspettarti all'uscita c'è il **Prof. Giovanni Garbo**
di Teoria dei Segnali, che con i suoi segnali aleatori ha messo sottosopra la Sicilia.
Dopo Naso la strada si divide: andando verso il basso si entra nel **mondo speciale di Andrea Giorgio**, a **Trapani** e
nel **KFC** dove lavora, che si gioca solo con lui e con la sua **coda da scimmia**.
La storia si può giocare **da soli o in due**, ognuno dal suo telefono (stessa Wi-Fi o hotspot).
C'è anche la **modalità battaglia**, in stile Smash Bros: scegli il tuo personaggio, i tuoi avversari e una delle
**12 arene** (o quella casuale), e ve le date con le stesse mosse della storia, contro il telefono o contro un amico.
E c'è il **combattimento RPG**, a turni come nei giochi di ruolo: uno o due eroi contro uno-quattro avversari, con
blocchi di comando, attacchi da premere al momento giusto, schivate e contrattacchi.
E poi la **STORIA RPG**, *Il Segnale del Tempo*: un gioco di ruolo d'avventura in cui Mattia e Giuseppe viaggiano
tra il 2012 e il 2026 insieme a **sé stessi da piccoli**, entrano **dentro Andrea Sapienza diventato gigante** e lo
guidano da fuori, contro gli alieni di nebbia e un cattivo che vuole il silenzio per sempre (vedi
[Storia RPG](#storia-rpg-il-segnale-del-tempo)).
I protagonisti sono i personaggi, disegnati in pixel art a partire dalle loro foto: **Mattia Battaglia**, **Giuseppe Mandanici**,
**Francesco Inzerillo**, **Andrea Sapienza** e **Paolo Zingales**, più **Andrea Giorgio** (il suo mondo speciale e la battaglia).

**APK pronto da installare (Android):** [`release/Uniparty.apk`](release/Uniparty.apk)
**Su iPhone:** la versione web, che si gioca da Safari: [`docs/gioca/index.html`](docs/gioca/index.html)
(vedi [Su iPhone](#su-iphone-versione-web)).

| | |
|---|---|
| ![Titolo](docs/screenshots/titolo.png) | ![Scelta del personaggio](docs/screenshots/personaggi.png) |
| ![Mappa](docs/screenshots/mappa.png) | ![Livello 1-1](docs/screenshots/livello.png) |
| ![Le quattro città](docs/screenshots/citta.png) | ![La storia](docs/screenshots/storia.png) |
| ![Unipa - Parcheggio](docs/screenshots/unipa.png) | ![Prof. Garbo](docs/screenshots/garbo.png) |
| ![Battaglia](docs/screenshots/battaglia.png) | ![Scelta dell'arena](docs/screenshots/battaglia_arene.png) |
| ![Arena dell'Etna](docs/screenshots/arena_etna.png) | ![La storia in due](docs/screenshots/storia_in_due_livello.png) |

## Installazione
1. Copia `release/Uniparty.apk` sul telefono (o scaricalo da GitHub).
2. Aprilo e consenti l'installazione da "origini sconosciute" se Android lo chiede.
3. Richiede Android 7.0 o superiore. Il gioco è in orizzontale e a schermo intero.

L'APK è firmato con una chiave di debug (`keystore/pixelquest-debug.p12`): le build successive
fatte con `./build.sh` usano la stessa chiave, quindi si installano sopra la versione precedente.
Il gioco prima si chiamava "Pixel Quest": il pacchetto interno (`it.pixelquest.game`) è rimasto lo stesso, quindi
Uniparty si installa sopra la vecchia versione e i salvataggi restano.

## Su iPhone (versione web)
Apple non permette di installare un'app da un file come l'APK di Android: un'app vera per iPhone si può
distribuire solo con un Mac (Xcode) e l'Apple Developer Program a pagamento, tramite App Store o TestFlight.
Per questo Uniparty ha anche una **versione web**: lo stesso gioco (stesso codice Java, tradotto in JavaScript
con TeaVM), in **un solo file HTML** di circa mezzo mega, che gira in Safari su iPhone e iPad e in qualunque browser.

**Come darlo a chi ha l'iPhone**: mandagli il **link** della pagina, non il file. Un file HTML aperto da WhatsApp,
Mail o File viene solo "visualizzato" e il gioco non parte; da un link invece funziona.
1. Pubblica la pagina con GitHub Pages (gratis, una volta sola): nel repository vai su **Settings → Pages**,
   in *Build and deployment* scegli **Deploy from a branch**, il ramo `claude/android-platform-game-mario-s7ubxu`
   e la cartella **/docs**, poi **Save**. Dopo un paio di minuti il gioco è su
   `https://mattiabattagliadebianmaster837.github.io/AFAMArchitecture/gioca/`.
   (Va bene anche qualunque altro sito che ospita file: basta caricare `docs/gioca/index.html`.)
2. Chi ha l'iPhone apre il link in **Safari**, tocca **Condividi** e poi **Aggiungi alla schermata Home**: compare
   l'icona di Uniparty e il gioco si apre **a tutto schermo**, come un'app.

Cosa c'è: la **storia** completa (con mappa, negozio, salvataggi) e la **battaglia contro il telefono** su tutte le
arene, con gli stessi comandi touch (e la tastiera su computer: frecce, Spazio/Z salto, X spin, C abilità,
V speciale, Invio pausa).
Cosa non c'è: il **gioco in due tra telefoni** (battaglia Wi-Fi e storia in due), perché una pagina web non può
usare la rete locale come l'app Android; nel menu queste voci dicono "solo nell'app Android".
- Il gioco si tiene in orizzontale (in verticale chiede di girare il telefono).
- I salvataggi restano nel browser di quel telefono. Se si cancellano i dati di Safari si perdono.
- Su iPhone col tasto silenzioso attivo il suono può non sentirsi: togli il silenzioso.

## Comandi (touch)
| Comando | Azione |
|---|---|
| **Levetta** (metà sinistra dello schermo) | Cammina. **Spingila verso il bordo per correre** |
| oppure **Frecce ◀ ▶** (si sceglie nel menu) | Tieni premuto per camminare; dopo un attimo il personaggio corre da solo |
| **A** | Salta (tieni premuto per saltare più in alto) |
| **B** | Salto **spin** (distrugge anche i ricci spinosi e i proiettili) |
| **C** | Abilità del personaggio (oppure **calcia il guscio** di tartaruga che stai portando) |
| **★ SPECIALE** | Mossa speciale, quando la barra dell'energia è piena |
| ⏸ in alto a destra | Pausa |

Reattività dei comandi:
- **Tasti A/B/C:** tutta la parte destra dello schermo è divisa tra i tre tasti (vince il più vicino), quindi un tocco
  un po' fuori dal cerchio viene comunque preso. Anche un tocco brevissimo viene registrato e fa un salto vero.
- **Ogni dito nuovo è una pressione:** se il palmo o la base del pollice appoggiano sull'angolo dello schermo (che conta
  come A), la vera pressione su A fa saltare subito. Prima sembrava che A fosse già premuto e il salto partiva solo
  quando il contatto si staccava. La striscia più esterna del bordo destro e inferiore viene ignorata, perché lì
  appoggia la mano, e i tasti sono un po' più lontani dal bordo.
- **Levetta:** se tocchi il pad il personaggio parte subito. Se tocchi altrove a sinistra il pad si sposta sotto il dito.
  Il pad segue il dito, quindi per invertire la direzione basta un piccolo movimento.
- **Vibrazione:** una breve vibrazione conferma ogni pressione (si può disattivare). Non rallenta mai il tocco
  successivo, perché gira su un thread a parte.
- **Bordi dello schermo:** con la navigazione a gesti, Android tratteneva i tocchi vicino al bordo (il gesto "indietro")
  e il tasto A a volte arrivava in ritardo. Ora la parte bassa dei due bordi è esclusa dai gesti.
- **Pollice tra due tasti / tra le due frecce:** il tasto o la freccia tenuti restano quelli finché il dito non è
  chiaramente sull'altro, quindi niente salti interrotti né corsa che si azzera.

**Opzioni** (tasto B "MENU" sulla mappa, oppure ⏸ durante il livello): COMANDI levetta/frecce, VIBRAZIONE,
MUSICA, EFFETTI, cambio personaggio.

Combinazioni comuni a tutti i personaggi:
- **Corsa automatica**: levetta all'estremo (o freccia tenuta premuta).
- **Wall jump**: in aria, appoggiandoti a un muro ti attacchi automaticamente e scivoli; premi **A** per rimbalzare.
- **Triplo salto con capriola**: correndo, salta 3 volte di fila appena atterri; il terzo salto è una capriola altissima.
- **Rimbalzo sui nemici**: salta sulla testa dei nemici (tieni A/B per rimbalzare più in alto).
- Sono supportati anche tastiera e gamepad (frecce/WASD, Spazio/Z = A, X = B, C = C, Invio = pausa).

## Personaggi
| Personaggio | Abilità (C) | Mossa speciale (★) |
|---|---|---|
| **Mattia Battaglia**: ricci scuri, pile ruggine e crema | **Pugno**: stende i nemici, spacca i mattoni, respinge i proiettili | **Super Saiyan**: per **8 secondi** diventa Super Saiyan (capelli giallo limone a punte disegnati pixel per pixel, occhi azzurri; una fiammata d'aura quando si trasforma) ed è **più forte**: i **pugni** fanno il **triplo** ai nemici (il doppio ai boss), i **salti in testa** il doppio, **salta più in alto**, **corre più veloce** e ha il **doppio salto** (A di nuovo in aria). Un secondo prima della fine lo avvisa una scritta |
| **Giuseppe Mandanici**: occhiali verdi, barba, felpa terracotta | **Pistola**: 2 colpi ogni 10 secondi, danno 2 | **Scagnozzi**: due scagnozzi sparano ai nemici per 5,5 secondi |
| **Francesco Inzerillo**: ricci neri, apparecchio, maglia crema | **Moneta d'oro**: un'esplosione di **banconote taglienti** colpisce tutti i nemici vicini (circa 3 blocchi davanti e 2 dietro, 1 danno, distrugge anche i proiettili), poi una moneta rimbalza 3 volte e colpisce chi incontra (ogni 2,5 s) | **Tocco di Re Mida**: diventa d'oro con la corona e una fontana di monete colpisce tutto per 3 s; ogni nemico colpito dà una moneta |
| **Andrea Sapienza**: frangia scura, maglia nera | **Mazza totem** (nera, a forma di persona): swing ogni secondo che rispedisce indietro palle di cannone e proiettili e scaglia via i nemici, che diventano proiettili | **Totem di fuoco**: il totem gigante appare sopra di lui e lancia palle di fuoco per 4,5 s |
| **Paolo Zingales**: ciuffo, barba folta, maglia grigia | **Pallone**: calcio con 3 grandi rimbalzi, danno 2 (si ricarica in 2,5 s) | **Super tiro**: un pallone gigante va dritto e travolge nemici e mattoni (5 ai boss) |
| **Andrea Giorgio** (nella storia: nel mondo speciale, poi **ovunque** una volta finito il suo mondo; in battaglia come gli altri): capelli castani corti, barba piena, maglietta bianca e una **coda da scimmia** | **Coda da scimmia**: una frustata più lunga del pugno (2 danni, rompe i mattoni). In aria la coda **si aggancia da sola** a ganci e sbarre vicini; premendo **C** la lancia verso quelli più lontani. Dal **gancio** dondola (avanti e indietro per prendere slancio, **A** per lanciarsi lontano), dalla **sbarra** resta appeso a testa in giù e ci si sposta lungo (**A** salta, **giù** o **B** lascia). La coda **prende tutto e lo tiene**: ogni **nemico** (tranne i boss, anche quelli congelati, le uova e i pulcini della gallina), ogni **proiettile nemico** (spine, palle di cannone, libri, sabbia...) e i **gusci di tartaruga** (anche al volo). Premendo di nuovo **C** lo **rilancia**: un nemico vola dritto e travolge gli altri (e conta come sconfitto), un proiettile torna indietro, il guscio scivola come un calcio. Intanto un **secondo guscio** lo può portare in mano camminandoci contro, così ne ha **due**: C calcia prima quello in mano, poi lancia quello della coda. Cuori, fiori, stelle, gemme e monete che la frustata tocca li tira a sé e li prende | **Secchiello di pollo**: un secchiello a strisce bianche e rosse gli galleggia sulla testa e per 4 secondi spara cosce di pollo fritto che ricadono tutt'intorno (2 danni ai nemici, 1 ai boss) |

Tutti hanno in comune corsa, salto variabile, spin, wall jump e triplo salto con capriola, e con l'abilità **C**
tutti possono rompere i mattoni davanti a sé (pugno, colpi di pistola, moneta, mazza, pallone, coda): alcune gemme sono
murate dentro i mattoni. Il personaggio si sceglie
all'avvio e si cambia dalla mappa (tasto C "EROE" o dal menu).

### Energia e mosse speciali
La barra ★ in alto si riempie sconfiggendo nemici (+12, golem +25), raccogliendo monete (+1) e gemme (+20) e colpendo
i boss (+8). Quando è piena il tasto **SPECIALE** lampeggia. Morendo si conserva metà dell'energia.

![Mattia Super Saiyan](docs/screenshots/super_saiyan.png)

### Power-up
Nei blocchi ci sono **fiori di fuoco** e **fiori di ghiaccio**. Come i cuori, escono dal blocco e camminano
(nella direzione in cui guarda il personaggio), quindi si prendono senza salire sul blocco:
- **Fuoco**: l'abilità diventa infuocata (+1 danno; il pugno e la mazza lanciano anche una palla di fuoco).
- **Ghiaccio**: l'abilità congela i nemici, che diventano blocchi di ghiaccio innocui da frantumare; i boss vengono rallentati.

Se vieni colpito perdi il fiore invece di un cuore. Ci sono anche cuori, stella dell'invincibilità e pozione vita extra.

### Negozio (potenziamenti con le monete)
Dalla mappa: **B MENU, poi POTENZIAMENTI**. Le monete restano tue e si spendono qui; ogni 100 monete raccolte ricevi
comunque una vita.
| | Livello 2 (120 monete) | Livello 3 (280 monete) |
|---|---|---|
| Mattia | Doppio pugno (due pugni di fila) | Pugno rapido e più lungo |
| Giuseppe | 3 colpi ogni 10 s | 4 colpi ogni 10 s |
| Francesco | 2 monete pronte | Ricarica in 1,7 s, più banconote e più lontano |
| Andrea | Mazza pesante: più grande, 2 danni ai boss | Swing ogni 0,6 s |
| Paolo | 2 palloni pronti | Tiro potente: 5 rimbalzi, più veloce |
| Andrea Giorgio (dopo il suo mondo) | Coda lunga: frustata più lunga, ganci e sbarre presi più da lontano | Coda rapida: frusta più spesso e quello che lancia fa un danno in più |

Si può comprare anche una **vita extra** (60 monete).

Sui boss: atterrare sulla testa di un boss mentre non si può colpire (appena colpito, o mentre fa un attacco) fa solo
rimbalzare, senza danno; sulla Gallina Gigante si può sempre atterrare.

### Grado di superamento
Alla fine di ogni livello compare il riepilogo: tempo, danni subiti, cadute, nemici, monete e gemme. Il grado va da **S** a **D**:
- **S**: livello finito entro il tempo indicato, senza subire danni e senza cadute.
- **A / B / C / D**: si perdono punti per il tempo in più, per ogni danno (−12) e per ogni caduta (−20); ogni gemma vale +3.

## Mondi e livelli
Ogni livello normale nasconde **3 gemme** (84 in totale, 12 nel mondo speciale). Il miglior grado di ogni livello appare sulla mappa.

### La storia
- **All'inizio** (la prima volta che si apre la mappa): la lettera di ammissione a Unipa, il Prof. Garbo che non vuole
  nuove matricole e con i suoi segnali aleatori ha messo sottosopra mezza Sicilia, le quattro città da liberare.
- **Dopo Naso**: le città sono di nuovo libere e si parte per Palermo, dove Garbo ha bloccato l'uscita di Unipa.
- **Alla fine**: la laurea, e Capo d'Orlando, Paceco, Barcellona e Naso festeggiano.

Battuto il boss di una città compare la scritta "CAPO D'ORLANDO LIBERATA!", "PACECO LIBERATA!" e così via.

### Il viaggio: le quattro città (mondi 1-4)
Ogni città ha 3 livelli e un castello finale con un boss. Ogni livello mostra sullo sfondo una parte diversa della
città (grafica originale, con i luoghi semplificati).

| Mondo | Livelli e sfondi | Boss |
|---|---|---|
| 1 – **Capo d'Orlando** | **Il Lungomare** (tutorial: spiaggia con gli ombrelloni, palme e lampioni, le Eolie all'orizzonte con lo Stromboli che fuma), **Il Porto** (barche a vela, il molo con il fanale), **Il Centro** (palazzine con balconi e persiane verdi, la chiesa, i Nebrodi dietro), **Il Capo** (il promontorio con il santuario in cima e i ruderi del castello, al tramonto) | **Re Cinghialone**: carica a testa bassa; quando sbatte contro il muro resta stordito |
| 2 – **Paceco** | **Le Saline** (vasche, cumuli di sale coperti di tegole, mulini a vento, Monte Erice con il borgo in cima), **Il Centro di Paceco** (case color tufo, la Chiesa Madre con cupola e campanile), **I Mulini a Vento** (mulini che girano tra i campi di grano), **Il Grande Mulino** (le saline al tramonto) | **Scarabeo delle Saline**: vola e lancia sabbia, poi si tuffa a terra |
| 3 – **Barcellona Pozzo di Gotto** (era glaciale) | **Il Longano Ghiacciato** (il torrente gelato con i ponti), **Piazza San Sebastiano** (la basilica sotto la neve), **Il Campanile Gelato** (scalata verticale sui tetti innevati), **Il Teatro Mandanici** (di notte). Nevica sempre | **Yeti Glaciale**: palle di neve e schianti che fanno cadere stalattiti |
| 4 – **Naso** | **La Strada per Naso** (ulivi e fichi d'India al tramonto, il paese sulla collina, lo Stromboli in eruzione), **Il Borgo di Naso** (di notte, le finestre accese), **Le Mura del Castello** (scalata verticale), **Il Castello di Naso** (i ruderi sotto il cielo rosso) | **Lord Magmus**, svegliato dallo Stromboli: si teletrasporta e lancia ventagli di fuoco |

Nemici: gelatine, ricci spinosi (si battono con lo spin o con le abilità), pipistrelli, rane, pinguini,
spiriti di fuoco, cannoni, massi schiaccianti, **golem di pietra** (3 colpi), **cactus sparaspine** e **lucertole** che
scattano verso di te. I nemici sono più veloci nei mondi avanzati e i boss hanno più vita. Oggetti: monete (100 = 1 vita), cuori, stella dell'invincibilità,
pozione vita extra, molle, piattaforme mobili e che cadono, checkpoint.

### Il vero gioco: Unipa (mondi 5-7)
Dopo aver liberato Naso si parte per Palermo: ora bisogna laurearsi.
I mondi di Unipa sono strutturati diversamente: **2 livelli, castello del boss intermedio, 2 livelli,
castello del boss di fine mondo**. Sono molto più difficili del prologo.

| Mondo | Livelli | Boss intermedio | Boss di fine mondo |
|---|---|---|---|
| 5 – **Primo anno** (fuori da Unipa, che si avvicina livello dopo livello sullo sfondo) | Parcheggio, Viale delle Scienze, La Scalinata (verticale), Il Cortile | **Martino** (Ingresso di Unipa): *libri in testa*, scatti, *pioggia di libri* | **Angela Valenti** (Atrio di Unipa): ventagli di gessetti, *interrogazione* (pioggia di punti interrogativi), teletrasporto e fogli d'esame volanti |
| 6 – **Secondo anno** (dentro le aule) | Aula Magna, Laboratorio di Fisica, La Biblioteca (verticale), Sala Server | **Principato**, il vecchio professore di fisica scorbutico (Aula di Fisica): *vettori*, *pendolo semplice*, *gravità raddoppiata* con mele che cadono, schianti | **Lily, il blob degli algoritmi** (Aula di Informatica): *ricerca binaria*, *ordinamento* (colonne che spuntano dal pavimento), *ciclo infinito*, *ricorsione* (si divide in gelatine) |
| 7 – **Ultimo anno** (la fuga da Unipa, di notte) | Corridoi di Notte, Segreteria, I Tetti di Unipa, **La Grande Fuga** (lo schermo scorre da solo!) | **Luca Cruciata** (Terrazza di Unipa): *scatti*, *frisbee* a boomerang, onde del *megafono* | **Prof. Giovanni Garbo** (L'Uscita di Unipa): *segnali aleatori*, *sinusoidi*, *impulsi di Dirac*, *onda quadra*, fantasmi della *trasformata di Fourier*, teletrasporto |

Battendo Garbo si esce da Unipa... **con la laurea**, con tanto di tocco in testa nel finale (e, se hai finito il mondo
speciale, a festeggiare c'è anche Andrea Giorgio).

### Il mondo speciale: Trapani e il KFC (dopo Naso)
Battuto Lord Magmus, sulla mappa la strada **si divide**: andando dritti si va a Unipa come prima, andando **verso il
basso** (giù sulla levetta, oppure tocca il cartello **TRAPANI ↓** accanto al Castello di Naso) la mappa scende al
mondo speciale. Il cartello **NASO ↑** (o sinistra dal primo livello) riporta su. La prima volta una breve storia
racconta cosa è successo: i segnali aleatori del Prof. Garbo sono arrivati fino a **Trapani**, dove vive **Andrea
Giorgio**, che lavora al **KFC**; un segnale lo ha colpito in pieno e gli è spuntata una **coda da scimmia**.

In questo mondo **si gioca solo con Andrea Giorgio** (anche nella storia in due: l'amico è un secondo Andrea con i
vestiti di un altro colore), perché certi passaggi si superano **solo con la coda**: tratti di mare, di olio bollente o
di vuoto troppo lunghi per qualunque salto, da attraversare di gancio in gancio o appesi alle sbarre.

| Livello | Cosa c'è |
|---|---|
| S-1 **Le Mura di Trapani** | Il tutorial della coda, sulle mura sul mare: il centro storico con le cupole di maiolica e i campanili, le Egadi all'orizzonte. Gabbiani, granchi, ricci di mare e pepite di pollo; il mare si passa solo dondolando dai ganci |
| S-2 **La Funivia di Erice** | Nel pomeriggio dorato, con Monte Erice, il castello e le cabine rosse della funivia che salgono: precipizi, cabine mobili, una lunga sbarra sotto i gabbiani in picchiata e una scalata di ganci fino alla roccia |
| S-3 **La Torre di Ligny** | Boss: **Re Tonno** (con la corona). Nuota nel mare in mezzo all'arena (si vede solo la pinna), sputa archi d'acqua e salta fuori verso la riva dove sei tu: quando atterra si dimena ed è il momento di colpirlo. Per cambiare riva si dondola dai ganci sopra il mare |
| S-4 **La Sala del KFC** | La sala del ristorante, con i tavoli, le sedie rosse e i menù: galline scappate dalla cucina, pepite, distributori di bibite, un nastro dei vassoi e una grande pozza di olio bollente da passare appesi alle sbarre delle lampade |
| S-5 **La Cucina del KFC** | Friggitrici piene d'olio (con fiamme che saltano fuori), presse, nastri trasportatori: la coda è l'unico modo per passare |
| S-6 **La Cella Frigorifera** | Boss: **la Gallina Gigante**. Carica a testa bassa (contro il muro resta stordita), depone uova che rotolano e si schiudono in pulcini, salta e sbatte a terra mandando onde di ghiaccio lungo il pavimento: saltale o resta appeso alle sbarre |

### Andrea Giorgio nella storia e i tesori segreti
Battuta la Gallina Gigante, una pagina della storia lo annuncia: **Andrea Giorgio diventa giocabile in tutta la
storia** (si sceglie con **C EROE** sulla mappa come gli altri) e si **potenzia nel negozio** (coda lunga, coda
rapida). Nel suo mondo speciale, da solo, si gioca con i suoi potenziamenti.

In **7 livelli della storia** sono nascosti dei **ganci** in alto, sopra il percorso: dal primo (raggiungibile con un
salto) si dondola al secondo, poi al terzo, e si arriva a una **sporgenza segreta** in cima allo schermo con qualche
moneta e un **forziere**: toccandolo si aprono **50 monete** in più (solo la prima volta). Gli altri personaggi non
ci arrivano (neanche Mattia Super Saiyan con il doppio salto: è verificato livello per livello), quindi bisogna prima
**sbloccare Andrea Giorgio**. I tesori sono in 1-1 Il Lungomare, 1-2 Il Porto, 3-1 Il Longano Ghiacciato, 4-1 La
Strada per Naso, 5-2 Viale delle Scienze, 5-5 Il Cortile e 7-4 I Tetti di Unipa. Sulla mappa, una volta sbloccato
Andrea, accanto a quei livelli c'è un piccolo forziere (**dorato** se l'hai già aperto, **scuro** se manca) e in
alto c'è scritto *TESORO NASCOSTO* o *TESORO TROVATO*. Nella storia in due il forziere è chiuso per tutti e due e
ognuno lo segna nel suo salvataggio.

Sulle mura e sulla funivia ci sono anche le **tartarughe marine**: saltaci sopra e la coda ne può tenere il guscio.
Battuto un boss, la camminata della vittoria si ferma sul bordo dell'acqua (e a livello vinto il mare non fa più cadere).

Nemici nuovi: **gabbiani** (planano verso di te e si tuffano in picchiata), **granchi** (corrono di lato a scatti e
si fermano a chiudere le chele), **galline** (corrono e ti saltano addosso sbattendo le ali); nel mondo speciale le
gelatine diventano **pepite di pollo fritto** e i ricci spinosi **ricci di mare**.
Finito il mondo speciale si torna al bivio e si prosegue per Unipa.

| Il bivio | Il mondo speciale sulla mappa |
|---|---|
| ![Bivio](docs/screenshots/mappa_bivio.png) | ![Trapani sulla mappa](docs/screenshots/mappa_trapani.png) |
| ![La coda a Trapani](docs/screenshots/trapani_coda.png) | ![Re Tonno](docs/screenshots/re_tonno.png) |
| ![La sala del KFC](docs/screenshots/kfc_sala.png) | ![La cucina del KFC](docs/screenshots/kfc_cucina.png) |

![La Gallina Gigante](docs/screenshots/gallina_gigante.png)

**Tartarughe e gusci**: salta su una tartaruga e si ritira nel guscio. Toccalo camminando per **raccoglierlo**,
poi premi **C** per **calciarlo**: scivola veloce, rimbalza contro i muri, rompe i mattoni e travolge nemici e
proiettili (3 danni anche ai boss). Attento: dopo il primo rimbalzo il guscio fa male anche a te (saltaci sopra per
fermarlo). Se lo porti addosso contro un nemico lo colpisci; se ti colpiscono lo perdi. Lasciato fermo per 8 secondi,
la tartaruga torna fuori.

Nuovi nemici: **fogli d'esame** volanti che scendono a onde, **libri** che mordono (2 colpi), **distributori
automatici** (4 colpi) che sparano lattine rimbalzanti, **droni** di sicurezza che sganciano bombe,
**laser** dal soffitto (lampeggiano prima di sparare) e **atomi** con elettroni che ruotano.
Nuovi blocchi: **nastri trasportatori**, **blocchi A/B** che appaiono e scompaiono a tempo (ti spingono fuori se ti
trovi dentro) e i **blocchi U** di Unipa.

| Secondo anno | Lily |
|---|---|
| ![Aula Magna](docs/screenshots/aula.png) | ![Lily](docs/screenshots/lily.png) |

![Boss](docs/screenshots/boss.png)

| Mosse speciali | Negozio |
|---|---|
| ![Speciali](docs/screenshots/speciali.png) | ![Negozio](docs/screenshots/negozio.png) |

## Modalità battaglia
Al titolo si sceglie **STORIA** (tutto come prima) o **BATTAGLIA**. In battaglia si sceglie che combattimento fare:
**COMBATTIMENTO SMASH** (quello qui sotto) o **COMBATTIMENTO RPG** (a turni, vedi
[Combattimento RPG](#combattimento-rpg-a-turni)). Nel combattimento smash:
1. scegli **il tuo personaggio**;
2. scegli **gli avversari** (li controlla il telefono, al massimo 5 lottatori in tutto), il **livello della CPU**
   (facile, normale, difficile) e il numero di **vite** (da 1 a 5). Puoi scegliere **anche il tuo stesso
   personaggio**: tocca di nuovo la tua carta ("+COPIA") e arriva una copia controllata dal telefono, con vestiti di
   un altro colore per distinguerla (lo stesso vale se tu e l'amico in Wi-Fi scegliete lo stesso personaggio);
3. scegli **l'arena** (ognuna ha la sua anteprima), oppure **CASUALE**: ogni partita (e ogni rivincita) un'arena
   diversa, la stessa su entrambi i telefoni in Wi-Fi.

| Avversari | Risultati |
|---|---|
| ![Avversari](docs/screenshots/battaglia_avversari.png) | ![Risultati](docs/screenshots/battaglia_risultati.png) |
| ![Andrea Giorgio blocca Mattia con la coda](docs/screenshots/battaglia_coda.png) | ![I sei personaggi della battaglia](docs/screenshots/battaglia_personaggi.png) |

**Regole, come in Smash Bros**
- Le mosse sono quelle della storia: corsa, salto, spin, wall jump, triplo salto, abilità **C** e mossa speciale.
- Ogni colpo fa salire la **percentuale di danno** (in alto, per ogni personaggio). Più è alta, più lontano voli
  quando ti colpiscono. Se esci dai bordi dell'arena perdi una **vita** e rientri dall'alto (per un attimo sei
  invulnerabile). Vince l'ultimo che resta in gara.
- **Per tornare sull'arena**: in aria **B** fa uno spin in più, una volta per salto (si ricarica quando atterri o
  scivoli su una parete), con una spinta nella direzione che premi. Se scivoli lungo il fianco dell'arena, B ti fa
  risalire lungo il muro e rientrare sopra il bordo.
- Saltare sulla testa di un avversario lo colpisce (con lo spin di più).
- La barra della **mossa speciale** si riempie colpendo gli altri, e le speciali colpiscono gli avversari:
  Mattia Super Saiyan (8 secondi: pugno al 16% invece del 9% e con più spinta, salti in testa al doppio, salti più alti,
  più veloce, e il doppio salto, che con lo spin di B fa **tre salti**), gli scagnozzi di Giuseppe, il Tocco di Re Mida di Francesco, il totem di fuoco di
  Andrea, il pallone gigante di Paolo.

| Personaggio | Abilità C in battaglia |
|---|---|
| Mattia | Pugno, anche doppio: 9% e una bella spinta |
| Giuseppe | Pistola: 3 colpi, si ricarica in poco più di 3 secondi, 9% a colpo |
| Francesco | Banconote tutt'intorno (3% a chi è vicino) e la moneta che rimbalza (6%) |
| Andrea | Mazza totem: 9% e una spinta forte; **rispedisce indietro i proiettili** degli altri, più forti |
| Paolo | Pallone con i rimbalzi: 8% |
| Andrea Giorgio | Coda: se colpisce un avversario lo **avvolge e lo blocca** davanti a sé. Mentre lo tiene, **C** lo prende a **pugni** (3% l'uno) e **B** lo **lancia** (7% e una bella spinta). La presa dura circa un secondo e mezzo (un po' di più se l'avversario ha già tanti danni) e ogni pugno la accorcia. **Per liberarsi**: chi è preso preme i tasti (qualunque tasto o direzione), e ogni pressione allenta la coda; si libera anche se qualcun altro colpisce Andrea o chi è preso. Appena liberato non si può essere ripresi per un attimo. Se la coda non può prendere (l'avversario è appena scappato o è invincibile) la frustata colpisce e basta (6%). Speciale: il secchiello di pollo, ogni coscia 3% |

**Ricarica dell'abilità**: sotto il tuo riquadro, come nella storia, ci sono i colpi pronti (i proiettili di Giuseppe,
le monete di Francesco, i palloni di Paolo) e la barra della ricarica (anche per la mazza di Andrea Sapienza e per le
altre abilità con un tempo di attesa): quando la barra sparisce, C è di nuovo pronto.

![La ricarica dell'abilità in battaglia](docs/screenshots/battaglia_ricarica.png)

**Power-up** (cadono dal cielo ogni tanto, come in Smash): **cuore** (−30% di danno), **stella** (invincibile per
8 secondi, chi tocchi vola via), **fiore di fuoco** (+3% a ogni colpo), **fiore di ghiaccio** (i colpi congelano per
un attimo), **pozione** (mossa speciale subito pronta), **guscio di tartaruga** (lo raccogli camminandoci contro e lo
calci con C). Se ti colpiscono perdi il fiore.

**Arene**

| Arena | Caratteristica |
|---|---|
| Lungomare (Capo d'Orlando) | Piattaforme sopra l'arena, la più classica |
| Saline di Paceco | Due piattaforme mobili ai lati, al tramonto |
| Barcellona ghiacciata | Pavimento di ghiaccio: si scivola |
| Castello di Naso | Pozza di lava in mezzo: ti lancia in aria e brucia, verso la riva più vicina |
| Aula Magna | Nastri trasportatori che spingono verso il vuoto |
| Terrazza di Unipa | Blocchi A/B che appaiono e spariscono |
| Piazzale di Unipa | Arena piatta, senza aiuti |
| **Cratere dell'Etna** | Di notte, sul vulcano in eruzione: ogni tanto **l'Etna erutta** e piovono **lapilli** infuocati. Dove cadranno compare un segno rosso: spostati! (12% e una bella spinta, schizzi di fuoco dove atterrano) |
| **Scala dei Turchi** | Al tramonto, sulla scogliera di marna bianca, con gli scalini a sinistra: a folate arriva lo **scirocco**, che spinge tutti da una parte (l'aria si fa calda e piena di sabbia) |
| **Valle dei Templi** | Di notte, col Tempio della Concordia illuminato e i mandorli in fiore: le **lastre di marmo crollano** poco dopo che ci sali sopra, e ricompaiono dopo 5 secondi |
| **Asteroide Cerere** | Il sogno di Piazzi: l'asteroide scoperto dall'osservatorio di Palermo nel 1801, con la Terra (e la Sicilia) nel cielo: **gravità bassa**, si salta altissimo e si vola lontano. Il bordo in alto è più lontano |
| **Festino di Santa Rosalia** | La notte del Festino a Palermo, sul carro della Santuzza, con fuochi d'artificio, luminarie e il Monte Pellegrino: i **tamburi** ai lati del carro fanno **rimbalzare** in alto |

| Etna | Scala dei Turchi | Valle dei Templi |
|---|---|---|
| ![Etna](docs/screenshots/arena_etna.png) | ![Scala dei Turchi](docs/screenshots/arena_scala_turchi.png) | ![Valle dei Templi](docs/screenshots/arena_templi.png) |

| Cerere | Festino |
|---|---|
| ![Cerere](docs/screenshots/arena_cerere.png) | ![Festino](docs/screenshots/arena_festino.png) |

I **CPU** usano la tecnica del proprio personaggio: Giuseppe spara quando è allineato, Francesco lancia monete e
banconote da vicino, Andrea rimanda indietro i proiettili, Paolo calcia il pallone a distanza, Mattia si avvicina
per il pugno, Andrea Giorgio afferra con la coda e prende a pugni (e quando sono presi, i CPU premono i tasti per
liberarsi: più è alto il livello, più sono veloci). Prendono i power-up, evitano i bordi, la lava e i lapilli dell'Etna e, se vengono sbalzati via, provano
a rientrare.
Più è alto il livello, più sono veloci a reagire e precisi.

Alla fine c'è la **classifica** (KO fatti, cadute, danni inflitti) con **RIVINCITA**, **CAMBIA SFIDA** e **MENU**.
La battaglia non tocca i progressi della storia.

### Battaglia in Wi-Fi (due telefoni)
Dopo **BATTAGLIA** si sceglie **CONTRO IL TELEFONO** (come sopra) oppure si gioca con un amico, ognuno dal suo
telefono. Basta essere sulla **stessa rete Wi-Fi**, oppure che un telefono faccia da **hotspot** e l'altro ci si
colleghi: non serve internet e non consuma dati.

1. Sul primo telefono: **CREA UNA PARTITA WI-FI**, scegli il personaggio, se vuoi aggiungi anche dei CPU, poi l'arena.
   La schermata d'attesa mostra l'**indirizzo di questo telefono** (es. 192.168.1.5).
2. Sull'altro telefono: **UNISCITI A UNA PARTITA WI-FI** e scegli il personaggio. La partita compare da sola nella
   lista; se non compare (alcuni router non lasciano parlare i telefoni tra loro) tocca **INSERISCI INDIRIZZO** e
   scrivi quello mostrato sul primo telefono. Se non funziona neanche così, usa l'hotspot di uno dei due.
3. Quando l'amico è connesso, chi ha creato la partita tocca **COMBATTI!**.

| Partita creata, amico connesso | Partite trovate |
|---|---|
| ![Wi-Fi](docs/screenshots/battaglia_wifi.png) | ![Cerca](docs/screenshots/battaglia_wifi_cerca.png) |

- Sullo schermo sei **TU**, l'altro è **AMICO**, gli altri sono **CPU**; in alto si vede il **ping**.
- Chi ha creato la partita decide arena, vite e CPU e può avviare la **rivincita** o **cambiare arena**;
  l'amico aspetta e rientra da solo.
- La pausa chiede se vuoi **uscire**: la partita non si ferma per l'altro. Se uno dei due esce o la connessione
  cade per qualche secondo, l'altro telefono lo dice e torna al menu.
- Servono **la stessa versione del gioco** su entrambi i telefoni.

Come funziona: i due telefoni non si mandano le posizioni ma **solo i tasti premuti**, e ognuno simula la stessa
identica partita (stessi calcoli, stessi numeri casuali, a prescindere dalla dimensione dello schermo). I tasti
vengono applicati con un piccolo ritardo (2-4 fotogrammi, in base al ping) e ogni pacchetto ripete anche i tasti
precedenti, quindi un pacchetto perso non conta.

**Fluidità (dalla 2.1)**: sul Wi-Fi vero i pacchetti arrivano spesso a ondate (il telefono mette la scheda di rete in
risparmio energetico). Prima il gioco si fermava ad aspettare i tasti dell'amico e poi recuperava di colpo: andava a
scatti. Ora **non si ferma mai**: se i tasti dell'amico sono in ritardo li **prevede** (continua a fare quello che
stava facendo) e, quando arrivano quelli veri, **torna indietro e rigioca** quei fotogrammi in un istante ("rollback",
come nei picchiaduro online). Si salva lo stato della partita prima delle previsioni e lo si rimette quando servono
correzioni. Solo i fotogrammi sicuri cambiano schermata, musica e salvataggi. In più, durante il gioco in due, il
telefono tiene il Wi-Fi in **modalità a bassa latenza** (niente risparmio energetico), i pacchetti partono da un
thread separato e i due telefoni restano allo stesso passo (quello in anticipo aspetta un fotogramma ogni tanto).
In una prova con 150 ms di ritardi a ondate e il 10% di pacchetti persi i fotogrammi fermi sono passati dal 42%
allo 0,2%. Ogni mezzo secondo i telefoni confrontano un'"impronta" della partita per accorgersi se qualcosa va storto.
Rete: UDP, porta 47322; la ricerca usa un broadcast sulla rete locale.

## Combattimento RPG (a turni)
BATTAGLIA, poi **COMBATTIMENTO RPG**. Un combattimento a turni nello stile dei giochi di ruolo: i tuoi eroi a
sinistra, gli avversari a destra, e in basso i **PV** (punti vita, il cuore) e i **PA** (punti attacco, il fiore,
servono per le mosse speciali e combinate) di ogni eroe.

| | |
|---|---|
| ![I blocchi di comando](docs/screenshots/rpg_blocchi.png) | ![Il martello](docs/screenshots/rpg_martello.png) |
| ![Contro quattro boss](docs/screenshots/rpg_boss.png) | ![L'Ape calessino](docs/screenshots/rpg_ape.png) |
| ![Gli avversari](docs/screenshots/rpg_avversari.png) | ![Una carica da saltare](docs/screenshots/rpg_difesa.png) |

**Prima della battaglia**
1. **la squadra**: uno o due eroi (tocca una carta per metterlo o toglierlo; toccando di nuovo l'unico scelto ne
   arriva un secondo uguale, con i vestiti di un altro colore). **Il primo eroe usa il tasto A, il secondo il B.**
   Ogni carta mostra il **livello** dell'eroe nel combattimento RPG e i suoi PV, PA, potenza e velocità;
2. **gli avversari**: da 1 a 4, scelti tra i **16 nemici della storia** (gelatine, ricci, pipistrelli, golem,
   distributori, gabbiani...), i **12 boss** (dal Re Cinghialone al Prof. Garbo, Re Tonno e la Gallina Gigante) e i
   **6 eroi** (anche il tuo stesso). Tocca un avversario per aggiungerlo, tocca la casella sotto per toglierlo.
   Qui si sceglie anche la **difficoltà**: FACILE (più tempo per reagire, i consigli su come schivare ogni attacco),
   NORMALE o DIFFICILE (avversari più forti, niente anelli che indicano il momento giusto);
3. **il posto**: 10 scenari (il lungomare di Capo d'Orlando, le saline, la neve, il vulcano di Naso, Unipa di giorno,
   un'aula, i tetti di notte, le mura di Trapani, la funivia di Erice, il KFC), con l'anteprima di chi si sfida.

**La scena** è vista da vicino, sul terreno del posto dove si combatte, e i **blocchi di comando girano in 3D** in
cerchio sopra la testa dell'eroe (quello davanti, che si sceglie, ruota come un cubo).

**I turni.** A ogni giro tutti agiscono una volta, dal più veloce (VEL) al più lento. Al turno di un eroe, sopra
la sua testa compaiono i **blocchi**: si girano con le frecce (o toccandoli) e si sceglie con il tasto dell'eroe
(A o B), oppure toccando di nuovo il blocco scelto. In alto c'è sempre scritto cosa fa il blocco e cosa premere.

| Blocco | Cosa fa |
|---|---|
| **ATTACCO** | La mossa dell'eroe, con un tasto da premere al momento giusto (un anello si stringe e il tasto lampeggia): **Mattia** corre e tira un pugno, e se premi quando il pugno arriva aggiunge un montante (ma **non toccare gli spinosi**: si punge); **Giuseppe** spara quando il mirino si chiude sul bersaglio (perfetto: un secondo colpo); **Francesco** lancia la moneta d'oro, che al momento giusto esplode in banconote anche sugli altri avversari; **Andrea S.** con la mazza totem fa un **fuoricampo** che spedisce il nemico addosso a un altro; **Paolo** calcia il pallone e lo ricalcia ogni volta che gli torna (fino a 4 tiri); **Andrea G.** frusta con la coda e, al momento giusto, afferra il nemico e lo sbatte a terra |
| **MARTELLO** | L'eroe corre dal nemico e alza il martello, che trema: premi **quando lampeggia** (troppo presto o troppo tardi: un colpo debole). Colpisce forte, ma **non arriva a chi vola** |
| **OGGETTI** | Specialità siciliane: **arancino** (+20 PV), **cannolo** (+45 PV), **granita al limone** (+8 PA), **caffè** (+20 PA), **cassata** (rimette in piedi un eroe KO con metà PV). Con due eroi si sceglie a chi darli |
| **SPECIALE** | La mossa speciale dell'eroe, per PA: **Mattia** diventa **Super Saiyan**, 5 pugni a ritmo e poi più forte per 3 turni (6 PA); gli **scagnozzi** di Giuseppe sparano 6 colpi, uno per ogni anello (7 PA); il **tocco di Re Mida** di Francesco fa piovere monete su tutti, 3 volte (6 PA); il **totem di fuoco** di Andrea S.: tieni premuto e lascia quando la barra è nel rosso, più palle di fuoco (7 PA); il **super tiro** di Paolo: premi più volte che puoi e il pallone gigante travolge tutti (6 PA); il **secchiello di pollo** di Andrea G.: 5 cosce piovono sui nemici, premi quando atterrano (6 PA) |
| **COMBINATO** | Con due eroi, costa PA a tutti e due: l'**arancino gigante** (se lo passano calciandolo contro il nemico: preme chi lo riceve, quando gli arriva, fino a 10 colpi; 4+4 PA), il **lancio dell'amico** (uno lancia l'altro sul nemico, preme chi atterra, a turno; 5+5 PA) e l'**Ape calessino** (salgono sull'Ape: premete **A e B alternati** più veloci che potete, poi l'Ape travolge tutti; 8+8 PA) |
| **FUGA** | Si scappa dalla battaglia (niente esperienza) |

Una pressione perfetta fa **ECCELLENTE!**, una buona **BENE!**, una sbagliata **MANCATO**.

**Il turno degli avversari: schivare e contrattaccare.** Prima di attaccare l'avversario fa vedere su chi va (il
tasto dell'eroe compare sopra la sua testa). Ogni eroe **salta con il suo tasto** (A il primo, B il secondo) e il
tasto **C** fa partire il **martello** dell'eroe attaccato. Cosa fare dipende dall'attacco:
- **carica** e **carica a sorpresa** (si ferma e riparte): salta; saltandoci sopra lo **schiacci** e gli fai male
  (ma non sui ricci e sui cactus!). Chi è alto, come il Re Cinghialone, è meglio prenderlo col martello;
- **colpo** e **raffica**: salta ogni colpo basso (a volte due arrivano vicini e basta un salto);
- **balzo**, **lancio**, **picchiata** e **pioggia**: quello che arriva dall'alto si ribatte col **martello**, e un
  colpo ribattuto torna indietro e colpisce chi l'ha tirato;
- **terremoto**: un'onda corre per terra verso **entrambi** gli eroi, ognuno salta col suo tasto;
- **boomerang**: salta quando passa e di nuovo quando torna, da dietro.
Ogni attacco si può evitare del tutto, e ignorarlo fa male (il test `rpg` lo verifica attacco per attacco).

**Livelli.** Vincendo gli eroi prendono **esperienza** (gli eroi KO la metà) e **salgono di livello** (fino al 30):
più PV, PA, potenza, difesa e velocità. Il livello resta salvato e vale solo per il combattimento RPG; gli
avversari crescono con il livello della squadra. Il tasto di pausa (o indietro) permette di arrendersi.

## Storia RPG: Il Segnale del Tempo
Al titolo: **STORIA RPG** (il pulsante verde in mezzo), poi **NUOVA AVVENTURA** o **CONTINUA**. È un gioco di ruolo
d'avventura nello stile dei giochi di ruolo "a coppia" con i comandi a tempo: si viaggia tra **due epoche** (il 2012
e il 2026), si gioca con le **versioni piccole** di Mattia e Giuseppe, si entra **dentro un gigante** e lo si guida da
fuori. La storia, i personaggi, i posti, i nemici e la musica sono originali (scritti e composti per Uniparty), il
modo di giocare è quello del genere.

| | |
|---|---|
| ![Il titolo](docs/screenshots/segnale_titolo.png) | ![Il Trasformatore di Fourier Temporale va storto](docs/screenshots/segnale_prologo.png) |
| ![I piccoli Mattia e Giuseppe in spalla](docs/screenshots/segnale_piccoli.png) | ![I piccoli da soli](docs/screenshots/segnale_piccoli_soli.png) |
| ![Il paese nel 2012](docs/screenshots/segnale_paese2012.png) | ![Lo stesso paese nel 2026, sotto la neve](docs/screenshots/segnale_paese2026.png) |
| ![Il viaggio nel tempo](docs/screenshots/segnale_viaggio.png) | ![Una battaglia in quattro](docs/screenshots/segnale_battaglia.png) |
| ![Dentro Andrea: il cervello](docs/screenshots/segnale_dentro_andrea.png) | ![Andrea Gigante](docs/screenshots/segnale_andrea_gigante.png) |
| ![Battaglia gigante contro la Trivella Brumante](docs/screenshots/segnale_battaglia_gigante.png) | ![Il Bosco Sonnolento](docs/screenshots/segnale_bosco.png) |
| ![L'Etna ghiacciato del 2026](docs/screenshots/segnale_etna2026.png) | ![La Nave Madre](docs/screenshots/segnale_nave.png) |
| ![Unipa conquistata, nel 2012](docs/screenshots/segnale_unipa_conquistata.png) | ![La Regina Bruma](docs/screenshots/segnale_regina.png) |
| ![Rumore Bianco, l'ultima battaglia](docs/screenshots/segnale_rumore_bianco.png) | ![Il piccolo Francesco e le figurine](docs/screenshots/segnale_dialogo.png) |

**La storia.** *Palermo, 2026.* Alla festa della matricola il **Prof. Garbo** presenta il **Trasformatore di Fourier
Temporale**: trasforma un segnale... in un varco nel tempo. Lo manovra il suo assistente, il **Dott. Rumore**, ma la
manopola finisce su "massimo": dal varco escono i **Brumanti**, alieni fatti di nebbia e brina, Rumore sparisce nella
nebbia (rapito, sembra) e il segnale finisce nel **2012**. Da quel momento il presente cambia: arriva il freddo, la
nebbia copre tutto, la gente dimentica l'estate. Mattia e Giuseppe passano nel varco con **Bip**, il drone del
laboratorio (parla solo in bip, ma si capisce tutto), e arrivano a Capo d'Orlando nel 2012, dove incontrano **sé stessi
da piccoli**: il piccolo Mattia con il martello giocattolo e il piccolo Giuseppe con la fionda, che da lì viaggiano con
loro, in spalla.

| Capitolo | Posti (anno) | Cosa succede | Boss |
|---|---|---|---|
| Prologo | Il cortile, i corridoi e il laboratorio di Unipa (2026) | la macchina va storta, il martello, la macchina del tempo | due Brumini |
| 1 | Il faro, la spiaggia, il lido di Nonna Pina, il paese, il molo (2012); il faro e il paese sotto la neve (2026) | i piccoli; un seme piantato nel 2012 è un albero-ponte nel 2026; il phon del Prof. Garbo | il Generale Grandine |
| 2 | Il Bosco Sonnolento dei Nebrodi (2012); dentro Andrea: polmoni, cervello, braccio, stomaco | il piccolo Paolo rapito in un bozzolo; Andrea Sapienza diventa **Andrea Gigante** e vi inspira | il Mago Sbadiglio, il Re dei Germi, la **Trivella Brumante** (battaglia gigante) |
| 3 | Le pendici dell'Etna (2012 e 2026, ghiacciato), il cratere | il fiume di lava che nel 2026 è ghiaccio; **il colpo di scena** | il Capitano Nevischio, il **Golem di Brina** (gigante) |
| 4 | La Nave Madre: l'hangar, le celle, il ponte | salvare i piccoli e il giovane Garbo; il Cristallo del Silenzio | la Regina Bruma |
| Finale | Unipa nel 2012, conquistata: il cortile, i corridoi, il magazzino (gli stessi posti dell'inizio, cupi e pieni di mostri) | | il **Castello di Nebbia** (gigante), il Dott. Rumore, **Rumore Bianco** |

(Il colpo di scena non lo scrivo qui.)

**Sulla mappa** (vista dall'alto, Mattia davanti e Giuseppe dietro, i piccoli sulle spalle):
- **levetta**: camminare. **A**: salta Mattia. **B**: salta Giuseppe. Ognuno salta col suo tasto: per passare un
  ruscello saltano tutti e due (se Giuseppe resta sul bordo, premi B). **A** davanti a qualcuno: parla.
- **le azioni** (riquadro in alto a sinistra): **S** (o tocca il riquadro) cambia azione, **C** la usa:
  - **martello**: rompe i massi crepati, aziona le leve (e i nervi, dentro Andrea), colpisce i nemici prima della battaglia;
  - **saltone**: Giuseppe sale sulle spalle di Mattia e salta altissimo: fossi larghi due, steccati, blocchi viola;
  - **soffio caldo**: il phon (modificato) del Prof. Garbo: **scioglie il ghiaccio**, **spazza via la nebbia**, libera
    gli interruttori chiusi nel ghiaccio e stordisce i Brumanti;
  - **piccoli**: i piccoli scendono e vanno da soli (si comandano come i grandi). Passano nei **cunicoli** dove i
    grandi non entrano e col **martellino** azionano le leve (i massi però sono troppo duri per un martello
    giocattolo). Si riuniscono tornando dai grandi o con l'azione **riunitevi**.
- **i varchi nel tempo** (gli anelli di luce, e i cerchi di luce per terra: basta camminarci sopra) portano nello stesso posto nell'altra epoca: quello che fate nel 2012
  resta nel 2026 (un seme piantato vicino al canale è un carrubo enorme i cui rami fanno da ponte), e certe strade
  chiuse in un'epoca sono aperte nell'altra (la lava del 2012, nel 2026, è ghiacciata e ci si cammina sopra).
  L'anno in cui siete è scritto in alto a destra.
- **Andrea Gigante**: dentro di lui si colpiscono i nervi del **cervello** (cammina), del **braccio** (dà pugni) e si
  sconfigge il Re dei Germi nello **stomaco** (sputa il fuoco del totem). Fuori lo guidate voi, grande come una casa:
  **A** pugno (spacca i massi), **B** fuoco (scioglie il ghiaccio), **S** torna dentro. Dal posto di guida nel
  cervello si torna fuori.
- **l'obiettivo**: cosa fare adesso e dove andare compare per qualche secondo in alto ogni volta che si entra in un
  posto, ed è sempre scritto nel menu di pausa (SQUADRA).
- **blocchi "?"**: si colpiscono saltandoci sotto; i **blocchi viola "!"** ci arriva solo il saltone. Il **libretto
  universitario rosso** è il punto di salvataggio. **Pausa**: la squadra, gli oggetti, i vestiti, il titolo.
- **i nemici si vedono** e vengono verso di voi: toccarli fa iniziare la battaglia; saltarci sopra o colpirli col
  martello dà un colpo gratis, e un nemico stordito dal soffio caldo salta il primo turno.

**In battaglia** si combatte come nel [combattimento RPG](#combattimento-rpg-a-turni), con la scena vista da vicino
e i **blocchi che girano in 3D** sopra la testa. Quando i piccoli sono con voi si combatte **in quattro**: **A** Mattia,
**B** Giuseppe, **C** il piccolo Mattia (martello giocattolo), **S** il piccolo Giuseppe (fionda), ognuno con il suo
blocco rosa e le sue mosse; in difesa i grandi saltano e i piccoli salgono sulla testa e danno la martellata. Le
**battaglie giganti** sono Andrea Gigante contro un gigante dei Brumanti: pugno gigante, mazzata, speciale e **"da
dentro"** (premete A e B alternati: Mattia e Giuseppe lo curano da dentro); in difesa **A** pugno, **B** si abbassa.
PV e PA restano da una battaglia all'altra; dai boss non si scappa. Se perdete: **riprova la battaglia** (riposati,
con PV e PA al massimo), **dall'ultimo salvataggio** o il titolo.

**Missioni secondarie**
- **Le figurine del piccolo Francesco**: sei figurine volate via, sparse tra il 2012 e il 2026 (e anche più in là).
  Nel 2026 il Francesco grande vi racconterà di un album mai finito...
- **Il gelato di Nonna Pina**: la Nonna del 2026 vorrebbe assaggiare di nuovo i gelsi neri; l'albero c'era solo nel 2012.
- **Il pallone del piccolo Paolo**, perso nel bosco in un angolo dove passano solo i piccoli.
- **La sfida del bidello** nei corridoi di Unipa (tre round, dopo il capitolo 3).
- **I cinque cristalli del tempo**, nascosti ovunque: aprono un varco segreto nel laboratorio, con un boss facoltativo.
- Dopo il finale, nel cortile, il varco per il 2026 resta aperto per finire quello che manca.

**La musica** è nuova e scritta per questa storia, con un sintetizzatore più ricco (eco, strumenti diversi, una
seconda melodia): il tema del titolo e del tempo, Unipa al sole, l'estate sulla spiaggia, il presente ghiacciato, la
ninna nanna del bosco sognante, la passeggiata sulle colline, la montagna di fuoco, il funk dentro Andrea, la marcia di
Andrea Gigante, la battaglia, la battaglia gigante, gli alieni della nave, Unipa conquistata (il tema di Unipa in
minore), la battaglia del cattivo, un momento triste e la battaglia finale (con il tema principale).

La storia (stanze, epoche, persone, nemici, negozi e dialoghi) sta in `tools/genquest.py`, che controlla anche che
ogni stanza si possa attraversare con le azioni che si hanno a quel punto (anche i cunicoli dei piccoli e i passi
di Andrea Gigante), e scrive `levels/quest.txt` e `QuestSrc.java`. Il test `quest` gioca tutta la storia, missioni
secondarie comprese, con il bot nelle battaglie.

## La storia in due (Wi-Fi)
Al titolo, **STORIA** chiede come vuoi giocare: **DA SOLO** (tutto come sempre) oppure **IN DUE**, ognuno dal suo
telefono. Come per la battaglia basta la **stessa Wi-Fi** o l'**hotspot** di uno dei due; non serve internet.

1. Sul primo telefono: **IN DUE: CREA LA PARTITA**, scegli il personaggio. Compare l'**indirizzo del telefono**.
2. Sull'altro: **IN DUE: UNISCITI**, scegli il personaggio; la partita compare da sola (o inserisci l'indirizzo).
3. Quando l'amico è connesso, chi ha creato la partita tocca **ALLA MAPPA** e sceglie i livelli dalla **sua mappa**:
   ogni livello scelto parte su entrambi i telefoni. L'amico, tra un livello e l'altro, aspetta la scelta.

| Come vuoi giocare | La mappa di chi ha creato la partita |
|---|---|
| ![Storia in due](docs/screenshots/storia_in_due.png) | ![Mappa in due](docs/screenshots/storia_in_due_mappa.png) |

**Regole in due**
- **Nemici e boss sono più resistenti**: i nemici hanno circa una volta e mezza i punti vita (quelli che morivano
  con un colpo ne vogliono due), i boss **il 70% di vita in più**.
- Ognuno vede il **suo** personaggio al centro dello schermo; l'altro ha la scritta **AMICO**, e se è fuori schermo
  una bolla col suo viso sul bordo indica dov'è. In alto a destra ci sono i suoi cuori.
- Se cadi, **torni dopo un paio di secondi accanto all'amico** (quando lui tocca terra). Se cadete **tutti e due**, il
  livello ricomincia dal checkpoint. In due non si perdono vite.
- Il primo che arriva alla bandiera (o al trofeo del boss) chiude il livello per tutti e due; il livello risulta
  superato **nei salvataggi di entrambi**, con monete e gemme. Ognuno usa i potenziamenti comprati nel suo negozio.
- Nei castelli, il primo che entra nell'arena del boss chiude il cancello e porta dentro anche l'amico.
- La pausa chiede se vuoi **uscire dal livello**: l'amico continua da solo. Anche se la connessione cade, chi resta
  continua il livello da solo.
- Servono **la stessa versione del gioco** su entrambi i telefoni (versioni diverse non si collegano: per esempio la 2.7 non si collega con la 2.6; la 2.8 e la 2.9 invece si
  collegano con la 2.7, perché combattimento RPG e storia RPG si giocano su un telefono solo e il resto non è cambiato).

Come funziona: come la battaglia in Wi-Fi, i telefoni si mandano solo i tasti e ognuno simula lo stesso livello
(il motore della storia non dipende più dallo schermo del telefono: i nemici si svegliano vicino a uno dei due
eroi, le piogge di sassi dei boss cadono in una "vista" uguale per tutti e due).

## Struttura del progetto
```
app/AndroidManifest.xml
app/src/it/pixelquest/core/   motore di gioco in Java puro (nessuna dipendenza Android)
    Game, WorldMap, Level, Player, Ents (nemici/oggetti), Bosses, Hero, HeroArt (pixel art dei personaggi),
    Uni/UniBosses/UniArt (nemici, gusci, boss e grafica dei mondi di Unipa),
    TownArt (sfondi delle quattro città: Capo d'Orlando, Paceco, Barcellona P.G., Naso),
    Battle/Cpu/BattleMenu (modalità battaglia: regole e arene, avversari controllati dal telefono, schermate),
    ArenaArt (sfondi delle arene dell'Etna, della Scala dei Turchi, della Valle dei Templi, di Cerere e del Festino),
    Net (Wi-Fi: ricerca della partita, connessione, scambio dei tasti, per battaglia e storia in due),
    Rewind (salva e rimette lo stato della partita: previsione e rollback del gioco in Wi-Fi), Rng (numeri casuali),
    CoopMenu (schermate della storia in due),
    Rpg/RpgFoe/RpgArt/RpgMenu (il combattimento RPG a turni: turni, blocchi, attacchi a tempo, schivate,
    gli avversari, il martello, gli oggetti, l'Ape, le schermate prima della battaglia),
    Quest/QuestData/QuestArt/QuestSrc (la storia RPG: la mappa vista dall'alto, i due eroi, le azioni, i dialoghi,
    i negozi, il salvataggio, i livelli; i dati generati da tools/genquest.py),
    Trapani/TrapaniArt (il mondo speciale di Andrea Giorgio: ganci e sbarre per la coda, gabbiani, granchi,
    galline, Re Tonno e la Gallina Gigante; gli sfondi di Trapani, di Erice e del KFC),
    Art/Theme (grafica procedurale), Gfx/Font (renderer software), Audio/Sfx/Music (sintetizzatore chiptune)
app/src/it/pixelquest/game/   parte Android: MainActivity, GameView (SurfaceView, touch, AudioTrack)
web/                          versione web: WebMain (TeaVM), la pagina index.html, Net finto senza rete
docs/gioca/index.html         la versione web pronta (un solo file), pubblicabile con GitHub Pages
levels/levels.txt             i livelli in formato testo (convertiti in Levels.java da tools/genlevels.py)
desktop/                      strumenti di test: simulatore headless con screenshot, bot che verifica i livelli
tools/                        apkbuild.py (manifest binario + resources.arsc), ApkSign.java (firma v2)
```

Tutta la grafica è disegnata in un framebuffer a bassa risoluzione (altezza 224 px) e scalata con
nearest-neighbour, quindi i pixel restano nitidi su ogni schermo. La musica e gli effetti sono sintetizzati
al volo (nessun file audio).

## Compilare
Serve solo **JDK 17+**, **python3** e **curl** (non serve l'Android SDK né Gradle):
```bash
./build.sh            # -> release/Uniparty.apk
```
Lo script scarica (una volta, con verifica SHA-256) da Maven Central: `android-all` di Robolectric (API 34)
per compilare, `dalvik-dx` per generare il `classes.dex` e `apksig` per la firma APK v2.

La versione web (iPhone):
```bash
./build-web.sh        # -> docs/gioca/index.html (un solo file con dentro tutto)
```
Usa TeaVM 0.17 (scaricato una volta da Maven Central, con verifica SHA-256) per tradurre in JavaScript il
motore del gioco (`app/src/it/pixelquest/core`) più lo strato per il browser (`web/src`: schermo, tocchi,
tastiera, audio, salvataggi). Al posto del collegamento Wi-Fi usa `web/stub/Net.java`, che dice che il gioco in
due c'è solo su Android. La pagina è `web/index.html`.

### Test sul computer
```bash
# screenshot dei menu e dei livelli, test delle mosse, bot di completabilità, fuzzing
javac -d /tmp/pq app/src/it/pixelquest/core/*.java desktop/src/it/pixelquest/core/*.java desktop/src/it/pixelquest/desktop/*.java
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots screens
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots bot      # verifica che ogni livello sia completabile
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots fuzz 4000
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots controls  # test di reattività dei comandi touch
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots lan 0.2 3 # due partite complete in Wi-Fi su localhost, 20% di pacchetti persi
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots smooth 0.1 150 30 # fluidità in tempo reale su una rete lenta: vecchio vs nuovo
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots rewind    # tornare indietro e rigiocare non lascia tracce
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots kame      # Mattia Super Saiyan: pugni, salti, velocità, doppio salto, durata
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots grab      # la presa con la coda in battaglia: pugni, lancio, liberarsi
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots tail      # la coda di Andrea Giorgio, il bivio sulla mappa, gli sfondi
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots secret    # i tesori segreti: Andrea Giorgio ci arriva, gli altri no
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots rpg       # combattimento RPG: schermate, ogni attacco evitabile, 216 battaglie del bot
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots quest     # storia RPG dall'inizio alla fine col bot, i salti veri, il salvataggio, schermate
python3 tools/genquest.py                                       # rigenera la storia RPG e controlla che ogni stanza si possa attraversare
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots coop 0.2  # storia in due su localhost: livelli, boss, cadute, uscite
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots arenas    # screenshot delle arene nuove (anche durante eruzioni e vento)
```
Il bot esplora ogni livello con la vera fisica del gioco (corse, salti, wall jump, tripli salti, piattaforme, molle,
blocchi A/B a tempo) e verifica che si possa arrivare al traguardo e prendere le gemme, anche con i personaggi che
saltano meno (Mattia) e corrono più piano (Andrea). Non dice niente sulla difficoltà: quella va provata a mano.
```bash
java -DbotFrom=16 -DbotHero=3 -DbotHeroes=5 -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots bot   # Unipa con Andrea
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots maptest   # la mappa avanza di un nodo a ogni pressione
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots cash      # banconote di Francesco contro il pallone di Paolo
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots battle 7 3 # battaglie CPU contro CPU su tutte le arene
java -cp /tmp/pq it.pixelquest.desktop.Sim /tmp/shots recovery  # i CPU sbalzati fuori rientrano sull'arena
```
