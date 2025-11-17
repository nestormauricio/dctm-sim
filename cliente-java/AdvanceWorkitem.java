import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class AdvanceWorkitem {
    public static void main(String[] args) {
        try {
            String workitemId = "wi-1763412065"; // Cambiar por tu workitem_id
            String performer = URLEncoder.encode("juan", "UTF-8");
            String endpoint = "http://127.0.0.1:8000/workflow/advance/" + workitemId + "?performer=" + performer;

            URL url = new URL(endpoint);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Accept", "application/json");

            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
            con.disconnect();

            System.out.println("Workitem avanzado:");
            System.out.println(response.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}