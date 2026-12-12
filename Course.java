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
            "MOIS 1 — Les bases\nChapitres 1 à 4 : alphabet, sons difficiles, salutations, nombres.\n\n"
            + "MOIS 2 — Se présenter et les phrases simples\nChapitres 5 à 7 : se présenter, famille, verbes de base.\n\n"
            + "MOIS 3 — Vie quotidienne\nChapitres 8 et 9 : nourriture, jours, mois, heure.\n\n"
            + "MOIS 4 — Se débrouiller\nChapitre 10 : demander son chemin, acheter, demander de l'aide.\n\n"
            + "MOIS 5 — Discuter\nChapitre 11 : parler de soi, du travail, des loisirs.\n\n"
            + "MOIS 6 — Parler avec assurance\nChapitre 12 : donner son avis, argumenter + révision de tous les chapitres.\n\n"
            + "Conseil : 20 à 30 minutes par jour, avec le rappel du soir. Chaque interrogation et chaque examen comptent 10 questions orales, notées sur 20 : il faut 18/20 pour continuer.";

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

        return l;
    }

    static final String[] ICONS = {"🔤", "🗣️", "👋", "🔢", "🙋", "👪", "📝", "🍽️", "🕒", "🧭", "💬", "🎓"};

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
