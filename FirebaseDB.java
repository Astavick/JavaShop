import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import java.util.*;

public class FirebaseDB {

    private static final String PROJECT_ID = "cat1javashop";
    private static final String BASE_URL = "https://firestore.googleapis.com/v1/projects/" + PROJECT_ID + "/databases/(default)/documents";

    private String idToken;

    public FirebaseDB(String idToken) {
        this.idToken = idToken;
    }

    // Load all products from Firestore
    public List<Product> loadProducts() {
        List<Product> products = new ArrayList<>();
        try {
            String url = BASE_URL + "/products";
            HttpURLConnection conn = openConnection(url, "GET");
            int status = conn.getResponseCode();
            System.out.println("Load products response: " + status);

            if (status == 200) {
                String response = readResponse(conn);

                String[] docs = response.split("\"fields\"");
                for (int i = 1; i < docs.length; i++) {
                    String doc = docs[i];
                    try {
                        String name = extractFirestoreField(doc, "name");
                        String priceStr = extractFirestoreField(doc, "price");
                        String idStr = extractFirestoreField(doc, "id");

                        System.out.println("Parsing — name: " + name + " price: " + priceStr + " id: " + idStr);

                        if (!name.isEmpty() && !priceStr.isEmpty()) {
                            int id = idStr.isEmpty() ? i : Integer.parseInt(idStr.trim());
                            double price = Double.parseDouble(priceStr.trim());
                            products.add(new Product(id, name, price));
                            System.out.println("Loaded: " + name + " KSh " + price);
                        }
                    } catch (Exception e) {
                        System.out.println("Skipping malformed product: " + e.getMessage());
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return products;
    }

    // Save an order to Firestore
    public boolean saveOrder(List<Product> items, double total, String userEmail) {
        try {
            StringBuilder itemsJson = new StringBuilder();
            for (int i = 0; i < items.size(); i++) {
                Product p = items.get(i);
                itemsJson.append("{\"mapValue\":{\"fields\":{")
                    .append("\"name\":{\"stringValue\":\"").append(p.getName()).append("\"},")
                    .append("\"price\":{\"doubleValue\":").append(p.getPrice()).append("}")
                    .append("}}}");
                if (i < items.size() - 1) itemsJson.append(",");
            }

            String payload = "{\"fields\":{"
                + "\"userEmail\":{\"stringValue\":\"" + userEmail + "\"},"
                + "\"total\":{\"doubleValue\":" + total + "},"
                + "\"timestamp\":{\"stringValue\":\"" + new Date() + "\"},"
                + "\"items\":{\"arrayValue\":{\"values\":[" + itemsJson + "]}}"
                + "}}";

            String url = BASE_URL + "/orders";
            HttpURLConnection conn = openConnection(url, "POST");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            System.out.println("Save order response: " + code);
            return code == 200 || code == 201;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Add a product to Firestore
    public boolean addProduct(int id, String name, double price) {
        try {
            String payload = "{\"fields\":{"
                + "\"id\":{\"integerValue\":" + id + "},"
                + "\"name\":{\"stringValue\":\"" + name + "\"},"
                + "\"price\":{\"doubleValue\":" + price + "}"
                + "}}";

            String url = BASE_URL + "/products";
            HttpURLConnection conn = openConnection(url, "POST");
            conn.setDoOutput(true);
            try (OutputStream os = conn.getOutputStream()) {
                os.write(payload.getBytes(StandardCharsets.UTF_8));
            }

            int code = conn.getResponseCode();
            System.out.println("Add product response: " + code);
            return code == 200 || code == 201;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Remove a product from Firestore
    public boolean removeProduct(int id) {
        try {
            String url = BASE_URL + "/products?pageSize=50";
            HttpURLConnection conn = openConnection(url, "GET");
            int getCode = conn.getResponseCode();
            System.out.println("Get products response: " + getCode);

            if (getCode != 200) return false;

            String response = readResponse(conn);

            String[] parts = response.split("\"name\": \"");
            System.out.println("Total parts found: " + parts.length);

            for (int i = 1; i < parts.length; i++) {
                String part = parts[i];
                String docPath = part.substring(0, part.indexOf("\""));
                System.out.println("Doc path: " + docPath);

                String idVal = extractFirestoreField(part, "id");
                System.out.println("Doc id: " + idVal + " looking for: " + id);

                if (!idVal.isEmpty() && Integer.parseInt(idVal.trim()) == id) {
                    String deleteUrl = "https://firestore.googleapis.com/v1/" + docPath;
                    System.out.println("Deleting: " + deleteUrl);

                    HttpURLConnection delConn = openConnection(deleteUrl, "DELETE");
                    int code = delConn.getResponseCode();
                    System.out.println("Delete response: " + code);
                    return code == 200 || code == 204;
                }
            }

            System.out.println("Product id " + id + " not found.");
            return false;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Helper: open HTTP connection with auth token
    private HttpURLConnection openConnection(String url, String method) throws IOException {
        HttpURLConnection conn = (HttpURLConnection) new URL(url).openConnection();
        conn.setRequestMethod(method);
        conn.setRequestProperty("Content-Type", "application/json");
        conn.setRequestProperty("Authorization", "Bearer " + idToken);
        return conn;
    }

    // Helper: read full response body
    private String readResponse(HttpURLConnection conn) throws IOException {
        BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream()));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null) sb.append(line);
        return sb.toString();
    }

    // Helper: extract a field value from Firestore JSON
    private String extractFirestoreField(String doc, String fieldName) {
        int fieldIndex = doc.indexOf("\"" + fieldName + "\"");
        if (fieldIndex == -1) return "";

        String sub = doc.substring(fieldIndex);

        int sv = sub.indexOf("stringValue");
        int dv = sub.indexOf("doubleValue");
        int iv = sub.indexOf("integerValue");

        int closest = Integer.MAX_VALUE;
        String type = "";
        if (sv != -1 && sv < closest) { closest = sv; type = "stringValue"; }
        if (dv != -1 && dv < closest) { closest = dv; type = "doubleValue"; }
        if (iv != -1 && iv < closest) { closest = iv; type = "integerValue"; }

        if (type.isEmpty()) return "";

        int colonPos = sub.indexOf(":", closest);
        if (colonPos == -1) return "";

        int start = colonPos + 1;
        while (start < sub.length() && (sub.charAt(start) == ' ' || sub.charAt(start) == '"')) {
            start++;
        }

        int end;
        if (type.equals("stringValue")) {
            end = sub.indexOf("\"", start);
        } else {
            end = sub.indexOf("}", start);
            int comma = sub.indexOf(",", start);
            if (comma != -1 && comma < end) end = comma;
        }

        if (end == -1) return "";
        return sub.substring(start, end).trim().replace("\"", "");
    }
}