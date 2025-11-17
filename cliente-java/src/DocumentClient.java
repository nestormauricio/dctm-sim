import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.net.URI;
import java.net.URL;

public class DocumentClient {

    private static final String BASE = "http://127.0.0.1:8000";

    // ----------------- GET simple (JSON) -----------------
    public static String httpGet(String path) throws Exception {
        // URL url = new URL(BASE + path);

        URI uri = URI.create(BASE + path);
        URL url = uri.toURL();

        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setRequestMethod("GET");
        con.setRequestProperty("Accept", "application/json");
        int code = con.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null)
            sb.append(line);
        br.close();
        con.disconnect();
        return sb.toString();
    }

    // ----------------- POST form-data (multipart) para crear documento
    // -----------------
    public static String postFileCreate(String objectName, String ownerName, String filePath) throws Exception {
        String boundary = "----Boundary" + System.currentTimeMillis();
        // URL url = new URL(BASE + "/document/create");

        URI uri = URI.create(BASE + "/document/create");
        URL url = uri.toURL();

        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

        OutputStream out = con.getOutputStream();
        PrintWriter writer = new PrintWriter(new OutputStreamWriter(out, StandardCharsets.UTF_8), true);

        // object_name field
        writer.append("--").append(boundary).append("\r\n");
        writer.append("Content-Disposition: form-data; name=\"object_name\"").append("\r\n\r\n");
        writer.append(objectName).append("\r\n");

        // owner_name field
        writer.append("--").append(boundary).append("\r\n");
        writer.append("Content-Disposition: form-data; name=\"owner_name\"").append("\r\n\r\n");
        writer.append(ownerName).append("\r\n");

        // file field
        File file = new File(filePath);
        if (!file.exists())
            throw new FileNotFoundException("No existe el archivo: " + filePath);

        writer.append("--").append(boundary).append("\r\n");
        writer.append("Content-Disposition: form-data; name=\"content_file\"; filename=\"" + file.getName() + "\"")
                .append("\r\n");
        writer.append("Content-Type: application/octet-stream").append("\r\n\r\n");
        writer.flush();

        FileInputStream fis = new FileInputStream(file);
        byte[] buffer = new byte[4096];
        int bytes;
        while ((bytes = fis.read(buffer)) != -1) {
            out.write(buffer, 0, bytes);
        }
        out.flush();
        fis.close();

        writer.append("\r\n");
        writer.append("--").append(boundary).append("--").append("\r\n");
        writer.close();

        int code = con.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder resp = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null)
            resp.append(line);
        br.close();
        con.disconnect();
        return resp.toString();
    }

    // ----------------- POST simple (x-www-form-urlencoded) para start workflow
    // -----------------
    public static String postForm(String path, String[][] params) throws Exception {
        // URL url = new URL(BASE + path);

        URI uri = URI.create(BASE + path);
        URL url = uri.toURL();

        StringBuilder postData = new StringBuilder();
        for (int i = 0; i < params.length; i++) {
            if (i > 0)
                postData.append("&");
            postData.append(URLEncoder.encode(params[i][0], "UTF-8"));
            postData.append("=");
            postData.append(URLEncoder.encode(params[i][1], "UTF-8"));
        }
        byte[] postBytes = postData.toString().getBytes(StandardCharsets.UTF_8);

        HttpURLConnection con = (HttpURLConnection) url.openConnection();
        con.setDoOutput(true);
        con.setRequestMethod("POST");
        con.setRequestProperty("Content-Type", "application/x-www-form-urlencoded; charset=UTF-8");
        con.setRequestProperty("Content-Length", String.valueOf(postBytes.length));

        try (OutputStream os = con.getOutputStream()) {
            os.write(postBytes);
            os.flush();
        }

        int code = con.getResponseCode();
        InputStream is = (code >= 200 && code < 300) ? con.getInputStream() : con.getErrorStream();
        BufferedReader br = new BufferedReader(new InputStreamReader(is, StandardCharsets.UTF_8));
        StringBuilder sb = new StringBuilder();
        String line;
        while ((line = br.readLine()) != null)
            sb.append(line);
        br.close();
        con.disconnect();
        return sb.toString();
    }

    // ----------------- MAIN: demo completo -----------------
    public static void main(String[] args) {
        try {
            System.out.println("1) GET / => comprobar API");
            System.out.println(httpGet("/"));

            System.out.println("\n2) GET documento obj-0001");
            System.out.println(httpGet("/document/obj-0001"));

            System.out.println("\n3) Crear documento desde Java (multipart).");
            String filePath = "../files/DocumentoPrueba.txt"; // relativo a cliente-java/src -> <= ajusta si es
                                                              // necesario
            // Recomiendo usar la ruta absoluta si da problemas:
            // String filePath =
            // "C:/Users/USER/Documents/Proyectos/Documentum/dctm-sim/files/DocumentoPrueba.txt";

            String createResp = postFileCreate("DocumentoPruebaDesdeJava.txt", "usuario_java", filePath);
            System.out.println("Create response: " + createResp);

            // parsear id creado (búsqueda simple)
            String createdId = null;
            int idx = createResp.indexOf("\"r_object_id\":\"");
            if (idx >= 0) {
                int start = idx + "\"r_object_id\":\"".length();
                int end = createResp.indexOf("\"", start);
                if (end > start)
                    createdId = createResp.substring(start, end);
            }

            if (createdId != null) {
                System.out.println("\n4) GET documento (nuevo) " + createdId);
                System.out.println(httpGet("/document/" + createdId));
            } else {
                System.out.println("No se pudo extraer r_object_id de la respuesta.");
            }

            System.out.println("\n5) Iniciar workflow (POST) para el documento obj-0001");
            String startResp = postForm("/workflow/start", new String[][] {
                    { "object_name", "WF_RevisionDesdeJava" },
                    { "target_document", "obj-0001" },
                    { "creator", "usuario_java" }
            });
            System.out.println("Start workflow response: " + startResp);

            // extraer workflow_id
            String wfId = null;
            idx = startResp.indexOf("\"workflow_id\":\"");
            if (idx >= 0) {
                int start = idx + "\"workflow_id\":\"".length();
                int end = startResp.indexOf("\"", start);
                if (end > start)
                    wfId = startResp.substring(start, end);
            }

            if (wfId != null) {
                System.out.println("\n6) GET workflow " + wfId);
                System.out.println(httpGet("/workflow/" + wfId));

                // extraer primer workitem id para avanzar
                String wiId = null;
                idx = startResp.indexOf("\"primer_workitem\":\"");
                if (idx >= 0) {
                    int start = idx + "\"primer_workitem\":\"".length();
                    int end = startResp.indexOf("\"", start);
                    if (end > start)
                        wiId = startResp.substring(start, end);
                }

                if (wiId != null) {
                    System.out.println("\n7) Avanzar workitem " + wiId);
                    String adv = postForm("/workflow/advance/" + wiId, new String[][] {
                            { "next_user", "revisor_1" }
                    });
                    System.out.println("Advance response: " + adv);

                    System.out.println("\n8) GET workflow (después de avanzar) " + wfId);
                    System.out.println(httpGet("/workflow/" + wfId));
                } else {
                    System.out.println("No se pudo extraer primer_workitem de la respuesta del start.");
                }
            } else {
                System.out.println("No se pudo extraer workflow_id de la respuesta del start.");
            }

            System.out.println("\n--- FIN DEMO ---");

        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}