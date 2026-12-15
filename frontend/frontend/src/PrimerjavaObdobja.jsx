import { useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip } from 'recharts';

// Rokov API (N-2): GET /api/statistika/obdobje?od=2026-11&do=2027-01
const API_URL = 'http://localhost:8080/api/statistika/obdobje';

// 150 -> "150.00 €"
function oblikujZnesek(znesek) {
    return Number(znesek).toFixed(2) + ' €';
}

// Koliko mesecev obsega obdobje, vključno z obema mesecema.
// "2026-11" do "2027-01" -> (2027 - 2026) * 12 + (1 - 11) + 1 = 3
function steviloMesecev(odMeseca, doMeseca) {
    const odLeto = Number(odMeseca.slice(0, 4));
    const odMesec = Number(odMeseca.slice(5, 7));
    const doLeto = Number(doMeseca.slice(0, 4));
    const doMesec = Number(doMeseca.slice(5, 7));
    return (doLeto - odLeto) * 12 + (doMesec - odMesec) + 1;
}

// Primerjava porabe za izbrano obdobje (od 1 do 12 mesecev)
function PrimerjavaObdobja() {
    // Izbrana meseca v obliki "2026-11" (tako jih vrne <input type="month">)
    const [odMeseca, setOdMeseca] = useState('');
    const [doMeseca, setDoMeseca] = useState('');

    // Odgovor API-ja: { odMeseca, doMeseca, skupaj, meseci: [...], kategorije: [...] }
    const [podatki, setPodatki] = useState(null);

    // Opozorilo ali napaka, ki jo prikažemo uporabniku (N-4)
    const [sporocilo, setSporocilo] = useState('');

    // N-4: preverimo obdobje, preden pokličemo API. Vrne besedilo opozorila ali '' če je vse v redu.
    const preveriObdobje = () => {
        // SK-5: manjkajoči mesec
        if (odMeseca === '' || doMeseca === '') {
            return 'Izberite začetni in končni mesec.';
        }
        // SK-4: "2026-12" > "2026-11" -> besedila v obliki LLLL-MM lahko primerjamo kar z >
        if (odMeseca > doMeseca) {
            return 'Začetni mesec ne sme biti za končnim.';
        }
        // SK-6: največ 12 mesecev
        if (steviloMesecev(odMeseca, doMeseca) > 12) {
            return 'Izberete lahko največ 12 mesecev.';
        }
        return '';
    };

    // Klic API-ja ob kliku na gumb "Prikaži" (SK-1: "potrdi prikaz")
    const prikazi = async () => {
        // SK-7: stari rezultati ne smejo ostati na zaslonu kot rezultati novega obdobja
        setPodatki(null);
        setSporocilo('');

        const opozorilo = preveriObdobje();
        if (opozorilo !== '') {
            setSporocilo(opozorilo);
            return; // SK-4, SK-5, SK-6: izračuna ne izvedemo
        }

        try {
            const odgovor = await fetch(`${API_URL}?od=${odMeseca}&do=${doMeseca}`);
            if (!odgovor.ok) {
                throw new Error('Strežnik je vrnil napako ' + odgovor.status);
            }
            const json = await odgovor.json();
            setPodatki(json);
        } catch (error) {
            // SK-7: zaledje ni dosegljivo ali je vrnilo napako
            console.error('Napaka pri pridobivanju statistike obdobja:', error);
            setSporocilo('Podatkov ni bilo mogoče pridobiti. Poskusite znova pozneje.');
        }
    };

    const niStroskov = podatki !== null && Number(podatki.skupaj) === 0;
    const imaStroske = podatki !== null && Number(podatki.skupaj) > 0;

    return (
        <div style={{ margin: '20px 0', padding: '15px', backgroundColor: '#f8f9fa', color: '#212529', borderRadius: '5px' }}>
            <h2>Primerjava porabe za obdobje</h2>

            {/* Izbira obdobja */}
            <label style={{ marginRight: '10px', fontWeight: 'bold' }}>Od:</label>
            <input type="month" value={odMeseca} onChange={(e) => setOdMeseca(e.target.value)} />

            <label style={{ margin: '0 10px 0 20px', fontWeight: 'bold' }}>Do:</label>
            <input type="month" value={doMeseca} onChange={(e) => setDoMeseca(e.target.value)} />

            <button onClick={prikazi} style={{ marginLeft: '20px', cursor: 'pointer', padding: '5px 15px' }}>
                Prikaži
            </button>

            {/* N-4: opozorila (SK-4, SK-5, SK-6) in napaka (SK-7) */}
            {sporocilo && (
                <p style={{ color: 'red' }}>{sporocilo}</p>
            )}

            {/* SK-3: obdobje brez stroškov */}
            {niStroskov && (
                <div>
                    <p>Za izbrano obdobje ni stroškov.</p>
                    <p><strong>Skupaj: {oblikujZnesek(0)}</strong></p>
                </div>
            )}

            {/* Rezultati */}
            {imaStroske && (
                <div>
                    <p>Obdobje: {podatki.odMeseca} – {podatki.doMeseca}</p>
                    <p><strong>Skupaj: {oblikujZnesek(podatki.skupaj)}</strong></p>

                    {/* SK-1: poraba po mesecih */}
                    <h3>Poraba po mesecih</h3>
                    <BarChart width={800} height={300} data={podatki.meseci}>
                        <XAxis dataKey="mesec" />
                        <YAxis />
                        <Tooltip formatter={(vrednost) => oblikujZnesek(vrednost)} />
                        <Bar dataKey="znesek" name="Poraba" fill="#007bff" />
                    </BarChart>

                    {/* SK-2: poraba po kategorijah */}
                    <h3>Poraba po kategorijah</h3>
                    <BarChart width={800} height={300} data={podatki.kategorije}>
                        <XAxis dataKey="kategorija" />
                        <YAxis />
                        <Tooltip formatter={(vrednost) => oblikujZnesek(vrednost)} />
                        <Bar dataKey="znesek" name="Poraba" fill="#28a745" />
                    </BarChart>
                </div>
            )}
        </div>
    );
}

export default PrimerjavaObdobja;