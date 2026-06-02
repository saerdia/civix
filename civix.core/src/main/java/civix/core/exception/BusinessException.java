/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package civix.core.exception;

/**
 *
 * @author A1047782
 */
public class BusinessException extends RuntimeException {

    private final String code;
    private final Integer codeValue;

    
    public BusinessException(String message) {
        super(message);
        this.code = null;
        this.codeValue = null;
    }

    public BusinessException(Integer codeValue, String code, String message) {
        super(message);
        this.codeValue = codeValue;
        this.code = code;
    }

    public String getCode() {
        return code;
    }

    public Integer getCodeValue() {
        return codeValue;
    }
}
