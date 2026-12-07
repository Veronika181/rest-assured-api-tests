package cz.veronika.api.config;

/** Nastavení testů ze systémových vlastností (předává je Maven). */
public final class ApiConfig {

    private ApiConfig() {
    }

    public static String baseUri() {
        return System.getProperty("baseUri", "https://restful-booker.herokuapp.com");
    }

    /** Veřejné testovací přihlašovací údaje, které Restful Booker uvádí ve své dokumentaci. */
    public static String username() {
        return System.getProperty("apiUser", "admin");
    }

    public static String password() {
        return System.getProperty("apiPassword", "password123");
    }
}
