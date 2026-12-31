# Analyse concurrentielle : Sauve face aux références du secourisme mobile

Date : 29 décembre 2026.

Ce comparatif évalue Sauve par rapport aux trois applications de référence du secourisme citoyen : **Croix-Rouge « L'appli qui sauve »** (historiquement portée en France et convergeant vers le projet universel), **IFRC First Aid** (Fédération internationale des Sociétés de la Croix-Rouge et du Croissant-Rouge) et **Staying Alive** (alerte citoyenne arrêt cardiaque et cartographie DAE).

## 1. Tableau de parité fonctionnelle

| Capacité | Croix-Rouge « L'appli qui sauve » | IFRC First Aid | Staying Alive | Sauve (branche `goal/sauve-roadmap-concurrence`) |
|---|---|---|---|---|
| Fonctionnement 100 % hors ligne | Oui (après téléchargement) | Oui (contenu préchargé) | Partiel (guides hors ligne, carte et alertes en ligne) | Oui, zéro permission réseau |
| Compte / traceurs / publicité | Non requis (selon versions) | Optionnel (progression) | Compte requis pour les alertes | Aucun compte, zéro traceur, zéro pub |
| Triage rapide avant geste | Parcours « J'agis » | Parcours par situation | Orienté arrêt cardiaque | Triage binaire ≤ 3 questions (`TriageScreen`) |
| Couverture protocoles courants | Large (malaises, plaies, brûlures, catastrophes) | Très large (urgences, catastrophes, psychologique) | Arrêt cardiaque / DAE | 13 fiches / 10 protocoles interactifs (RCP, étouffement, hémorragie, PLS, brûlures, AVC FAST-VITE, anaphylaxie, douleur thoracique, convulsions, hypothermie, coup de chaleur, intoxication, traumatismes/plaies) |
| Sélecteur Adulte / Enfant / Nourrisson | Oui | Oui | Centré adulte / RCP | Oui, explicite avec cycle 30:2 adulte et 15:2 enfant/nourrisson |
| Métronome RCP + guidage DAE | Limité / selon écran | Guidage intégré | Oui (référence) | Instrument `Canvas` 110 BPM, son/haptique/voix, guidage DAE 3 étapes |
| Chronologie RCP / DAE pour le SAMU | Non | Non | Journal d'intervention limité au mode alerte | Oui, horodatage auto (début RCP, appel, relais 2 min, DAE posé, chocs, reprise) + ligne « Bilan secours » |
| Numéros d'urgence internationaux | Orienté France | Oui (multi-pays) | Selon pays couvert | Oui, 70 pays hors ligne, priorité choix manuel > région système > repli 112 UE |
| Révisions hors crise | Quiz ludiques et modules | Parcours + badges | Non centré révision | 6 scénarios calmes de 3 min + entraînement RCP 2 min sur coussin, zéro gamification |
| Résilience synthèse vocale (TTS) | Variable selon appareil | Variable | Guidage vocal simple | Détection moteur absent, muet, init lente, perte focus audio + bandeau visuel de repli |
| Carte collaborative DAE & alertes citoyen sauveteur | Non | Non | Oui (cœur du produit) | Non (choix assumé hors ligne, zéro réseau ni géolocalisation) |
| Prévention catastrophes naturelles | Oui (« Catakit », inondations, tempêtes) | Oui | Non | Non (hors périmètre « urgence vitale et gestes citoyens ») |
| Validation institutionnelle / médicale | Oui (Croix-Rouge française) | Oui (IFRC / GFARC) | Oui (partenaires SAMU/secours) | En attente (relecture formateur PSC / médecin urgentiste requise) |

## 2. Forces différenciantes de Sauve

- **Sobriété absolue sous stress** : aucune inscription, aucune fenêtre de démarrage, aucune gamification, aucune permission réseau ni GPS.
- **Zéro distraction et accessibilité vérifiable** : interface « Carnet de terrain × Objet-Outil » sans ombres ni cartes empilées, cibles tactiles ≥ 48 dp, police `fontScale = 2.0`, contrastes WCAG 2.2 AA vérifiés automatiquement en clair et en sombre.
- **Repli TTS fiable** : bandeau visuel permanent dès que la voix est coupée, absente, lente ou interrompue par un appel.
- **Chronologie horodatée SAMU/15** utilisable même sans réseau cellulaire de données.
- **Logiciel libre (MPL-2.0)**, transparent sur ses sources (`documentation/conformite-referentiels.md`) et ses limites.

## 3. Écarts assumés (hors périmètre)

- **Cartographie DAE et réseau Citoyen Sauveteur** : ces fonctions nécessitent internet, un serveur, un compte et la géolocalisation en arrière-plan. Elles contredisent le principe directeur de Sauve (100 % hors ligne, zéro permission réseau). Pour être alerté en tant que citoyen sauveteur, *Staying Alive* reste complémentaire.
- **Modules de catastrophes naturelles (Catakit, météo)** : volontairement écartés pour conserver une ouverture rapide et une hiérarchie visuelle minimale en urgence.

## 4. Écart critique à combler avant toute revendication de parité complète

La **validation médicale et pédagogique humaine** par un formateur PSC certifié ou un médecin urgentiste reste le principal avantage des applications institutionnelles (Croix-Rouge, IFRC, Staying Alive). Tant que cette relecture n'est pas réalisée et signée, Sauve reste un aide-mémoire libre transparent sur son statut de validation.
