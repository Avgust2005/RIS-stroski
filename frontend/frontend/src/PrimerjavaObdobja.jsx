import { useState } from 'react';
import { BarChart, Bar, XAxis, YAxis, Tooltip } from 'recharts';

// Rokov API (N-2): GET /api/statistika/obdobje?od=2026-11&do=2027-01
const API_URL = 'http://localhost:8080/api/statistika/obdobje';

// 150 -> "150.00 €"
function oblikujZnesek(znesek) {
    return Number(znesek).toFixed(2) + ' €';
}

// Primerjava porabe za izbrano obdobje (od 1 do 12 mesecev)
function PrimerjavaObdobja() {
    // Izbrana meseca v obliki "2026-11" (tako jih vrne <input type="month">)
    const [odMeseca, setOdMeseca] = useState('');
    const [doMeseca, setDoMeseca] = useState('');

    // Odgovor API-ja: { odMeseca, doMeseca, skupaj, meseci: [...], kategorije: [...] }
    const [podatki, setPodatki] = useState(null);

    // Klic API-ja ob kliku na gumb "Prikaži" (SK-1: "potrdi prikaz")
    const prikazi = async () => {
        try {
            const odgovor = await fetch(`${API_URL}?od=${odMeseca}&do=${doMeseca}`);
            const json = await odgovor.json();
            setPodatki(json);
        } catch (error) {
            console.error('Napaka pri pridobivanju statistike obdobja:', error);
        }
    };

    return (
        <div style={{ margin: '20px 0', padding: '15px', backgroundColor: '#f8f9fa', color: '#212529', borderRadius: '5px' }}>
            <h2 style={{ color: '#212529' }}>Primerjava porabe za obdobje</h2>

            {/* Izbira obdobja */}
            <label style={{ marginRight: '10px', fontWeight: 'bold' }}>Od:</label>
            <input type="month" value={odMeseca} onChange={(e) => setOdMeseca(e.target.value)} />

            <label style={{ margin: '0 10px 0 20px', fontWeight: 'bold' }}>Do:</label>
            <input type="month" value={doMeseca} onChange={(e) => setDoMeseca(e.target.value)} />

            <button onClick={prikazi} style={{ marginLeft: '20px', cursor: 'pointer', padding: '5px 15px', color: 'black' }}>
                Prikaži
            </button>

            {/* Rezultati */}
            {podatki && (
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