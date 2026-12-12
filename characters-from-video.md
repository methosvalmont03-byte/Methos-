# Personnages Plants on Fire — relevé de la vidéo de Yann (brouillon)

> **Source :** `workspace/user/media_library/video/5b/5b27531e6587cfaa7fbaad4cb3e663e22038accfcaa2046bcd6686f030544647.mp4`
> (enregistrement d'écran vertical 1268×2756, 59,07 s, HEVC + AAC).
> **Durée analysée :** l'intégralité, 0 s → 59 s (59 images extraites, 1 par seconde).
> **Méthode :** lecture des fiches carte par carte dans la collection du jeu.
> Toutes les capacités ci-dessous viennent du **texte affiché à l'écran**
> (aucune ne vient de l'audio). Les textes sont recopiés tels qu'affichés,
> fautes du jeu comprises (ex. « lance 1 missiles », « Attaquez 6 ennemis »,
> « quantité -1 »).
>
> **Transcription audio : IMPOSSIBLE.** Le modèle local Whisper est absent
> (`~/workspace/models/whisper-small` n'existe pas, aucun paquet whisper
> installé), donc `transcribe_chunks.py` n'a pas pu être utilisé. De plus
> l'audio est quasi-silencieux (volume moyen -66,9 dB, max -28,4 dB) :
> probablement aucune parole exploitable, mais ce n'est pas vérifiable
> sans écoute.
>
> **Statut : BROUILLON.** Ne pas fusionner tel quel dans
> `game-rules-plants-on-fire.md` sans relecture de Yann.

## Résumé

- **52 personnages distincts** montrés dans la vidéo (toute sa collection
  affichée, dans l'ordre : coût 3, puis 5, puis 8).
  - Coût 3 : 17 — Coût 5 : 17 — Coût 8 : 18.
  - Rareté : 23 Légendaire, 21 Épique, 8 Rare.
- **Le deck de Yann (9 cartes) n'est PAS identifiable dans cette vidéo.**
  La vidéo ne montre que la collection, carte par carte ; aucun écran de
  deck n'apparaît. Chaque carte affiche un interrupteur « Oui » en haut à
  droite, présent sur les 52 cartes — sa signification n'est pas
  déterminée, il ne permet donc pas de dire lesquelles des 52 sont dans
  le deck. Yann a confirmé que tous les personnages de la vidéo ne sont
  pas dans son deck.
- La vidéo commence directement sur Domptanier : s'il y a des cartes
  avant dans sa collection, elles ne sont pas visibles.
- Les capacités sont affichées au **rang ★1** (onglet ★1 sélectionné sur
  chaque fiche) ; les chiffres verts changent avec la ★.
- Cartes du wiki absentes de cette vidéo (Yann ne les possède pas ou ne
  les a pas montrées) : **Radisette, Bugloyave, Maître avocat**.
- Chaque fiche montre aussi ATQ, intervalle d'ATQ, cible, niveau,
  variantes possédées (I / II / III, rang S / SS) et une jauge
  « Dépense de carte de sbire » avec un coût « Améliorer » — non relevés
  ici sauf niveau et variantes.

## Coût 3 (17)

### 1. Domptanier — Légendaire, niveau 9
- ATQ 8 · intervalle 2 sec · cible Aléatoire
- Capacité (texte à l'écran) : « Prêt : invoque 2 Cochoustans 1★ Temp. qui héritent de 35 % ATQ. »
- Variantes visibles : I (SS)

### 2. Bébé Litchi — Légendaire, niveau 9
- ATQ 8 · intervalle 0 sec · cible Attaque impossible
- Capacité : « Prêt : se transforme en un sbire aléatoire qui n'est pas dans votre deck (conserve son rang ★ et son ATQ). »
- Variantes visibles : I (S)

### 3. Gourdépine — Légendaire, niveau 9
- ATQ 18 · intervalle 4 sec · cible Première ligne
- Capacité : « Inflige 280 % dégâts à tous les ennemis chaque fois que son capitaine subit des dégâts, mais perd 45 % ATQ (ne peut pas descendre en dessous de 4 ATQ). »

### 4. Champiboum — Légendaire, niveau 8
- ATQ 15 · intervalle 3,5 sec · cible Tout
- Capacité : « Attaque tous les ennemis pour infliger 48 % dégâts. Le capitaine perd 4 % de ses PV max. Seul l'ennemi le plus proche sera attaqué si le capitaine a moins de 4 % PV. »
- 2e effet : « Lorsque vendu : s'il est à 3★, ce sbire répartit équitablement 100 % de son ATQ entre les autres sbires. »

### 5. Grainailleur — Légendaire, niveau 8
- ATQ 8 · intervalle 1,8 sec · cible Première ligne
- Capacité : « Réduit le prix d'achat de 2. Augmente Temp. l'ATQ des Grainailleurs de la boutique de 1 et leur prix d'achat Temp. de 1 pour chaque Grainailleur que vous achetez. »
- Variantes visibles : I (SS)

### 6. Tirelarigot — Légendaire, niveau 7
- ATQ 8 · intervalle 2,2 sec · cible Première ligne
- Capacité : « Prêt : augmente le prix de vente de ce sbire de 1. »

### 7. Vireroulant — Légendaire, niveau 7
- ATQ 0 · intervalle 0 sec · cible Attaque impossible
- Capacité : « Unité d'escouade fulgurante invoqué par ce sbire : quantité -1, dégâts +3 et Bouclier +3. Leur VIT dépl. est également augmentée de +8 % pour chaque tranche de 5 % PV manquants au capitaine ennemi. »

### 8. M. Jardinier — Épique, niveau 8
- ATQ 9 · intervalle 2 sec · cible PV max
- Capacité : « Prêt : octroie +2 ATQ à 1 autres sbires aléatoires. Redonne également 2 PV au capitaine. »
- Variantes visibles : II (SS)

### 9. Camélicopie — Épique, niveau 7
- ATQ 7 · intervalle 1,8 sec · cible Première ligne
- Capacité : « À l'achat : augmente l'ATQ du prochain sbire acheté de 6. »
- Variantes visibles : I (S), II (SS)

### 10. Senticactus — Épique, niveau 7
- ATQ 7 · intervalle 1,5 sec · cible Première ligne
- Capacité : « À chaque fois que vous dépensez des tournepièces, l'ATQ des Senticactus augmente Temp. de 1-2. »
- Variantes visibles : I (SS)

### 11. Chou-Chef — Épique, niveau 7
- ATQ 7 · intervalle 2 sec · cible Première ligne
- Capacité : « Prêt : invoque 1 Chouchous 1★ Temp. avec 8 ATQ. »
- Variantes visibles : I (S)

### 12. Anagangsta — Épique, niveau 7
- ATQ 7 · intervalle 1,8 sec · cible Première ligne
- Capacité : « Ce sbire gagne 9 ATQ supplémentaire lorsqu'il est promu. »
- 2e effet : « Accorde 1 tournepièces à chaque fois que ce sbire est promu. »
- Variantes visibles : I (SS), II (SS)

### 13. Brigail — Épique, niveau 7
- ATQ 7 · intervalle 2 sec · cible Première ligne
- Capacité : « Augmente de 1 le nombre d'Unité d'escouade fulgurante invoquées par ce sbire et leur VIT dépl. de 10 %. »
- 2e effet : « Augmente la VIT dépl. des unités d'escouade fulgurante invoquées par ce sbire de +15 % par seconde. »
- Variantes visibles : I (SS)

### 14. Pop-canon — Rare, niveau 8
- ATQ 9 · intervalle 3 sec · cible PV max
- Capacité : « Tire une salve de 4 balles sur l'ennemi, chacune infligeant 50 % dégâts. »
- Variantes visibles : I (SS), II (SS), III (SS)

### 15. Pom-pom Fleur — Rare, niveau 8
- ATQ 7 · intervalle 3 sec · cible Première ligne
- Capacité : « Aura : augmente de 6 l'ATQ du sbire situé 1 tuile au-dessus. »
- Variantes visibles : I (S)

### 16. Shérif Tatin — Rare, niveau 8
- ATQ 9 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Attaquez 6 ennemis à la fois, infligeant 50 % dégâts. »
- Variantes visibles : I (S), II (SS)

### 17. Patatoum — Rare, niveau 7
- ATQ 5 · intervalle 2,5 sec · cible Première ligne
- Capacité : « À l'achat : octroie 2 actualisations gratuites de la boutique. Les 2 premiers Patatoums de chaque match coûtent 1 de moins. »
- Variantes visibles : I (S)

## Coût 5 (17)

### 18. Astrolorchidée — Légendaire, niveau 8
- ATQ 10 · intervalle 2 sec · cible Première ligne
- Capacité : « Prêt : augmente l'ATQ de 1 sbires gelés aléatoires de la boutique de +5. S'il n'y en a pas, augmente alors l'ATQ de ce sbire de +5. »
- Variantes visibles : I (SS)

### 19. Carnivorus — Légendaire, niveau 8
- ATQ 18 · intervalle 1,5 sec · cible Première ligne
- Capacité : « Jusqu'à 2 sbires Temp. peuvent être dévorés chaque tour, gagnant 3 ATQ pour chacun. »
- Variantes visibles : I (SS)

### 20. Courge Sans-tête — Légendaire, niveau 8
- ATQ 10 · intervalle 2 sec · cible Première ligne
- Capacité : « Aura : ce sbire gagne +6 ATQ tous les 10 % PV manquants au capitaine. »
- Variantes visibles : I (SS)
- Note : le wiki donnait +5/10/20/60 selon la ★ ; à ★1 l'écran affiche +6 (niveau 8).

### 21. Citrijito — Légendaire, niveau 8
- ATQ 6 · intervalle 3 sec · cible Première ligne
- Capacité : « À l'achat d'un sbire : augmente l'ATQ de 1 sbire aléatoire de 2-3. »
- Variantes visibles : I (SS)

### 22. Pimenquiseur — Légendaire, niveau 8
- ATQ 10 · intervalle 2 sec · cible Première ligne
- Capacité : « Déploiement : rétrograde le rang ★ du sbire sélectionné de 1 (Écho 1 fois) mais lui accorde 20 % de l'ATQ de Pimenquiseur. »
- Variantes visibles : I (SS)

### 23. Mage Violette — Légendaire, niveau 7
- ATQ 18 · intervalle 4 sec · cible Attaque impossible
- Capacité : « Magique (4 s) : lance 1 missiles magiques sur des ennemis aléatoires, infligeant des dégâts équivalents à 50 % de l'ATQ. Lance 1 missiles supplémentaires pour chaque sbire du même rang ★ sur le terrain. »

### 24. Chou Pâtissier — Épique, niveau 9
- ATQ 12 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Prêt : fait apparaître du pain sur une tuile vide. Augmente l'ATQ du sbire qui le mange de 5. S'il n'y a pas de tuiles vides, le lance plutôt à un sbire aléatoire. »

### 25. Gingembro — Épique, niveau 8
- ATQ 10 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Quand un sbire est invoqué, 3 autres sbires aléatoires Temp. gagnent ATQ +1-2. »

### 26. Tourbifeuille — Épique, niveau 7
- ATQ 13 · intervalle 0 sec · cible Attaque impossible
- Capacité : « Magique (5 s) : transfère les 1 unités d'escouade fulgurante avec le plus de PV du terrain à l'ennemi, avec 30 % de leur PV max. Ce sbire reçoit Sommeil. »
- Variantes visibles : I (SS)

### 27. LaBanane — Épique, niveau 7
- ATQ 10 · intervalle 3 sec · cible Aléatoire
- Capacité : « Les attaques rebondissent contre les ennemis 5 fois, infligeant 22 % dégâts de moins à chaque rebond. »

### 28. Glaçille — Épique, niveau 7
- ATQ 13 · intervalle 3 sec · cible Première ligne
- Capacité : « Attaque les ennemis sur une petite zone, infligeant 25 % dégâts et les ralentissant de 28 % pendant 3 s. »
- Variantes visibles : I (S)

### 29. Mathémelon — Épique, niveau 7
- ATQ 10 · intervalle 2 sec · cible Première ligne
- Capacité : « Déploiement : augmente l'ATQ du sbire sélectionné de 6 (la puissance augmente de 1 pour chaque achat au cours du match). »
- Variantes visibles : I (SS)

### 30. Physaluminis — Épique, niveau 7
- ATQ 13 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Lorsque ce sbire est promu, il gagne +3 ATQ pour chaque tuile vide sur le terrain et augmente l'ATQ de tous les autres sbires de +3. »
- Variantes visibles : I (S)

### 31. Tam-tareau — Rare, niveau 8
- ATQ 9 · intervalle 3 sec · cible Première ligne
- Capacité : « Aura : augmente l'ATQ de tous les sbires adjacents de 4. »
- Variantes visibles : I (S)

### 32. Fourouge — Rare, niveau 8
- ATQ 12 · intervalle 2,2 sec · cible Première ligne
- Capacité : « Quand un sbire est promu, Fourouge gagne 2 ATQ. »
- 2e emplacement : « Pas encore dévoilé » (capacité verrouillée / non dévoilée).
- Variantes visibles : I (S)

### 33. Tournegardien — Rare, niveau 8
- ATQ 7 · intervalle 3 sec · cible Première ligne
- Capacité : « Prêt : tournepièces +1. Les 4 premiers Tournegardiens de chaque match coûtent 1 de moins. »

### 34. Bombarcarotte — Rare, niveau 7
- ATQ 12 · intervalle 3 sec · cible Première ligne
- Capacité : « Lors du Déploiement de ce sbire ou quand un sbire est promu, placez sur le terrain 1 bombes carotte avec 130 % de l'ATQ de ce sbire. Elles explosent pour infliger des dégâts de zone lorsqu'un ennemi les touche. »
- Variantes visibles : I (S)

## Coût 8 (18)

### 35. Serpomme — Légendaire, niveau 9
- ATQ 18 · intervalle 4 sec · cible Première ligne
- Capacité : « Les ennemis sont corrodés en arrivant sur le terrain, subissant des dégâts équivalents à 20 % de l'ATQ de Serpomme toutes les 1,8 s. Les ennemis avec Bouclier perdent 2 effets Bouclier à la place des dégâts. »

### 36. Arbre de lumière — Légendaire, niveau 8
- ATQ 90 · intervalle 0,25 sec · cible Attaque impossible
- Capacité : « 10 Mana max, 10 Coût en mana : attaque 1 ennemis aléatoires. L'Arbre de lumière gagne +1 Mana pour chaque attaque de sbires d'autres types. »

### 37. Sagecajou — Légendaire, niveau 8
- ATQ 5 · intervalle 2 sec · cible Première ligne
- Capacité : « Prêt : copie 28 % de l'ATQ du sbire avec l'ATQ la plus élevée (autre que lui-même) en tant que bonus d'ATQ Temp. »
- Variantes visibles : I (SS)

### 38. Magedragore — Légendaire, niveau 8
- ATQ 18 · intervalle 2 sec · cible Première ligne
- Capacité : « Octroie +20 % ATQ aux sbires Temp. invoqués (jamais moins que +15). »

### 39. Bouffraise — Légendaire, niveau 8
- ATQ 18 · intervalle 2 sec · cible Première ligne
- Capacité : « Déploiement : invoque 3 clones de ce sbire. S'il n'y a aucune tuile vide, augmente l'ATQ d'un autre sbire aléatoire de 60 % de l'ATQ de Bouffraise à la place. »

### 40. Rosépinoir — Légendaire, niveau 8
- ATQ 25 · intervalle 3 sec · cible Première ligne
- Capacité : « Prêt : Temp. rétrograde 2 sbires ennemis de -1★. »

### 41. Fougeresse — Légendaire, niveau 7
- ATQ 10 · intervalle 3 sec · cible Première ligne
- Capacité : « Prêt : augmente l'ATQ des autres sbires de 2 (seulement 1 de chaque copie). Sinon, donne +4 ATQ s'il n'y a aucune copie de tout type sur le terrain. »

### 42. Aubergénie — Légendaire, niveau 7
- ATQ 22 · intervalle 1,6 sec · cible Première ligne
- Capacité : « Chaque tournepiece donne ATQ +4 aux Aubergines de la boutique. Le prix d'achat est équivalent aux tournepièces possédées actuellement (1 minimum). »

### 43. Chef piquant — Légendaire, niveau 7
- ATQ 18 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Prêt : augmente l'ATQ des sbires de la boutique de +2-3. »

### 44. Sorsifera — Légendaire, niveau 7
- ATQ 0 · intervalle 0 sec · cible Attaque impossible
- Capacité : « Accorde Bouclier +1 aux 10 premières unités d'escouade fulgurante alliées invoquées. »
- 2e effet : « À leur mort, les unités d'escouade fulgurante alliées accordent un bouclier +0-1 à des unités d'escouade fulgurante aléatoires. »

### 45. Alchimignon — Épique, niveau 8
- ATQ 19 · intervalle 1,6 sec · cible Première ligne
- Capacité : « Déploiement : augmente Temp. l'ATQ du sbire sélectionné de 70. »
- Variantes visibles : I (S)

### 46. Brigland — Épique, niveau 7
- ATQ 16 · intervalle 2 sec · cible Première ligne
- Capacité : « Déploiement : vole de l'ATQ aux sbires de la boutique, gagnant 100 % ATQ. »

### 47. Muguettine — Épique, niveau 7
- ATQ 10 · intervalle 2 sec · cible Première ligne
- Capacité : « 4 sbires aléatoires obtiennent 1-2 ATQ quand un sbire est promu. »
- Variantes visibles : I (S)

### 48. Dame Tulipe — Épique, niveau 7
- ATQ 16 · intervalle 1,8 sec · cible Première ligne
- Capacité : « Aura : augmente l'ATQ de Dame Tulipe de +3 pour chaque tournepiece dépensée pendant ce tour. »
- Variantes visibles : I (S)

### 49. Chef-corsé — Épique, niveau 7
- ATQ 15 · intervalle 1,6 sec · cible Première ligne
- Capacité : « Déploiement : augmente l'ATQ du sbire sélectionné de 12 et dépense toutes les tournepièces, chacune augmentant son ATQ de 3. »
- Variantes visibles : I (SS)

### 50. Tournebanquier — Épique, niveau 7
- ATQ 10 · intervalle 2,5 sec · cible Première ligne
- Capacité : « Prêt : invoque 1 sbires aléatoires valant 3 ou 5 du même rang ★. Ils héritent 50 % de l'ATQ de Tournebanquier. »
- Variantes visibles : I (S)

### 51. Pastèclor — Épique, niveau 7
- ATQ 42 · intervalle 2 sec · cible PV max
- Capacité : « Inflige 250 % dégâts au boss ennemi. »
- Variantes visibles : I (S)

### 52. Miroitant — Épique, niveau 5
- ATQ 16 · intervalle 0 sec · cible Attaque impossible
- Capacité : « Clone les 4 premières unités d'escouade fulgurante chaque tour et les transfère à l'adversaire. Les clones ont 10 % des PV originels. »
- Variantes visibles : I (SS)

## Ce qui n'a pas pu être vérifié

- **Transcription audio :** impossible (modèle Whisper local absent ;
  audio quasi-silencieux de toute façon). Aucune capacité ne vient de
  l'audio ; tout vient du texte affiché.
- **Deck de Yann (9 cartes) :** non identifiable dans cette vidéo
  (aucun écran de deck ; l'interrupteur « Oui » est présent sur les 52
  cartes). Il faudra que Yann indique ses 9 cartes, ou envoie une vidéo
  de l'écran du deck.
- **Cartes avant Domptanier :** la vidéo commence directement dessus ;
  d'éventuelles cartes précédentes ne sont pas visibles.
- **Type de fusion (Large / Haute / Unique / Plafonnée) :** non indiqué
  sur les fiches ; à déduire des capacités ou à confirmer avec Yann.
- **Capacités aux rangs ★2 / ★3 :** seul l'onglet ★1 était affiché ;
  les valeurs aux rangs supérieurs ne sont pas relevées ici.
- **Fourouge :** 2e capacité « Pas encore dévoilé » — inconnue.
- Les lectures ont été faites sur des captures à 1 image/s ; 17 fiches
  dont le texte était ambigu ont été relues en gros plan pour confirmer.
  Les autres ont été lues sur les planches contact (résolution moitié) :
  une relecture ponctuelle reste possible si un chiffre semble faux.

## Complément du 12 déc. 2026 — 18 personnages manquants

La vidéo ne montrait que 52 des 70 personnages possédés (compteur du
jeu : « Possédé(es) : 70/79 »). Relevés sur les captures de la
collection envoyées par Yann le 12 déc. 2026 ; capacités prises sur
plantsonfire.wiki (voir abilities-missing-18.md) :

- Coût 3 : Radisette, Maître avocat, Prinçounet, Sœur Cerise,
  Bugloyave, Potibonbon
- Coût 5 : Frérots orange, Grenadier, Pissenlion, Fantôrchidée,
  Cacahuètage, Pipistrelloux, Bardoignon, Dragardien, Carotier,
  Rosalier
- Coût 8 : Roi citrouille, Tomatomiseur

Radisette, Maître avocat et Bugloyave sont donc bien dans la
collection de Yann (contrairement à ce que la vidéo laissait penser).
Total : 70 possédés + 9 non possédés = 79 personnages, comme dans le
jeu. Miniatures des 79 découpées des mêmes captures
(CharacterThumbs.kt). Orthographe corrigée : Vireroultant.
