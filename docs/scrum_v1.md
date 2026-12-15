# Vaja 10 – Planiranje razvoja po Scrumu

## Uporabniška zgodba

Kot uporabnik želim pregledovati statistične analize svoje porabe za različna časovna obdobja ter primerjati porabo med kategorijami in meseci, da lahko prepoznam svoje finančne navade.


## Cilj sprinta in obseg

Uporabnik lahko izbere začetni in končni mesec ter pregleda skupno porabo, porabo po mesecih in porabo po kategorijah.

Obdobje vključuje začetni in končni mesec, lahko sega čez novo leto in obsega od 1 do največ 12 mesecev. Upoštevamo vse kategorije in obstoječe stroške v izbranem obdobju. Zneski so prikazani v evrih na dve decimalni mesti. Obstoječi pregled statistike za posamezen mesec ostane dostopen.


## Sprejemni kriteriji

### SK-1: Primerjava porabe po mesecih
- **Given:** Novembra 2026 sta zabeležena stroška 100 € in 50 €, decembra 2026 strošek 80 €, januarja 2027 pa ni stroškov.
- **When:** Uporabnik izbere obdobje od novembra 2026 do januarja 2027 in potrdi prikaz.
- **Then:** Aplikacija prikaže mesece po časovnem vrstnem redu s porabo 150 €, 80 € in 0 €. Skupna poraba obdobja znaša 230 €.

### SK-2: Primerjava porabe po kategorijah
- **Given:** V izbranem obdobju sta v kategoriji Hrana stroška 100 € in 80 €, v kategoriji Prevoz pa strošek 50 €. Zunaj obdobja je še strošek za Hrano 40 €.
- **When:** Uporabnik prikaže statistiko tega obdobja.
- **Then:** Aplikacija prikaže porabo 180 € za Hrano in 50 € za Prevoz. Stroška zunaj obdobja ne upošteva.

### SK-3: Obdobje brez stroškov
- **Given:** V izbranem obdobju ni stroškov.
- **When:** Uporabnik potrdi prikaz.
- **Then:** Aplikacija prikaže obvestilo, da za obdobje ni stroškov, in skupno porabo 0 €.

### SK-4: Napačen vrstni red mesecev
- **Given:** Uporabnik je za začetni mesec izbral december 2026, za končnega pa november 2026.
- **When:** Poskusi prikazati statistiko.
- **Then:** Aplikacija prikaže opozorilo, da začetni mesec ne sme biti za končnim. Izračuna za takšno obdobje ne izvede.

### SK-5: Manjkajoče obdobje
- **Given:** Začetni ali končni mesec ni izbran.
- **When:** Uporabnik poskusi prikazati statistiko.
- **Then:** Aplikacija zahteva izbiro obeh mesecev.

### SK-6: Predolgo obdobje
- **Given:** Uporabnik izbere obdobje od januarja 2026 do januarja 2027, kar vključuje 13 mesecev.
- **When:** Poskusi prikazati statistiko.
- **Then:** Aplikacija prikaže opozorilo, da lahko izbere največ 12 mesecev.

### SK-7: Napaka pri pridobivanju podatkov
- **Given:** Zaledje ni dosegljivo ali vrne napako.
- **When:** Uporabnik poskusi prikazati statistiko.
- **Then:** Aplikacija prikaže sporočilo o neuspešnem pridobivanju podatkov. Prejšnjih rezultatov ne prikazuje kot rezultate novo izbranega obdobja.


## Naloge, odgovornosti in ocene

| Naloga | Odgovorni član | Ocena | Okvirni čas | GitHub Issue |
|---|---|---:|---:|---|
| N-1: Izračun statistike za obdobje | Vid (@vidkovac) | 5 SP | 35 min | [#32](https://github.com/Avgust2005/RIS-stroski/issues/32) |
| N-2: API in preverjanje obdobja | Rok (@Avgust2005) | 3 SP | 20 min | [#35](https://github.com/Avgust2005/RIS-stroski/issues/35) |
| N-3: Izbira obdobja in prikaz statistike | Mark (@Mark7832) | 5 SP | 35 min | [#34](https://github.com/Avgust2005/RIS-stroski/issues/34) |
| N-4: Obvestila in obravnava napak | Mark (@Mark7832) | 3 SP | 20 min | [#36](https://github.com/Avgust2005/RIS-stroski/issues/36) |
| N-5: Unit testi zaledja | Rok (@Avgust2005) | 3 SP | 25 min | [#37](https://github.com/Avgust2005/RIS-stroski/issues/37) |
| N-6: Dokumentacija in skupni preizkus | Vid (@vidkovac), preizkus vsi člani | 2 SP | 20 min | [#33](https://github.com/Avgust2005/RIS-stroski/issues/33) |


## Podrobnosti implementacije

V zaledju bomo iz obstoječe podatkovne baze pridobili stroške od prvega dne začetnega meseca do zadnjega dne končnega meseca. Izračunali bomo skupno porabo ter porabo po mesecih in kategorijah. V rezultat bomo vključili tudi mesece brez stroškov, pri katerih bo poraba znašala 0 €. Upoštevali bomo tudi obdobja, ki segajo čez novo leto.

Pred izračunom bomo preverili, ali sta oba meseca vnesena in pravilno zapisana, ali je začetni mesec pred končnim oziroma enak njemu ter ali obdobje obsega največ 12 mesecev. Neveljavne vnose bomo zavrnili in uporabniku prikazali ustrezno opozorilo.

Uporabniški vmesnik bomo povezali z zaledjem prek zahteve GET. Zaledje bo vrnilo izbrano obdobje, skupni znesek in seznama porabe po mesecih ter kategorijah. Meseci bodo urejeni po časovnem vrstnem redu, kategorije pa po imenu.

V uporabniški vmesnik bomo dodali izbiro začetnega in končnega meseca ter gumb za prikaz statistike. Rezultate bomo prikazali s skupnim zneskom in dvema grafoma, pri čemer bomo uporabili obstoječo knjižnico za grafe. Zneski bodo prikazani v evrih na dve decimalni mesti. Za obdobje brez stroškov bomo prikazali obvestilo. Ob napaki pri pridobivanju podatkov bomo odstranili prejšnje rezultate in prikazali sporočilo o napaki.

API in testi bodo uporabljali pripravljene izračune, uporabniški vmesnik pa podatke iz API-ja. Pravilnost izračunov in obravnavanje neveljavnih vnosov bomo preverili z unit testi. Ko bodo deli povezani, bomo skupaj preverili še vse sprejemne kriterije. Za nadgradnjo bomo uporabili obstoječe podatke, brez dodajanja novih tabel.

## Ročna ocena specifikacije po EPIC

Izbrani dimenziji: **Precise (P)** in **Compartmentalized (C)**.

Lestvica: 1 – sploh se ne strinjam, 2 – ne strinjam se, 3 – niti se strinjam niti se ne strinjam, 4 – strinjam se, 5 – popolnoma se strinjam.

| Kriterij P | Kaj preverimo | Ocena 1–5 | Kratka utemeljitev |
|---|---|---|---|
| P1.1 | Predpostavke in odvisnosti so izrecno navedene. | 5 | V cilju in podrobnostih implementacije je navedeno, da uporabljamo obstoječo podatkovno bazo, knjižnice ter da se API in UI opirata na pripravljene izračune. |
| P1.2 | Omejitve in meje obsega so jasno določene. | 5 | V cilju so meje natančno določene: od 1 do 12 mesecev, prikazom na 2 decimalni mesti,... |
| P1.3 | Odvisnosti in tveganja so povezani s konkretnimi zahtevami oziroma nalogami. | 3 | Opisali smo, kako so naloge med seboj povezane, vendar nismo navedli njihovih oznak (N-1 do N-6) in posebej opisali možnih tveganj. |
| P1.4 | Opisano je preverjanje odvisnosti in odziv, če ne delujejo ali niso izpolnjene. | 4 | V SK-7 je navedeno, da ko zaledje ni dosegljivo ali vrne napako prikaže sporočilo o napaki. |
| P2.1 | Zajete so funkcionalne zahteve in potrebe uporabnika v izbranem obsegu. | 5 | Sprejemni kriteriji SK-1, SK-2, SK-3 v celoti pokrivajo uporabniško zgodbo. |
| P2.2 | Opisano je obnašanje pri izjemah in napakah ter določeno, kaj je v obsegu rešitve. | 5 | Sprejemni kriteriji SK-4, SK-5, SK-6, SK-7 natančno opredeljujejo odzive aplikacije ob takih pogojih. |
| P2.3 | Zapisane so tehnične in obratovalne omejitve ter zahteve glede kakovosti. | 4 | Opredeljeno je zaokroževanje zneskov na dve decimalni mesti, uporaba GET, časovno urejanje mesecev in abecedno urejanje kategorij ter ohranitev vsebine baze. |
| P2.4 | Načrt izvedbe upošteva odvisnosti in način predaje rešitve. | 2 | Načrt je v obliki nalog in opredeljen je v podrobnostih implementacije. |
| P2.5 | Odprta vprašanja in manjkajoči deli specifikacije so označeni in spremljani. | 1 | Ni |

| Kriterij C | Kaj preverimo | Ocena 1–5 | Kratka utemeljitev |
|---|---|---|---|
| C1.1 | Zahteve opisujejo pričakovano obnašanje aplikacije. | 5 | Vsi sprejemni kriteriji so zapisani s perspektive uporabnika. |
| C1.2 | Zahteve aplikacije so ločene od organizacije projektnega dela. | 5 | Zahteve so opredeljene v cilju, obsegu in sprejemnih kriterijih, organizacija dela pa v nalogah, odgovornostih in ocenah. |
| C1.3 | Razvidno je, kako zahteve preidejo v implementacijo. | 4 | V podrobnostih implementacije je dokaj jasno zapisano kako se zahteve uresničijo. |
| C2.1 | Zapisane so tehnične osnove in obstoječi deli aplikacije. | 3 | navedena je baza ter knjižnice vendar ni navedenih konkretnih razredov in komponent. |
| C2.2 | Naloge in načrt izvedbe so jasno organizirani. | 5 | Tabela nalog jasno določa naloge, njihove člane, točkovno in časovno zahtevnost ter povezavo do agilne tabele. |
| C2.3 | Zahtevam lahko sledimo do nalog in delov implementacije. | 3 | Zahteve niso točno določene z nalogami. |
| C2.4 | Opisani so potrebni podatkovni modeli in njihove spremembe. | 3 | Navedene so obstoječe baze in knjižnice, niso pa navedeni konkretni podatkovni tipi. |


## GitHub projekt

**GitHub Projects tabla:** [Scrum – statistika porabe](https://github.com/users/Avgust2005/projects/1)