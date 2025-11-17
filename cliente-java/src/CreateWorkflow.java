import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

public class CreateWorkflow {
    public static void main(String[] args) {
        try {
            String endpoint = "http://127.0.0.1:8000/workflow/start";
            String workflowName = URLEncoder.encode("Prueba_Workflow", "UTF-8");
            String creator = URLEncoder.encode("dmadmin", "UTF-8");
            String targetDocument = URLEncoder.encode("obj-0001", "UTF-8");

            String query = String.format("?workflow_name=%s&creator=%s&target_document=%s",
                    workflowName, creator, targetDocument);

            URL url = new URL(endpoint + query);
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

            System.out.println("Workflow creado:");
            System.out.println(response.toString());

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}