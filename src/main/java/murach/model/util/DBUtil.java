package murach.model.util;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;
import java.util.HashMap;
import java.util.Map;

public class DBUtil {
    private static final EntityManagerFactory emf;

    static {
        Map<String, String> props = new HashMap<>();

        String dbUrl = System.getenv("DB_URL");
        String dbUser = System.getenv("DB_USER");
        String dbPass = System.getenv("DB_PASSWORD");

        if (dbUrl != null && !dbUrl.isEmpty()) {
            props.put("jakarta.persistence.jdbc.url", dbUrl);
        }
        if (dbUser != null && !dbUser.isEmpty()) {
            props.put("jakarta.persistence.jdbc.user", dbUser);
        }
        if (dbPass != null && !dbPass.isEmpty()) {
            props.put("jakarta.persistence.jdbc.password", dbPass);
        }

        emf = Persistence.createEntityManagerFactory("emailList", props);
    }
    public static EntityManagerFactory getEmf() {
        return emf;
    }
}
