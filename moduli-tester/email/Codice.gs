// Email per i tester di Rankora. Le immagini sono online (IMG): non spostarle, le usano le email già inviate.
var MODULO = '1f1wkoqN_nvTRObLugQiGRWCp2UdcYV4xrNZxsuQ-w_0'; // iscrizione tester
var SUPPORTO = 'rankora.supportteam@gmail.com';
var IMG = 'https://raw.githubusercontent.com/trofeobs-sudo/ironrank-android/claude/project-thread-icffu5/moduli-tester/email/';
var LINK = {
  parere: 'https://docs.google.com/forms/d/18BBMvKUWFdHUdbWG1vYMu-sz6qgcLdJYjEDOo1IMsA4/viewform',
  problema: 'https://docs.google.com/forms/d/1K6BlZVw1ZW52DsR1Eikr586o89_6awLhsjAVPPiZwTM/viewform',
  iphone: 'https://rankora-app.netlify.app/app/',
  android: 'https://rankora-app.netlify.app/' // da sostituire con il link della prova di Google Play
};
var TESTI = {
  conferma: { img: 'oro',
    it: { o: 'Abbiamo ricevuto la tua candidatura', t: 'Candidatura ricevuta',
      p: 'Grazie per voler provare Rankora prima del lancio. Se la tua candidatura viene accettata, ti mandiamo le istruzioni a questo indirizzo.',
      n: 'Non hai inviato tu la candidatura? Rispondi a questa email e cancelliamo i tuoi dati.' },
    en: { o: 'We received your application', t: 'Application received',
      p: 'Thanks for wanting to try Rankora before launch. If your application is accepted, we\'ll send the instructions to this address.',
      n: 'Didn\'t send this application? Reply to this email and we\'ll delete your data.' } },
  android: { img: 'oro', link: 'android', problema: true,
    it: { o: 'Sei tra i tester di Rankora', t: 'La prova comincia ora',
      p: 'La tua candidatura è stata accettata. Per iniziare bastano tre passaggi.',
      l: ['Apri il link qui sotto con l\'account Google Play che ci hai indicato e accetta di partecipare.', 'Scarica Rankora dal Play Store.', 'Allenati come sempre, registra le serie e tieni l\'app installata per 14 giorni.'],
      b: 'Partecipa alla prova', n: 'Fino al lancio non pubblicare e non inoltrare foto, video, schermate o link dell\'app.' },
    en: { o: 'Welcome to the Rankora test', t: 'Your test starts now',
      p: 'Your application has been accepted. Three steps and you\'re in.',
      l: ['Open the link below with the Google Play account you gave us and agree to take part.', 'Download Rankora from the Play Store.', 'Train as usual, log your sets and keep the app installed for 14 days.'],
      b: 'Join the test', n: 'Until launch, please don\'t post or share photos, videos, screenshots or links of the app.' } },
  iphone: { img: 'oro', link: 'iphone', problema: true,
    it: { o: 'Sei tra i tester di Rankora', t: 'La prova comincia ora',
      p: 'La tua candidatura è stata accettata. Per iniziare bastano tre passaggi.',
      l: ['Apri il link qui sotto con Safari.', 'Tocca Condividi, poi "Aggiungi alla schermata Home".', 'Apri Rankora dalla nuova icona, allenati come sempre e registra le serie per due settimane.'],
      b: 'Apri Rankora', n: 'Fino al lancio non pubblicare e non inoltrare foto, video, schermate o link dell\'app.' },
    en: { o: 'Welcome to the Rankora test', t: 'Your test starts now',
      p: 'Your application has been accepted. Three steps and you\'re in.',
      l: ['Open the link below in Safari.', 'Tap Share, then "Add to Home Screen".', 'Open Rankora from the new icon, train as usual and log your sets for two weeks.'],
      b: 'Open Rankora', n: 'Until launch, please don\'t post or share photos, videos, screenshots or links of the app.' } },
  giorno3: { img: 'verde', link: 'parere', problema: 'pulsante',
    it: { o: 'Come sta andando con Rankora?', t: 'Come sta andando?',
      p: 'Usi Rankora da qualche giorno. Raccontaci la tua prima impressione: bastano due minuti.',
      b: 'Dai il tuo parere', n: 'Alla domanda "Da quanto usi Rankora?" scegli "Da qualche giorno".' },
    en: { o: 'How is it going with Rankora?', t: 'How is it going?',
      p: 'You\'ve been using Rankora for a few days. Tell us your first impression: it takes two minutes.',
      b: 'Share your feedback', n: 'When asked how long you\'ve been using Rankora, choose "A few days".' } },
  giorno14: { img: 'verde', link: 'parere', problema: false,
    it: { o: 'Due settimane con Rankora: com\'è andata?', t: 'Grazie per queste due settimane',
      p: 'La prova è finita. Dicci com\'è andata: il tuo parere ci aiuta a migliorare Rankora prima del lancio.',
      b: 'Dai il parere finale', n: 'Alla domanda "Da quanto usi Rankora?" scegli "Da circa due settimane".' },
    en: { o: 'Two weeks with Rankora: how was it?', t: 'Thanks for these two weeks',
      p: 'The test is over. Tell us how it went: your feedback helps us improve Rankora before launch.',
      b: 'Share your final feedback', n: 'When asked how long you\'ve been using Rankora, choose "About two weeks".' } }
};

function componi(tipo, lingua, nome) {
  var T = TESTI[tipo], x = T[lingua], it = lingua == 'it', site = 'https://rankora-app.netlify.app/' + (it ? 'it/' : '');
  // Il nome entra solo se è un nome semplice: niente link o codice scritti da altri dentro l'email.
  nome = String(nome || '').trim(); if (!/^[A-Za-zÀ-ÖØ-öø-ÿ0-9 '_-]{1,30}$/.test(nome)) nome = '';
  nome = nome.replace(/'/g, '&#39;');
  var F = "font-family:Inter,-apple-system,'Segoe UI',Roboto,Arial,sans-serif;";
  var ciao = nome ? (it ? 'Ciao ' : 'Hi ') + nome + ',<br>' + x.p.charAt(0).toLowerCase() + x.p.slice(1) : x.p;
  var passi = (x.l || []).map(function (s, i) {
    return '<tr><td width="40" valign="top" style="padding:0 0 16px;"><table role="presentation" cellpadding="0" cellspacing="0" border="0"><tr><td width="28" height="28" align="center" bgcolor="#F2C14E" style="background:#F2C14E;border-radius:14px;' + F + 'font-size:14px;font-weight:800;color:#120d02;">' + (i + 1) + '</td></tr></table></td><td valign="top" style="padding:3px 0 16px;' + F + 'font-size:15px;line-height:1.5;color:#e4e7eb;">' + s + '</td></tr>';
  }).join('');
  var html = '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" bgcolor="#050608" style="background:#050608;"><tr><td align="center" style="padding:24px 14px 32px;">' +
    '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="max-width:520px;">' +
    '<tr><td bgcolor="#12151a" style="background:#12151a;border:1px solid #23272f;border-radius:24px;overflow:hidden;">' +
    '<img src="' + IMG + T.img + '.jpg" width="520" alt="Rankora" style="display:block;width:100%;height:auto;border:0;border-radius:23px 23px 0 0;color:#ffffff;' + F + 'font-size:22px;font-weight:800;">' +
    '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td style="padding:28px 26px 30px;">' +
    '<h1 style="margin:0 0 10px;' + F + 'font-size:26px;line-height:1.2;font-weight:800;color:#ffffff;">' + x.t + '</h1>' +
    '<p style="margin:0' + (x.b ? ' 0 24px' : '') + ';' + F + 'font-size:16px;line-height:1.55;color:#c9ced6;">' + ciao + '</p>' +
    (passi ? '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0" style="margin:0 0 8px;">' + passi + '</table>' : '') +
    (x.b ? '<table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" bgcolor="#F2C14E" style="background:#F2C14E;border-radius:16px;"><a href="' + LINK[T.link] + '" style="display:block;padding:17px 20px;' + F + 'font-size:16px;font-weight:700;color:#120d02;text-decoration:none;">' + x.b + '</a></td></tr></table>' : '') +
    (T.problema == 'pulsante' ? '<p style="margin:26px 0 14px;padding-top:24px;border-top:1px solid #23272f;' + F + 'font-size:16px;line-height:1.55;color:#c9ced6;"><b style="color:#ffffff;">' + (it ? 'Qualcosa non funziona?' : 'Something not working?') + '</b><br>' + (it ? 'Segnalacelo appena succede: ci vuole un minuto e lo sistemiamo prima del lancio.' : 'Report it as soon as it happens: it takes a minute and we\'ll fix it before launch.') + '</p><table role="presentation" width="100%" cellpadding="0" cellspacing="0" border="0"><tr><td align="center" style="border:1px solid #F2C14E;border-radius:16px;"><a href="' + LINK.problema + '" style="display:block;padding:16px 20px;' + F + 'font-size:16px;font-weight:700;color:#F2C14E;text-decoration:none;">' + (it ? 'Segnala un problema' : 'Report a problem') + '</a></td></tr></table>' :
     T.problema ? '<p style="margin:18px 0 0;text-align:center;' + F + 'font-size:14px;color:#8a9099;">' + (it ? 'Qualcosa non va? ' : 'Something wrong? ') + '<a href="' + LINK.problema + '" style="color:#F2C14E;text-decoration:underline;">' + (it ? 'Segnala un problema' : 'Report a problem') + '</a></p>' : '') +
    '</td></tr></table></td></tr>' +
    '<tr><td align="center" style="padding:20px 12px 0;' + F + 'font-size:13px;line-height:1.5;color:#8a9099;">' + x.n + '</td></tr>' +
    '<tr><td align="center" style="padding:14px 12px 0;' + F + 'font-size:12px;line-height:1.5;color:#6b717a;">&copy; 2027 Rankora &middot; <a href="' + site + 'privacy.html" style="color:#6b717a;text-decoration:underline;">Privacy</a> &middot; <a href="' + site + 'terms.html" style="color:#6b717a;text-decoration:underline;">' + (it ? 'Termini' : 'Terms') + '</a></td></tr>' +
    '</table></td></tr></table>';
  var testo = [x.t, '', x.p].concat((x.l || []).map(function (s, i) { return (i + 1) + '. ' + s; }), x.b ? ['', x.b + ': ' + LINK[T.link]] : [], T.problema ? [(it ? 'Segnala un problema: ' : 'Report a problem: ') + LINK.problema] : [], ['', x.n]).join('\n');
  return { oggetto: x.o, html: html, testo: testo };
}

function invia(a, tipo, lingua, nome) {
  var m = componi(tipo, lingua, nome);
  MailApp.sendEmail({ to: a, subject: m.oggetto, body: m.testo, htmlBody: m.html, name: 'Rankora', replyTo: SUPPORTO });
}

// Parte da sola a ogni iscrizione.
function conferma(e) {
  var r = {};
  e.response.getItemResponses().forEach(function (i) { r[i.getItem().getTitle()] = String(i.getResponse()); });
  var lingua = r['Scegli la lingua / Choose your language'] == 'English' ? 'en' : 'it';
  var a = String(r['Qual è la tua email?'] || r["What's your email?"] || '').trim().toLowerCase();
  if (!/^[^\s@,;:<>"()]+@[^\s@,;:<>"()]+\.[a-z]{2,}$/.test(a)) { console.warn('Email non valida, conferma non inviata'); return; }
  var c = CacheService.getScriptCache(); // una sola conferma ogni sei ore per indirizzo
  if (c.get(a)) return;
  invia(a, 'conferma', lingua, r['Come ti chiami?'] || r["What's your name?"]);
  c.put(a, '1', 21600);
}

// Da eseguire una volta: collega la conferma al modulo.
function collega() {
  ScriptApp.getProjectTriggers().forEach(function (t) { ScriptApp.deleteTrigger(t); });
  ScriptApp.newTrigger('conferma').forForm(FormApp.openById(MODULO)).onFormSubmit().create();
}

// Manda una sola email di prova a Rankora Support. Per provarne un'altra cambia 'giorno3'
// con conferma, android, iphone o giorno14.
function prova() {
  invia(SUPPORTO, 'giorno3', 'it', 'Trofeo');
}
