import java.io.*;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.Paths;

import java.net.URI;
import java.net.URL;

public class CreateDocument {
    public static void main(String[] args) {
        if (args.length < 3) {
            System.out.println("Uso: java CreateDocument <object_name> <owner_name> <file_path>");
            return;
        }

        String objectName = args[0];
        String ownerName = args[1];
        String filePath = args[2];

        String boundary = "----DocumentBoundary" + System.currentTimeMillis();

        try {
            // URL url = new URL("http://127.0.0.1:8000/document/create");

            URI uri = URI.create("http://127.0.0.1:8000/document/create");
            URL url = uri.toURL();

            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setDoOutput(true);
            con.setRequestProperty("Content-Type", "multipart/form-data; boundary=" + boundary);

            DataOutputStream out = new DataOutputStream(con.getOutputStream());

            // Campo object_name
            out.writeBytes("--" + boundary + "\r\n");
            out.writeBytes("Content-Disposition: form-data; name=\"object_name\"\r\n\r\n");
            out.writeBytes(objectName + "\r\n");

            // Campo owner_name
            out.writeBytes("--" + boundary + "\r\n");
            out.writeBytes("Content-Disposition: form-data; name=\"owner_name\"\r\n\r\n");
            out.writeBytes(ownerName + "\r\n");

            // Archivo
            File file = new File(filePath);
            String fileName = file.getName();
            out.writeBytes("--" + boundary + "\r\n");
            out.writeBytes("Content-Disposition: form-data; name=\"content_file\"; filename=\"" + fileName + "\"\r\n");
            out.writeBytes("Content-Type: application/octet-stream\r\n\r\n");
            Files.copy(file.toPath(), out);
            out.writeBytes("\r\n");

            out.writeBytes("--" + boundary + "--\r\n");
            out.flush();
            out.close();

            BufferedReader in = new BufferedReader(new InputStreamReader(con.getInputStream(), "utf-8"));
            String line;
            StringBuilder response = new StringBuilder();
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

            System.out.println("Documento creado:");
            System.out.println(response.toString());

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}

// import java.io.*;
// import java.net.HttpURLConnection;
// import java.net.URL;

// public class CreateDocument {

// public static void main(String[] args) {
// if (args.length != 3) {
// System.out.println("Uso: java CreateDocument <object_name> <owner_name>
// <file_path>");
// return;
// }

// String objectName = args[0];
// String ownerName = args[1];
// String filePath = args[2];

// String boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW"; // cualquier
// string único
// String LINE_FEED = "\r\n";

// try {
// File uploadFile = new File(filePath);
// if (!uploadFile.exists()) {
// System.out.println("Archivo no encontrado: " + filePath);
// return;
// }

// URL url = new URL("http://127.0.0.1:8000/document/create");
// HttpURLConnection conn = (HttpURLConnection) url.openConnection();
// conn.setUseCaches(false);
// conn.setDoOutput(true);
// conn.setDoInput(true);
// conn.setRequestMethod("POST");
// conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=" +
// boundary);

// OutputStream outputStream = conn.getOutputStream();
// PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream,
// "UTF-8"), true);

// // ----- object_name -----
// writer.append("--").append(boundary).append(LINE_FEED);
// writer.append("Content-Disposition: form-data;
// name=\"object_name\"").append(LINE_FEED);
// writer.append("Content-Type: text/plain; charset=UTF-8").append(LINE_FEED);
// writer.append(LINE_FEED);
// writer.append(objectName).append(LINE_FEED);
// writer.flush();

// // ----- owner_name -----
// writer.append("--").append(boundary).append(LINE_FEED);
// writer.append("Content-Disposition: form-data;
// name=\"owner_name\"").append(LINE_FEED);
// writer.append("Content-Type: text/plain; charset=UTF-8").append(LINE_FEED);
// writer.append(LINE_FEED);
// writer.append(ownerName).append(LINE_FEED);
// writer.flush();

// // ----- content_file -----
// writer.append("--").append(boundary).append(LINE_FEED);
// writer.append(
// "Content-Disposition: form-data; name=\"content_file\"; filename=\"" +
// uploadFile.getName() + "\"")
// .append(LINE_FEED);
// writer.append("Content-Type: application/octet-stream").append(LINE_FEED);
// writer.append(LINE_FEED);
// writer.flush();

// FileInputStream inputStream = new FileInputStream(uploadFile);
// byte[] buffer = new byte[4096];
// int bytesRead;
// while ((bytesRead = inputStream.read(buffer)) != -1) {
// outputStream.write(buffer, 0, bytesRead);
// }
// outputStream.flush();
// inputStream.close();

// writer.append(LINE_FEED);
// writer.flush();

// // ----- end boundary -----
// writer.append("--").append(boundary).append("--").append(LINE_FEED);
// writer.close();

// // Leer la respuesta
// int status = conn.getResponseCode();
// InputStream responseStream = (status >= 200 && status < 300) ?
// conn.getInputStream()
// : conn.getErrorStream();
// BufferedReader br = new BufferedReader(new InputStreamReader(responseStream,
// "UTF-8"));
// String line;
// StringBuilder response = new StringBuilder();
// while ((line = br.readLine()) != null) {
// response.append(line);
// }
// br.close();
// conn.disconnect();

// System.out.println("Respuesta del servidor:");
// System.out.println(response.toString());

// } catch (Exception e) {
// e.printStackTrace();
// }
// }
// }

// import java.io.*;
// import java.net.HttpURLConnection;
// import java.net.URL;
// import java.nio.file.Files;

// public class CreateDocument {
// public static void main(String[] args) {
// if (args.length < 3) {
// System.out.println("Uso: java CreateDocument <object_name> <owner_name>
// <path_al_archivo>");
// return;
// }

// String objectName = args[0];
// String ownerName = args[1];
// String filePath = args[2];

// String boundary = "----WebKitFormBoundary7MA4YWxkTrZu0gW";

// try {
// URL url = new URL("http://127.0.0.1:8000/document/create");
// HttpURLConnection con = (HttpURLConnection) url.openConnection();
// con.setRequestMethod("POST");
// con.setDoOutput(true);
// con.setRequestProperty("Content-Type", "multipart/form-data; boundary=" +
// boundary);

// OutputStream os = con.getOutputStream();
// PrintWriter writer = new PrintWriter(new OutputStreamWriter(os, "UTF-8"),
// true);

// // object_name
// writer.append("--" + boundary).append("\r\n");
// writer.append("Content-Disposition: form-data;
// name=\"object_name\"").append("\r\n\r\n");
// writer.append(objectName).append("\r\n");

// // owner_name
// writer.append("--" + boundary).append("\r\n");
// writer.append("Content-Disposition: form-data;
// name=\"owner_name\"").append("\r\n\r\n");
// writer.append(ownerName).append("\r\n");

// // content_file
// writer.append("--" + boundary).append("\r\n");
// writer.append("Content-Disposition: form-data; name=\"content_file\";
// filename=\""
// + new File(filePath).getName() + "\"").append("\r\n");
// writer.append("Content-Type: application/octet-stream").append("\r\n\r\n");
// writer.flush();

// Files.copy(new File(filePath).toPath(), os);
// os.flush();

// writer.append("\r\n");
// writer.append("--" + boundary + "--").append("\r\n");
// writer.close();

// BufferedReader br = new BufferedReader(new
// InputStreamReader(con.getInputStream(), "utf-8"));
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