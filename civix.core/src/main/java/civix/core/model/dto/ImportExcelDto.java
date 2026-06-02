/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.model.dto;

/**
 *
 * @author A1047782
 */
public class ImportExcelDto {

    public record ImportError(
            String sheetName,
            int lineNumber,
            String field,
            String message) {

    }
}
