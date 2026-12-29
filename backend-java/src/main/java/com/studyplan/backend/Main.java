package com.studyplan.backend;

/** Point d'entrée du backend : lit PORT et DB_PATH, ouvre SQLite, démarre le serveur. */
public class Main {

    public static void main(String[] args) throws Exception {
        int port = Integer.parseInt(System.getenv().getOrDefault("PORT", "3000"));
        String dbPath = System.getenv().getOrDefault("DB_PATH", "studyplan.db");

        Database db = new Database(dbPath);
        ApiServer server = new ApiServer("127.0.0.1", port, db);
        server.start();

        System.out.println("StudyPlan backend (Java): http://127.0.0.1:" + port);
        System.out.println("Base SQLite: " + db.dbPath);
    }
}
