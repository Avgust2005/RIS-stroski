# Uporabniške zgodbe – 2. iteracija (`user-stories_v2_3.md`)

---

## UZ-5: Upravljanje kategorij stroškov

**Uporabniška zgodba:**  
Kot uporabnik želim upravljati seznam kategorij in pri vnosu stroška kategorijo izbrati s seznama, da so moji stroški razvrščeni enotno in da so filtriranje, statistika in izvoz pravilni.

**Odgovorni član:** Mark Karpov  
**Prioriteta:** Srednja  
**Ocena zahtevnosti:** 3 / 5  
**GitHub Issue:** [UZ-5 – Issue #28](https://github.com/Avgust2005/RIS-stroski/issues/28)

---

### Sprejemni kriteriji

**SK-1: Dodajanje kategorije**

- **Given:** Seznam kategorij vsebuje »Hrana« in »Prevoz«.
- **When:** Uporabnik vnese ime »Zabava« in klikne »Dodaj kategorijo«.
- **Then:** Kategorija »Zabava« se prikaže v seznamu kategorij in v spustnem meniju obrazca za vnos stroška.

**SK-2: Prazno ime kategorije**

- **Given:** Uporabnik ima odprto upravljanje kategorij.
- **When:** Poskusi dodati kategorijo s praznim imenom ali z imenom iz samih presledkov.
- **Then:** Aplikacija prikaže opozorilo »Ime kategorije je obvezno.« in nove kategorije ne doda.

**SK-3: Kategorija z enakim imenom že obstaja**

- **Given:** Seznam kategorij vsebuje »Hrana«.
- **When:** Uporabnik poskusi dodati kategorijo »hrana«.
- **Then:** Aplikacija prikaže opozorilo »Kategorija s tem imenom že obstaja.« in v seznamu ostane samo ena kategorija »Hrana«.
  
**SK-4: Preimenovanje kategorije**

- **Given:** Kategorija »Prevoz« je dodeljena dvema stroškoma.
- **When:** Uporabnik kategorijo preimenuje v »Transport« in potrdi spremembo.
- **Then:** V seznamu kategorij je prikazan »Transport«, oba stroška v tabeli imata kategorijo »Transport«.
  
**SK-5: Brisanje neuporabljene kategorije**

- **Given:** Kategorija »Zabava« ni dodeljena nobenemu strošku.
- **When:** Uporabnik klikne »Izbriši« pri kategoriji »Zabava«.
- **Then:** Kategorija izgine iz seznama kategorij in iz spustnega menija obrazca.
  
**SK-6: Brisanje kategorije, ki jo uporabljajo stroški**

- **Given:** Kategorijo »Hrana« uporabljajo 3 stroški.
- **When:** Uporabnik klikne »Izbriši« pri kategoriji »Hrana«.
- **Then:** Aplikacija prikaže opozorilo »Kategorije ni mogoče izbrisati, ker jo uporablja 3 stroškov.« in kategorija ostane v seznamu.
  
**SK-7: Izbira kategorije pri vnosu stroška**

- **Given:** Seznam kategorij vsebuje »Hrana« in »Prevoz«.
- **When:** Uporabnik dodaja nov strošek in kategorije ne izbere.
- **Then:** Strošek se ne shrani in aplikacija uporabnika opozori, da mora izbrati kategorijo. Kategorije ni mogoče vpisati ročno, samo izbrati s seznama.

---

### Podrobnosti implementacije

V zaledje bomo dodali entiteto `Kategorija` (id, ime) z unikatnim imenom, repozitorij `KategorijaRepository`, storitev `KategorijaService` in krmilnik `KategorijaController` z zahtevami GET, POST, PUT in DELETE na `/api/kategorije`.

`KategorijaService` bo pred shranjevanjem preveril, da ime ni prazno, ni daljše od 30 znakov in da kategorija z enakim imenom (ne glede na velike in male črke) še ne obstaja. Pri preimenovanju bo novo ime zapisal tudi vsem stroškom, ki imajo staro ime. Pri brisanju bo preštel stroške s to kategorijo; če jih je več kot nič, brisanje zavrne. Napake bo krmilnik vrnil kot odgovor s sporočilom (400 za neveljaven vnos, 404 za neobstoječo kategorijo, 409 za podvojeno ali uporabljeno kategorijo), ki ga vmesnik prikaže uporabniku.

Strošek bo kategorijo še naprej hranil kot ime (`String`), zato obstoječih podatkov ter funkcionalnosti filtriranja, statistike, proračuna in izvoza ni treba spreminjati. `StrosekService` bo ob dodajanju in urejanju stroška preveril, da izbrana kategorija obstaja v seznamu kategorij.

V uporabniški vmesnik bomo dodali komponento `Kategorije.jsx` za pregled, dodajanje, preimenovanje in brisanje kategorij. V obrazcu za vnos stroška bomo vnosno polje za kategorijo zamenjali s spustnim menijem, ki se napolni iz `/api/kategorije`. Po vsaki spremembi kategorij se spustni meni in tabela stroškov osvežita brez ponovnega nalaganja strani.

Kategorije uporabljajo tudi ponavljajoči se stroški (UZ-6). Zato bo `KategorijaService` pri preimenovanju posodobil tudi naročnine s starim imenom, pri brisanju pa bo poleg stroškov preštel tudi naročnine, ki kategorijo uporabljajo. V obrazcu za naročnine (`PonavljajociStroski.jsx`) bomo vnos kategorije prav tako zamenjali s spustnim menijem.

Razredni diagram bomo dopolnili z razredom `Kategorija` in povezavo med razredoma `Strosek` in `Kategorija`.

---

### Naloge

- **N-1: Zaledje za kategorije** – entiteta, repozitorij, storitev s preverjanjem vnosa in krmilnik.
- **N-2: Upravljanje kategorij v vmesniku** – komponenta `Kategorije.jsx` z dodajanjem, preimenovanjem, brisanjem in prikazom napak.
- **N-3: Izbira kategorije pri vnosu stroška** – spustni meni v obrazcu in preverjanje kategorije v `StrosekService`.
- **N-4: Dopolnitev razrednega diagrama** – dodan razred `Kategorija` in povezava s `Strosek`.
 