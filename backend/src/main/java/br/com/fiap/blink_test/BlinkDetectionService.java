package br.com.fiap.blink_test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Base64;

@Service
public class BlinkDetectionService {

    private static final String PYTHON_SCRIPT_PATH = "src/main/java/br/com/fiap/blink_test/python/detect_blink.py";
    private static final String PYTHON_EXECUTABLE = "venv/Scripts/python.exe";

    public BlinkDetectionResponse detectBlink(String base64Image, double threshold) 
            throws Exception {
        
        // Decodifica Base64 para imagem
        byte[] imageBytes = Base64.getDecoder().decode(base64Image);
        
        // Salva temporariamente
        Path tempImagePath = Files.createTempFile("blink_", ".jpg");
        Files.write(tempImagePath, imageBytes);

        try {
            // Obtém a raiz do projeto
            Path projectRoot = Paths.get("").toAbsolutePath();
            String pythonExec = projectRoot.resolve(PYTHON_EXECUTABLE).toString();
            String scriptPath = projectRoot.resolve(PYTHON_SCRIPT_PATH).toString();
            
            // Log para debug
            System.out.println("=== DEBUG PYTHON ===");
            System.out.println("Working Directory: " + projectRoot);
            System.out.println("Python Executable: " + pythonExec);
            System.out.println("Script Path: " + scriptPath);
            System.out.println("Image Path: " + tempImagePath.toString());
            System.out.println("Threshold: " + threshold);
            
            // Verifica se os arquivos existem
            if (!Files.exists(Paths.get(pythonExec))) {
                throw new RuntimeException("Python executable não encontrado em: " + pythonExec);
            }
            if (!Files.exists(Paths.get(scriptPath))) {
                throw new RuntimeException("Script Python não encontrado em: " + scriptPath);
            }

            // Chama script Python
            ProcessBuilder processBuilder = new ProcessBuilder(
                pythonExec,
                scriptPath,
                tempImagePath.toString(),
                String.valueOf(threshold)
            );
            
            processBuilder.directory(projectRoot.toFile());
            processBuilder.redirectErrorStream(true);
            
            Process process = processBuilder.start();

            // Lê resultado
            BufferedReader reader = new BufferedReader(
                new InputStreamReader(process.getInputStream())
            );
            
            StringBuilder output = new StringBuilder();
            String line;
            while ((line = reader.readLine()) != null) {
                System.out.println("Python output: " + line);
                // Só adiciona ao output se for JSON (começa com {)
                if (line.trim().startsWith("{")) {
                    output.append(line);
                }
            }

            int exitCode = process.waitFor();
            
            if (exitCode != 0) {
                throw new RuntimeException("Erro ao executar Python (exit code " + exitCode + ")");
            }

            String jsonOutput = output.toString().trim();
            System.out.println("JSON recebido: " + jsonOutput);
            
            if (jsonOutput.isEmpty() || !jsonOutput.startsWith("{")) {
                throw new RuntimeException("Output do Python não é JSON válido: " + jsonOutput);
            }

            // Parse JSON
            ObjectMapper mapper = new ObjectMapper();
            JsonNode result = mapper.readTree(jsonOutput);

            if (!result.has("ear") || !result.has("face_detected")) {
                throw new RuntimeException("JSON não contém campos obrigatórios: " + jsonOutput);
            }

            double ear = result.get("ear").asDouble();
            boolean faceDetected = result.get("face_detected").asBoolean();

            System.out.println("=== RESULTADO ===");
            System.out.println("EAR: " + ear);
            System.out.println("Face detectada: " + faceDetected);

            return new BlinkDetectionResponse(ear, faceDetected);

        } catch (Exception e) {
            System.err.println("ERRO: " + e.getMessage());
            e.printStackTrace();
            throw e;
        } finally {
            Files.deleteIfExists(tempImagePath);
        }
    }
}