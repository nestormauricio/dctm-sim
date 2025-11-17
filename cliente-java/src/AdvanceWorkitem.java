import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;

// import java.net.URI;
// import java.net.URL;

public class AdvanceWorkitem {
    public static void main(String[] args) {
        if (args.length < 2) {
            System.out.println("Uso: java AdvanceWorkitem <workitem_id> <performer>");
            return;
        }

        try {
            String workitemId = args[0];
            String performer = URLEncoder.encode(args[1], "UTF-8");

            String endpoint = "http://127.0.0.1:8000/workflow/advance/" + workitemId + "?performer=" + performer;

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

            System.out.println("Respuesta del servidor:");
            System.out.println(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// import java.io.BufferedReader;
// import java.io.InputStreamReader;
// import java.io.OutputStream;
// import java.net.HttpURLConnection;
// import java.net.URL;

// public class AdvanceWorkitem {

// public static void main(String[] args) {
// if (args.length != 2) {
// System.out.println("Uso: java AdvanceWorkitem <workitem_id> <performer>");
// return;
// }

// String workitemId = args[0];
// String performer = args[1];

// String endpoint = "http://127.0.0.1:8000/workflow/advance/" + workitemId +
// "?performer=" + performer;

// try {
// System.out.println("Llamando API: " + endpoint);

// URL url = new URL(endpoint);
// HttpURLConnection con = (HttpURLConnection) url.openConnection();

// con.setRequestMethod("POST");
// con.setRequestProperty("Accept", "application/json");

// // POST sin cuerpo
// con.setDoOutput(true);
// OutputStream os = con.getOutputStream();
// os.flush();
// os.close();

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
// import java.net.URLEncoder;

// public class AdvanceWorkitem {
// public static void main(String[] args) {
// try {
// String workitemId = "wi-1763412065"; // Cambiar por tu workitem_id
// String performer = URLEncoder.encode("juan", "UTF-8");
// String endpoint = "http://127.0.0.1:8000/workflow/advance/" + workitemId +
// "?performer=" + performer;

// URL url = new URL(endpoint);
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

// System.out.println("Workitem avanzado:");
// System.out.println(response.toString());

// } catch (Exception ex) {
// ex.printStackTrace();
// }
// }
// }