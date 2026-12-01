# Uporabniške zgodbe – nove funkcionalnosti

## UZ-4: Opozorilo ob preseženem mesečnem proračunu

**Uporabniška zgodba:**  
Kot uporabnik želim spremljati mesečno porabo in dobiti opozorilo, ko presežem proračun, da lahko prilagodim svojo nadaljnjo porabo.

**Odgovorni član:** Vid Kovač 
**Prioriteta:** Visoka
**Ocena zahtevnosti:** 3 / 5  
**GitHub Issue:** [UZ-4 – Issue #23](https://github.com/Avgust2005/RIS-stroski/issues/23)

### Sprejemni kriteriji

**SK-1: Poraba pod proračunom**

- **Given:** Za november 2026 je nastavljen proračun 500 €, poraba pa znaša 450 €.
- **When:** Uporabnik izbere november 2026.
- **Then:** Aplikacija prikaže proračun 500 €, porabo 450 € in preostanek 50 €. Opozorila ne prikaže.

**SK-2: Presežen proračun**

- **Given:** Uporabnik ima izbran november 2026, proračun znaša 500 €, poraba pa 490 €.
- **When:** Uporabnik doda novembrski strošek 20 €.
- **Then:** Strošek se shrani, poraba se posodobi na 510 € in aplikacija opozori, da je proračun presežen za 10 €.

**SK-3: Poraba je enaka proračunu**

- **Given:** Za november 2026 sta proračun in poraba oba 500 €.
- **When:** Uporabnik izbere november 2026.
- **Then:** Aplikacija prikaže preostanek 0 € in obvestilo, da je proračun v celoti porabljen. Ne prikaže opozorila o prekoračitvi.

**SK-4: Izračun za izbrano obdobje**

- **Given:** Za november 2026 je proračun 500 €, poraba v različnih kategorijah pa skupaj 510 €. Vneseni so tudi stroški za december 2026 in november 2025.
- **When:** Uporabnik izbere november 2026 in seznam stroškov filtrira po eni kategoriji.
- **Then:** Pregled proračuna še vedno prikaže porabo 510 € in prekoračitev 10 €. Upošteva vse kategorije, vendar samo stroške novembra 2026.

**SK-5: Urejanje in brisanje stroškov**

- **Given:** Za izbrani november 2026 je proračun 500 €, poraba pa 510 € in opozorilo je prikazano.
- **When:** Uporabnik zmanjša novembrski strošek za 20 € ali izbriše novembrski strošek 20 €.
- **Then:** Po uspešnem shranjevanju spremembe se poraba posodobi na 490 €, preostanek na 10 €, opozorilo pa izgine.

**SK-6: Sprememba proračuna**

- **Given:** Za izbrani november 2026 je proračun 500 €, poraba pa 510 € in opozorilo je prikazano.
- **When:** Uporabnik spremeni proračun na 600 € in ga shrani.
- **Then:** Po uspešnem shranjevanju aplikacija prikaže preostanek 90 € in odstrani opozorilo. Pred shranjevanjem opozorilo ostane.

**SK-7: Proračun ni nastavljen**

- **Given:** Za december 2026 proračun ni nastavljen, poraba pa znaša 100 €.
- **When:** Uporabnik izbere december 2026.
- **Then:** Aplikacija prikaže porabo 100 € in obvestilo, da proračun ni nastavljen. Preostanka in opozorila o prekoračitvi ne prikaže.

**SK-8: Napaka pri pridobivanju podatkov**

- **Given:** Zaledje ni dosegljivo.
- **When:** Aplikacija poskuša naložiti stanje proračuna.
- **Then:** Prikaže obvestilo, da podatkov ni mogoče naložiti. Pregleda porabe in preostanka ne prikaže.

### Podrobnosti implementacije

Uporabili bomo že shranjene proračune in stroške. V razredu "MesecniProracunService" bomo dodali izračun, ki sešteje stroške izbranega meseca in leta ter jih primerja s proračunom.

V zaledju bomo dodali zahtevo "GET /api/proracuni/{leto}/{mesec}/stanje", ki bo vrnila proračun, porabo in razliko med njima. Če proračun ni nastavljen, bo odgovor vseboval tudi ta podatek.

V komponenti "MesecniProracun.jsx" bomo pod obrazcem prikazali porabo in preostanek. Če bo poraba večja od proračuna, bomo prikazali opozorilo in znesek prekoračitve. Če bosta zneska enaka, bomo prikazali obvestilo, da je proračun v celoti porabljen.

Po uspešnem dodajanju, urejanju ali brisanju stroška ter spremembi proračuna bomo prikaz osvežili brez ponovnega nalaganja strani. Ob napaki pri nalaganju bomo prikazali obvestilo o napaki in skrili pregled porabe. Če proračun še ni nastavljen, bomo prikazali porabo in ustrezno obvestilo.