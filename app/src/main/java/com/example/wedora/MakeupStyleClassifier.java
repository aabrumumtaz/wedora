package com.example.wedora;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.graphics.Bitmap;

import org.tensorflow.lite.Interpreter;

import java.io.BufferedReader;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.MappedByteBuffer;
import java.nio.channels.FileChannel;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class MakeupStyleClassifier {

    public static class PredictionResult {
        public final String styleLabel;
        public final int confidencePercent;
        public final Map<String, Integer> allScores;

        public PredictionResult(String styleLabel, int confidencePercent, Map<String, Integer> allScores) {
            this.styleLabel = styleLabel;
            this.confidencePercent = confidencePercent;
            this.allScores = allScores;
            // TensorFlow Lite helper for on-device bridal makeup style classification.
        }
    }

    private static final int INPUT_SIZE = 224;
    private static final int PIXEL_SIZE = 3;
    private static final int BYTES_PER_CHANNEL = 4;

    private final Interpreter interpreter;
    private final List<String> labels;

    public MakeupStyleClassifier(Context context) throws IOException {
        this(context, "model_unquant.tflite", "labels.txt");
    }

    public MakeupStyleClassifier(Context context, String modelFileName, String labelsFileName) throws IOException {
        MappedByteBuffer modelBuffer = loadModelFile(context, modelFileName);
        this.interpreter = new Interpreter(modelBuffer);
        this.labels = loadLabels(context, labelsFileName);
    }

    private MappedByteBuffer loadModelFile(Context context, String fileName) throws IOException {
        AssetFileDescriptor assetFileDescriptor = context.getAssets().openFd(fileName);
        FileInputStream fileInputStream = new FileInputStream(assetFileDescriptor.getFileDescriptor());
        FileChannel fileChannel = fileInputStream.getChannel();
        long startOffset = assetFileDescriptor.getStartOffset();
        long declaredLength = assetFileDescriptor.getDeclaredLength();
        return fileChannel.map(FileChannel.MapMode.READ_ONLY, startOffset, declaredLength);
    }

    private List<String> loadLabels(Context context, String fileName) throws IOException {
        List<String> result = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(context.getAssets().open(fileName)))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String cleaned = line.trim();
                if (!cleaned.isEmpty()) {
                    String[] parts = cleaned.split("\\s+", 2);
                    if (parts.length == 2 && parts[0].matches("\\d+")) {
                        result.add(parts[1].trim());
                    } else {
                        result.add(cleaned);
                    }
                }
            }
        }
        return result;
    }

    public PredictionResult classify(Bitmap bitmap) {
        Bitmap resized = Bitmap.createScaledBitmap(bitmap, INPUT_SIZE, INPUT_SIZE, true);

        ByteBuffer inputBuffer = ByteBuffer.allocateDirect(INPUT_SIZE * INPUT_SIZE * PIXEL_SIZE * BYTES_PER_CHANNEL);
        inputBuffer.order(ByteOrder.nativeOrder());

        int[] intValues = new int[INPUT_SIZE * INPUT_SIZE];
        resized.getPixels(intValues, 0, INPUT_SIZE, 0, 0, INPUT_SIZE, INPUT_SIZE);

        int pixelIndex = 0;
        for (int y = 0; y < INPUT_SIZE; y++) {
            for (int x = 0; x < INPUT_SIZE; x++) {
                int pixel = intValues[pixelIndex++];
                float r = (((pixel >> 16) & 0xFF) / 127.5f) - 1.0f;
                float g = (((pixel >> 8) & 0xFF) / 127.5f) - 1.0f;
                float b = ((pixel & 0xFF) / 127.5f) - 1.0f;

                inputBuffer.putFloat(r);
                inputBuffer.putFloat(g);
                inputBuffer.putFloat(b);
            }
        }

        int numClasses = Math.max(labels.size(), 1);
        float[][] output = new float[1][numClasses];
        interpreter.run(inputBuffer, output);

        float[] scores = output[0];
        Map<String, Integer> scoreMap = new LinkedHashMap<>();
        int bestIndex = 0;
        float bestScore = -1f;

        for (int i = 0; i < labels.size(); i++) {
            float prob = (i < scores.length) ? Math.max(0f, Math.min(1f, scores[i])) : 0f;
            int percent = Math.round(prob * 100f);
            scoreMap.put(labels.get(i), percent);
            if (prob > bestScore) {
                bestScore = prob;
                bestIndex = i;
            }
        }

        String bestLabel = (!labels.isEmpty() && bestIndex < labels.size()) ? labels.get(bestIndex) : "Soft_Glam";
        int bestPercent = Math.round(Math.max(0f, Math.min(1f, bestScore)) * 100f);

        return new PredictionResult(bestLabel, bestPercent, scoreMap);
    }

    public void close() {
        interpreter.close();
    }
}