package googol;
//package googol;

import java.io.*;
import java.net.*;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONObject;

public class GeminiTextGenerator {

    private static final String API_KEY = System.getenv("GEMINI_API_KEY");

    public static String gerarTexto(String prompt) {
        try {
            // Verifica se a API key está definida
            if (API_KEY == null || API_KEY.isEmpty()) {
                throw new IllegalStateException("Variável de ambiente GEMINI_API_KEY não está definida.");
            }

            // URL da API do Gemini
            String endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=" + API_KEY;

            // Criar JSON do corpo da requisição
            String jsonInput = new JSONObject()
                .put("contents", new JSONArray()
                    .put(new JSONObject()
                        .put("parts", new JSONArray()
                            .put(new JSONObject()
                                .put("text", prompt)
                            )
                        )
                    )
                ).toString();

            // Criar conexão
            URL url = new URL(endpoint);
            HttpURLConnection con = (HttpURLConnection) url.openConnection();
            con.setRequestMethod("POST");
            con.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
            con.setDoOutput(true);

            // Enviar corpo da requisição
            try (OutputStream os = con.getOutputStream()) {
                byte[] input = jsonInput.getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }

            // Verificar código HTTP
            int status = con.getResponseCode();
            System.out.println("HTTP status: " + status);

            InputStream is = (status < 400) ? con.getInputStream() : con.getErrorStream();

            // Ler resposta
            BufferedReader in = new BufferedReader(new InputStreamReader(is));
            StringBuilder response = new StringBuilder();
            String line;
            while ((line = in.readLine()) != null) {
                response.append(line);
            }
            in.close();

            // Analisar JSON de resposta
            JSONObject jsonResponse = new JSONObject(response.toString());

            if (status >= 400) {
                return "Erro da API: " + jsonResponse.toString(2);
            }

            JSONArray candidates = jsonResponse.getJSONArray("candidates");
            if (candidates.length() > 0) {
                JSONObject content = candidates.getJSONObject(0).getJSONObject("content");
                JSONArray parts = content.getJSONArray("parts");
                if (parts.length() > 0) {
                    return parts.getJSONObject(0).getString("text");
                }
            }

            return "Sem resposta do modelo.";
        } catch (Exception e) {
            return "Erro: " + e.getMessage();
        }
    }

    public static void main(String[] args) {
        String prompt = "Escreve um poema sobre o mar.";
        String resposta = gerarTexto(prompt);
        System.out.println("Texto gerado:\n" + resposta);
    }
}
