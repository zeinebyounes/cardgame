MemoryCard - projet Android (Java, SQLite)

Ouvrir : Android Studio > File > Open > dossier MemoryCard (pas le dossier app).
Attendre la fin du Gradle Sync (internet requis la 1ere fois), puis Run.

Repartition 50/50
- Partie "donnees + securite" (package data) : DatabaseHelper, PasswordUtils, UserDao, Score, ScoreDao, CardData
- Partie "UI + logique du jeu" : LoginActivity, RegisterActivity, MenuActivity, GameActivity, LeaderboardActivity + res/layout/*.xml

Fonctionnalites : inscription/connexion (SHA-256 + salt), 3 niveaux (6/8/12 paires, emoji),
compteur de coups, chrono, sauvegarde du score, top 10 par niveau, historique personnel.
