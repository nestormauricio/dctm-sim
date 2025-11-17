import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class ListDocuments {
    public static void main(String[] args) {
        try {
            String endpoint = "http://127.0.0.1:8000/documents";
            System.out.println("Llamando API: " + endpoint);

            URL url = new URL(endpoint);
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

            System.out.println("Documentos en el repositorio:");
            System.out.println(response.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}