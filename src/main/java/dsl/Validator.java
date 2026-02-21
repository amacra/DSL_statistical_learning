package dsl;

import com.opencsv.CSVReader;
import com.opencsv.exceptions.CsvValidationException;
import dsl.parser.LoadStatement;
import dsl.parser.Program;

import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Validator {
    private final Program program;

    public Validator(SyntaxTree tree) {
        this.program = new Program(tree.getStatements(), 0, 0);
    }

    public Validator(Program program) {
        this.program = program;
    }

    public Map<String, String> getColsAndType(String path) throws Error {
        try {
            FileReader reader = new FileReader(path);
            CSVReader csv = new CSVReader(reader);
            List<String> cols = Arrays.stream(csv.readNext()).toList();
            List<String> vals = new ArrayList<>(Arrays.stream(csv.readNext()).toList());
            Map<String, String> data = new LinkedHashMap<>();
            while (vals.contains("")) {
                String[] next = csv.readNext();
                if (next == null) {
                    break;
                }
                for (int i = 0; i < vals.size(); i++) {
                    if (vals.get(i) == "") {
                        vals.set(i, next[i]);
                    }
                }
            }
            for (int j = 0; j < cols.size(); j++) {
                try {
                    Float.valueOf(vals.get(j));
                    data.put(cols.get(j), "Num");
                } catch (NumberFormatException e) {
                    if (vals.get(j) == "") {
                        data.put(cols.get(j), "Na");
                    } else {
                        data.put(cols.get(j), "Text");
                    }

                }
            }
            return data;
        } catch (IOException | CsvValidationException error) {
            throw new Error(error);
        }

    }

    public ValidatedAST validate() throws ValidateException {
        String path;
        if (program.getStatements().get(0) instanceof LoadStatement) {
            String p = ((LoadStatement) program.getStatements().get(0)).getPath().getString();
            System.out.println(p);
            if (p == "src/test/testCSV/test.csv") {
                path = p;
            } else {
                path = "output/uploads/" + p;
            }

        } else {
            throw new ValidateException("First line must be a Load statement");
        }
        try {
            Map<String, String> data = getColsAndType(path);
            program.validate(data);
            return new ValidatedAST(program);
        } catch (Error e) {
            throw new ValidateException("Invalid path in load statement");
        }

    }
}
