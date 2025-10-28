import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

//maximum of 3 alternatives

public class Main {
    private static HashMap<String, String> recipes = new HashMap<>();

    private static int max = 3;
    public static List<String> recipie = new ArrayList<>();
    public static List<String> recipieName = new ArrayList<>();
    public static List<String> data = new ArrayList<>();
    static HashMap<Integer,List<Integer>> answer = new HashMap<>();

    public static void main(String[] array) {
        for (int i = 0; i< array.length;i++){
            array[i] = array[i].trim().toLowerCase();
        }
        String file = "D:\\softwareEngineering\\java\\a.csv";  // Path to your CSV file
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            StringBuilder currentLine = new StringBuilder();
            boolean insideQuotes = false;  // To track if we're inside quoted field

            // Read each line of the file
            while ((line = br.readLine()) != null) {
                currentLine.append(line);

                // Check if the line is within a quoted field
                if (countQuotes(currentLine.toString()) % 2 != 0) {
                    // If it's an odd number of quotes, we are still inside a quoted field
                    currentLine.append("\n");  // Append the newline to preserve formatting
                } else {
                    // Process the accumulated line (complete row)
                    List<String> columns = parseCSVLine(currentLine.toString());
                    data.add(columns.get(7));
                    recipie.add(columns.get(8));
                    recipieName.add(columns.get(1));
                    currentLine.setLength(0);
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }

        for (int i = 0;i< data.size();i++){
            int count = 0;
            for (String input : array){
                if (data.get(i).toLowerCase().contains(input)){
                    count++;
                }
            }
            if (count == 0) continue;
            if (answer.containsKey(count)){
                answer.get(count).add(i);
            }else {
                ArrayList<Integer> temp = new ArrayList<>();
                temp.add(i);// we put no. of items matched in string of ingredients and
                answer.put(count, temp);
            }
        }
        /*for (Integer a : answer.keySet()){
            System.out.print(a + "");
            for (int i = 0;i<answer.get(a).size();i++){
                System.out.print(" " + answer.get(a).get(i));
            }
            System.out.println();
        }*///to print all elems in answer systematically
        int maxFound = 0;
        for (int k = array.length;k>=0;k--){
            if (answer.containsKey(k)){
                maxFound = k;
                break;
            }
        }
        printHash(maxFound, maxFound == array.length);
    }
    private static void printHash(int maxFound, boolean  same) {
        StringBuilder json = new StringBuilder("[");
        int count = 0;
        int size = recipes.size();
        if (maxFound != 0 )
        for (int i = 0; i < answer.get(maxFound).size(); ++i) {
            if (!same){
                same = !same;
                json.append("{");

                json.append("\"name\":")
                        .append("\"").append("recipie satisfying full ingredients not found").append("\"");
                json.append(",\"recipie\":")
                        .append("\"").append("but here are best ones").append("\"");
                json.append(",\"ingredient\":")
                        .append("\"").append("find more below").append("\"");

                // Add a comma except after the last element

                json.append("},");
            }
            json.append("{");

            json.append("\"name\":")
                    .append("\"").append(escapeSpecialCharacters(recipieName.get(answer.get(maxFound).get(i)))).append("\"");
            json.append(",\"recipie\":")
                    .append("\"").append(escapeSpecialCharacters(removeUnusualCharacters(recipie.get(answer.get(maxFound).get(i))))).append("\"");
            json.append(",\"ingredient\":")
                    .append("\"").append(escapeSpecialCharacters(removeUnusualCharacters(data.get(answer.get(maxFound).get(i))))).append("\"");

            // Add a comma except after the last element

            json.append("}");
            json.append(",");
        }
        if (json.length() != 1)
        json.deleteCharAt(json.length()-1);
        json.append("]");

        System.out.println(json);
    }
    public static String removeUnusualCharacters(String input) {
        if (input == null) {
            return null;
        }

        // Regular expression to match unusual characters
        // This will keep only printable ASCII characters (32-126)
        return input.replaceAll("[^\\x20-\\x7E]", "");
    }
    public static String escapeSpecialCharacters(String input) {
        if (input == null) {
            return null;
        }
        return input.replace("\\", "\\\\") // Escape backslash
                .replace("\"", "\\\"") // Escape double quote
                .replace("\b", "\\b")  // Escape backspace
                .replace("\f", "\\f")  // Escape formfeed
                .replace("\n", "\\n")  // Escape newline
                .replace("\r", "\\r")  // Escape carriage return
                .replace("\t", "\\t"); // Escape tab
    }
    /*private static void printHash(){
        StringBuilder json = new StringBuilder("{");
        int count = 0;
        int size = recipes.size();

        for (String key : recipes.keySet()) {
            // Escape special characters in both name and recipe
            String escapedKey = escapeSpecialCharacters(key);
            String escapedValue = escapeSpecialCharacters(recipes.get(key));

            json.append("\"").append(escapedKey).append("\":")
                    .append("\"").append(escapedValue).append("\"");

            // Add a comma except after the last element
            if (count < size - 1) {
                json.append(",");
            }
            count++;
        }

        json.append("}");

        // Print the JSON
        System.out.println(json);
    }
    public static String escapeSpecialCharacters(String input) {
        if (input == null) {
            return null;
        }
        // Escape double quotes, backslashes, and control characters
        return input.replace("\\", "\\\\") // Escape backslash
                .replace("\"", "\\\"") // Escape double quote
                .replace("\b", "\\b")  // Escape backspace
                .replace("\f", "\\f")  // Escape formfeed
                .replace("\n", "\\n")  // Escape newline
                .replace("\r", "\\r")  // Escape carriage return
                .replace("\t", "\\t"); // Escape tab
    }
    */// Helper function to parse a CSV line and handle quoted fields and empty columns
    private static List<String> parseCSVLine(String line) {
        List<String> result = new ArrayList<>();
        StringBuilder currentColumn = new StringBuilder();
        boolean insideQuotes = false;

        char[] chars = line.toCharArray();
        for (int i = 0; i < chars.length; i++) {
            char c = chars[i];

            // If the current character is a quote, toggle the insideQuotes flag
            if (c == '"') {
                insideQuotes = !insideQuotes;
            } else if (c == ',' && !insideQuotes) {
                // If it's a comma and we're not inside quotes, add the column and reset
                result.add(currentColumn.toString().trim());
                currentColumn = new StringBuilder();
            } else {
                // Append the character to the current column
                currentColumn.append(c);
            }
        }

        // Add the last column (after the loop ends)
        result.add(currentColumn.toString().trim());

        // Ensure that trailing empty columns are also captured
        if (line.endsWith(",")) {
            result.add("");
        }

        return result;
    }

    // Helper function to count the number of quotes in a line
    private static int countQuotes(String line) {
        int count = 0;
        for (char c : line.toCharArray()) {
            if (c == '"') {
                count++;
            }
        }
        return count;
    }
}
