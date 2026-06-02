/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.exception;

import civix.core.model.dto.ImportExcelDto;
import java.util.List;

/**
 *
 * @author A1047782
 */
public class ImportValidationException extends RuntimeException {

    private final List<ImportExcelDto.ImportError> errors;

    public ImportValidationException(List<ImportExcelDto.ImportError> errors) {
        super("Import validation failed");
        this.errors = errors;
    }

    public List<ImportExcelDto.ImportError> getErrors() {
        return errors;
    }
}
