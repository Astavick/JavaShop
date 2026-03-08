import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;

public class FirebaseAuth {

    private static final String API_KEY = "AIzaSyBO-jWoCHE7pMa2AJs9NnNc97d6uW7QTwo";
    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private String currentUserEmail = "";
    private String idToken = "";

    public String login(String email, String password) {
        try {
            String url = "https://identitytoolkit.googleapis.com/v1/accounts:signInWithPassword?key=" + API_KEY;
            String payload = "{\"email\":\"" + email + "\",\"password\":\"" + password + "\",\"returnSecureToken\":true}";

            HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int status = conn.getResponseCode();
            System.out.println("Login response code: " + status);

            if (status == 200) {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line);

                String resp = response.toString();

                // Find idToken regardless of spacing
                int tokenStart = resp.indexOf("idToken");
                if (tokenStart != -1) {
                    int quoteStart = resp.indexOf("\"", resp.indexOf(":", tokenStart)) + 1;
                    int quoteEnd = resp.indexOf("\"", quoteStart);
                    idToken = resp.substring(quoteStart, quoteEnd);
                    System.out.println("Token length: " + idToken.length());
                    currentUserEmail = email;
                    return email.equals(ADMIN_EMAIL) ? "admin" : "user";
                } else {
                    System.out.println("Token not found in response!");
                    return "fail";
                }

            } else {
                BufferedReader br = new BufferedReader(new InputStreamReader(conn.getErrorStream()));
                StringBuilder response = new StringBuilder();
                String line;
                while ((line = br.readLine()) != null) response.append(line);
                System.out.println("Login error: " + response.toString());
                return "fail";
            }

        } catch (Exception e) {
            e.printStackTrace();
            return "fail";
        }
    }

    public String getIdToken() { return idToken; }
    public String getCurrentUserEmail() { return currentUserEmail; }
}