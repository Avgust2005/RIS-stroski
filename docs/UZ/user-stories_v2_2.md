# Uporabniške zgodbe – 2. iteracija (`user-stories_v2_2.md`)

---

## UZ-6: Upravljanje ponavljajočih se stroškov (Naročnin)

**Opis uporabniške zgodbe:**
Kot uporabnik aplikacije za spremljanje stroškov želim ustvariti predloge za ponavljajoče se stroške (npr. najemnina, naročnine, telefon) in sprožiti samodejno beleženje zapadlih ponovitev, da mi rednih mesečnih ali tedenskih izdatkov ni treba vsakič znova ročno vnašati.

**Odgovorni član skupine:** Rok Avguštinčič (GitHub: `@Avgust2005`)

**Ocenjena zahtevnost naloge:** 4 / 5

**Povezava do GitHub Issue:** https://github.com/Avgust2005/RIS-stroski/issues/26

---

### Sprejemni kriteriji

**SK-1: Ustvarjanje novega ponavljajočega se stroška**
- **Given:** Uporabnik ima odprt zavihek »Ponavljajoči stroški (Naročnine)«.
- **When:** Vnese naziv »Najemnina«, znesek `350,00 €`, kategorijo »Stanovanje«, pogostost »Mesečno« in datum naslednjega plačila `2026-12-01` ter klikne »Dodaj naročnino«.
- **Then:** Sistem shrani predlogo ponavljajočega se stroška, jo prikaže v seznamu naročnin s statusom »Aktivna« in počisti vnosna polja obrazca.

**SK-2: Samodejno generiranje zapadlih stroškov**
- **Given:** V sistemu obstaja aktivna mesečna naročnina »Spotify« (`10,99 €`) z datumom naslednjega plačila `2026-11-28`, današnji datum pa je `2026-12-01`.
- **When:** Uporabnik odpre aplikacijo ali klikne gumb »Preveri in zabeleži zapadle«.
- **Then:** Sistem samodejno doda nov zapis »Spotify (naročnina)« z zneskom `10,99 €` in datumom `2026-11-28` v glavno tabelo stroškov, datum naslednjega plačila pri naročnini pa premakne naprej za en mesec na `2026-12-28`.

**SK-3: Začasna zaustavitev (pavziranje) naročnine**
- **Given:** V seznamu obstaja aktivna naročnina »Fitnes« z zapadlim datumom plačila.
- **When:** Uporabnik klikne gumb »Pavziraj«, nato pa sproži preverjanje zapadlih stroškov.
- **Then:** Status naročnine se spremeni v »Pavzirana«, ob preverjanju pa se nov strošek ne zapiše v glavno evidenco stroškov, dokler uporabnik naročnine ponovno ne aktivira.

**SK-4: Brisanje ponavljajočega se stroška brez vpliva na preteklost**
- **Given:** Uporabnik ima naročnino »Netflix«, na podlagi katere so bili v preteklih mesecih že ustvarjeni zapisi v glavni tabeli stroškov.
- **When:** Uporabnik izbriše naročnino »Netflix« iz seznama ponavljajočih se stroškov.
- **Then:** Predloga naročnine se trajno odstrani iz seznama naročnin, vsi že ustvarjeni pretekli zapisi v glavni tabeli stroškov pa ostanejo ohranjeni.

**SK-5: Scenarij neveljavnega vnosa**
- **Given:** Uporabnik ima odprt obrazec za dodajanje ponavljajočega se stroška.
- **When:** Poskusi shraniti naročnino z zneskom `0` ali negativnim zneskom (`-15`) oziroma brez izbranega datuma naslednjega plačila.
- **Then:** Sistem shranjevanje zavrne, ne ustvari novega zapisa v bazi in prikaže opozorilo, da morajo biti izpolnjena vsa polja z veljavnim pozitivnim zneskom.

---

### Podrobnosti implementacije

V podatkovno bazo PostgreSQL bomo dodali novo tabelo `ponavljajoci_stroski` (entiteta `PonavljajociStrosek`), ki bo hranila podatke o ponavljajočih se izdatkih: `id`, `naziv`, `znesek`, `kategorija`, `pogostost` (`TEDENSKO` ali `MESECNO`), `naslednji_datum` ter zastavico `aktiven`.

V zalednem sistemu (Spring Boot) bomo vzpostavili tristopenjsko arhitekturo (`PonavljajociStrosekController`, `PonavljajociStrosekService`, `PonavljajociStrosekRepository`). Osrednja poslovna logika bo v metodi `obdelajZapadleStroske()`, ki bo poiskala vse aktivne zapise z datumom naslednjega plačila, ki je manjši ali enak trenutnemu datumu (`naslednjiDatum <= LocalDate.now()`). Za vsak zapadel cikel bo sistem ustvaril nov zapis v glavni tabeli `stroski` (s pripisom `"(naročnina)"` k nazivu) in datum naslednjega plačila premaknil naprej za en teden (`plusWeeks(1)`) ali en mesec (`plusMonths(1)`). Komunikacija z obličjem bo potekala prek REST končnih točk:
- `GET /api/ponavljajoci-stroski` (pridobivanje vseh naročnin)
- `POST /api/ponavljajoci-stroski` (dodajanje nove naročnine z validacijo zneska)
- `PATCH /api/ponavljajoci-stroski/{id}/status` (preklop med aktivnim in pavziranim stanjem)
- `DELETE /api/ponavljajoci-stroski/{id}` (brisanje predloge)
- `POST /api/ponavljajoci-stroski/generiraj` (obdelava in zapis zapadlih ponovitev)

V uporabniškem vmesniku (React) bomo dodali preklopni zavihek »Ponavljajoči stroški (Naročnine)« v komponenti `PonavljajociStroski.jsx`, ki bo uporabniku omogočal dodajanje novih predlog, pregled stanja ter pavziranje ali brisanje obstoječih naročnin. Ob prvem nalaganju aplikacije (`useEffect` v `App.jsx`) se bo samodejno sprožil zahtevek za preverjanje zapadlih naročnin in osvežitev glavne tabele stroškov.