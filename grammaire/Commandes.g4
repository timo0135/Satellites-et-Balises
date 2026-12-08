// Syntaxe concrete du langage de commandes.
// Les noms de comportements, d'instruments et de couleurs sont de simples
// identifiants : en ajouter un ne change pas la grammaire (voir Registre).
grammar Commandes;

programme
    : instruction* EOF
    ;

instruction
    : 'creer' 'satellite' nom=ID paramSatellite* ';'?                      # creerSatellite
    | 'creer' 'balise' nom=ID paramBalise* ';'?                            # creerBalise
    | 'supprimer' nom=ID ';'?                                              # supprimer
    | 'vider' ';'?                                                         # vider
    | 'equiper' nom=ID instruments+=ID (',' instruments+=ID)* ';'?         # equiper
    | 'desequiper' nom=ID instruments+=ID (',' instruments+=ID)* ';'?      # desequiper
    | 'changer' nom=ID 'deplacement' specification ';'?                    # changerDeplacement
    | 'changer' nom=ID 'orbite' specification ';'?                         # changerOrbite
    | 'placer' nom=ID coordonnee+ ';'?                                     # placer
    | 'remonter' nom=ID ';'?                                               # remonter
    | 'colorer' nom=ID couleur=(ID | COULEUR) ';'?                         # colorer
    | 'avancer' NOMBRE ';'?                                                # avancer
    | 'repeter' NOMBRE '{' instruction* '}' ';'?                           # repeter
    ;

paramSatellite
    : coordonnee
    | 'orbite' specification
    ;

paramBalise
    : coordonnee
    | 'memoire' NOMBRE
    | 'deplacement' specification
    ;

coordonnee
    : axe=('longitude' | 'altitude') NOMBRE
    ;

specification
    : ID ('(' (NOMBRE (',' NOMBRE)*)? ')')?
    ;

ID          : [a-zA-Z_] [a-zA-Z0-9_]* ;
NOMBRE      : '-'? [0-9]+ ('.' [0-9]+)? ;
COULEUR     : '#' HEXA HEXA HEXA HEXA HEXA HEXA ;
COMMENTAIRE : '//' ~[\r\n]* -> skip ;
ESPACE      : [ \t\r\n]+ -> skip ;

fragment HEXA : [0-9a-fA-F] ;
