# Satellites et balises

Rapport de projet, Master 2, Conception Objet

Timothée Benchergui et Kevin Tambon

## 1. Présentation

Le sujet demande une application qui simule des balises en mer et des satellites. Les balises se déplacent, font des mesures, remontent à la surface et envoient leurs données à un satellite. Il faut aussi voir la simulation, la construire avec un langage de commandes, et pouvoir la sauvegarder pour la reprendre plus tard.

Nous avons réalisé l'application en Java, avec Nicellipse pour l'affichage et ANTLR pour le langage. Nous avons avancé par versions, chacune marquée par un tag dans le dépôt Git : d'abord le déplacement et les vues, puis les instruments et la mémoire, puis la communication, puis le langage, et enfin la sauvegarde.

![L'application, reprise d'une sauvegarde pendant un transfert](images/application.png)

Les cas d'utilisation sont les suivants. Il n'y a qu'un acteur, la personne qui utilise l'application.

![Diagramme de cas d'utilisation](images/cas-utilisation.png)

## 2. Organisation générale

Le code est découpé en paquetages. La règle que nous avons essayé de respecter est que le modèle ne connaît ni la vue, ni le langage, ni la sauvegarde. Il dépend seulement du petit mécanisme d'événements.

![Dépendances entre paquetages](images/paquetages.png)

| Paquetage | Rôle |
|---|---|
| `model` | le monde simulé et ses règles |
| `eventHandler` | envoi des événements, repris de notre TP |
| `vue` | fenêtre, dessin des entités, journal, console |
| `langage` | analyse et exécution des commandes |
| `persistance` | sauvegarde et reprise |
| `app` | lancement et démonstrations |
| `nicellipse` | composants graphiques, bibliothèque externe sous licence MIT |

Cette séparation nous a servi plusieurs fois. Par exemple, les tests du modèle tournent sans ouvrir de fenêtre, et nous avons pu ajouter le journal sans modifier la simulation.

## 3. Le modèle de la simulation

### 3.1 Le monde et le temps

Nous avons choisi un monde en deux dimensions vu de côté. La longitude est l'axe horizontal et l'altitude l'axe vertical : 0 correspond à la surface, les valeurs négatives sont sous l'eau et les satellites sont au-dessus. Cette vue permet de voir en même temps la profondeur des balises et la position des satellites. Le monde est circulaire pour représenter le tour de la Terre.

Le temps avance par pas. Un appel à `Simulation.tick()` fait un pas. Nous avons préféré cela à un temps réel avec des threads : le résultat ne dépend pas de la machine, on peut écrire des tests avec des valeurs précises, et on sait exactement à quel moment sauvegarder.

### 3.2 Les classes

![Diagramme de classes du modèle](images/classes-modele.png)

`Simulation` contient les entités (identifiées par leur nom) et les transferts en cours. `Balise` et `Satellite` héritent de `Entite`, qui regroupe l'identifiant, la position et la méthode `mettreAJour`.

Pour les comportements, nous avons utilisé la composition plutôt que l'héritage. Si nous avions fait des sous-classes comme `BaliseVerticale` ou `BaliseSinusoidale`, une balise n'aurait pas pu changer de déplacement en cours de route, et il aurait fallu une classe pour chaque combinaison. Une balise possède donc un `Deplacement` et un satellite une `Orbite`, que l'on peut remplacer (patron Strategy).

### 3.3 Les activités d'une balise

Une balise alterne entre plusieurs activités. Nous avons utilisé le patron State : chaque activité sait ce qu'elle fait pendant un pas (`agir`) et quelle activité vient après (`suivante`).

![Diagramme d'états d'une balise](images/etats-balise.png)

- En collecte, la balise suit son déplacement et fait un relevé tous les 10 pas. Quand la mémoire est pleine, elle remonte.
- En remontée, elle ne suit plus son déplacement, elle monte vers la surface.
- En transmission, elle attend en surface qu'un transfert vide sa mémoire.
- Ensuite elle redescend à la profondeur qu'elle avait quittée, sans mesurer, puis recommence.

L'intérêt est d'éviter une grande méthode pleine de `if` dans `Balise`. Pour ajouter une activité, on écrit une classe et on change la transition concernée.

Nous avons séparé le déplacement de l'activité parce que ce sont deux choses différentes : le déplacement dit comment la balise explore, l'activité dit ce qu'elle est en train de faire.

### 3.4 Les instruments et les mesures

Une balise peut avoir zéro, un ou plusieurs instruments. Un `Instrument` reçoit un `Contexte` (position et instant) et renvoie une `Mesure`. Chaque type de donnée est une sous-classe de `Mesure`, car elles n'ont pas les mêmes valeurs : un courant a une vitesse et une direction, une température a une seule valeur. La date et le lieu sont dans la classe mère puisqu'ils servent à interpréter n'importe quelle mesure.

Les valeurs sont calculées avec des formules simples qui dépendent de la profondeur et du temps. Elles ne sont pas réalistes, mais elles sont toujours les mêmes d'une exécution à l'autre, ce qui est pratique pour tester.

La mémoire a une capacité fixée à la création de la balise, comptée en nombre de mesures. Elle n'écrase jamais rien.

### 3.5 La communication

Les balises et les satellites ne se connaissent pas. C'est `GestionnaireCommunication` qui regarde, à chaque pas, quelles balises attendent et quels satellites peuvent leur répondre (patron Mediator). Sans lui, il aurait fallu que chaque balise parcoure les satellites, ou l'inverse.

Les conditions sont les suivantes :

- la balise est en surface et a des données ;
- le satellite est disponible, il ne traite qu'un transfert à la fois ;
- l'écart horizontal est au plus de 100, en prenant le plus court chemin sur le monde circulaire.

Un transfert est un objet à part (`Transfert`), car il dure plusieurs pas : 2 mesures par pas.

![Diagramme d'états d'un transfert](images/etats-transfert.png)

Nous avons décidé que les données ne quittent la balise qu'à la fin. Si le satellite sort de portée avant, le transfert est abandonné et rien n'est perdu. La contrepartie est qu'il faut tout recommencer.

Le diagramme suivant montre ce qui se passe pendant un pas. L'ordre est important : d'abord toutes les entités bougent, ensuite on cherche les communications possibles, et enfin les transferts avancent.

![Diagramme de séquence d'un pas de temps](images/sequence-pas-de-temps.png)

## 4. La visualisation

### 4.1 Relation avec le modèle

La vue est prévenue par des événements. Au début nous utilisions un simple Observer, puis nous avons repris le mécanisme vu en TP : chaque événement est une classe, et la vue s'enregistre auprès de l'`EventHandler` pour ceux qui l'intéressent. La simulation envoie l'événement sans savoir qui le reçoit.

![Diagramme de classes de la vue](images/classes-vue.png)

Il y a un événement par fait : entité ajoutée, supprimée ou déplacée, mesure effectuée, activité changée, transfert démarré, terminé ou interrompu, et pas de temps écoulé. `SimulationListener` donne une méthode vide pour chacun, un écouteur ne redéfinit que ce qu'il utilise.

Deux vues écoutent la même simulation : la vue graphique (`VueSimulation`) et le journal (`VueLog`). Les vues lisent le modèle mais ne le modifient pas.

### 4.2 Ce que l'on voit

| Information demandée | Représentation |
|---|---|
| déplacements | position et traînée |
| activité d'une balise | couleur du voyant : vert, orange ou bleu |
| équipements | pastilles T, S, C, B sous la balise |
| remplissage de la mémoire | jauge à côté de la balise |
| communication possible | faisceau sous le satellite, vert s'il est libre, orange s'il est occupé |
| transfert en cours | liaison animée avec le pourcentage |

Le détail d'une entité s'affiche au survol. Pour associer un type d'entité à sa vue, `VueSimulation` utilise un registre de fabriques, ce qui évite des tests de type dans le code d'affichage.

L'animation est un `Timer` Swing. Tout s'exécute sur le même fil, donc la vue ne lit jamais le modèle pendant qu'il est modifié.

## 5. Le langage de commandes

### 5.1 La représentation abstraite

Nous avons commencé par définir ce qu'est un programme, indépendamment de la façon de l'écrire. Un `Programme` est une liste d'`Instruction`. Il y a une classe (un `record`) par instruction, par exemple `CreerBalise`, `Equiper` ou `Avancer`. `Repeter` contient elle-même des instructions (patron Composite). Un comportement est décrit par une `Specification`, c'est-à-dire un nom et des nombres.

![Diagramme de classes du langage](images/classes-langage.png)

Cette représentation peut être construite directement en Java, comme dans `app.ExempleAbstrait`. C'est comme cela que nous l'avons essayée avant d'avoir une syntaxe.

### 5.2 La syntaxe concrète

```
creer satellite S1 longitude 0 altitude 220 orbite circulaire(3)
creer balise B1 longitude 150 altitude -60 memoire 20 deplacement horizontal(0.8)
equiper B1 thermometre, salinometre
colorer B1 rouge
repeter 3 { avancer 10 }
```

Les autres instructions sont `supprimer`, `vider`, `desequiper`, `changer ... deplacement`, `changer ... orbite`, `placer` et `remonter`. Les paramètres de `creer` sont facultatifs et dans n'importe quel ordre.

Les noms de déplacements, d'instruments et de couleurs ne sont pas des mots-clés de la grammaire. Ce sont de simples identifiants que `Registre` transforme en objets. Pour ajouter un instrument, on n'a donc pas besoin de régénérer l'analyseur.

### 5.3 L'analyse et l'interprétation

![Diagramme de séquence de l'exécution d'une commande](images/sequence-commande.png)

La grammaire est dans `grammaire/Commandes.g4`. Nous avons utilisé ANTLR, conseillé par le sujet : il génère l'analyseur lexical et syntaxique, et il donne la position des erreurs. `ConstructeurAst` transforme ensuite l'arbre d'ANTLR en notre représentation. Le reste de l'application ne dépend donc pas d'ANTLR.

L'`Interpreteur` est un visiteur, sur le modèle de celui vu en TP : une classe `Visiteur` avec des méthodes vides, que l'on redéfinit. Un second visiteur, `Afficheur`, réécrit un programme en texte. L'avantage du visiteur est qu'on peut ajouter un traitement sans toucher aux classes des instructions. L'inconvénient est qu'ajouter une instruction oblige à modifier le visiteur, la grammaire et le constructeur.

Pour les erreurs, le texte est entièrement analysé avant d'être exécuté : une faute de syntaxe n'a aucun effet. Une erreur pendant l'exécution (entité inconnue par exemple) arrête le programme à cette ligne, et ce qui a été fait avant reste.

L'interpréteur ne connaît pas la vue. Pour la commande `colorer`, il passe par l'interface `Personnalisation`, que la vue graphique implémente.

### 5.4 Les programmes d'exemple

Le dossier `exemples` contient quatre programmes : création d'entités, changement de comportements, cycle complet jusqu'à la transmission, et personnalisation de l'affichage. Ils se chargent depuis la console de l'application.

## 6. Sauvegarde et reprise

### 6.1 Principe

Nous avons utilisé le patron Memento. L'état de la simulation est copié dans des objets qui ne contiennent que des données, puis écrit dans un fichier.

![Diagramme de classes de la persistance](images/classes-persistance.png)

- `Archiviste` fabrique le mémento à partir de la simulation, et reconstruit une simulation à partir d'un mémento.
- `Sauvegarde` écrit et relit le fichier.
- `Catalogue` indique, pour chaque comportement, instrument et mesure, comment lire ses valeurs et comment le recréer.

### 6.2 Ce qui est conservé

L'instant courant, les entités et leur ordre, les positions, les orbites et déplacements, les activités, les instruments, le contenu des mémoires, les données reçues par les satellites, la disponibilité, les transferts avec leur avancement et les couleurs choisies.

Il faut aussi conserver les états internes, sans quoi la reprise n'est pas exacte : le sens d'un déplacement vertical, la position dans l'oscillation d'un sinusoïdal, le compteur de pas entre deux relevés et la descente en cours.

La traînée des entités, le journal et la vitesse d'animation ne sont pas conservés, car ils ne font pas partie de la simulation.

### 6.3 Les relations entre objets

Un transfert référence une balise et un satellite. Dans le fichier, nous enregistrons seulement leurs identifiants. À la reprise, on recrée d'abord toutes les entités, puis les transferts, en retrouvant les objets par leur nom. L'ordre des entités est conservé, parce qu'il décide quelle balise est servie en premier.

### 6.4 Moment de la sauvegarde et reprise

![Diagramme de séquence de la sauvegarde et de la reprise](images/sequence-sauvegarde.png)

La sauvegarde se fait toujours entre deux pas. L'animation est mise en pause pendant le choix du fichier, donc ce qui est enregistré est ce qui est affiché. La simulation rouverte démarre en pause.

### 6.5 Les choix et leurs limites

Dans le patron Memento d'origine, c'est l'objet lui-même qui crée son mémento. Nous avons préféré le faire de l'extérieur avec l'`Archiviste`, pour que le modèle ne sache rien de la sauvegarde. En contrepartie, nous avons dû ajouter des accesseurs et des constructeurs de reprise, ce qui expose un peu plus l'intérieur des classes.

Pour le fichier, nous utilisons la sérialisation Java, mais seulement sur les mémentos. Cela évite d'ajouter une bibliothèque. Un filtre refuse à la lecture toute autre classe. Le défaut est que le fichier n'est pas lisible, et qu'un changement des mémentos peut rendre les anciennes sauvegardes inutilisables.

Le fichier est d'abord écrit sous un nom temporaire puis renommé, pour ne pas abîmer une sauvegarde existante si l'écriture échoue.

## 7. Faire évoluer l'application

Le sujet insiste sur ce point. Voici ce qu'il faut faire pour les ajouts les plus probables.

| Ajout | Classes à écrire | À déclarer |
|---|---|---|
| un déplacement | une classe `Deplacement` | `Registre`, `Catalogue` |
| une orbite | une classe `Orbite` | `Registre`, `Catalogue` |
| un instrument et sa donnée | un `Instrument`, une `Mesure` | `Registre` (instrument), `Catalogue` (les deux) |
| une activité | une classe `Activite` | `Catalogue`, et la transition qui y mène |
| une vue sur les événements | un `SimulationListener` | l'enregistrer auprès de l'`EventHandler` |

Dans ces cas la simulation et la grammaire ne changent pas. Une nouvelle sorte d'entité demande plus de travail : une vue, un mémento, un cas dans l'`Archiviste` et des instructions dans le langage.

## 8. Tests et démonstration

Les tests sont dans le dossier `test`. Nous n'avons pas utilisé de bibliothèque de test, une petite classe `Verif` suffit. Ils se lancent avec :

```
./lancer-tests.sh
```

| Point demandé par le sujet | Classe de test |
|---|---|
| plusieurs satellites et balises, diversité des déplacements | `TestDeplacements` |
| plusieurs instruments, mesures de natures différentes, mémoire | `TestMesures` |
| conditions de communication et transfert | `TestCommunication` |
| création et modification avec le langage | `TestLangage` |
| sauvegarde, arrêt complet et reprise | `TestPersistance` |
| liaison entre le modèle et les vues | `TestVues` |

Au total il y a 97 vérifications, qui passent toutes. Les valeurs attendues sont déduites des règles de la simulation, pour détecter une régression.

Pour la persistance, un test copie la simulation à chacun des 400 premiers pas (capture puis restauration) et vérifie qu'un pas de plus donne le même état que sur l'original. Un autre lance une seconde machine virtuelle, qui relit le fichier et continue, et compare le résultat avec une simulation jamais arrêtée.

Les boutons et les fenêtres de choix de fichier ne sont pas testés automatiquement.

Le scénario de démonstration de la reprise se fait en deux lancements. Le premier s'arrête pendant un transfert, le second le termine.

```
javac -cp lib/antlr4-4.13.2-complete.jar -d out $(find src -name '*.java')
java -cp out:lib/antlr4-4.13.2-complete.jar app.DemoSauvegarde sauver
java -cp out:lib/antlr4-4.13.2-complete.jar app.DemoSauvegarde reprendre
```

L'application se lance avec `app.Main`, suivi éventuellement d'un programme de commandes ou d'un fichier `.sauvegarde`.

## 9. Limites et pistes

- Une balise prend le premier satellite libre à portée, pas forcément celui qui restera le plus longtemps. Un transfert peut donc être interrompu alors qu'un autre choix aurait marché.
- Les balises sont servies dans leur ordre de création, une balise peut attendre longtemps.
- Il y a deux registres, `Registre` pour le langage et `Catalogue` pour la sauvegarde. Il faut penser aux deux quand on ajoute un type. Les réunir serait une amélioration.
- Quelques endroits testent le type d'une activité avec `instanceof`.
- Les messages d'erreur de syntaxe viennent d'ANTLR et sont en anglais.
- La commande `avancer` s'exécute d'un coup, sans montrer les pas intermédiaires.
- La largeur du monde est fixée à 1000 dans l'application.

## 10. Conclusion

Les quatre objectifs du sujet sont réalisés : la simulation, la visualisation, le langage de commandes et la reprise. Ce que nous retenons surtout, c'est que séparer le modèle de tout le reste dès la première version nous a permis d'ajouter ensuite la communication, le langage et la sauvegarde sans réécrire ce qui existait.
