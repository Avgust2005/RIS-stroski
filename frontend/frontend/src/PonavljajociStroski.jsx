import { useState, useEffect } from 'react';
import IzbiraKategorije from './IzbiraKategorije';

function PonavljajociStroski({ onStroskiGenerirani }) {
    const [seznam, setSeznam] = useState([]);
    const [form, setForm] = useState({
        naziv: '',
        znesek: '',
        kategorija: '',
        pogostost: 'MESECNO',
        naslednjiDatum: ''
    });
    const [sporocilo, setSporocilo] = useState('');

    const API_URL = 'http://localhost:8080/api/ponavljajoci-stroski';

    useEffect(() => {
        fetchSeznam();
    }, []);

    const fetchSeznam = async () => {
        try {
            const res = await fetch(API_URL);
            const data = await res.json();
            setSeznam(data);
        } catch (err) {
            console.error('Napaka pri pridobivanju naročnin:', err);
        }
    };

    const handleChange = (e) => {
        setForm({ ...form, [e.target.name]: e.target.value });
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setSporocilo('');

        if (Number(form.znesek) <= 0) {
            setSporocilo('Znesek mora biti večji od 0 €.');
            return;
        }

        try {
            const res = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ ...form, znesek: Number(form.znesek) })
            });

            if (!res.ok) {
                const errData = await res.json();
                setSporocilo(errData.napaka || 'Napaka pri shranjevanju.');
                return;
            }

            setForm({ naziv: '', znesek: '', kategorija: '', pogostost: 'MESECNO', naslednjiDatum: '' });
            fetchSeznam();
            generirajZapadle();
        } catch (err) {
            setSporocilo('Strežnik ni dosegljiv.');
        }
    };

    const preklopiStatus = async (id) => {
        try {
            await fetch(`${API_URL}/${id}/status`, { method: 'PATCH' });
            fetchSeznam();
        } catch (err) {
            console.error('Napaka pri spremembi statusa:', err);
        }
    };

    const izbrisi = async (id) => {
        try {
            await fetch(`${API_URL}/${id}`, { method: 'DELETE' });
            fetchSeznam();
        } catch (err) {
            console.error('Napaka pri brisanju naročnine:', err);
        }
    };

    const generirajZapadle = async () => {
        try {
            const res = await fetch(`${API_URL}/generiraj`, { method: 'POST' });
            const data = await res.json();
            fetchSeznam();
            if (data.ustvarjeni > 0) {
                setSporocilo(`Samodejno zabeleženih zapadlih stroškov: ${data.ustvarjeni}`);
                if (onStroskiGenerirani) onStroskiGenerirani();
            }
        } catch (err) {
            console.error('Napaka pri generiranju zapadlih stroškov:', err);
        }
    };

    return (
        <div style={{ marginTop: '20px' }}>
            <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '15px' }}>
                <h2>Ponavljajoči se stroški (Naročnine)</h2>
                <button
                    onClick={generirajZapadle}
                    style={{ cursor: 'pointer', padding: '8px 14px', backgroundColor: '#17a2b8', color: 'white', border: 'none', borderRadius: '4px' }}
                >
                    Preveri in zabeleži zapadle
                </button>
            </div>

            {sporocilo && (
                <div style={{ padding: '10px', marginBottom: '15px', backgroundColor: '#fff3cd', border: '1px solid #ffeeba', borderRadius: '4px' }}>
                    {sporocilo}
                </div>
            )}

            <form onSubmit={handleSubmit} style={{ marginBottom: '20px', display: 'flex', gap: '10px', flexWrap: 'wrap' }}>
                <input name="naziv" value={form.naziv} onChange={handleChange} placeholder="Naziv (npr. Spotify)" required />
                <input name="znesek" type="number" step="0.01" value={form.znesek} onChange={handleChange} placeholder="Znesek (€)" required />
                <IzbiraKategorije value={form.kategorija} onChange={handleChange} />
                <select name="pogostost" value={form.pogostost} onChange={handleChange}>
                    <option value="MESECNO">Mesečno</option>
                    <option value="TEDENSKO">Tedensko</option>
                </select>
                <input name="naslednjiDatum" type="date" value={form.naslednjiDatum} onChange={handleChange} title="Datum naslednjega plačila" required />
                <button type="submit" style={{ cursor: 'pointer', padding: '6px 15px', backgroundColor: '#28a745', color: 'white', border: 'none', borderRadius: '4px' }}>
                    Dodaj naročnino
                </button>
            </form>

            <table border="1" cellPadding="10" style={{ borderCollapse: 'collapse', width: '100%', textAlign: 'left' }}>
                <thead style={{ backgroundColor: '#f4f4f4' }}>
                <tr>
                    <th>Naziv</th>
                    <th>Znesek (€)</th>
                    <th>Kategorija</th>
                    <th>Pogostost</th>
                    <th>Naslednje plačilo</th>
                    <th>Status</th>
                    <th>Akcije</th>
                </tr>
                </thead>
                <tbody>
                {seznam.length === 0 ? (
                    <tr><td colSpan="7" style={{ textAlign: 'center' }}>Ni vnesenih ponavljajočih se stroškov.</td></tr>
                ) : (
                    seznam.map(item => (
                        <tr key={item.id} style={{ opacity: item.aktiven ? 1 : 0.6 }}>
                            <td>{item.naziv}</td>
                            <td>{Number(item.znesek).toFixed(2)}</td>
                            <td>{item.kategorija}</td>
                            <td>{item.pogostost === 'MESECNO' ? 'Mesečno' : 'Tedensko'}</td>
                            <td>{item.naslednjiDatum}</td>
                            <td style={{ fontWeight: 'bold', color: item.aktiven ? '#28a745' : '#6c757d' }}>
                                {item.aktiven ? 'Aktivna' : 'Pavzirana'}
                            </td>
                            <td>
                                <button onClick={() => preklopiStatus(item.id)} style={{ marginRight: '8px', cursor: 'pointer' }}>
                                    {item.aktiven ? 'Pavziraj' : 'Aktiviraj'}
                                </button>
                                <button onClick={() => izbrisi(item.id)} style={{ cursor: 'pointer', color: 'red' }}>
                                    Izbriši
                                </button>
                            </td>
                        </tr>
                    ))
                )}
                </tbody>
            </table>
        </div>
    );
}

export default PonavljajociStroski;