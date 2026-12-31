# Conformité des consignes de Sauve aux référentiels

Date de mise à jour : 30 décembre 2026.

Objet : comparer les consignes affichées par l'appli (`shared/src/commonMain`) aux recommandations ERC 2025 et au référentiel français PSC (édition de juillet 2026).

**Statut de validation** : ce document ne remplace pas une relecture par un formateur PSC certifié ou un médecin urgentiste. Cette validation médicale et pédagogique humaine reste obligatoire et en attente avant toute diffusion publique présentant les nouveaux protocoles comme validés.

## 1. Sources consultées

### ERC 2025

- *European Resuscitation Council Guidelines 2025: Adult Basic Life Support*, Resuscitation vol. 215, suppl. 1, art. 110771 (DOI 10.1016/j.resuscitation.2025.110771).
- *European Resuscitation Council Guidelines 2025: Executive Summary*, Resuscitation vol. 215, art. 110770 (DOI 10.1016/j.resuscitation.2025.110770).
- *European Resuscitation Council Guidelines 2025: First Aid*, Resuscitation vol. 215, art. 110752 (approche ABCDE, anaphylaxie, douleur thoracique, AVC FAST/BE-FAST, hypothermie, coup de chaleur, plaies, hémorragie et garrot, PLS).
- *Autorités publiques de santé (convulsions et intoxications)* : Assurance Maladie (*ameli.fr — Épilepsie : que faire en cas de crise ?*), Centres Antipoison français (*centres-antipoison.net — Que faire en cas d'intoxication ?*) et *NHS UK* (*What to do if someone has a seizure (fit)* ; *Poisoning* ; *Acid and chemical burns*).
- *European Resuscitation Council Guidelines 2025: Paediatric Life Support*, Resuscitation vol. 215, suppl. 1 (cycle 15:2 et 5 insufflations initiales enfant/nourrisson, deux pouces encerclants chez le nourrisson ; à relire ligne à ligne sur le texte intégral).

Les textes intégraux payants de l'ERC n'ont pas tous pu être ouverts ligne à ligne depuis cet environnement ; les valeurs chiffrées doivent être confirmées sur les textes intégraux par un médecin urgentiste ou formateur avant publication.

### Référentiel PSC (juillet 2026)

- *Références techniques nationales — Premiers secours citoyen (PSC)*, édition de juillet 2026, annexe 2 de l'arrêté du 7 juillet 2026, Direction générale de la sécurité civile et de la gestion des crises (DGSCGC), ministère de l'Intérieur.
- Fiches citées : Alerte, 02PR04 (perte de connaissance / PLS), 02PR05 (malaises, signes d'alerte thoraciques et neurologiques), 02PR06 (plaies), 02PR07 (brûlures et projections chimiques), 02PR08 (traumatismes), obstruction des voies aériennes, hémorragies externes et garrot.
- Ancienne édition PSC1 (septembre 2021) consultée uniquement à titre comparatif sur les points historiques (ex. technique deux doigts du nourrisson, 5 insufflations initiales, ne pas percer les cloques).

### Numéros d'urgence

- Union européenne (27 États membres) : *Your Europe — FAQ Emergencies* et EENA (112 valable dans l'UE).
- Hors Union européenne : ITU-T E.129 et sources nationales publiques (voir `documentation/numeros-urgence.md`).

## 2. État des protocoles dans le code (29 décembre 2026)

| Protocole / fonction | Fichier source | ERC 2025 / PSC 2026 | Statut |
|---|---|---|---|
| Arrêt cardiaque adulte (moitié inférieure du sternum, 5–6 cm, 110 BPM, 30:2 ou continu, relais 2 min) | `CprProtocol.kt`, `CardiacScreen.kt` | Conforme aux passages lus (ERC 2025 & PSC 2026) | Implémenté · relecture formateur requise |
| Arrêt cardiaque enfant (1–8 ans : 5 insufflations initiales si formé, cycle 15:2, 1/3 thorax ~5 cm) | `CprProtocol.kt`, `CardiacScreen.kt` | Écart historique corrigé (15:2 appliqué en mode alterné) | Implémenté · relecture formateur requise |
| Arrêt cardiaque nourrisson (< 1 an : tête neutre, bouche-nez, 5 insufflations initiales si formé, cycle 15:2, ~4 cm, 2 pouces encerclants) | `CprProtocol.kt`, `CardiacScreen.kt` | Aligné sur PSC juillet 2026 (p. 31) et ERC 2025 (deux pouces encerclant le thorax) | Implémenté · relecture formateur requise |
| DAE guidé (adulte / pédiatrique, poitrine nue et sèche, sécurité choc, reprise immédiate, chronologie horodatée) | `AedGuidedSheet.kt`, `CprTimeline.kt` | Conforme (pose sans interrompre, sécurité, reprise immédiate) | Implémenté · relecture formateur requise |
| Étouffement adulte / femme enceinte ou obèse / enfant / nourrisson | `CprProtocol.kt`, `ChokingScreen.kt` | 5 claques dos puis 5 compressions (thoraciques si nourrisson, femme enceinte ou personne obèse) | Implémenté · relecture formateur requise |
| Hémorragie grave (compression directe, objet planté, garrot 5–7 cm, lien 3–5 cm + barre rigide, heure visible) | `BleedingScreen.kt`, `FirstAidData.kt` | Écart historique sur le garrot improvisé corrigé (largeur 3–5 cm et barre rigide ajoutées) | Implémenté · relecture formateur requise |
| Triage rapide (≤ 4 questions binaires : conscience, respiration, hémorragie, traumatisme/origine inconnue avant PLS, étouffement) | `TriageEngine.kt`, `TriageScreen.kt`, `RecoveryScreen.kt` | Aligné sur la priorité « traiter ce qui tue en premier » et la fiche PSC 02PR04 p. 37 (maintien sur le dos si traumatisme ou origine inconnue) | Implémenté · relecture formateur requise |
| AVC (FAST / VITE + mention BE-FAST, heure de début, aucun médicament, même si les signes disparaissent) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | Aligné ERC 2025 First Aid et PSC 02PR05 | Implémenté · relecture médecin requise |
| Anaphylaxie & stylo auto-injecteur (position, face externe cuisse, suivi 5 min 2e dose selon prescription/médecin) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | ERC 2025 First Aid / Resuscitation Council UK 2025 (absent du PDF PSC 2026) | Implémenté · relecture médecin requise |
| Douleur thoracique (repos : allongée, assise si gêne respiratoire, sinon position la plus confortable ; alerte ; note prudente sur l'aspirine 300 mg sous avis médical) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | Aligné PSC 02PR05 (p. 41) et ERC 2025 (aspirine 300 mg sous accord régulateur) | Implémenté · relecture médecin requise |
| Convulsions (chronomètre, sécuriser, rien dans la bouche, ne pas bloquer, PLS après la crise, appel si ≥ 5 min) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | Assurance Maladie (ameli.fr) et NHS UK (What to do if someone has a seizure) — absent du PDF PSC 2026 et d'ERC 2025 First Aid art. 110752 | Implémenté · relecture médecin requise |
| Hypothermie (manipulation douce, isolement sol, vêtements secs, aucun alcool ni friction ni chaleur brûlante) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | ERC 2025 First Aid (absent du PDF PSC 2026) | Implémenté · relecture médecin requise |
| Coup de chaleur (lieu frais, refroidissement actif immédiat, pas d'antipyrétique, appel si confusion/signes neuro) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | ERC 2025 First Aid (absent du PDF PSC 2026) | Implémenté · relecture médecin requise |
| Intoxication (sécurité sauveteur, conserver emballage, rinçage immédiat eau tempérée avec retrait pendant l'arrosage puis alerte et suivi des consignes des secours si projection chimique, ne jamais faire vomir) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | Centres Antipoison (centres-antipoison.net), NHS UK (Poisoning / Acid and chemical burns) et PSC 02PR07 p. 46 (projection chimique) | Implémenté · relecture médecin requise |
| Traumatismes & plaies (plaie simple vs grave, ne pas retirer objet planté, ne pas mobiliser après choc) | `ExtendedProtocols.kt`, `ProtocolDetailScreen.kt` | Aligné PSC 02PR06 (plaies) / 02PR08 (traumatismes) | Implémenté · relecture formateur requise |
| Brûlures (thermique 10–20 min eau tempérée, chimique rinçage immédiat, électrique couper le courant, critères gravité) | `ExtendedProtocols.kt`, `RecoveryScreen.kt` | Aligné PSC 02PR07 (p. 45-46) | Implémenté · relecture formateur requise |
| PLS (non traumatique ni origine inconnue qui respire normalement, surveillance continue) | `ExtendedProtocols.kt`, `RecoveryScreen.kt` | Aligné ERC 2025 et PSC 02PR04 (p. 37) | Implémenté · relecture formateur requise |

## 3. Points restant à faire valider par un humain

1. Confirmation sur les textes intégraux ERC 2025 (Adult BLS, Paediatric Life Support et First Aid) des 5 fiches absentes du PDF PSC juillet 2026.
2. Formulation française concernant l'aspirine 300 mg en cas de douleur thoracique (actuellement conditionnée explicitement à l'avis du médecin régulateur).
3. Durée de maintien exacte des stylos auto-injecteurs d'adrénaline (3 à 10 s selon les spécialités commercialisées ; le texte renvoie à la notice du stylo).
4. Critères exacts de gravité des brûlures et consignes sur le délai d'appel pour une convulsion (5 min).
5. Validation formelle par un formateur PSC ou un médecin urgentiste sur les textes FR et EN complets, ainsi que sur les schémas vectoriels.
