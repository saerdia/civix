/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.utils;

import civix.core.exception.ImportValidationException;
import civix.core.model.dto.ImportExcelDto;
import com.fasterxml.jackson.dataformat.csv.CsvMapper;
import com.fasterxml.jackson.dataformat.csv.CsvSchema;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.io.File;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

/**
 *
 * @author A1047782
 */
public class ExcelImport {

    private final ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
    private final Validator validator = factory.getValidator();

    public <T> List<T> processSheet(String sheetName, File csvFile, String headers, Class<T> targetClass) throws Exception {

        List<T> validObjects = new ArrayList<>();
        List<ImportExcelDto.ImportError> errors = new ArrayList<>();

        List<T> objects = parseCsv(csvFile, headers, targetClass);

        validateObjects(sheetName, objects, validObjects, errors);

        if (!errors.isEmpty()) {
            throw new ImportValidationException(errors);
        }

        return validObjects;
    }

    private <T> List<T> parseCsv(
            File file,
            String headers,
            Class<T> clazz
    ) throws Exception {

        // Lire toutes les lignes
        List<String> lines = org.apache.commons.io.FileUtils.readLines(file);

        if (lines.isEmpty()) {
            return Collections.emptyList();
        }

        // Remplacer la première ligne par les bons noms Java
        lines.set(0, headers);

        // Recréer un flux en mémoire
        String modifiedCsv = String.join("\n", lines);

        CsvMapper mapper = new CsvMapper();
        mapper.findAndRegisterModules();

        CsvSchema schema = CsvSchema.emptySchema()
                .withHeader()
                .withColumnSeparator(';');

        return mapper.readerFor(clazz)
                .with(schema)
                .<T>readValues(modifiedCsv)
                .readAll();
    }


    private <T> void validateObjects(String sheetName, List<T> objects, List<T> validObjects, List<ImportExcelDto.ImportError> errors) {

        int lineNumber = 2; // 1 = header

        for (T object : objects) {

            Set<ConstraintViolation<T>> violations = validator.validate(object);

            if (!violations.isEmpty()) {

                for (ConstraintViolation<?> violation : violations) {
                    errors.add(new ImportExcelDto.ImportError(
                            sheetName,
                            lineNumber,
                            violation.getPropertyPath().toString(),
                            violation.getMessage()
                    ));
                }

            } else {
                validObjects.add(object);
            }

            lineNumber++;
        }
    }
}
