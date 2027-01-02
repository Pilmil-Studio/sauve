# Revue en roleplay et allègement — Sauve (janvier 2027)

## Personas joués

1. **Témoin sous stress, une main, hors réseau (1re ouverture)** : doit atteindre l'appel local ou l'arrêt cardiaque en un appui, sans menu, compte ni contenu secondaire qui retarde le geste.
2. **Personne au calme qui révise** : lance un scénario d'entraînement court ou un essai du métronome 110 bpm sans crainte de déclencher un vrai appel d'urgence.
3. **Lecteur en `fontScale = 2f`, TalkBack ou thème sombre OLED** : lit les consignes étape par étape et les annonces d'accessibilité sans éblouissement ni bouton hors écran.

## Tableau d'élagage et constats sourcés

| Zone / fichier | Constat | Risque / effet | Statut |
| --- | --- | --- | --- |
| Charte UI (`shared/src/commonMain/kotlin/fr/sauve/app/ui/`) | **0 `Card`**, **0 ombre**, **0 dégradé**, **0 coin > 4 dp** dans le scan statique | Conforme à la charte Carnet de terrain × Objet-Outil | Vérifié statiquement (OK) |
| `shared/src/commonMain/kotlin/fr/sauve/app/ui/HomeScreen.kt:97` et `HomeInstrumentCanvas.kt:53-54` vs `engine/TriageEngine.kt:5,31` | Les commentaires et la description d'accessibilité parlent de « triage en 3 questions » (`3-question triage`), alors que `TriageEngine` prévoit **au plus 4 questions** binaires | Écart factuel sur l'annonce TalkBack pour un utilisateur non voyant | Proposé pour correction prioritaire (remplacer par « triage rapide » / « quick triage » ou « au plus 4 questions ») |
| `shared/src/commonMain/kotlin/fr/sauve/app/ui/HomeScreen.kt:201-203` | `ExtendedProtocols.ALL` hors `PLS` et `BURNS` (déjà accessibles dans la 4e catégorie d'urgence, lignes 185–192) affiche les autres protocoles complémentaires juste sous les 4 urgences vitales, repoussant `Réviser / Guide / Entraînement` en bas du défilement | Allonge le parcours d'accueil sur petit écran | Proposé pour validation produit (regrouper dans un bloc repliable clairement libellé, sans masquer les 4 urgences, `PLS`/`BURNS` ni les appels) |
| `app/src/main/java/fr/sauve/app/feedback/ReviewPrompt.kt:10` | Déjà présent sur `main` | Doit rester hors de tout parcours d'urgence et inactif sans renvoi hors ligne validé | Vérifié (règle pure) |
| Consignes ERC 2025 / PSC juillet 2026 (`docs/sources.html`, `docs/en/sources.html`) | Fiches sourcées mais non encore relues par un formateur certifié | Invariant clinique/sécurité | Intouchable sans source officielle ni relecture humaine |

## Garde-fou médical respecté

Aucun geste, délai ni consigne de secourisme n'a été modifié dans cette passe. Sauve ne remplace pas une formation aux premiers secours, et la relecture des consignes par un formateur ou un médecin reste ouverte.
