# IronRank per Android

App Android (Capacitor 8) intorno alla webapp `ironrank.html`.
La parte web è **solo** `ironrank.html` (copia della fonte unica nel progetto Claude "IronRank"); il resto è il contenitore Android.

- **ID app:** `com.ironrank.app` (non cambiarlo mai: Android tratterebbe l'app come un'altra e i dati andrebbero persi)
- **Firma:** sempre la stessa chiave `ironrank-release.p12` (alias `ironrank`), che vive solo nei segreti di GitHub
  (`IRONRANK_KEYSTORE_BASE64`, `IRONRANK_KEYSTORE_PASSWORD`) e nella copia del proprietario. Il workflow si ferma se l'APK
  non è firmato con il certificato SHA-256 `71:26:50:3D:…:65:2E`.
- **Dati:** `window.IRNative` (plugin `IRNativePlugin`) salva le stesse chiavi di prima (`ir`, `ir_w`, `ir_t`, …) nella memoria
  dell'app (SharedPreferences `CapacitorStorage`), che resta tra un aggiornamento e l'altro.

## Rilasciare una nuova versione
1. Aggiorna `ironrank.html` (e, se vuoi, scrivi le novità in `NOVITA.md`).
2. Fai il push su `main`: il workflow **Costruisci APK** compila e firma (l'APK è negli Artifacts del run).
3. Crea il tag della versione, es. `git tag v1.0.1 && git push origin v1.0.1`: il workflow pubblica `IronRank-1.0.1.apk` in **Releases**.
   Il numero di versione cresce sempre (1.0.1 → codice 10001).
