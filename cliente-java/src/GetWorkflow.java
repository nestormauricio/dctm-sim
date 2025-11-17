import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

public class GetWorkflow {
    public static void main(String[] args) {
        try {
            // String workflowId = "wf-1763412065"; // Cambiar por tu workflow_id
            String workflowId = "wf-1763417587"; // Cambiar por tu workflow_id
            String endpoint = "http://127.0.0.1:8000/workflow/" + workflowId;

            URL url = new URL(endpoint);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");
            con.setRequestProperty("Accept", "application/json");

            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "UTF-8"));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();
            con.disconnect();

            System.out.println("Detalle del workflow:");
            System.out.println(response.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}