# Revue en roleplay et allègement — Sauve (janvier 2027)

## Personas joués

1. **Témoin sous stress, une main, hors réseau** : doit atteindre l'appel local ou l'arrêt cardiaque en un appui, sans élément secondaire qui retarde le geste.
2. **Personne au calme qui révise** : lance une révision de 3 minutes ou un entraînement RCP de 2 minutes sans crainte de déclencher un vrai appel.
3. **Lecteur en `fontScale = 2f` ou thème sombre OLED** : lit les instructions courtes, sans éblouissement ni bouton hors écran.

## Constats (statique, à valider sur captures Paparazzi)

| Zone | Constat | Risque / état |
| --- | --- | --- |
| Charte UI (`shared/.../ui/`) | **0 `Card`**, **0 ombre**, **0 dégradé**, **0 coin > 4 dp** détectés dans le scan statique | Conforme à l'esprit Carnet de terrain × Objet-Outil |
| `HomeScreen.kt` | Les 4 urgences vitales et les appels directs sont placés en haut avec filets fins, cibles `>= 48 dp` et retours haptiques | Bon point : aucun obstacle avant l'urgence |
| `HomeScreen.kt:200-238` | `ExtendedProtocols.ALL` liste tous les protocoles complémentaires en plein écran juste sous les 4 urgences vitales, repoussant `Réviser / Guide / Entraînement` en bas du défilement | Piste d'allègement (à arbitrer avant changement de hiérarchie clinique) : regrouper les protocoles secondaires dans un bloc repliable clairement libellé pour que l'écran d'accueil tienne plus vite en une vue, sans cacher les 4 urgences ni les appels |
| `HomeScreen.kt` | `ReviewPrompt` déjà présent dans `app/.../feedback/ReviewPrompt.kt` | Vérifié : ne jamais l'appeler dans un parcours d'urgence |

## Garde-fou médical respecté

Aucun geste, délai ni consigne de secourisme n'a été modifié dans cette passe (aucune modification sans source officielle citée dans `docs/sources.html` et `docs/en/sources.html`). Les fiches restent signalées comme non encore validées par un formateur certifié.
