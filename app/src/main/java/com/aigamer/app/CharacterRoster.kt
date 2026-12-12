package com.aigamer.app

/**
 * Personnage de Plants on Fire, tel que relevé par Yann.
 *
 * Les 79 personnages du jeu : 70 possédés + 9 non possédés
 * (compteur « Possédé(es) : 70/79 » de la collection, vérifié
 * sur captures le 12 déc. 2026).
 *
 * Sources : vidéo de sa collection du 11 déc. 2026 pour 52
 * possédés (characters-from-video.md), 2e vidéo du même jour
 * pour les 9 non possédés (characters-not-owned.md,
 * owned = false), et captures de la collection du 12 déc. 2026
 * pour les 18 possédés manquants dans la 1re vidéo — leurs
 * capacités viennent du wiki plantsonfire.wiki
 * (abilities-missing-18.md), avec les valeurs de toutes les ★,
 * à vérifier dans le jeu. Les autres capacités sont relevées
 * au rang ★1, texte affiché à l'écran.
 * Miniatures : voir CharacterThumbs.kt (découpées des captures).
 * Les personnages non possédés sont affichés grisés dans
 * l'écran Deck, et Yann peut les marquer « obtenu » quand il
 * les débloque.
 */
data class GameCharacter(
    val id: String,
    val name: String,
    val cost: Int,
    val rarity: String,
    val ability: String,
    val owned: Boolean = true
)

object CharacterRoster {

    val all: List<GameCharacter> = listOf(
        // ---- Coût 3 (23) ----
        GameCharacter("domptanier", "Domptanier", 3, "Légendaire", "Prêt : invoque 2 Cochoustans 1★ Temp. qui héritent de 35 % ATQ."),
        GameCharacter("bebe-litchi", "Bébé Litchi", 3, "Légendaire", "Prêt : se transforme en un sbire aléatoire qui n'est pas dans votre deck (conserve son rang ★ et son ATQ)."),
        GameCharacter("gourdepine", "Gourdépine", 3, "Légendaire", "Inflige 280 % dégâts à tous les ennemis chaque fois que son capitaine subit des dégâts, mais perd 45 % ATQ (ne peut pas descendre en dessous de 4 ATQ)."),
        GameCharacter("champiboum", "Champiboum", 3, "Légendaire", "Attaque tous les ennemis pour infliger 48 % dégâts. Le capitaine perd 4 % de ses PV max. Seul l'ennemi le plus proche sera attaqué si le capitaine a moins de 4 % PV. Lorsque vendu : s'il est à 3★, ce sbire répartit équitablement 100 % de son ATQ entre les autres sbires."),
        GameCharacter("grainailleur", "Grainailleur", 3, "Légendaire", "Réduit le prix d'achat de 2. Augmente Temp. l'ATQ des Grainailleurs de la boutique de 1 et leur prix d'achat Temp. de 1 pour chaque Grainailleur que vous achetez."),
        GameCharacter("tirelarigot", "Tirelarigot", 3, "Légendaire", "Prêt : augmente le prix de vente de ce sbire de 1."),
        GameCharacter("vireroulant", "Vireroultant", 3, "Légendaire", "Unité d'escouade fulgurante invoqué par ce sbire : quantité -1, dégâts +3 et Bouclier +3. Leur VIT dépl. est également augmentée de +8 % pour chaque tranche de 5 % PV manquants au capitaine ennemi."),
        GameCharacter("m-jardinier", "M. Jardinier", 3, "Épique", "Prêt : octroie +2 ATQ à 1 autres sbires aléatoires. Redonne également 2 PV au capitaine."),
        GameCharacter("camelicopie", "Camélicopie", 3, "Épique", "À l'achat : augmente l'ATQ du prochain sbire acheté de 6."),
        GameCharacter("senticactus", "Senticactus", 3, "Épique", "À chaque fois que vous dépensez des tournepièces, l'ATQ des Senticactus augmente Temp. de 1-2."),
        GameCharacter("chou-chef", "Chou-Chef", 3, "Épique", "Prêt : invoque 1 Chouchous 1★ Temp. avec 8 ATQ."),
        GameCharacter("anagangsta", "Anagangsta", 3, "Épique", "Ce sbire gagne 9 ATQ supplémentaire lorsqu'il est promu. Accorde 1 tournepièces à chaque fois que ce sbire est promu."),
        GameCharacter("brigail", "Brigail", 3, "Épique", "Augmente de 1 le nombre d'Unité d'escouade fulgurante invoquées par ce sbire et leur VIT dépl. de 10 %. Augmente la VIT dépl. des unités d'escouade fulgurante invoquées par ce sbire de +15 % par seconde."),
        GameCharacter("pop-canon", "Pop-canon", 3, "Rare", "Tire une salve de 4 balles sur l'ennemi, chacune infligeant 50 % dégâts."),
        GameCharacter("pom-pom-fleur", "Pom-pom Fleur", 3, "Rare", "Aura : augmente de 6 l'ATQ du sbire situé 1 tuile au-dessus."),
        GameCharacter("sherif-tatin", "Shérif Tatin", 3, "Rare", "Attaquez 6 ennemis à la fois, infligeant 50 % dégâts."),
        GameCharacter("patatoum", "Patatoum", 3, "Rare", "À l'achat : octroie 2 actualisations gratuites de la boutique. Les 2 premiers Patatoums de chaque match coûtent 1 de moins."),
        // Complément du 12 déc. 2026 (captures de la collection,
        // capacités du wiki plantsonfire.wiki) :
        GameCharacter("radisette", "Radisette", 3, "Légendaire", "Prêt : augmente l'ATQ de ce sbire de 2/4/8/20."),
        GameCharacter("maitre-avocat", "Maître avocat", 3, "Légendaire", "Prêt : augmente Temp. l'ATQ de ce sbire de 80%/80%/80%/120% s'il a 3★."),
        GameCharacter("princounet", "Prinçounet", 3, "Légendaire", "Prêt : si moins de 2★, octroie +1 rang ★. Si 2★ ou plus, rétrograde à 1★."),
        GameCharacter("soeur-cerise", "Sœur Cerise", 3, "Épique", "Octroie aux autres sbires une augmentation d'ATQ de 1/2/4/10 quand ils sont promus."),
        GameCharacter("bugloyave", "Bugloyave", 3, "Épique", "Prêt : augmente Temp. l'ATQ de 3 sbires aléatoires de 2/4/8/20."),
        GameCharacter("potibonbon", "Potibonbon", 3, "Épique", "Déploiement : gagne ATQ +2–6, mais le capitaine perd 5% de ses PV max (la compétence échoue si cela éliminerait le capitaine)."),
        // ---- Coût 5 (27) ----
        GameCharacter("astrolorchidee", "Astrolorchidée", 5, "Légendaire", "Prêt : augmente l'ATQ de 1 sbires gelés aléatoires de la boutique de +5. S'il n'y en a pas, augmente alors l'ATQ de ce sbire de +5."),
        GameCharacter("carnivorus", "Carnivorus", 5, "Légendaire", "Jusqu'à 2 sbires Temp. peuvent être dévorés chaque tour, gagnant 3 ATQ pour chacun."),
        GameCharacter("courge-sans-tete", "Courge Sans-tête", 5, "Légendaire", "Aura : ce sbire gagne +6 ATQ tous les 10 % PV manquants au capitaine."),
        GameCharacter("citrijito", "Citrijito", 5, "Légendaire", "À l'achat d'un sbire : augmente l'ATQ de 1 sbire aléatoire de 2-3."),
        GameCharacter("pimenquiseur", "Pimenquiseur", 5, "Légendaire", "Déploiement : rétrograde le rang ★ du sbire sélectionné de 1 (Écho 1 fois) mais lui accorde 20 % de l'ATQ de Pimenquiseur."),
        GameCharacter("mage-violette", "Mage Violette", 5, "Légendaire", "Magique (4 s) : lance 1 missiles magiques sur des ennemis aléatoires, infligeant des dégâts équivalents à 50 % de l'ATQ. Lance 1 missiles supplémentaires pour chaque sbire du même rang ★ sur le terrain."),
        GameCharacter("chou-patissier", "Chou Pâtissier", 5, "Épique", "Prêt : fait apparaître du pain sur une tuile vide. Augmente l'ATQ du sbire qui le mange de 5. S'il n'y a pas de tuiles vides, le lance plutôt à un sbire aléatoire."),
        GameCharacter("gingembro", "Gingembro", 5, "Épique", "Quand un sbire est invoqué, 3 autres sbires aléatoires Temp. gagnent ATQ +1-2."),
        GameCharacter("tourbifeuille", "Tourbifeuille", 5, "Épique", "Magique (5 s) : transfère les 1 unités d'escouade fulgurante avec le plus de PV du terrain à l'ennemi, avec 30 % de leur PV max. Ce sbire reçoit Sommeil."),
        GameCharacter("labanane", "LaBanane", 5, "Épique", "Les attaques rebondissent contre les ennemis 5 fois, infligeant 22 % dégâts de moins à chaque rebond."),
        GameCharacter("glacille", "Glaçille", 5, "Épique", "Attaque les ennemis sur une petite zone, infligeant 25 % dégâts et les ralentissant de 28 % pendant 3 s."),
        GameCharacter("mathemelon", "Mathémelon", 5, "Épique", "Déploiement : augmente l'ATQ du sbire sélectionné de 6 (la puissance augmente de 1 pour chaque achat au cours du match)."),
        GameCharacter("physaluminis", "Physaluminis", 5, "Épique", "Lorsque ce sbire est promu, il gagne +3 ATQ pour chaque tuile vide sur le terrain et augmente l'ATQ de tous les autres sbires de +3."),
        GameCharacter("tam-tareau", "Tam-tareau", 5, "Rare", "Aura : augmente l'ATQ de tous les sbires adjacents de 4."),
        GameCharacter("fourouge", "Fourouge", 5, "Rare", "Quand un sbire est promu, Fourouge gagne 2 ATQ. (2e capacité : pas encore dévoilée.)"),
        GameCharacter("tournegardien", "Tournegardien", 5, "Rare", "Prêt : tournepièces +1. Les 4 premiers Tournegardiens de chaque match coûtent 1 de moins."),
        GameCharacter("bombarcarotte", "Bombarcarotte", 5, "Rare", "Lors du Déploiement de ce sbire ou quand un sbire est promu, placez sur le terrain 1 bombes carotte avec 130 % de l'ATQ de ce sbire. Elles explosent pour infliger des dégâts de zone lorsqu'un ennemi les touche."),
        // Complément du 12 déc. 2026 (captures, capacités du wiki) :
        GameCharacter("frerots-orange", "Frérots orange", 5, "Légendaire", "Prêt : crée 1 clones Temp. qui héritent de 50%/50%/50%/75% de l'ATQ de ce sbire."),
        GameCharacter("grenadier", "Grenadier", 5, "Légendaire", "Magique (4 s) : la prochaine attaque inflige 100%/105%/110%/330% dégâts de zone."),
        GameCharacter("pissenlion", "Pissenlion", 5, "Légendaire", "Au Prêt : Temp. réduit l'ATK de tous les sbires ennemis de 2/4/8/20."),
        GameCharacter("fantorchidee", "Fantôrchidée", 5, "Légendaire", "Prêt : vole 5%/9%/16%/32% ATQ au sbire ennemi à l'ATQ la plus élevée (ne peut pas voler moins de 1/2/4/12 ATQ)."),
        GameCharacter("cacahuetage", "Cacahuètage", 5, "Épique", "Augmente l'ATQ du sbire avec l'ATQ la plus élevée de 1/2/4/12 dès qu'un sbire est promu."),
        GameCharacter("pipistrelloux", "Pipistrelloux", 5, "Épique", "Prêt : absorbe Temp. 15%/25%/42% d'ATQ de 1/1/1/2 sbires ennemis ayant l'ATQ la plus élevée. Ce sbire peut ainsi gagner Temp. jusqu'à 5/10/20 d'ATQ."),
        GameCharacter("bardoignon", "Bardoignon", 5, "Épique", "Aura : augmente la VIT d'ATQ de tous les sbires de +4%/8%/16%/48%."),
        GameCharacter("dragardien", "Dragardien", 5, "Épique", "Aura : augmente l'ATQ de ce sbire de 4/8/16/48 toutes les 5 tournepièces en votre possession."),
        GameCharacter("carotier", "Carotier", 5, "Épique", "À l'achat : actualise la boutique avec 1 sbires valant 8 et augmente leur coût de +2."),
        GameCharacter("rosalier", "Rosalier", 5, "Rare", "Octroie Temp. ATQ +2/4/8/24 aux sbires invoqués."),
        // ---- Coût 8 (20) ----
        GameCharacter("serpomme", "Serpomme", 8, "Légendaire", "Les ennemis sont corrodés en arrivant sur le terrain, subissant des dégâts équivalents à 20 % de l'ATQ de Serpomme toutes les 1,8 s. Les ennemis avec Bouclier perdent 2 effets Bouclier à la place des dégâts."),
        GameCharacter("arbre-de-lumiere", "Arbre de lumière", 8, "Légendaire", "10 Mana max, 10 Coût en mana : attaque 1 ennemis aléatoires. L'Arbre de lumière gagne +1 Mana pour chaque attaque de sbires d'autres types."),
        GameCharacter("sagecajou", "Sagecajou", 8, "Légendaire", "Prêt : copie 28 % de l'ATQ du sbire avec l'ATQ la plus élevée (autre que lui-même) en tant que bonus d'ATQ Temp."),
        GameCharacter("magedragore", "Magedragore", 8, "Légendaire", "Octroie +20 % ATQ aux sbires Temp. invoqués (jamais moins que +15)."),
        GameCharacter("bouffraise", "Bouffraise", 8, "Légendaire", "Déploiement : invoque 3 clones de ce sbire. S'il n'y a aucune tuile vide, augmente l'ATQ d'un autre sbire aléatoire de 60 % de l'ATQ de Bouffraise à la place."),
        GameCharacter("rosepinoir", "Rosépinoir", 8, "Légendaire", "Prêt : Temp. rétrograde 2 sbires ennemis de -1★."),
        GameCharacter("fougeresse", "Fougeresse", 8, "Légendaire", "Prêt : augmente l'ATQ des autres sbires de 2 (seulement 1 de chaque copie). Sinon, donne +4 ATQ s'il n'y a aucune copie de tout type sur le terrain."),
        GameCharacter("aubergenie", "Aubergénie", 8, "Légendaire", "Chaque tournepiece donne ATQ +4 aux Aubergines de la boutique. Le prix d'achat est équivalent aux tournepièces possédées actuellement (1 minimum)."),
        GameCharacter("chef-piquant", "Chef piquant", 8, "Légendaire", "Prêt : augmente l'ATQ des sbires de la boutique de +2-3."),
        GameCharacter("sorsifera", "Sorsifera", 8, "Légendaire", "Accorde Bouclier +1 aux 10 premières unités d'escouade fulgurante alliées invoquées. À leur mort, les unités d'escouade fulgurante alliées accordent un bouclier +0-1 à des unités d'escouade fulgurante aléatoires."),
        GameCharacter("alchimignon", "Alchimignon", 8, "Épique", "Déploiement : augmente Temp. l'ATQ du sbire sélectionné de 70."),
        GameCharacter("brigland", "Brigland", 8, "Épique", "Déploiement : vole de l'ATQ aux sbires de la boutique, gagnant 100 % ATQ."),
        GameCharacter("muguettine", "Muguettine", 8, "Épique", "4 sbires aléatoires obtiennent 1-2 ATQ quand un sbire est promu."),
        GameCharacter("dame-tulipe", "Dame Tulipe", 8, "Épique", "Aura : augmente l'ATQ de Dame Tulipe de +3 pour chaque tournepiece dépensée pendant ce tour."),
        GameCharacter("chef-corse", "Chef-corsé", 8, "Épique", "Déploiement : augmente l'ATQ du sbire sélectionné de 12 et dépense toutes les tournepièces, chacune augmentant son ATQ de 3."),
        GameCharacter("tournebanquier", "Tournebanquier", 8, "Épique", "Prêt : invoque 1 sbires aléatoires valant 3 ou 5 du même rang ★. Ils héritent 50 % de l'ATQ de Tournebanquier."),
        GameCharacter("pasteclor", "Pastèclor", 8, "Épique", "Inflige 250 % dégâts au boss ennemi."),
        GameCharacter("miroitant", "Miroitant", 8, "Épique", "Clone les 4 premières unités d'escouade fulgurante chaque tour et les transfère à l'adversaire. Les clones ont 10 % des PV originels."),
        // Complément du 12 déc. 2026 (captures, capacités du wiki) :
        GameCharacter("roi-citrouille", "Roi citrouille", 8, "Légendaire", "Déploiement : tous les sbires gagnent +2 d'ATQ pour chaque 10% de PV qui manque au capitaine. Bénédiction : le prix du prochain Roi citrouille baisse de 1 à chaque fois que le capitaine prend des dégâts."),
        GameCharacter("tomatomiseur", "Tomatomiseur", 8, "Légendaire", "Augmente l'ATQ de ce sbire de 2/4/8/32 dès qu'un ennemi est éliminé."),
        // ---- Non possédés (2e vidéo, 11 déc. 2026) ----
        GameCharacter("bambooscout", "Bambooscout", 3, "Rare", "VIT d'ATQ +140 %. Les attaques infligent 30 % dégâts.", owned = false),
        GameCharacter("shitakatana", "Shitakatana", 5, "Légendaire", "Tranche les ennemis quand ils entrent sur le terrain, infligeant 80 % dégâts.", owned = false),
        GameCharacter("broc-elvis", "Broc Elvis", 5, "Légendaire", "Prêt : augmente Temp. la VIT d'ATQ du sbire ayant l'ATQ la plus élevée de +15 %.", owned = false),
        GameCharacter("tonnevin", "Tonnevin", 5, "Légendaire", "À l'achat : les sbires de la boutique gagnent +2 ATQ.", owned = false),
        GameCharacter("manguatello", "Manguatello", 5, "Légendaire", "Augmente la VIT d'ATQ de Manguatello de +20 % pour chaque sbire unique sur le terrain (sans compter Manguatello).", owned = false),
        GameCharacter("prof-a-la-noix", "Prof à la noix", 5, "Légendaire", "Ce sbire gagne 1 Recherche lorsqu'un autre sbire est promu. Prêt : 200 % de la Recherche de ce sbire est Temp. distribuée équitablement à tous les autres sbires dans la même colonne sous forme d'ATQ.", owned = false),
        GameCharacter("friglace", "Friglace", 5, "Légendaire", "Magique (6 s) : Geler 1 sbires ennemis au rang ★ égal ou inférieur à celui de ce sbire pendant 6 s. Peut être lancée au maximum 2 fois par tour. Début du combat : lance immédiatement 1 magie. Retire la limite du nombre de charges.", owned = false),
        GameCharacter("valkiris", "Valkiris", 8, "Légendaire", "Prêt : si le total d'ATQ de l'ennemi est plus élevé que le vôtre, ce sbire gagne Temp. 45 % de la différence du total d'ATQ.", owned = false),
        GameCharacter("ciseuille", "Ciseuille", 8, "Épique", "Déploiement : Retirer le sbire sélectionné. 120 % de son ATQ est distribuée Temp. de façon égale à tous les autres sbires.", owned = false)
    )

    fun byId(id: String): GameCharacter? = all.firstOrNull { it.id == id }

    fun byCost(cost: Int): List<GameCharacter> = all.filter { it.cost == cost }
}
