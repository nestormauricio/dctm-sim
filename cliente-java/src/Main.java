import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

public class Main {

    public static void main(String[] args) {
        try {
            String endpoint = "http://127.0.0.1:8000/document/obj-0001";

            System.out.println("Llamando API: " + endpoint);

            // URL url = new URL(endpoint);

            URI uri = URI.create(endpoint);
            URL url = uri.toURL();

            HttpURLConnection con = (HttpURLConnection) url.openConnection();

            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");

            BufferedReader br = new BufferedReader(
                    new InputStreamReader(con.getInputStream(), "utf-8"));

            StringBuilder response = new StringBuilder();
            String line;

            while ((line = br.readLine()) != null) {
                response.append(line);
            }

            br.close();
            con.disconnect();

            System.out.println("Respuesta del servidor:");
            System.out.println(response.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}