# Informativa sulla Privacy — NockTune

**Data di entrata in vigore:** 28 dicembre 2026  
**Sviluppatore:** Northfield Software LTD (`support@northfieldsoftware.co.uk`)  
**Indirizzo:** 89 Queens Head Road, Birmingham, UK

## 1. Archiviazione Locale Offline-First
NockTune memorizza le configurazioni dell'arco, le ricette delle frecce, le sessioni al bersaglio e le preferenze di calibrazione localmente sul dispositivo tramite Android Room e DataStore. Puoi utilizzare il calcolatore principale, il plotter bersaglio e il generatore di nastri mirino senza creare alcun account e senza connessione Internet.

## 2. Zero Pubblicità e Zero SDK di Tracciamento
NockTune non contiene reti pubblicitarie di terze parti né tracker di analisi comportamentale.

## 3. Sync Cloud Facoltativa & Coach AI Paper-Tune
- **Accesso Google Facoltativo & Cloud Firestore Sync:** solo se effettui esplicitamente l'accesso con Google nella schermata Garage, NockTune si autentica tramite Firebase Auth (tenant `nock-tune-cyh9o`) ed esegue il backup delle configurazioni arco, delle frecce e delle sessioni nel tuo documento privato Cloud Firestore `/users/{uid}/` (database `nock-tune`).
- **Coach AI Paper-Tune:** quando invii una foto del bersaglio o di uno strappo su carta tramite Android Photo Picker senza permessi, l'immagine viene inviata esclusivamente a Firebase AI Logic (`gemini-2.5-flash`) per generare indicazioni meccaniche di messa a punto dell'arco. Quando sei offline, NockTune utilizza il proprio motore balistico locale basato su regole.

## 4. Google Play Billing
Gli abbonamenti in-app e gli sblocchi a vita vengono elaborati in modo sicuro da Google Play Billing (`com.android.billingclient:billing-ktx:8.0.0`). Northfield Software LTD non riceve né memorizza mai i dati della tua carta di pagamento.

## 5. Cancellazione dei Dati
Puoi eliminare in qualsiasi momento configurazioni e sessioni locali all'interno dell'app, esportare/importare backup JSON o contattare `support@northfieldsoftware.co.uk` per richiedere la cancellazione dei backup cloud facoltativi.