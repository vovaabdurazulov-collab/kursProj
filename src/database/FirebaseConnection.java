package database;

import com.google.auth.oauth2.GoogleCredentials;
import com.google.cloud.firestore.Firestore;
import com.google.firebase.FirebaseApp;
import com.google.firebase.FirebaseOptions;
import com.google.firebase.cloud.FirestoreClient;

import java.io.FileInputStream;
import java.io.IOException;

public class FirebaseConnection {

    private static boolean initialized = false;

    public static void init() throws IOException {
        if (initialized) return;

        FileInputStream serviceAccount =
                new FileInputStream("src/main/resources/serviceAccountKey.json");

        FirebaseOptions options = FirebaseOptions.builder()
                .setCredentials(GoogleCredentials.fromStream(serviceAccount))
                // Если используете Realtime Database, раскомментируйте строку ниже:
                // .setDatabaseUrl("https://firebaseio.com")
                .build();

        FirebaseApp.initializeApp(options);
        initialized = true;
    }

    // Получение клиента для работы с Cloud Firestore
    public static Firestore getFirestore() throws IOException {
        init();
        return FirestoreClient.getFirestore();
    }
}
