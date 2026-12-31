# Feuille de route de Sauve

> Dernière mise à jour : 29 décembre 2026.

Ce document distingue explicitement ce qui est **prouvé** (code livré, tests automatisés, CI, captures) de ce qui **reste à valider** (relecture médicale/formateur, appareils physiques, soumission store).

## 1. Parité fonctionnelle hors ligne (chantiers réalisés sur branche)

- [x] **Protocoles ERC 2025 / PSC juillet 2026** : sélecteur explicite Adulte (> 8 ans) / Enfant (1–8 ans) / Nourrisson (< 1 an) avec cycle 30:2 adulte et 15:2 enfant/nourrisson, DAE pédiatrique, étouffement différencié par âge, et 10 protocoles interactifs (AVC FAST/VITE, anaphylaxie / stylo auto-injecteur, douleur thoracique, convulsions, hypothermie, coup de chaleur, intoxication, traumatismes/plaies, brûlures, PLS) ainsi que 13 fiches dans le guide. Prouvé par `CprProtocolAndTimelineTest`, `ExtendedProtocolsTest`, `FirstAidDataCommonTest` et `FirstAidTest`.
- [x] **Triage d'urgence rapide (≤ 3 questions binaires)** : parcours « Que se passe-t-il ? » (conscience, respiration, hémorragie, étouffement) avec appel direct et routage immédiat (`TriageEngine`, `TriageScreen`). Prouvé par `TriageEngineTest`.
- [x] **Chronologie RCP / DAE pour les secours** : guidage DAE 3 étapes adapté au profil, horodatage automatique (début RCP, appel, relais 2 min, DAE posé, chocs, reprise/pause) et ligne « Bilan secours » lisible pour le SAMU/15 (`AedGuidedSheet`, `CprTimelinePanel`). Prouvé par `CprProtocolAndTimelineTest`.
- [x] **Annuaire hors ligne des numéros d'urgence (70 pays)** : priorité choix manuel > région système > repli honnête `112` UE, zéro permission réseau/GPS (`EmergencyDirectory`, `EmergencyDirectoryScreen`). Prouvé par `EmergencyDirectoryTest`.
- [x] **Révisions calmes hors ligne (3 min)** : 6 scénarios sans gamification (aucun score, badge ni minuteur stressant) reliés au rappel trimestriel `ReviewReminder` et à l'entraînement RCP 2 min sur coussin (`CalmPracticeEngine`, `CalmPracticeScreen`). Prouvé par `CalmPracticeEngineTest`.
- [x] **Résilience TTS hors ligne** : détection moteur absent, voix muette, initialisation lente, perte/reprise de focus audio et bandeau visuel de repli (`SpeechResilienceController`, `SpeechEngine`, `IosSpeech`, `SpeechStatusBanner`). Prouvé par `SpeechResilienceTest`.
- [x] **Documentation concurrentielle et sources** : `documentation/analyse-concurrents.md`, `documentation/conformite-referentiels.md`, `documentation/numeros-urgence.md`, `docs/sources.html`, `docs/en/sources.html`.

## 2. Interface, ergonomie & qualité

- [x] **Design system « Carnet de terrain × Objet-Outil »** : zéro `Card`/ombre, rayons ≤ 4 dp, un seul accent, thèmes clair et sombre WCAG 2.2 AA (`SauveDesignContrastTest`), typographie Serif / Sans / Mono, instruments `Canvas` (accueil et métronome RCP 110 BPM) avec retour haptique.
- [x] **Exclusions PR #30 respectées** : le mode noir OLED pur et les commandes fixes de la PR #30 (`Theme.kt`, `ContrastTest.kt`, `EmergencyProtocols.kt`, `EmergencyProtocolsTest.kt`, `EmergencyCommandBar.kt`) n'ont pas été modifiés afin d'éviter tout conflit.
- [x] **Qualité automatisée en CI** : `testReleaseUnitTest`, `:shared:testDebugUnitTest`, `:app:lintDebug`, `detekt`, `ktlintCheck` et `:shared:koverVerify` (seuil minimal `minBound(12)` dans `shared/build.gradle.kts`).
- [x] **Captures multi-langues et accessibilité** : Paparazzi (`fr`/`en`, clair/sombre, `fontScale = 1.0` et `2.0`) et émulateur Android avec inspection visuelle et vérification des arbres XML.
- [x] **Première release étiquetée sur GitHub** (`v1.0.0`, `v1.0.1`, `v1.0.2`, novembre 2026).

## 3. Ce qui reste à valider (hors périmètre automatisé)

- [ ] **Relecture médicale et pédagogique** : validation complète de toutes les consignes (FR et EN), des écarts ERC 2025 / PSC 2026 (notamment technique nourrisson 2 pouces vs 2 doigts, aspirine 300 mg sur avis médical, durées d'auto-injecteurs) et des illustrations vectorielles par un formateur PSC certifié ou un médecin urgentiste.
- [ ] **Tests sur appareils physiques Android** : moteurs TTS constructeurs variés (hors ligne, démarrage à froid, interruption appel entrant réel), haptique, lisibilité en plein soleil, TalkBack complet, et alignement du widget `SosWidget` sur le pays choisi manuellement.
- [ ] **Tests sur iPhone réel / simulateur** : audio du métronome (bouton silencieux actif), `AVSpeechSynthesizer`, `UIImpactFeedbackGenerator`, WidgetKit et partage App Group du pays choisi.
- [ ] **Vérification des territoires français d'outre-mer** dans l'annuaire international.
- [ ] **Soumission stores** : F-Droid, Google Play (production) et Apple App Store / TestFlight (compte Apple Developer, signature).
