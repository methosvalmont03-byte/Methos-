# AI Gamer — v2 (v1.2)

Refonte de l'interface et apprentissage plus rapide. Aucune nouvelle fonction IA ou jeu : c'est la même app, plus simple à utiliser.

## v1.5.0 — actions déduites : achats et renouvellements sans les appuis

Le diagnostic v1.4.0 a tranché (capture de Yann, 12 déc. 2026) : service Gestes en cours, clics vus 10, touches vues 0, actions 0. Les appuis bruts ne parviennent jamais au service d'accessibilité sur son Xiaomi — voie morte. En revanche la reconnaissance boutique fonctionne sur le téléphone : 178 analyses en une session, Bugloyave reconnu à 77 %, Gingembro incertain à 35 % (personnage pâle). La v1.5.0 déduit donc les actions des changements d'état de la boutique : une carte reconnue avec confiance disparaît d'un emplacement (autres inchangés) → achat, confirmé à l'analyse suivante ou en fin de phase boutique (un glisser annulé ne compte pas) ; au moins 2 emplacements changent pour d'autres personnages reconnus sans devenir vides → renouvellement. Chaque événement est enregistré comme un Tap à la position de l'emplacement ou du bouton renouveler : actions, séquences et zones bougent enfin. Journal : « Actions déduites : N (dernier : achat Bugloyave) ». Garde-fou ajouté avant le push (testé hors-ligne sur la vidéo de partie de Yann, 35 images de boutique) : geler ou griser une carte fait chuter son score comme un achat, mais un emplacement acheté est vraiment vide — densité de contours de la découpe ≈ 3, contre ≥ 15 pour une carte présente (gelée, grisée ou normale). Un achat n'est donc candidat que si l'emplacement est vide au sens des contours (seuil 8), pas seulement non reconnu. La référence boutique est effacée en phase combat pour ne pas confondre le tour suivant avec un renouvellement.

## v1.4.0 — reconnaissance boutique : l'app commence à voir le jeu

Premier pas vers la compréhension de la partie (demandé par Yann le 12 déc. 2026 : « on peut pas déjà avancer sur le sujet ? »). Pendant l'apprentissage, chaque capture gardée est analysée : si l'écran montre la boutique (bouton orange « Prêt(e) ») et qu'elle a changé, les 3 cartes sont découpées et reconnues parmi les 9 personnages du deck coché, par comparaison aux miniatures (corrélation masquée : fond de rareté, badge, flèche et niveau masqués, pondération par saturation). Méthode validée hors-ligne sur la vidéo d'une partie entière de Yann : 10/18 cartes reconnues du premier coup parmi les 79, en basse résolution ; échecs sur Rosalier (pâle sur gris), cartes gelées et grisées. Sur le téléphone : capture ~3x plus nette et seulement 9 candidates. Résultat affiché dans le Journal (« Boutique reconnue : Domptanier (77 %), … », « ? » si score < 45 %) pour vérification en direct. Observation seulement, aucune action automatique. Le plateau (figurines 3D) n'est pas reconnu : il sera suivi via les achats/placements. Nouveau fichier ShopRecognizer.kt ; CharacterThumbs expose les miniatures en Bitmap brut ; LearningRecorder appelle l'analyse dans saveFrame (protégée par try/catch).

## v1.3.1 — correctif : plantage en pleine partie

Yann a installé la v1.3.0, joué, l'app est montée à 40 % puis a planté : ConcurrentModificationException dans LearningRecorder.sequenceCount(). Cause : le voyant d'autonomie comptait les séquences en parcourant la liste des captures depuis l'écran principal, pendant que le fil de capture ajoutait des images à la même liste. Correctif : les séquences sont comptées au fur et à mesure dans un compteur atomique (liveSequences), plus aucun parcours de liste depuis un autre fil. sessionStartMillis passe aussi en @Volatile.

## v1.3.0 — liste complète : 79 personnages, avec miniatures

Yann s'est aperçu qu'il manquait des personnages : sa collection affiche « Possédé(es) : 70/79 », la 1re vidéo n'en montrait que 52. Les 18 manquants (coût 3 : Radisette, Maître avocat, Prinçounet, Sœur Cerise, Bugloyave, Potibonbon ; coût 5 : Frérots orange, Grenadier, Pissenlion, Fantôrchidée, Cacahuètage, Pipistrelloux, Bardoignon, Dragardien, Carotier, Rosalier ; coût 8 : Roi citrouille, Tomatomiseur) sont ajoutés, capacités relevées sur le wiki plantsonfire.wiki (abilities-missing-18.md, valeurs de toutes les ★, à vérifier dans le jeu). La liste fait maintenant 79 personnages : 70 possédés + 9 non possédés, comme dans le jeu. Et chaque personnage a sa miniature dans l'écran « Mon deck », découpée des captures de la collection de Yann (CharacterThumbs.kt, images en base64 dans le code). Correction au passage : « Vireroultant » (et non Vireroulant).

## v1.2.9 — écran « Mon deck » : l'app sait ce que tu joues

Le deck change souvent, donc il se choisit dans l'app au lieu d'être codé en dur. Nouvel écran « Mon deck » (bouton sous le titre) : les 61 personnages relevés des vidéos de Yann (52 possédés + 9 non possédés), listés par coût (3, 5, 8) avec leur capacité. Yann coche ses 9 cartes (3 de coût 3, 3 de coût 5, 3 de coût 8 — règle du jeu appliquée, avec message si on dépasse). Le choix est sauvé sur le téléphone (DeckStore, SharedPreferences) : quand le deck change, il recoche, sans nouvelle version de l'app. Les personnages non obtenus sont grisés, avec un bouton « Je l'ai obtenu » pour les débloquer. C'est ce deck que le futur mode automatique lira pour savoir ce que Yann joue. Inclut aussi le diagnostic de la v1.2.8 (touches/clics vus dans le Journal).

## v1.2.8 — diagnostic : l'app affiche ce qu'elle voit vraiment

La v1.2.7 n'a toujours rien compté (1910 captures, 0 action après 25 min de jeu). Au lieu de deviner encore, la v1.2.8 affiche dans la carte Journal : service Gestes en cours oui/non, touches vues, clics vus, actions enregistrées. Une partie suffit pour savoir où ça bloque : si les touches restent à 0, le service ne reçoit rien du tout.

## v1.2.7 — les appuis dans le jeu sont devinés à partir de l'écran qui change

La v1.2.6 comptait les appuis sur les boutons Android (VIEW_CLICKED), mais Plants on Fire dessine tout lui-même et n'envoie AUCUN événement de clic, même pour « Match classé » : après 10 parties en v1.2.6, 3353 captures, toujours 0 action. La v1.2.7 observe donc chaque appui à l'écran (TOUCH_INTERACTION_START, sans position) et retrouve la zone touchée en regardant quelle partie de l'écran a changé juste après l'appui (centre des cases 16×9 qui ont changé). Les clics Android, quand il y en a, gardent leur position exacte et ne sont pas comptés deux fois. Un appui sans effet visible à l'écran n'est pas compté (il n'apprend rien de toute façon).

## v1.2.6 — les appuis de l'utilisateur sont enfin comptés + bouton flottant arrondi

**Correction d'un vrai bug :** avant, les appuis de l'utilisateur dans le jeu n'étaient jamais enregistrés. `GestureService.onAccessibilityEvent()` était vide : seules les actions exécutées PAR l'app étaient comptées. Résultat après 11 minutes de jeu : 709 captures, 0 action, 0 séquence, 0 zone — le voyant restait bloqué à 40 %. Maintenant, chaque appui sur un bouton / menu du jeu est enregistré comme un Tap à sa position. Limite : un appui directement sur la scène 3D du jeu (pas de vue Android) ne produit pas d'événement de clic et ne sera pas vu.

**Bouton flottant :** arrondi (forme pilule) au lieu de rectangulaire, même taille qu'avant, avec le petit pourcentage d'autonomie affiché en dessous (« 40 % », texte 12sp, rafraîchi toutes les secondes).

## Voyant d'autonomie — rouge / vert (nouveau, v1.2)

Dans la carte « Jeu automatique », un gros voyant dit si l'IA a assez vu pour être autonome :
- 🟢 **Vert — « IA prête à être autonome »** : les 5 conditions sont remplies.
- 🔴 **Rouge — « IA pas encore prête »** : l'écran liste exactement ce qu'il manque, avec une barre de progression en %.

Les 5 conditions (totaux cumulés sur toutes les sessions, pas seulement la dernière) :
1. 200 captures gardées
2. 100 actions
3. 50 séquences « avant action → après action »
4. 10 minutes d'apprentissage au total
5. 5 zones différentes touchées à l'écran

Les totaux sont sauvés dans `learning/totals.json` et survivent aux redémarrages de l'app. Attention : le voyant vert ne lance rien tout seul, le mode automatique reste « Bientôt » tant que le moteur de décision n'est pas prêt.

## Ce qui a changé (avant → après)

1. **Écran illisible → carte État claire** : un gros interrupteur ARMÉ / ARRÊTÉ (vert / rouge) et une phrase simple qui dit ce qui manque, au lieu du texte rouge en monospace.
2. **4 boutons dans le désordre → mise en route en 3 étapes** : Accessibilité, Affichage par-dessus, Armer. Une coche verte quand c'est fait, une progression « Étape X / 3 », et un seul bouton « Continuer » qui ouvre la prochaine étape manquante.
3. **Statuts en liste de texte → petites pastilles** OK / À faire, en un coup d'œil.
4. **Apprentissage en plusieurs boutons → 1 seul bouton** : « Apprendre en jouant » démarre la capture et l'enregistrement des actions en même temps ; « Arrêter » résume la session (captures, actions, durée).
5. **Zone de test en plein écran → section « Test » repliée**, à ouvrir seulement quand on en a besoin. Le bouton STOP flottant, lui, ne change pas.

## Pourquoi ça apprend plus vite

L'IA locale apprend la dynamique du jeu plus vite parce que :

1. **Images + actions liées** : chaque capture est horodatée et liée à l'action juste avant et juste après (tap / swipe et sa position).
2. **Pas de doublons** : seules les images qui changent vraiment sont gardées (détection de changement d'écran).
3. **Séquences avant → après** : les captures sont regroupées en séquences « avant action → après action », pour que l'entraînement voie la cause et l'effet. Un résumé `session_summary.json` (actions les plus fréquentes, zones les plus touchées) est écrit à chaque session.

Tout reste local, sur le téléphone : aucun serveur, aucun modèle externe.

## Comment installer depuis GitHub

1. Mets ce projet sur GitHub (dépôt public ou privé).
2. Va dans l'onglet **Actions** du dépôt.
3. Ouvre le dernier run **Build APK**, puis télécharge l'artefact **AIGamer-v2-debug** (fichier `app-debug.apk`).
4. Sur ton téléphone, ouvre l'APK et autorise l'installation. Si besoin, autorise « Installer des apps inconnues » pour ton navigateur / gestionnaire de fichiers.

L'APK n'est **pas** compilé ici : il est construit par GitHub Actions à chaque push.

## Utiliser l'app en 3 étapes

1. **Active le service d'accessibilité** (bouton « Continuer », étape 1).
2. **Autorise l'affichage par-dessus** (étape 2, pour le bouton STOP flottant).
3. **Arme** (étape 3). Ensuite, tout s'arrête immédiatement avec le gros bouton rouge STOP.

Pour apprendre : appuie sur **« Apprendre en jouant »**, joue, puis **« Arrêter »** pour voir le résumé de la session. Le mode automatique reste « Bientôt ».

## Sécurité (inchangée)

Aucune action (tap / swipe) n'est possible tant que l'app n'est pas ARMÉE, et STOP coupe tout immédiatement (gestes, capture, apprentissage).
