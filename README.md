# Satellites et balises

Simulation de balises en mer et de satellites, en Java : déplacement, mesures,
envoi des données, affichage et sauvegarde.

Projet de Master 2, Conception Objet, par Timothée Benchergui et Kevin Tambon.

## Rapport et documentation

| Document | Emplacement |
|---|---|
| **Rapport (PDF)** | [docs/rapport/rapport.pdf](docs/rapport/rapport.pdf) |
| Rapport (source Markdown) | [docs/rapport/rapport.md](docs/rapport/rapport.md) |
| Diagrammes UML du rapport | [docs/rapport/diagrammes/](docs/rapport/diagrammes/) (sources PlantUML), [docs/rapport/images/](docs/rapport/images/) (images) |
| Contenu de chaque version | [v1](docs/v1.md), [v2](docs/v2.md), [v3](docs/v3.md), [v4](docs/v4.md) |
| Diagrammes de classes par version | `docs/*.puml` |

Chaque version a aussi son tag Git (`v1` à `v4`).

## Prérequis

Un JDK 25. Il n'y a aucune bibliothèque à installer : Nicellipse est déjà dans
`src/nicellipse`.

## Lancer le projet

Toutes les commandes se tapent à la racine du projet (macOS ou Linux).

Compiler :

```bash
javac -d out/app $(find src -name '*.java')
```

Lancer la démonstration :

```bash
java -cp out/app app.Main
```

Dans la fenêtre, **Sauvegarder…** enregistre la simulation dans un fichier
`.sauvegarde` et **Ouvrir…** en recharge un. La simulation rechargée est en
pause : cliquer sur **Lecture**.

On peut aussi ouvrir une sauvegarde dès le lancement (remplacer le nom du
fichier par le vôtre) :

```bash
java -cp out/app app.Main ma-simulation.sauvegarde
```

### Depuis IntelliJ IDEA

Ouvrir le dossier, marquer `src` comme dossier de sources (et `test` comme
dossier de tests), choisir un JDK 25, puis lancer `app.Main`.

## Démonstration de la sauvegarde sans fenêtre

Deux lancements séparés : le premier enregistre pendant un transfert puis
quitte, le second relit le fichier et continue la simulation.

```bash
java -cp out/app app.DemoSauvegarde sauver
```

```bash
java -cp out/app app.DemoSauvegarde reprendre
```

## Lancer les tests

Le script compile tout puis exécute les tests, sans ouvrir de fenêtre :

```bash
sh lancer-tests.sh
```

## Organisation des dossiers

| Dossier | Contenu |
|---|---|
| `src/app` | points d'entrée (`Main`, `DemoSauvegarde`) |
| `src/model` | la simulation : balises, satellites, déplacements, communication |
| `src/vue` | l'affichage |
| `src/persistance` | sauvegarde et reprise |
| `src/eventHandler` | le système d'événements |
| `src/nicellipse` | bibliothèque graphique Nicellipse (licence MIT) |
| `test` | les tests |
