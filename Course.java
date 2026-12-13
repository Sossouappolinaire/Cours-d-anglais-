package com.sossou.anglais;

import java.util.ArrayList;
import java.util.List;

public class Course {
    static class Notion {
        String title, intro;
        List<String[]> items = new ArrayList<String[]>();
    }

    static class Chapter {
        String title, goal;
        List<Notion> notions = new ArrayList<Notion>();

        List<String[]> all() {
            List<String[]> l = new ArrayList<String[]>();
            for (Notion n : notions) l.addAll(n.items);
            return l;
        }
    }

    static final java.util.Map<String, String> INTRO = new java.util.HashMap<String, String>();

    static {
        INTRO.put("Lettres A à G", "Bienvenue ! L'alphabet anglais a 26 lettres, comme en français, mais elles se prononcent différemment. A se dit « èï », B « bi », C « si », D « di », E « i », F « èf », G « dji ». Pour chaque lettre, vous entendrez son nom, puis un mot qui commence par elle.");
        INTRO.put("Lettres H à N", "Suite de l'alphabet. H se dit « èïtch », I se dit « aï », J « djèï », K « kèï », L « èl », M « èm », N « èn ». Attention : le I anglais ne se dit pas comme le I français.");
        INTRO.put("Lettres O à T", "O se dit « ô », P « pi », Q « kiou », R « ar », S « ès », T « ti ». Le R anglais est plus doux que le R français : la langue ne touche pas le palais.");
        INTRO.put("Lettres U à Z", "Dernières lettres. U se dit « iou », V « vi », W « dobeul-iou », X « èks », Y « ouaï », Z « zèd » ou « zi » selon les pays. Pour le V, posez les dents du haut sur la lèvre du bas.");
        INTRO.put("Le son TH", "Le son TH n'existe pas en français. Placez la pointe de la langue entre les dents et soufflez doucement : c'est un son entre S et Z. Écoutez, puis imitez.");
        INTRO.put("Voyelles courtes et longues", "En anglais, la durée de la voyelle change le sens du mot. Ship, avec un i court, veut dire bateau. Sheep, avec un i long, veut dire mouton. Écoutez bien la différence.");
        INTRO.put("Dire bonjour", "Voici comment saluer. On dit Good morning le matin, Good afternoon l'après-midi, Good evening le soir, et Good night seulement pour aller dormir.");
        INTRO.put("Prendre des nouvelles", "Voici comment demander des nouvelles et rester poli. La réponse classique à How are you est I am fine, thank you, suivie de And you, pour retourner la question.");
        INTRO.put("De 0 à 10", "Comptons de zéro à dix. Faites attention à three, qui commence par le son TH, et à six, avec un i court.");
        INTRO.put("De 11 à 20", "De onze à vingt. Les nombres de treize à dix-neuf se terminent par teen, avec un son long. Écoutez bien la différence avec les dizaines.");
        INTRO.put("Les dizaines", "Les dizaines se terminent par ty, avec un son court : thirty, forty, fifty. Pour les autres nombres, on dit la dizaine puis l'unité, comme en français : twenty one.");
        INTRO.put("Mon identité", "Pour se présenter, on dit My name is, puis son prénom. On demande le nom avec What is your name, et l'âge avec How old are you.");
        INTRO.put("Ma situation", "Parlez de vous. I am signifie je suis, I speak signifie je parle, I live in signifie j'habite. Ces petites phrases sont la base de toute conversation.");
        INTRO.put("La famille", "Le vocabulaire de la famille. Attention : dans mother, father et brother, le TH se prononce comme dans this.");
        INTRO.put("Les personnes", "Voici d'autres mots pour parler des gens autour de vous. Les phrases My family is big et I love my family vous permettent de parler de vos proches.");
        INTRO.put("Le verbe être", "Le verbe to be est le plus important. I am, you are, he is, she is, we are, they are. On dit toujours le pronom en entier.");
        INTRO.put("Avoir, vouloir, aimer", "Quatre verbes très utiles : have pour avoir, want pour vouloir, like pour aimer et need pour avoir besoin. Attention : avec he et she, have devient has.");
        INTRO.put("Les aliments", "Les mots de la nourriture et des boissons. Attention à vegetables, qui ne se prononce qu'avec trois syllabes : vèdje-ta-beul.");
        INTRO.put("Au restaurant", "Au restaurant, on utilise la formule polie I would like, qui veut dire je voudrais. Elle est plus aimable que I want.");
        INTRO.put("Les jours", "Les jours de la semaine. Contrairement au français, ils prennent toujours une majuscule en anglais. Wednesday se prononce « ouènz-dè ».");
        INTRO.put("L'heure et les moments", "Pour demander l'heure, on dit What time is it. Today, tomorrow et yesterday vous aident à parler du temps. Les mois prennent aussi une majuscule.");
        INTRO.put("Demander son chemin", "Se repérer en ville. Turn left veut dire tournez à gauche, turn right à droite, go straight tout droit. Avec Where is, vous pouvez demander n'importe quel lieu.");
        INTRO.put("Se faire comprendre", "Quand vous ne comprenez pas, ne paniquez pas. Dites I do not understand ou Can you repeat, please. Ces phrases sont vos meilleures amies pour progresser.");
        INTRO.put("Travail et loisirs", "Parlez de votre travail et de vos loisirs. On demande What do you do, et on répond I work in, puis le lieu. Pour les loisirs, on dit I like to, suivi d'un verbe.");
        INTRO.put("Projets et objectifs", "Parlez de vos objectifs. I want to veut dire je veux, suivi d'un verbe. Ces phrases vous permettent d'expliquer pourquoi vous apprenez l'anglais.");
        INTRO.put("Exprimer son opinion", "Donnez votre avis comme un anglophone. In my opinion veut dire à mon avis. I agree et I do not agree servent à être d'accord ou non, poliment.");
        INTRO.put("Argumenter", "Pour argumenter, utilisez des mots de liaison : for example pour donner un exemple, on the other hand pour présenter l'autre côté. Ils rendent votre discours plus fluide.");
        INTRO.put("Accueil et rendez-vous", "Dans une administration, on commence toujours par se présenter poliment. Dites Good morning, puis expliquez que vous avez un rendez-vous. Parlez calmement et clairement.");
        INTRO.put("Documents et formulaires", "Voici les phrases pour les papiers : carte d'identité, formulaire, signature, copie. Retenez Where do I sign, qui vous servira souvent.");
        INTRO.put("Attitude et politesse formelle", "Devant un responsable, on utilise un anglais très poli : Would you mind, May I ask, With all due respect. Gardez un ton calme et respectueux.");
        INTRO.put("Début et fin d'une lettre", "Une lettre officielle commence par Dear Sir or Madam et se termine par Yours faithfully, quand on ne connaît pas le nom, ou Yours sincerely, quand on le connaît.");
        INTRO.put("Demandes formelles", "Pour demander quelque chose par écrit, utilisez I would be grateful if you could, ou Could you send me. Ces formules sont polies et efficaces.");
        INTRO.put("Chez le médecin", "Voici comment décrire ses symptômes. I have suivi du mal ressenti : I have a headache, I have a fever. Le médecin demande Where does it hurt.");
        INTRO.put("Les médicaments", "Le vocabulaire des médicaments : tablet pour comprimé, capsule pour gélule, syrup pour sirop, prescription pour ordonnance. Attention à la prononciation de capsule et de dose.");
        INTRO.put("Prendre un traitement", "Les consignes d'un traitement. Twice a day veut dire deux fois par jour. Écoutez bien chaque phrase, car en santé la précision est très importante.");
        INTRO.put("Demander un médicament", "À la pharmacie, saluez, puis demandez poliment. Do you have, Is there, Can I buy : ces trois débuts de phrases vous permettent de tout demander.");
        INTRO.put("Les prix des médicaments", "Parlons des prix. How much is this medicine sert à demander le prix. Cheaper veut dire moins cher, et generic veut dire médicament générique.");
        INTRO.put("Comparer les pharmacies", "Pour comparer, on ajoute er à l'adjectif et on dit than : cheaper than, moins cher que. Prices vary veut dire que les prix varient.");
        INTRO.put("Structure d'un rapport", "Un rapport anglais suit un plan fixe : Title, Summary, Introduction, Findings, Conclusion, Recommendations. Apprenez ces mots, ils reviennent dans tous les rapports.");
        INTRO.put("Phrases d'un rapport", "Ces phrases servent à rédiger et à présenter un rapport : This report presents, According to the data, In conclusion, We recommend. Un rapport utilise un style simple et neutre.");
        INTRO.put("Chiffres et tendances", "Pour parler de hausse ou de baisse : rose ou increased pour augmenter, fell ou decreased pour baisser, remained stable pour rester stable. On ajoute by et le pourcentage.");
        INTRO.put("Présenter l'enquête", "Voici comment présenter une enquête dans un rapport : We visited, We compared, The survey took place. Le passé est très utilisé dans cette partie.");
        INTRO.put("Analyser les résultats", "Analysez maintenant les résultats. Utilisez des comparaisons comme more than, cheaper than, et des mots comme often, some, most pour nuancer.");
        INTRO.put("Conclure et recommander", "La fin du rapport. In conclusion résume la situation, et We recommend, ou The authorities should, donne vos conseils. Terminez par Thank you for reading.");
        INTRO.put("Ouvrir le discours", "Un bon discours commence par saluer l'assemblée : Ladies and gentlemen, Dear members. Annoncez ensuite le sujet et le plan. Parlez lentement et souriez.");
        INTRO.put("Développer ses idées", "Structurez vos idées avec First, Second, Third. Ces mots guident les membres. Insistez sur un point important avec I would like to stress.");
        INTRO.put("Conclure et répondre aux questions", "Terminez avec To sum up, remerciez avec Thank you for your attention, puis invitez les questions. Si besoin, dites Could you please repeat your question.");
        INTRO.put("Organes et parties du corps", "Voici les organes principaux. Attention à la prononciation : heart se dit « hart », liver « li-veur », kidney « kid-ni », muscle « meu-sseul » : le c ne se prononce pas.");
        INTRO.put("Systèmes du corps", "Les grands systèmes du corps et les constantes que le soignant mesure : tension, rythme du cœur, glycémie, température. Le mot system se dit « sis-teum ».");
        INTRO.put("Les symptômes", "Les signes que décrit le patient. Cough se dit « kof », headache « hèdèïk », nausea « no-zi-a », fatigue « fa-tig ».");
        INTRO.put("Maladies courantes", "Les maladies que l'on rencontre le plus souvent. Malaria se dit « ma-lè-ria », diabetes « daï-a-bi-tiz », asthma « az-ma », pneumonia « niou-mô-nia » : le p ne se prononce pas.");
        INTRO.put("Interroger le patient", "Les questions du soignant. Pour demander si le patient a un symptôme, on dit Do you have. Pour la durée, on dit How long have you had.");
        INTRO.put("Examens et diagnostic", "Le vocabulaire de la consultation. Diagnosis se dit « daï-ag-nô-sis ». X-ray s'écrit avec un X mais se dit « èks-rèï ».");
        INTRO.put("Phrases du médecin", "Ce que dit le médecin pendant l'examen. Ces phrases sont courtes et polies : apprenez-les par cœur.");
        INTRO.put("Urgences et premiers secours", "En urgence, il faut parler vite et clairement. Emergency se dit « i-meur-djen-si », ambulance « am-biou-lanss ».");
        INTRO.put("Personnel et services", "Les métiers et les services de l'hôpital. Surgeon se dit « seur-djeune », midwife « mid-ouaïf », theatre « thi-a-teur » avec le son TH.");
        INTRO.put("Soins et actes médicaux", "Les actes de soin. Anesthesia se dit « a-nès-thi-zia », stitches « sti-tchiz ».");
        INTRO.put("Au chevet du patient", "Les phrases utiles dans le service. Pour annoncer un horaire, on dit scheduled for, qui veut dire prévu pour.");
        INTRO.put("Formes des médicaments", "Les formes pharmaceutiques. Capsule se dit « kap-sioul », ointment « oïnt-mènt », suppository « seu-pozi-teuri ».");
        INTRO.put("Classes de médicaments", "Les grandes familles de médicaments. Antibiotic se dit « an-ti-baï-o-tik », avec l'accent sur le o.");
        INTRO.put("Posologie et conseils", "Les consignes écrites sur les boîtes et dites au comptoir. En santé, la précision est vitale : écoutez chaque phrase avec soin. Twice se dit « touaïss ».");
        INTRO.put("Effets et précautions", "Les mises en garde. Expiry se dit « ik-spaï-ri », allergic « a-leur-djik », ingredient « in-gri-di-eunt ».");
        INTRO.put("Au comptoir", "Le dialogue au comptoir. Prescription se dit « pris-krip-cheune ». Commencez toujours par un salut poli.");
        INTRO.put("Stock et gestion", "Gérer une pharmacie, c'est gérer un stock. Supplier se dit « seu-plaï-eur », wholesaler « hôl-sèï-leur », inventory « in-vèn-to-ri ».");
        INTRO.put("Réglementation pharmaceutique", "Le cadre légal de la pharmacie. Counterfeit se dit « kaoun-teur-fit ». Une autorisation de mise sur le marché se dit marketing authorization.");
        INTRO.put("Prévention et campagnes", "Les mots de la santé publique. Epidemic se dit « è-pi-dè-mik », hygiene « haï-djine », mosquito « mos-ki-tô ».");
        INTRO.put("Statistiques de santé", "Les chiffres du secteur de la santé. Mortality se dit « mor-ta-li-ti », survey « seur-vèï », statistics « sta-tis-tiks ».");
        INTRO.put("Institutions et fonctions", "Les institutions et les titres. Mayor se dit « mèïeur », government « gueu-veurn-mènt », parliament « par-leu-mènt ».");
        INTRO.put("Documents administratifs", "Les papiers de l'administration. Certificate se dit « seur-ti-fi-kètt », signature « sig-na-tcheur ».");
        INTRO.put("Au guichet", "Les échanges au guichet d'une administration. Parlez calmement et poliment. Application se dit « a-pli-kèï-cheune ».");
        INTRO.put("Direction et gouvernance", "Le vocabulaire de l'administrateur. Chief se dit « tchif », executive « ig-zèk-iou-tiv », shareholder « chère-hôl-deur ».");
        INTRO.put("Réunions et décisions", "Diriger une réunion en anglais. Agenda se dit « a-djen-da », unanimously « iou-na-ni-meuss-li », quorum « kouo-reum ».");
        INTRO.put("Ressources humaines", "La gestion du personnel. Employee se dit « èm-ploï-i », salary « sa-la-ri », resignation « rè-zig-nèï-cheune ».");
        INTRO.put("Termes financiers", "Les mots de la comptabilité. Revenue se dit « rèv-niou », liability « laï-a-bi-li-ti », asset « a-sèt ».");
        INTRO.put("Banque et paiement", "Parler d'argent et de paiement. Transfer se dit « trans-feur », outstanding « aout-stan-ding ».");
        INTRO.put("Audit et contrôle", "Le contrôle des comptes. Auditor se dit « o-di-teur », fraud « frod », compliance « kom-plaï-anss ».");
        INTRO.put("Acteurs de la justice", "Les personnes que l'on rencontre au tribunal. Judge se dit « djeudj », lawyer « lo-yeur », witness « ouit-nèss », plaintiff « plèïn-tif ».");
        INTRO.put("Procédure et jugement", "Le déroulement d'un procès. Evidence se dit « è-vi-dènss », verdict « veur-dikt », acquittal « a-kwi-teul ».");
        INTRO.put("Phrases d'audience", "Les phrases entendues dans une salle d'audience. Guilty se dit « guil-ti », honor « o-neur » : le h est muet.");
        INTRO.put("Contrats et propriété", "Le vocabulaire des contrats. Clause se dit « kloz », breach « britch », lease « liss », notary « nô-ta-ri ».");
        INTRO.put("Droits et obligations", "Droits, devoirs et sanctions. Legal se dit « li-gueul », penalty « pè-neul-ti », compensation « kom-pèn-sèï-cheune ».");
        INTRO.put("Droit de la santé", "Là où la médecine rejoint le droit. Consent se dit « keun-sènt », confidentiality « kon-fi-dèn-chi-a-li-ti », malpractice « mal-prak-tiss ».");
    }

    static Notion n(String title, String data) {
        Notion x = new Notion();
        x.title = title;
        x.intro = INTRO.containsKey(title) ? INTRO.get(title)
                : "Écoutez chaque exemple, répétez à voix haute, puis une courte interrogation.";
        for (String p : data.split("\\|")) {
            String[] kv = p.split("=", 2);
            x.items.add(new String[]{kv[0].trim(), kv[1].trim()});
        }
        return x;
    }

    static Chapter ch(String title, String goal, Notion... ns) {
        Chapter c = new Chapter();
        c.title = title;
        c.goal = goal;
        for (Notion x : ns) c.notions.add(x);
        return c;
    }

    static final String PLAN =
            "COURS DE BASE — Chapitres 1 à 12 : alphabet, sons difficiles, salutations, nombres, se présenter, famille, verbes, nourriture, temps, vie quotidienne, conversation, discussion.\n\n"
            + "MÉDECINE ET PHARMACIE — Chapitres 13 à 21 : corps humain, symptômes et maladies, consultation et urgences, hôpital, médicaments, pharmacie, santé publique, santé et médicaments, pharmacie et prix.\n\n"
            + "ADMINISTRATION, DROIT ET COMMUNICATION — Chapitres 22 à 31 : administrations, administration publique, direction d'organisation, finances, justice, contrats et droit de la santé, lettres officielles, rapports, rapport sur les médicaments, discours devant les membres.\n\n"
            + "Conseil : 20 à 30 minutes par jour. Chaque interrogation et chaque examen comptent 10 questions orales, notées sur 20 : il faut 18/20 pour continuer.";

    static List<Chapter> list() {
        List<Chapter> l = new ArrayList<Chapter>();

        l.add(ch("L'alphabet", "Apprendre les 26 lettres avec un mot repère",
                n("Lettres A à G", "Apple=Lettre A — pomme|Book=Lettre B — livre|Cat=Lettre C — chat|Dog=Lettre D — chien|Egg=Lettre E — œuf|Fish=Lettre F — poisson|Girl=Lettre G — fille"),
                n("Lettres H à N", "House=Lettre H — maison|Ice=Lettre I — glace|Juice=Lettre J — jus|Key=Lettre K — clé|Lemon=Lettre L — citron|Milk=Lettre M — lait|Night=Lettre N — nuit"),
                n("Lettres O à T", "Orange=Lettre O — orange|Phone=Lettre P — téléphone|Queen=Lettre Q — reine|Rice=Lettre R — riz|Sun=Lettre S — soleil|Tea=Lettre T — thé"),
                n("Lettres U à Z", "Umbrella=Lettre U — parapluie|Voice=Lettre V — voix|Water=Lettre W — eau|X-ray=Lettre X — radio (rayons X)|Yellow=Lettre Y — jaune|Zebra=Lettre Z — zèbre")));

        l.add(ch("Prononciation des sons difficiles", "Maîtriser TH et les voyelles longues/courtes",
                n("Le son TH", "Think=Penser|Thank you=Merci|Three=Trois|This=Ceci|That=Cela|The=Le / la / les"),
                n("Voyelles courtes et longues", "Ship=Bateau|Sheep=Mouton|Bit=Un peu|Beat=Battre|Full=Plein|Fool=Idiot|Live=Vivre|Leave=Partir")));

        l.add(ch("Salutations et politesse", "Saluer et être poli",
                n("Dire bonjour", "Hello=Bonjour|Hi=Salut|Good morning=Bonjour (le matin)|Good afternoon=Bonjour (l'après-midi)|Good evening=Bonsoir|Good night=Bonne nuit"),
                n("Prendre des nouvelles", "How are you?=Comment allez-vous ?|I am fine, thank you=Je vais bien, merci|And you?=Et vous ?|Nice to meet you=Enchanté|Please=S'il vous plaît|Excuse me=Excusez-moi|Sorry=Désolé|See you tomorrow=À demain|Goodbye=Au revoir")));

        l.add(ch("Les nombres", "Compter de 0 à 100",
                n("De 0 à 10", "Zero=Zéro|One=Un|Two=Deux|Three=Trois|Four=Quatre|Five=Cinq|Six=Six|Seven=Sept|Eight=Huit|Nine=Neuf|Ten=Dix"),
                n("De 11 à 20", "Eleven=Onze|Twelve=Douze|Thirteen=Treize|Fourteen=Quatorze|Fifteen=Quinze|Sixteen=Seize|Seventeen=Dix-sept|Eighteen=Dix-huit|Nineteen=Dix-neuf|Twenty=Vingt"),
                n("Les dizaines", "Thirty=Trente|Forty=Quarante|Fifty=Cinquante|One hundred=Cent|Twenty one=Vingt et un|Thirty five=Trente-cinq")));

        l.add(ch("Se présenter", "Dire qui on est, d'où on vient",
                n("Mon identité", "My name is Constant=Je m'appelle Constant|What is your name?=Comment vous appelez-vous ?|How old are you?=Quel âge avez-vous ?|I am thirty years old=J'ai trente ans|I am from Africa=Je viens d'Afrique"),
                n("Ma situation", "I live in a big city=J'habite dans une grande ville|I speak French=Je parle français|I am learning English=J'apprends l'anglais|I am a student=Je suis étudiant|I work every day=Je travaille tous les jours")));

        l.add(ch("La famille et les personnes", "Parler de sa famille et de ses proches",
                n("La famille", "Mother=Mère|Father=Père|Brother=Frère|Sister=Sœur|Son=Fils|Daughter=Fille|Husband=Mari|Wife=Épouse"),
                n("Les personnes", "Friend=Ami|Child=Enfant|Man=Homme|Woman=Femme|Teacher=Professeur|Neighbor=Voisin|My family is big=Ma famille est grande|I love my family=J'aime ma famille")));

        l.add(ch("Les verbes de base", "Utiliser être, avoir, vouloir, aimer",
                n("Le verbe être", "I am=Je suis|You are=Tu es / vous êtes|He is=Il est|She is=Elle est|We are=Nous sommes|They are=Ils sont"),
                n("Avoir, vouloir, aimer", "I have a phone=J'ai un téléphone|She has a car=Elle a une voiture|I want water=Je veux de l'eau|I like music=J'aime la musique|I need help=J'ai besoin d'aide|We go to school=Nous allons à l'école")));

        l.add(ch("Nourriture et boissons", "Commander et parler de ce qu'on mange",
                n("Les aliments", "Bread=Pain|Rice=Riz|Chicken=Poulet|Fish=Poisson|Fruit=Fruit|Vegetables=Légumes|Coffee=Café|Water=Eau"),
                n("Au restaurant", "I am hungry=J'ai faim|I am thirsty=J'ai soif|I would like some water, please=Je voudrais de l'eau, s'il vous plaît|How much is it?=Combien ça coûte ?|The bill, please=L'addition, s'il vous plaît|It is delicious=C'est délicieux")));

        l.add(ch("Le temps : jours, mois, heure", "Parler du temps et des horaires",
                n("Les jours", "Monday=Lundi|Tuesday=Mardi|Wednesday=Mercredi|Thursday=Jeudi|Friday=Vendredi|Saturday=Samedi|Sunday=Dimanche"),
                n("L'heure et les moments", "What time is it?=Quelle heure est-il ?|It is half past seven=Il est sept heures et demie|Today=Aujourd'hui|Tomorrow=Demain|Yesterday=Hier|January=Janvier|December=Décembre")));

        l.add(ch("Vie quotidienne et voyage", "Se débrouiller en ville et en voyage",
                n("Demander son chemin", "Where is the bus station?=Où est la gare routière ?|Turn left=Tournez à gauche|Turn right=Tournez à droite|Go straight=Allez tout droit|I am lost=Je suis perdu|Can you help me?=Pouvez-vous m'aider ?"),
                n("Se faire comprendre", "I do not understand=Je ne comprends pas|Can you repeat, please?=Pouvez-vous répéter, s'il vous plaît ?|Speak slowly, please=Parlez lentement, s'il vous plaît|How much does it cost?=Combien ça coûte ?|I need a taxi=J'ai besoin d'un taxi")));

        l.add(ch("Conversation : parler de soi", "Tenir une petite conversation",
                n("Travail et loisirs", "What do you do for a living?=Que faites-vous dans la vie ?|I work in an office=Je travaille dans un bureau|What do you like to do?=Qu'aimez-vous faire ?|In my free time, I read books=Pendant mon temps libre, je lis des livres|I like to listen to music=J'aime écouter de la musique"),
                n("Projets et objectifs", "Why are you learning English?=Pourquoi apprenez-vous l'anglais ?|I want to travel and work abroad=Je veux voyager et travailler à l'étranger|I want to speak English fluently=Je veux parler anglais couramment|I practice every day=Je m'entraîne chaque jour|My English is getting better=Mon anglais s'améliore")));

        l.add(ch("Discussion avancée", "Donner son avis et argumenter",
                n("Exprimer son opinion", "In my opinion, it is a good idea=À mon avis, c'est une bonne idée|I agree with you=Je suis d'accord avec vous|I do not agree=Je ne suis pas d'accord|That is a good point=C'est un bon point|What do you think about it?=Qu'en pensez-vous ?"),
                n("Argumenter", "Let me explain=Laissez-moi expliquer|For example=Par exemple|On the other hand=D'un autre côté|It depends on the situation=Ça dépend de la situation|Could you give me more details?=Pouvez-vous me donner plus de détails ?|I will do my best=Je ferai de mon mieux")));

        l.add(ch("Le corps humain", "Nommer les organes et les systèmes du corps",
                n("Organes et parties du corps", "Heart=Cœur|Lung=Poumon|Liver=Foie|Kidney=Rein|Stomach=Estomac|Brain=Cerveau|Bone=Os|Muscle=Muscle|Skin=Peau|Blood=Sang|Throat=Gorge"),
                n("Systèmes du corps", "Respiratory system=Appareil respiratoire|Digestive system=Appareil digestif|Nervous system=Système nerveux|Immune system=Système immunitaire|Circulatory system=Appareil circulatoire|Blood pressure=Tension artérielle|Heart rate=Fréquence cardiaque|Blood sugar=Glycémie|Body temperature=Température corporelle")));

        l.add(ch("Symptômes et maladies", "Décrire un symptôme et nommer les maladies courantes",
                n("Les symptômes", "Fever=Fièvre|Cough=Toux|Headache=Mal de tête|Nausea=Nausée|Vomiting=Vomissements|Diarrhea=Diarrhée|Fatigue=Fatigue|Dizziness=Vertiges|Chest pain=Douleur thoracique|Shortness of breath=Essoufflement|Rash=Éruption cutanée"),
                n("Maladies courantes", "Malaria=Paludisme|Typhoid fever=Fièvre typhoïde|Tuberculosis=Tuberculose|Diabetes=Diabète|Hypertension=Hypertension|Asthma=Asthme|Pneumonia=Pneumonie|Cholera=Choléra|Anemia=Anémie|Infection=Infection|HIV=VIH"),
                n("Interroger le patient", "Where does it hurt?=Où avez-vous mal ?|How long have you had this pain?=Depuis combien de temps avez-vous cette douleur ?|Is the pain constant or occasional?=La douleur est-elle constante ou occasionnelle ?|Do you have any allergies?=Avez-vous des allergies ?|Are you taking any medication?=Prenez-vous des médicaments ?|Have you had a fever?=Avez-vous eu de la fièvre ?|Are you pregnant?=Êtes-vous enceinte ?")));

        l.add(ch("Consultation, diagnostic et urgences", "Conduire une consultation et réagir en urgence",
                n("Examens et diagnostic", "Physical examination=Examen physique|Diagnosis=Diagnostic|Blood test=Analyse de sang|X-ray=Radiographie|Ultrasound=Échographie|Medical history=Antécédents médicaux|Referral=Orientation vers un spécialiste|Follow-up visit=Consultation de suivi|Test results=Résultats d'examen"),
                n("Phrases du médecin", "Please take a deep breath=Respirez profondément, s'il vous plaît|Open your mouth, please=Ouvrez la bouche, s'il vous plaît|I will check your blood pressure=Je vais prendre votre tension|You need to have a blood test=Vous devez faire une analyse de sang|The test results are normal=Les résultats sont normaux|You need to rest for three days=Vous devez vous reposer pendant trois jours|I will refer you to a specialist=Je vais vous orienter vers un spécialiste"),
                n("Urgences et premiers secours", "Emergency=Urgence|Ambulance=Ambulance|First aid=Premiers secours|Cardiac arrest=Arrêt cardiaque|Severe bleeding=Hémorragie grave|Call an ambulance, please=Appelez une ambulance, s'il vous plaît|The patient is unconscious=Le patient est inconscient|Stay calm=Restez calme|Is he breathing?=Respire-t-il ?")));

        l.add(ch("Hôpital et soins", "Connaître les métiers, les services et les actes de soin",
                n("Personnel et services", "Doctor=Médecin|Nurse=Infirmier|Surgeon=Chirurgien|Midwife=Sage-femme|Pharmacist=Pharmacien|Ward=Service d'hospitalisation|Operating theatre=Bloc opératoire|Intensive care unit=Service de réanimation|Outpatient=Patient externe|Inpatient=Patient hospitalisé"),
                n("Soins et actes médicaux", "Surgery=Chirurgie|Injection=Injection|Vaccination=Vaccination|Blood transfusion=Transfusion sanguine|Dressing=Pansement|Stitches=Points de suture|Drip=Perfusion|Anesthesia=Anesthésie|Discharge from hospital=Sortie de l'hôpital|Medical prescription=Prescription médicale"),
                n("Au chevet du patient", "How are you feeling today?=Comment vous sentez-vous aujourd'hui ?|The doctor will see you now=Le médecin va vous recevoir|You will be discharged tomorrow=Vous sortirez demain|Please lie down on the bed=Veuillez vous allonger sur le lit|Your operation is scheduled for Monday=Votre opération est prévue lundi|Visiting hours start at four o'clock=Les heures de visite commencent à seize heures|Do not eat or drink before the operation=Ne mangez ni ne buvez avant l'opération")));

        l.add(ch("Pharmacie : les médicaments", "Maîtriser les formes, les classes, la posologie et les précautions",
                n("Formes des médicaments", "Tablet=Comprimé|Capsule=Gélule|Syrup=Sirop|Ointment=Pommade|Cream=Crème|Eye drops=Collyre|Suppository=Suppositoire|Injection solution=Solution injectable|Inhaler=Inhalateur|Powder=Poudre"),
                n("Classes de médicaments", "Painkiller=Antidouleur|Antibiotic=Antibiotique|Antimalarial=Antipaludique|Anti-inflammatory=Anti-inflammatoire|Antihistamine=Antihistaminique|Antacid=Antiacide|Vaccine=Vaccin|Vitamin supplement=Complément vitaminique|Generic medicine=Médicament générique|Antiseptic=Antiseptique"),
                n("Posologie et conseils", "Take one tablet twice a day=Prenez un comprimé deux fois par jour|Take it after meals=Prenez-le après les repas|Do not exceed the recommended dose=Ne dépassez pas la dose recommandée|Shake the bottle before use=Agitez le flacon avant l'emploi|Store in a cool, dry place=Conservez dans un endroit frais et sec|Keep out of reach of children=Tenir hors de portée des enfants|Complete the full course of treatment=Terminez le traitement complet|Read the leaflet carefully=Lisez attentivement la notice"),
                n("Effets et précautions", "Side effects=Effets secondaires|Contraindication=Contre-indication|Allergic reaction=Réaction allergique|Expiry date=Date de péremption|Overdose=Surdosage|Drug interaction=Interaction médicamenteuse|Dosage=Posologie|Active ingredient=Principe actif|Storage conditions=Conditions de conservation")));

        l.add(ch("Pharmacie : comptoir, stock et réglementation", "Servir un client, gérer le stock, respecter la loi",
                n("Au comptoir", "Do you have a prescription?=Avez-vous une ordonnance ?|This medicine is available without a prescription=Ce médicament est disponible sans ordonnance|I recommend this generic medicine=Je vous recommande ce médicament générique|Is there a cheaper alternative?=Existe-t-il une alternative moins chère ?|How much does it cost?=Combien coûte-t-il ?|Do you accept health insurance?=Acceptez-vous l'assurance maladie ?|Take it with a glass of water=Prenez-le avec un verre d'eau"),
                n("Stock et gestion", "Stock=Stock|Out of stock=En rupture de stock|Supplier=Fournisseur|Wholesaler=Grossiste|Delivery=Livraison|Invoice=Facture|Inventory=Inventaire|Price list=Liste des prix|Cold chain=Chaîne du froid|Order form=Bon de commande"),
                n("Réglementation pharmaceutique", "Pharmacy license=Licence de pharmacie|Controlled substance=Substance contrôlée|Counterfeit medicine=Médicament contrefait|Drug regulation=Réglementation des médicaments|Quality control=Contrôle qualité|Marketing authorization=Autorisation de mise sur le marché|Adverse reaction report=Déclaration d'effet indésirable|Pharmacist in charge=Pharmacien responsable|Prescription only=Sur ordonnance uniquement")));

        l.add(ch("Santé publique", "Parler de prévention, d'épidémies et de statistiques de santé",
                n("Prévention et campagnes", "Public health=Santé publique|Prevention=Prévention|Epidemic=Épidémie|Outbreak=Flambée épidémique|Vaccination campaign=Campagne de vaccination|Hygiene=Hygiène|Clean water=Eau potable|Mosquito net=Moustiquaire|Health center=Centre de santé|Awareness campaign=Campagne de sensibilisation"),
                n("Statistiques de santé", "Mortality rate=Taux de mortalité|Birth rate=Taux de natalité|Life expectancy=Espérance de vie|Prevalence=Prévalence|Risk factor=Facteur de risque|Survey=Enquête|Statistics=Statistiques|Population=Population|Health indicator=Indicateur de santé")));

        l.add(ch("Approfondissement : santé et médicaments", "Parler de santé, de symptômes et de traitements",
                n("Chez le médecin", "I have a headache=J'ai mal à la tête|I have a fever=J'ai de la fièvre|I feel dizzy=J'ai des vertiges|Where does it hurt?=Où avez-vous mal ?|How long have you had these symptoms?=Depuis combien de temps avez-vous ces symptômes ?|I need a medical certificate=J'ai besoin d'un certificat médical|The doctor will see you now=Le médecin va vous recevoir maintenant"),
                n("Les médicaments", "Tablet=Comprimé|Capsule=Gélule|Syrup=Sirop|Painkiller=Antidouleur|Antibiotic=Antibiotique|Prescription=Ordonnance|Dose=Dose|Side effects=Effets secondaires"),
                n("Prendre un traitement", "Take one tablet twice a day=Prenez un comprimé deux fois par jour|Take it after meals=Prenez-le après les repas|Do not exceed the dose=Ne dépassez pas la dose|Keep it out of reach of children=Gardez-le hors de portée des enfants|Check the expiry date=Vérifiez la date de péremption|Are you allergic to any medicine?=Êtes-vous allergique à un médicament ?")));

        l.add(ch("Approfondissement : la pharmacie et les prix", "Acheter des médicaments, comparer les prix et les pharmacies",
                n("Demander un médicament", "Good morning, I need some medicine=Bonjour, j'ai besoin d'un médicament|Do you have this medicine in stock?=Avez-vous ce médicament en stock ?|Here is my prescription=Voici mon ordonnance|Can I buy it without a prescription?=Puis-je l'acheter sans ordonnance ?|Is there a generic version?=Existe-t-il une version générique ?|What do you recommend for a cough?=Que recommandez-vous contre la toux ?|How should I take it?=Comment dois-je le prendre ?"),
                n("Les prix des médicaments", "How much is this medicine?=Combien coûte ce médicament ?|It costs five thousand francs=Il coûte cinq mille francs|Is there a cheaper alternative?=Existe-t-il une alternative moins chère ?|The generic is cheaper than the brand=Le générique est moins cher que la marque|Does insurance cover this medicine?=L'assurance couvre-t-elle ce médicament ?|The price has increased this year=Le prix a augmenté cette année|Can I pay by mobile money?=Puis-je payer par mobile money ?|Do you offer a discount?=Faites-vous une réduction ?"),
                n("Comparer les pharmacies", "This pharmacy is cheaper than that one=Cette pharmacie est moins chère que celle-là|Is there a night pharmacy nearby?=Y a-t-il une pharmacie de garde à proximité ?|The pharmacy opens at eight o'clock=La pharmacie ouvre à huit heures|The pharmacist will explain the treatment=Le pharmacien expliquera le traitement|Prices vary from one pharmacy to another=Les prix varient d'une pharmacie à l'autre|The medicine is out of stock=Le médicament est en rupture de stock")));

        l.add(ch("Approfondissement : les administrations", "Se tenir et parler correctement dans une administration",
                n("Accueil et rendez-vous", "Good morning, I have an appointment=Bonjour, j'ai un rendez-vous|I would like to speak to the director, please=Je voudrais parler au directeur, s'il vous plaît|Could you tell me where the reception is?=Pourriez-vous m'indiquer où est l'accueil ?|My appointment is at ten o'clock=Mon rendez-vous est à dix heures|I am sorry to be late=Je suis désolé d'être en retard|Please take a seat=Veuillez vous asseoir|Thank you for your time=Merci pour votre temps"),
                n("Documents et formulaires", "Here is my identity card=Voici ma carte d'identité|I need to fill in this form=Je dois remplir ce formulaire|Where do I sign?=Où dois-je signer ?|Could I have a copy, please?=Puis-je avoir une copie, s'il vous plaît ?|This document is missing=Ce document est manquant|How long will the process take?=Combien de temps la procédure va-t-elle durer ?|Please send me a written confirmation=Veuillez m'envoyer une confirmation écrite"),
                n("Attitude et politesse formelle", "May I ask a question?=Puis-je poser une question ?|Would you mind repeating that?=Pourriez-vous répéter cela ?|I understand your position=Je comprends votre position|With all due respect, sir=Avec tout le respect que je vous dois, monsieur|I appreciate your help=J'apprécie votre aide|I will follow the procedure=Je suivrai la procédure")));

        l.add(ch("Administration publique", "Se repérer dans les institutions et les démarches",
                n("Institutions et fonctions", "Ministry=Ministère|Minister=Ministre|Prefect=Préfet|Mayor=Maire|Town hall=Mairie|Civil servant=Fonctionnaire|Public service=Service public|Government=Gouvernement|Parliament=Parlement|Department=Direction|Director=Directeur"),
                n("Documents administratifs", "Identity card=Carte d'identité|Birth certificate=Acte de naissance|Passport=Passeport|Proof of residence=Justificatif de domicile|Application form=Formulaire de demande|Certificate=Certificat|Official stamp=Cachet officiel|Signature=Signature|Official letter=Courrier officiel|Registration=Enregistrement"),
                n("Au guichet", "Which documents do I need?=De quels documents ai-je besoin ?|Where do I submit the application?=Où dois-je déposer la demande ?|How long will it take?=Combien de temps cela prendra-t-il ?|Please fill in this form=Veuillez remplir ce formulaire|Your file is incomplete=Votre dossier est incomplet|Please come back tomorrow=Veuillez revenir demain|Your application has been approved=Votre demande a été approuvée|Your application has been rejected=Votre demande a été rejetée")));

        l.add(ch("Direction et gestion d'organisation", "Diriger une réunion et administrer une structure",
                n("Direction et gouvernance", "Board of directors=Conseil d'administration|Chief executive officer=Directeur général|Manager=Responsable|Shareholder=Actionnaire|Stakeholder=Partie prenante|Strategy=Stratégie|Budget=Budget|Audit=Audit|Annual report=Rapport annuel|Policy=Politique générale|Meeting minutes=Procès-verbal"),
                n("Réunions et décisions", "The meeting is called to order=La séance est ouverte|Let us move to the next item on the agenda=Passons au point suivant de l'ordre du jour|I propose that we vote=Je propose que nous votions|The motion is adopted=La motion est adoptée|The decision was taken unanimously=La décision a été prise à l'unanimité|The meeting is adjourned=La séance est levée|Do we have a quorum?=Avons-nous le quorum ?"),
                n("Ressources humaines", "Employee=Employé|Employer=Employeur|Recruitment=Recrutement|Job contract=Contrat de travail|Salary=Salaire|Annual leave=Congé annuel|Resignation=Démission|Dismissal=Licenciement|Training=Formation|Performance review=Évaluation des performances")));

        l.add(ch("Finances et comptabilité", "Comprendre les comptes, les paiements et les contrôles",
                n("Termes financiers", "Revenue=Chiffre d'affaires|Profit=Bénéfice|Loss=Perte|Expense=Dépense|Asset=Actif|Liability=Passif|Tax=Impôt|Balance sheet=Bilan|Receipt=Reçu|Loan=Prêt|Interest rate=Taux d'intérêt"),
                n("Banque et paiement", "Bank account=Compte bancaire|Bank transfer=Virement bancaire|Cash=Espèces|Payment deadline=Date limite de paiement|Outstanding balance=Solde impayé|Please settle the invoice=Veuillez régler la facture|The payment has been received=Le paiement a été reçu|The budget has been approved=Le budget a été approuvé"),
                n("Audit et contrôle", "Auditor=Commissaire aux comptes|Financial statement=État financier|Accounting period=Exercice comptable|Tax return=Déclaration d'impôts|Fraud=Fraude|Compliance=Conformité|Internal control=Contrôle interne|Cost=Coût")));

        l.add(ch("Le droit : justice et tribunaux", "Nommer les acteurs, la procédure et les phrases d'audience",
                n("Acteurs de la justice", "Law=Loi|Court=Tribunal|Judge=Juge|Lawyer=Avocat|Prosecutor=Procureur|Witness=Témoin|Defendant=Accusé|Plaintiff=Plaignant|Jury=Jury|Clerk of court=Greffier|Bailiff=Huissier"),
                n("Procédure et jugement", "Trial=Procès|Verdict=Verdict|Sentence=Peine|Appeal=Appel|Evidence=Preuve|Testimony=Témoignage|Hearing=Audience|Charge=Inculpation|Bail=Liberté sous caution|Acquittal=Acquittement|Conviction=Condamnation"),
                n("Phrases d'audience", "The court is now in session=L'audience est ouverte|Do you swear to tell the truth?=Jurez-vous de dire la vérité ?|How do you plead, guilty or not guilty?=Plaidez-vous coupable ou non coupable ?|The defendant is innocent until proven guilty=L'accusé est présumé innocent|I would like to consult a lawyer=Je voudrais consulter un avocat|You have the right to remain silent=Vous avez le droit de garder le silence|Objection, Your Honor=Objection, Votre Honneur")));

        l.add(ch("Droit civil, contrats et droit de la santé", "Lire un contrat et connaître les droits du patient",
                n("Contrats et propriété", "Contract=Contrat|Clause=Clause|Agreement=Accord|Party=Partie|Legal liability=Responsabilité juridique|Damages=Dommages et intérêts|Breach of contract=Rupture de contrat|Property=Propriété|Inheritance=Héritage|Notary=Notaire|Lease=Bail"),
                n("Droits et obligations", "Right=Droit|Duty=Devoir|Obligation=Obligation|Legal=Légal|Illegal=Illégal|Regulation=Règlement|Penalty=Sanction|Fine=Amende|Permit=Permis|Authorization=Autorisation|Compensation=Indemnisation"),
                n("Droit de la santé", "Patient rights=Droits du patient|Informed consent=Consentement éclairé|Medical confidentiality=Secret médical|Medical record=Dossier médical|Malpractice=Faute médicale|Medical certificate=Certificat médical|Health insurance=Assurance maladie|Medical ethics=Éthique médicale|Professional secrecy=Secret professionnel")));

        l.add(ch("Approfondissement : lettres et courriels officiels", "Écrire une lettre ou un courriel formel",
                n("Début et fin d'une lettre", "Dear Sir or Madam=Monsieur, Madame|I am writing to request information=Je vous écris pour demander des informations|I am writing to inform you=Je vous écris pour vous informer|Please find attached the document=Veuillez trouver ci-joint le document|I look forward to your reply=J'attends votre réponse avec impatience|Yours faithfully=Veuillez agréer mes salutations (nom inconnu)|Yours sincerely=Cordialement (nom connu)"),
                n("Demandes formelles", "I would be grateful if you could help me=Je vous serais reconnaissant de bien vouloir m'aider|Could you send me the price list?=Pourriez-vous m'envoyer la liste des prix ?|I would like to request a meeting=Je souhaite demander un rendez-vous|Please let me know if you need more information=Dites-moi si vous avez besoin de plus d'informations|Thank you in advance for your cooperation=Merci d'avance pour votre collaboration|I apologize for the inconvenience=Je m'excuse pour le désagrément")));

        l.add(ch("Approfondissement : rédiger un rapport", "Structurer et écrire un rapport en anglais",
                n("Structure d'un rapport", "Title=Titre|Summary=Résumé|Introduction=Introduction|Findings=Résultats|Conclusion=Conclusion|Recommendations=Recommandations|Appendix=Annexe|Table of contents=Sommaire"),
                n("Phrases d'un rapport", "This report presents the results of our survey=Ce rapport présente les résultats de notre enquête|The purpose of this report is to compare prices=Le but de ce rapport est de comparer les prix|According to the data, prices have increased=D'après les données, les prix ont augmenté|The main finding is that generics are cheaper=La principale constatation est que les génériques sont moins chers|In conclusion, the situation is improving=En conclusion, la situation s'améliore|We recommend lowering the prices=Nous recommandons de baisser les prix|Further research is needed=Des recherches supplémentaires sont nécessaires"),
                n("Chiffres et tendances", "Prices rose by ten percent=Les prix ont augmenté de dix pour cent|Sales fell by half=Les ventes ont baissé de moitié|The number of patients increased=Le nombre de patients a augmenté|The cost remained stable=Le coût est resté stable|Most pharmacies sell generic medicines=La plupart des pharmacies vendent des médicaments génériques|Only a few pharmacies are open at night=Seules quelques pharmacies sont ouvertes la nuit")));

        l.add(ch("Approfondissement : rapport sur les médicaments", "Rédiger un rapport sur les prix des médicaments et les pharmacies",
                n("Présenter l'enquête", "We visited five pharmacies in the city=Nous avons visité cinq pharmacies de la ville|We compared the price of ten medicines=Nous avons comparé le prix de dix médicaments|The survey took place in November=L'enquête a eu lieu en novembre|All prices are in francs=Tous les prix sont en francs|The data comes from the price lists=Les données viennent des listes de prix|The results are shown in the table below=Les résultats figurent dans le tableau ci-dessous"),
                n("Analyser les résultats", "The same medicine costs more in the city center=Le même médicament coûte plus cher au centre-ville|Generic medicines are thirty percent cheaper=Les médicaments génériques sont moins chers de trente pour cent|Prices differ greatly between pharmacies=Les prix diffèrent beaucoup entre les pharmacies|Some medicines are not available everywhere=Certains médicaments ne sont pas disponibles partout|Patients often cannot afford their treatment=Les patients ne peuvent souvent pas payer leur traitement|Health insurance reduces the cost for families=L'assurance maladie réduit le coût pour les familles"),
                n("Conclure et recommander", "In conclusion, prices must be controlled=En conclusion, les prix doivent être contrôlés|We recommend promoting generic medicines=Nous recommandons de promouvoir les médicaments génériques|Pharmacies should display their prices clearly=Les pharmacies devraient afficher clairement leurs prix|The authorities should monitor the market=Les autorités devraient surveiller le marché|These measures will protect patients=Ces mesures protégeront les patients|Thank you for reading this report=Merci d'avoir lu ce rapport")));

        l.add(ch("Approfondissement : discours devant les membres", "Prononcer un discours clair devant des membres",
                n("Ouvrir le discours", "Ladies and gentlemen, good morning=Mesdames et messieurs, bonjour|Dear members, thank you for coming=Chers membres, merci d'être venus|It is an honor to speak to you today=C'est un honneur de vous parler aujourd'hui|Today I will talk about the price of medicines=Aujourd'hui, je vais parler du prix des médicaments|My speech has three parts=Mon discours comporte trois parties|Let me begin with the first point=Permettez-moi de commencer par le premier point"),
                n("Développer ses idées", "First, let us look at the facts=D'abord, regardons les faits|Second, we must listen to the patients=Deuxièmement, nous devons écouter les patients|Third, we need to act together=Troisièmement, nous devons agir ensemble|This is very important for our community=C'est très important pour notre communauté|As you can see, the problem is serious=Comme vous pouvez le voir, le problème est grave|I would like to stress one point=Je voudrais insister sur un point"),
                n("Conclure et répondre aux questions", "To sum up, we must work together=En résumé, nous devons travailler ensemble|Thank you for your attention=Merci de votre attention|I am happy to answer your questions=Je réponds volontiers à vos questions|That is a very good question=C'est une très bonne question|Could you please repeat your question?=Pourriez-vous répéter votre question ?|Thank you, ladies and gentlemen=Merci, mesdames et messieurs")));

        return l;
    }

    static final String[] ICONS = {"🔤", "🗣️", "👋", "🔢", "🙋", "👪", "📝", "🍽️", "🕒", "🧭", "💬", "🎓", "🫀", "🤒", "🩺", "🏥", "💊", "🧾", "🌍", "🩺", "💊", "🏛️", "📋", "💼", "📊", "⚖️", "📜", "✉️", "📄", "💊", "🎤"};

    // sections de l'écran d'accueil : début de chaque section (la dernière valeur = nombre de chapitres)
    static final int[] SECTION = {0, 12, 21, 31};
    static final String[] SECTION_NAMES = {"📘 Cours de base : salutations, nombres, phrases", "🩺 Médecine et pharmacie", "🏛️ Administration, droit et communication"};

    // nombre de chapitres du cours de base ; les suivants forment l'Approfondissement
    static final int CORE = 12;

    static int color(int i) {
        int[] c = {0xFFB9A2F5, 0xFF22C55E, 0xFFFFE74C};
        return c[i % 3];
    }

    static int minutes(Chapter c) {
        return Math.max(5, c.all().size());
    }

    static int notionStart(Chapter c, int i) {
        int s = 0;
        for (int k = 0; k < i; k++) {
            int n = c.notions.get(k).items.size();
            s += 1 + n + LessonActivity.QN + 1;
        }
        return s;
    }

    static int quizStart(Chapter c, int i) {
        return notionStart(c, i) + 1 + c.notions.get(i).items.size();
    }

    static int examStart(Chapter c) {
        return notionStart(c, c.notions.size());
    }

    static int totalSteps(Chapter c) {
        return examStart(c) + 1 + LessonActivity.QN + 1;
    }
}
