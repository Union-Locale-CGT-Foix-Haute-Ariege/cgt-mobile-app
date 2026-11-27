package com.example.cgtfoixhauteariege.data

import com.example.cgtfoixhauteariege.model.ConseillerDto
import com.example.cgtfoixhauteariege.model.EmergencyStepDto
import com.example.cgtfoixhauteariege.model.SheetDto
import com.example.cgtfoixhauteariege.model.TrainingDto

/**
 * Socle documentaire 100 % embarqué hors-ligne :
 * Urgence juridique, Conseillers du Salarié 09, Livret « Mes Droits » et Boîte à outils Militants.
 */
object OfflineLivretData {

    val validMilitantCodes = setOf("CGT09", "ULFOIX09", "MILITANT09")

    val emergencyChecklist: List<EmergencyStepDto> = listOf(
        EmergencyStepDto(
            step = 1,
            title = "Ne signez rien sous la pression",
            detail = "Vous avez toujours le droit de prendre le temps de réfléchir et de consulter un·e militant·e ou un·e conseiller·ère avant de signer un document (avertissement, rupture, solde de tout compte, avenant)."
        ),
        EmergencyStepDto(
            step = 2,
            title = "Conservez toutes les preuves par écrit",
            detail = "Sauvegardez vos plannings, bulletins de paie, courriers remis en main propre, SMS, e-mails et captures d'écran sur votre téléphone personnel (jamais uniquement sur la messagerie de l'entreprise)."
        ),
        EmergencyStepDto(
            step = 3,
            title = "Faites-vous assister lors d'un entretien préalable",
            detail = "En l'absence d'élus (CSE/DP) dans l'entreprise, vous avez le droit légal de vous faire assister par un Conseiller du Salarié inscrit sur la liste préfectorale de l'Ariège (09). La convocation doit être écrite et remise au moins 5 jours ouvrables avant l'entretien."
        ),
        EmergencyStepDto(
            step = 4,
            title = "Surveillez les délais légaux stricts",
            detail = "Contestation de licenciement : 12 mois. Heures supplémentaires / salaires : 3 ans. Accident du travail : prévenir l'employeur dans les 24 h et consulter un médecin le jour même (certificat médical initial)."
        ),
        EmergencyStepDto(
            step = 5,
            title = "Utilisez vos coordonnées personnelles",
            detail = "Pour préserver la confidentialité absolue vis-à-vis de votre employeur, contactez l'UL CGT uniquement avec votre téléphone et votre adresse e-mail personnels."
        ),
        EmergencyStepDto(
            step = 6,
            title = "Contactez l'Union Locale dès le premier doute",
            detail = "Appelez le 07 60 49 64 69 ou déposez une demande de permanence depuis l'application en joignant une photo lisible de votre courrier ou contrat."
        )
    )

    val conseillersSalarie09: List<ConseillerDto> = listOf(
        ConseillerDto(
            id = "cs_ul_foix",
            name = "Permanence Conseillers du Salarié CGT 09",
            role = "Orientation & mise en relation immédiate (Foix & Haute-Ariège)",
            sectorOrCity = "Foix / Tarascon-sur-Ariège / Pamiers",
            phone = "07 60 49 64 69"
        ),
        ConseillerDto(
            id = "cs_dreets_09",
            name = "Inspection du Travail Ariège (DDETSPP 09)",
            role = "Renseignements droit du travail & signalements",
            sectorOrCity = "Foix — 09000",
            phone = "08 06 00 01 26"
        )
    )

    val livretSheets: List<SheetDto> = listOf(
        SheetDto(
            id = 1,
            title = "Contrat de travail & période d'essai",
            category = "Mes Droits",
            summary = "Mentions obligatoires, CDI/CDD, requalification et rupture de période d'essai.",
            content = """
                • Tout CDD ou contrat à temps partiel doit obligatoirement être écrit et transmis sous 48 h ; à défaut, il peut être requalifié en CDI à temps plein devant les Prud'hommes.
                • La période d'essai ne se présume pas : elle doit être écrite dans le contrat initial ou la lettre d'engagement.
                • Son renouvellement n'est possible que si l'accord de branche le prévoit, s'il est mentionné au contrat et avec votre accord exprès écrit avant son terme.
                • En cas de rupture de période d'essai, l'employeur doit respecter un délai de prévenance légal (24 h à 1 mois selon votre présence).
            """.trimIndent(),
            order = 1
        ),
        SheetDto(
            id = 2,
            title = "Salaires, heures supplémentaires & bulletins",
            category = "Mes Droits",
            summary = "SMIC, minimums conventionnels, majoration des heures sup. et preuves d'horaires.",
            content = """
                • L'employeur doit respecter le minimum prévu par votre Convention Collective (souvent supérieur au SMIC). Vérifiez votre classification et votre coefficient sur votre fiche de paie.
                • Heures supplémentaires (base légale 35 h) : majorées au minimum de +25 % de la 36e à la 43e heure, puis +50 % au-delà (sauf accord collectif différent, plancher 10 %).
                • Notez chaque jour dans un carnet personnel vos heures réelles d'arrivée, de pause et de départ : devant le Conseil de Prud'hommes, ce relevé détaillé est un élément de preuve reconnu.
                • Le délai de réclamation pour les salaires impayés est de 3 ans.
            """.trimIndent(),
            order = 2
        ),
        SheetDto(
            id = 3,
            title = "Congés payés, RTT & repos hebdomadaire",
            category = "Mes Droits",
            summary = "Acquisition pendant la maladie, ordre des départs, fractionnement et repos minimum.",
            content = """
                • Chaque salarié·e acquiert 2,5 jours ouvrables (ou 2,08 jours ouvrés) de congés payés par mois de travail effectif (5 semaines/an).
                • Repos quotidien obligatoire : au moins 11 heures consécutives entre deux journées de travail. Repos hebdomadaire : 35 heures consécutives (24 h + 11 h).
                • L'employeur ne peut pas modifier vos dates de congés validées moins d'1 mois avant le départ, sauf circonstances exceptionnelles justifiées.
                • Depuis la réforme légale, les arrêts maladie (professionnels ou non) permettent également d'acquérir des congés payés.
            """.trimIndent(),
            order = 3
        ),
        SheetDto(
            id = 4,
            title = "Maladie, accident du travail & inaptitude",
            category = "Santé & Protection",
            summary = "Déclaration AT sous 24 h, visite de reprise et protection contre le licenciement.",
            content = """
                • En cas d'Accident du Travail (AT) ou de trajet : informez l'employeur dans les 24 heures et faites constater les lésions par un médecin dès que possible (cerfa AT). L'employeur n'a pas le droit de refuser de déclarer un accident.
                • Maintien de salaire : vérifiez la subrogation et la prévoyance de votre convention collective.
                • Après un arrêt maladie >= 60 jours ou AT >= 30 jours, une visite médicale de reprise auprès de la médecine du travail est obligatoire dans les 8 jours.
                • En cas d'avis d'inaptitude, l'employeur a l'obligation sérieuse de rechercher un reclassement (ou de verser les indemnités prévues).
            """.trimIndent(),
            order = 4
        ),
        SheetDto(
            id = 5,
            title = "Harcèlement moral/sexuel & droit de retrait",
            category = "Santé & Protection",
            summary = "Signaler un danger grave et imminent, alerter le CSE et protéger sa santé.",
            content = """
                • Aucun·e salarié·e ne doit subir d'agissements répétés ayant pour objet ou effet une dégradation des conditions de travail (harcèlement moral) ou des propos/comportements à connotation sexuelle imposés.
                • Droit de retrait (art. L4131-1) : si vous avez un motif raisonnable de penser qu'une situation présente un danger grave et imminent pour votre vie ou votre santé, alertez immédiatement l'employeur et un élu CSE (par écrit) et retirez-vous du poste dangereux.
                • Aucune sanction ni retenue de salaire ne peut être appliquée lorsque le droit de retrait est légitime.
            """.trimIndent(),
            order = 5
        ),
        SheetDto(
            id = 6,
            title = "Convocation, sanction & licenciement",
            category = "Défense",
            summary = "Entretien préalable, assistance, délai de réflexion et contestation Prud'hommes.",
            content = """
                • Avertissement ou mise à pied disciplinaire : toute sanction doit être motivée par écrit. Une mise à pied conservatoire ne vaut pas encore licenciement mais impose de contacter la CGT immédiatement.
                • Licenciement : la lettre de convocation doit préciser l'objet, la date, l'heure, le lieu et la possibilité de vous faire assister par un salarié de l'entreprise ou, s'il n'y a pas de CSE, par un Conseiller du Salarié (liste en préfecture / UL CGT).
                • Rupture conventionnelle : vous bénéficiez d'un délai de rétractation de 15 jours calendaires après signature. Ne subissez aucune pression.
                • Solde de tout compte : vous pouvez écrire « reçu sous réserve de mes droits » ; la dénonciation est possible sous 6 mois (et 12 mois à 3 ans selon les sommes).
            """.trimIndent(),
            order = 6
        ),
        SheetDto(
            id = 7,
            title = "Lexique CGT, Multipros & Formation CFESES",
            category = "La CGT & l'UL",
            summary = "Union Locale, syndicat Multipros pour salarié·e·s isolé·e·s, FNI et congé formation.",
            content = """
                • Union Locale (UL) : rassemble tous les syndicats CGT d'un territoire (ici Foix et la Haute-Ariège) pour organiser la solidarité interprofessionnelle, l'accueil et la défense juridique.
                • Syndicat Multipros : permet aux salarié·e·s des TPE/PME ou isolé·e·s sans section syndicale d'entreprise d'adhérer pleinement à la CGT et d'être défendu·e·s en toute confidentialité.
                • FNI (13e timbre) : Fonds National Interprofessionnel soutenant les luttes et la solidarité confédérale.
                • CFESES (Congé de Formation Économique, Sociale, Environnementale et Syndicale) : chaque salarié·e a droit à 12 jours/an (18 jours pour les animateurs/élus) avec maintien intégral du salaire. Demandez-le par écrit 30 jours avant.
            """.trimIndent(),
            order = 7
        )
    )

    val militantTemplates: List<SheetDto> = listOf(
        SheetDto(
            id = 101,
            title = "Bon de délégation CSE / Délégué Syndical",
            category = "Modèle CSE/DS",
            summary = "Information préalable d'utilisation d'heures de délégation.",
            content = """
                Objet : Information de prise d'heures de délégation

                Madame / Monsieur la Direction,

                Je vous informe que j'utiliserai [X] heure(s) de délégation au titre de mon mandat de [Délégué·e Syndical·e / Membre titulaire du CSE], le [JJ/MM/AAAA] de [HHhMM] à [HHhMM] (motif non exigible par l'employeur pour les heures légales).

                Pour information, ce temps est de plein droit considéré comme temps de travail effectif.

                [Prénom Nom — Mandat]
            """.trimIndent(),
            order = 1
        ),
        SheetDto(
            id = 102,
            title = "Demande de congé formation syndicale (CFESES)",
            category = "Formation CFESES",
            summary = "À envoyer au moins 30 jours avant le stage (maintien de salaire intégral).",
            content = """
                Objet : Demande de congé de formation économique, sociale, environnementale et syndicale (art. L.2145-5 et suivants du Code du travail)

                Madame / Monsieur la Direction,

                J'ai l'honneur de solliciter le bénéfice d'un congé de formation économique, sociale, environnementale et syndicale du [Date début] au [Date fin] inclus, soit [X] jour(s), afin de participer à un stage organisé par l'organisme agréé [CFESES CGT / IGT / La Forêt].

                Conformément aux dispositions légales en vigueur, ce congé donne lieu au maintien total de ma rémunération par l'entreprise. Une attestation de présence vous sera remise à l'issue du stage.

                [Prénom Nom]
            """.trimIndent(),
            order = 2
        ),
        SheetDto(
            id = 103,
            title = "Inscription de points à l'ordre du jour CSE",
            category = "Modèle CSE/DS",
            summary = "Demande conjointe ou transmission d'un point au Secrétaire du CSE et à l'employeur.",
            content = """
                Objet : Demande d'inscription à l'ordre du jour de la prochaine réunion du CSE

                Bonjour,

                En qualité de membre élu·e / représentant·e syndical·e au CSE, je demande l'inscription des points suivants à l'ordre du jour de la prochaine réunion plénière :
                1. [Ex. : Situation des salaires, primes et conditions de travail dans le service X]
                2. [Ex. : Suivi des accidents du travail et mise à jour du DUERP]
                3. [Ex. : Bilan des heures supplémentaires et respect des temps de repos]

                Merci de bien vouloir transmettre les documents préparatoires au moins 3 jours avant la séance.

                [Prénom Nom — Élu·e CGT]
            """.trimIndent(),
            order = 3
        ),
        SheetDto(
            id = 104,
            title = "Signalement à l'Inspection du Travail (Ariège 09)",
            category = "Modèle Alerte",
            summary = "Courrier type d'alerte sur un manquement grave (sécurité, salaires, entrave).",
            content = """
                À l'attention de Madame/Monsieur l'Inspecteur·rice du Travail — DDETSPP de l'Ariège (09)

                Objet : Signalement d'atteinte aux droits des salarié·e·s / conditions de travail dans l'entreprise [Nom de l'entreprise]

                Madame, Monsieur l'Inspecteur·rice,

                En qualité de [Délégué·e / Élu·e CSE / Salarié·e], nous portons à votre connaissance les faits suivants constatés au sein de l'établissement [Nom + Adresse + SIRET si connu] :
                - [Décrire précisément les faits, dates, services concernés et textes ou accords non respectés]

                Vous trouverez ci-joint les éléments justificatifs utiles. Nous restons à votre disposition pour tout échange ou visite de contrôle.

                [Prénom Nom — Syndicat CGT]
            """.trimIndent(),
            order = 4
        )
    )

    val cfesesTrainings: List<TrainingDto> = listOf(
        TrainingDto(
            id = 1,
            title = "S'impliquer dans la CGT (Formation d'accueil)",
            dateLabel = "Prochaine session : consulter l'Agenda",
            deadlineCfeses = "Demande employeur 30 jours avant",
            location = "Bourse du Travail / UL CGT Foix ou UD Pamiers",
            description = "Découvrir l'histoire, les valeurs, l'organisation et l'action syndicale de la CGT pour agir collectivement dans son entreprise."
        ),
        TrainingDto(
            id = 2,
            title = "Formation des Élu·e·s CSE & Santé au Travail (SSCT)",
            dateLabel = "Sessions trimestrielles en Ariège / Occitanie",
            deadlineCfeses = "Demande employeur 30 jours avant (financement légal employeur pour SSCT/économique)",
            location = "Foix / Pamiers / Toulouse",
            description = "Maîtriser ses prérogatives en réunion CSE, les heures de délégation, le droit d'alerte, les expertises et la prévention des risques."
        ),
        TrainingDto(
            id = 3,
            title = "Défense du salarié & Prud'hommes (Niveau 1)",
            dateLabel = "Sessions départementales UD CGT 09",
            deadlineCfeses = "Demande CFESES 30 jours avant",
            location = "UD CGT 09 — Pamiers",
            description = "Analyser un contrat de travail, un licenciement, calculer les indemnités et accompagner les salarié·e·s en entretien préalable."
        )
    )
}
