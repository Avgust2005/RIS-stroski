import { useState, useEffect } from 'react';

const API_URL = 'http://localhost:8080/api/kategorije';

function Kategorije({ onSpremembe }) {
    const [kategorije, setKategorije] = useState([]);  // seznam kategorij
    const [novoIme, setNovoIme] = useState('');        // vnos za novo kategorijo
    const [sporocilo, setSporocilo] = useState('');    // sporočilo o napaki

    // Ob prvem prikazu naložimo kategorije
    useEffect(() => {
        naloziKategorije();
    }, []);

    const naloziKategorije = async () => {
        try {
            const odgovor = await fetch(API_URL);
            setKategorije(await odgovor.json());
        } catch (error) {
            setSporocilo('Kategorij trenutno ni mogoče naložiti.');
        }
    };

    // Dodajanje (SK-1, SK-2, SK-3)
    const dodaj = async (e) => {
        e.preventDefault();
        try {
            const odgovor = await fetch(API_URL, {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ ime: novoIme })
            });
            if (!odgovor.ok) {
                const napaka = await odgovor.json();
                setSporocilo(napaka.sporocilo);
                return;
            }
            setSporocilo('');
            setNovoIme('');
            naloziKategorije();
        } catch (error) {
            setSporocilo('Strežnik ni dosegljiv.');
        }
    };

    // Preimenovanje (SK-4)
    const preimenuj = async (kategorija) => {
        const ime = prompt('Novo ime kategorije:', kategorija.ime);
        if (ime === null) return;   // uporabnik je kliknil Prekliči

        try {
            const odgovor = await fetch(`${API_URL}/${kategorija.id}`, {
                method: 'PUT',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ ime: ime })
            });
            if (!odgovor.ok) {
                const napaka = await odgovor.json();
                setSporocilo(napaka.sporocilo);
                return;
            }
            setSporocilo('');
            naloziKategorije();
            onSpremembe();   // osveži tabelo stroškov, da pokaže novo ime
        } catch (error) {
            setSporocilo('Strežnik ni dosegljiv.');
        }
    };

    // Brisanje (SK-5, SK-6)
    const izbrisi = async (kategorija) => {
        try {
            const odgovor = await fetch(`${API_URL}/${kategorija.id}`, { method: 'DELETE' });
            if (!odgovor.ok) {
                const napaka = await odgovor.json();
                setSporocilo(napaka.sporocilo);
                return;
            }
            setSporocilo('');
            naloziKategorije();
        } catch (error) {
            setSporocilo('Strežnik ni dosegljiv.');
        }
    };

    return (
        <div>
            <h2>Kategorije</h2>

            <form onSubmit={dodaj} style={{ display: 'flex', gap: '10px', marginBottom: '15px' }}>
                <input value={novoIme} onChange={(e) => setNovoIme(e.target.value)} placeholder="Ime nove kategorije" />
                <button type="submit">Dodaj kategorijo</button>
            </form>

            {sporocilo && <p style={{ color: 'red' }}>{sporocilo}</p>}

            <table border="1" cellPadding="8" style={{ borderCollapse: 'collapse', minWidth: '400px' }}>
                <thead>
                <tr>
                    <th>Ime</th>
                    <th>Akcije</th>
                </tr>
                </thead>
                <tbody>
                {kategorije.map(k => (
                    <tr key={k.id}>
                        <td>{k.ime}</td>
                        <td>
                            <button onClick={() => preimenuj(k)} style={{ marginRight: '10px' }}>Preimenuj</button>
                            <button onClick={() => izbrisi(k)} style={{ color: 'red' }}>Izbriši</button>
                        </td>
                    </tr>
                ))}
                </tbody>
            </table>
        </div>
    );
}

export default Kategorije;