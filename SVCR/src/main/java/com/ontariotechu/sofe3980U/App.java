package com.ontariotechu.sofe3980U;


import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Continuous Regression
 *
 */
public class App 
{
    public static void main( String[] args )
    {
        // List of files to evaluate
        String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};

        for (String filePath : files) {
            System.out.println("### Evaluating: " + filePath + " ###");
            evaluateModel(filePath);
            System.out.println(); // Add a blank line between models
        }
    }

    public static void evaluateModel(String filePath) {
        List<String[]> allData;
        try {
            FileReader filereader = new FileReader(filePath); 
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build(); 
            allData = csvReader.readAll();
        }
        catch(Exception e) {
            System.out.println("Error reading the file: " + filePath);
            return;
        }

        double sumSquaredError = 0;
        double sumAbsoluteError = 0;
        double sumAbsoluteRelativeError = 0;
        double epsilon = 1e-10;
        int n = allData.size();

        if (n == 0) {
            System.out.println("No data found in " + filePath);
            return;
        }

        for (String[] row : allData) { 
            float y_true = Float.parseFloat(row[0]);
            float y_predicted = Float.parseFloat(row[1]);
            
            double error = y_true - y_predicted;
            double absError = Math.abs(error);

            sumSquaredError += Math.pow(error, 2);
            sumAbsoluteError += absError;
            sumAbsoluteRelativeError += (absError / (Math.abs(y_true) + epsilon));
        }

        double mse = sumSquaredError / n;
        double mae = sumAbsoluteError / n;
        double mare = (sumAbsoluteRelativeError / n) * 100;

        System.out.printf("Total Records: %d\n", n);
        System.out.printf("MSE:   %.4f\n", mse);
        System.out.printf("MAE:   %.4f\n", mae);
        System.out.printf("MARE:  %.2f%%\n", mare);
        System.out.println("------------------------------------");
    }
}
