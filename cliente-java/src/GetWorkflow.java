import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;

import java.net.URI;
import java.net.URL;

public class GetWorkflow {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.out.println("Uso: java GetWorkflow <workflow_id>");
            return;
        }

        try {
            String workflowId = args[0];
            String endpoint = "http://127.0.0.1:8000/workflow/" + workflowId;

            System.out.println("Llamando API: " + endpoint);

            // URL url = new URL(endpoint);

            URI uri = URI.create(endpoint);
            URL url = uri.toURL();

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("GET");

            BufferedReader br = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = br.readLine()) != null) {
                response.append(line);
            }
            br.close();

            System.out.println("Respuesta del servidor:");
            System.out.println(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// import java.io.BufferedReader;
// import java.io.InputStreamReader;
// import java.net.HttpURLConnection;
// import java.net.URL;

// public class GetWorkflow {

// public static void main(String[] args) {
// if (args.length != 1) {
// System.out.println("Uso: java GetWorkflow <workflow_id>");
// return;
// }

// String workflowId = args[0];
// String endpoint = "http://127.0.0.1:8000/workflow/" + workflowId;

// try {
// System.out.println("Llamando API: " + endpoint);

// URL url = new URL(endpoint);
// HttpURLConnection con = (HttpURLConnection) url.openConnection();

// con.setRequestMethod("GET");
// con.setRequestProperty("Accept", "application/json");

// BufferedReader br = new BufferedReader(
// new InputStreamReader(con.getInputStream(), "utf-8"));

// StringBuilder response = new StringBuilder();
// String line;

// while ((line = br.readLine()) != null) {
// response.append(line);
// }

// br.close();
// con.disconnect();

// System.out.println("Respuesta del servidor:");
// System.out.println(response.toString());

// } catch (Exception ex) {
// ex.printStackTrace();
// }
// }
// }

// import java.io.*;
// import java.net.HttpURLConnection;
// import java.net.URL;

// public class GetWorkflow {
// public static void main(String[] args) {
// try {
// // String workflowId = "wf-1763412065"; // Cambiar por tu workflow_id
// String workflowId = "wf-1763417587"; // Cambiar por tu workflow_id
// String endpoint = "http://127.0.0.1:8000/workflow/" + workflowId;

// URL url = new URL(endpoint);
// HttpURLConnection con = (HttpURLConnection) url.openConnection();
// con.setRequestMethod("GET");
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

// System.out.println("Detalle del workflow:");
// System.out.println(response.toString());

// } catch (Exception ex) {
// ex.printStackTrace();
// }
// }
// }