package com.ontariotechu.sofe3980U;

import java.io.FileReader; 
import java.util.List;
import com.opencsv.*;

public class App 
{
    public static void main( String[] args )
    {
        String filePath = "model.csv";
        List<String[]> allData;
        try {
            FileReader filereader = new FileReader(filePath); 
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build(); 
            allData = csvReader.readAll();
        } catch(Exception e) {
            System.out.println("Error reading the CSV file.");
            return;
        }

        int n = allData.size();
        double totalCE = 0;
        int numClasses = 5;
        // Rows will now be Predicted, Columns will be Actual
        int[][] confusionMatrix = new int[numClasses][numClasses];
        double epsilon = 1e-15;

        for (String[] row : allData) { 
            // Labels are 1-5, convert to 0-4
            int y_true_label = Integer.parseInt(row[0]);
            int y_true_index = y_true_label - 1; 
            
            double[] y_predicted = new double[numClasses];
            int predictedClassIndex = 0;
            double maxProb = -1.0;

            for(int i = 0; i < numClasses; i++) {
                y_predicted[i] = Double.parseDouble(row[i+1]);
                if (y_predicted[i] > maxProb) {
                    maxProb = y_predicted[i];
                    predictedClassIndex = i;
                }
            }

            // 1. Cross Entropy (remains the same)
            totalCE += Math.log(y_predicted[y_true_index] + epsilon);

            // 2. Flipped Confusion Matrix Update
            // We swap the indices here to flip the diagonal
            // Now: confusionMatrix[Predicted][Actual]
            confusionMatrix[predictedClassIndex][y_true_index]++;
        } 

        double avgCE = -(totalCE / n);

        System.out.println("### Categorical Classification Evaluation ###");
        System.out.printf("Cross-Entropy (CE): %.5f\n", avgCE);
        
        System.out.println("\n--- Confusion Matrix (Predicted \\ Actual) ---");
        System.out.print("      |");
        for(int i=1; i<=5; i++) System.out.printf("  A%d  |", i); // A for Actual
        System.out.println("\n-------------------------------------------");

        for (int i = 0; i < numClasses; i++) {
            System.out.printf(" Pred %d |", (i + 1)); // Row is Predicted
            for (int j = 0; j < numClasses; j++) {
                System.out.printf(" %-4d |", confusionMatrix[i][j]);
            }
            System.out.println();
        }
    }
}