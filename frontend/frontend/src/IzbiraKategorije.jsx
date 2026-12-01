import { useState, useEffect } from 'react';

// Spustni meni s kategorijami.
// Uporabljen v obrazcu za stroške (App.jsx) in v obrazcu za naročnine (PonavljajociStroski.jsx).
function IzbiraKategorije({ value, onChange }) {
    const [kategorije, setKategorije] = useState([]);

    // Ko se meni prikaže, naloži kategorije iz backenda
    useEffect(() => {
        const naloziKategorije = async () => {
            try {
                const odgovor = await fetch('http://localhost:8080/api/kategorije');
                setKategorije(await odgovor.json());
            } catch (error) {
                console.error('Napaka pri pridobivanju kategorij:', error);
            }
        };
        naloziKategorije();
    }, []);

    return (
        <select name="kategorija" value={value} onChange={onChange} required>
            <option value="">-- Izberi kategorijo --</option>
            {kategorije.map(k => (
                <option key={k.id} value={k.ime}>{k.ime}</option>
            ))}
        </select>
    );
}

export default IzbiraKategorije;