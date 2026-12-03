# Flous — Mon argent, mon quotidien

Combien reste-t-il dans mon portefeuille après mes achats ? L’application suit les dépenses en dinars tunisiens (TND) et propose une liste de tâches, en français et hors ligne.

**Android 6.0 ou version ultérieure** · [Télécharger l’APK v1.0.0](https://github.com/FediMechergui/Flous/releases/download/v1.0.0/Flous-v1.0.0.apk)

Le [rapport de projet (Word, 6 pages)](docs/Flous_Rapport_ISIMa.docx) et la [soutenance (PowerPoint, 10 diapositives)](docs/Flous_Soutenance_ISIMa.pptx) présentent les besoins, la conception UML, les trois interfaces et les tests de Flous.

## Les trois écrans

| Portefeuille | Dépenses | Mes tâches |
|:---:|:---:|:---:|
| [![Portefeuille affichant un solde de 130,500 TND](docs/captures/portefeuille.png)](docs/captures/portefeuille.png) | [![Historique du sandwich et du ticket de bus](docs/captures/depenses.png)](docs/captures/depenses.png) | [![Liste de trois tâches, dont une cochée](docs/captures/taches.png)](docs/captures/taches.png) |

Captures de l’APK signé sur un émulateur Android 15 (API 35), avec des données fictives.

- **Portefeuille.** Enregistrer le montant de départ. Le solde disponible et le total dépensé s’actualisent après chaque ajout ou suppression.
- **Dépenses.** Saisir un libellé, un montant et une catégorie parmi Repas, Trajet, Loisir et Autre. Une dépense supérieure au solde est refusée. Toucher une ligne puis confirmer sa suppression pour rendre le montant disponible.
- **Mes tâches.** Ajouter une tâche, toucher sa ligne pour la cocher ou la décocher, ou faire un appui long pour la supprimer après confirmation.

Les montants sont calculés en millimes entiers. La saisie accepte le point et la virgule, avec trois décimales au maximum. Les données restent en mémoire pendant la session et se réinitialisent quand Android arrête le processus.

## Installer

Télécharger `Flous-v1.0.0.apk` sur le téléphone, ouvrir le fichier puis suivre les indications d’Android. Avec un appareil de test connecté et le débogage USB activé, on peut installer le même fichier depuis un ordinateur.

```sh
adb install -r Flous-v1.0.0.apk
```

## Compiler depuis les sources

Ouvrir la racine du projet dans Android Studio. Le projet utilise un JDK 17 ou 21, le SDK Android 35, le plugin Android 8.7.3 et Gradle 8.9. Le wrapper fourni télécharge sa distribution vérifiée au premier lancement. Pour une compilation en ligne de commande, renseigner `ANDROID_HOME` ou le chemin du SDK dans `local.properties`.

| Système | Commande de compilation et d’analyse |
|---|---|
| Windows (PowerShell) | `.\gradlew.bat assembleDebug lintDebug` |
| Linux ou macOS | `./gradlew assembleDebug lintDebug` |

L’APK de développement se trouve dans `app/build/outputs/apk/debug/app-debug.apk`. Les scripts `build-apk.ps1` et `build-apk.sh` permettent aussi de le copier à la racine sous le nom `Flous-debug.apk`. La tâche `assembleRelease` génère un APK de publication à signer avec une clé privée.

## Vérifications

Les 20 vérifications du modèle Java se lancent avec `bash tests/run.sh`. Sous PowerShell, utiliser les commandes suivantes avec un JDK.

```powershell
javac -encoding UTF-8 -d test-out app/src/main/java/tn/flous/app/Session.java tests/SessionTest.java
java -cp test-out tn.flous.app.SessionTest
```

Le parcours sur émulateur part de 150,000 TND. Un sandwich à 12,500 TND et un ticket de bus à 7,000 TND laissent 130,500 TND. Un achat de 200 TND est refusé. Supprimer le sandwich après confirmation porte le solde à 143,000 TND. Le parcours vérifie aussi l’ajout, le changement d’état et la suppression de tâches, ainsi que leur état au retour sur l’écran.

## Structure du projet

Les trois activités Java (`MainActivity`, `ExpensesActivity`, `TasksActivity`) partagent le modèle `Session`. Les interfaces XML utilisent les composants Android natifs. Les deux listes s’appuient sur `ListView` et `ArrayAdapter`. Les activités communiquent par des `Intent` explicites. L’application fonctionne sans compte, base de données, permission Internet ni bibliothèque applicative externe.
