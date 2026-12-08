# Poročilo o testiranju

## Člani skupine in odgovornosti

| Član | Funkcionalnost | Testni razred |
|---|---|---|
| Mark | Upravljanje kategorij (UZ-5) | `KategorijaServiceTest.java` |
| Rok | Ponavljajoči se stroški (UZ-6) | `PonavljajociStrosekServiceTest.java` |
| Vid | Mesečni proračun (UZ-1) in opozorila (UZ-4) | `MesecniProracunServiceTest.java` |

Vsi unit testi so v mapi `backend/stroski/stroski/src/test/java/si/faks/stroski/`.
Teste zaženemo v IntelliJ (desni klik na testni razred → Run) ali z ukazom `./mvnw test` v mapi `backend/stroski/stroski`.

## Uporabljena orodja
- **JUnit 5** – ogrodje za pisanje in zagon testov (`@Test`, `@DisplayName`, `assertEquals`, `assertThrows`).
- **Mockito** – nadomesti repozitorije z lažnimi objekti (`@Mock`, `@InjectMocks`), zato testi ne potrebujejo baze.

---

## Mark – Upravljanje kategorij (UZ-5)
Datoteka: `KategorijaServiceTest.java`

Testi preverjajo logiko razreda `KategorijaService`. Repozitoriji so zamenjani z Mockito mock objekti, zato testi ne potrebujejo baze.

| Test | Kaj preverja | Tip |
|---|---|---|
| `dodaj_veljavnoIme_shraniKategorijo` | veljavno ime se shrani | pozitiven |
| `dodaj_praznoIme_vrzeNapako400` | prazno ime vrne napako 400 in se ne shrani | negativen |
| `dodaj_obstojeceIme_vrzeNapako409` | podvojeno ime vrne napako 409 | negativen |
| `izbrisi_neuporabljenaKategorija_seIzbrise` | neuporabljena kategorija se izbriše | pozitiven |
| `izbrisi_uporabljenaKategorija_vrzeNapako409` | kategorije v uporabi ni mogoče izbrisati | negativen |

Testi so pomembni, ker varujejo pravila iz sprejemnih kriterijev UZ-5: ni praznih ali podvojenih kategorij in ni mogoče izbrisati kategorije, ki jo uporabljajo stroški.

**Rezultat:** vseh 5 testov je uspešnih, napak v kodi niso odkrili.

---

## Rok – Ponavljajoči se stroški (UZ-6)
Datoteka: `PonavljajociStrosekServiceTest.java`

Testi preverjajo poslovno logiko razreda `PonavljajociStrosekService`. Repozitorija nadomestimo z Mockito mock objekti (`@Mock`, `@InjectMocks`), pred vsakim testom pa z anotacijo `@BeforeEach` pripravimo vzorčno naročnino, zato testi ne potrebujejo podatkovne baze.

| Test | Kaj preverja | Tip |
|---|---|---|
| `dodaj_veljavenStrosek_shraniNarocnino` | Veljavno naročnino označi kot aktivno in jo shrani v repozitorij. | pozitiven |
| `dodaj_negativenZnesek_vrzeNapako` | Ob negativnem znesku sproži `IllegalArgumentException` in zapisa ne shrani. | negativen |
| `preklopiStatus_neobstojecId_vrzeNapako` | Pri preklopu statusa za neobstoječ ID sproži `RuntimeException`. | negativen |
| `obdelajZapadleStroske_zapadlaNarocnina_ustvariStrosek` | Za zapadlo naročnino zapiše nov strošek in premakne datum naslednjega plačila za 1 mesec naprej. | pozitiven |

Testi so pomembni, ker preverjajo pravilno validacijo vnosov, ravnanje z neobstoječimi zapisi ter točno samodejno beleženje zapadlih stroškov.

**Rezultat:** vsi 4 testi so uspešni, napak v kodi niso odkrili.

---

## Vid – Mesečni proračun in opozorila (UZ-1, UZ-4)
Datoteka: `MesecniProracunServiceTest.java`

Testi preverjajo delovanje razreda MesecniProracunService. Repozitorija nadomestimo z Mockito objekti, zato testi ne potrebujejo podatkovne baze. Z anotacijo @BeforeEach pred vsakim testom pripravimo servis in repozitorija, z anotacijo @Test pa označimo posamezen test.

| Test | Kaj preverja | Tip |
|---|---|---|
| `shrani_novProracun_shraniPodatke` | Za november 2026 nastavi proračun 500 €. Preveri leto, mesec, znesek in klic shranjevanja. | pozitiven |
| `shrani_obstojecProracun_posodobiZnesek` | Ob spremembi s 500 € na 600 € servis uporabi isti objekt proračuna in ohrani leto ter mesec. | pozitiven |
| `pridobiStanje_presezenProracun_vrneOpozorilo` | Pri proračunu 500 € in porabi 510 € izračuna preostanek −10 € ter označi proračun kot presežen. | pozitiven |
| `pridobiStanje_neveljavenMesec_vrzeNapako` | Za mesec 13 sproži DateTimeException, ne da bi poklical repozitorija. | negativen |

Testi so pomembni, ker preverjajo pravilno nastavitev in spremembo proračuna, izračun preseganja ter odziv na neveljaven mesec.

**Rezultat:** vsi 4 testi so uspešni. Testi niso odkrili napak v preverjeni logiki servisa.

---

## Analiza uspešnosti testov

| Član | Število testov | Uspešni | Odkrite napake |
|---|---|---|---|
| Mark | 5 | 5 | 0 |
| Rok | 4 | 4 | 0 |
| Vid | 4 | 4 | 0 |

**Mark (UZ-5):** Vseh 5 testov je bilo uspešnih že ob prvem zagonu. Testi niso odkrili napak v logiki `KategorijaService`, potrdili pa so, da servis pravilno vrne napake 400 in 409 ter da se kategorija v teh primerih ne shrani in ne izbriše. Testi so tudi zaščita za prihodnje spremembe: če bi kdo pomotoma odstranil preverjanje praznega ali podvojenega imena, bi testi to takoj zaznali.

**Rok (UZ-6):** Vsi 4 unit testi v razredu `PonavljajociStrosekServiceTest` so bili uspešni. Testi so potrdili, da servis pravilno shrani veljavno naročnino, zavrne negativen znesek, ustrezno obravnava neobstoječ ID ter samodejno zapiše zapadel strošek in premakne datum naslednjega plačila naprej. Napak v kodi testi niso odkrili.

