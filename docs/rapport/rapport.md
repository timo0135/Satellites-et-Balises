# Satellites et balises

Rapport de projet, Master 2, Conception Objet

Timothée Benchergui et Kevin Tambon

## 1. Présentation

Le sujet demande une application qui simule des balises en mer et des satellites. Les balises se déplacent, font des mesures, remontent à la surface et envoient leurs données à un satellite. Il faut aussi voir la simulation et pouvoir la sauvegarder pour la reprendre plus tard.

Nous avons réalisé l'application en Java, avec Nicellipse pour l'affichage. Nous avons avancé par versions, chacune marquée par un tag dans le dépôt Git : d'abord le déplacement et les vues, puis les instruments et la mémoire, puis la communication, et enfin la sauvegarde.

![L'application, reprise d'une sauvegarde pendant un transfert](images/application.png)

Les cas d'utilisation sont les suivants. Il n'y a qu'un acteur, la personne qui utilise l'application.

![Diagramme de cas d'utilisation](images/cas-utilisation.png)

## 2. Organisation générale

Le code est découpé en paquetages. La règle que nous avons essayé de respecter est que le modèle ne connaît ni la vue, ni la sauvegarde. Il dépend seulement du petit mécanisme d'événements.

![Dépendances entre paquetages](images/paquetages.png)

| Paquetage | Rôle |
|---|---|
| `model` | le monde simulé et ses règles |
| `eventHandler` | envoi des événements, repris de notre TP |
| `vue` | fenêtre, dessin des entités, journal |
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

## 5. Sauvegarde et reprise

### 5.1 Principe

Nous avons utilisé le patron Memento. L'état de la simulation est copié dans des objets qui ne contiennent que des données, puis écrit dans un fichier.

![Diagramme de classes de la persistance](images/classes-persistance.png)

- `Archiviste` fabrique le mémento à partir de la simulation, et reconstruit une simulation à partir d'un mémento.
- `Sauvegarde` écrit et relit le fichier.
- `Catalogue` indique, pour chaque comportement, instrument et mesure, comment lire ses valeurs et comment le recréer.

### 5.2 Ce qui est conservé

L'instant courant, les entités et leur ordre, les positions, les orbites et déplacements, les activités, les instruments, le contenu des mémoires, les données reçues par les satellites, la disponibilité et les transferts avec leur avancement.

Il faut aussi conserver les états internes, sans quoi la reprise n'est pas exacte : le sens d'un déplacement vertical, la position dans l'oscillation d'un sinusoïdal, le compteur de pas entre deux relevés et la descente en cours.

La traînée des entités, le journal et la vitesse d'animation ne sont pas conservés, car ils ne font pas partie de la simulation.

### 5.3 Les relations entre objets

Un transfert référence une balise et un satellite. Dans le fichier, nous enregistrons seulement leurs identifiants. À la reprise, on recrée d'abord toutes les entités, puis les transferts, en retrouvant les objets par leur nom. L'ordre des entités est conservé, parce qu'il décide quelle balise est servie en premier.

### 5.4 Moment de la sauvegarde et reprise

![Diagramme de séquence de la sauvegarde et de la reprise](images/sequence-sauvegarde.png)

La sauvegarde se fait toujours entre deux pas. L'animation est mise en pause pendant le choix du fichier, donc ce qui est enregistré est ce qui est affiché. La simulation rouverte démarre en pause.

### 5.5 Les choix et leurs limites

Dans le patron Memento d'origine, c'est l'objet lui-même qui crée son mémento. Nous avons préféré le faire de l'extérieur avec l'`Archiviste`, pour que le modèle ne sache rien de la sauvegarde. En contrepartie, nous avons dû ajouter des accesseurs et des constructeurs de reprise, ce qui expose un peu plus l'intérieur des classes.

Pour le fichier, nous utilisons la sérialisation Java, mais seulement sur les mémentos. Cela évite d'ajouter une bibliothèque. Un filtre refuse à la lecture toute autre classe. Le défaut est que le fichier n'est pas lisible, et qu'un changement des mémentos peut rendre les anciennes sauvegardes inutilisables.

Le fichier est d'abord écrit sous un nom temporaire puis renommé, pour ne pas abîmer une sauvegarde existante si l'écriture échoue.

## 6. Faire évoluer l'application

Le sujet insiste sur ce point. Voici ce qu'il faut faire pour les ajouts les plus probables.

| Ajout | Classes à écrire | À déclarer |
|---|---|---|
| un déplacement | une classe `Deplacement` | `Catalogue` |
| une orbite | une classe `Orbite` | `Catalogue` |
| un instrument et sa donnée | un `Instrument`, une `Mesure` | `Catalogue` (les deux) |
| une activité | une classe `Activite` | `Catalogue`, et la transition qui y mène |
| une vue sur les événements | un `SimulationListener` | l'enregistrer auprès de l'`EventHandler` |

Dans ces cas la simulation ne change pas. Une nouvelle sorte d'entité demande plus de travail : une vue, un mémento, et un cas dans l'`Archiviste`.

## 7. Tests et démonstration

Les tests sont dans le dossier `test`. Nous n'avons pas utilisé de bibliothèque de test, une petite classe `Verif` suffit. Ils se lancent avec :

```
./lancer-tests.sh
```

| Point demandé par le sujet | Classe de test |
|---|---|
| plusieurs satellites et balises, diversité des déplacements | `TestDeplacements` |
| plusieurs instruments, mesures de natures différentes, mémoire | `TestMesures` |
| conditions de communication et transfert | `TestCommunication` |
| sauvegarde, arrêt complet et reprise | `TestPersistance` |
| liaison entre le modèle et les vues | `TestVues` |

Au total il y a 75 vérifications, qui passent toutes. Les valeurs attendues sont déduites des règles de la simulation, pour détecter une régression.

Pour la persistance, un test copie la simulation à chacun des 400 premiers pas (capture puis restauration) et vérifie qu'un pas de plus donne le même état que sur l'original. Un autre lance une seconde machine virtuelle, qui relit le fichier et continue, et compare le résultat avec une simulation jamais arrêtée.

Les boutons et les fenêtres de choix de fichier ne sont pas testés automatiquement.

Le scénario de démonstration de la reprise se fait en deux lancements. Le premier s'arrête pendant un transfert, le second le termine.

```
javac -d out $(find src -name '*.java')
java -cp out app.DemoSauvegarde sauver
java -cp out app.DemoSauvegarde reprendre
```

L'application se lance avec `app.Main`, suivi éventuellement d'un fichier `.sauvegarde`.

## 8. Limites et pistes

- Une balise prend le premier satellite libre à portée, pas forcément celui qui restera le plus longtemps. Un transfert peut donc être interrompu alors qu'un autre choix aurait marché.
- Les balises sont servies dans leur ordre de création, une balise peut attendre longtemps.
- Un nouveau type doit être déclaré dans le `Catalogue`, sinon il ne peut pas être sauvegardé.
- Quelques endroits testent le type d'une activité avec `instanceof`.
- La largeur du monde est fixée à 1000 dans l'application.

## 9. Conclusion

La simulation, la visualisation et la reprise sont réalisées. Ce que nous retenons surtout, c'est que séparer le modèle de tout le reste dès la première version nous a permis d'ajouter ensuite la communication et la sauvegarde sans réécrire ce qui existait.
