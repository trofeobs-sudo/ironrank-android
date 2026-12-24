# Email degli account

Si incollano in Supabase, Authentication, Emails: `conferma` in "Confirm sign up", `password` in "Reset password" (oggetto e corpo).

Supabase accetta al massimo 255 caratteri per l'oggetto (compresi i comandi per la lingua): per questo gli oggetti sono scritti senza spazi e con testi corti.
Lingua: `lang` nei dati dell'account, salvata dall'app; inglese se manca.
Le immagini di `img/` stanno sul sito, in `img/email/`.
