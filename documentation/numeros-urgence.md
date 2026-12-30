# Numéros d'urgence internationaux hors ligne

Date de mise à jour : 29 décembre 2026.

## 1. Principe appliqué

Les numéros d'urgence dépendent désormais du **pays**, jamais de la langue du téléphone. La langue (`fr` / `en`) sert uniquement aux libellés d'interface.

Aucune permission de localisation ni permission réseau n'est ajoutée : tout est embarqué hors ligne dans `shared/src/commonMain/kotlin/fr/sauve/app/engine/EmergencyDirectory.kt` (70 pays).

## 2. Règle de résolution

La fonction `EmergencyDirectory.resolve(manualIso, systemCountryIso)` applique strictement cet ordre de priorité :

1. **Choix manuel** mémorisé localement (`SharedPreferences` sur Android, `NSUserDefaults` sur iOS, clé `emergency_country`) depuis l'écran « Urgences monde » (`EmergencyDirectoryScreen`).
2. **Code région système** (`systemCountryCode()` : `Locale.getDefault().country` sur Android, `NSLocaleCountryCode` sur iOS).
3. **Repli honnête** : si le pays est absent ou inconnu, l'appli affiche le `112` avec la mention factuelle « 112 : numéro d'urgence européen (UE). Choisissez votre pays hors Union. » — elle ne présente plus le `15` français comme universel.

## 3. Sources et couverture (70 pays)

- **Europe — 27 États membres UE** : *Your Europe — FAQ Emergencies* (`https://europa.eu/youreurope/citizens/travel/security-and-emergencies/emergency/faq/index_en.htm`) et EENA pour le `112`, complétés par les numéros nationaux de secours médicaux et pompiers lorsque distincts (ex. France `15`/`18`/`112`/`114` SMS, Autriche `144`/`122`, Italie `118`/`115`, Pologne `999`/`998`, Grèce `166`/`199`, Hongrie `104`/`105`, Croatie `194`/`193`, Tchéquie et Slovaquie `155`/`150`, Lettonie `113`).
- **Europe hors UE (10 pays)** : Suisse (`144`/`118`/`112`), Royaume-Uni (`999`/`112`), Norvège (`113`/`110`/`112`), Islande (`112`), Turquie (`112`), Ukraine (`103`/`101`/`112`), Serbie (`194`/`193`/`112`), Bosnie-Herzégovine (`124`/`123`/`112`), Albanie (`127`/`128`/`112`), Monténégro (`124`/`123`/`112`).
- **Amériques (9 pays)** : États-Unis, Canada, Mexique (`911`), Brésil (`192`/`193`), Argentine (`107`/`100`/`911`), Chili (`131`/`132`), Colombie (`123`/`119`), Pérou (`106`/`116`), Costa Rica (`911`/`118`).
- **Afrique (8 pays)** : Maroc (`15`/`112`), Tunisie (`190`/`198`), Algérie (`14`), Sénégal (`1515`/`18`), Côte d'Ivoire (`185`/`180`), Afrique du Sud (`10177`/`112`), Égypte (`123`/`180`), Kenya (`999`/`112`).
- **Asie & Océanie (12 pays)** : Japon (`119`), Corée du Sud (`119`/`112`), Chine (`120`/`119`), Inde (`108`/`101`/`112`), Australie (`000`/`112`), Nouvelle-Zélande (`111`), Singapour (`995`, sans SMS police `70999` afin de ne pas confondre avec le secours médical), Thaïlande (`1669`/`199`), Vietnam (`115`/`114`/`112`), Indonésie (`119`/`113`/`112`), Malaisie (`999`/`994`/`112`), Philippines (`911`).
- **Moyen-Orient (4 pays)** : Israël (`101`/`102`), Émirats arabes unis (`998`/`997`/`112`), Arabie saoudite (`997`/`998`/`911`), Liban (`140`/`175`/`112`).

## 4. Limites connues et suite

- Les **territoires français d'outre-mer** ne disposent pas encore d'entrées distinctes (à vérifier et ajouter avec sources officielles préfectures/DGSCGC).
- Le **widget Android** (`SosWidget.kt`) lit la préférence `emergency_country` (ou la région système, repli `112` UE) et se rafraîchit à chaque changement de pays ; son rendu et son ouverture d'appel restent à valider sur appareil physique.
- Le **widget Swift iOS** (`SauveWidget.swift`) affiche un libellé neutre (« Appeler secours » / « Emergency call ») cohérent avec le numéro résolu par `MainViewController.emergencyNumber()` ; le partage du pays choisi manuellement via un App Group reste à ajouter et tester sur iPhone.
- L'appli ouvre le composeur système (`ACTION_DIAL` / `tel:`) et l'application SMS (`smsto:` / `sms:`) sans appeler à la place de la personne.
- Une vérification périodique des numéros nationaux hors UE est recommandée avant chaque publication majeure.
