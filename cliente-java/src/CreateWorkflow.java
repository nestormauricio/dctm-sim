import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;

import java.net.URI;
import java.net.URL;

public class CreateWorkflow {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java CreateWorkflow <workflow_name> <creator> <target_document>");
            return;
        }

        try {
            String workflowName = URLEncoder.encode(args[0], "UTF-8");
            String creator = URLEncoder.encode(args[1], "UTF-8");
            String targetDocument = URLEncoder.encode(args[2], "UTF-8");

            String endpoint = "http://127.0.0.1:8000/workflow/start?workflow_name=" + workflowName +
                    "&creator=" + creator + "&target_document=" + targetDocument;

            System.out.println("Llamando API: " + endpoint);

            // URL url = new URL(endpoint);

            URI uri = URI.create(endpoint);
            URL url = uri.toURL();

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");

            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            System.out.println("Workflow creado:");
            System.out.println(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// import java.io.*;
// import java.net.HttpURLConnection;
// import java.net.URL;
// import java.net.URLEncoder;

// public class CreateWorkflow {
// public static void main(String[] args) {
// try {
// String endpoint = "http://127.0.0.1:8000/workflow/start";
// String workflowName = URLEncoder.encode("Prueba_Workflow", "UTF-8");
// String creator = URLEncoder.encode("dmadmin", "UTF-8");
// String targetDocument = URLEncoder.encode("obj-0001", "UTF-8");

// String query =
// String.format("?workflow_name=%s&creator=%s&target_document=%s",
// workflowName, creator, targetDocument);

// URL url = new URL(endpoint + query);
// HttpURLConnection con = (HttpURLConnection) url.openConnection();
// con.setRequestMethod("POST");
// con.setRequestProperty("Accept", "application/json");

// BufferedReader br = new BufferedReader(new
// InputStreamReader(con.getInputStream(), "UTF-8"));
// StringBuilder response = new StringBuilder();
// String line;
// while ((line = br.readLine()) != null) {
// response.append(line);
// }
// br.close();
// con.disconnect();

// System.out.println("Workflow creado:");
// System.out.println(response.toString());

// } catch (Exception ex) {
// ex.printStackTrace();
// }
// }
// }